# OpenJSH-Betas
A collection of OpenJSH Betas


**README for v0.2.1**
# OpenJSH-Betas

**OpenJSH** is a small, hackable shell written in a single Java file. It has a few built-in commands, runs external programs, can fix your last mistyped command, and ships with **Ultrafetch**, a system info display with a Windows XP logo.

> ⚠️ **Beta software.** Expect rough edges, missing features, and breaking changes between builds. Please don't use it as your daily driver (yet).

This repo holds the beta builds. Bug reports and feedback are very welcome.

---

## Features

- **Built-in commands:** `cd`, `ls`, `pwd`, `exit`
- **External commands:** anything else is run as a normal program in your current directory
- **Quoted arguments:** `echo "hello world"` is passed as one argument
- **`fuck`:** re-runs your last failed command with a suggested fix
- **`ultrafetch`:** shows your CPU, RAM, disk usage and remaining storage, and GPU next to a Windows XP flag, whatever OS you're on

## Requirements

- **Java 14 or newer** (JDK needed to compile)
- A terminal with ANSI color support (Windows Terminal, PowerShell on Windows 10+, or any modern Linux/macOS terminal)

Optional, for Ultrafetch GPU detection:

| OS      | Needs                                   |
|---------|-----------------------------------------|
| Linux   | `lspci` (`pciutils` package)            |
| macOS   | `system_profiler` (built in)            |
| Windows | PowerShell (built in)                   |

## Getting started

```bash
git clone https://github.com/<your-username>/OpenJSH-Betas.git
cd OpenJSH-Betas

javac Main.java
java Main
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
