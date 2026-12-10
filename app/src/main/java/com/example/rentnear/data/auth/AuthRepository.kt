package com.example.rentnear.data.auth

import com.example.rentnear.data.locals.account.AccountDao
import com.example.rentnear.data.locals.account.AccountEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository
    @Inject
    constructor(
        private val accountDao: AccountDao,
        private val sessionManager: SessionManager,
    ) {
        val profileState = sessionManager.profileState

        suspend fun register(
            name: String,
            email: String,
            password: String,
        ): Boolean {
            val accountExists = accountDao.findByEmail(email)
            if (accountExists != null) {
                return false
            }
            val accountData =
                AccountEntity(
                    name = name,
                    email = email,
                    password = password,
                )
            accountDao.insert(accountData)
            return true
        }

        suspend fun singIn(
            email: String,
            password: String,
            isRemembered: Boolean,
        ): Boolean {
            val userExists = accountDao.findByEmail(email)
            if (userExists == null) {
                return false
            }
            // check password
            val isPasswordMatched = userExists.password == password
            if (!isPasswordMatched) {
                return false
            }

            sessionManager.saveSession(
                userExists?.email,
                userExists?.name,
                rememberMe = isRemembered,
            )
            return true
        }

        suspend fun logOut() {
            sessionManager.deleteLoginState()
        }
    }
