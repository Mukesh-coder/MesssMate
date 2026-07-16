package com.example.data

import android.content.Context
import android.media.RingtoneManager
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object FirebaseManager {
    private const val TAG = "FirebaseManager"
    private var database: FirebaseDatabase? = null
    var isFirebaseAvailable = false
        private set

    fun init(context: Context) {
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                database = FirebaseDatabase.getInstance()
                isFirebaseAvailable = true
                Log.d(TAG, "Firebase Database initialized successfully.")
            } else {
                Log.w(TAG, "FirebaseApp is not initialized. Please add google-services.json.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firebase Database not available, using local fallback: ${e.message}")
            isFirebaseAvailable = false
        }
    }

    fun playNotificationSound(context: Context) {
        try {
            val attributionContext = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                context.createAttributionContext("my_attribution")
            } else {
                context
            }
            val notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(attributionContext, notificationUri)
            ringtone?.play()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play ringtone sound: ${e.message}")
        }
    }

    fun sendRealTimeOtp(phoneNumber: String, otp: String, onComplete: (Boolean) -> Unit) {
        if (!isFirebaseAvailable || database == null) {
            Log.d(TAG, "Firebase offline. Simulating OTP: $otp for phone: $phoneNumber")
            onComplete(true)
            return
        }
        val ref = database!!.getReference("otps").child(phoneNumber)
        val data = mapOf(
            "otp" to otp,
            "timestamp" to System.currentTimeMillis()
        )
        ref.setValue(data)
            .addOnSuccessListener {
                Log.d(TAG, "OTP successfully uploaded to Firebase.")
                onComplete(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to upload OTP to Firebase: ${e.message}")
                onComplete(false)
            }
    }

    fun syncMessToFirebase(mess: Mess) {
        if (!isFirebaseAvailable || database == null) return
        val ref = database!!.getReference("messes").child(mess.messId)
        val data = mapOf(
            "messId" to mess.messId,
            "ownerId" to mess.ownerId,
            "name" to mess.name,
            "description" to mess.description,
            "address" to mess.address,
            "lat" to mess.lat,
            "lng" to mess.lng,
            "contactNumber" to mess.contactNumber,
            "breakfastTime" to mess.breakfastTime,
            "lunchTime" to mess.lunchTime,
            "dinnerTime" to mess.dinnerTime,
            "cuisineTags" to mess.cuisineTags,
            "coverImageUrl" to mess.coverImageUrl,
            "galleryImageUrls" to mess.galleryImageUrls,
            "status" to mess.status,
            "avgRating" to mess.avgRating,
            "followerCount" to mess.followerCount,
            "monthlyPrice" to mess.monthlyPrice
        )
        ref.setValue(data)
            .addOnSuccessListener { Log.d(TAG, "Mess details synced with Firebase: ${mess.name}") }
            .addOnFailureListener { e -> Log.e(TAG, "Failed to sync Mess: ${e.message}") }
    }

    fun syncMenuToFirebase(menu: Menu) {
        if (!isFirebaseAvailable || database == null) return
        val ref = database!!.getReference("menus").child(menu.messId).child(menu.menuId)
        val data = mapOf(
            "menuId" to menu.menuId,
            "messId" to menu.messId,
            "date" to menu.date,
            "mealType" to menu.mealType,
            "itemsJson" to menu.itemsJson,
            "status" to menu.status,
            "updatedAt" to menu.updatedAt
        )
        ref.setValue(data)
            .addOnSuccessListener { Log.d(TAG, "Menu synced with Firebase: ${menu.menuId}") }
            .addOnFailureListener { e -> Log.e(TAG, "Failed to sync Menu: ${e.message}") }
    }

    fun registerRealTimeListeners(context: Context, repository: Repository, coroutineScope: CoroutineScope) {
        if (!isFirebaseAvailable || database == null) {
            Log.d(TAG, "Firebase listeners bypassed due to offline/unconfigured state.")
            return
        }

        // Listen to messes changes
        database!!.getReference("messes").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                coroutineScope.launch(Dispatchers.IO) {
                    for (child in snapshot.children) {
                        try {
                            val messId = child.child("messId").value as? String ?: continue
                            val ownerId = child.child("ownerId").value as? String ?: ""
                            val name = child.child("name").value as? String ?: ""
                            val description = child.child("description").value as? String ?: ""
                            val address = child.child("address").value as? String ?: ""
                            val lat = (child.child("lat").value as? Number)?.toDouble() ?: 0.0
                            val lng = (child.child("lng").value as? Number)?.toDouble() ?: 0.0
                            val contactNumber = child.child("contactNumber").value as? String ?: ""
                            val breakfastTime = child.child("breakfastTime").value as? String ?: ""
                            val lunchTime = child.child("lunchTime").value as? String ?: ""
                            val dinnerTime = child.child("dinnerTime").value as? String ?: ""
                            val cuisineTags = child.child("cuisineTags").value as? String ?: ""
                            val coverImageUrl = child.child("coverImageUrl").value as? String ?: ""
                            val galleryImageUrls = child.child("galleryImageUrls").value as? String ?: ""
                            val status = child.child("status").value as? String ?: ""
                            val avgRating = (child.child("avgRating").value as? Number)?.toDouble() ?: 4.0
                            val followerCount = (child.child("followerCount").value as? Number)?.toInt() ?: 100
                            val monthlyPrice = (child.child("monthlyPrice").value as? Number)?.toInt() ?: 3000

                            val existing = repository.getMessById(messId)
                            val isUpdate = existing != null && (
                                    existing.name != name || 
                                    existing.address != address || 
                                    existing.status != status || 
                                    existing.lat != lat || 
                                    existing.lng != lng
                            )

                            val updatedMess = Mess(
                                messId = messId,
                                ownerId = ownerId,
                                name = name,
                                description = description,
                                address = address,
                                lat = lat,
                                lng = lng,
                                contactNumber = contactNumber,
                                breakfastTime = breakfastTime,
                                lunchTime = lunchTime,
                                dinnerTime = dinnerTime,
                                cuisineTags = cuisineTags,
                                coverImageUrl = coverImageUrl,
                                galleryImageUrls = galleryImageUrls,
                                status = status,
                                avgRating = avgRating,
                                followerCount = followerCount,
                                monthlyPrice = monthlyPrice
                            )

                            repository.insertMess(updatedMess)

                            if (isUpdate) {
                                // Trigger notification & play sound
                                val notification = AppNotification(
                                    messId = messId,
                                    messName = name,
                                    title = "$name Details Updated",
                                    body = "The mess has updated their contact, status, or location details.",
                                    type = "alert"
                                )
                                repository.db.notificationDao().insertNotification(notification)
                                playNotificationSound(context)
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing mess from Firebase: ${e.message}")
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Messes listener cancelled: ${error.message}")
            }
        })

        // Listen to menus changes
        database!!.getReference("menus").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                coroutineScope.launch(Dispatchers.IO) {
                    for (messSnapshot in snapshot.children) {
                        for (menuSnapshot in messSnapshot.children) {
                            try {
                                val menuId = menuSnapshot.child("menuId").value as? String ?: continue
                                val messId = menuSnapshot.child("messId").value as? String ?: ""
                                val date = menuSnapshot.child("date").value as? String ?: ""
                                val mealType = menuSnapshot.child("mealType").value as? String ?: ""
                                val itemsJson = menuSnapshot.child("itemsJson").value as? String ?: ""
                                val status = menuSnapshot.child("status").value as? String ?: ""
                                val updatedAt = (menuSnapshot.child("updatedAt").value as? Number)?.toLong() ?: System.currentTimeMillis()

                                val existing = repository.getMenuByMeal(messId, date, mealType)
                                val isNewOrUpdated = existing == null || existing.updatedAt < updatedAt

                                if (isNewOrUpdated) {
                                    val newMenu = Menu(
                                        menuId = menuId,
                                        messId = messId,
                                        date = date,
                                        mealType = mealType,
                                        itemsJson = itemsJson,
                                        status = status,
                                        updatedAt = updatedAt
                                    )
                                    repository.db.menuDao().insertMenu(newMenu)

                                    if (status == "published") {
                                        val mess = repository.getMessById(messId)
                                        val messName = mess?.name ?: "Campus Mess"
                                        val notification = AppNotification(
                                            messId = messId,
                                            messName = messName,
                                            title = "$messName Published Menu",
                                            body = "New items published for $mealType on $date.",
                                            type = "menu_update"
                                        )
                                        repository.db.notificationDao().insertNotification(notification)
                                        playNotificationSound(context)
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Error parsing menu from Firebase: ${e.message}")
                            }
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Menus listener cancelled: ${error.message}")
            }
        })
    }

    fun syncUserRoleToFirebase(phoneNumber: String, role: String) {
        if (!isFirebaseAvailable || database == null) return
        val ref = database!!.getReference("users").child(phoneNumber)
        val data = mapOf(
            "phoneNumber" to phoneNumber,
            "role" to role,
            "timestamp" to System.currentTimeMillis()
        )
        ref.setValue(data)
            .addOnSuccessListener { Log.d(TAG, "User role synced with Firebase: $phoneNumber as $role") }
            .addOnFailureListener { e -> Log.e(TAG, "Failed to sync user role: ${e.message}") }
    }
}
