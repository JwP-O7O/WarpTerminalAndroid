# Warp Terminal for Android

A modern Android terminal emulator built with Kotlin and Jetpack Compose.

## Features

- **Modern UI**: Built with Jetpack Compose and Material3 design
- **Terminal Emulation**: Full-featured terminal session management
- **Command Support**: ls, cd, pwd, cat, mkdir, rm, echo, touch, clear, help
- **Colored Output**: Syntax highlighting and colored terminal output
- **File Operations**: Create, read, and manage files and directories
- **MVVM Architecture**: Clean architecture with ViewModel pattern
- **Coroutines & Flow**: Reactive state management
- **Production Ready**: Includes ProGuard rules for release builds

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Design System**: Material3
- **Architecture**: MVVM (Model-View-ViewModel)
- **Async**: Coroutines and Flow
- **Build System**: Gradle 8.1
- **JDK**: 17
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)

## Supported Commands

- `ls [path]` - List directory contents
- `cd <path>` - Change directory
- `pwd` - Print working directory
- `cat <file>` - Display file contents
- `mkdir <dir>` - Create directory
- `rm <file/dir>` - Remove file or directory
- `echo <text>` - Display text
- `touch <file>` - Create empty file
- `clear` - Clear screen
- `help` - Show available commands

## Building

### Prerequisites
- JDK 17
- Android SDK with API level 34

### Build Debug APK
```bash
./gradlew assembleDebug
```

### Build Release APK
```bash
./gradlew assembleRelease
```

## GitHub Actions

This project includes automated CI/CD workflows:
- Automatic builds on push to main/master
- APK artifacts uploaded for each build
- Both debug and release builds generated

## Project Structure

```
app/src/main/java/com/warp/terminal/
├── MainActivity.kt          # Main activity with Compose UI
├── TerminalSession.kt       # Terminal session management and command parsing
└── TerminalViewModel.kt     # ViewModel with MVVM pattern
```

## License

This project is open source and available under the MIT License.
