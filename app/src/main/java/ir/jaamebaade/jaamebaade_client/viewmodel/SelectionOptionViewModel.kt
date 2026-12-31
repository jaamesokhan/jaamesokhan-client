package ir.jaamebaade.jaamebaade_client.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.jaamebaade.jaamebaade_client.api.JaameSokhanApiClient
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import javax.inject.Inject

@HiltViewModel
class SelectionOptionViewModel @Inject constructor(
    private val jaameSokhanApiClient: JaameSokhanApiClient,
) : ViewModel() {

    private val _apiResult = mutableStateOf("")
    val apiResult: State<String> = _apiResult


    private val _suggestions = mutableStateOf<List<String>>(emptyList())
    val suggestions: State<List<String>> = _suggestions
    private var lookupJob: Job? = null

    fun getWordMeaning(word: String, successCallBack: () -> Unit, failureCallBack: () -> Unit) {
        lookupJob?.cancel()
        _apiResult.value = ""
        _suggestions.value = emptyList()
        lookupJob = viewModelScope.launch {
            val res = jaameSokhanApiClient.getMeaning(word)
            if (res == null) {
                failureCallBack()
            } else {
                _apiResult.value = res.meaning.ifBlank { "معنی یافت نشد!" }
                _suggestions.value = res.suggestions.orEmpty().distinct().take(8)
                successCallBack()
            }
        }
    }

    fun cancelLookup() { lookupJob?.cancel() }
}
