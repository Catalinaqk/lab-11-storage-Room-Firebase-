package com.example.lab11

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserViewModel(private val repository: UserRepository) : ViewModel() {

    // Convertim Flow într-un StateFlow pentru UI
    val users = repository.allUsers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Sincronizăm la pornire
        viewModelScope.launch {
            repository.refreshUsers()
        }
    }

    fun addUser(name: String, email: String) {
        val id = java.util.UUID.randomUUID().toString() // Generăm ID unic
        val newUser = User(id, name, email)

        viewModelScope.launch {
            repository.addUser(newUser)
        }
    }
}

// Factory necesar pentru a crea ViewModel-ul cu parametri
class UserViewModelFactory(private val repository: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}