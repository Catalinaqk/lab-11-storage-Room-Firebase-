package com.example.lab11

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String, // ID-ul va fi același cu cel din Firestore
    val name: String,
    val email: String
) {
    // Constructor gol necesar pentru Firestore deserialization
    constructor() : this("", "", "")
}