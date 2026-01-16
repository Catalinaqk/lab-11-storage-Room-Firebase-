package com.example.lab11

import android.app.Application

class MyApplication : Application() {
    // Lazy initialization pentru baza de date și repository
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { UserRepository(database.userDao()) }
}