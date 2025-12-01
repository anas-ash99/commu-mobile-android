package com.commu.mobile.presentaion.viewmodel

import androidx.lifecycle.ViewModel
import com.commu.mobile.data.repository.UserRepository
import com.commu.mobile.data.db.Data.loggedInUser
import com.commu.mobile.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {


    val allUsers = userRepository.getAllUsers()

    var loggedUser: User? = userRepository.getLoggedInUser()

    init {
        loggedInUser = loggedUser
    }
    fun saveUser(user: User){
        userRepository.saveUser(user)
        loggedUser = user
        loggedInUser = user
    }


}