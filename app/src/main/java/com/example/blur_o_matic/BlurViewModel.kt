package com.example.blur_o_matic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.work.WorkInfo
import com.example.blur_o_matic.Constants.KEY_IMAGE_URI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * [BlurViewModel] holds information about the blurred image WorkRequest
 */
class BlurViewModel(private val blurRepository: BlurRepository) : ViewModel() {

    internal val blurAmount = MutableStateFlow(1)

    val blurUiState: StateFlow<BlurUiState> = MutableStateFlow(BlurUiState.Default)

    init {
        viewModelScope.launch {
            blurRepository.outputWorkInfo.collect { workInfo ->
                val outputImageUri = workInfo.outputData.getString(KEY_IMAGE_URI)

                (blurUiState as MutableStateFlow).value = when (workInfo.state) {
                    WorkInfo.State.SUCCEEDED -> BlurUiState.Complete(outputUri = outputImageUri)
                    WorkInfo.State.CANCELLED -> BlurUiState.Default
                    WorkInfo.State.FAILED -> BlurUiState.Default
                    WorkInfo.State.RUNNING -> BlurUiState.Loading
                    else -> BlurUiState.Default // ENQUEUED or BLOCKED
                }
            }
        }
    }

    /**
     * Update blur amount
     */
    fun setBlurAmount(amount: Int) {
        blurAmount.value = amount
    }

    /**
     * Call method from repository to create the WorkRequest to apply the blur
     * and save the resulting image
     * @param blurLevel The amount to blur the image
     */
    fun applyBlur(blurLevel: Int) {
        blurRepository.applyBlur(blurLevel)
    }

    /**
     * Factory for [BlurViewModel] that takes [BlurRepository] as a dependency
     */
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val blurRepository = (this[APPLICATION_KEY] as BlurApp).repository
                BlurViewModel(
                    blurRepository = blurRepository
                )
            }
        }
    }

    /**
     * Cancel any ongoing WorkRequests
     * */
    fun cancelWork() {
        blurRepository.cancelWork()
    }
}

sealed interface BlurUiState {
    object Default : BlurUiState
    object Loading : BlurUiState
    data class Complete(val outputUri: String?) : BlurUiState
}
