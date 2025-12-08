package com.warp.terminal

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

/**
 * Terminal session that manages command execution and output
 */
class TerminalSession(private val context: Context) {
    private val _output = MutableStateFlow<List<TerminalLine>>(emptyList())
    val output: StateFlow<List<TerminalLine>> = _output.asStateFlow()

    private val _currentDirectory = MutableStateFlow(getCurrentWorkingDir())
    val currentDirectory: StateFlow<String> = _currentDirectory.asStateFlow()

    private var currentDir: File = File(getCurrentWorkingDir())

    data class TerminalLine(
        val text: String,
        val type: LineType = LineType.NORMAL
    )

    enum class LineType {
        NORMAL,
        ERROR,
        SUCCESS,
        COMMAND,
        SYSTEM
    }

    init {
        addWelcomeMessage()
    }

    private fun getCurrentWorkingDir(): String {
        return try {
            context.filesDir.absolutePath
        } catch (e: Exception) {
            "/data/data/${context.packageName}"
        }
    }

    private fun addWelcomeMessage() {
        val lines = mutableListOf<TerminalLine>()
        lines.add(TerminalLine("╔══════════════════════════════════════╗", LineType.SUCCESS))
        lines.add(TerminalLine("║   Warp Terminal for Android v1.0    ║", LineType.SUCCESS))
        lines.add(TerminalLine("╚══════════════════════════════════════╝", LineType.SUCCESS))
        lines.add(TerminalLine(""))
        lines.add(TerminalLine("Welcome! Type 'help' for available commands.", LineType.SYSTEM))
        lines.add(TerminalLine(""))
        _output.value = lines
    }

    fun executeCommand(command: String) {
        if (command.isBlank()) return

        val currentLines = _output.value.toMutableList()
        currentLines.add(TerminalLine("$ $command", LineType.COMMAND))

        val trimmedCommand = command.trim()
        val result = processCommand(trimmedCommand)

        currentLines.addAll(result)
        _output.value = currentLines
    }

    private fun processCommand(command: String): List<TerminalLine> {
        val parts = command.split(" ", limit = 2)
        val cmd = parts[0]

        // Special built-in commands that don't need shell
        return when (cmd) {
            "help" -> getHelpOutput()
            "clear" -> {
                _output.value = emptyList()
                emptyList()
            }
            "warp" -> getWarpInfo()
            // Everything else goes through real shell!
            else -> executeShellCommand(command)
        }
    }

    private fun getHelpOutput(): List<TerminalLine> {
        return listOf(
            TerminalLine("╔════════════════════════════════════════╗", LineType.SUCCESS),
            TerminalLine("║   Warp Terminal - Full Shell Support  ║", LineType.SUCCESS),
            TerminalLine("╚════════════════════════════════════════╝", LineType.SUCCESS),
            TerminalLine(""),
            TerminalLine("🚀 This is a REAL Linux shell!", LineType.SUCCESS),
            TerminalLine(""),
            TerminalLine("Built-in Commands:", LineType.SUCCESS),
            TerminalLine("  help     - Show this help"),
            TerminalLine("  clear    - Clear terminal"),
            TerminalLine("  warp     - About Warp Terminal"),
            TerminalLine(""),
            TerminalLine("Shell Commands (via /system/bin/sh):", LineType.SUCCESS),
            TerminalLine("  ALL standard Linux/Android commands work!"),
            TerminalLine(""),
            TerminalLine("Examples:"),
            TerminalLine("  ls -la           # List all files"),
            TerminalLine("  pwd              # Current directory"),
            TerminalLine("  cd /sdcard       # Change directory"),
            TerminalLine("  cat file.txt     # Read file"),
            TerminalLine("  echo 'Hello'     # Print text"),
            TerminalLine("  mkdir folder     # Create directory"),
            TerminalLine("  touch file       # Create file"),
            TerminalLine("  rm file          # Remove file"),
            TerminalLine("  ps               # Show processes"),
            TerminalLine("  uname -a         # System info"),
            TerminalLine("  env              # Environment vars"),
            TerminalLine("  which ls         # Find command"),
            TerminalLine(""),
            TerminalLine("💡 Tip: Most Unix/Linux commands work!", LineType.SYSTEM),
            TerminalLine("")
        )
    }

    private fun listFiles(args: List<String>): List<TerminalLine> {
        val dir = if (args.isEmpty()) {
            currentDir
        } else {
            File(currentDir, args[0])
        }

        if (!dir.exists()) {
            return listOf(TerminalLine("ls: cannot access '${dir.name}': No such file or directory", LineType.ERROR))
        }

        if (!dir.isDirectory) {
            return listOf(TerminalLine(dir.name))
        }

        val files = dir.listFiles() ?: return listOf(TerminalLine("Permission denied", LineType.ERROR))

        if (files.isEmpty()) {
            return listOf(TerminalLine(""))
        }

        return files.sortedBy { it.name }.map { file ->
            val prefix = if (file.isDirectory) "d " else "- "
            val size = if (file.isFile) " (${formatFileSize(file.length())})" else ""
            TerminalLine("$prefix${file.name}$size")
        }
    }

    private fun changeDirectory(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            return listOf(TerminalLine("cd: missing operand", LineType.ERROR))
        }

        val targetDir = when (args[0]) {
            ".." -> currentDir.parentFile ?: currentDir
            "~" -> File(getCurrentWorkingDir())
            else -> File(currentDir, args[0])
        }

        return if (targetDir.exists() && targetDir.isDirectory) {
            currentDir = targetDir
            _currentDirectory.value = currentDir.absolutePath
            emptyList()
        } else {
            listOf(TerminalLine("cd: ${args[0]}: No such file or directory", LineType.ERROR))
        }
    }

    private fun catFile(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            return listOf(TerminalLine("cat: missing file operand", LineType.ERROR))
        }

        val file = File(currentDir, args[0])
        if (!file.exists()) {
            return listOf(TerminalLine("cat: ${args[0]}: No such file or directory", LineType.ERROR))
        }

        if (!file.isFile) {
            return listOf(TerminalLine("cat: ${args[0]}: Is a directory", LineType.ERROR))
        }

        return try {
            file.readLines().map { TerminalLine(it) }
        } catch (e: Exception) {
            listOf(TerminalLine("cat: ${args[0]}: ${e.message}", LineType.ERROR))
        }
    }

    private fun makeDirectory(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            return listOf(TerminalLine("mkdir: missing operand", LineType.ERROR))
        }

        val dir = File(currentDir, args[0])
        return if (dir.mkdir()) {
            listOf(TerminalLine("Directory created successfully", LineType.SUCCESS))
        } else {
            listOf(TerminalLine("mkdir: cannot create directory '${args[0]}'", LineType.ERROR))
        }
    }

    private fun createFile(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            return listOf(TerminalLine("touch: missing file operand", LineType.ERROR))
        }

        val file = File(currentDir, args[0])
        return try {
            if (file.createNewFile()) {
                listOf(TerminalLine("File created successfully", LineType.SUCCESS))
            } else {
                listOf(TerminalLine("touch: cannot create file '${args[0]}'", LineType.ERROR))
            }
        } catch (e: Exception) {
            listOf(TerminalLine("touch: ${e.message}", LineType.ERROR))
        }
    }

    private fun removeFile(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            return listOf(TerminalLine("rm: missing operand", LineType.ERROR))
        }

        val file = File(currentDir, args[0])
        return if (file.delete()) {
            listOf(TerminalLine("File removed successfully", LineType.SUCCESS))
        } else {
            listOf(TerminalLine("rm: cannot remove '${args[0]}'", LineType.ERROR))
        }
    }

    private fun getWarpInfo(): List<TerminalLine> {
        return listOf(
            TerminalLine(""),
            TerminalLine("╔════════════════════════════════════════╗", LineType.SUCCESS),
            TerminalLine("║      Warp Terminal for Android        ║", LineType.SUCCESS),
            TerminalLine("╠════════════════════════════════════════╣", LineType.SUCCESS),
            TerminalLine("║  Version: 1.0.0                        ║"),
            TerminalLine("║  Platform: Android ${android.os.Build.VERSION.RELEASE}                    ║"),
            TerminalLine("║  Architecture: ${System.getProperty("os.arch")}                    ║"),
            TerminalLine("║                                        ║"),
            TerminalLine("║  Inspired by Warp Terminal             ║"),
            TerminalLine("║  Built with Kotlin & Jetpack Compose   ║"),
            TerminalLine("╚════════════════════════════════════════╝", LineType.SUCCESS),
            TerminalLine("")
        )
    }

    private fun executeShellCommand(command: String): List<TerminalLine> {
        return try {
            // Use ProcessBuilder for better control
            val processBuilder = ProcessBuilder("/system/bin/sh", "-c", command)
            processBuilder.directory(currentDir)
            processBuilder.redirectErrorStream(false)

            val process = processBuilder.start()
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val errorReader = BufferedReader(InputStreamReader(process.errorStream))

            val output = mutableListOf<TerminalLine>()

            // Read stdout
            reader.forEachLine {
                if (it.isNotEmpty()) output.add(TerminalLine(it))
            }

            // Read stderr
            errorReader.forEachLine {
                if (it.isNotEmpty()) output.add(TerminalLine(it, LineType.ERROR))
            }

            val exitCode = process.waitFor()

            // Update current directory if cd command was successful
            if (command.trim().startsWith("cd ")) {
                val newDir = File(currentDir, command.trim().substring(3).trim())
                if (newDir.exists() && newDir.isDirectory) {
                    currentDir = newDir.canonicalFile
                    _currentDirectory.value = currentDir.absolutePath
                }
            }

            if (output.isEmpty() && exitCode != 0) {
                listOf(TerminalLine("Command exited with code $exitCode", LineType.ERROR))
            } else if (output.isEmpty() && exitCode == 0) {
                emptyList() // Command succeeded with no output
            } else {
                output
            }
        } catch (e: Exception) {
            listOf(TerminalLine("Error: ${e.message ?: "Unknown error"}", LineType.ERROR))
        }
    }

    private fun formatFileSize(size: Long): String {
        return when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> "${size / 1024} KB"
            else -> "${size / (1024 * 1024)} MB"
        }
    }

    fun clear() {
        _output.value = emptyList()
        addWelcomeMessage()
    }
}
