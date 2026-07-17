package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlaygroundUiState(
    val code: String = "public class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello World!\");\n    }\n}",
    val output: String = "",
    val isRunning: Boolean = false,
    val isError: Boolean = false
)

class PlaygroundViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PlaygroundUiState())
    val uiState: StateFlow<PlaygroundUiState> = _uiState.asStateFlow()

    fun updateCode(newCode: String) {
        _uiState.update { it.copy(code = newCode) }
    }

    fun runCode() {
        _uiState.update { it.copy(isRunning = true, output = "", isError = false) }
        
        viewModelScope.launch {
            // Simulate compilation and execution delay
            delay(1500)
            
            // Very simple mock execution logic
            val code = _uiState.value.code
            if (!code.contains("class Main")) {
                _uiState.update { it.copy(
                    isRunning = false, 
                    isError = true,
                    output = "Error: public class Main not found."
                )}
                return@launch
            }
            if (!code.contains("public static void main")) {
                _uiState.update { it.copy(
                    isRunning = false, 
                    isError = true,
                    output = "Error: main method not found."
                )}
                return@launch
            }
            
            // Mocking a successful execution
            val outputMock = if (code.contains("System.out.println")) {
                // Extract whatever is in System.out.println
                try {
                    val startIndex = code.indexOf("System.out.println(\"") + 20
                    val endIndex = code.indexOf("\")", startIndex)
                    if (startIndex > 20 && endIndex > startIndex) {
                        code.substring(startIndex, endIndex)
                    } else {
                        "Hello World!"
                    }
                } catch (e: Exception) {
                    "Hello World!"
                }
            } else {
                "Process finished with exit code 0."
            }

            _uiState.update { it.copy(
                isRunning = false,
                isError = false,
                output = outputMock
            )}
        }
    }
}
