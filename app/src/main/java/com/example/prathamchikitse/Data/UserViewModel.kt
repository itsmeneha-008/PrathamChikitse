package com.example.prathamchikitse.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.prathamchikitse.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {
    private val userDao = AppDatabase.getDatabase(application).userDao()

    private val _loginStatus = MutableStateFlow<LoginResult>(LoginResult.Idle)
    val loginStatus: StateFlow<LoginResult> = _loginStatus

    private val _registerStatus = MutableStateFlow<RegisterResult>(RegisterResult.Idle)
    val registerStatus: StateFlow<RegisterResult> = _registerStatus

    fun register(name: String, phone: String, password: String) {
        viewModelScope.launch {
            _registerStatus.value = RegisterResult.Loading
            if (userDao.isPhoneRegistered(phone)) {
                _registerStatus.value = RegisterResult.Error("Phone number already registered")
            } else {
                userDao.insertUser(User(phone, name, password))
                _registerStatus.value = RegisterResult.Success
            }
        }
    }

    fun login(phone: String, password: String) {
        viewModelScope.launch {
            _loginStatus.value = LoginResult.Loading
            val user = userDao.getUserByPhone(phone)
            if (user != null && user.password == password) {
                _loginStatus.value = LoginResult.Success(user)
            } else {
                _loginStatus.value = LoginResult.Error("Invalid phone or password")
            }
        }
    }

    fun resetStatus() {
        _loginStatus.value = LoginResult.Idle
        _registerStatus.value = RegisterResult.Idle
    }
}

sealed class LoginResult {
    object Idle : LoginResult()
    object Loading : LoginResult()
    data class Success(val user: User) : LoginResult()
    data class Error(val message: String) : LoginResult()
}

sealed class RegisterResult {
    object Idle : RegisterResult()
    object Loading : RegisterResult()
    object Success : RegisterResult()
    data class Error(val message: String) : RegisterResult()
}
