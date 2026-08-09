package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EsportsRepository
import com.example.data.Match
import com.example.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class EsportsViewModel : ViewModel() {
    private val repository = EsportsRepository()

    private val _user = MutableStateFlow<UiState<User?>>(UiState.Loading)
    val user: StateFlow<UiState<User?>> = _user.asStateFlow()

    private val _matches = MutableStateFlow<UiState<List<Match>>>(UiState.Loading)
    val matches: StateFlow<UiState<List<Match>>> = _matches.asStateFlow()

    init {
        loadUser()
        loadMatches()
    }

    private fun loadUser() {
        viewModelScope.launch {
            _user.value = UiState.Loading
            val uid = repository.getCurrentUserId()
            if (uid != null) {
                val userProfile = repository.getUserProfile(uid)
                _user.value = UiState.Success(userProfile)
            } else {
                // Not logged in, but for preview we will simulate a user if Firebase is not configured
                _user.value = UiState.Success(
                    User(
                        uid = "mock123",
                        username = "ProGamer99",
                        wallet_coins = 50.0,
                        win_coins = 250.0,
                        matches_played = 42,
                        total_kills = 128,
                        amount_won = 500.0
                    )
                )
            }
        }
    }

    fun loadMatches(status: String? = null) {
        viewModelScope.launch {
            _matches.value = UiState.Loading
            try {
                repository.getMatches(status)
                    .catch { e -> 
                        _matches.value = UiState.Error(e.message ?: "Failed to load matches") 
                        // Fallback to mock data for preview if Firebase fails
                        emitMockMatches()
                    }
                    .collect { matchList ->
                        if (matchList.isEmpty()) {
                            emitMockMatches()
                        } else {
                            _matches.value = UiState.Success(matchList)
                        }
                    }
            } catch (e: Exception) {
                emitMockMatches()
            }
        }
    }
    
    private fun emitMockMatches() {
        _matches.value = UiState.Success(
            listOf(
                Match(
                    match_id = "#30948",
                    title = "BERMUDA SQUAD CLASH",
                    status = "UPCOMING",
                    entry_fee = 10.0,
                    prize_pool = 500.0,
                    per_kill = 5.0,
                    joined_count = 10,
                    max_slots = 48,
                    match_type = "FULL MAP"
                ),
                Match(
                    match_id = "#30949",
                    title = "LONE WOLF 1V1",
                    status = "ONGOING",
                    entry_fee = 20.0,
                    prize_pool = 35.0,
                    per_kill = 0.0,
                    joined_count = 2,
                    max_slots = 2,
                    match_type = "LONE WOLF"
                )
            )
        )
    }

    fun joinMatch(matchId: String, ignName: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.joinMatch(matchId, ignName)
            if (result.isSuccess) {
                loadUser() // Refresh balance
                onResult(true, "Successfully joined match!")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Failed to join")
            }
        }
    }
    
    fun requestWithdrawal(upiId: String, amount: Double, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = repository.requestWithdrawal(upiId, amount)
            if (result.isSuccess) {
                loadUser() // Refresh balance
                onResult(true, "Withdrawal request submitted!")
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Withdrawal failed")
            }
        }
    }
}
