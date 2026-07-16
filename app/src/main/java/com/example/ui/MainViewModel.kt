package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotification
import com.example.data.Feedback
import com.example.data.FirebaseManager
import com.example.data.Menu
import com.example.data.MenuItem
import com.example.data.Mess
import com.example.data.Repository
import com.example.data.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

data class BrowseMenuItem(
    val item: MenuItem,
    val messId: String,
    val messName: String,
    val mealType: String, // "breakfast" | "lunch" | "dinner"
    val date: String,
    val status: String // "published" | "draft"
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = Repository.getInstance(application)

    // User Session flow
    val sessionState: StateFlow<UserSession?> = repository.sessionFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Messes & Notifications flows
    val messesState: StateFlow<List<Mess>> = repository.allMessesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val notificationsState: StateFlow<List<AppNotification>> = repository.allNotificationsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Student specific state
    private val _userCurrentLocationName = MutableStateFlow("Locating...")
    val userCurrentLocationName = _userCurrentLocationName.asStateFlow()

    private val _userLat = MutableStateFlow(28.6139)
    val userLat = _userLat.asStateFlow()

    private val _userLng = MutableStateFlow(77.2090)
    val userLng = _userLng.asStateFlow()

    fun startRealTimeLocationUpdates() {
        val baseContext = getApplication<Application>()
        val attributionContext = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            baseContext.createAttributionContext("my_attribution")
        } else {
            baseContext
        }
        val locationManager = attributionContext.getSystemService(android.content.Context.LOCATION_SERVICE) as android.location.LocationManager
        try {
            val hasFine = attributionContext.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val hasCoarse = attributionContext.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
            
            if (hasFine || hasCoarse) {
                var bestLocation: android.location.Location? = null
                if (locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)) {
                    val loc = locationManager.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER)
                    if (loc != null) {
                        bestLocation = loc
                    }
                }
                if (locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)) {
                    val loc = locationManager.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER)
                    if (loc != null) {
                        if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                            bestLocation = loc
                        }
                    }
                }

                if (bestLocation != null) {
                    updateUserLocationState(bestLocation.latitude, bestLocation.longitude)
                }

                val listener = object : android.location.LocationListener {
                    override fun onLocationChanged(location: android.location.Location) {
                        updateUserLocationState(location.latitude, location.longitude)
                    }
                    override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                if (locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(
                        android.location.LocationManager.GPS_PROVIDER,
                        5000L,
                        5f,
                        listener,
                        android.os.Looper.getMainLooper()
                    )
                }
                if (locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(
                        android.location.LocationManager.NETWORK_PROVIDER,
                        5000L,
                        5f,
                        listener,
                        android.os.Looper.getMainLooper()
                    )
                }
            } else {
                _userCurrentLocationName.value = "Permission Denied"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            _userCurrentLocationName.value = "Location Error"
        }
    }

    private fun updateUserLocationState(latitude: Double, longitude: Double) {
        _userLat.value = latitude
        _userLng.value = longitude
        _studentLat.value = latitude
        _studentLng.value = longitude

        viewModelScope.launch {
            val address = getAddressFromCoordinates(latitude, longitude)
            _userCurrentLocationName.value = address
        }
    }

    private suspend fun getAddressFromCoordinates(latitude: Double, longitude: Double): String {
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val geocoder = android.location.Geocoder(getApplication(), java.util.Locale.getDefault())
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    val subLocality = addr.subLocality ?: addr.locality ?: ""
                    val adminArea = addr.adminArea ?: ""
                    if (subLocality.isNotEmpty()) {
                        "$subLocality, $adminArea"
                    } else {
                        addr.getAddressLine(0) ?: String.format(java.util.Locale.US, "%.4f, %.4f", latitude, longitude)
                    }
                } else {
                    String.format(java.util.Locale.US, "%.4f, %.4f", latitude, longitude)
                }
            } catch (e: Exception) {
                String.format(java.util.Locale.US, "%.4f, %.4f", latitude, longitude)
            }
        }
    }

    private val _studentSearchQuery = MutableStateFlow("")
    val studentSearchQuery = _studentSearchQuery.asStateFlow()

    private val _studentSelectedCuisine = MutableStateFlow("All")
    val studentSelectedCuisine = _studentSelectedCuisine.asStateFlow()

    private val _studentLat = MutableStateFlow(28.6139)
    private val _studentLng = MutableStateFlow(77.2090)

    // Filtered and distance-sorted messes list for students
    val filteredMesses: StateFlow<List<MessWithDistance>> = combine(
        messesState,
        _studentSearchQuery,
        _studentSelectedCuisine,
        _studentLat,
        _studentLng
    ) { messes, query, cuisine, lat, lng ->
        messes.map { mess ->
            val dist = calculateDistance(lat, lng, mess.lat, mess.lng)
            MessWithDistance(mess, dist)
        }.filter { item ->
            val matchesQuery = item.mess.name.contains(query, ignoreCase = true) ||
                    item.mess.cuisineTags.contains(query, ignoreCase = true) ||
                    item.mess.description.contains(query, ignoreCase = true)
            val matchesCuisine = cuisine == "All" || item.mess.cuisineTags.contains(cuisine, ignoreCase = true)
            matchesQuery && matchesCuisine
        }.sortedBy { it.distance }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Search and filters for browsing menus
    private val _menuSearchQuery = MutableStateFlow("")
    val menuSearchQuery = _menuSearchQuery.asStateFlow()

    private val _selectedDishCategory = MutableStateFlow("All") // "All", "Main Course", "Beverages", "Specials"
    val selectedDishCategory = _selectedDishCategory.asStateFlow()

    private val _selectedMealType = MutableStateFlow("All") // "All", "Breakfast", "Lunch", "Dinner"
    val selectedMealType = _selectedMealType.asStateFlow()

    private val _selectedDietaryPreference = MutableStateFlow("Any") // "Any", "Veg", "Non-Veg"
    val selectedDietaryPreference = _selectedDietaryPreference.asStateFlow()

    val browseMenus: StateFlow<List<BrowseMenuItem>> = combine(
        repository.getAllMenusFlow(),
        messesState,
        _menuSearchQuery,
        _selectedDishCategory,
        _selectedMealType,
        _selectedDietaryPreference
    ) { args ->
        val menus = args[0] as List<Menu>
        val messes = args[1] as List<Mess>
        val query = args[2] as String
        val dishCat = args[3] as String
        val mealType = args[4] as String
        val dietPref = args[5] as String

        val list = mutableListOf<BrowseMenuItem>()
        val messMap = messes.associateBy { it.messId }

        for (menu in menus) {
            val mess = messMap[menu.messId] ?: continue
            val items = repository.jsonToItems(menu.itemsJson)
            for (item in items) {
                list.add(
                    BrowseMenuItem(
                        item = item,
                        messId = menu.messId,
                        messName = mess.name,
                        mealType = menu.mealType,
                        date = menu.date,
                        status = menu.status
                    )
                )
            }
        }

        list.filter { bItem ->
            val matchesQuery = bItem.item.name.contains(query, ignoreCase = true) ||
                    bItem.messName.contains(query, ignoreCase = true) ||
                    bItem.item.category.contains(query, ignoreCase = true)

            val matchesDishCategory = dishCat == "All" || bItem.item.category.equals(dishCat, ignoreCase = true)

            val matchesMealType = mealType == "All" || bItem.mealType.equals(mealType, ignoreCase = true)

            val matchesDiet = when (dietPref) {
                "Veg" -> bItem.item.isVeg
                "Non-Veg" -> !bItem.item.isVeg
                else -> true
            }

            val isPublished = bItem.status == "published"

            matchesQuery && matchesDishCategory && matchesMealType && matchesDiet && isPublished
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setMenuSearchQuery(q: String) {
        _menuSearchQuery.value = q
    }

    fun setDishCategory(cat: String) {
        _selectedDishCategory.value = cat
    }

    fun setMealType(meal: String) {
        _selectedMealType.value = meal
    }

    fun setDietaryPreference(pref: String) {
        _selectedDietaryPreference.value = pref
    }

    // Selected Date for calendar view in student
    private val _selectedCalendarDate = MutableStateFlow(repository.getTodayDateString())
    val selectedCalendarDate = _selectedCalendarDate.asStateFlow()

    fun updateSelectedCalendarDate(date: String) {
        _selectedCalendarDate.value = date
    }

    fun getTodayDateString(): String = repository.getTodayDateString()
    fun getFutureDateString(offset: Int): String = repository.getFutureDateString(offset)

    // Details/active mess state for student view
    private val _selectedMessId = MutableStateFlow<String?>(null)
    val selectedMessId = _selectedMessId.asStateFlow()

    fun selectMess(messId: String?) {
        _selectedMessId.value = messId
    }

    // Active meal tab in student view ("breakfast", "lunch", "dinner")
    private val _activeMealTab = MutableStateFlow("breakfast")
    val activeMealTab = _activeMealTab.asStateFlow()

    fun updateActiveMealTab(tab: String) {
        _activeMealTab.value = tab
    }

    // Interactive menus live observer for selected mess & selected calendar date
    private val _liveMenus = MutableStateFlow<List<Menu>>(emptyList())
    val liveMenus = _liveMenus.asStateFlow()

    private val _isMenuLoading = MutableStateFlow(false)
    val isMenuLoading = _isMenuLoading.asStateFlow()

    // Flow of all menus for history of the selected mess
    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedMessMenusHistory = selectedMessId.flatMapLatest { messId ->
        if (messId != null) {
            repository.getAllMenusForMessFlow(messId)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        FirebaseManager.init(application)
        FirebaseManager.registerRealTimeListeners(application, repository, viewModelScope)

        viewModelScope.launch {
            // Make sure sample data is preloaded
            repository.prePopulateIfNeeded()

            // Connect live snapshot menus combining selected calendar date & selected mess id
            combine(selectedMessId, selectedCalendarDate) { messId, date ->
                Pair(messId, date)
            }.collect { (messId, date) ->
                if (messId != null) {
                    _isMenuLoading.value = true
                    repository.getMenusForMessAndDate(messId, date).collect { list ->
                        _liveMenus.value = list
                        delay(600) // Simulates network fetching latency from Firestore to trigger skeleton loader
                        _isMenuLoading.value = false
                    }
                } else {
                    _liveMenus.value = emptyList()
                    _isMenuLoading.value = false
                }
            }
        }
    }

    // Authentication States
    private val _phoneNumberInput = MutableStateFlow("")
    val phoneNumberInput = _phoneNumberInput.asStateFlow()

    private val _otpInput = MutableStateFlow("")
    val otpInput = _otpInput.asStateFlow()

    private val _otpVerifying = MutableStateFlow(false)
    val otpVerifying = _otpVerifying.asStateFlow()

    private val _otpSuccess = MutableStateFlow(false)
    val otpSuccess = _otpSuccess.asStateFlow()

    private val _simulatedOtp = MutableStateFlow("")
    val simulatedOtp = _simulatedOtp.asStateFlow()

    private var expectedOtp = ""
    private val _otpError = MutableStateFlow(false)
    val otpError = _otpError.asStateFlow()

    fun onPhoneNumberChange(value: String) {
        if (value.length <= 10) {
            _phoneNumberInput.value = value
        }
    }

    fun onOtpChange(value: String) {
        if (value.length <= 6) {
            _otpInput.value = value
            if (value.length == 6) {
                _otpError.value = false
            }
        }
    }

    fun sendOtpToFirebase(phoneNumber: String) {
        val randomOtp = (100000..999999).random().toString()
        expectedOtp = randomOtp
        _simulatedOtp.value = randomOtp
        _otpError.value = false
        FirebaseManager.sendRealTimeOtp(phoneNumber, randomOtp) { success ->
            viewModelScope.launch {
                val notification = AppNotification(
                    messId = "system_auth",
                    messName = "Canteen System",
                    title = "Your OTP Verification Code",
                    body = "Use OTP code $randomOtp to complete your registration.",
                    type = "system"
                )
                repository.db.notificationDao().insertNotification(notification)
                FirebaseManager.playNotificationSound(getApplication())
            }
        }
    }

    fun startOtpVerification(selectedRole: String, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            _otpVerifying.value = true
            kotlinx.coroutines.delay(1200) // simulated loading
            _otpVerifying.value = false

            if (expectedOtp.isNotEmpty() && _otpInput.value != expectedOtp) {
                _otpError.value = true
                _otpInput.value = ""
                // Play sound indicating error
                FirebaseManager.playNotificationSound(getApplication())
                return@launch
            }

            _otpError.value = false
            _otpSuccess.value = true
            kotlinx.coroutines.delay(1000) // verified checkmark popup hold
            _otpSuccess.value = false
            
            // Check if user session exists already, or if they are a first-time signup
            val current = repository.getCurrentSession()
            if (selectedRole == "student") {
                // Students complete onboarding instantly and go straight to student home
                repository.saveSession(current.copy(
                    phoneNumber = _phoneNumberInput.value,
                    role = "student",
                    isLoggedIn = true,
                    isOnboardingComplete = true
                ))
                FirebaseManager.syncUserRoleToFirebase(_phoneNumberInput.value, "student")
                onComplete("student_home")
            } else if (selectedRole == "super_admin") {
                // Super Admins complete onboarding instantly and go to super admin dashboard
                repository.saveSession(current.copy(
                    phoneNumber = _phoneNumberInput.value,
                    role = "super_admin",
                    isLoggedIn = true,
                    isOnboardingComplete = true
                ))
                FirebaseManager.syncUserRoleToFirebase(_phoneNumberInput.value, "super_admin")
                onComplete("super_admin_dashboard")
            } else {
                // Mess Owner
                // Check if they already have a mess profile set up
                val existingMess = repository.getMessByOwnerId(_phoneNumberInput.value)
                if (existingMess != null) {
                    // Profile complete, go straight to dashboard
                    repository.saveSession(current.copy(
                        phoneNumber = _phoneNumberInput.value,
                        role = "owner",
                        isLoggedIn = true,
                        isOnboardingComplete = true,
                        selectedMessId = existingMess.messId
                    ))
                    FirebaseManager.syncUserRoleToFirebase(_phoneNumberInput.value, "owner")
                    onComplete("admin_dashboard")
                } else {
                    // New owner, goes to dashboard for step-by-step setup
                    repository.saveSession(current.copy(
                        phoneNumber = _phoneNumberInput.value,
                        role = "owner",
                        isLoggedIn = true,
                        isOnboardingComplete = false
                    ))
                    FirebaseManager.syncUserRoleToFirebase(_phoneNumberInput.value, "owner")
                    onComplete("admin_dashboard")
                }
            }
        }
    }

    fun selectRoleAndOnboard(role: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            if (role == "student") {
                // Students complete onboarding instantly
                repository.saveSession(session.copy(role = "student", isLoggedIn = true, isOnboardingComplete = true))
                FirebaseManager.syncUserRoleToFirebase(session.phoneNumber, "student")
                onComplete()
            } else if (role == "super_admin") {
                repository.saveSession(session.copy(role = "super_admin", isLoggedIn = true, isOnboardingComplete = true))
                FirebaseManager.syncUserRoleToFirebase(session.phoneNumber, "super_admin")
                onComplete()
            } else {
                // Mess owners are logged in, but must proceed to Mess Profile Setup Wizard!
                repository.saveSession(session.copy(role = "owner", isLoggedIn = true, isOnboardingComplete = false))
                FirebaseManager.syncUserRoleToFirebase(session.phoneNumber, "owner")
                onComplete()
            }
        }
    }

    // Admin Profile Setup Wizard Form
    private val _wizardMessName = MutableStateFlow("")
    val wizardMessName = _wizardMessName.asStateFlow()

    private val _wizardMessDesc = MutableStateFlow("")
    val wizardMessDesc = _wizardMessDesc.asStateFlow()

    private val _wizardMessAddress = MutableStateFlow("")
    val wizardMessAddress = _wizardMessAddress.asStateFlow()

    private val _wizardMessLat = MutableStateFlow(28.6139)
    val wizardMessLat = _wizardMessLat.asStateFlow()

    private val _wizardMessLng = MutableStateFlow(77.2090)
    val wizardMessLng = _wizardMessLng.asStateFlow()

    private val _wizardCuisineTags = MutableStateFlow<Set<String>>(emptySet())
    val wizardCuisineTags = _wizardCuisineTags.asStateFlow()

    fun onWizardNameChange(v: String) { _wizardMessName.value = v }
    fun onWizardDescChange(v: String) { _wizardMessDesc.value = v }
    fun onWizardAddressChange(v: String) { _wizardMessAddress.value = v }
    fun onWizardLocationChange(lat: Double, lng: Double) {
        _wizardMessLat.value = lat
        _wizardMessLng.value = lng
    }
    fun toggleWizardTag(tag: String) {
        val current = _wizardCuisineTags.value
        _wizardCuisineTags.value = if (current.contains(tag)) current - tag else current + tag
    }

    fun submitOnboardingWizard(onComplete: () -> Unit) {
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            val mId = "mess_" + UUID.randomUUID().toString().take(6)
            
            val newMess = Mess(
                messId = mId,
                ownerId = session.phoneNumber,
                name = _wizardMessName.value.ifBlank { "Hostel Kitchen" },
                description = _wizardMessDesc.value.ifBlank { "Delicious daily college meals" },
                address = _wizardMessAddress.value.ifBlank { "Hostel Campus Central" },
                lat = _wizardMessLat.value,
                lng = _wizardMessLng.value,
                contactNumber = session.phoneNumber,
                cuisineTags = _wizardCuisineTags.value.joinToString(",").ifBlank { "North Indian,Veg" },
                coverImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCphGZ7AGQobpBcKDXYXUTBsg6-2weeqq_3_qzs8czSH3w33e7ZAC6tZFETpnzfABY9RxNzB0VEFkCmQOhCKsrPa8tToCWSq4RihgiQp39j7FFdaBQELekYxdblN6W7eY7Z3hdmTyuOjOuonn_gsn5xOqZwYsQhF-vuDOSR22Yht2HLLDppSZ5GhrpBXgg_NL13b2qB24hXuLk-C8p3ilbZcZf8pl0HzQL7huZA7ystZXKkde5pIexMMiHh94wCJzOjZ-ERSIT1p5A",
                galleryImageUrls = "https://lh3.googleusercontent.com/aida-public/AB6AXuAhNm1H33jW1l1c5xxQgTk1M9Z65z2bG6LHSbJcUTZ6ZrbomQ_yeLBpTugVz3pJWaWGSQM336B5QFr6gJs629Sp1d-5Fv2OwHHucE5sDdgPn3PE_uTO5OxjZlbGtaxvEKaxY-AY9hggiffsezNW5WnBK8S-1oXQrL7mBWLjjpiSf118FFD5jnrZWn1sF_SbaADhPmgkDwDoz9XfCPiVNN1vn911QU-PWDJmZFIM5VH2PEnh-s4brTsO-bJPmXE3UjkLS-rmiTOg1Wo",
                status = "open"
            )

            // Write Mess Profile
            repository.insertMess(newMess)

            // Insert initial default menus for the newly created mess
            val today = getTodayDateString()
            val tomorrow = getFutureDateString(1)
            val defaultItems = listOf(
                MenuItem("Delicious Paneer Curry", true, "Main Course", 75),
                MenuItem("Soft Butter Tandoori Roti", true, "Main Course", 10),
                MenuItem("Boiled Basmati Rice", true, "Main Course", 30)
            )

            repository.publishMenu(mId, today, "lunch", defaultItems)
            repository.publishMenu(mId, today, "dinner", defaultItems)

            // Update session
            repository.saveSession(
                session.copy(
                    isOnboardingComplete = true,
                    selectedMessId = mId
                )
            )

            // Reset wizard inputs
            _wizardMessName.value = ""
            _wizardMessDesc.value = ""
            _wizardMessAddress.value = ""
            _wizardMessLat.value = 28.6139
            _wizardMessLng.value = 77.2090
            _wizardCuisineTags.value = emptySet()

            onComplete()
        }
    }

    fun updateMessLocationAndDetails(
        messId: String,
        name: String,
        address: String,
        lat: Double,
        lng: Double,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val messes = messesState.value
            val existing = messes.firstOrNull { it.messId == messId }
            if (existing != null) {
                val updated = existing.copy(
                    name = name,
                    address = address,
                    lat = lat,
                    lng = lng
                )
                repository.insertMess(updated)
                if (_managedMess.value?.messId == messId) {
                    _managedMess.value = updated
                }
            }
            onComplete()
        }
    }

    // Owner Managed Mess Observer
    private val _managedMess = MutableStateFlow<Mess?>(null)
    val managedMess = _managedMess.asStateFlow()

    private val _managedMessFeedback = MutableStateFlow<List<Feedback>>(emptyList())
    val managedMessFeedback = _managedMessFeedback.asStateFlow()

    private val _managedTodayMenus = MutableStateFlow<List<Menu>>(emptyList())
    val managedTodayMenus = _managedTodayMenus.asStateFlow()

    fun loadAdminDashboard() {
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            val mId = session.selectedMessId
            if (mId.isNotEmpty()) {
                val mess = repository.getMessById(mId)
                _managedMess.value = mess

                // Load associated feedback
                repository.getFeedbackForMess(mId).collect { list ->
                    _managedMessFeedback.value = list
                }
            }
        }
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            val mId = session.selectedMessId
            if (mId.isNotEmpty()) {
                // Load menus for today
                repository.getMenusForMessAndDate(mId, getTodayDateString()).collect { list ->
                    _managedTodayMenus.value = list
                }
            }
        }
    }

    fun updateMessStatus(status: String) {
        viewModelScope.launch {
            val current = _managedMess.value
            if (current != null) {
                val updated = current.copy(status = status)
                repository.updateMess(updated)
                _managedMess.value = updated
            }
        }
    }

    // Admin Publish/Edit Menu Flows
    private val _adminSelectedMealType = MutableStateFlow("breakfast")
    val adminSelectedMealType = _adminSelectedMealType.asStateFlow()

    private val _adminSelectedDate = MutableStateFlow(repository.getTodayDateString())
    val adminSelectedDate = _adminSelectedDate.asStateFlow()

    private val _adminMenuItems = MutableStateFlow<List<MenuItem>>(emptyList())
    val adminMenuItems = _adminMenuItems.asStateFlow()

    fun prepareAdminMenuEdit(mealType: String, date: String) {
        _adminSelectedMealType.value = mealType
        _adminSelectedDate.value = date
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            val mId = session.selectedMessId
            if (mId.isNotEmpty()) {
                val menu = repository.getMenuByMeal(mId, date, mealType)
                if (menu != null) {
                    _adminMenuItems.value = repository.jsonToItems(menu.itemsJson)
                } else {
                    _adminMenuItems.value = emptyList()
                }
            }
        }
    }

    fun updateAdminSelectedMealType(type: String) {
        _adminSelectedMealType.value = type
        prepareAdminMenuEdit(type, _adminSelectedDate.value)
    }

    fun addAdminMenuItem(name: String, isVeg: Boolean, category: String, price: Int) {
        val current = _adminMenuItems.value.toMutableList()
        current.add(MenuItem(name, isVeg, category, price))
        _adminMenuItems.value = current
    }

    fun removeAdminMenuItem(index: Int) {
        val current = _adminMenuItems.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _adminMenuItems.value = current
        }
    }

    fun saveAndPublishAdminMenu(onComplete: () -> Unit) {
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            val mId = session.selectedMessId
            if (mId.isNotEmpty()) {
                repository.publishMenu(
                    messId = mId,
                    date = _adminSelectedDate.value,
                    mealType = _adminSelectedMealType.value,
                    items = _adminMenuItems.value
                )
                loadAdminDashboard()
                onComplete()
            }
        }
    }

    fun saveAdminMenuAsDraft(onComplete: () -> Unit) {
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            val mId = session.selectedMessId
            if (mId.isNotEmpty()) {
                repository.saveMenuAsDraft(
                    messId = mId,
                    date = _adminSelectedDate.value,
                    mealType = _adminSelectedMealType.value,
                    items = _adminMenuItems.value
                )
                loadAdminDashboard()
                onComplete()
            }
        }
    }

    // Student Actions
    fun toggleStudentFavorite(messId: String) {
        viewModelScope.launch {
            val currentList = messesState.value
            val m = currentList.firstOrNull { it.messId == messId }
            if (m != null) {
                repository.toggleFavorite(messId, !m.isFavorite)
            }
        }
    }

    private val _studentFeedbackSubmitted = MutableStateFlow(false)
    val studentFeedbackSubmitted = _studentFeedbackSubmitted.asStateFlow()

    fun submitStudentFeedback(rating: Int, comment: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            val mId = _selectedMessId.value
            if (mId != null) {
                _studentFeedbackSubmitted.value = true
                val session = repository.getCurrentSession()
                repository.submitFeedback(
                    messId = mId,
                    studentName = session.userName,
                    rating = rating,
                    comment = comment
                )
                kotlinx.coroutines.delay(1200) // Simulated loading/success
                _studentFeedbackSubmitted.value = false
                onComplete()
            }
        }
    }

    fun updateProfile(
        name: String,
        email: String,
        dietaryPref: String,
        hostel: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val session = repository.getCurrentSession()
            repository.saveSession(session.copy(
                userName = name,
                userEmail = email,
                dietaryPreference = dietaryPref,
                hostelName = hostel
            ))
            onComplete()
        }
    }

    fun toggleSearchQuery(q: String) {
        _studentSearchQuery.value = q
    }

    fun selectCuisineTag(cuisine: String) {
        _studentSelectedCuisine.value = cuisine
    }

    fun jsonToItems(json: String): List<MenuItem> {
        return repository.jsonToItems(json)
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun markNotificationRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    // ==========================================
    // SUPER ADMIN DASHBOARD STATES & COMMANDS
    // ==========================================
    data class UserRecord(
        val phoneNumber: String,
        val role: String, // "student" | "owner"
        val userName: String,
        val userEmail: String,
        val dietaryPreference: String = "any",
        val hostelName: String = "",
        val status: String = "active", // "active" | "suspended"
        val registrationDate: String = "2026-07-15"
    )

    private val _superAdminUsers = MutableStateFlow<List<UserRecord>>(
        listOf(
            UserRecord("+91 98765 43210", "student", "Riya Sharma", "riya.sharma@campus.edu", "veg", "Ramanujan Hostel", "active", "2026-07-10"),
            UserRecord("+91 91234 56789", "student", "Aman Verma", "aman.verma@campus.edu", "veg", "Aryabhatta Hostel", "active", "2026-07-12"),
            UserRecord("+91 93456 78901", "student", "Suresh Pillai", "suresh.pillai@campus.edu", "any", "Kalam Hostel", "active", "2026-07-13"),
            UserRecord("+91 94567 89012", "student", "Rohit Sen", "rohit.sen@campus.edu", "non-veg", "Ramanujan Hostel", "suspended", "2026-07-14"),
            UserRecord("+91 98765 11111", "owner", "Raj Kumar", "raj.annapurna@campus.edu", "any", "", "active", "2026-07-10"),
            UserRecord("+91 98765 22222", "owner", "Venkat Rao", "venkat.dakshin@campus.edu", "any", "", "active", "2026-07-11"),
            UserRecord("+91 98765 33333", "owner", "Linda Chen", "linda.dragon@campus.edu", "any", "", "active", "2026-07-12"),
            UserRecord("+91 98765 44444", "owner", "Mohan Jha", "mohan.central@campus.edu", "any", "", "active", "2026-07-13")
        )
    )
    val superAdminUsers = _superAdminUsers.asStateFlow()

    private val _downloadsCount = MutableStateFlow(1248)
    val downloadsCount = _downloadsCount.asStateFlow()

    private val _activeUsersCount = MutableStateFlow(432)
    val activeUsersCount = _activeUsersCount.asStateFlow()

    private val _systemHealth = MutableStateFlow("optimal") // "optimal" | "maintenance" | "critical"
    val systemHealth = _systemHealth.asStateFlow()

    private val _systemLogs = MutableStateFlow<List<String>>(
        listOf(
            "[10:15 AM] Super Admin initialized tracking console",
            "[09:42 AM] Database backup successfully uploaded to cloud storage",
            "[09:12 AM] Broadcast notification sent: 'Breakfast menus are now live!'",
            "[08:30 AM] Health Check: All node servers responding at < 45ms",
            "[07:15 AM] Daemon Sync completed with Firebase Realtime database"
        )
    )
    val systemLogs = _systemLogs.asStateFlow()

    // Exposed Flows for Super Admin Real-time data from SQLite
    val superAdminMesses = repository.allMessesFlow
    val superAdminFeedback = repository.allFeedbackFlow

    // Super Admin Commands
    fun addSuperAdminUser(user: UserRecord) {
        _superAdminUsers.value = _superAdminUsers.value + user
        addLogEvent("Created new ${user.role} account: ${user.userName}")
    }

    fun toggleUserStatus(phoneNumber: String) {
        _superAdminUsers.value = _superAdminUsers.value.map {
            if (it.phoneNumber == phoneNumber) {
                val nextStatus = if (it.status == "active") "suspended" else "active"
                addLogEvent("Account status of ${it.userName} changed to $nextStatus")
                it.copy(status = nextStatus)
            } else it
        }
    }

    fun deleteUserRecord(phoneNumber: String) {
        val user = _superAdminUsers.value.find { it.phoneNumber == phoneNumber }
        if (user != null) {
            _superAdminUsers.value = _superAdminUsers.value.filter { it.phoneNumber != phoneNumber }
            addLogEvent("Deleted ${user.role} account: ${user.userName}")
        }
    }

    fun incrementDownloads() {
        _downloadsCount.value += (15..45).random()
        _activeUsersCount.value += (5..15).random()
        addLogEvent("Simulated new user installation and connection request")
    }

    fun updateSystemHealth(status: String) {
        _systemHealth.value = status
        addLogEvent("System state altered to: $status")
    }

    fun addLogEvent(event: String) {
        val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        val time = sdf.format(java.util.Calendar.getInstance().time)
        val fullLog = "[$time] $event"
        _systemLogs.value = listOf(fullLog) + _systemLogs.value.take(24) // limit to 25 logs
    }

    fun updateMessDetailsBySuperAdmin(mess: Mess) {
        viewModelScope.launch {
            repository.updateMess(mess)
            addLogEvent("Updated mess profile: ${mess.name} (Status: ${mess.status.uppercase()})")
        }
    }

    fun addMessBySuperAdmin(mess: Mess) {
        viewModelScope.launch {
            repository.insertMess(mess)
            addLogEvent("Registered new canteens: ${mess.name}")
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.clearSession()
            _phoneNumberInput.value = ""
            _otpInput.value = ""
            _simulatedOtp.value = ""
            _adminMenuItems.value = emptyList()
            onComplete()
        }
    }

    // Distance calculation helper
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371.0 // in kilometers
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLng / 2) * Math.sin(dLng / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return earthRadius * c
    }
}

data class MessWithDistance(
    val mess: Mess,
    val distance: Double
)
