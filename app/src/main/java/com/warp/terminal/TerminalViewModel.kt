package com.warp.terminal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * ViewModel for managing terminal state using MVVM pattern.
 */
class TerminalViewModel(filesDir: File) : ViewModel() {
    private val session = TerminalSession(filesDir)

    private val _currentInput = MutableStateFlow("")
    val currentInput: StateFlow<String> = _currentInput.asStateFlow()

    val output: StateFlow<List<TerminalLine>> = session.output
    val currentDirectory: StateFlow<String> = session.currentDirectory

    /**
     * Update the current input text.
     */
    fun updateInput(input: String) {
        _currentInput.value = input
    }

    /**
     * Execute the current command.
     */
    fun executeCommand() {
        val command = _currentInput.value
        viewModelScope.launch {
            session.executeCommand(command)
            _currentInput.value = ""
        }
    }

    /**
     * Get previous command from history.
     */
    fun navigateHistoryUp() {
        session.getPreviousCommand()?.let { command ->
            _currentInput.value = command
        }
    }

    /**
     * Get next command from history.
     */
    fun navigateHistoryDown() {
        session.getNextCommand()?.let { command ->
            _currentInput.value = command
        }
    }

    /**
     * Clear the current input.
     */
    fun clearInput() {
        _currentInput.value = ""
    }
}
