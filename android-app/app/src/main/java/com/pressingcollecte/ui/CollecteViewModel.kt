package com.pressingcollecte.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pressingcollecte.data.AuthRequest
import com.pressingcollecte.data.AuthResponse
import com.pressingcollecte.data.PickupRequestPayload
import com.pressingcollecte.data.PickupRequestSummary
import com.pressingcollecte.data.PressingRepository
import com.pressingcollecte.data.RegisterRequest
import kotlinx.coroutines.launch

class CollecteViewModel(private val repository: PressingRepository) : ViewModel() {
    private val _authState = MutableLiveData<AuthResponse?>()
    val authState: LiveData<AuthResponse?> = _authState

    private val _requests = MutableLiveData<List<PickupRequestSummary>>()
    val requests: LiveData<List<PickupRequestSummary>> = _requests

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun register(payload: RegisterRequest) {
        _loading.value = true
        viewModelScope.launch {
            runCatching { repository.register(payload) }
                .onSuccess { _authState.postValue(it) }
                .onFailure { _error.postValue(it.message) }
            _loading.postValue(false)
        }
    }

    fun login(payload: AuthRequest) {
        _loading.value = true
        viewModelScope.launch {
            runCatching { repository.login(payload) }
                .onSuccess { _authState.postValue(it) }
                .onFailure { _error.postValue(it.message) }
            _loading.postValue(false)
        }
    }

    fun submitPickup(token: String, payload: PickupRequestPayload) {
        _loading.value = true
        viewModelScope.launch {
            runCatching { repository.submitPickup(token, payload) }
                .onSuccess { _requests.postValue(listOf(it)) }
                .onFailure { _error.postValue(it.message) }
            _loading.postValue(false)
        }
    }

    fun refreshRequests(token: String) {
        _loading.value = true
        viewModelScope.launch {
            runCatching { repository.refreshRequests(token) }
                .onSuccess { _requests.postValue(it) }
                .onFailure { _error.postValue(it.message) }
            _loading.postValue(false)
        }
    }
}
