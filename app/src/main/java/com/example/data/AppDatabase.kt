package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Entities

@Entity(tableName = "user_session")
data class UserSession(
    @PrimaryKey val id: Int = 1,
    val phoneNumber: String = "",
    val role: String = "student", // "student" | "owner"
    val isLoggedIn: Boolean = false,
    val isOnboardingComplete: Boolean = false,
    val selectedMessId: String = "", // if owner, the mess they manage
    val userName: String = "Campus Foodie",
    val userEmail: String = "",
    val dietaryPreference: String = "any", // "veg" | "non-veg" | "any"
    val hostelName: String = "Ramanujan Hostel"
)

@Entity(tableName = "messes")
data class Mess(
    @PrimaryKey val messId: String,
    val ownerId: String,
    val name: String,
    val description: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val contactNumber: String,
    val breakfastTime: String = "07:30 AM - 09:30 AM",
    val lunchTime: String = "12:30 PM - 02:30 PM",
    val dinnerTime: String = "07:30 PM - 09:30 PM",
    val cuisineTags: String, // Comma separated like "North Indian,Veg"
    val coverImageUrl: String,
    val galleryImageUrls: String, // Comma separated list
    val status: String, // "open" | "closed" | "unavail"
    val avgRating: Double = 4.0,
    val followerCount: Int = 120,
    val monthlyPrice: Int = 3000,
    val isFavorite: Boolean = false
)

@Entity(tableName = "menus")
data class Menu(
    @PrimaryKey val menuId: String, // "${messId}_${date}_${mealType}"
    val messId: String,
    val date: String, // e.g. "2023-10-25"
    val mealType: String, // "breakfast" | "lunch" | "dinner"
    val itemsJson: String, // JSON string array of items
    val status: String, // "draft" | "published"
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "feedback")
data class Feedback(
    @PrimaryKey(autoGenerate = true) val feedbackId: Int = 0,
    val messId: String,
    val studentName: String,
    val rating: Int, // 1 to 5
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val messId: String,
    val messName: String,
    val title: String,
    val body: String,
    val type: String, // "menu_update" | "alert" | "system"
    val sentAt: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

// DAOs

@Dao
interface UserSessionDao {
    @Query("SELECT * FROM user_session WHERE id = 1 LIMIT 1")
    fun getSessionFlow(): Flow<UserSession?>

    @Query("SELECT * FROM user_session WHERE id = 1 LIMIT 1")
    suspend fun getSession(): UserSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: UserSession)

    @Update
    suspend fun updateSession(session: UserSession)

    @Query("DELETE FROM user_session")
    suspend fun clearSession()
}

@Dao
interface MessDao {
    @Query("SELECT * FROM messes")
    fun getAllMessesFlow(): Flow<List<Mess>>

    @Query("SELECT * FROM messes WHERE messId = :messId LIMIT 1")
    suspend fun getMessById(messId: String): Mess?

    @Query("SELECT * FROM messes WHERE messId = :messId LIMIT 1")
    fun getMessByIdFlow(messId: String): Flow<Mess?>

    @Query("SELECT * FROM messes WHERE ownerId = :ownerId LIMIT 1")
    suspend fun getMessByOwnerId(ownerId: String): Mess?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMess(mess: Mess)

    @Update
    suspend fun updateMess(mess: Mess)

    @Query("UPDATE messes SET isFavorite = :isFav WHERE messId = :messId")
    suspend fun updateFavorite(messId: String, isFav: Boolean)
}

@Dao
interface MenuDao {
    @Query("SELECT * FROM menus WHERE messId = :messId AND date = :date")
    fun getMenusForMessAndDateFlow(messId: String, date: String): Flow<List<Menu>>

    @Query("SELECT * FROM menus WHERE messId = :messId AND date = :date AND mealType = :mealType LIMIT 1")
    suspend fun getMenuByMeal(messId: String, date: String, mealType: String): Menu?

    @Query("SELECT * FROM menus WHERE messId = :messId")
    fun getAllMenusForMessFlow(messId: String): Flow<List<Menu>>

    @Query("SELECT * FROM menus")
    fun getAllMenusFlow(): Flow<List<Menu>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMenu(menu: Menu)

    @Query("DELETE FROM menus WHERE menuId = :menuId")
    suspend fun deleteMenu(menuId: String)
}

@Dao
interface FeedbackDao {
    @Query("SELECT * FROM feedback WHERE messId = :messId ORDER BY createdAt DESC")
    fun getFeedbackForMessFlow(messId: String): Flow<List<Feedback>>

    @Query("SELECT * FROM feedback ORDER BY createdAt DESC")
    fun getAllFeedbackFlow(): Flow<List<Feedback>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(feedback: Feedback)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY sentAt DESC")
    fun getAllNotificationsFlow(): Flow<List<AppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: Int)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllAsRead()
}

// Database

@Database(
    entities = [
        UserSession::class,
        Mess::class,
        Menu::class,
        Feedback::class,
        AppNotification::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userSessionDao(): UserSessionDao
    abstract fun messDao(): MessDao
    abstract fun menuDao(): MenuDao
    abstract fun feedbackDao(): FeedbackDao
    abstract fun notificationDao(): NotificationDao
}
