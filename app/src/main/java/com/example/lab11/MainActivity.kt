package com.example.lab11

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // Legătura cu ViewModel-ul
    private val userViewModel: UserViewModel by viewModels {
        UserViewModelFactory((application as MyApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // --- TEST 1: Adăugăm un utilizator nou la pornire ---
        // Generăm un nume random ca să vedem diferența la fiecare rulare
        val randomName = "User ${System.currentTimeMillis() % 1000}"
        Log.d("TEST_APP", "Incerc sa adaug utilizatorul: $randomName")

        userViewModel.addUser(randomName, "test@email.com")

        // --- TEST 2: Ascultăm schimbările din baza de date ---
        lifecycleScope.launch {
            userViewModel.users.collect { listaUtilizatori ->
                if (listaUtilizatori.isNotEmpty()) {
                    Log.d("TEST_APP", "✅ SUCCES! Lista din Room are ${listaUtilizatori.size} useri:")
                    listaUtilizatori.forEach { user ->
                        Log.d("TEST_APP", " -> ID: ${user.id} | Nume: ${user.name}")
                    }
                } else {
                    Log.d("TEST_APP", "⏳ Lista este inca goala...")
                }
            }
        }
    }
}