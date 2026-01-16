package com.example.lab11

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class UserRepository(private val userDao: UserDao) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collectionRef = firestore.collection("users")

    // Sursa de adevăr pentru UI este Room
    val allUsers: Flow<List<User>> = userDao.getAllUsers()

    // Funcția care aduce datele din Cloud în Local
    suspend fun refreshUsers() {
        try {
            val snapshot = collectionRef.get().await()
            val users = snapshot.toObjects(User::class.java)
            // Salvăm în local, iar Flow va actualiza UI-ul automat
            userDao.insertAll(users)
        } catch (e: Exception) {
            e.printStackTrace() // Tratează eroarea (ex: mod offline)
        }
    }

    // Adăugare: întâi în Cloud, apoi Local
    suspend fun addUser(user: User) {
        try {
            collectionRef.document(user.id).set(user).await()
            userDao.insertUser(user)
        } catch (e: Exception) {
            // Dacă eșuează Firestore (ex: offline), poți alege să salvezi doar local
            // și să sincronizezi mai târziu (WorkManager).
            // Pentru simplitate, aici salvăm local oricum:
            userDao.insertUser(user)
        }
    }
}