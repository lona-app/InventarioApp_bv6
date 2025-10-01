package br.com.inventarioapp_bv6.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import br.com.inventarioapp_bv6.data.model.UserProfile
import br.com.inventarioapp_bv6.data.model.UserStatus

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val login: String,
    val passwordHash: String,
    val profile: UserProfile,
    val status: UserStatus,
    val creationDate: Long,
    val inactivationDate: Long? // Deve ser nullable para permitir reativação
)