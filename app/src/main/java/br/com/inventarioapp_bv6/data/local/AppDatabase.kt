package br.com.inventarioapp_bv6.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import br.com.inventarioapp_bv6.data.PasswordHasher
import br.com.inventarioapp_bv6.data.local.converter.Converters
import br.com.inventarioapp_bv6.data.local.entity.User
import br.com.inventarioapp_bv6.data.model.UserProfile
import br.com.inventarioapp_bv6.data.model.UserStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(entities = [User::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "inventario_app_db"
                )
                    .addCallback(AppDatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /**
     * Callback para preencher o banco de dados na criação (Seeding do Admin).
     */
    private class AppDatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val userDao = database.userDao()
                    prePopulateUsers(userDao)
                }
            }
        }

        /**
         * Cria o usuário administrador padrão.
         */
        private suspend fun prePopulateUsers(userDao: UserDao) {
            val adminPasswordHash = PasswordHasher.hash("@dmin@123")

            val adminUser = User(
                id = 1000,
                name = "Administrador Master",
                login = "admin",
                passwordHash = adminPasswordHash,
                profile = UserProfile.ADMINISTRADOR,
                status = UserStatus.ATIVO,
                creationDate = Calendar.getInstance().timeInMillis,
                inactivationDate = null
            )
            userDao.insert(adminUser)
        }
    }
}