package com.matrusneh.health.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.matrusneh.health.data.*
import com.matrusneh.health.worker.ReminderWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class HealthViewModel(application: Application) : AndroidViewModel(application) {

    val repository: HealthRepository
    private val workManager = WorkManager.getInstance(application)
    val sessionManager = SessionManager(application)

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    // --- Nutrition ---
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val todayDateStr = dateFormat.format(Date())

    private val _todayNutrition = MutableStateFlow(NutritionLog(dateStr = todayDateStr))
    val todayNutrition: StateFlow<NutritionLog> = _todayNutrition

    init {
        val database = MatruSnehDatabase.getDatabase(application)
        repository = HealthRepository(
            database.userDao(),
            database.kickDao(),
            database.nutritionDao(),
            database.checkupDao()
        )
        // Restore session
        val savedUserId = sessionManager.getUserId()
        if (savedUserId != -1) {
            viewModelScope.launch {
                repository.userDao.getUserById(savedUserId).collect { user ->
                    _currentUser.value = user
                }
            }
        }
        // Load today's nutrition log
        loadTodayNutritionLog()
    }

    // --- Kick Counter ---
    val todayKicks: StateFlow<Int> = repository.getTodayKicksCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
        
    val allKicks: StateFlow<List<KickEvent>> = repository.getAllKicks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var lastKickTime = 0L

    fun addKick() {
        val currentTime = System.currentTimeMillis()
        // Debounce: ignore taps within 2 seconds
        if (currentTime - lastKickTime > 2000) {
            lastKickTime = currentTime
            viewModelScope.launch {
                repository.addKick(currentTime)
            }
        }
    }
    
    fun resetKicks() {
        viewModelScope.launch {
            repository.resetKicks()
        }
    }

    // --- Nutrition ---
    
    val allNutritionLogs: StateFlow<List<NutritionLog>> = repository.getAllNutritionLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun loadTodayNutritionLog() {
        viewModelScope.launch {
            repository.getNutritionLogForDate(todayDateStr).collect { log ->
                if (log != null) {
                    _todayNutrition.value = log
                }
            }
        }
    }

    fun updateNutrition(
        ragi: Boolean? = null,
        greens: Boolean? = null,
        pulses: Boolean? = null,
        milk: Boolean? = null,
        fruits: Boolean? = null,
        eggs: Boolean? = null
    ) {
        val current = _todayNutrition.value
        val updated = current.copy(
            ragi = ragi ?: current.ragi,
            greens = greens ?: current.greens,
            pulses = pulses ?: current.pulses,
            milk = milk ?: current.milk,
            fruits = fruits ?: current.fruits,
            eggs = eggs ?: current.eggs
        )
        viewModelScope.launch {
            repository.saveNutritionLog(updated)
            _todayNutrition.value = updated
        }
    }

    fun logWater() {
        val current = _todayNutrition.value
        if (current.waterGlasses < 8) {
            val updated = current.copy(waterGlasses = current.waterGlasses + 1)
            viewModelScope.launch {
                repository.saveNutritionLog(updated)
                _todayNutrition.value = updated
            }
        }
    }

    // --- Checkups ---
    val nextCheckup: StateFlow<CheckupEvent?> = repository.getNextCheckup(System.currentTimeMillis())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
        
    val allCheckups: StateFlow<List<CheckupEvent>> = repository.getAllCheckups()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun scheduleCheckup(dateInMillis: Long, type: String) {
        viewModelScope.launch {
            repository.addCheckup(dateInMillis, type)
            scheduleNotification(dateInMillis, type)
        }
    }

    private fun scheduleNotification(targetDateInMillis: Long, type: String) {
        // Schedule notification 1 day before for Checkup, on the day for Vaccination
        val notifyTime = if (type == "Vaccination") {
            targetDateInMillis
        } else {
            targetDateInMillis - TimeUnit.DAYS.toMillis(1)
        }

        val delay = notifyTime - System.currentTimeMillis()
        if (delay > 0) {
            val data = Data.Builder()
                .putString("TYPE", type)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .build()

            workManager.enqueue(workRequest)
        }
    }

    // --- Authentication & Profile ---
    fun login(username: String, pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val user = repository.userDao.login(username, pin)
            if (user != null) {
                sessionManager.saveUserId(user.id)
                _currentUser.value = user
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun register(username: String, pin: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val existing = repository.userDao.getUserByUsername(username)
            if (existing == null) {
                val newUser = User(username = username, pin = pin)
                val id = repository.userDao.insertUser(newUser)
                sessionManager.saveUserId(id.toInt())
                val insertedUser = repository.userDao.getUserByUsername(username)
                _currentUser.value = insertedUser
                onResult(true)
            } else {
                onResult(false) // Username exists
            }
        }
    }

    fun updateProfile(name: String, age: String, weight: String, height: String, lmpDateInMillis: Long, emergencyContact: String) {
        viewModelScope.launch {
            _currentUser.value?.let { user ->
                val updatedUser = user.copy(
                    name = name,
                    age = age,
                    weight = weight,
                    height = height,
                    lmpDateInMillis = lmpDateInMillis,
                    emergencyContact = emergencyContact
                )
                repository.userDao.updateUser(updatedUser)
                _currentUser.value = updatedUser
            }
        }
    }

    fun logout() {
        sessionManager.clearSession()
        _currentUser.value = null
    }
}
