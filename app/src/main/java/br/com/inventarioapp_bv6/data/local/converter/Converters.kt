package br.com.inventarioapp_bv6.data.local.converter

import androidx.room.TypeConverter
import br.com.inventarioapp_bv6.data.model.UserProfile
import br.com.inventarioapp_bv6.data.model.UserStatus

class Converters {
    // Conversão de UserProfile
    @TypeConverter
    fun fromUserProfile(profile: UserProfile): String { return profile.name }
    @TypeConverter
    fun toUserProfile(profile: String): UserProfile { return UserProfile.valueOf(profile) }

    // Conversão de UserStatus
    @TypeConverter
    fun fromUserStatus(status: UserStatus): String { return status.name }
    @TypeConverter
    fun toUserStatus(status: String): UserStatus { return UserStatus.valueOf(status) }

    // CORREÇÃO FINAL: Mantemos APENAS UMA FUNÇÃO para a conversão de Long?
    // O Room trata Long? para Long? automaticamente, mas se precisamos de UMA para
    // satisfazer a anotação @TypeConverters, esta é a forma mais limpa.
    @TypeConverter
    fun fromTimestamp(value: Long?): Long? { return value }
}