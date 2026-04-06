package com.example.earningquick.model

data class UserModel(
    val name: String = "",
    val email: String = "",
    val age: String = "",
    val gender: String = "",
    var isEditable: Boolean = false,
    val profileImage: String = ""
)