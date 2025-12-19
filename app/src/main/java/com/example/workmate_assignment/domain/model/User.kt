package com.example.workmate_assignment.domain.model

data class User(
    val id: String,
    val fullName: String,
    val thumbnailUri: String,
    val largeUri: String,
    val phone: String,
    val dobAge: Long,
    val dobDate: String,
    val nat: String,
    val gender: String,
    val title: String
)