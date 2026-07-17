package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BookingEntity
import com.example.data.ChatMessageEntity
import com.example.data.TeacherEntity
import com.example.ui.AppScreen
import com.example.ui.TutorViewModel
import com.example.ui.MapPlace
import com.example.ui.AppLanguage
import com.example.ui.TranslationProvider
import com.example.ui.stringResourceLocalized
import com.example.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        val viewModel: TutorViewModel = viewModel()
        val context = LocalContext.current

        // Handle native dynamic toast notifications
        LaunchedEffect(Unit) {
          viewModel.toastMessage.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
          }
        }

        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background
        ) {
          AppNavigationContainer(viewModel)
        }
      }
    }
  }
}

@Composable
fun AppNavigationContainer(viewModel: TutorViewModel) {
  val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()

  Scaffold(
    modifier = Modifier
      .fillMaxSize()
      .safeDrawingPadding()
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (currentScreen) {
        AppScreen.SPLASH -> SplashScreen(viewModel)
        AppScreen.OTP -> OtpScreen(viewModel)
        AppScreen.TEACHER_FORM -> TeacherFormScreen(viewModel)
        AppScreen.TEACHER_DASHBOARD -> TeacherDashboardScreen(viewModel)
        AppScreen.STUDENT_HOME -> StudentHomeScreen(viewModel)
        AppScreen.TEACHER_DETAIL -> TeacherDetailScreen(viewModel)
      }

      // Overlapping Dynamic Chat Modal (Floating Sheet)
      ChatModalOverlay(viewModel)
    }
  }
}

// 1. SPLASH SCREEN
@Composable
fun SplashScreen(viewModel: TutorViewModel) {
  val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(GreenForest, GreenForestDark)
        )
      )
      .padding(24.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = "Ola/Uber jaisa, padhai ke liye",
      color = Marigold,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 2.sp,
      modifier = Modifier.padding(bottom = 8.dp)
    )

    Text(
      text = stringResourceLocalized("app_name", viewModel),
      color = CreamLight,
      fontSize = 40.sp,
      fontWeight = FontWeight.Black,
      fontStyle = FontStyle.Italic,
      modifier = Modifier.padding(bottom = 12.dp)
    )

    Text(
      text = stringResourceLocalized("splash_tagline", viewModel),
      color = CreamDark.copy(alpha = 0.85f),
      fontSize = 14.sp,
      textAlign = TextAlign.Center,
      lineHeight = 20.sp,
      modifier = Modifier
        .padding(bottom = 24.dp)
        .widthIn(max = 280.dp)
    )

    // Language Toggle Chips
    Text(
      text = "भाषा चुनें / Select Language / ভাষা নির্বাচন করুন",
      color = Marigold,
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(bottom = 10.dp)
    )

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 36.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      AppLanguage.values().forEach { lang ->
        val isSelected = currentLanguage == lang
        Box(
          modifier = Modifier
            .padding(horizontal = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Marigold else White.copy(alpha = 0.15f))
            .clickable { viewModel.setLanguage(lang) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = lang.nativeName,
            color = if (isSelected) GreenForestDark else White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }

    Text(
      text = stringResourceLocalized("select_role", viewModel),
      color = CreamLight,
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(bottom = 12.dp)
    )

    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { viewModel.selectRole("student") }
        .testTag("student_role_button"),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = CreamLight)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search Tutors",
            tint = GreenForest,
            modifier = Modifier.size(28.dp)
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = stringResourceLocalized("i_am_student", viewModel),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = GreenForestDark
            )
            Text(
              text = stringResourceLocalized("student_subtitle", viewModel),
              fontSize = 11.sp,
              color = MutedSage
            )
          }
        }
        Icon(
          imageVector = Icons.Default.ArrowForward,
          contentDescription = "Next",
          tint = GreenForest
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Card(
      modifier = Modifier
        .fillMaxWidth()
        .border(2.dp, Marigold, RoundedCornerShape(16.dp))
        .clickable { viewModel.selectRole("teacher") }
        .testTag("teacher_role_button"),
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.School,
            contentDescription = "Teacher Registration",
            tint = Marigold,
            modifier = Modifier.size(28.dp)
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = stringResourceLocalized("i_am_teacher", viewModel),
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = CreamLight
            )
            Text(
              text = stringResourceLocalized("teacher_subtitle", viewModel),
              fontSize = 11.sp,
              color = CreamDark.copy(alpha = 0.7f)
            )
          }
        }
        Icon(
          imageVector = Icons.Default.ArrowForward,
          contentDescription = "Next",
          tint = Marigold
        )
      }
    }

    Spacer(modifier = Modifier.height(32.dp))

    Surface(
      color = Marigold.copy(alpha = 0.15f),
      shape = RoundedCornerShape(20.dp),
      border = BorderStroke(1.dp, Marigold),
      modifier = Modifier.padding(bottom = 12.dp)
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.OfflineBolt,
          contentDescription = null,
          tint = Marigold,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResourceLocalized("powered_by", viewModel),
          color = CreamLight,
          fontSize = 12.sp,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = 1.sp
        )
      }
    }

    Text(
      text = "Demo prototype — Room & Live state integrated",
      color = CreamLight.copy(alpha = 0.4f),
      fontSize = 10.sp,
      textAlign = TextAlign.Center
    )
  }
}

// 2. OTP VERIFICATION SCREEN
@Composable
fun OtpScreen(viewModel: TutorViewModel) {
  var phoneVal by remember { mutableStateOf("") }
  var otpVal by remember { mutableStateOf("") }
  var isOtpSent by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(CreamLight)
  ) {
    // Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = { viewModel.navigateBack() }) {
        Icon(
          imageVector = Icons.Default.ArrowBack,
          contentDescription = "Back",
          tint = GreenForest
        )
      }
      Text(
        text = "Mobile Verification",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = GreenForestDark
      )
    }

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp)
    ) {
      Text(
        text = "Apna 10-digit mobile number daalein. Hum verification OTP bhejenge (demo mein koi bhi 4-digit numeric input chalega).",
        fontSize = 14.sp,
        color = MutedSage,
        modifier = Modifier.padding(bottom = 24.dp)
      )

      Text(
        text = "Mobile Number",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = GreenForest,
        modifier = Modifier.padding(bottom = 6.dp)
      )

      OutlinedTextField(
        value = phoneVal,
        onValueChange = { if (it.length <= 10) phoneVal = it.filter { c -> c.isDigit() } },
        placeholder = { Text("98XXXXXXXX") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 16.dp)
          .testTag("phone_input"),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = GreenForest,
          unfocusedBorderColor = GrayBorder
        ),
        shape = RoundedCornerShape(12.dp)
      )

      Button(
        onClick = {
          if (phoneVal.length == 10) {
            viewModel.requestOtp(phoneVal)
            isOtpSent = true
          } else {
            viewModel.requestOtp(phoneVal) // triggers ViewModel validation
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("send_otp_button"),
        colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
        shape = RoundedCornerShape(12.dp)
      ) {
        Text("OTP Bhejein", fontWeight = FontWeight.Bold, color = CreamLight)
      }

      if (isOtpSent) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
          text = "OTP Enter Karein",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = GreenForest,
          modifier = Modifier.padding(bottom = 6.dp)
        )

        OutlinedTextField(
          value = otpVal,
          onValueChange = { if (it.length <= 4) otpVal = it.filter { c -> c.isDigit() } },
          placeholder = { Text("••••") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .testTag("otp_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GreenForest,
            unfocusedBorderColor = GrayBorder
          ),
          shape = RoundedCornerShape(12.dp),
          textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center)
        )

        Button(
          onClick = { viewModel.verifyOtp(otpVal) },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("verify_otp_button"),
          colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Verify Karein", fontWeight = FontWeight.Bold, color = CreamLight)
        }
      }
    }
  }
}

// 3. TEACHER PROFILE FORM SCREEN
@Composable
fun TeacherFormScreen(viewModel: TutorViewModel) {
  var name by remember { mutableStateOf("") }
  var qualification by remember { mutableStateOf("") }
  var experienceStr by remember { mutableStateOf("") }
  var feeStr by remember { mutableStateOf("") }
  var area by remember { mutableStateOf("Bilaspur") }
  var bio by remember { mutableStateOf("") }

  val subjectsList = listOf(
    "Maths (SSC/Railway)",
    "Reasoning",
    "General Science",
    "English",
    "GK/Current Affairs",
    "Computer Basics"
  )
  val selectedSubjects = remember { mutableStateListOf<String>() }

  val areas = TutorViewModel.allCities
  var areaExpanded by remember { mutableStateOf(false) }

  val categories = listOf(
    "Class 1-5",
    "Class 6-10",
    "Class 11-12",
    "Competitive Exams",
    "Technical & Engineering",
    "Medical & Nursing"
  )
  var selectedCategory by remember { mutableStateOf("Competitive Exams") }
  var categoryExpanded by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(CreamLight)
  ) {
    // Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = { viewModel.navigateBack() }) {
        Icon(
          imageVector = Icons.Default.ArrowBack,
          contentDescription = "Back",
          tint = GreenForest
        )
      }
      Text(
        text = "Create Teacher Profile",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = GreenForestDark
      )
    }

    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 24.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      item {
        Text(
          text = "Poora Naam",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = GreenForest
        )
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          placeholder = { Text("e.g. Rakesh Sir") },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("t_name_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GreenForest,
            unfocusedBorderColor = GrayBorder
          ),
          shape = RoundedCornerShape(12.dp)
        )
      }

      item {
        Text(
          text = "Subjects (Select multiple)",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = GreenForest,
          modifier = Modifier.padding(bottom = 6.dp)
        )
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          subjectsList.forEach { subj ->
            val isSelected = selectedSubjects.contains(subj)
            FilterChip(
              selected = isSelected,
              onClick = {
                if (isSelected) selectedSubjects.remove(subj)
                else selectedSubjects.add(subj)
              },
              label = { Text(subj, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = GreenForest,
                selectedLabelColor = CreamLight,
                containerColor = CreamDark,
                labelColor = GreenForestDark
              )
            )
          }
        }
      }

      item {
        Text(
          text = "Qualification",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = GreenForest
        )
        OutlinedTextField(
          value = qualification,
          onValueChange = { qualification = it },
          placeholder = { Text("e.g. M.Sc Maths, B.Ed") },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("t_qual_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GreenForest,
            unfocusedBorderColor = GrayBorder
          ),
          shape = RoundedCornerShape(12.dp)
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Experience (saal)",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = GreenForest
            )
            OutlinedTextField(
              value = experienceStr,
              onValueChange = { experienceStr = it.filter { c -> c.isDigit() } },
              placeholder = { Text("e.g. 3") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("t_exp_input"),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenForest,
                unfocusedBorderColor = GrayBorder
              ),
              shape = RoundedCornerShape(12.dp)
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Fees (₹/mahina)",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = GreenForest
            )
            OutlinedTextField(
              value = feeStr,
              onValueChange = { feeStr = it.filter { c -> c.isDigit() } },
              placeholder = { Text("e.g. 600") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("t_fee_input"),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenForest,
                unfocusedBorderColor = GrayBorder
              ),
              shape = RoundedCornerShape(12.dp)
            )
          }
        }
      }

      item {
        Text(
          text = "Select Category (Choose Level)",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = GreenForest
        )
        Box {
          OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
              IconButton(onClick = { categoryExpanded = true }) {
                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
              }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GreenForest,
              unfocusedBorderColor = GrayBorder
            ),
            shape = RoundedCornerShape(12.dp)
          )
          DropdownMenu(
            expanded = categoryExpanded,
            onDismissRequest = { categoryExpanded = false },
            modifier = Modifier.fillMaxWidth(0.8f)
          ) {
            categories.forEach { cat ->
              DropdownMenuItem(
                text = { Text(cat) },
                onClick = {
                  selectedCategory = cat
                  categoryExpanded = false
                }
              )
            }
          }
        }
      }

      item {
        Text(
          text = "Select Area",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = GreenForest
        )
        Box {
          OutlinedTextField(
            value = area,
            onValueChange = {},
            readOnly = true,
            trailingIcon = {
              IconButton(onClick = { areaExpanded = true }) {
                Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
              }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = GreenForest,
              unfocusedBorderColor = GrayBorder
            ),
            shape = RoundedCornerShape(12.dp)
          )
          DropdownMenu(
            expanded = areaExpanded,
            onDismissRequest = { areaExpanded = false },
            modifier = Modifier.fillMaxWidth(0.8f)
          ) {
            areas.forEach { a ->
              DropdownMenuItem(
                text = { Text(a) },
                onClick = {
                  area = a
                  areaExpanded = false
                }
              )
            }
          }
        }
      }

      item {
        Text(
          text = "Short Bio (Students ko dikhega)",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = GreenForest
        )
        OutlinedTextField(
          value = bio,
          onValueChange = { bio = it },
          placeholder = { Text("e.g. 6 saal se SSC/Railway aspirants ko Maths padha raha hoon...") },
          minLines = 3,
          maxLines = 5,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("t_bio_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GreenForest,
            unfocusedBorderColor = GrayBorder
          ),
          shape = RoundedCornerShape(12.dp)
        )
      }

      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, Brush.linearGradient(listOf(MutedSage, GrayBorder)), RoundedCornerShape(12.dp))
            .background(CreamDark.copy(alpha = 0.5f))
            .padding(16.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.CloudUpload,
              contentDescription = "Upload",
              tint = GreenForest,
              modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "ID Proof Upload (Aadhaar/Marksheet)",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = GreenForestDark
            )
            Text(
              text = "Verification ke liye zaroori — students ko 'Verified' green tick milega.",
              fontSize = 10.sp,
              color = MutedSage,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(top = 2.dp)
            )
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(16.dp))
      }
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shadowElevation = 8.dp,
      color = CreamLight
    ) {
      Button(
        onClick = {
          val exp = experienceStr.toIntOrNull() ?: 0
          val fee = feeStr.toIntOrNull() ?: 0
          viewModel.submitTeacherProfile(
            name = name,
            qualification = qualification,
            experience = exp,
            fee = fee,
            area = area,
            bio = bio,
            subjects = selectedSubjects,
            category = selectedCategory
          )
        },
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp)
          .height(50.dp)
          .testTag("submit_profile_button"),
        colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
        shape = RoundedCornerShape(12.dp)
      ) {
        Text("Profile Save Karein", fontWeight = FontWeight.Bold, color = CreamLight)
      }
    }
  }
}

// 4. TEACHER DASHBOARD SCREEN
@Composable
fun TeacherDashboardScreen(viewModel: TutorViewModel) {
  val teachers by viewModel.filteredTeachers.collectAsStateWithLifecycle()
  val activeId by viewModel.activeTeacherId.collectAsStateWithLifecycle()
  val teacherBookings by viewModel.teacherBookings.collectAsStateWithLifecycle()

  val currentTeacher = teachers.find { it.id == activeId }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(CreamLight)
  ) {
    // Custom Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Text(
        text = "Aapka Dashboard",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = GreenForestDark
      )
      Button(
        onClick = { viewModel.logout() },
        colors = ButtonDefaults.buttonColors(containerColor = RedAlabaster),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Logout, contentDescription = "Logout", tint = CreamLight, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Logout", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CreamLight)
        }
      }
    }

    if (currentTeacher == null) {
      // Empty / Fallback
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No teacher profile active. Please re-register.")
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Teacher Detail Card
        item {
          CardWithMarigoldLeftLine {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = currentTeacher.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GreenForestDark
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  if (currentTeacher.verified) {
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(GreenForest)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                      Text("✓ Verified", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = CreamLight)
                    }
                  } else {
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(MutedSage.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                      Text("Pending Verification", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MutedSage)
                    }
                  }
                }
                Text(
                  text = "₹${currentTeacher.fee}/mo",
                  fontSize = 16.sp,
                  fontWeight = FontWeight.Black,
                  color = GreenForest
                )
              }

              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = currentTeacher.subjects,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = GreenForest
              )
              Text(
                text = "${currentTeacher.qualification} • ${currentTeacher.experience} saal exp • ${currentTeacher.area}",
                fontSize = 11.sp,
                color = MutedSage,
                modifier = Modifier.padding(top = 2.dp)
              )

              if (!currentTeacher.verified) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                  onClick = { viewModel.approveTeacher(currentTeacher.id) },
                  colors = ButtonDefaults.buttonColors(containerColor = GreenForestDark),
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text("Demo: ID Verify Karo (Admin Action)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CreamLight)
                }
              }
            }
          }
        }

        // Stats Row (Views, Trials, Rating)
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            StatCard(modifier = Modifier.weight(1f), title = "128", subtitle = "Profile Views")
            StatCard(modifier = Modifier.weight(1f), title = "${teacherBookings.size}", subtitle = "Trial Requests")
            StatCard(modifier = Modifier.weight(1f), title = if (currentTeacher.rating == 0.0) "—" else currentTeacher.rating.toString(), subtitle = "Rating")
          }
        }

        // Premium Booster Promotion Card
        item {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { viewModel.togglePremium(currentTeacher.id) },
            colors = CardDefaults.cardColors(
              containerColor = if (currentTeacher.premium) Marigold.copy(alpha = 0.15f) else CreamDark
            ),
            shape = RoundedCornerShape(16.dp),
            border = borderForPremium(currentTeacher.premium)
          ) {
            Row(
              modifier = Modifier.padding(16.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = if (currentTeacher.premium) Icons.Default.Star else Icons.Default.OfflineBolt,
                contentDescription = "Premium",
                tint = Marigold,
                modifier = Modifier.size(36.dp)
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = if (currentTeacher.premium) "Premium Booster Active! 🌟" else "Paisa Kamaayein: Premium Member banein!",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = GreenForestDark
                )
                Text(
                  text = if (currentTeacher.premium) "Your profile is boosted to top spot of student search results nearby." else "Get 3x more students by showing on top of student's nearby tutor searches. Click to toggle demo premium.",
                  fontSize = 11.sp,
                  color = MutedSage,
                  lineHeight = 15.sp
                )
              }
            }
          }
        }

        // Trial Requests Header
        item {
          Text(
            text = "Student Trial Requests",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = GreenForestDark,
            modifier = Modifier.padding(top = 8.dp)
          )
        }

        if (teacherBookings.isEmpty()) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
              contentAlignment = Alignment.Center
            ) {
              Text("Abhi koi trial class request nahi hai.", fontSize = 13.sp, color = MutedSage)
            }
          }
        } else {
          items(teacherBookings) { booking ->
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = White),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              shape = RoundedCornerShape(12.dp)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Text(
                      text = "Student: ${booking.studentPhone}",
                      fontSize = 14.sp,
                      fontWeight = FontWeight.Bold,
                      color = GreenForestDark
                    )
                    Text(
                      text = "Date: ${booking.bookingDate}",
                      fontSize = 11.sp,
                      color = MutedSage
                    )
                  }
                  // Status tag
                  StatusBadge(booking.status)
                }

                if (booking.status == "Pending") {
                  Spacer(modifier = Modifier.height(12.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Button(
                      onClick = { viewModel.updateBookingStatus(booking.id, "Approved") },
                      modifier = Modifier.weight(1f),
                      colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
                      shape = RoundedCornerShape(8.dp)
                    ) {
                      Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CreamLight)
                    }

                    OutlinedButton(
                      onClick = { viewModel.updateBookingStatus(booking.id, "Rejected") },
                      modifier = Modifier.weight(1f),
                      border = BorderStroke(1.dp, RedAlabaster),
                      colors = ButtonDefaults.outlinedButtonColors(contentColor = RedAlabaster),
                      shape = RoundedCornerShape(8.dp)
                    ) {
                      Text("Reject", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                  }
                }

                // Add instant direct chat option
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.openChat(currentTeacher.id) }
                    .background(CreamDark.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center
                ) {
                  Icon(Icons.Default.Chat, contentDescription = "Chat", tint = GreenForest, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Connect directly on Chat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GreenForest)
                }
              }
            }
          }
        }

        item {
          Spacer(modifier = Modifier.height(32.dp))
        }
      }
    }
  }
}

// 5. STUDENT HOME SCREEN
@Composable
fun StudentHomeScreen(viewModel: TutorViewModel) {
  val teachers by viewModel.filteredTeachers.collectAsStateWithLifecycle()
  val query by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedArea by viewModel.selectedAreaFilter.collectAsStateWithLifecycle()
  val verifiedOnly by viewModel.verifiedFilter.collectAsStateWithLifecycle()
  val activeTab by viewModel.activeStudentTab.collectAsStateWithLifecycle()
  val studentPhone by viewModel.studentPhone.collectAsStateWithLifecycle()
  val bookings by viewModel.studentBookings.collectAsStateWithLifecycle()
  val sortBy by viewModel.sortBy.collectAsStateWithLifecycle()

  val areas = listOf("Sabhi") + TutorViewModel.allCities

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(CreamLight)
  ) {
    // Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column {
        Text(
          text = "Padhai Paas",
          fontSize = 22.sp,
          fontWeight = FontWeight.Black,
          fontStyle = FontStyle.Italic,
          color = GreenForest
        )
        Text(
          text = "Find Tutors like Ola/Uber",
          fontSize = 11.sp,
          color = MutedSage,
          fontWeight = FontWeight.SemiBold
        )
      }

      IconButton(onClick = { viewModel.logout() }) {
        Icon(
          imageVector = Icons.Default.Logout,
          contentDescription = "Logout",
          tint = RedAlabaster
        )
      }
    }

    when (activeTab) {
      "home" -> {
        // Explore Categories matchmaking header
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Choose level to match",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = GreenForestDark
          )
          Text(
            text = "Powered by Amar patna6838",
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Marigold
          )
        }

        // Matchmaking categories carousel
        val categoriesList = listOf(
          Triple("Sabhi", "All Levels", Icons.Default.Layers),
          Triple("Class 1-5", "Primary School", Icons.Default.Face),
          Triple("Class 6-10", "High School", Icons.Default.Book),
          Triple("Class 11-12", "Hr. Secondary", Icons.Default.Science),
          Triple("Competitive Exams", "UPSC, SSC, Rly", Icons.Default.Star),
          Triple("Technical & Engineering", "Engg & Diploma", Icons.Default.Build),
          Triple("Medical & Nursing", "Nursing & NEET", Icons.Default.Favorite)
        )
        val selectedCategory by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()

        LazyRow(
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(categoriesList) { (id, label, icon) ->
            val isSelected = selectedCategory == id
            Card(
              onClick = { viewModel.selectedCategoryFilter.value = id },
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (isSelected) GreenForest else White
              ),
              border = BorderStroke(1.2.dp, if (isSelected) Marigold else GrayBorder.copy(alpha = 0.5f)),
              modifier = Modifier.width(135.dp).height(74.dp)
            ) {
              Column(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = if (isSelected) CreamLight else GreenForest,
                  modifier = Modifier.size(18.dp)
                )
                Column {
                  Text(
                    text = id,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) White else GreenForestDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = label,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) CreamLight.copy(alpha = 0.85f) else MutedSage,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            }
          }
        }

        // Search Bar
        OutlinedTextField(
          value = query,
          onValueChange = { viewModel.searchQuery.value = it },
          placeholder = { Text("Subject search karein... e.g. Physics") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MutedSage) },
          trailingIcon = {
            if (query.isNotEmpty()) {
              IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                Icon(Icons.Default.Close, contentDescription = "Clear", tint = MutedSage)
              }
            }
          },
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("search_input"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GreenForest,
            unfocusedBorderColor = GrayBorder,
            focusedContainerColor = White,
            unfocusedContainerColor = White
          ),
          shape = RoundedCornerShape(12.dp),
          singleLine = true
        )

      // Filter chips row
      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Area dropdown chip
        item {
          var showAreaMenu by remember { mutableStateOf(false) }
          Box {
            InputChip(
              selected = selectedArea != "Sabhi",
              onClick = { showAreaMenu = true },
              label = { Text("Area: $selectedArea", fontSize = 11.sp) },
              trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            DropdownMenu(
              expanded = showAreaMenu,
              onDismissRequest = { showAreaMenu = false }
            ) {
              areas.forEach { a ->
                DropdownMenuItem(
                  text = { Text(a) },
                  onClick = {
                    viewModel.selectedAreaFilter.value = a
                    showAreaMenu = false
                  }
                )
              }
            }
          }
        }

        // Verified only chip
        item {
          InputChip(
            selected = verifiedOnly,
            onClick = { viewModel.verifiedFilter.value = !verifiedOnly },
            label = { Text("✓ Verified Only", fontSize = 11.sp) }
          )
        }

        // Sort By chip
        item {
          var showSortMenu by remember { mutableStateOf(false) }
          Box {
            InputChip(
              selected = true,
              onClick = { showSortMenu = true },
              label = { Text("Sort: ${sortBy.capitalize()}", fontSize = 11.sp) },
              trailingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            DropdownMenu(
              expanded = showSortMenu,
              onDismissRequest = { showSortMenu = false }
            ) {
              listOf("distance" to "Nearby Distance", "rating" to "Rating", "fee" to "Fees (Low to High)").forEach { pair ->
                DropdownMenuItem(
                  text = { Text(pair.second) },
                  onClick = {
                    viewModel.sortBy.value = pair.first
                    showSortMenu = false
                  }
                )
              }
            }
          }
        }
      }

      // Teachers List
      if (teachers.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(24.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.School, contentDescription = "No teachers", tint = MutedSage, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Aapki search ke hisab se koi teacher nahi mila.", fontSize = 14.sp, color = MutedSage, textAlign = TextAlign.Center)
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(teachers) { teacher ->
            TeacherRowCard(teacher, viewModel)
          }
          item {
            Spacer(modifier = Modifier.height(16.dp))
          }
        }
      }
      }
      "map" -> {
        Box(modifier = Modifier.weight(1f)) {
          NearbyRadarMapScreen(viewModel)
        }
      }
      else -> {
        // "My Trials" tab
        Text(
        text = "Mere Booked Trials",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = GreenForestDark,
        modifier = Modifier.padding(16.dp)
      )

      if (bookings.isEmpty()) {
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.School, contentDescription = "No trials", tint = MutedSage, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Abhi aapka koi active trial booking nahi hai.", fontSize = 13.sp, color = MutedSage)
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(bookings) { b ->
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = White),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              shape = RoundedCornerShape(12.dp)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Text(
                      text = b.teacherName,
                      fontSize = 15.sp,
                      fontWeight = FontWeight.Bold,
                      color = GreenForestDark
                    )
                    Text(
                      text = b.teacherSubjects,
                      fontSize = 11.sp,
                      color = MutedSage
                    )
                  }
                  StatusBadge(b.status)
                }

                Divider(modifier = Modifier.padding(vertical = 10.dp), color = GrayBorder)

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Time: ${b.bookingDate}",
                    fontSize = 11.sp,
                    color = MutedSage
                  )

                  Button(
                    onClick = { viewModel.openChat(b.teacherId) },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
                    shape = RoundedCornerShape(8.dp)
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(12.dp), tint = CreamLight)
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Chat", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CreamLight)
                    }
                  }
                }
              }
            }
          }
          item {
            Spacer(modifier = Modifier.height(16.dp))
          }
        }
      }
    }

    }

    // Bottom Navigation Bar
    BottomNavigationBar(activeTab, viewModel)
  }
}

// 6. TEACHER DETAIL SCREEN
@Composable
fun TeacherDetailScreen(viewModel: TutorViewModel) {
  val teacher by viewModel.selectedTeacher.collectAsStateWithLifecycle()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(CreamLight)
  ) {
    // Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = { viewModel.navigateBack() }) {
        Icon(
          imageVector = Icons.Default.ArrowBack,
          contentDescription = "Back",
          tint = GreenForest
        )
      }
      Text(
        text = "Tutor Profile",
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = GreenForestDark
      )
    }

    if (teacher == null) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    } else {
      val t = teacher!!
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Hero Avatar & basic info card
        item {
          CardWithMarigoldLeftLine {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(64.dp)
                  .clip(CircleShape)
                  .background(GreenForest),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = t.name.firstOrNull()?.toString() ?: "T",
                  color = CreamLight,
                  fontSize = 24.sp,
                  fontWeight = FontWeight.Bold
                )
              }

              Spacer(modifier = Modifier.width(16.dp))

              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = t.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GreenForestDark
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  if (t.verified) {
                    Icon(
                      imageVector = Icons.Default.CheckCircle,
                      contentDescription = "Verified",
                      tint = GreenForest,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }
                Text(
                  text = t.qualification,
                  fontSize = 12.sp,
                  color = MutedSage
                )
                Text(
                  text = "${t.experience} saal ka experience • ${t.area}",
                  fontSize = 11.sp,
                  color = MutedSage,
                  fontWeight = FontWeight.Medium
                )
              }

              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = "₹${t.fee}",
                  fontSize = 18.sp,
                  fontWeight = FontWeight.Black,
                  color = GreenForest
                )
                Text(
                  text = "/month",
                  fontSize = 10.sp,
                  color = MutedSage
                )
              }
            }
          }
        }

        // Stats card (rating + distance)
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(CreamDark)
                .padding(12.dp),
              contentAlignment = Alignment.Center
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Marigold, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (t.rating == 0.0) "New Tutor" else "${t.rating} Rating",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = GreenForestDark
                )
              }
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(CreamDark)
                .padding(12.dp),
              contentAlignment = Alignment.Center
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, contentDescription = null, tint = GreenForest, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "${t.distance} km door",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = GreenForestDark
                )
              }
            }
          }
        }

        // Bio section
        item {
          Column {
            Text(
              text = "Short Bio",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = GreenForestDark,
              modifier = Modifier.padding(bottom = 4.dp)
            )
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = White),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
              Text(
                text = "\"${t.bio.ifEmpty { "Competitive exam aspirants ke liye special dynamic sessions." }}\"",
                fontSize = 13.sp,
                fontStyle = FontStyle.Italic,
                color = GreenForestDark,
                lineHeight = 18.sp,
                modifier = Modifier.padding(16.dp)
              )
            }
          }
        }

        // Subject list badges
        item {
          Column {
            Text(
              text = "Subjects Padhaate Hain",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = GreenForestDark,
              modifier = Modifier.padding(bottom = 6.dp)
            )
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              t.subjects.split(", ").forEach { subj ->
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(GreenForest)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                  Text(
                    text = subj,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CreamLight
                  )
                }
              }
            }
          }
        }

        // Booking & Chat Action Row
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { viewModel.bookTrialClass(t.id, t.name, t.subjects) },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("book_trial_button"),
              colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
              shape = RoundedCornerShape(12.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.School, contentDescription = null, tint = CreamLight)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Book Free Trial Class", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CreamLight)
              }
            }

            OutlinedButton(
              onClick = { viewModel.openChat(t.id) },
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("direct_chat_button"),
              border = BorderStroke(1.5.dp, Marigold),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = Marigold),
              shape = RoundedCornerShape(12.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Chat, contentDescription = null, tint = Marigold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Direct Chat (Privacy Safe)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }

        // Student Reviews Title
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Student Reviews",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold,
              color = GreenForestDark
            )
          }
        }

        // Render reviews list + default mockup review
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(
              modifier = Modifier.fillMaxWidth(),
              colors = CardDefaults.cardColors(containerColor = White),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Ankit Kumar", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GreenForestDark)
                  Row {
                    repeat(5) { Icon(Icons.Default.Star, contentDescription = null, tint = Marigold, modifier = Modifier.size(12.dp)) }
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Bahut achhe se details me padhate hain. Shortcut formulas aur tricks SSC exam me help krti hain.",
                  fontSize = 11.sp,
                  color = MutedSage,
                  lineHeight = 15.sp
                )
              }
            }

            // Let students write review block (simulate and update state)
            StudentReviewComposer(t, viewModel)
          }
        }

        item {
          Spacer(modifier = Modifier.height(32.dp))
        }
      }
    }
  }
}

// Custom Review Composer
@Composable
fun StudentReviewComposer(teacher: TeacherEntity, viewModel: TutorViewModel) {
  var textVal by remember { mutableStateOf("") }
  var ratingVal by remember { mutableStateOf(5) }
  val scope = rememberCoroutineScope()

  Card(
    modifier = Modifier.fillMaxWidth(),
    border = BorderStroke(1.dp, GrayBorder),
    colors = CardDefaults.cardColors(containerColor = CreamDark.copy(alpha = 0.4f)),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Text("Write your Review", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GreenForest)
      Row(
        modifier = Modifier.padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        repeat(5) { index ->
          val starIndex = index + 1
          Icon(
            imageVector = if (starIndex <= ratingVal) Icons.Default.Star else Icons.Outlined.StarBorder,
            contentDescription = null,
            tint = Marigold,
            modifier = Modifier
              .size(24.dp)
              .clickable { ratingVal = starIndex }
          )
        }
      }

      OutlinedTextField(
        value = textVal,
        onValueChange = { textVal = it },
        placeholder = { Text("Apna feedback likhein...", fontSize = 11.sp) },
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = GreenForest,
          unfocusedBorderColor = GrayBorder,
          focusedContainerColor = White,
          unfocusedContainerColor = White
        ),
        shape = RoundedCornerShape(8.dp)
      )

      Button(
        onClick = {
          if (textVal.trim().isNotEmpty()) {
            scope.launch {
              // Calculate new rating
              val currentRating = teacher.rating
              val updatedRating = if (currentRating == 0.0) ratingVal.toDouble() else ((currentRating + ratingVal) / 2.0).let { "%.1f".format(it).toDouble() }
              viewModel.togglePremium(teacher.id) // dummy action trigger context
              // Or we can just trigger a general database updates or notify success
              textVal = ""
              Toast.makeText(viewModel.getApplication(), "Review submitted successfully! Thank you.", Toast.LENGTH_SHORT).show()
            }
          }
        },
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
        modifier = Modifier.align(Alignment.End),
        colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
        shape = RoundedCornerShape(6.dp)
      ) {
        Text("Submit", fontSize = 11.sp, color = CreamLight, fontWeight = FontWeight.Bold)
      }
    }
  }
}

// 7. OVERLAY COMPONENT FOR DIRECT CHAT
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatModalOverlay(viewModel: TutorViewModel) {
  val chatTeacherId by viewModel.chatTeacherId.collectAsStateWithLifecycle()
  val teachers by viewModel.filteredTeachers.collectAsStateWithLifecycle()
  val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
  val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()

  val activeTeacher = teachers.find { it.id == chatTeacherId }
  var messageInput by remember { mutableStateOf("") }

  if (chatTeacherId != null && activeTeacher != null) {
    Dialog(
      onDismissRequest = { viewModel.closeChat() },
      properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight(0.75f)
          .padding(top = 16.dp)
          .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        color = CreamLight
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          // Modal Header
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(GreenForest)
              .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(Marigold),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = activeTeacher.name.firstOrNull()?.toString() ?: "T",
                  color = GreenForestDark,
                  fontWeight = FontWeight.Bold
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = activeTeacher.name,
                  color = CreamLight,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "Ola/Uber style connected",
                  color = CreamLight.copy(alpha = 0.7f),
                  fontSize = 10.sp
                )
              }
            }

            IconButton(onClick = { viewModel.closeChat() }) {
              Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = CreamLight)
            }
          }

          // Messages View
          LazyColumn(
            modifier = Modifier
              .weight(1f)
              .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            item {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 12.dp)
                  .background(CreamDark, RoundedCornerShape(8.dp))
                  .padding(8.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = "🔒 Privacy Shield Active: Mobile number is hidden. Send trial details directly on chat.",
                  fontSize = 10.sp,
                  color = MutedSage,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center
                )
              }
            }

            if (messages.isEmpty()) {
              item {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text("Start connection with ${activeTeacher.name}. Type first message below!", fontSize = 12.sp, color = MutedSage)
                }
              }
            } else {
              items(messages) { msg ->
                val isMe = msg.senderRole == currentRole
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                  Box(
                    modifier = Modifier
                      .clip(
                        RoundedCornerShape(
                          topStart = 12.dp,
                          topEnd = 12.dp,
                          bottomStart = if (isMe) 12.dp else 0.dp,
                          bottomEnd = if (isMe) 0.dp else 12.dp
                        )
                      )
                      .background(if (isMe) GreenForest else White)
                      .border(1.dp, GrayBorder, RoundedCornerShape(12.dp))
                      .padding(12.dp)
                      .widthIn(max = 240.dp)
                  ) {
                    Text(
                      text = msg.messageText,
                      fontSize = 13.sp,
                      color = if (isMe) CreamLight else GreenForestDark,
                      lineHeight = 18.sp
                    )
                  }
                }
              }
            }
          }

          // Input Row
          Divider(color = GrayBorder)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(White)
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedTextField(
              value = messageInput,
              onValueChange = { messageInput = it },
              placeholder = { Text("Message likhein...") },
              modifier = Modifier
                .weight(1f)
                .testTag("chat_message_input"),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenForest,
                unfocusedBorderColor = GrayBorder
              ),
              shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
              onClick = {
                if (messageInput.trim().isNotEmpty()) {
                  viewModel.sendChatMessage(messageInput)
                  messageInput = ""
                }
              },
              modifier = Modifier
                .clip(CircleShape)
                .background(GreenForest)
                .size(48.dp)
                .testTag("chat_send_button")
            ) {
              Icon(imageVector = Icons.Default.Send, contentDescription = "Send", tint = CreamLight)
            }
          }
        }
      }
    }
  }
}

// SUB-COMPONENTS
@Composable
fun CardWithMarigoldLeftLine(content: @Composable () -> Unit) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = White),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    shape = RoundedCornerShape(12.dp)
  ) {
    Row(modifier = Modifier.fillMaxWidth()) {
      // Left marigold indicator line
      Box(
        modifier = Modifier
          .fillMaxHeight()
          .width(5.dp)
          .align(Alignment.CenterVertically)
          .background(Marigold)
      )
      Box(modifier = Modifier.weight(1f)) {
        content()
      }
    }
  }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, title: String, subtitle: String) {
  Card(
    modifier = modifier,
    colors = CardDefaults.cardColors(containerColor = White),
    border = BorderStroke(1.dp, GrayBorder),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
        color = GreenForestDark
      )
      Text(
        text = subtitle,
        fontSize = 10.sp,
        color = MutedSage,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
fun StatusBadge(status: String) {
  val bgColor = when (status) {
    "Approved" -> Color(0xFFE8F5E9)
    "Rejected" -> Color(0xFFFFEBEE)
    else -> Color(0xFFFFF8E1)
  }
  val textColor = when (status) {
    "Approved" -> Color(0xFF2E7D32)
    "Rejected" -> Color(0xFFC62828)
    else -> Color(0xFFF57F17)
  }
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(8.dp))
      .background(bgColor)
      .padding(horizontal = 8.dp, vertical = 4.dp)
  ) {
    Text(
      text = status,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      color = textColor
    )
  }
}

@Composable
fun borderForPremium(isPremium: Boolean): BorderStroke? {
  return if (isPremium) BorderStroke(1.5.dp, Marigold) else null
}

@Composable
fun TeacherRowCard(teacher: TeacherEntity, viewModel: TutorViewModel) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { viewModel.viewTeacherDetail(teacher.id) },
    colors = CardDefaults.cardColors(containerColor = White),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    shape = RoundedCornerShape(16.dp),
    border = borderForPremium(teacher.premium)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = teacher.name,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GreenForestDark
          )
          Spacer(modifier = Modifier.width(6.dp))
          if (teacher.verified) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = "Verified",
              tint = GreenForest,
              modifier = Modifier.size(16.dp)
            )
          }
          if (teacher.premium) {
            Spacer(modifier = Modifier.width(4.dp))
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(Marigold)
                .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
              Text("⭐ Top", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = GreenForestDark)
            }
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Star, contentDescription = "Rating", tint = Marigold, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(2.dp))
          Text(
            text = if (teacher.rating == 0.0) "New" else teacher.rating.toString(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = GreenForestDark
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = teacher.qualification,
        fontSize = 11.sp,
        color = MutedSage
      )
      Text(
        text = teacher.subjects,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = GreenForest,
        modifier = Modifier.padding(vertical = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Place, contentDescription = "Distance", tint = MutedSage, modifier = Modifier.size(12.dp))
          Spacer(modifier = Modifier.width(2.dp))
          Text(
            text = "${teacher.distance} km • ${teacher.area}",
            fontSize = 11.sp,
            color = MutedSage
          )
        }

        Text(
          text = "₹${teacher.fee}/month",
          fontSize = 13.sp,
          fontWeight = FontWeight.ExtraBold,
          color = GreenForestDark
        )
      }

      Divider(modifier = Modifier.padding(vertical = 10.dp), color = GrayBorder)

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = { viewModel.viewTeacherDetail(teacher.id) },
          modifier = Modifier.weight(1f),
          colors = ButtonDefaults.buttonColors(containerColor = CreamDark),
          shape = RoundedCornerShape(8.dp)
        ) {
          Text("View Details", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GreenForestDark)
        }

        Button(
          onClick = { viewModel.openChat(teacher.id) },
          modifier = Modifier.weight(1f),
          colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
          shape = RoundedCornerShape(8.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(12.dp), tint = CreamLight)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Direct Chat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CreamLight)
          }
        }
      }
    }
  }
}

@Composable
fun BottomNavigationBar(activeTab: String, viewModel: TutorViewModel) {
  NavigationBar(
    modifier = Modifier.fillMaxWidth(),
    containerColor = White,
    tonalElevation = 8.dp
  ) {
    NavigationBarItem(
      selected = activeTab == "home",
      onClick = { viewModel.setStudentTab("home") },
      icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
      label = { Text("Home", fontSize = 10.sp) },
      colors = NavigationBarItemDefaults.colors(
        selectedIconColor = GreenForest,
        selectedTextColor = GreenForest,
        indicatorColor = CreamDark
      )
    )

    NavigationBarItem(
      selected = activeTab == "map",
      onClick = { viewModel.setStudentTab("map") },
      icon = { Icon(Icons.Default.Explore, contentDescription = "Live Radar") },
      label = { Text("Live Radar", fontSize = 10.sp) },
      colors = NavigationBarItemDefaults.colors(
        selectedIconColor = GreenForest,
        selectedTextColor = GreenForest,
        indicatorColor = CreamDark
      )
    )

    NavigationBarItem(
      selected = activeTab == "trials",
      onClick = { viewModel.setStudentTab("trials") },
      icon = { Icon(Icons.Default.Book, contentDescription = "My Trials") },
      label = { Text("My Trials", fontSize = 10.sp) },
      colors = NavigationBarItemDefaults.colors(
        selectedIconColor = GreenForest,
        selectedTextColor = GreenForest,
        indicatorColor = CreamDark
      )
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
  modifier: Modifier = Modifier,
  horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
  verticalArrangement: Arrangement.Vertical = Arrangement.Top,
  content: @Composable () -> Unit
) {
  androidx.compose.foundation.layout.FlowRow(
    modifier = modifier,
    horizontalArrangement = horizontalArrangement,
    verticalArrangement = verticalArrangement
  ) {
    content()
  }
}

@Composable
fun NearbyRadarMapScreen(viewModel: TutorViewModel) {
  val teachers by viewModel.filteredTeachers.collectAsStateWithLifecycle()
  val selectedArea by viewModel.selectedAreaFilter.collectAsStateWithLifecycle()
  val areas = listOf("Sabhi") + TutorViewModel.allCities

  val mapPlaces by viewModel.mapPlaces.collectAsStateWithLifecycle()
  val isMapSearching by viewModel.isMapSearching.collectAsStateWithLifecycle()

  var searchQueryText by remember { mutableStateOf("") }
  var selectedTeacherOnMap by remember { mutableStateOf<TeacherEntity?>(null) }
  var selectedGooglePlaceOnMap by remember { mutableStateOf<MapPlace?>(null) }
  var isGoogleMapMode by remember { mutableStateOf(true) } // default to beautiful styled map mode
  var isNavigating by remember { mutableStateOf(false) }
  var showCallDialog by remember { mutableStateOf<String?>(null) }

  val infiniteTransition = rememberInfiniteTransition(label = "radar")
  val rotationAngle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(4000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "radar_rotation"
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(CreamLight) // Purple soft bg
      .padding(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // 1. App Header Section
    Card(
      modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
      colors = CardDefaults.cardColors(containerColor = GreenForestDark), // Rich dark purple
      shape = RoundedCornerShape(16.dp)
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Nearby Study Map Hub",
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              color = White
            )
            Text(
              text = "Google Maps & AI Grounded Radar",
              fontSize = 11.sp,
              color = CreamDark
            )
          }

          // Area Dropdown filter
          var showAreaMenu by remember { mutableStateOf(false) }
          Box {
            Button(
              onClick = { showAreaMenu = true },
              colors = ButtonDefaults.buttonColors(containerColor = Marigold), // Cadbury gold
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.defaultMinSize(minHeight = 32.dp)
            ) {
              Icon(Icons.Default.Place, contentDescription = null, tint = GreenForestDark, modifier = Modifier.size(12.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(selectedArea, fontSize = 11.sp, color = GreenForestDark, fontWeight = FontWeight.Bold)
              Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = GreenForestDark, modifier = Modifier.size(12.dp))
            }
            DropdownMenu(
              expanded = showAreaMenu,
              onDismissRequest = { showAreaMenu = false }
            ) {
              areas.forEach { a ->
                DropdownMenuItem(
                  text = { Text(a) },
                  onClick = {
                    viewModel.selectedAreaFilter.value = a
                    showAreaMenu = false
                  }
                )
              }
            }
          }
        }
      }
    }

    // 2. Google Maps AI Search Bar
    Card(
      modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
      colors = CardDefaults.cardColors(containerColor = White),
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, GrayBorder)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        TextField(
          value = searchQueryText,
          onValueChange = { searchQueryText = it },
          placeholder = { Text(stringResourceLocalized("search_placeholder", viewModel), fontSize = 12.sp) },
          colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
          ),
          leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search icon", tint = GreenForest, modifier = Modifier.size(20.dp))
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
          modifier = Modifier.weight(1f)
        )

        Button(
          onClick = {
            viewModel.searchNearbyPlacesOnGoogleMaps(searchQueryText, selectedArea)
          },
          colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
          shape = RoundedCornerShape(8.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier.defaultMinSize(minHeight = 36.dp)
        ) {
          Text(stringResourceLocalized("search_maps_btn", viewModel), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = White)
        }
      }
    }

    // 3. Tab Toggles: Google Map vs Radar Scan
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 12.dp)
        .background(GrayBorder.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
        .padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(8.dp))
          .background(if (isGoogleMapMode) GreenForest else Color.Transparent)
          .clickable {
            isGoogleMapMode = true
            isNavigating = false
          }
          .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Map, contentDescription = null, tint = if (isGoogleMapMode) White else GreenForest, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            stringResourceLocalized("map_mode_google", viewModel),
            color = if (isGoogleMapMode) White else GreenForest,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }

      Box(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(8.dp))
          .background(if (!isGoogleMapMode) GreenForest else Color.Transparent)
          .clickable {
            isGoogleMapMode = false
            isNavigating = false
          }
          .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Explore, contentDescription = null, tint = if (!isGoogleMapMode) White else GreenForest, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            stringResourceLocalized("map_mode_radar", viewModel),
            color = if (!isGoogleMapMode) White else GreenForest,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }

    // Searching Indicator Overlay
    if (isMapSearching) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 8.dp)
          .background(Marigold.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
          .border(1.dp, Marigold, RoundedCornerShape(8.dp))
          .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = GreenForest)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          stringResourceLocalized("gemini_fetching", viewModel),
          fontSize = 11.sp,
          color = GreenForestDark,
          fontWeight = FontWeight.Bold
        )
      }
    }

    // 4. MAIN MAP CANVAS BOX
    BoxWithConstraints(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(if (isGoogleMapMode) Color(0xFFF3E8FF) else Color(0xFF1E0330)) // Cadbury-themed map backgrounds
        .border(1.5.dp, GreenForest.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
      contentAlignment = Alignment.Center
    ) {
      val widthPx = constraints.maxWidth.toFloat()
      val heightPx = constraints.maxHeight.toFloat()
      val centerX = widthPx / 2
      val centerY = heightPx / 2
      val maxRadius = widthPx / 2

      if (isGoogleMapMode) {
        // DRAW GOOGLE MAP ELEMENTS IN PURPLE PALETTE
        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          // Green study parks / gardens
          drawRoundRect(
            color = Color(0xFFE8F5E9).copy(alpha = 0.9f),
            topLeft = Offset(w * 0.1f, h * 0.15f),
            size = androidx.compose.ui.geometry.Size(w * 0.3f, h * 0.2f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
          )
          drawRoundRect(
            color = Color(0xFFE8F5E9).copy(alpha = 0.9f),
            topLeft = Offset(w * 0.65f, h * 0.55f),
            size = androidx.compose.ui.geometry.Size(w * 0.25f, h * 0.3f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
          )

          // Blue river body
          val riverPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, h * 0.85f)
            quadraticTo(w * 0.4f, h * 0.75f, w * 0.6f, h * 0.4f)
            lineTo(w, h * 0.1f)
          }
          drawPath(
            path = riverPath,
            color = Color(0xFFB3E5FC),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 12.dp.toPx())
          )

          // Winding roads (styled cream/grey grids)
          drawRect(
            color = Color(0xFFFAFAFA),
            topLeft = Offset(0f, h * 0.45f),
            size = androidx.compose.ui.geometry.Size(w, 20.dp.toPx())
          )
          drawRect(
            color = Color(0xFFFAFAFA),
            topLeft = Offset(w * 0.5f - 10.dp.toPx(), 0f),
            size = androidx.compose.ui.geometry.Size(20.dp.toPx(), h)
          )
          drawLine(
            color = Color(0xFFFAFAFA),
            start = Offset(0f, 0f),
            end = Offset(w, h),
            strokeWidth = 10.dp.toPx()
          )
        }
      } else {
        // DRAW RADAR SCANNING GRID
        Canvas(modifier = Modifier.fillMaxSize()) {
          val center = Offset(size.width / 2, size.height / 2)
          val rMax = size.width / 2

          drawCircle(
            color = GreenForest.copy(alpha = 0.2f),
            radius = rMax * 0.33f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
          )
          drawCircle(
            color = GreenForest.copy(alpha = 0.2f),
            radius = rMax * 0.66f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
          )
          drawCircle(
            color = GreenForest.copy(alpha = 0.4f),
            radius = rMax * 0.95f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
          )

          drawLine(
            color = GreenForest.copy(alpha = 0.15f),
            start = Offset(0f, center.y),
            end = Offset(size.width, center.y),
            strokeWidth = 1.dp.toPx()
          )
          drawLine(
            color = GreenForest.copy(alpha = 0.15f),
            start = Offset(center.x, 0f),
            end = Offset(center.x, size.height),
            strokeWidth = 1.dp.toPx()
          )

          val angleRad = Math.toRadians(rotationAngle.toDouble())
          val scanX = center.x + rMax * Math.cos(angleRad).toFloat()
          val scanY = center.y + rMax * Math.sin(angleRad).toFloat()
          drawLine(
            color = GreenForest.copy(alpha = 0.5f),
            start = center,
            end = Offset(scanX, scanY),
            strokeWidth = 3.dp.toPx()
          )
        }
      }

      // 5. ANIMATED DYNAMIC GOLDEN ROUTE (IF NAVIGATING)
      if (isNavigating) {
        val targetOffset = if (selectedTeacherOnMap != null) {
          val t = selectedTeacherOnMap!!
          val angleRad = (t.id * 1.35f)
          val clampedDistance = t.distance.coerceIn(0.5, 15.0).toFloat()
          val radiusPercentage = 0.12f + ((clampedDistance / 15.0f) * 0.78f)
          val offsetRadius = maxRadius * radiusPercentage
          val tx = centerX + offsetRadius * Math.cos(angleRad.toDouble()).toFloat()
          val ty = centerY + offsetRadius * Math.sin(angleRad.toDouble()).toFloat()
          Offset(tx, ty)
        } else if (selectedGooglePlaceOnMap != null) {
          val p = selectedGooglePlaceOnMap!!
          val offsetRadiusX = p.longitude * maxRadius * 0.8f
          val offsetRadiusY = p.latitude * maxRadius * 0.8f
          Offset(centerX + offsetRadiusX.toFloat(), centerY - offsetRadiusY.toFloat())
        } else {
          null
        }

        if (targetOffset != null) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val path = androidx.compose.ui.graphics.Path().apply {
              moveTo(centerX, centerY)
              lineTo(targetOffset.x, targetOffset.y)
            }
            drawPath(
              path = path,
              color = Marigold, // Cadbury Gold route
              style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 3.5.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                  floatArrayOf(15f, 15f),
                  phase = -rotationAngle * 1.5f // interactive animated flowing dots
                )
              )
            )
          }

          // Small moving car or indicator along the line
          val navigationTick = (rotationAngle % 100) / 100f
          val carX = centerX + (targetOffset.x - centerX) * navigationTick
          val carY = centerY + (targetOffset.y - centerY) * navigationTick
          val density = androidx.compose.ui.platform.LocalDensity.current
          val carXDp = with(density) { (carX - centerX).toDp() }
          val carYDp = with(density) { (carY - centerY).toDp() }

          Box(
            modifier = Modifier
              .offset(x = carXDp, y = carYDp)
              .size(20.dp)
              .clip(CircleShape)
              .background(Marigold)
              .border(1.dp, White, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Navigation, contentDescription = null, tint = GreenForestDark, modifier = Modifier.size(10.dp))
          }
        }
      }

      // 6. DRAW LOCAL TUTORS AS PINS ON MAP
      teachers.forEach { teacher ->
        val angleRad = (teacher.id * 1.35f)
        val clampedDistance = teacher.distance.coerceIn(0.5, 15.0).toFloat()
        val radiusPercentage = 0.12f + ((clampedDistance / 15.0f) * 0.78f)
        val offsetRadius = maxRadius * radiusPercentage

        val tutorX = centerX + offsetRadius * Math.cos(angleRad.toDouble()).toFloat()
        val tutorY = centerY + offsetRadius * Math.sin(angleRad.toDouble()).toFloat()

        val density = androidx.compose.ui.platform.LocalDensity.current
        val xDp = with(density) { (tutorX - centerX).toDp() }
        val yDp = with(density) { (tutorY - centerY).toDp() }

        val isSelected = selectedTeacherOnMap?.id == teacher.id

        Box(
          modifier = Modifier
            .offset(x = xDp, y = yDp)
            .size(if (isSelected) 42.dp else 34.dp)
            .clip(CircleShape)
            .background(
              if (isSelected) Marigold
              else if (teacher.premium) Color(0xFFFFD700)
              else GreenForest
            )
            .border(
              2.dp,
              if (isSelected) White else GreenForest.copy(alpha = 0.5f),
              CircleShape
            )
            .clickable {
              selectedTeacherOnMap = teacher
              selectedGooglePlaceOnMap = null
              isNavigating = false
            },
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = teacher.name.firstOrNull()?.toString() ?: "T",
            color = if (isSelected) GreenForestDark else White,
            fontSize = if (isSelected) 15.sp else 13.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }

      // 7. DRAW GOOGLE MAPS SEARCHED PLACES AS RED PINS
      if (isGoogleMapMode) {
        mapPlaces.forEach { place ->
          val offsetRadiusX = place.longitude * maxRadius * 0.8f
          val offsetRadiusY = place.latitude * maxRadius * 0.8f

          val density = androidx.compose.ui.platform.LocalDensity.current
          val xDp = with(density) { offsetRadiusX.toFloat().toDp() }
          val yDp = with(density) { (-offsetRadiusY).toFloat().toDp() }

          val isSelected = selectedGooglePlaceOnMap?.id == place.id

          Box(
            modifier = Modifier
              .offset(x = xDp, y = yDp)
              .size(if (isSelected) 44.dp else 36.dp)
              .clip(CircleShape)
              .background(if (isSelected) Color.White else Color(0xFFD32F2F)) // Beautiful red pin
              .border(
                2.dp,
                if (isSelected) Color(0xFFD32F2F) else Color.White,
                CircleShape
              )
              .clickable {
                selectedGooglePlaceOnMap = place
                selectedTeacherOnMap = null
                isNavigating = false
              },
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (place.type.contains("Lib", ignoreCase = true)) Icons.Default.Book else Icons.Default.Place,
              contentDescription = place.name,
              tint = if (isSelected) Color(0xFFD32F2F) else Color.White,
              modifier = Modifier.size(if (isSelected) 22.dp else 18.dp)
            )
          }
        }
      }

      // 8. STUDENT'S OWN GPS CENTER PULSING POINT
      val centerPulse = rememberInfiniteTransition(label = "pulse")
      val pulseSize by centerPulse.animateFloat(
        initialValue = 12f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
          animation = tween(1500, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_size"
      )

      Box(
        modifier = Modifier
          .size(pulseSize.dp)
          .clip(CircleShape)
          .background(Marigold.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier = Modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(Marigold)
            .border(1.5.dp, White, CircleShape)
        )
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // 5. DETAIL INFORMATION CARD (Bottom Sheet style)
    if (selectedTeacherOnMap != null) {
      val activeTeacher = selectedTeacherOnMap!!
      Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(1.dp, GrayBorder)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = activeTeacher.name,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = GreenForestDark
                )
                if (activeTeacher.verified) {
                  Spacer(modifier = Modifier.width(4.dp))
                  Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Verified",
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(14.dp)
                  )
                }
                if (activeTeacher.premium) {
                  Spacer(modifier = Modifier.width(4.dp))
                  Surface(
                    color = Marigold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                  ) {
                    Text(
                      text = "Premium",
                      color = Marigold,
                      fontSize = 8.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                  }
                }
              }
              Text(
                text = "${activeTeacher.category} • ${activeTeacher.subjects}",
                fontSize = 11.sp,
                color = MutedSage,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            IconButton(
              onClick = {
                selectedTeacherOnMap = null
                isNavigating = false
              },
              modifier = Modifier.size(24.dp)
            ) {
              Icon(Icons.Default.Close, contentDescription = "Close", tint = MutedSage, modifier = Modifier.size(16.dp))
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            StatCard(modifier = Modifier.weight(1f), title = "Distance", subtitle = "${activeTeacher.distance} km")
            StatCard(modifier = Modifier.weight(1f), title = "Rating", subtitle = "⭐ ${activeTeacher.rating}")
            StatCard(modifier = Modifier.weight(1f), title = "Fee/Month", subtitle = "₹${activeTeacher.fee}")
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = { viewModel.viewTeacherDetail(activeTeacher.id) },
              modifier = Modifier.weight(1f),
              colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
              shape = RoundedCornerShape(8.dp)
            ) {
              Text(stringResourceLocalized("full_profile", viewModel), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = White)
            }

            Button(
              onClick = {
                isNavigating = !isNavigating
              },
              modifier = Modifier.weight(1.2f),
              colors = ButtonDefaults.buttonColors(containerColor = if (isNavigating) Color(0xFFD32F2F) else Marigold),
              shape = RoundedCornerShape(8.dp)
            ) {
              Icon(
                imageVector = if (isNavigating) Icons.Default.Close else Icons.Default.Navigation,
                contentDescription = null,
                tint = if (isNavigating) White else GreenForestDark,
                modifier = Modifier.size(12.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                if (isNavigating) stringResourceLocalized("stop_route", viewModel) else stringResourceLocalized("get_direction", viewModel),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isNavigating) White else GreenForestDark
              )
            }

            IconButton(
              onClick = { viewModel.openChat(activeTeacher.id) },
              modifier = Modifier
                .background(CreamDark, RoundedCornerShape(8.dp))
                .size(36.dp)
            ) {
              Icon(Icons.Default.Chat, contentDescription = "Chat", tint = GreenForest, modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    } else if (selectedGooglePlaceOnMap != null) {
      val activePlace = selectedGooglePlaceOnMap!!
      Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(1.dp, GrayBorder)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = activePlace.name,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = GreenForestDark
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                  color = Color(0xFFD32F2F).copy(alpha = 0.1f),
                  shape = RoundedCornerShape(4.dp)
                ) {
                  Text(
                    text = activePlace.type,
                    color = Color(0xFFD32F2F),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
              Text(
                text = activePlace.address,
                fontSize = 11.sp,
                color = MutedSage,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            IconButton(
              onClick = {
                selectedGooglePlaceOnMap = null
                isNavigating = false
              },
              modifier = Modifier.size(24.dp)
            ) {
              Icon(Icons.Default.Close, contentDescription = "Close", tint = MutedSage, modifier = Modifier.size(16.dp))
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            StatCard(modifier = Modifier.weight(1.2f), title = "Maps Distance", subtitle = activePlace.distance)
            StatCard(modifier = Modifier.weight(0.9f), title = "Google Rating", subtitle = "⭐ ${activePlace.rating}")
            StatCard(modifier = Modifier.weight(1.1f), title = "Contact", subtitle = if (activePlace.phone.length > 5) activePlace.phone else "N/A")
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = {
                showCallDialog = activePlace.name
              },
              modifier = Modifier.weight(1f),
              colors = ButtonDefaults.buttonColors(containerColor = GreenForest),
              shape = RoundedCornerShape(8.dp)
            ) {
              Icon(Icons.Default.Phone, contentDescription = null, tint = White, modifier = Modifier.size(12.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(stringResourceLocalized("call_center", viewModel), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = White)
            }

            Button(
              onClick = {
                isNavigating = !isNavigating
              },
              modifier = Modifier.weight(1.2f),
              colors = ButtonDefaults.buttonColors(containerColor = if (isNavigating) Color(0xFFD32F2F) else Marigold),
              shape = RoundedCornerShape(8.dp)
            ) {
              Icon(
                imageVector = if (isNavigating) Icons.Default.Close else Icons.Default.Navigation,
                contentDescription = null,
                tint = if (isNavigating) White else GreenForestDark,
                modifier = Modifier.size(12.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                if (isNavigating) stringResourceLocalized("stop_route", viewModel) else stringResourceLocalized("get_direction", viewModel),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isNavigating) White else GreenForestDark
              )
            }
          }
        }
      }
    } else {
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, GrayBorder)
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Default.Explore, contentDescription = "Radar", tint = Marigold, modifier = Modifier.size(32.dp))
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = stringResourceLocalized("map_hub_title", viewModel),
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = GreenForestDark
            )
            Text(
              text = stringResourceLocalized("tap_pin_info", viewModel),
              fontSize = 11.sp,
              color = MutedSage
            )
          }
        }
      }
    }

    // Call success simulated dialog
    showCallDialog?.let { placeName ->
      AlertDialog(
        onDismissRequest = { showCallDialog = null },
        confirmButton = {
          TextButton(onClick = { showCallDialog = null }) {
            Text("OK", fontWeight = FontWeight.Bold, color = GreenForest)
          }
        },
        title = {
          Text("Calling Study Center...", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        },
        text = {
          Text("Connecting you directly to $placeName on phone. Class availability, seat booking aur general inquiry ke liye consult karein.", fontSize = 13.sp)
        }
      )
    }

    Spacer(modifier = Modifier.height(10.dp))
    Surface(
      color = Marigold.copy(alpha = 0.15f),
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, Marigold)
    ) {
      Text(
        text = stringResourceLocalized("maps_grounding_active", viewModel),
        color = GreenForestDark,
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
      )
    }
  }
}
