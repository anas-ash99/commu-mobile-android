package com.commu.mobile.presentation.state

import com.commu.mobile.model.User

data class MainScreenState(
    val loggedInUser: User? = null,
    val isUserLoading: Boolean = false,
    val allUsers: List<User> = emptyList()
)
