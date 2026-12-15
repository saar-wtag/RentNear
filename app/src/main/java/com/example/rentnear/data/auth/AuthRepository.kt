package com.example.rentnear.data.auth

import com.example.rentnear.data.locals.AccountDao
import com.example.rentnear.data.locals.AccountEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val accountDao: AccountDao,
    private  val sessionManager: SessionManager
){
    val profileState = sessionManager.profileState
    suspend fun register(
        name: String,
        email: String,
        password: String
    ): Boolean {
        val accountExists = accountDao.findByEmail(email)
        if (accountExists != null) {
            return false
        }
        val accountData = AccountEntity(
            name = name,
            email = email,
            password = password
        )
        accountDao.insert(accountData)
        return true
    }

    suspend fun singIn(
        email: String,
        password: String
    ): Boolean {
        val userExists = accountDao.findByEmail(email)
        if (userExists == null) {
            return false
        }

        sessionManager.saveSession(userExists?.email, userExists?.name)
        return userExists.password == password
    }

    suspend fun  logOut(){
        sessionManager.deleteLoginState()
    }
}
