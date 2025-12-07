package com.warp.terminal

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Manages a terminal session including command history and working directory.
 */
class TerminalSession(private val filesDir: File) {
    private val _currentDirectory = MutableStateFlow(filesDir.absolutePath)
    val currentDirectory: StateFlow<String> = _currentDirectory.asStateFlow()

    private val _output = MutableStateFlow<List<TerminalLine>>(emptyList())
    val output: StateFlow<List<TerminalLine>> = _output.asStateFlow()

    private val commandHistory = mutableListOf<String>()
    private var historyIndex = -1

    init {
        // Ensure the files directory exists
        filesDir.mkdirs()
        addOutput(TerminalLine("Welcome to Warp Terminal", TerminalColor.GREEN))
        addOutput(TerminalLine("Type 'help' to see available commands", TerminalColor.CYAN))
    }

    /**
     * Execute a command and update the output.
     */
    fun executeCommand(command: String) {
        if (command.isBlank()) {
            addPrompt()
            return
        }

        // Add command to history
        commandHistory.add(command)
        historyIndex = commandHistory.size

        // Display the command with prompt
        addOutput(TerminalLine("${getCurrentPrompt()} $command", TerminalColor.DEFAULT))

        // Parse and execute command
        val result = parseAndExecute(command.trim())
        result.forEach { addOutput(it) }

        // Add next prompt
        addPrompt()
    }

    private fun parseAndExecute(command: String): List<TerminalLine> {
        val parts = command.split(" ").filter { it.isNotEmpty() }
        if (parts.isEmpty()) return emptyList()

        val cmd = parts[0].lowercase()
        val args = parts.drop(1)

        return when (cmd) {
            "help" -> executeHelp()
            "ls" -> executeLs(args)
            "cd" -> executeCd(args)
            "pwd" -> executePwd()
            "cat" -> executeCat(args)
            "mkdir" -> executeMkdir(args)
            "rm" -> executeRm(args)
            "echo" -> executeEcho(args)
            "clear" -> executeClear()
            "touch" -> executeTouch(args)
            else -> listOf(TerminalLine("Command not found: $cmd", TerminalColor.RED))
        }
    }

    private fun executeHelp(): List<TerminalLine> {
        return listOf(
            TerminalLine("Available commands:", TerminalColor.CYAN),
            TerminalLine("  ls [path]        - List directory contents", TerminalColor.DEFAULT),
            TerminalLine("  cd <path>        - Change directory", TerminalColor.DEFAULT),
            TerminalLine("  pwd              - Print working directory", TerminalColor.DEFAULT),
            TerminalLine("  cat <file>       - Display file contents", TerminalColor.DEFAULT),
            TerminalLine("  mkdir <dir>      - Create directory", TerminalColor.DEFAULT),
            TerminalLine("  rm <file/dir>    - Remove file or directory", TerminalColor.DEFAULT),
            TerminalLine("  echo <text>      - Display text", TerminalColor.DEFAULT),
            TerminalLine("  touch <file>     - Create empty file", TerminalColor.DEFAULT),
            TerminalLine("  clear            - Clear screen", TerminalColor.DEFAULT),
            TerminalLine("  help             - Show this help", TerminalColor.DEFAULT)
        )
    }

    private fun executeLs(args: List<String>): List<TerminalLine> {
        val targetPath = if (args.isEmpty()) {
            _currentDirectory.value
        } else {
            resolvePath(args[0])
        }

        val dir = File(targetPath)
        if (!dir.exists()) {
            return listOf(TerminalLine("ls: cannot access '$targetPath': No such file or directory", TerminalColor.RED))
        }

        if (!dir.isDirectory) {
            return listOf(TerminalLine(dir.name, TerminalColor.DEFAULT))
        }

        val files = dir.listFiles()?.sortedBy { it.name } ?: emptyList()
        if (files.isEmpty()) {
            return emptyList()
        }

        return files.map { file ->
            val color = if (file.isDirectory) TerminalColor.BLUE else TerminalColor.DEFAULT
            TerminalLine(file.name, color)
        }
    }

    private fun executeCd(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            _currentDirectory.value = filesDir.absolutePath
            return emptyList()
        }

        val targetPath = resolvePath(args[0])
        val dir = File(targetPath)

        if (!dir.exists()) {
            return listOf(TerminalLine("cd: no such file or directory: ${args[0]}", TerminalColor.RED))
        }

        if (!dir.isDirectory) {
            return listOf(TerminalLine("cd: not a directory: ${args[0]}", TerminalColor.RED))
        }

        // Already validated in resolvePath with canonicalPath
        _currentDirectory.value = dir.absolutePath
        return emptyList()
    }

    private fun executePwd(): List<TerminalLine> {
        return listOf(TerminalLine(_currentDirectory.value, TerminalColor.DEFAULT))
    }

    private fun executeCat(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            return listOf(TerminalLine("cat: missing file operand", TerminalColor.RED))
        }

        val filePath = resolvePath(args[0])
        val file = File(filePath)

        if (!file.exists()) {
            return listOf(TerminalLine("cat: ${args[0]}: No such file or directory", TerminalColor.RED))
        }

        if (file.isDirectory) {
            return listOf(TerminalLine("cat: ${args[0]}: Is a directory", TerminalColor.RED))
        }

        return try {
            file.readLines().map { TerminalLine(it, TerminalColor.DEFAULT) }
        } catch (e: Exception) {
            listOf(TerminalLine("cat: ${args[0]}: ${e.message}", TerminalColor.RED))
        }
    }

    private fun executeMkdir(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            return listOf(TerminalLine("mkdir: missing operand", TerminalColor.RED))
        }

        val dirPath = resolvePath(args[0])
        val dir = File(dirPath)

        // Already validated in resolvePath with canonicalPath
        return if (dir.exists()) {
            listOf(TerminalLine("mkdir: cannot create directory '${args[0]}': File exists", TerminalColor.RED))
        } else if (dir.mkdirs()) {
            listOf(TerminalLine("Directory created: ${args[0]}", TerminalColor.GREEN))
        } else {
            listOf(TerminalLine("mkdir: cannot create directory '${args[0]}'", TerminalColor.RED))
        }
    }

    private fun executeRm(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            return listOf(TerminalLine("rm: missing operand", TerminalColor.RED))
        }

        val filePath = resolvePath(args[0])
        val file = File(filePath)

        // Already validated in resolvePath, but double-check for safety
        if (!file.canonicalPath.startsWith(filesDir.canonicalPath)) {
            return listOf(TerminalLine("rm: permission denied: ${args[0]}", TerminalColor.RED))
        }

        if (!file.exists()) {
            return listOf(TerminalLine("rm: cannot remove '${args[0]}': No such file or directory", TerminalColor.RED))
        }

        // For directories, check if they're empty or provide warning
        if (file.isDirectory && file.listFiles()?.isNotEmpty() == true) {
            val fileCount = file.listFiles()?.size ?: 0
            // Recursively delete but provide feedback
            return if (file.deleteRecursively()) {
                listOf(
                    TerminalLine("Removed directory '${args[0]}' with $fileCount item(s)", TerminalColor.YELLOW)
                )
            } else {
                listOf(TerminalLine("rm: cannot remove '${args[0]}'", TerminalColor.RED))
            }
        }

        return if (file.delete()) {
            listOf(TerminalLine("Removed: ${args[0]}", TerminalColor.GREEN))
        } else {
            listOf(TerminalLine("rm: cannot remove '${args[0]}'", TerminalColor.RED))
        }
    }

    private fun executeEcho(args: List<String>): List<TerminalLine> {
        return listOf(TerminalLine(args.joinToString(" "), TerminalColor.DEFAULT))
    }

    private fun executeTouch(args: List<String>): List<TerminalLine> {
        if (args.isEmpty()) {
            return listOf(TerminalLine("touch: missing file operand", TerminalColor.RED))
        }

        val filePath = resolvePath(args[0])
        val file = File(filePath)

        // Already validated in resolvePath with canonicalPath
        return try {
            if (file.exists()) {
                file.setLastModified(System.currentTimeMillis())
                emptyList()
            } else {
                file.parentFile?.mkdirs()
                file.createNewFile()
                listOf(TerminalLine("File created: ${args[0]}", TerminalColor.GREEN))
            }
        } catch (e: Exception) {
            listOf(TerminalLine("touch: cannot touch '${args[0]}': ${e.message}", TerminalColor.RED))
        }
    }

    private fun executeClear(): List<TerminalLine> {
        _output.value = emptyList()
        addOutput(TerminalLine("Welcome to Warp Terminal", TerminalColor.GREEN))
        return emptyList()
    }

    private fun resolvePath(path: String): String {
        val resolved = when {
            path.startsWith("/") -> {
                // Absolute path (restricted to filesDir)
                File(filesDir, path.removePrefix("/"))
            }
            path == "~" -> filesDir
            path.startsWith("~/") -> {
                File(filesDir, path.removePrefix("~/"))
            }
            path == ".." -> {
                File(_currentDirectory.value).parentFile ?: File(_currentDirectory.value)
            }
            path.startsWith("../") -> {
                File(File(_currentDirectory.value).parentFile ?: File(_currentDirectory.value), path.removePrefix("../"))
            }
            path == "." -> File(_currentDirectory.value)
            path.startsWith("./") -> {
                File(_currentDirectory.value, path.removePrefix("./"))
            }
            else -> {
                // Relative path
                File(_currentDirectory.value, path)
            }
        }
        
        // Use canonical path to resolve all symbolic links and ".." references
        // and ensure the path is within the allowed directory
        return try {
            val canonicalPath = resolved.canonicalPath
            val allowedPath = filesDir.canonicalPath
            if (canonicalPath.startsWith(allowedPath)) {
                canonicalPath
            } else {
                // Path escapes sandbox, return current directory
                _currentDirectory.value
            }
        } catch (e: Exception) {
            // If canonicalization fails, return current directory
            _currentDirectory.value
        }
    }

    private fun getCurrentPrompt(): String {
        val relativePath = _currentDirectory.value.removePrefix(filesDir.absolutePath).ifEmpty { "/" }
        return "warp:$relativePath$"
    }

    private fun addPrompt() {
        addOutput(TerminalLine(getCurrentPrompt(), TerminalColor.GREEN, isPrompt = true))
    }

    private fun addOutput(line: TerminalLine) {
        _output.value = _output.value + line
    }

    fun getCommandHistory(): List<String> = commandHistory.toList()

    fun getPreviousCommand(): String? {
        if (historyIndex > 0) {
            historyIndex--
            return commandHistory[historyIndex]
        }
        return null
    }

    fun getNextCommand(): String? {
        if (historyIndex < commandHistory.size - 1) {
            historyIndex++
            return commandHistory[historyIndex]
        }
        historyIndex = commandHistory.size
        return ""
    }
}

/**
 * Represents a line of terminal output with color information.
 */
data class TerminalLine(
    val text: String,
    val color: TerminalColor = TerminalColor.DEFAULT,
    val isPrompt: Boolean = false
)

/**
 * Available terminal colors for output.
 */
enum class TerminalColor {
    DEFAULT,
    RED,
    GREEN,
    BLUE,
    YELLOW,
    CYAN,
    MAGENTA,
    WHITE
}
