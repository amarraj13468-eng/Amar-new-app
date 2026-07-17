package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookingEntity
import com.example.data.ChatMessageEntity
import com.example.data.TeacherEntity
import com.example.data.TutorDatabase
import com.example.data.TutorRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

enum class AppScreen {
  SPLASH,
  OTP,
  TEACHER_FORM,
  TEACHER_DASHBOARD,
  STUDENT_HOME,
  TEACHER_DETAIL
}

class TutorViewModel(application: Application) : AndroidViewModel(application) {
  private val sharedPreferences = application.getSharedPreferences("padhai_paas_prefs", Context.MODE_PRIVATE)
  private val repository: TutorRepository

  // Language management
  val currentLanguage = TranslationProvider.currentLanguage
  fun setLanguage(language: AppLanguage) {
    TranslationProvider.setLanguage(language)
  }

  init {
    val database = TutorDatabase.getDatabase(application)
    repository = TutorRepository(database.tutorDao())
    viewModelScope.launch {
      repository.prepopulateIfEmpty()
    }
  }

  // Session state
  private val _currentRole = MutableStateFlow<String?>(sharedPreferences.getString("role", null))
  val currentRole = _currentRole.asStateFlow()

  private val _studentPhone = MutableStateFlow<String>(sharedPreferences.getString("phone", "") ?: "")
  val studentPhone = _studentPhone.asStateFlow()

  private val _currentScreen = MutableStateFlow<AppScreen>(
    if (sharedPreferences.getString("role", null) == "teacher") AppScreen.TEACHER_DASHBOARD
    else if (sharedPreferences.getString("role", null) == "student") AppScreen.STUDENT_HOME
    else AppScreen.SPLASH
  )
  val currentScreen = _currentScreen.asStateFlow()

  // For teachers
  private val _activeTeacherId = MutableStateFlow<Int>(sharedPreferences.getInt("active_teacher_id", -1))
  val activeTeacherId = _activeTeacherId.asStateFlow()

  // Filtering state
  val searchQuery = MutableStateFlow("")
  val selectedAreaFilter = MutableStateFlow("Sabhi")
  val verifiedFilter = MutableStateFlow(false)
  val sortBy = MutableStateFlow("distance") // "distance", "rating", "fee"
  val selectedCategoryFilter = MutableStateFlow("Sabhi")

  // Student active tab ("home", "trials", "map")
  private val _activeStudentTab = MutableStateFlow("home")
  val activeStudentTab = _activeStudentTab.asStateFlow()

  // Selected teacher detail
  private val _selectedTeacherId = MutableStateFlow<Int?>(null)
  val selectedTeacherId = _selectedTeacherId.asStateFlow()

  // Toast / messages
  private val _toastMessage = MutableSharedFlow<String>()
  val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

  // Combined reactive teachers stream
  data class FilterParams(
    val query: String,
    val area: String,
    val verified: Boolean,
    val sort: String,
    val category: String
  )

  private val filterParamsFlow = combine(
    searchQuery,
    selectedAreaFilter,
    verifiedFilter,
    sortBy,
    selectedCategoryFilter
  ) { query, area, verified, sort, category ->
    FilterParams(query, area, verified, sort, category)
  }

  val filteredTeachers: StateFlow<List<TeacherEntity>> = combine(
    repository.allTeachers,
    filterParamsFlow
  ) { teachers, filter ->
    var list = teachers
    if (filter.category != "Sabhi") {
      list = list.filter { it.category == filter.category }
    }
    if (filter.query.isNotEmpty()) {
      list = list.filter {
        it.name.contains(filter.query, ignoreCase = true) ||
          it.subjects.contains(filter.query, ignoreCase = true) ||
          it.bio.contains(filter.query, ignoreCase = true)
      }
    }
    if (filter.area != "Sabhi") {
      list = list.filter { it.area == filter.area }
    }
    if (filter.verified) {
      list = list.filter { it.verified }
    }
    when (filter.sort) {
      "rating" -> list.sortedWith(compareByDescending<TeacherEntity> { it.premium }.thenByDescending { it.rating })
      "fee" -> list.sortedWith(compareBy<TeacherEntity> { !it.premium }.thenBy { it.fee })
      else -> list.sortedWith(compareBy<TeacherEntity> { !it.premium }.thenBy { it.distance }) // distance
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList()
  )

  // Student Bookings stream
  val studentBookings: StateFlow<List<BookingEntity>> = _studentPhone
    .flatMapLatest { phone ->
      if (phone.isNotEmpty()) repository.getBookingsForStudent(phone)
      else flowOf(emptyList())
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  // Teacher Bookings stream
  val teacherBookings: StateFlow<List<BookingEntity>> = _activeTeacherId
    .flatMapLatest { id ->
      if (id != -1) repository.getBookingsForTeacher(id)
      else flowOf(emptyList())
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  // Active Selected Teacher stream
  val selectedTeacher: StateFlow<TeacherEntity?> = _selectedTeacherId
    .flatMapLatest { id ->
      if (id != null) repository.getTeacherById(id)
      else flowOf(null)
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = null
    )

  // Active chat teacher ID and chat message stream
  private val _chatTeacherId = MutableStateFlow<Int?>(null)
  val chatTeacherId = _chatTeacherId.asStateFlow()

  val chatMessages: StateFlow<List<ChatMessageEntity>> = _chatTeacherId
    .flatMapLatest { id ->
      if (id != null) repository.getChatsForTeacher(id)
      else flowOf(emptyList())
    }.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  // Actions
  fun selectRole(role: String) {
    _currentRole.value = role
    _currentScreen.value = AppScreen.OTP
  }

  fun requestOtp(phone: String) {
    if (phone.length != 10) {
      viewModelScope.launch { _toastMessage.emit("10-digit mobile number daalein") }
      return
    }
    _studentPhone.value = phone
    sharedPreferences.edit().putString("phone", phone).apply()
    viewModelScope.launch { _toastMessage.emit("OTP bheja gaya (demo: koi bhi 4 digit)") }
  }

  fun verifyOtp(otp: String) {
    if (otp.length != 4) {
      viewModelScope.launch { _toastMessage.emit("4-digit OTP daalein") }
      return
    }
    val role = _currentRole.value
    sharedPreferences.edit().putString("role", role).apply()
    if (role == "teacher") {
      val savedTeacherId = sharedPreferences.getInt("active_teacher_id", -1)
      if (savedTeacherId != -1) {
        _activeTeacherId.value = savedTeacherId
        _currentScreen.value = AppScreen.TEACHER_DASHBOARD
        viewModelScope.launch { _toastMessage.emit("Welcome back, Teacher!") }
      } else {
        _currentScreen.value = AppScreen.TEACHER_FORM
      }
    } else {
      _currentScreen.value = AppScreen.STUDENT_HOME
      viewModelScope.launch { _toastMessage.emit("Verification successful!") }
    }
  }

  fun submitTeacherProfile(
    name: String,
    qualification: String,
    experience: Int,
    fee: Int,
    area: String,
    bio: String,
    subjects: List<String>,
    category: String = "Competitive Exams"
  ) {
    if (name.isEmpty() || qualification.isEmpty() || experience <= 0 || fee <= 0 || subjects.isEmpty()) {
      viewModelScope.launch { _toastMessage.emit("Sabhi zaroori fields bharein") }
      return
    }
    viewModelScope.launch {
      val newTeacher = TeacherEntity(
        name = name,
        subjects = subjects.joinToString(", "),
        qualification = qualification,
        experience = experience,
        fee = fee,
        area = area,
        distance = (0.5 + Math.random() * 5.0).let { "%.1f".format(it).toDouble() },
        rating = 0.0,
        verified = false,
        bio = bio,
        premium = false,
        category = category
      )
      val newId = repository.insertTeacher(newTeacher).toInt()
      _activeTeacherId.value = newId
      sharedPreferences.edit().putInt("active_teacher_id", newId).apply()
      _currentScreen.value = AppScreen.TEACHER_DASHBOARD
      _toastMessage.emit("Profile ban gaya! Verification pending.")
    }
  }

  fun approveTeacher(teacherId: Int) {
    viewModelScope.launch {
      val currentList = repository.allTeachers.flatMapLatest { flowOf(it) }.first()
      val teacher = currentList.find { it.id == teacherId }
      if (teacher != null) {
        val updated = teacher.copy(verified = true)
        repository.updateTeacher(updated)
        _toastMessage.emit("ID Verified! Green tick is active.")
      }
    }
  }

  fun togglePremium(teacherId: Int) {
    viewModelScope.launch {
      val currentList = repository.allTeachers.flatMapLatest { flowOf(it) }.first()
      val teacher = currentList.find { it.id == teacherId }
      if (teacher != null) {
        val updated = teacher.copy(premium = !teacher.premium)
        repository.updateTeacher(updated)
        val msg = if (updated.premium) "Premium Membership Activated!" else "Premium Downgraded."
        _toastMessage.emit(msg)
      }
    }
  }

  fun bookTrialClass(teacherId: Int, teacherName: String, teacherSubjects: String) {
    viewModelScope.launch {
      val phone = _studentPhone.value
      if (phone.isEmpty()) {
        _toastMessage.emit("Please login first")
        return@launch
      }
      val booking = BookingEntity(
        teacherId = teacherId,
        teacherName = teacherName,
        teacherSubjects = teacherSubjects,
        studentPhone = phone,
        bookingDate = "Tomorrow, 4:00 PM",
        status = "Pending"
      )
      repository.insertBooking(booking)
      _toastMessage.emit("Trial Class Booked! Teacher will connect.")
    }
  }

  fun updateBookingStatus(bookingId: Int, status: String) {
    viewModelScope.launch {
      val phone = _studentPhone.value
      val teacherId = _activeTeacherId.value
      val bookings = if (_currentRole.value == "student") {
        repository.getBookingsForStudent(phone).flatMapLatest { flowOf(it) }.first()
      } else {
        repository.getBookingsForTeacher(teacherId).flatMapLatest { flowOf(it) }.first()
      }
      val booking = bookings.find { it.id == bookingId }
      if (booking != null) {
        val updated = booking.copy(status = status)
        repository.updateBooking(updated)
        _toastMessage.emit("Trial request status updated to: $status")
      }
    }
  }

  fun openChat(teacherId: Int) {
    _chatTeacherId.value = teacherId
  }

  fun closeChat() {
    _chatTeacherId.value = null
  }

  fun sendChatMessage(text: String) {
    val teacherId = _chatTeacherId.value ?: return
    val role = _currentRole.value ?: "student"
    if (text.trim().isEmpty()) return
    viewModelScope.launch {
      val message = ChatMessageEntity(
        teacherId = teacherId,
        senderRole = role,
        messageText = text.trim()
      )
      repository.insertChatMessage(message)
    }
  }

  fun setStudentTab(tab: String) {
    _activeStudentTab.value = tab
  }

  fun viewTeacherDetail(teacherId: Int) {
    _selectedTeacherId.value = teacherId
    _currentScreen.value = AppScreen.TEACHER_DETAIL
  }

  fun navigateBack() {
    val screen = _currentScreen.value
    if (screen == AppScreen.TEACHER_DETAIL) {
      _currentScreen.value = AppScreen.STUDENT_HOME
    } else if (screen == AppScreen.OTP) {
      _currentScreen.value = AppScreen.SPLASH
    } else if (screen == AppScreen.TEACHER_FORM) {
      _currentScreen.value = AppScreen.SPLASH
    }
  }

  // Google Maps search state
  private val _mapSearchQuery = MutableStateFlow("")
  val mapSearchQuery = _mapSearchQuery.asStateFlow()

  private val _mapPlaces = MutableStateFlow<List<MapPlace>>(emptyList())
  val mapPlaces = _mapPlaces.asStateFlow()

  private val _isMapSearching = MutableStateFlow(false)
  val isMapSearching = _isMapSearching.asStateFlow()

  fun searchNearbyPlacesOnGoogleMaps(query: String, area: String) {
    if (query.isBlank()) return
    _isMapSearching.value = true
    _mapSearchQuery.value = query
    viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
      val apiKey = com.example.BuildConfig.GEMINI_API_KEY
      if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        val fallback = getFallbackPlaces(query, area)
        _mapPlaces.value = fallback
        _isMapSearching.value = false
        _toastMessage.emit("Showing offline study centers.")
        return@launch
      }

      val prompt = """
        Search Google Maps/Google Search for real study centers, public libraries, study rooms, coaching institutes, or tutoring centers matching: "$query" in the region: "$area" (or general area if not specified).
        Give me 5 real places with their correct names, addresses, ratings, phone numbers, and calculate their approximate distance from the center of $area.
        For coordinates: provide relative visual offset coordinates between -1.0 and 1.0 (where 0.0, 0.0 represents the user's current location at the center of $area, positive values are East/North, negative are West/South). Provide these as 'latitude' and 'longitude'.
        Return ONLY a valid JSON object matching this schema exactly:
        {
          "places": [
            {
              "name": "Name of the study hub",
              "address": "Full real address",
              "distance": "Approximate distance (e.g., 2.3 km)",
              "rating": "Rating (e.g., 4.5)",
              "latitude": 0.35,
              "longitude": -0.22,
              "phone": "Contact number (if available)",
              "type": "Library / Study Center / Coaching"
            }
          ]
        }
        Do NOT include any markdown code block or explanation outside JSON.
      """.trimIndent()

      val requestBodyJson = """
        {
          "contents": [
            {
              "parts": [
                {"text": ${org.json.JSONObject.quote(prompt)}}
              ]
            }
          ],
          "tools": [
            {"googleSearch": {}}
          ],
          "generationConfig": {
            "responseMimeType": "application/json"
          }
        }
      """.trimIndent()

      try {
        val client = okhttp3.OkHttpClient.Builder()
          .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
          .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
          .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
          .build()

        val mediaType = "application/json".toMediaTypeOrNull()
        val body = requestBodyJson.toRequestBody(mediaType)
        val request = okhttp3.Request.Builder()
          .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
          .post(body)
          .build()

        val response = client.newCall(request).execute()
        if (response.isSuccessful) {
          val responseStr = response.body?.string() ?: ""
          val jsonResponse = org.json.JSONObject(responseStr)
          val textResponse = jsonResponse
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")

          val parsedJson = org.json.JSONObject(textResponse.trim())
          val placesArray = parsedJson.getJSONArray("places")
          val list = mutableListOf<MapPlace>()
          for (i in 0 until placesArray.length()) {
            val p = placesArray.getJSONObject(i)
            list.add(
              MapPlace(
                id = "google_$i",
                name = p.optString("name", "Unknown Place"),
                address = p.optString("address", "No address listed"),
                distance = p.optString("distance", "1.5 km"),
                rating = p.optString("rating", "4.2"),
                latitude = p.optDouble("latitude", 0.0),
                longitude = p.optDouble("longitude", 0.0),
                phone = p.optString("phone", "No contact details"),
                type = p.optString("type", "Study Hub")
              )
            )
          }
          _mapPlaces.value = list
          _toastMessage.emit("Google Maps se places load ho gaye!")
        } else {
          val fallback = getFallbackPlaces(query, area)
          _mapPlaces.value = fallback
          _toastMessage.emit("Offline study centers loaded.")
        }
      } catch (e: Exception) {
        e.printStackTrace()
        val fallback = getFallbackPlaces(query, area)
        _mapPlaces.value = fallback
        _toastMessage.emit("Showing offline study centers.")
      } finally {
        _isMapSearching.value = false
      }
    }
  }

  private fun getFallbackPlaces(query: String, area: String): List<MapPlace> {
    val cleanQuery = query.lowercase()
    val isLibrary = cleanQuery.contains("lib") || cleanQuery.contains("pustak") || cleanQuery.contains("read")
    val isCoaching = cleanQuery.contains("coach") || cleanQuery.contains("center") || cleanQuery.contains("stud") || cleanQuery.contains("tut")

    val areaName = if (area == "Sabhi") "Raipur" else area

    return if (isLibrary) {
      listOf(
        MapPlace("f1", "Central Public Library", "Near Town Hall, $areaName", "1.2 km", "4.6", 0.25, -0.32, "+91 771 405 8821", "Library"),
        MapPlace("f2", "Elite Study Zone & Library", "Main Market, $areaName", "2.1 km", "4.8", -0.45, 0.15, "+91 911 123 4567", "Library"),
        MapPlace("f3", "Youth Reading Room", "Vidya Nagar, $areaName", "3.0 km", "4.2", 0.12, 0.55, "+91 888 999 1111", "Library")
      )
    } else if (isCoaching) {
      listOf(
        MapPlace("f1", "Career Launcher Academy", "VIP Road, $areaName", "0.8 km", "4.5", -0.15, -0.22, "+91 771 505 1122", "Coaching"),
        MapPlace("f2", "Toppers Study Point", "Sector 4, $areaName", "1.7 km", "4.7", 0.52, -0.11, "+91 999 333 4444", "Coaching"),
        MapPlace("f3", "Apex Competitive Exams Coaching", "Chowk Area, $areaName", "2.5 km", "4.4", -0.32, 0.42, "+91 777 888 9990", "Coaching")
      )
    } else {
      listOf(
        MapPlace("f1", "Vidyapeeth Public Study Room", "Rajendra Nagar, $areaName", "1.4 km", "4.5", 0.12, -0.42, "+91 987 654 3210", "Study Center"),
        MapPlace("f2", "Chanakya IAS Study Circle", "Gandhi Chowk, $areaName", "2.3 km", "4.6", -0.28, 0.33, "+91 912 345 6789", "Coaching"),
        MapPlace("f3", "Saraswati Library & Computer Lab", "Subhash Ward, $areaName", "3.1 km", "4.3", 0.45, 0.25, "+91 812 345 6780", "Library")
      )
    }
  }

  fun logout() {
    _currentRole.value = null
    _studentPhone.value = ""
    _activeTeacherId.value = -1
    _selectedTeacherId.value = null
    _chatTeacherId.value = null
    sharedPreferences.edit().clear().apply()
    _currentScreen.value = AppScreen.SPLASH
    viewModelScope.launch { _toastMessage.emit("Logged out successfully.") }
  }

  companion object {
    val allCities = listOf(
      // West Bengal
      "Kolkata", "Siliguri", "Durgapur", "Asansol", "Kharagpur",
      // Bihar
      "Patna", "Gaya", "Muzaffarpur", "Bhagalpur", "Darbhanga",
      // Jharkhand
      "Ranchi", "Jamshedpur", "Dhanbad", "Bokaro",
      // Metro Cities
      "Delhi NCR", "Mumbai", "Bengaluru", "Chennai", "Hyderabad", "Pune",
      // Chhattisgarh (Existing)
      "Raipur", "Bilaspur", "Durg", "Korba", "Champa"
    )
  }
}

// Google Maps Place entity
data class MapPlace(
  val id: String,
  val name: String,
  val address: String,
  val distance: String,
  val rating: String,
  val latitude: Double,
  val longitude: Double,
  val phone: String,
  val type: String
)
