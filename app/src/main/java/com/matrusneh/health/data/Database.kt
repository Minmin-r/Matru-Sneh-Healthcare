package com.matrusneh.health.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

// --- Entities ---

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val pin: String,
    val name: String = "",
    val age: String = "",
    val weight: String = "",
    val height: String = "",
    val lmpDateInMillis: Long = 0L, // Last Menstrual Period
    val emergencyContact: String = ""
)

@Entity(tableName = "kick_events")
data class KickEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long
)

@Entity(tableName = "nutrition_logs")
data class NutritionLog(
    @PrimaryKey val dateStr: String, // Format: yyyy-MM-dd
    val ragi: Boolean = false,
    val greens: Boolean = false,
    val pulses: Boolean = false,
    val milk: Boolean = false,
    val fruits: Boolean = false,
    val eggs: Boolean = false,
    val waterGlasses: Int = 0
)

@Entity(tableName = "checkup_events")
data class CheckupEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateInMillis: Long,
    val type: String // "Checkup" or "Vaccination"
)

// --- DAOs ---

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM users WHERE username = :username AND pin = :pin LIMIT 1")
    suspend fun login(username: String, pin: String): User?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserById(userId: Int): Flow<User?>
    
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?
}

@Dao
interface KickDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(kickEvent: KickEvent)

    @Query("SELECT COUNT(*) FROM kick_events WHERE timestamp >= :startOfDay AND timestamp <= :endOfDay")
    fun getKicksCountForDay(startOfDay: Long, endOfDay: Long): Flow<Int>

    @Query("SELECT * FROM kick_events ORDER BY timestamp DESC")
    fun getAllKicks(): Flow<List<KickEvent>>
    
    @Query("DELETE FROM kick_events")
    suspend fun deleteAll()
}

@Dao
interface NutritionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(log: NutritionLog)

    @Query("SELECT * FROM nutrition_logs WHERE dateStr = :dateStr")
    fun getLogForDate(dateStr: String): Flow<NutritionLog?>
    
    @Query("SELECT * FROM nutrition_logs ORDER BY dateStr DESC")
    fun getAllLogs(): Flow<List<NutritionLog>>
}

@Dao
interface CheckupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: CheckupEvent)

    @Query("SELECT * FROM checkup_events WHERE dateInMillis > :currentTime ORDER BY dateInMillis ASC LIMIT 1")
    fun getNextCheckup(currentTime: Long): Flow<CheckupEvent?>
    
    @Query("SELECT * FROM checkup_events ORDER BY dateInMillis ASC")
    fun getAllCheckups(): Flow<List<CheckupEvent>>
}

// --- Database ---

@Database(entities = [User::class, KickEvent::class, NutritionLog::class, CheckupEvent::class], version = 3, exportSchema = false)
abstract class MatruSnehDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun kickDao(): KickDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun checkupDao(): CheckupDao

    companion object {
        @Volatile
        private var INSTANCE: MatruSnehDatabase? = null

        fun getDatabase(context: Context): MatruSnehDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MatruSnehDatabase::class.java,
                    "matrusneh_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// --- Repository ---

class HealthRepository(
    val userDao: UserDao,
    private val kickDao: KickDao,
    private val nutritionDao: NutritionDao,
    private val checkupDao: CheckupDao
) {
    suspend fun addKick(timestamp: Long) {
        kickDao.insert(KickEvent(timestamp = timestamp))
    }

    fun getTodayKicksCount(): Flow<Int> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfDay = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis
        return kickDao.getKicksCountForDay(startOfDay, endOfDay)
    }
    
    fun getAllKicks() = kickDao.getAllKicks()
    suspend fun resetKicks() = kickDao.deleteAll()

    suspend fun saveNutritionLog(log: NutritionLog) {
        nutritionDao.insertOrUpdate(log)
    }

    fun getNutritionLogForDate(dateStr: String): Flow<NutritionLog?> {
        return nutritionDao.getLogForDate(dateStr)
    }
    
    fun getAllNutritionLogs() = nutritionDao.getAllLogs()

    suspend fun addCheckup(dateInMillis: Long, type: String) {
        checkupDao.insert(CheckupEvent(dateInMillis = dateInMillis, type = type))
    }

    fun getNextCheckup(currentTime: Long): Flow<CheckupEvent?> {
        return checkupDao.getNextCheckup(currentTime)
    }
    
    fun getAllCheckups() = checkupDao.getAllCheckups()
}
