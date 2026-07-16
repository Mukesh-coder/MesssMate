package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// Simple model representing a single dish in a menu
data class MenuItem(
    val name: String,
    val isVeg: Boolean,
    val category: String, // "Main Course", "Beverages", "Specials"
    val price: Int
)

class Repository(val db: AppDatabase) {

    val sessionFlow: Flow<UserSession?> = db.userSessionDao().getSessionFlow()
    val allMessesFlow: Flow<List<Mess>> = db.messDao().getAllMessesFlow()
    val allNotificationsFlow: Flow<List<AppNotification>> = db.notificationDao().getAllNotificationsFlow()
    val allFeedbackFlow: Flow<List<Feedback>> = db.feedbackDao().getAllFeedbackFlow()

    // Date formatter
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun getTodayDateString(): String {
        return dateFormatter.format(Calendar.getInstance().time)
    }

    fun getFutureDateString(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return dateFormatter.format(cal.time)
    }

    suspend fun getCurrentSession(): UserSession {
        var s = db.userSessionDao().getSession()
        if (s == null) {
            s = UserSession(isLoggedIn = false, isOnboardingComplete = false)
            db.userSessionDao().insertSession(s)
        }
        return s
    }

    suspend fun saveSession(session: UserSession) {
        db.userSessionDao().insertSession(session)
    }

    suspend fun clearSession() {
        db.userSessionDao().insertSession(UserSession(isLoggedIn = false))
    }

    fun getMessByIdFlow(messId: String): Flow<Mess?> = db.messDao().getMessByIdFlow(messId)

    suspend fun getMessById(messId: String): Mess? = db.messDao().getMessById(messId)

    suspend fun getMessByOwnerId(ownerId: String): Mess? = db.messDao().getMessByOwnerId(ownerId)

    suspend fun getMenuByMeal(messId: String, date: String, mealType: String): Menu? =
        db.menuDao().getMenuByMeal(messId, date, mealType)

    suspend fun insertMess(mess: Mess) {
        db.messDao().insertMess(mess)
        FirebaseManager.syncMessToFirebase(mess)
    }

    suspend fun updateMess(mess: Mess) {
        db.messDao().updateMess(mess)
        FirebaseManager.syncMessToFirebase(mess)
    }

    suspend fun toggleFavorite(messId: String, isFav: Boolean) {
        db.messDao().updateFavorite(messId, isFav)
    }

    fun getMenusForMessAndDate(messId: String, date: String): Flow<List<Menu>> {
        return db.menuDao().getMenusForMessAndDateFlow(messId, date)
    }

    fun getAllMenusForMessFlow(messId: String): Flow<List<Menu>> {
        return db.menuDao().getAllMenusForMessFlow(messId)
    }

    fun getAllMenusFlow(): Flow<List<Menu>> {
        return db.menuDao().getAllMenusFlow()
    }

    suspend fun publishMenu(messId: String, date: String, mealType: String, items: List<MenuItem>) {
        val menuId = "${messId}_${date}_${mealType}"
        val menu = Menu(
            menuId = menuId,
            messId = messId,
            date = date,
            mealType = mealType,
            itemsJson = itemsToJson(items),
            status = "published"
        )
        db.menuDao().insertMenu(menu)
        FirebaseManager.syncMenuToFirebase(menu)

        // Trigger an in-app notification when a followed mess publishes a menu
        val mess = db.messDao().getMessById(messId)
        if (mess != null) {
            db.notificationDao().insertNotification(
                AppNotification(
                    messId = messId,
                    messName = mess.name,
                    title = "${mess.name} updated ${mealType} menu",
                    body = "\"${items.firstOrNull()?.name ?: ""} and other items published for today's specials.\"",
                    type = "menu_update"
                )
            )
        }
    }

    suspend fun saveMenuAsDraft(messId: String, date: String, mealType: String, items: List<MenuItem>) {
        val menuId = "${messId}_${date}_${mealType}"
        val menu = Menu(
            menuId = menuId,
            messId = messId,
            date = date,
            mealType = mealType,
            itemsJson = itemsToJson(items),
            status = "draft"
        )
        db.menuDao().insertMenu(menu)
        FirebaseManager.syncMenuToFirebase(menu)
    }

    suspend fun deleteMenu(menuId: String) {
        db.menuDao().deleteMenu(menuId)
    }

    fun getFeedbackForMess(messId: String): Flow<List<Feedback>> {
        return db.feedbackDao().getFeedbackForMessFlow(messId)
    }

    suspend fun submitFeedback(messId: String, studentName: String, rating: Int, comment: String) {
        val feedback = Feedback(
            messId = messId,
            studentName = studentName,
            rating = rating,
            comment = comment
        )
        db.feedbackDao().insertFeedback(feedback)
    }

    suspend fun markAllNotificationsRead() {
        db.notificationDao().markAllAsRead()
    }

    suspend fun markNotificationRead(id: Int) {
        db.notificationDao().markAsRead(id)
    }

    // Helper functions for JSON conversions
    fun itemsToJson(items: List<MenuItem>): String {
        val arr = JSONArray()
        for (item in items) {
            val obj = JSONObject()
            obj.put("name", item.name)
            obj.put("isVeg", item.isVeg)
            obj.put("category", item.category)
            obj.put("price", item.price)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun jsonToItems(json: String): List<MenuItem> {
        if (json.isEmpty()) return emptyList()
        val list = mutableListOf<MenuItem>()
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    MenuItem(
                        name = obj.getString("name"),
                        isVeg = obj.getBoolean("isVeg"),
                        category = obj.getString("category"),
                        price = obj.getInt("price")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    // Pre-populates the database with delicious sample data if empty
    suspend fun prePopulateIfNeeded() {
        val currentMesses = db.messDao().getAllMessesFlow().first()
        if (currentMesses.isNotEmpty()) return

        // Insert initial messes
        val messes = listOf(
            Mess(
                messId = "annapurna",
                ownerId = "owner_annapurna",
                name = "Annapurna Royal Mess",
                description = "Renowned for hygienic food, local spices, and home-style wheat flatbreads. We specialize in dynamic thalis and budget-friendly student meals.",
                address = "Hostel Block A, Near Central Grounds",
                lat = 28.6139,
                lng = 77.2090,
                contactNumber = "+91 98765 11111",
                cuisineTags = "North Indian,Veg,Thali,Budget Friendly",
                coverImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCphGZ7AGQobpBcKDXYXUTBsg6-2weeqq_3_qzs8czSH3w33e7ZAC6tZFETpnzfABY9RxNzB0VEFkCmQOhCKsrPa8tToCWSq4RihgiQp39j7FFdaBQELekYxdblN6W7eY7Z3hdmTyuOjOuonn_gsn5xOqZwYsQhF-vuDOSR22Yht2HLLDppSZ5GhrpBXgg_NL13b2qB24hXuLk-C8p3ilbZcZf8pl0HzQL7huZA7ystZXKkde5pIexMMiHh94wCJzOjZ-ERSIT1p5A",
                galleryImageUrls = "https://lh3.googleusercontent.com/aida-public/AB6AXuCScNU6XMGYYxYbWao_T-f0TyZ4c51GElOpm8jB348dFTWbSbYhksNfoPYpuT7G8jLPpcYaoxbtJ7nHYSAqlfqHTXjZlsrfiireDommqcnhlw6r9FCQllYeZkL9c8J6pl1JuuCQsVWWaNf_R1CT02oe5OB3bv9CcnK6aoo08C1q4LwCg-mgEnAdZgxY-CTuLoxQHaVkA89OEDhfKZXbpyeFj93iToDqfGkkNGyMlpbDMOIKRu1LoEpkenHOsscDEw2aCQfnrytbGNI,https://lh3.googleusercontent.com/aida-public/AB6AXuAhNm1H33jW1l1c5xxQgTk1M9Z65z2bG6LHSbJcUTZ6ZrbomQ_yeLBpTugVz3pJWaWGSQM336B5QFr6gJs629Sp1d-5Fv2OwHHucE5sDdgPn3PE_uTO5OxjZlbGtaxvEKaxY-AY9hggiffsezNW5WnBK8S-1oXQrL7mBWLjjpiSf118FFD5jnrZWn1sF_SbaADhPmgkDwDoz9XfCPiVNN1vn911QU-PWDJmZFIM5VH2PEnh-s4brTsO-bJPmXE3UjkLS-rmiTOg1Wo",
                status = "open",
                avgRating = 4.5,
                followerCount = 280,
                monthlyPrice = 2800
            ),
            Mess(
                messId = "dakshin",
                ownerId = "owner_dakshin",
                name = "Dakshin Delight",
                description = "Authentic South Indian culinary experience. Savor our crispy dosas, steaming soft idlis, spicy sambar, and aromatic filter coffee on a banana leaf.",
                address = "Hostel Block D, Food Court Area",
                lat = 28.6125,
                lng = 77.2075,
                contactNumber = "+91 98765 22222",
                cuisineTags = "South Indian,Veg,Unlimited Rice,Premium",
                coverImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuA0H5Pi8YUQ6VE3GG1Ty2vpGg_CG3xAQnGv69yNtIKNXdpovOHvgn0LOI6qZPoBujftyPDoFaAwRM40rAIYy7ZKd6TJqRMXZ0y5tjwf1WqoBjKL6b_9NVsPvO02WfHqmJZJBUTmo9B4peKgTLWFybvt5UCM_gyMuaJ7dfHRzZuVn3vI0_cksNxPDwmpjLLQ2hmX63rktEF4G-XojQ4MvXXhT_52nWjusBO03uGfaTufbywbk2kVhyagsk97fZJzB8edR0nuCqYzFlM",
                galleryImageUrls = "https://lh3.googleusercontent.com/aida-public/AB6AXuAhNm1H33jW1l1c5xxQgTk1M9Z65z2bG6LHSbJcUTZ6ZrbomQ_yeLBpTugVz3pJWaWGSQM336B5QFr6gJs629Sp1d-5Fv2OwHHucE5sDdgPn3PE_uTO5OxjZlbGtaxvEKaxY-AY9hggiffsezNW5WnBK8S-1oXQrL7mBWLjjpiSf118FFD5jnrZWn1sF_SbaADhPmgkDwDoz9XfCPiVNN1vn911QU-PWDJmZFIM5VH2PEnh-s4brTsO-bJPmXE3UjkLS-rmiTOg1Wo",
                status = "closed",
                avgRating = 4.8,
                followerCount = 452,
                monthlyPrice = 3500
            ),
            Mess(
                messId = "dragon",
                ownerId = "owner_dragon",
                name = "Campus Dragon Express",
                description = "Quick service Indo-Chinese comfort food. Spicy Hakka noodles, manchurian, chili chicken, and sizzling momos. Perfect for late-night exam prep meals.",
                address = "Shopping Complex, Gate 3",
                lat = 28.6150,
                lng = 77.2110,
                contactNumber = "+91 98765 33333",
                cuisineTags = "Indo-Chinese,Spicy,Quick Service",
                coverImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCayk38qtgSuQ4JizDfiWKJJyuxYff1LDUxT84ImEr2KHjbSCVuHpt2wKq12x0lrXv9BYCogDYzJQmvhwkFXBY3ZcGqUwLoMEyAH5aoL8qCdpIcySY9yQ5T_QCKdgB1Dl9kRznDgnVBAVYHc-ETplA4QPERtfbJdNcuViWUXsV-odtK1emTJRC4gIVnU2wo1FJwmcBIbM2ocr2Wdc_fgDBJEqVU6LJ2GG2VJ5GBnKhmRqi6yDeyochTn-4p98FoZvZlRdHrah2uhaw",
                galleryImageUrls = "https://lh3.googleusercontent.com/aida-public/AB6AXuCScNU6XMGYYxYbWao_T-f0TyZ4c51GElOpm8jB348dFTWbSbYhksNfoPYpuT7G8jLPpcYaoxbtJ7nHYSAqlfqHTXjZlsrfiireDommqcnhlw6r9FCQllYeZkL9c8J6pl1JuuCQsVWWaNf_R1CT02oe5OB3bv9CcnK6aoo08C1q4LwCg-mgEnAdZgxY-CTuLoxQHaVkA89OEDhfKZXbpyeFj93iToDqfGkkNGyMlpbDMOIKRu1LoEpkenHOsscDEw2aCQfnrytbGNI",
                status = "open",
                avgRating = 4.2,
                followerCount = 184,
                monthlyPrice = 3200
            ),
            Mess(
                messId = "central",
                ownerId = "owner_central",
                name = "Campus Central Mess",
                description = "The main campus hub offering healthy balanced diets, rich salads, seasonal fruit bowls, and nutritional meals curated by nutritionists.",
                address = "Central Dining Plaza, 2nd Floor",
                lat = 28.6142,
                lng = 77.2085,
                contactNumber = "+91 98765 44444",
                cuisineTags = "North Indian,Chinese,Healthy,Salads",
                coverImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCScNU6XMGYYxYbWao_T-f0TyZ4c51GElOpm8jB348dFTWbSbYhksNfoPYpuT7G8jLPpcYaoxbtJ7nHYSAqlfqHTXjZlsrfiireDommqcnhlw6r9FCQllYeZkL9c8J6pl1JuuCQsVWWaNf_R1CT02oe5OB3bv9CcnK6aoo08C1q4LwCg-mgEnAdZgxY-CTuLoxQHaVkA89OEDhfKZXbpyeFj93iToDqfGkkNGyMlpbDMOIKRu1LoEpkenHOsscDEw2aCQfnrytbGNI",
                galleryImageUrls = "https://lh3.googleusercontent.com/aida-public/AB6AXuAhNm1H33jW1l1c5xxQgTk1M9Z65z2bG6LHSbJcUTZ6ZrbomQ_yeLBpTugVz3pJWaWGSQM336B5QFr6gJs629Sp1d-5Fv2OwHHucE5sDdgPn3PE_uTO5OxjZlbGtaxvEKaxY-AY9hggiffsezNW5WnBK8S-1oXQrL7mBWLjjpiSf118FFD5jnrZWn1sF_SbaADhPmgkDwDoz9XfCPiVNN1vn911QU-PWDJmZFIM5VH2PEnh-s4brTsO-bJPmXE3UjkLS-rmiTOg1Wo",
                status = "open",
                avgRating = 4.0,
                followerCount = 120,
                monthlyPrice = 3000
            )
        )

        for (m in messes) {
            db.messDao().insertMess(m)
        }

        // Setup some initial menus for all messes on the current date, tomorrow, and future dates
        val dates = listOf(getTodayDateString(), getFutureDateString(1), getFutureDateString(2))

        val sampleBreakfast = listOf(
            MenuItem("Aloo Paratha with Curd", true, "Main Course", 45),
            MenuItem("Classic Scrambled Eggs", false, "Main Course", 55),
            MenuItem("Banana & Honey Oatmeal", true, "Main Course", 60),
            MenuItem("Masala Chai / Filter Coffee", true, "Beverages", 15)
        )

        val sampleLunch = listOf(
            MenuItem("Paneer Special Veg Thali", true, "Main Course", 110),
            MenuItem("Chicken Curry Thali", false, "Main Course", 140),
            MenuItem("Steam Rice with Dal Tadka", true, "Main Course", 80),
            MenuItem("Fresh Lassi / Buttermilk", true, "Beverages", 20)
        )

        val sampleDinner = listOf(
            MenuItem("Dal Makhani with Butter Naan", true, "Main Course", 120),
            MenuItem("Kadai Paneer & Laccha Paratha", true, "Main Course", 130),
            MenuItem("Egg Biryani with Salan", false, "Main Course", 110)
        )

        for (mess in messes) {
            for (date in dates) {
                // Breakfast
                db.menuDao().insertMenu(
                    Menu(
                        menuId = "${mess.messId}_${date}_breakfast",
                        messId = mess.messId,
                        date = date,
                        mealType = "breakfast",
                        itemsJson = itemsToJson(sampleBreakfast),
                        status = "published"
                    )
                )
                // Lunch
                db.menuDao().insertMenu(
                    Menu(
                        menuId = "${mess.messId}_${date}_lunch",
                        messId = mess.messId,
                        date = date,
                        mealType = "lunch",
                        itemsJson = itemsToJson(sampleLunch),
                        status = "published"
                    )
                )
                // Dinner for Annapurna is published, others might be draft/unreleased
                db.menuDao().insertMenu(
                    Menu(
                        menuId = "${mess.messId}_${date}_dinner",
                        messId = mess.messId,
                        date = date,
                        mealType = "dinner",
                        itemsJson = itemsToJson(sampleDinner),
                        status = if (mess.messId == "annapurna" || mess.messId == "central") "published" else "draft"
                    )
                )
            }
        }

        // Insert initial notifications
        val notifications = listOf(
            AppNotification(
                messId = "annapurna",
                messName = "Annapurna Royal Mess",
                title = "Mess Annapurna updated dinner menu",
                body = "\"Paneer Butter Masala & Naan added to tonight's specials.\"",
                type = "menu_update",
                sentAt = System.currentTimeMillis() - 2 * 60 * 60 * 1000 // 2 hrs ago
            ),
            AppNotification(
                messId = "central",
                messName = "Campus Central Mess",
                title = "Subscription renewal successful",
                body = "Your Premium Monthly plan has been extended to Oct 30.",
                type = "system",
                sentAt = System.currentTimeMillis() - 5 * 60 * 60 * 1000 // 5 hrs ago
            ),
            AppNotification(
                messId = "dakshin",
                messName = "Dakshin Delight",
                title = "Service Alert: Dakshin Delight",
                body = "Maintenance work on Sep 22. Please use Block B for lunch.",
                type = "alert",
                sentAt = System.currentTimeMillis() - 24 * 60 * 60 * 1000 // 1 day ago
            )
        )

        for (n in notifications) {
            db.notificationDao().insertNotification(n)
        }

        // Prepopulate feedback for a couple of messes
        val feedbacks = listOf(
            Feedback(messId = "annapurna", studentName = "Riya Sharma", rating = 5, comment = "Excellent Alloo Paratha! Tastes exactly like home, portion size is very generous."),
            Feedback(messId = "annapurna", studentName = "Aman Verma", rating = 4, comment = "Good thali, budget-friendly and quick service during lunch rush hours."),
            Feedback(messId = "dakshin", studentName = "Suresh Pillai", rating = 5, comment = "The filter coffee is amazing and the masala dosa is exceptionally crispy! Highly recommend.")
        )

        for (f in feedbacks) {
            db.feedbackDao().insertFeedback(f)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: Repository? = null

        fun getInstance(context: Context): Repository {
            return INSTANCE ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campus_canteen_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                val repo = Repository(db)
                INSTANCE = repo
                repo
            }
        }
    }
}
