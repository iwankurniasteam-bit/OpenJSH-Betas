Changelog date: December 18 2026. This changelog is for v0.2.1 Beta
# Added:

- **`ultrafetch`:** shows your CPU, RAM, disk usage and remaining storage, and GPU next to a Windows XP flag, whatever OS you're on

## Requirements

- **Java 17** (JDK needed to compile)
- A terminal with ANSI color support (Windows Terminal, PowerShell on Windows 10+, or any modern Linux/macOS terminal)

Optional, for Ultrafetch GPU detection:

| OS      | Needs                                   |
|---------|-----------------------------------------|
| Linux   | `lspci` (`pciutils` package)            |
| macOS   | `system_profiler` (built in)            |
| Windows | PowerShell (built in)                   |

## Getting started

```bash
git clone https://github.com/iwankurniasteam-bit/OpenJSH-Betas
cd OpenJSH-Betas
```
You would need to compile OpenJSH from source as we don't include the executable jarfile, Compile by executing this command when you are in the folder where the .java file resides

```
jar cfe OpenJSH.jar Main *.class
```
You should see the welcome message, the Ultrafetch banner, and a prompt:

```
Welcome to OpenJSH! Type 'exit' to quit.
<Ultrafetch output>
yourname $>
```

## Commands

| Command      | Description                                              |
|--------------|----------------------------------------------------------|
| `cd [path]`  | Change directory. With no argument, goes to your home dir |
| `ls`         | List files in the current directory                      |
| `pwd`        | Print the current directory                              |
| `ultrafetch` | Show system info with the Windows XP logo                |
| `fuck`       | Fix and re-run the previous failed command               |
| `exit`       | Quit OpenJSH                                             |

Any other command (`git`, `python`, `cat`, ...) is run as an external program.

### Ultrafetch

Ultrafetch is built in, so there's nothing extra to install. It shows:

- **CPU:** model name and thread count
- **RAM:** used / total
- **Disk:** total, used, and remaining space for each drive or mount root
- **GPU:** detected graphics adapter(s)

It also runs once at startup.

### `fuck`

If a command fails, type `fuck` and OpenJSH will try to fix it. Current rules:

| Rule              | Example                                                |
|-------------------|--------------------------------------------------------|
| Common typos      | `sl` → `ls`, `gti` → `git`, `pyhton` → `python`, `ultrafetc` → `ultrafetch` |
| Permission denied | re-runs the command with `sudo`                        |
| Git suggestions   | `git comit` → uses git's "Did you mean this?" subcommand |

If there's nothing to fix, or no fix is found, it tells you and does nothing.

## Known issues and limitations

This is a beta, so some things are not implemented yet:

- No pipes (`|`), redirection (`>`, `<`), or command chaining (`&&`, `;`)
- No environment variable expansion (`$HOME`) or `~` expansion
- No tab completion or command history
- No globbing (`*.txt`)
- `cd` only treats paths starting with `/` as absolute, so Windows drive paths like `C:\Users` don't work yet
- `ls` prints file names only, with no flags such as `-l` or `-a`
- Only double quotes are supported for arguments, and there's no escape handling
- Ultrafetch "used RAM" on Linux counts cache as used, so it may look higher than `free -h`
- On old `cmd.exe` windows, ANSI colors may show up as garbage characters

## Reporting bugs

Please [open an issue](../../issues) and include:

1. Your OS and Java version (`java -version`)
2. What you typed
3. What you expected vs. what happened
4. Any error output

## Roadmap

- [ ] Pipes and redirection
- [ ] Command history and tab completion
- [ ] Windows-style paths in `cd`
- [ ] `ls` flags
- [ ] Environment variables
- [ ] More `fuck` rules

## Contributing

Contributions are welcome. Fork the repo, create a branch, and open a pull request. For bigger changes, open an issue first so we can talk about it.
