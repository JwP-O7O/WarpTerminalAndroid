package com.warp.terminal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TerminalViewModel(application: Application) : AndroidViewModel(application) {
    private val session = TerminalSession(application.applicationContext)

    val output: StateFlow<List<TerminalSession.TerminalLine>> = session.output
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val currentDirectory: StateFlow<String> = session.currentDirectory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    fun executeCommand(command: String) {
        viewModelScope.launch {
            session.executeCommand(command)
        }
    }

    fun clearTerminal() {
        viewModelScope.launch {
            session.clear()
        }
    }
}
