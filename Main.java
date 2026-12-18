import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Main {
    // Track state from the previous command
    private static String lastInput = null;
    private static String lastStderr = "";
    private static int lastExitCode = 0;

    // ---------- Ultrafetch constants ----------
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String RED = "\u001B[38;5;196m";
    private static final String GREEN = "\u001B[38;5;70m";
    private static final String BLUE = "\u001B[38;5;27m";
    private static final String YELLOW = "\u001B[38;5;220m";

    private static final int PANE = 11;
    private static final int LOGO_WIDTH = 30;
    // Left indent per row, gives the flag its "waving" look (row 4 is the gap)
    private static final int[] WAVE = {2, 1, 1, 2, 0, 2, 1, 1, 2};

    private static final String OS = System.getProperty("os.name").toLowerCase();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        File currentDir = new File(System.getProperty("user.home"));

        System.out.println("Welcome to OpenJSH! Type 'exit' to quit.");
        ultrafetch();

        while (true) {
            System.out.print(currentDir.getName() + " $> ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            // Handle the 'fuck' command before updating lastInput
            if (input.equals("fuck")) {
                if (lastInput == null || lastExitCode == 0) {
                    System.out.println("Nothing to fix!");
                    continue;
                }

                String fixedInput = suggestFix(lastInput, lastStderr);
                if (fixedInput == null) {
                    System.out.println("No fix found for: " + lastInput);
                    continue;
                }

                System.out.println("Running: " + fixedInput);
                input = fixedInput; // Replace current input with the fixed command
            }

            // Reset state for the command we are about to run
            lastInput = input;
            lastStderr = "";
            lastExitCode = 0;

            List<String> tokens = parseArguments(input);
            if (tokens.isEmpty()) {
                continue;
            }
            String command = tokens.get(0);

            if (command.equals("exit")) {
                System.out.println("Goodbye!");
                break;

            } else if (command.equals("cd")) {
                currentDir = handleCd(tokens, currentDir);
                continue;

            } else if (command.equals("ls")) {
                listFiles(currentDir);
                continue;

            } else if (command.equals("pwd")) {
                printWorkingDirectory(currentDir);
                continue;

            } else if (command.equals("ultrafetch")) {
                ultrafetch();
                continue;
            }

            try {
                executeCommand(tokens, currentDir);

            } catch (IOException e) {
                lastExitCode = 127; // Standard "command not found" exit code
                lastStderr = "Command not found: " + command;
                System.err.println(lastStderr);

            } catch (InterruptedException e) {
                System.err.println("Process was interrupted.");
                Thread.currentThread().interrupt();
            }
        }

        scanner.close();
    }

    private static void executeCommand(
            List<String> tokens,
            File currentDir
    ) throws IOException, InterruptedException {

        ProcessBuilder pb = new ProcessBuilder(tokens);
        pb.directory(currentDir);

        // Inherit stdin and stdout, but pipe stderr so we can read AND print it
        pb.redirectInput(ProcessBuilder.Redirect.INHERIT);
        pb.redirectOutput(ProcessBuilder.Redirect.INHERIT);

        Process process = pb.start();

        // Capture stderr while displaying it to the user
        StringBuilder stderrBuilder = new StringBuilder();
        try (BufferedReader errReader = new BufferedReader(
                new InputStreamReader(process.getErrorStream()))) {
            String line;
            while ((line = errReader.readLine()) != null) {
                System.err.println(line);
                stderrBuilder.append(line).append("\n");
            }
        }

        lastExitCode = process.waitFor();
        lastStderr = stderrBuilder.toString();
    }

    private static String suggestFix(String cmd, String stderr) {
        List<String> tokens = parseArguments(cmd);
        String firstWord = tokens.get(0);

        // Rule 1: Common command typos (including built-ins)
        Map<String, String> typos = Map.of(
                "sl", "ls",
                "cta", "cat",
                "gti", "git",
                "pyhton", "python",
                "pdc", "pwd",
                "cdd", "cd",
                "ultrafetc", "ultrafetch",
                "ultrafech", "ultrafetch",
                "utlrafetch", "ultrafetch"
        );
        if (typos.containsKey(firstWord)) {
            return cmd.replaceFirst(Pattern.quote(firstWord), typos.get(firstWord));
        }

        // Rule 2: Permission denied -> prepend sudo
        if (stderr.contains("Permission denied") || stderr.contains("EACCES")) {
            return "sudo " + cmd;
        }

        // Rule 3: Git "Did you mean" suggestions
        if (firstWord.equals("git") && stderr.contains("Did you mean")) {
            Pattern p = Pattern.compile("Did you mean this\\?\\s+([a-zA-Z0-9_-]+)");
            Matcher m = p.matcher(stderr);
            if (m.find() && tokens.size() > 1) {
                String badSubcommand = tokens.get(1);
                return cmd.replaceFirst(Pattern.quote(badSubcommand), m.group(1));
            }
        }

        return null;
    }

    private static File handleCd(List<String> tokens, File currentDir) {
        if (tokens.size() < 2) {
            return new File(System.getProperty("user.home"));
        }

        String targetPath = tokens.get(1);
        File newDir = targetPath.startsWith("/")
                ? new File(targetPath)
                : new File(currentDir, targetPath);

        if (newDir.exists() && newDir.isDirectory()) {
            try {
                return newDir.getCanonicalFile();
            } catch (IOException e) {
                return newDir;
            }
        } else {
            lastExitCode = 1;
            lastStderr = "cd: no such file or directory: " + targetPath;
            System.err.println(lastStderr);
            return currentDir;
        }
    }

    private static void printWorkingDirectory(File directory) {
        try {
            System.out.println(directory.getCanonicalPath());
        } catch (IOException e) {
            lastExitCode = 1;
            lastStderr = "pwd: unable to determine current directory";
            System.err.println(lastStderr);
        }
    }

    private static List<String> parseArguments(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '"') {
                insideQuotes = !insideQuotes;
            } else if (c == ' ' && !insideQuotes) {
                if (sb.length() > 0) {
                    tokens.add(sb.toString());
                    sb.setLength(0);
                }
            } else {
                sb.append(c);
            }
        }

        if (sb.length() > 0) {
            tokens.add(sb.toString());
        }
        return tokens;
    }

    private static void listFiles(File directory) {
        File[] files = directory.listFiles();
        if (files == null) {
            lastExitCode = 1;
            lastStderr = "ls: unable to read directory";
            System.err.println(lastStderr);
            return;
        }
        for (File file : files) {
            System.out.println(file.getName());
        }
    }

    // =====================================================================
    // Ultrafetch
    // =====================================================================

    private static void ultrafetch() {
        List<String> logo = buildLogo();
        List<String> info = buildInfo();

        int rows = Math.max(logo.size(), info.size());
        for (int i = 0; i < rows; i++) {
            String left = i < logo.size() ? logo.get(i) : " ".repeat(LOGO_WIDTH);
            String right = i < info.size() ? info.get(i) : "";
            System.out.println(left + right);
        }
    }

    // ---------- Logo ----------

    private static List<String> buildLogo() {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < WAVE.length; i++) {
            if (i == 4) {
                lines.add(" ".repeat(LOGO_WIDTH));
                continue;
            }
            boolean top = i < 4;
            String block = "█".repeat(PANE);
            String line = " ".repeat(WAVE[i])
                    + (top ? RED : BLUE) + block + RESET
                    + "  "
                    + (top ? GREEN : YELLOW) + block + RESET;
            int visible = WAVE[i] + PANE + 2 + PANE;
            lines.add(line + " ".repeat(LOGO_WIDTH - visible));
        }
        return lines;
    }

    // ---------- Info ----------

    private static List<String> buildInfo() {
        List<String> info = new ArrayList<>();
        String user = System.getProperty("user.name");
        String host = hostName();

        info.add("");
        info.add(BOLD + BLUE + user + RESET + "@" + BOLD + BLUE + host + RESET);
        info.add("-".repeat(user.length() + host.length() + 1));
        info.add(label("CPU") + getCpu());
        info.add(label("RAM") + getRam());
        for (String disk : getDisks()) {
            info.add(label("Disk") + disk);
        }
        info.add(label("GPU") + getGpu());
        return info;
    }

    private static String label(String name) {
        return BOLD + YELLOW + name + RESET + ": ";
    }

    private static String hostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return "Ultrafetch";
        }
    }

    // ---------- CPU ----------

    private static String getCpu() {
        String name = null;
        try {
            if (OS.contains("win")) {
                name = runCapture("powershell", "-NoProfile", "-Command",
                        "(Get-CimInstance Win32_Processor).Name");
            } else if (OS.contains("mac")) {
                name = runCapture("sysctl", "-n", "machdep.cpu.brand_string");
            } else {
                for (String line : Files.readAllLines(Paths.get("/proc/cpuinfo"))) {
                    if (line.startsWith("model name")) {
                        name = line.substring(line.indexOf(':') + 1).trim();
                        break;
                    }
                }
            }
        } catch (IOException ignored) {
        }
        if (name == null || name.isEmpty()) {
            name = System.getProperty("os.arch");
        }
        int threads = Runtime.getRuntime().availableProcessors();
        return name.replaceAll("\\s+", " ") + " (" + threads + " threads)";
    }

    // ---------- RAM ----------

    private static String getRam() {
        java.lang.management.OperatingSystemMXBean base =
                ManagementFactory.getOperatingSystemMXBean();
        if (base instanceof com.sun.management.OperatingSystemMXBean) {
            com.sun.management.OperatingSystemMXBean os =
                    (com.sun.management.OperatingSystemMXBean) base;
            long total = os.getTotalMemorySize();
            long free = os.getFreeMemorySize();
            long used = total - free;
            return String.format("%s / %s used (%d%%)",
                    fmt(used), fmt(total), percent(used, total));
        }
        return "unavailable";
    }

    // ---------- Disk ----------

    private static List<String> getDisks() {
        List<String> disks = new ArrayList<>();
        File[] roots = File.listRoots();
        if (roots != null) {
            for (File root : roots) {
                long total = root.getTotalSpace();
                if (total <= 0) continue;
                long free = root.getUsableSpace();
                long used = total - free;
                disks.add(String.format("%s  %s total, %s used (%d%%), %s free",
                        root.getPath(), fmt(total), fmt(used),
                        percent(used, total), fmt(free)));
            }
        }
        if (disks.isEmpty()) disks.add("unavailable");
        return disks;
    }

    // ---------- GPU ----------

    private static String getGpu() {
        String out;
        if (OS.contains("win")) {
            out = runCapture("powershell", "-NoProfile", "-Command",
                    "(Get-CimInstance Win32_VideoController).Name");
            out = out.replace("\n", ", ");
        } else if (OS.contains("mac")) {
            out = runCapture("system_profiler", "SPDisplaysDataType");
            out = out.lines()
                    .filter(l -> l.contains("Chipset Model"))
                    .map(l -> l.substring(l.indexOf(':') + 1).trim())
                    .collect(Collectors.joining(", "));
        } else {
            out = runCapture("lspci");
            out = out.lines()
                    .filter(l -> l.matches("(?i).*(vga|3d|display).*"))
                    .map(l -> l.substring(l.indexOf(": ") + 2).trim())
                    .collect(Collectors.joining(", "));
        }
        return out.isEmpty() ? "unknown" : out;
    }

    // ---------- Helpers ----------

    private static String runCapture(String... cmd) {
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            String out;
            try (BufferedReader r = new BufferedReader(
                    new InputStreamReader(p.getInputStream()))) {
                out = r.lines().map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.joining("\n"));
            }
            p.waitFor();
            return out;
        } catch (IOException e) {
            return "";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        }
    }

    private static String fmt(long bytes) {
        double gib = bytes / (1024.0 * 1024 * 1024);
        if (gib >= 1) return String.format("%.1f GiB", gib);
        return String.format("%.0f MiB", bytes / (1024.0 * 1024));
    }

    private static int percent(long part, long whole) {
        return whole == 0 ? 0 : (int) Math.round(100.0 * part / whole);
    }
}