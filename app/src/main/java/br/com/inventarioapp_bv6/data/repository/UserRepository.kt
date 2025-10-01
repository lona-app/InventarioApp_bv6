package br.com.inventarioapp_bv6.data.repository

import br.com.inventarioapp_bv6.data.local.UserDao
import br.com.inventarioapp_bv6.data.local.entity.User

class UserRepository(private val userDao: UserDao) {

    suspend fun authenticateUserByLoginOrId(loginOrIdString: String): User? {
        val idAsLong = loginOrIdString.toLongOrNull() ?: 0L

        return userDao.getUserByLoginOrId(loginOrIdString.lowercase(), idAsLong)
    }

    suspend fun getUserById(userId: Long): User? {
        return userDao.getUserById(userId)
    }

    suspend fun getAllUsers(): List<User> {
        return userDao.getAllUsers()
    }

    suspend fun getLastUserId(): Long {
        return userDao.getMaxUserId()
    }

    suspend fun insertUser(user: User): Long {
        return userDao.insert(user)
    }
}