package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.Content
import com.example.network.GenerateContentRequest
import com.example.network.Part
import com.example.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.BuildConfig

data class ChatMessage(val text: String, val isUser: Boolean)

data class AITutorUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage("Hello! I am your Java AI Mentor. How can I help you today?", false)
    ),
    val isLoading: Boolean = false
)

class AITutorViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AITutorUiState())
    val uiState: StateFlow<AITutorUiState> = _uiState.asStateFlow()

    fun sendMessage(text: String) {
        _uiState.update { it.copy(
            messages = it.messages + ChatMessage(text, true),
            isLoading = true
        )}

        viewModelScope.launch {
            try {
                // Construct conversation history for Gemini API
                // Filter out the initial greeting to ensure alternating user/model pattern starting with user
                val contents = _uiState.value.messages.filter { 
                    !it.text.startsWith("Hello! I am your Java AI Mentor")
                }.map { msg ->
                    Content(
                        parts = listOf(Part(text = msg.text)), 
                        role = if (msg.isUser) "user" else "model"
                    )
                }

                val systemInstruction = Content(
                    parts = listOf(Part(text = "You are an expert Java coding mentor called JavaLab AI. Explain Java concepts from beginner to advanced. Explain code line-by-line, find bugs, suggest improvements. Give hints instead of full solutions unless requested. Be concise and friendly."))
                )

                val request = GenerateContentRequest(
                    contents = contents,
                    systemInstruction = systemInstruction
                )
                val response = RetrofitClient.service.generateContent(BuildConfig.GEMINI_API_KEY, request)
                val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "I am not sure how to answer that."
                
                _uiState.update { it.copy(
                    messages = it.messages + ChatMessage(replyText, false),
                    isLoading = false
                )}
            } catch (e: Exception) {
                _uiState.update { it.copy(
                    messages = it.messages + ChatMessage("Error: ${e.message}", false),
                    isLoading = false
                )}
            }
        }
    }
}
