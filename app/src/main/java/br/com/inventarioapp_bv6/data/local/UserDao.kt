package br.com.inventarioapp_bv6.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import br.com.inventarioapp_bv6.data.local.entity.User

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE login = :loginOrIdString OR id = :userIdLong LIMIT 1")
    suspend fun getUserByLoginOrId(loginOrIdString: String, userIdLong: Long): User?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): User?

    @Query("SELECT * FROM users ORDER BY id ASC")
    suspend fun getAllUsers(): List<User>

    @Query("SELECT COALESCE(MAX(id), 1000) FROM users")
    suspend fun getMaxUserId(): Long

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int
}