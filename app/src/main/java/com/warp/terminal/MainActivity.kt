package com.warp.terminal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.io.File

/**
 * Main activity that hosts the terminal UI using Jetpack Compose.
 */
class MainActivity : ComponentActivity() {
    private val viewModel: TerminalViewModel by viewModels {
        TerminalViewModelFactory(filesDir)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            WarpTerminalTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TerminalScreen(viewModel)
                }
            }
        }
    }
}

/**
 * Factory for creating TerminalViewModel with custom parameters.
 */
class TerminalViewModelFactory(private val filesDir: File) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TerminalViewModel::class.java)) {
            return TerminalViewModel(filesDir) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@Composable
fun WarpTerminalTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = Color(0xFF89F8C7),
        onPrimary = Color(0xFF002114),
        background = Color(0xFF1A1A1A),
        onBackground = Color(0xFFE0E0E0),
        surface = Color(0xFF212121),
        onSurface = Color(0xFFE0E0E0)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalScreen(viewModel: TerminalViewModel) {
    val output by viewModel.output.collectAsStateWithLifecycle()
    val currentInput by viewModel.currentInput.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Auto-scroll to bottom when output changes
    LaunchedEffect(output.size) {
        if (output.isNotEmpty()) {
            listState.animateScrollToItem(output.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A1A))
            .padding(16.dp)
    ) {
        // Terminal output
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(output) { line ->
                TerminalLineView(line)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input field
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = currentInput,
                onValueChange = { viewModel.updateInput(it) },
                modifier = Modifier.weight(1f),
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = Color(0xFFE0E0E0)
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF89F8C7),
                    unfocusedBorderColor = Color(0xFF555555),
                    cursorColor = Color(0xFF89F8C7),
                    focusedTextColor = Color(0xFFE0E0E0),
                    unfocusedTextColor = Color(0xFFE0E0E0)
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        viewModel.executeCommand()
                    }
                ),
                placeholder = {
                    Text(
                        text = "Enter command...",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        color = Color(0xFF777777)
                    )
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { viewModel.executeCommand() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF89F8C7),
                    contentColor = Color(0xFF002114)
                )
            ) {
                Text("Execute")
            }
        }
    }
}

@Composable
fun TerminalLineView(line: TerminalLine) {
    Text(
        text = line.text,
        fontFamily = FontFamily.Monospace,
        fontSize = 14.sp,
        color = getTerminalColor(line.color),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    )
}

@Composable
fun getTerminalColor(color: TerminalColor): Color {
    return when (color) {
        TerminalColor.DEFAULT -> Color(0xFFE0E0E0)
        TerminalColor.RED -> Color(0xFFFF5555)
        TerminalColor.GREEN -> Color(0xFF50FA7B)
        TerminalColor.BLUE -> Color(0xFF8BE9FD)
        TerminalColor.YELLOW -> Color(0xFFF1FA8C)
        TerminalColor.CYAN -> Color(0xFF8BE9FD)
        TerminalColor.MAGENTA -> Color(0xFFFF79C6)
        TerminalColor.WHITE -> Color(0xFFFFFFFF)
    }
}
