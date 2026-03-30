package org.calcnoteai.project

import com.app.calcnoteai.AiRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AiViewModel(
    private val repository: AiRepository
) {

    private val _result = MutableStateFlow<CalculationResponse>(CalculationResponse())
    val result: StateFlow<CalculationResponse> = _result

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun generateResponse(prompt: String) {
        CoroutineScope(Dispatchers.Default).launch {
            _isLoading.value = true
            _result.value = CalculationResponse(explanation = "Generating...")
            val response = repository.getAiResponse(prompt)
            _result.value = response
            _isLoading.value = false
        }
    }
}