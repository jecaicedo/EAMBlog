package com.eam.blog.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eam.blog.data.preferences.UserPreferencesManager
import com.eam.blog.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesManager = UserPreferencesManager(application)

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesManager.currentUserFlow.collect { user ->
                _currentUser.value = user
            }
        }
    }

    fun login(user: User) {
        viewModelScope.launch {
            preferencesManager.saveUser(user)
            _currentUser.value = user
        }
    }

    fun logout() {
        viewModelScope.launch {
            preferencesManager.clearUser()
            _currentUser.value = null
        }
    }
}
