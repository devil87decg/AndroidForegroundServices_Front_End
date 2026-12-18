package edu.nus.xxandroidwalkthrough20261214.data.model

data class UserRequest(
    val fullName: String,
    val userName: String,
    val password: String? = null,
    val active: Boolean
)
