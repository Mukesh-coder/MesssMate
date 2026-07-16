package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppNotification
import com.example.data.Feedback
import com.example.data.MenuItem
import com.example.data.Mess
import com.example.ui.MainViewModel
import com.example.ui.MessWithDistance
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Screen Routes
object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val AUTH = "auth"
    const val ROLE_SELECTION = "role_selection"
    const val WIZARD = "wizard"
    const val STUDENT_HOME = "student_home"
    const val MESS_DETAIL = "mess_detail"
    const val NOTIFICATIONS = "notifications"
    const val FEEDBACK = "feedback"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_EDIT_MENU = "admin_edit_menu"
    const val SUPER_ADMIN_DASHBOARD = "super_admin_dashboard"
    const val PROFILE = "profile"
    const val MENU_HISTORY = "menu_history"
}

// ----------------------------------------------------
// 1. SPLASH SCREEN
// ----------------------------------------------------
@Composable
fun SplashScreen(
    viewModel: MainViewModel,
    onNavigateNext: (String) -> Unit
) {
    val session by viewModel.sessionState.collectAsState()
    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (progress < 1.0f) {
            delay(50)
            progress += 0.02f
        }
        delay(300)

        val currentSession = session
        if (currentSession != null && currentSession.isLoggedIn) {
            if (currentSession.isOnboardingComplete) {
                if (currentSession.role == "student") {
                    onNavigateNext(Routes.STUDENT_HOME)
                } else if (currentSession.role == "super_admin") {
                    onNavigateNext(Routes.SUPER_ADMIN_DASHBOARD)
                } else {
                    onNavigateNext(Routes.ADMIN_DASHBOARD)
                }
            } else {
                if (currentSession.role == "owner") {
                    onNavigateNext(Routes.ADMIN_DASHBOARD)
                } else if (currentSession.role == "super_admin") {
                    onNavigateNext(Routes.SUPER_ADMIN_DASHBOARD)
                } else {
                    onNavigateNext(Routes.ROLE_SELECTION)
                }
            }
        } else {
            onNavigateNext(Routes.ONBOARDING)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PrimarySaffronContainer)
            .testTag("splash_screen_root"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.15f),
                radius = size.width * 0.8f,
                center = this.center
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color.White)
                        .shadow(4.dp, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "Restaurant Logo",
                        tint = PrimarySaffron,
                        modifier = Modifier.size(54.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Campus Canteen",
                style = MaterialTheme.typography.displayLarge.copy(
                    color = BackgroundCream,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 36.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "FUELING YOUR CAMPUS LIFE",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = BackgroundCream.copy(alpha = 0.8f),
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .width(240.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = BackgroundCream,
                trackColor = BackgroundCream.copy(alpha = 0.25f),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Preparing today's menu...",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = BackgroundCream.copy(alpha = 0.7f),
                    letterSpacing = 0.5.sp
                )
            )
        }
    }
}

// ----------------------------------------------------
// ----------------------------------------------------
// 2. ONBOARDING SCREEN
// ----------------------------------------------------
@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit
) {
    var step by remember { mutableStateOf(0) }
    val totalSteps = 3

    val titles = listOf(
        "Explore Daily Mess Menus",
        "Live Operational Status",
        "Direct Feedback Loop"
    )

    val descriptions = listOf(
        "Browse breakfast, lunch, and dinner options from your campus messes in real-time. Know exactly what's cooking before you head out.",
        "Check if a mess is serving now, view its specific timings, and instantly calculate exact walking distance using built-in campus routing.",
        "Share direct feedback on meals with mess owners to help maintain food quality and rate your culinary experience daily."
    )

    val emojis = listOf("🥘", "📍", "⭐")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("onboarding_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Skip button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onGetStarted,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(
                        text = "Skip",
                        color = PrimarySaffron,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Main Content Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 24.dp)
                    .testTag("onboarding_card"),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Geometric decorative circle around Emoji
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerLow),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = PrimarySaffron.copy(alpha = 0.05f),
                                radius = size.width * 0.45f
                            )
                        }
                        Text(
                            text = emojis[step],
                            fontSize = 54.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(36.dp))

                    Text(
                        text = titles[step],
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundDark,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = descriptions[step],
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                    )
                }
            }

            // Bottom Navigation & Actions Row
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Page Indicator dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0 until totalSteps) {
                        val isActive = step == i
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (isActive) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (isActive) PrimarySaffron else SurfaceContainer)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step-- },
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, PrimarySaffron),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("onboarding_back_button")
                        ) {
                            Text(
                                text = "Back",
                                color = PrimarySaffron,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (step < totalSteps - 1) {
                                step++
                            } else {
                                onGetStarted()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("onboarding_next_button")
                    ) {
                        Text(
                            text = if (step == totalSteps - 1) "Get Started" else "Next",
                            color = BackgroundCream,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 3. AUTH SCREEN (MOBILE + OTP WITH ROLE SELECTION)
// ----------------------------------------------------
@Composable
fun AuthScreen(
    viewModel: MainViewModel,
    onNavigateNext: (String) -> Unit
) {
    val phone by viewModel.phoneNumberInput.collectAsState()
    val otp by viewModel.otpInput.collectAsState()
    val verifying by viewModel.otpVerifying.collectAsState()
    val success by viewModel.otpSuccess.collectAsState()
    val otpError by viewModel.otpError.collectAsState()
    val simulatedOtp by viewModel.simulatedOtp.collectAsState()

    var selectedRole by remember { mutableStateOf("student") } // "student" | "owner"
    var step by remember { mutableStateOf(1) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .testTag("auth_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .navigationBarsPadding()
                .statusBarsPadding()
        ) {
            if (step == 2) {
                IconButton(
                    onClick = { step = 1 },
                    modifier = Modifier
                        .testTag("auth_back_button")
                        .align(Alignment.Start)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = OnBackgroundDark
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(32.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimarySaffron),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RestaurantMenu,
                        contentDescription = "Brand Icon",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Campus Canteen",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = PrimarySaffron,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (step == 1) {
                // Custom Segmented Role Selector on top of step 1
                Text(
                    text = "I am joining as a...",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundDark
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(SurfaceContainer)
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (selectedRole == "student") SurfaceContainerLowest else Color.Transparent)
                            .clickable { selectedRole = "student" }
                            .testTag("auth_role_student"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Student",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedRole == "student") PrimarySaffron else TextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (selectedRole == "owner") SurfaceContainerLowest else Color.Transparent)
                            .clickable { selectedRole = "owner" }
                            .testTag("auth_role_owner"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Mess Owner",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedRole == "owner") PrimarySaffron else TextMuted,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Enter your mobile number",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundDark
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (selectedRole == "student") 
                        "We'll verify your student account with a secure code" 
                    else 
                        "We'll verify your owner account to manage your menu",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceContainerLow)
                        .border(1.dp, OutlineSaffronVariant, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .width(22.dp)
                                .height(14.dp)
                                .border(0.5.dp, Color.LightGray)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color(0xFFFF9933)))
                            Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color.White))
                            Box(modifier = Modifier.fillMaxWidth().weight(1f).background(Color(0xFF128807)))
                        }
                        Text(
                            text = "+91",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OnBackgroundDark
                            )
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(OutlineSaffronVariant)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    val phoneFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
                    val phoneKeyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current

                    androidx.compose.foundation.text.BasicTextField(
                        value = phone,
                        onValueChange = {
                            if (it.length <= 10) {
                                viewModel.onPhoneNumberChange(it.filter { c -> c.isDigit() })
                            }
                        },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = OnBackgroundDark,
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(phoneFocusRequester),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (phone.isEmpty()) {
                                    Text(
                                        text = "00000 00000",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = OnBackgroundDark.copy(alpha = 0.3f),
                                            letterSpacing = 1.sp
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    if (phone.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.onPhoneNumberChange("") },
                            modifier = Modifier.testTag("clear_phone_input")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cancel,
                                contentDescription = "Clear",
                                tint = TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        viewModel.sendOtpToFirebase(phone)
                        step = 2
                    },
                    enabled = phone.length == 10,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimarySaffron,
                        disabledContainerColor = OutlineSaffronVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("send_otp_button")
                ) {
                    Text(
                        text = "Send OTP",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = BackgroundCream
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "By continuing, you agree to our\nTerms of Service & Privacy Policy",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.weight(1f))
            } else {
                Text(
                    text = "Verify your number",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundDark
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Code sent to +91 ${phone.take(5)} ${phone.drop(5)}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Edit",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = PrimarySaffron,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.clickable { step = 1 }
                    )
                }

                if (simulatedOtp.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF6ED)
                        ),
                        border = BorderStroke(1.dp, PrimarySaffron.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Simulated SMS",
                                    tint = PrimarySaffron,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Demo Verification Notice",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PrimarySaffron
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "To avoid costly premium API charges, physical SMS sending is simulated in this sandbox. Your generated verification code is below:",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OnBackgroundDark.copy(alpha = 0.8f),
                                    lineHeight = 16.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, OutlineSaffronVariant),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = simulatedOtp,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 4.sp,
                                            color = PrimarySaffron
                                        ),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                                Button(
                                    onClick = { viewModel.onOtpChange(simulatedOtp) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Auto-Fill Code",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                val otpFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
                val otpKeyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current

                // Invisible BasicTextField to capture hardware/system dynamic keyboard
                androidx.compose.foundation.text.BasicTextField(
                    value = otp,
                    onValueChange = {
                        if (it.length <= 6) {
                            viewModel.onOtpChange(it.filter { c -> c.isDigit() })
                        }
                    },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier
                        .size(1.dp)
                        .focusRequester(otpFocusRequester),
                    decorationBox = {}
                )

                // Auto-focus the OTP textfield when arriving at Step 2
                LaunchedEffect(step) {
                    if (step == 2) {
                        delay(200)
                        otpFocusRequester.requestFocus()
                        otpKeyboardController?.show()
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            otpFocusRequester.requestFocus()
                            otpKeyboardController?.show()
                        },
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (i in 0 until 6) {
                        val digit = otp.getOrNull(i)?.toString() ?: ""
                        val isActive = otp.length == i || (otp.length == 6 && i == 5)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceContainerLowest)
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) PrimarySaffron else OutlineSaffronVariant,
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digit,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnBackgroundDark
                                )
                            )
                        }
                    }
                }

                if (otpError) {
                    Text(
                        text = "Invalid OTP. Please check your notifications for the correct code.",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .testTag("otp_error_text")
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                var timeLeft by remember { mutableStateOf(30) }
                LaunchedEffect(timeLeft) {
                    if (timeLeft > 0) {
                        delay(1000)
                        timeLeft--
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (timeLeft > 0) {
                        Text(
                            text = "Resend OTP in 0:${if (timeLeft < 10) "0" else ""}$timeLeft",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    } else {
                        Text(
                            text = "Resend OTP",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PrimarySaffron,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.clickable { timeLeft = 30 }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        viewModel.startOtpVerification(selectedRole) { targetRoute ->
                            onNavigateNext(targetRoute)
                        }
                    },
                    enabled = otp.length == 6 && !verifying,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("verify_otp_button")
                ) {
                    if (verifying) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text(
                            text = "Verify",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = BackgroundCream
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
            }
        }

        AnimatedVisibility(
            visible = success,
            enter = fadeIn() + scaleIn(animationSpec = tween(300, easing = LinearOutSlowInEasing)),
            exit = fadeOut() + scaleOut(animationSpec = tween(200, easing = FastOutLinearInEasing))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .padding(24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundCream),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(SecondaryGreenContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Verified Success",
                                tint = OnSecondaryGreenContainer,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Verified!",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = OnBackgroundDark
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Welcome to Campus Canteen.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NumericKeypad(
    onDigitPress: (String) -> Unit,
    onDeletePress: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceContainerLow)
            .padding(vertical = 12.dp)
            .testTag("numeric_keypad")
    ) {
        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("", "0", "DEL")
        )

        for (row in keys) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (key in row) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clickable(enabled = key.isNotEmpty()) {
                                if (key == "DEL") onDeletePress() else onDigitPress(key)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (key == "DEL") {
                            Icon(
                                imageVector = Icons.Default.Backspace,
                                contentDescription = "Delete",
                                tint = OnBackgroundDark,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnBackgroundDark
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 3. ROLE SELECTION SCREEN
// ----------------------------------------------------
@Composable
fun RoleSelectionScreen(
    viewModel: MainViewModel,
    onNavigateNext: (String) -> Unit
) {
    var selectedRole by remember { mutableStateOf<String?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinValue by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showPinDialog = false
                pinValue = ""
                pinError = false
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Security",
                        tint = PrimarySaffron,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Super Admin Login",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter the secure Super Admin PIN to access the global tracking panel.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                    )
                    OutlinedTextField(
                        value = pinValue,
                        onValueChange = {
                            pinValue = it
                            pinError = false
                        },
                        placeholder = { Text("Enter 4-digit PIN (e.g. 9999)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("super_admin_pin_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = OnBackgroundDark,
                            unfocusedTextColor = OnBackgroundDark,
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant,
                            focusedLabelColor = PrimarySaffron
                        )
                    )
                    if (pinError) {
                        Text(
                            text = "Incorrect PIN! Please try again.",
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinValue == "9999" || pinValue == "1234") {
                            selectedRole = "super_admin"
                            showPinDialog = false
                            pinValue = ""
                            pinError = false
                        } else {
                            pinError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron)
                ) {
                    Text("Verify", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPinDialog = false
                        pinValue = ""
                        pinError = false
                    }
                ) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .testTag("role_selection_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "How will you use Mess Menu App?",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundDark,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Choose the profile that best describes you to personalize your experience.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                onClick = { selectedRole = "student" },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (selectedRole == "student") 2.dp else 1.dp,
                    color = if (selectedRole == "student") PrimarySaffron else SurfaceContainerHighest
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedRole == "student") PrimarySaffron.copy(alpha = 0.08f) else SurfaceContainerLowest
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("role_student_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (selectedRole == "student") PrimarySaffron else SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Student Icon",
                            tint = if (selectedRole == "student") Color.White else TextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "I'm a Student",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = OnBackgroundDark
                            )
                        )
                        Text(
                            text = "View mess menus near you",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                        )
                    }
                }
            }

            Card(
                onClick = { selectedRole = "owner" },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (selectedRole == "owner") 2.dp else 1.dp,
                    color = if (selectedRole == "owner") PrimarySaffron else SurfaceContainerHighest
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedRole == "owner") PrimarySaffron.copy(alpha = 0.08f) else SurfaceContainerLowest
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("role_owner_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (selectedRole == "owner") PrimarySaffron else SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalPizza,
                            contentDescription = "Owner Icon",
                            tint = if (selectedRole == "owner") Color.White else TextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "I'm a Mess Owner",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = OnBackgroundDark
                            )
                        )
                        Text(
                            text = "Manage your mess and publish menus",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                        )
                    }
                }
            }

            Card(
                onClick = { showPinDialog = true },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (selectedRole == "super_admin") 2.dp else 1.dp,
                    color = if (selectedRole == "super_admin") PrimarySaffron else SurfaceContainerHighest
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedRole == "super_admin") PrimarySaffron.copy(alpha = 0.08f) else SurfaceContainerLowest
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .testTag("role_super_admin_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (selectedRole == "super_admin") PrimarySaffron else SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Super Admin Icon",
                            tint = if (selectedRole == "super_admin") Color.White else TextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "I'm a Super Admin",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnBackgroundDark
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "PIN Lock",
                                tint = PrimarySaffron,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Global system tracker and analytics",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = {
                    val role = selectedRole
                    if (role != null) {
                        viewModel.selectRoleAndOnboard(role) {
                            if (role == "student") {
                                onNavigateNext(Routes.STUDENT_HOME)
                            } else if (role == "super_admin") {
                                onNavigateNext(Routes.SUPER_ADMIN_DASHBOARD)
                            } else {
                                onNavigateNext(Routes.ADMIN_DASHBOARD)
                            }
                        }
                    }
                },
                enabled = selectedRole != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimarySaffron,
                    disabledContainerColor = SurfaceContainerHighest
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("role_continue_button")
            ) {
                Text(
                    text = "Continue",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (selectedRole != null) BackgroundCream else TextMuted
                    )
                )
            }
        }
    }
}

// ----------------------------------------------------
// 4. ONBOARDING SETUP WIZARD SCREEN
// ----------------------------------------------------
@Composable
fun WizardScreen(
    viewModel: MainViewModel,
    onNavigateNext: () -> Unit
) {
    val name by viewModel.wizardMessName.collectAsState()
    val desc by viewModel.wizardMessDesc.collectAsState()
    val address by viewModel.wizardMessAddress.collectAsState()
    val activeTags by viewModel.wizardCuisineTags.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .testTag("wizard_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "Logo",
                        tint = PrimarySaffron,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Campus Canteen",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = PrimarySaffron,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Text(
                    text = "Step 1 of 1",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PrimarySaffron,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = 1.0f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = PrimarySaffron,
                trackColor = SurfaceContainerHigh
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Tell us about your Mess",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OnBackgroundDark
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Let's start with the basics. This information will be visible to students on their home feed.",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column {
                            Text(
                                text = "MESS NAME",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnBackgroundDark
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = name,
                                onValueChange = { viewModel.onWizardNameChange(it) },
                                placeholder = { Text("e.g. Skyline Dining Hall") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_name_input"),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = OnBackgroundDark,
                                    unfocusedTextColor = OnBackgroundDark,
                                    focusedLabelColor = PrimarySaffron,
                                    unfocusedLabelColor = TextMuted,
                                    focusedPlaceholderColor = TextMuted,
                                    unfocusedPlaceholderColor = TextMuted,
                                    focusedBorderColor = PrimarySaffron,
                                    unfocusedBorderColor = OutlineSaffronVariant
                                )
                            )
                        }
                    }

                    item {
                        Column {
                            Text(
                                text = "DESCRIPTION",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnBackgroundDark
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = desc,
                                onValueChange = { viewModel.onWizardDescChange(it) },
                                placeholder = { Text("Describe the ambiance, specialties, or your mess's history...") },
                                minLines = 3,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_desc_input"),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = OnBackgroundDark,
                                    unfocusedTextColor = OnBackgroundDark,
                                    focusedLabelColor = PrimarySaffron,
                                    unfocusedLabelColor = TextMuted,
                                    focusedPlaceholderColor = TextMuted,
                                    unfocusedPlaceholderColor = TextMuted,
                                    focusedBorderColor = PrimarySaffron,
                                    unfocusedBorderColor = OutlineSaffronVariant
                                )
                            )
                        }
                    }

                    item {
                        Column {
                            Text(
                                text = "ADDRESS",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnBackgroundDark
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = address,
                                onValueChange = { viewModel.onWizardAddressChange(it) },
                                placeholder = { Text("e.g. Hostel Block B, North Campus") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wizard_address_input"),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = OnBackgroundDark,
                                    unfocusedTextColor = OnBackgroundDark,
                                    focusedLabelColor = PrimarySaffron,
                                    unfocusedLabelColor = TextMuted,
                                    focusedPlaceholderColor = TextMuted,
                                    unfocusedPlaceholderColor = TextMuted,
                                    focusedBorderColor = PrimarySaffron,
                                    unfocusedBorderColor = OutlineSaffronVariant
                                )
                            )
                        }
                    }

                    item {
                        Column {
                            Text(
                                text = "CUISINE TYPES",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnBackgroundDark
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            val tags = listOf("North Indian", "South Indian", "Continental", "Chinese", "Regional Snacks", "Healthy/Salads")
                            FlowRowLayout(
                                spacing = 8.dp
                            ) {
                                tags.forEach { tag ->
                                    val isSelected = activeTags.contains(tag)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(if (isSelected) PrimarySaffron else SurfaceContainer)
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) PrimarySaffron else OutlineSaffronVariant,
                                                shape = RoundedCornerShape(20.dp)
                                            )
                                            .clickable { viewModel.toggleWizardTag(tag) }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                            .testTag("wizard_cuisine_$tag"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = if (isSelected) Color.White else TextMuted,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.submitOnboardingWizard {
                        onNavigateNext()
                    }
                },
                enabled = name.isNotBlank() && address.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimarySaffron,
                    disabledContainerColor = SurfaceContainerHighest
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("wizard_submit_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Next Step",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next")
                }
            }
        }
    }
}

@Composable
fun FlowRowLayout(
    spacing: androidx.compose.ui.unit.Dp = 8.dp,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(content = content) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        val layoutWidth = constraints.maxWidth
        
        var xPosition = 0
        var yPosition = 0
        var rowHeight = 0
        val positions = mutableListOf<androidx.compose.ui.unit.IntOffset>()
        
        placeables.forEach { placeable ->
            if (xPosition + placeable.width > layoutWidth) {
                xPosition = 0
                yPosition += rowHeight + spacing.roundToPx()
                rowHeight = 0
            }
            positions.add(androidx.compose.ui.unit.IntOffset(xPosition, yPosition))
            xPosition += placeable.width + spacing.roundToPx()
            rowHeight = maxOf(rowHeight, placeable.height)
        }
        
        layout(layoutWidth, yPosition + rowHeight) {
            placeables.forEachIndexed { index, placeable ->
                placeable.place(positions[index])
            }
        }
    }
}

// ----------------------------------------------------
// 5. STUDENT HOME SCREEN
// ----------------------------------------------------
@Composable
fun StudentHomeScreen(
    viewModel: MainViewModel,
    onNavigateDetail: (String) -> Unit,
    onNavigateMeals: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val search by viewModel.studentSearchQuery.collectAsState()
    val selectedCuisine by viewModel.studentSelectedCuisine.collectAsState()
    val messesWithDist by viewModel.filteredMesses.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            viewModel.startRealTimeLocationUpdates()
        }
    }

    LaunchedEffect(Unit) {
        val fineGranted = context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarseGranted = context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            viewModel.startRealTimeLocationUpdates()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Scaffold(
        bottomBar = {
            StudentBottomBar(
                activeTab = "explore",
                onTabClick = { tab ->
                    if (tab == "meals") onNavigateMeals()
                    if (tab == "notifications") onNavigateNotifications()
                    if (tab == "account") onNavigateProfile()
                }
            )
        },
        modifier = Modifier.testTag("student_home_scaffold")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = "Canteen Logo",
                            tint = PrimarySaffron,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Campus Canteen",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = PrimarySaffron,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp
                            )
                        )
                    }
                    val userLocation by viewModel.userCurrentLocationName.collectAsState()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = userLocation.ifEmpty { "Locating..." },
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SurfaceContainerHigh)
                        .border(1.5.dp, PrimarySaffron, CircleShape)
                        .clickable { onNavigateProfile() }
                        .testTag("profile_logout_switch"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = PrimarySaffron,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(PrimarySaffron.copy(alpha = 0.08f)),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Updating",
                    tint = PrimarySaffron,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Syncing menu status in real-time...",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PrimarySaffron,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(SurfaceContainerLowest)
                    .border(0.5.dp, OutlineSaffronVariant, RoundedCornerShape(24.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                androidx.compose.foundation.text.BasicTextField(
                    value = search,
                    onValueChange = { viewModel.toggleSearchQuery(it) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = OnBackgroundDark),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("student_search_input"),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (search.isEmpty()) {
                                Text(
                                    text = "Search for mess or cuisine...",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted.copy(alpha = 0.5f))
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Filter",
                        tint = PrimarySaffron,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val cuisines = listOf("All", "North Indian", "South Indian", "Chinese", "Continental", "Healthy")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(cuisines) { cuisine ->
                    val isSelected = selectedCuisine == cuisine
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) PrimarySaffron else SurfaceContainer)
                            .clickable { viewModel.selectCuisineTag(cuisine) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("cuisine_tag_$cuisine"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cuisine,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (isSelected) Color.White else TextMuted,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (messesWithDist.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = "No results",
                            tint = TextMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No messes found matching query",
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextMuted)
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("student_messes_list")
                ) {
                    items(messesWithDist) { item ->
                        MessCard(
                            item = item,
                            onCardClick = { onNavigateDetail(item.mess.messId) },
                            onToggleFav = { viewModel.toggleStudentFavorite(item.mess.messId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MessCard(
    item: MessWithDistance,
    onCardClick: () -> Unit,
    onToggleFav: () -> Unit
) {
    Card(
        onClick = onCardClick,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mess_card_${item.mess.messId}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                AsyncImage(
                    model = item.mess.coverImageUrl,
                    contentDescription = item.mess.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart)
                        .size(24.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .border(1.dp, SecondaryGreen, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(SecondaryGreen)
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopEnd)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.8f))
                        .clickable { onToggleFav() }
                        .testTag("favorite_toggle_${item.mess.messId}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (item.mess.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (item.mess.isFavorite) TertiaryCrimson else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isOpen = item.mess.status == "open"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isOpen) SecondaryGreen else Color.Gray)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isOpen) "Open Now" else "Closed",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.9f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Distance",
                                tint = PrimarySaffron,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "%.1f km".format(item.distance),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = OnBackgroundDark,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.mess.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundDark
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimarySaffron.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = PrimarySaffron,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "%.1f".format(item.mess.avgRating),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PrimarySaffron,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.mess.cuisineTags.split(",").joinToString("  •  "),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextMuted.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "₹${item.mess.monthlyPrice}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = PrimarySaffron,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "/month",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                        )
                    }

                    Button(
                        onClick = onCardClick,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("view_menu_button_${item.mess.messId}")
                    ) {
                        Text(
                            text = "View Menu",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = BackgroundCream
                            )
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 6. STUDENT MESS DETAIL SCREEN
// ----------------------------------------------------
@Composable
fun StudentMessDetailScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onNavigateFeedback: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateExplore: () -> Unit,
    onNavigateMeals: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateProfile: () -> Unit
) {
    val activeTab by viewModel.activeMealTab.collectAsState()
    val calendarSelectedDate by viewModel.selectedCalendarDate.collectAsState()
    val selectedMessId by viewModel.selectedMessId.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }
    val isMenuLoading by viewModel.isMenuLoading.collectAsState()

    val messList by viewModel.messesState.collectAsState()
    val activeMess = messList.firstOrNull { it.messId == selectedMessId }

    val liveMenus by viewModel.liveMenus.collectAsState()
    val activeMenuForTab = liveMenus.firstOrNull { it.mealType == activeTab }

    val parsedMenuItems = remember(activeMenuForTab) {
        if (activeMenuForTab != null) {
            viewModel.jsonToItems(activeMenuForTab.itemsJson)
        } else {
            emptyList<MenuItem>()
        }
    }

    val context = LocalContext.current

    Scaffold(
        floatingActionButton = {
            if (activeMess != null) {
                ExtendedFloatingActionButton(
                    onClick = {
                        val gmmIntentUri = Uri.parse("geo:${activeMess.lat},${activeMess.lng}?q=${Uri.encode(activeMess.name)}")
                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                        mapIntent.setPackage("com.google.android.apps.maps")
                        if (mapIntent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(mapIntent)
                        } else {
                            val backupIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${activeMess.lat},${activeMess.lng}"))
                            context.startActivity(backupIntent)
                        }
                    },
                    containerColor = PrimarySaffron,
                    contentColor = BackgroundCream,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.testTag("get_directions_button")
                ) {
                    Icon(imageVector = Icons.Default.Directions, contentDescription = "Get Directions")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Get Directions", fontWeight = FontWeight.Bold)
                }
            }
        },
        bottomBar = {
            StudentBottomBar(
                activeTab = "meals",
                onTabClick = { tab ->
                    if (tab == "explore") onNavigateExplore()
                    if (tab == "meals") onNavigateMeals()
                    if (tab == "notifications") onNavigateNotifications()
                    if (tab == "account") onNavigateProfile()
                }
            )
        },
        modifier = Modifier.testTag("student_mess_detail_root")
    ) { innerPadding ->
        if (activeMess == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Mess detail loading...")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundCream)
                    .padding(innerPadding)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                    ) {
                        AsyncImage(
                            model = activeMess.coverImageUrl,
                            contentDescription = "Cover Image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f)),
                                        startY = 100f
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .statusBarsPadding(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.8f))
                                    .testTag("back_to_home_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = OnBackgroundDark
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = onNavigateHistory,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.8f))
                                        .testTag("navigate_to_history_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "Menu History",
                                        tint = OnBackgroundDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = onNavigateFeedback,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.8f))
                                        .testTag("navigate_to_feedback_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.RateReview,
                                        contentDescription = "Feedback",
                                        tint = OnBackgroundDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.toggleStudentFavorite(activeMess.messId) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.8f))
                                ) {
                                    Icon(
                                        imageVector = if (activeMess.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (activeMess.isFavorite) TertiaryCrimson else OnBackgroundDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .offset(y = (-20).dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(SurfaceContainerLowest)
                            .border(0.5.dp, OutlineSaffronVariant, RoundedCornerShape(28.dp))
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeMess.name,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = OnBackgroundDark
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Address",
                                        tint = TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = activeMess.address,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                    )
                                }
                            }

                            val isOpen = activeMess.status == "open"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isOpen) SecondaryGreen.copy(alpha = 0.15f) else Color.LightGray.copy(alpha = 0.2f))
                                    .border(0.5.dp, if (isOpen) SecondaryGreen else Color.Gray, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (isOpen) "OPEN" else "CLOSED",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isOpen) SecondaryGreen else Color.Gray,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        HorizontalDivider(color = OutlineSaffronVariant.copy(alpha = 0.5f))

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Breakfast", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                Text(text = "07:30 - 09:30", style = MaterialTheme.typography.bodyMedium.copy(color = PrimarySaffron, fontWeight = FontWeight.Bold))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Lunch", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                Text(text = "12:30 - 14:30", style = MaterialTheme.typography.bodyMedium.copy(color = PrimarySaffron, fontWeight = FontWeight.Bold))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "Dinner", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                Text(text = "19:30 - 21:30", style = MaterialTheme.typography.bodyMedium.copy(color = PrimarySaffron, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Meal Calendar",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnBackgroundDark
                                )
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = { showDatePicker = true },
                                    modifier = Modifier.size(24.dp).testTag("calendar_datepicker_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = "Pick a date",
                                        tint = PrimarySaffron,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "July 2026",
                                    style = MaterialTheme.typography.labelMedium.copy(color = TextMuted)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(5) { offset ->
                                val dateString = viewModel.getFutureDateString(offset)
                                val isSelected = dateString == calendarSelectedDate
                                val dayName = when (offset) {
                                    0 -> "Today"
                                    1 -> "Thu"
                                    2 -> "Fri"
                                    3 -> "Sat"
                                    4 -> "Sun"
                                    else -> "Day"
                                }
                                val dayNumber = dateString.split("-").last()

                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(72.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (isSelected) PrimarySaffron else SurfaceContainerLowest)
                                        .border(
                                            width = if (isSelected) 1.5.dp else 0.5.dp,
                                            color = if (isSelected) PrimarySaffron else OutlineSaffronVariant,
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .clickable { viewModel.updateSelectedCalendarDate(dateString) }
                                        .testTag("calendar_day_$offset"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dayName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isSelected) Color.White else TextMuted,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = dayNumber,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                color = if (isSelected) Color.White else OnBackgroundDark,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainer)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val tabs = listOf("breakfast", "lunch", "dinner")
                        tabs.forEach { tab ->
                            val isSelected = activeTab == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(if (isSelected) SurfaceContainerLowest else Color.Transparent)
                                    .clickable { viewModel.updateActiveMealTab(tab) }
                                    .shadow(if (isSelected) 1.dp else 0.dp, CircleShape)
                                    .testTag("tab_$tab"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isSelected) PrimarySaffron else TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }

                if (isMenuLoading) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "LOADING FRESH MEALS...",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = TextMuted.copy(alpha = 0.5f),
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )

                            repeat(3) { index ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(SurfaceContainerLowest)
                                        .border(0.5.dp, OutlineSaffronVariant, RoundedCornerShape(20.dp))
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .background(Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .width(140.dp)
                                                    .height(16.dp)
                                                    .background(Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .width(80.dp)
                                                    .height(12.dp)
                                                    .background(Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(50.dp)
                                            .height(18.dp)
                                            .background(Color.LightGray.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                    )
                                }
                            }
                        }
                    }
                } else if (parsedMenuItems.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp, horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = "Empty Menu",
                                    tint = TextMuted.copy(alpha = 0.25f),
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Menu not published yet",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = OnBackgroundDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "The kitchen team is finalizing tonight's specialties.",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "MAIN COURSE",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = TextMuted,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )

                            parsedMenuItems.forEach { dish ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(SurfaceContainerLowest)
                                        .border(0.5.dp, OutlineSaffronVariant, RoundedCornerShape(20.dp))
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .border(
                                                    width = 1.dp,
                                                    color = if (dish.isVeg) SecondaryGreen else TertiaryCrimson,
                                                    shape = RoundedCornerShape(2.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(if (dish.isVeg) SecondaryGreen else TertiaryCrimson)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = dish.name,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = OnBackgroundDark
                                                )
                                            )
                                            Text(
                                                text = dish.category,
                                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "₹${dish.price}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = PrimarySaffron,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(48.dp)) }
            }
        }
    }

    if (showDatePicker) {
        CustomDatePickerDialog(
            initialDate = calendarSelectedDate,
            onDateSelected = { selectedDate ->
                viewModel.updateSelectedCalendarDate(selectedDate)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

// ----------------------------------------------------
// 7. NOTIFICATIONS SCREEN
// ----------------------------------------------------
@Composable
fun NotificationsScreen(
    viewModel: MainViewModel,
    onNavigateExplore: () -> Unit,
    onNavigateMeals: () -> Unit,
    onNavigateProfile: () -> Unit,
    onBack: () -> Unit
) {
    val list by viewModel.notificationsState.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            StudentBottomBar(
                activeTab = "notifications",
                onTabClick = { tab ->
                    if (tab == "explore") onNavigateExplore()
                    if (tab == "meals") onNavigateMeals()
                    if (tab == "account") onNavigateProfile()
                }
            )
        },
        modifier = Modifier.testTag("notifications_root")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("notifications_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = OnBackgroundDark
                    )
                }

                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OnBackgroundDark
                    )
                )

                Text(
                    text = "Mark all",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PrimarySaffron,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.clickable {
                        coroutineScope.launch {
                            viewModel.markAllNotificationsRead()
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (list.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.NotificationsOff,
                            contentDescription = "No notifications",
                            tint = TextMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No notifications yet",
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextMuted)
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(list) { item ->
                        Card(
                            onClick = {
                                coroutineScope.launch {
                                    viewModel.markNotificationRead(item.id)
                                    viewModel.selectMess(item.messId)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(PrimarySaffron.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Restaurant,
                                        contentDescription = "Notification Icon",
                                        tint = PrimarySaffron,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = OnBackgroundDark
                                            )
                                        )

                                        if (!item.isRead) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(PrimarySaffron)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = item.body,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 8. STUDENT RATING / FEEDBACK SCREEN
// ----------------------------------------------------
@Composable
fun StudentFeedbackScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val studentFeedbackSubmitted by viewModel.studentFeedbackSubmitted.collectAsState()
    val list by viewModel.messesState.collectAsState()
    val activeMessId by viewModel.selectedMessId.collectAsState()
    val activeMess = list.firstOrNull { it.messId == activeMessId }

    var selectedRating by remember { mutableStateOf(5) }
    var commentsInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .testTag("student_feedback_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("feedback_back_button")
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Submit Review",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (activeMess != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = activeMess.coverImageUrl,
                            contentDescription = activeMess.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f))
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = activeMess.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = activeMess.address,
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.8f))
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "How was your meal?",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = OnBackgroundDark
                        )
                    )
                    Text(
                        text = "Your feedback helps us improve the daily menu.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (star in 1..5) {
                            val isActive = selectedRating >= star
                            IconButton(
                                onClick = { selectedRating = star },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("star_$star")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Star $star",
                                    tint = if (isActive) PrimarySaffron else OutlineSaffronVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = commentsInput,
                        onValueChange = { commentsInput = it },
                        placeholder = { Text("Tell us about the taste, portion size, or cleanliness...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("feedback_comment_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = OnBackgroundDark,
                            unfocusedTextColor = OnBackgroundDark,
                            focusedLabelColor = PrimarySaffron,
                            unfocusedLabelColor = TextMuted,
                            focusedPlaceholderColor = TextMuted,
                            unfocusedPlaceholderColor = TextMuted,
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            viewModel.submitStudentFeedback(selectedRating, commentsInput) {
                                onBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_feedback_button")
                    ) {
                        Text(
                            text = "Submit Feedback",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = BackgroundCream
                            )
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = studentFeedbackSubmitted,
            enter = fadeIn() + scaleIn(animationSpec = tween(300, easing = LinearOutSlowInEasing)),
            exit = fadeOut() + scaleOut(animationSpec = tween(200, easing = FastOutLinearInEasing))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .padding(24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BackgroundCream),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(color = PrimarySaffron, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Submitting Review",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = OnBackgroundDark
                            )
                        )
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 9. ADMIN DASHBOARD SCREEN
// ----------------------------------------------------
@Composable
fun AdminDashboardScreen(
    viewModel: MainViewModel,
    onNavigateEditMenu: () -> Unit,
    onNavigateProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val session by viewModel.sessionState.collectAsState()
    if (session?.role != "owner") {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .statusBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Access Denied",
                    tint = TertiaryCrimson,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Access Denied",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = OnBackgroundDark)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Only authorized Canteen Owners can access this dashboard.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        viewModel.logout {
                            onLogout()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron)
                ) {
                    Text("Logout and Re-login", color = BackgroundCream)
                }
            }
        }
        return
    }

    val managedMess by viewModel.managedMess.collectAsState()
    val feedbackList by viewModel.managedMessFeedback.collectAsState()
    val todayMenus by viewModel.managedTodayMenus.collectAsState()

    var activeInboxOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAdminDashboard()
    }

    Scaffold(
        bottomBar = {
            AdminBottomBar(
                activeTab = "dashboard",
                onTabClick = { tab ->
                    if (tab == "account") onNavigateProfile()
                }
            )
        },
        modifier = Modifier.testTag("admin_dashboard_root")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(innerPadding)
        ) {
            if (session?.selectedMessId.isNullOrEmpty()) {
                var inlineStep by remember { mutableStateOf(1) }
                val name by viewModel.wizardMessName.collectAsState()
                val desc by viewModel.wizardMessDesc.collectAsState()
                val address by viewModel.wizardMessAddress.collectAsState()
                val activeTags by viewModel.wizardCuisineTags.collectAsState()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.Start
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = "Canteen Setup",
                                tint = PrimarySaffron,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Setup Your Mess Profile",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = PrimarySaffron,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = "Step $inlineStep of 3",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PrimarySaffron,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LinearProgressIndicator(
                        progress = inlineStep / 3f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = PrimarySaffron,
                        trackColor = SurfaceContainerHigh
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Welcome to your Dashboard!",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = OnBackgroundDark
                        )
                    )
                    Text(
                        text = "Create your canteen profile step-by-step to start publishing menus and receiving feedback.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (inlineStep == 1) {
                                Text(
                                    text = "CANTEEN IDENTIFICATION",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = OnBackgroundDark
                                    )
                                )

                                Column {
                                    Text(
                                        text = "CANTEEN NAME",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = OnBackgroundDark
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = { viewModel.onWizardNameChange(it) },
                                        placeholder = { Text("e.g. Skyline Dining Hall") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("wizard_name_input"),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = OnBackgroundDark,
                                            unfocusedTextColor = OnBackgroundDark,
                                            focusedLabelColor = PrimarySaffron,
                                            unfocusedLabelColor = TextMuted,
                                            focusedPlaceholderColor = TextMuted,
                                            unfocusedPlaceholderColor = TextMuted,
                                            focusedBorderColor = PrimarySaffron,
                                            unfocusedBorderColor = OutlineSaffronVariant
                                        ),
                                        singleLine = true
                                    )
                                }

                                Column {
                                    Text(
                                        text = "DESCRIPTION",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = OnBackgroundDark
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = desc,
                                        onValueChange = { viewModel.onWizardDescChange(it) },
                                        placeholder = { Text("Describe the cuisine, timing, and specialty of your mess...") },
                                        minLines = 3,
                                        maxLines = 4,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("wizard_desc_input"),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = OnBackgroundDark,
                                            unfocusedTextColor = OnBackgroundDark,
                                            focusedLabelColor = PrimarySaffron,
                                            unfocusedLabelColor = TextMuted,
                                            focusedPlaceholderColor = TextMuted,
                                            unfocusedPlaceholderColor = TextMuted,
                                            focusedBorderColor = PrimarySaffron,
                                            unfocusedBorderColor = OutlineSaffronVariant
                                        )
                                    )
                                }
                            } else if (inlineStep == 2) {
                                Text(
                                    text = "CANTEEN LOCATION",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = OnBackgroundDark
                                    )
                                )

                                Column {
                                    Text(
                                        text = "CAMPUS ADDRESS",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = OnBackgroundDark
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedTextField(
                                        value = address,
                                        onValueChange = { viewModel.onWizardAddressChange(it) },
                                        placeholder = { Text("e.g. Hostel Block B, North Campus") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("wizard_address_input"),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = OnBackgroundDark,
                                            unfocusedTextColor = OnBackgroundDark,
                                            focusedLabelColor = PrimarySaffron,
                                            unfocusedLabelColor = TextMuted,
                                            focusedPlaceholderColor = TextMuted,
                                            unfocusedPlaceholderColor = TextMuted,
                                            focusedBorderColor = PrimarySaffron,
                                            unfocusedBorderColor = OutlineSaffronVariant
                                        )
                                    )
                                }
                            } else {
                                Text(
                                    text = "CUISINE SPECIALTIES",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = OnBackgroundDark
                                    )
                                )

                                Text(
                                    text = "Select cuisine tags offered at your mess:",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )

                                val tags = listOf("North Indian", "South Indian", "Continental", "Chinese", "Regional Snacks", "Healthy/Salads")
                                FlowRowLayout(
                                    spacing = 8.dp
                                ) {
                                    tags.forEach { tag ->
                                        val isSelected = activeTags.contains(tag)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(if (isSelected) PrimarySaffron else SurfaceContainer)
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isSelected) PrimarySaffron else OutlineSaffronVariant,
                                                    shape = RoundedCornerShape(20.dp)
                                                )
                                                .clickable { viewModel.toggleWizardTag(tag) }
                                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                                .testTag("wizard_cuisine_$tag"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = tag,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = if (isSelected) Color.White else TextMuted,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (inlineStep > 1) {
                            Button(
                                onClick = { inlineStep-- },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SurfaceContainerHigh,
                                    contentColor = OnBackgroundDark
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Text("Back", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = {
                                if (inlineStep < 3) {
                                    inlineStep++
                                } else {
                                    viewModel.submitOnboardingWizard {
                                        viewModel.loadAdminDashboard()
                                    }
                                }
                            },
                            enabled = when (inlineStep) {
                                1 -> name.isNotBlank()
                                2 -> address.isNotBlank()
                                else -> true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimarySaffron,
                                disabledContainerColor = SurfaceContainerHighest
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("wizard_submit_button")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (inlineStep < 3) "Next" else "Finish Setup",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (inlineStep < 3 || (name.isNotBlank() && address.isNotBlank())) Color.White else TextMuted
                                    )
                                )
                                if (inlineStep < 3) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next")
                                }
                            }
                        }
                    }
                }
            } else if (managedMess == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimarySaffron)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = managedMess!!.name,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = OnBackgroundDark
                                    )
                                )
                                Text(
                                    text = managedMess!!.address,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PrimarySaffronContainer)
                                    .clickable { onNavigateProfile() }
                                    .testTag("admin_profile_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = managedMess!!.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = OnPrimarySaffronContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "LIVE MESS STATUS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextMuted
                                    )
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SurfaceContainer)
                                        .padding(2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val statuses = listOf("open", "closed", "unavail")
                                    statuses.forEach { st ->
                                        val isSelected = managedMess!!.status == st
                                        val btnColor = when (st) {
                                            "open" -> SecondaryGreen
                                            "closed" -> Color.Gray
                                            else -> TertiaryCrimson
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) SurfaceContainerLowest else Color.Transparent)
                                                .clickable { viewModel.updateMessStatus(st) }
                                                .shadow(if (isSelected) 1.dp else 0.dp)
                                                .testTag("status_switch_$st"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (st) {
                                                    "open" -> "Open"
                                                    "closed" -> "Closed"
                                                    else -> "Unavail."
                                                },
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = if (isSelected) btnColor else TextMuted,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(text = "MENU VIEWS", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(text = "1,284", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = PrimarySaffron))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = "Up", tint = SecondaryGreen, modifier = Modifier.size(16.dp))
                                        Text(text = "12%", style = MaterialTheme.typography.labelSmall.copy(color = SecondaryGreen))
                                    }
                                }
                            }

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(text = "FOLLOWERS", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(text = "${managedMess!!.followerCount}", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = PrimarySaffron))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(imageVector = Icons.Default.Group, contentDescription = "Followers", tint = TextMuted, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Today's Menu Status",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                                )
                                Text(
                                    text = viewModel.getTodayDateString(),
                                    style = MaterialTheme.typography.labelMedium.copy(color = TextMuted)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            val types = listOf("breakfast", "lunch", "dinner")
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                types.forEach { mType ->
                                    val menuEntry = todayMenus.firstOrNull { it.mealType == mType }
                                    val isPublished = menuEntry != null && menuEntry.status == "published"

                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = when (mType) {
                                                        "breakfast" -> Icons.Default.BreakfastDining
                                                        "lunch" -> Icons.Default.LunchDining
                                                        else -> Icons.Default.DinnerDining
                                                    },
                                                    contentDescription = mType,
                                                    tint = PrimarySaffron,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = mType.replaceFirstChar { it.uppercase() },
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                    Text(
                                                        text = if (isPublished) "Live Specials Published" else "Not Published",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = if (isPublished) SecondaryGreen else Color.Gray,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    )
                                                }
                                            }

                                            Button(
                                                onClick = {
                                                    viewModel.prepareAdminMenuEdit(mType, viewModel.getTodayDateString())
                                                    onNavigateEditMenu()
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isPublished) SurfaceContainer else PrimarySaffron
                                                ),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.testTag("action_edit_menu_$mType")
                                            ) {
                                                Text(
                                                    text = if (isPublished) "Edit Menu" else "Publish",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = if (isPublished) PrimarySaffron else BackgroundCream,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            onClick = { activeInboxOpen = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_feedback_shortcuts")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Feedback, contentDescription = "Feedback", tint = PrimarySaffron)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(text = "Feedback Inbox", fontWeight = FontWeight.Bold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (feedbackList.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(TertiaryCrimson),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${feedbackList.size}",
                                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Chevron", tint = TextMuted)
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }
        }

        if (activeInboxOpen) {
            AlertDialog(
                onDismissRequest = { activeInboxOpen = false },
                title = { Text(text = "Student Feedback", fontWeight = FontWeight.Bold, color = OnBackgroundDark) },
                text = {
                    Column {
                        if (feedbackList.isEmpty()) {
                            Text(text = "No reviews submitted yet.", style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted))
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .height(280.dp)
                                    .fillMaxWidth()
                            ) {
                                items(feedbackList) { f ->
                                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = f.studentName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium.copy(color = OnBackgroundDark))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(imageVector = Icons.Default.Star, contentDescription = "*", tint = PrimarySaffron, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text(text = "${f.rating}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = f.comment, style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted))
                                        Spacer(modifier = Modifier.height(8.dp))
                                        HorizontalDivider(color = OutlineSaffronVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeInboxOpen = false }) {
                        Text(text = "Close", color = PrimarySaffron)
                    }
                },
                containerColor = BackgroundCream
            )
        }
    }
}

// ----------------------------------------------------
// 10. ADMIN EDIT/ADD MENU SCREEN
// ----------------------------------------------------
@Composable
fun AdminEditMenuScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val session by viewModel.sessionState.collectAsState()
    if (session?.role != "owner") {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .statusBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Access Denied",
                    tint = TertiaryCrimson,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Access Denied",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = OnBackgroundDark)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Only authorized Canteen Owners can access menu editing features.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron)
                ) {
                    Text("Go Back", color = BackgroundCream)
                }
            }
        }
        return
    }

    val mealType by viewModel.adminSelectedMealType.collectAsState()
    val date by viewModel.adminSelectedDate.collectAsState()
    val items by viewModel.adminMenuItems.collectAsState()

    var itemNameInput by remember { mutableStateOf("") }
    var itemCategoryInput by remember { mutableStateOf("Main Course") }
    var itemVegInput by remember { mutableStateOf(true) }
    var itemPriceInput by remember { mutableStateOf("45") }

    Scaffold(
        modifier = Modifier.testTag("admin_edit_menu_root")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_edit_back")) {
                    Icon(imageVector = Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Edit ${mealType.replaceFirstChar { it.uppercase() }} Menu",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
                Spacer(modifier = Modifier.width(36.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimarySaffron.copy(alpha = 0.08f))
                    .border(0.5.dp, PrimarySaffron, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "MEAL TYPE: ${mealType.uppercase()}", style = MaterialTheme.typography.labelSmall.copy(color = PrimarySaffron, fontWeight = FontWeight.Bold))
                Text(text = "DATE: $date", style = MaterialTheme.typography.labelSmall.copy(color = PrimarySaffron, fontWeight = FontWeight.Bold))
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = "ADD NEW DISH", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark))
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = itemNameInput,
                                onValueChange = { itemNameInput = it },
                                placeholder = { Text("Dish name (e.g. Masala Dosa)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_dish_name_input"),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = OnBackgroundDark,
                                    unfocusedTextColor = OnBackgroundDark,
                                    focusedPlaceholderColor = TextMuted,
                                    unfocusedPlaceholderColor = TextMuted,
                                    focusedBorderColor = PrimarySaffron,
                                    unfocusedBorderColor = OutlineSaffronVariant
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = itemCategoryInput,
                                    onValueChange = { itemCategoryInput = it },
                                    placeholder = { Text("Category (e.g. Main Course)") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_category_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = OnBackgroundDark,
                                        unfocusedTextColor = OnBackgroundDark,
                                        focusedPlaceholderColor = TextMuted,
                                        unfocusedPlaceholderColor = TextMuted,
                                        focusedBorderColor = PrimarySaffron,
                                        unfocusedBorderColor = OutlineSaffronVariant
                                    ),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = itemPriceInput,
                                    onValueChange = { itemPriceInput = it },
                                    placeholder = { Text("Price (INR)") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_price_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = OnBackgroundDark,
                                        unfocusedTextColor = OnBackgroundDark,
                                        focusedPlaceholderColor = TextMuted,
                                        unfocusedPlaceholderColor = TextMuted,
                                        focusedBorderColor = PrimarySaffron,
                                        unfocusedBorderColor = OutlineSaffronVariant
                                    ),
                                    singleLine = true
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Veg Only Dish?", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                Switch(
                                    checked = itemVegInput,
                                    onCheckedChange = { itemVegInput = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = SecondaryGreen, checkedTrackColor = SecondaryGreenContainer)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    val priceInt = itemPriceInput.toIntOrNull() ?: 45
                                    viewModel.addAdminMenuItem(itemNameInput, itemVegInput, itemCategoryInput, priceInt)
                                    itemNameInput = ""
                                    itemPriceInput = "45"
                                },
                                enabled = itemNameInput.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("admin_add_dish_button")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "Add to Menu List", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Current Items List (${items.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                    )
                }

                if (items.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "No items added yet.", style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted))
                        }
                    }
                } else {
                    itemsIndexed(items) { index, dish ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceContainerLowest)
                                .border(0.5.dp, OutlineSaffronVariant, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .border(
                                            width = 1.dp,
                                            color = if (dish.isVeg) SecondaryGreen else TertiaryCrimson,
                                            shape = RoundedCornerShape(2.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (dish.isVeg) SecondaryGreen else TertiaryCrimson)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = dish.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                    Text(text = "${dish.category}  •  ₹${dish.price}", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                                }
                            }

                            IconButton(
                                onClick = { viewModel.removeAdminMenuItem(index) },
                                modifier = Modifier.testTag("remove_dish_$index")
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove", tint = TertiaryCrimson)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.saveAdminMenuAsDraft {
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("admin_save_draft_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimarySaffron),
                    border = BorderStroke(1.5.dp, PrimarySaffron)
                ) {
                    Text(text = "Save Draft", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        viewModel.saveAndPublishAdminMenu {
                            onBack()
                        }
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(52.dp)
                        .testTag("admin_publish_live_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron)
                ) {
                    Text(text = "Publish Live Menu", fontWeight = FontWeight.Bold, color = BackgroundCream)
                }
            }
        }
    }
}

// ----------------------------------------------------
// PROFILE SCREEN
// ----------------------------------------------------
@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onNavigateExplore: () -> Unit,
    onNavigateMeals: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    val session by viewModel.sessionState.collectAsState()
    val context = LocalContext.current

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            viewModel.startRealTimeLocationUpdates()
        }
    }

    LaunchedEffect(Unit) {
        val fineGranted = context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarseGranted = context.checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            viewModel.startRealTimeLocationUpdates()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    if (session == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimarySaffron)
        }
    } else {
        val currentSession = session!!
        var nameInput by remember(currentSession) { mutableStateOf(currentSession.userName) }
        var emailInput by remember(currentSession) { mutableStateOf(currentSession.userEmail) }
        var dietaryInput by remember(currentSession) { mutableStateOf(currentSession.dietaryPreference) }
        var hostelInput by remember(currentSession) { mutableStateOf(currentSession.hostelName) }
        
        var isSaving by remember { mutableStateOf(false) }
        var showSaveSuccess by remember { mutableStateOf(false) }
        var showLogoutConfirm by remember { mutableStateOf(false) }

        Scaffold(
            bottomBar = {
                if (currentSession.role == "student") {
                    StudentBottomBar(
                        activeTab = "account",
                        onTabClick = { tab ->
                            if (tab == "explore") onNavigateExplore()
                            if (tab == "meals") onNavigateMeals()
                            if (tab == "notifications") onNavigateNotifications()
                        }
                    )
                }
            },
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(BackgroundCream)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = OnBackgroundDark
                        )
                    }
                    Text(
                        text = "My Profile",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = OnBackgroundDark
                        )
                    )
                    Spacer(modifier = Modifier.width(48.dp)) // Visual balance
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("profile_screen_root")
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundCream)
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    // Avatar & Summary Card
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_avatar_card"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(CircleShape)
                                        .background(PrimarySaffron.copy(alpha = 0.1f))
                                        .border(2.dp, PrimarySaffron, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (nameInput.isNotBlank()) nameInput.take(1).uppercase() else "C",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            color = PrimarySaffron,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 38.sp
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = currentSession.userName,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = OnBackgroundDark
                                    )
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = "Phone",
                                        tint = TextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = currentSession.phoneNumber,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                val isStudent = currentSession.role == "student"
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isStudent) PrimarySaffron.copy(alpha = 0.12f) else TertiaryCrimson.copy(alpha = 0.12f))
                                        .border(
                                            width = 0.5.dp,
                                            color = if (isStudent) PrimarySaffron else TertiaryCrimson,
                                            shape = CircleShape
                                        )
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (isStudent) "STUDENT PATRON" else "MESS OPERATOR",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isStudent) PrimarySaffron else TertiaryCrimson,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }

                                if (isStudent) {
                                    val userLocation by viewModel.userCurrentLocationName.collectAsState()
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = "Current GPS Location",
                                            tint = PrimarySaffron,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = userLocation.ifEmpty { "Locating..." },
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = OnBackgroundDark,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Form Fields Section
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "PERSONAL INFORMATION",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = OnBackgroundDark,
                                        letterSpacing = 1.sp
                                    )
                                )

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it },
                                    label = { Text("Full Name") },
                                    placeholder = { Text("e.g. Alex Morgan") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("profile_name_input"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = OnBackgroundDark,
                                        unfocusedTextColor = OnBackgroundDark,
                                        focusedPlaceholderColor = TextMuted,
                                        unfocusedPlaceholderColor = TextMuted,
                                        focusedBorderColor = PrimarySaffron,
                                        unfocusedBorderColor = OutlineSaffronVariant,
                                        focusedLabelColor = PrimarySaffron,
                                        unfocusedLabelColor = TextMuted
                                    ),
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PrimarySaffron)
                                    }
                                )

                                OutlinedTextField(
                                    value = emailInput,
                                    onValueChange = { emailInput = it },
                                    label = { Text("Email Address") },
                                    placeholder = { Text("e.g. student@campus.edu") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("profile_email_input"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = OnBackgroundDark,
                                        unfocusedTextColor = OnBackgroundDark,
                                        focusedPlaceholderColor = TextMuted,
                                        unfocusedPlaceholderColor = TextMuted,
                                        focusedBorderColor = PrimarySaffron,
                                        unfocusedBorderColor = OutlineSaffronVariant,
                                        focusedLabelColor = PrimarySaffron,
                                        unfocusedLabelColor = TextMuted
                                    ),
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = PrimarySaffron)
                                    }
                                )
                            }
                        }
                    }

                    // Role Specific Preferences Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                if (currentSession.role == "student") {
                                    Text(
                                        text = "DIETARY & RESIDENCE",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = OnBackgroundDark,
                                            letterSpacing = 1.sp
                                        )
                                    )

                                    // Custom Segmented Row for Dietary Preferences
                                    Text(
                                        text = "Dietary Preference",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceContainer)
                                            .padding(3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val preferences = listOf(
                                            "any" to "Any",
                                            "veg" to "Veg Only",
                                            "non-veg" to "Non-Veg"
                                        )
                                        preferences.forEach { (key, label) ->
                                            val isSelected = dietaryInput == key
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clip(CircleShape)
                                                    .background(if (isSelected) SurfaceContainerLowest else Color.Transparent)
                                                    .clickable { dietaryInput = key }
                                                    .testTag("diet_pref_$key"),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = if (isSelected) PrimarySaffron else TextMuted,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    OutlinedTextField(
                                        value = hostelInput,
                                        onValueChange = { hostelInput = it },
                                        label = { Text("Hostel Residence") },
                                        placeholder = { Text("e.g. Ramanujan Hostel") },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("profile_hostel_input"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = OnBackgroundDark,
                                            unfocusedTextColor = OnBackgroundDark,
                                            focusedPlaceholderColor = TextMuted,
                                            unfocusedPlaceholderColor = TextMuted,
                                            focusedBorderColor = PrimarySaffron,
                                            unfocusedBorderColor = OutlineSaffronVariant,
                                            focusedLabelColor = PrimarySaffron,
                                            unfocusedLabelColor = TextMuted
                                        ),
                                        singleLine = true,
                                        leadingIcon = {
                                            Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = PrimarySaffron)
                                        }
                                    )
                                } else {
                                    // Owner Mess Information
                                    Text(
                                        text = "MANAGED MESS",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = OnBackgroundDark,
                                            letterSpacing = 1.sp
                                        )
                                    )

                                    val messList by viewModel.messesState.collectAsState()
                                    val managedMess = messList.firstOrNull { it.ownerId == currentSession.phoneNumber }

                                    if (managedMess != null) {
                                        var mName by remember(managedMess) { mutableStateOf(managedMess.name) }
                                        var mAddress by remember(managedMess) { mutableStateOf(managedMess.address) }
                                        var mLat by remember(managedMess) { mutableStateOf(managedMess.lat.toString()) }
                                        var mLng by remember(managedMess) { mutableStateOf(managedMess.lng.toString()) }
                                        val deviceLat by viewModel.userLat.collectAsState()
                                        val deviceLng by viewModel.userLng.collectAsState()
                                        val deviceAddr by viewModel.userCurrentLocationName.collectAsState()

                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(SurfaceContainerLow)
                                                    .padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = managedMess.name,
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                                    )
                                                    Text(
                                                        text = managedMess.address,
                                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                                    )
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(SecondaryGreen.copy(alpha = 0.15f))
                                                        .border(0.5.dp, SecondaryGreen, RoundedCornerShape(8.dp))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = managedMess.status.uppercase(),
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = SecondaryGreen,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    )
                                                }
                                            }

                                            Text(
                                                text = "EDIT MESS DETAILS & GPS COORDS",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimarySaffron)
                                            )

                                            OutlinedTextField(
                                                value = mName,
                                                onValueChange = { mName = it },
                                                label = { Text("Mess/Canteen Name") },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = OnBackgroundDark,
                                                    unfocusedTextColor = OnBackgroundDark,
                                                    focusedLabelColor = PrimarySaffron,
                                                    unfocusedLabelColor = TextMuted,
                                                    focusedPlaceholderColor = TextMuted,
                                                    unfocusedPlaceholderColor = TextMuted,
                                                    focusedBorderColor = PrimarySaffron,
                                                    unfocusedBorderColor = OutlineSaffronVariant
                                                )
                                            )

                                            OutlinedTextField(
                                                value = mAddress,
                                                onValueChange = { mAddress = it },
                                                label = { Text("Mess Address") },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = OnBackgroundDark,
                                                    unfocusedTextColor = OnBackgroundDark,
                                                    focusedLabelColor = PrimarySaffron,
                                                    unfocusedLabelColor = TextMuted,
                                                    focusedPlaceholderColor = TextMuted,
                                                    unfocusedPlaceholderColor = TextMuted,
                                                    focusedBorderColor = PrimarySaffron,
                                                    unfocusedBorderColor = OutlineSaffronVariant
                                                )
                                            )

                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                OutlinedTextField(
                                                    value = mLat,
                                                    onValueChange = { mLat = it },
                                                    label = { Text("Latitude") },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedTextColor = OnBackgroundDark,
                                                        unfocusedTextColor = OnBackgroundDark,
                                                        focusedLabelColor = PrimarySaffron,
                                                        unfocusedLabelColor = TextMuted,
                                                        focusedPlaceholderColor = TextMuted,
                                                        unfocusedPlaceholderColor = TextMuted,
                                                        focusedBorderColor = PrimarySaffron,
                                                        unfocusedBorderColor = OutlineSaffronVariant
                                                    )
                                                )
                                                OutlinedTextField(
                                                    value = mLng,
                                                    onValueChange = { mLng = it },
                                                    label = { Text("Longitude") },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedTextColor = OnBackgroundDark,
                                                        unfocusedTextColor = OnBackgroundDark,
                                                        focusedLabelColor = PrimarySaffron,
                                                        unfocusedLabelColor = TextMuted,
                                                        focusedPlaceholderColor = TextMuted,
                                                        unfocusedPlaceholderColor = TextMuted,
                                                        focusedBorderColor = PrimarySaffron,
                                                        unfocusedBorderColor = OutlineSaffronVariant
                                                    )
                                                )
                                            }

                                            Button(
                                                onClick = {
                                                    mLat = deviceLat.toString()
                                                    mLng = deviceLng.toString()
                                                    if (deviceAddr.isNotEmpty() && !deviceAddr.startsWith("Location") && !deviceAddr.startsWith("Permission")) {
                                                        mAddress = deviceAddr
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron.copy(alpha = 0.1f), contentColor = PrimarySaffron),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(imageVector = Icons.Default.LocationOn, contentDescription = null)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Use Device Current Location", fontWeight = FontWeight.Bold)
                                            }

                                            Button(
                                                onClick = {
                                                    val latVal = mLat.toDoubleOrNull() ?: managedMess.lat
                                                    val lngVal = mLng.toDoubleOrNull() ?: managedMess.lng
                                                    viewModel.updateMessLocationAndDetails(
                                                        messId = managedMess.messId,
                                                        name = mName,
                                                        address = mAddress,
                                                        lat = latVal,
                                                        lng = lngVal
                                                    ) {
                                                        // Complete callback
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Save Mess Location & Details", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "No active mess registered yet. Please complete setup in wizard.",
                                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Save Button
                    item {
                        Button(
                            onClick = {
                                isSaving = true
                                viewModel.updateProfile(
                                    name = nameInput,
                                    email = emailInput,
                                    dietaryPref = dietaryInput,
                                    hostel = hostelInput
                                ) {
                                    isSaving = false
                                    showSaveSuccess = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("profile_save_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                            enabled = !isSaving && nameInput.isNotBlank()
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(color = BackgroundCream, modifier = Modifier.size(24.dp))
                            } else {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.Save, contentDescription = "Save")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Save Profile Settings",
                                        fontWeight = FontWeight.Bold,
                                        color = BackgroundCream,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                        }
                    }

                    // Logout Button
                    item {
                        OutlinedButton(
                            onClick = { showLogoutConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("profile_logout_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TertiaryCrimson),
                            border = BorderStroke(1.5.dp, TertiaryCrimson)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Logout")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Log Out of Account",
                                    fontWeight = FontWeight.Bold,
                                    color = TertiaryCrimson,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }

                // Save Success SnackBar or Dialog
                if (showSaveSuccess) {
                    AlertDialog(
                        onDismissRequest = { showSaveSuccess = false },
                        confirmButton = {
                            Button(
                                onClick = { showSaveSuccess = false },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron)
                            ) {
                                Text("OK", color = BackgroundCream)
                            }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Success",
                                    tint = SecondaryGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Profile Saved", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            }
                        },
                        text = {
                            Text("Your personal profile settings and food preferences have been saved successfully to Room database.")
                        },
                        containerColor = SurfaceContainerLowest,
                        shape = RoundedCornerShape(28.dp)
                    )
                }

                // Logout Confirmation Dialog
                if (showLogoutConfirm) {
                    AlertDialog(
                        onDismissRequest = { showLogoutConfirm = false },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showLogoutConfirm = false
                                    viewModel.logout {
                                        onLogout()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TertiaryCrimson)
                            ) {
                                Text("Yes, Log Out", color = BackgroundCream)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showLogoutConfirm = false }) {
                                Text("Cancel", color = TextMuted)
                            }
                        },
                        title = {
                            Text("Log Out?", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        },
                        text = {
                            Text("Are you sure you want to log out of MessMate? You will need to log back in using your OTP verification.")
                        },
                        containerColor = SurfaceContainerLowest,
                        shape = RoundedCornerShape(28.dp)
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// MENU HISTORY SCREEN
// ----------------------------------------------------
@Composable
fun MenuHistoryScreen(
    viewModel: MainViewModel,
    onNavigateExplore: () -> Unit,
    onNavigateNotifications: () -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigateDetail: (String) -> Unit,
    onBack: () -> Unit
) {
    val historyMenus by viewModel.selectedMessMenusHistory.collectAsState()
    val messList by viewModel.messesState.collectAsState()
    val selectedMessId by viewModel.selectedMessId.collectAsState()
    val activeMess = messList.firstOrNull { it.messId == selectedMessId }

    var selectedTab by remember { mutableStateOf("browse") }

    Scaffold(
        bottomBar = {
            StudentBottomBar(
                activeTab = "meals",
                onTabClick = { tab ->
                    if (tab == "explore") onNavigateExplore()
                    if (tab == "notifications") onNavigateNotifications()
                    if (tab == "account") onNavigateProfile()
                }
            )
        },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BackgroundCream)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("menu_history_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = OnBackgroundDark
                    )
                }
                Text(
                    text = if (selectedTab == "browse") "Browse Canteen Menus" else "Mess History",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = OnBackgroundDark
                    )
                )
                Spacer(modifier = Modifier.width(48.dp))
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .testTag("menu_history_screen_root")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(innerPadding)
        ) {
            // Segmented Tab Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SurfaceContainer)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selectedTab == "browse") SurfaceContainerLowest else Color.Transparent)
                        .clickable { selectedTab = "browse" }
                        .shadow(if (selectedTab == "browse") 1.dp else 0.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Browse Menus",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == "browse") PrimarySaffron else TextMuted
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selectedTab == "history") SurfaceContainerLowest else Color.Transparent)
                        .clickable { selectedTab = "history" }
                        .shadow(if (selectedTab == "history") 1.dp else 0.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Mess History",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == "history") PrimarySaffron else TextMuted
                        )
                    )
                }
            }

            if (selectedTab == "browse") {
                // Search and Filter section
                val searchQuery by viewModel.menuSearchQuery.collectAsState()
                val selectedDishCategory by viewModel.selectedDishCategory.collectAsState()
                val selectedMealType by viewModel.selectedMealType.collectAsState()
                val selectedDietaryPreference by viewModel.selectedDietaryPreference.collectAsState()
                val browseMenus by viewModel.browseMenus.collectAsState()

                // Search field
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(SurfaceContainerLowest)
                        .border(0.5.dp, OutlineSaffronVariant, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Menus",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    androidx.compose.foundation.text.BasicTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setMenuSearchQuery(it) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = OnBackgroundDark),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("menu_search_input"),
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search dishes, menus, mess...",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted.copy(alpha = 0.5f))
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setMenuSearchQuery("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // 1. Meal Type Row (All, Breakfast, Lunch, Dinner)
                val mealTypes = listOf("All", "Breakfast", "Lunch", "Dinner")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(mealTypes) { meal ->
                        val isSelected = selectedMealType == meal
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) PrimarySaffron else SurfaceContainer)
                                .clickable { viewModel.setMealType(meal) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("filter_meal_$meal"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = meal,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isSelected) Color.White else TextMuted,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }

                // 2. Category Row (All, Main Course, Beverages, Specials)
                val categories = listOf("All", "Main Course", "Beverages", "Specials")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedDishCategory == cat
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) PrimarySaffron else SurfaceContainer)
                                .clickable { viewModel.setDishCategory(cat) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("filter_cat_$cat"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isSelected) Color.White else TextMuted,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }

                // 3. Dietary Preferences (Any, Veg only, Non-Veg)
                val diets = listOf("Any", "Veg", "Non-Veg")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    diets.forEach { diet ->
                        val isSelected = selectedDietaryPreference == diet
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) PrimarySaffronContainer else SurfaceContainerLow)
                                .border(
                                    1.dp,
                                    if (isSelected) PrimarySaffron else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { viewModel.setDietaryPreference(diet) }
                                .padding(vertical = 8.dp)
                                .testTag("filter_diet_$diet"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (diet != "Any") {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (diet == "Veg") SecondaryGreen else TertiaryCrimson)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = if (diet == "Any") "Any Diet" else if (diet == "Veg") "Veg only" else "Non-Veg",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (isSelected) OnPrimarySaffronContainer else TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search Results list
                if (browseMenus.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = "No results",
                                tint = TextMuted.copy(alpha = 0.3f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No matching dishes found",
                                style = MaterialTheme.typography.bodyLarge.copy(color = TextMuted, fontWeight = FontWeight.Medium)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(browseMenus) { bItem ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("browse_dish_${bItem.item.name}"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .border(1.dp, if (bItem.item.isVeg) SecondaryGreen else TertiaryCrimson)
                                                    .padding(2.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(CircleShape)
                                                        .background(if (bItem.item.isVeg) SecondaryGreen else TertiaryCrimson)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = bItem.item.name,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = OnBackgroundDark
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = bItem.messName,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = PrimarySaffron,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(SurfaceContainer)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = bItem.mealType.replaceFirstChar { it.uppercase() },
                                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(SurfaceContainer)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = bItem.item.category,
                                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                                )
                                            }
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "₹${bItem.item.price}",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = OnBackgroundDark
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = {
                                                onNavigateDetail(bItem.messId)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron.copy(alpha = 0.1f)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text(
                                                text = "View Mess",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = PrimarySaffron,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Historical records section
                if (activeMess != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = activeMess.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Historical records of published breakfast, lunch, and dinner menus.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                            )
                        }
                    }
                }

                if (historyMenus.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "No History",
                                tint = TextMuted.copy(alpha = 0.3f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (activeMess == null) "Select a mess from Explore to see history" else "No past menus found",
                                style = MaterialTheme.typography.bodyLarge.copy(color = TextMuted, fontWeight = FontWeight.Medium)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 24.dp, top = 8.dp)
                    ) {
                        val groupedMenus = historyMenus.sortedByDescending { it.date }.groupBy { it.date }
                        groupedMenus.forEach { (date, menus) ->
                            item {
                                Text(
                                    text = date,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = PrimarySaffron
                                    ),
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }

                            items(menus) { menu ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = menu.mealType.uppercase(),
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (menu.mealType == "breakfast") SecondaryGreen else if (menu.mealType == "lunch") PrimarySaffron else TertiaryCrimson
                                                )
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(PrimarySaffron.copy(alpha = 0.1f))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "Published",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = PrimarySaffron,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        val dishes = remember(menu) { viewModel.jsonToItems(menu.itemsJson) }
                                        dishes.forEach { dish ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(if (dish.isVeg) SecondaryGreen else TertiaryCrimson)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = dish.name,
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                                    )
                                                }
                                                Text(
                                                    text = "₹${dish.price}",
                                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// CUSTOM DATE PICKER DIALOG
// ----------------------------------------------------
@Composable
fun CustomDatePickerDialog(
    initialDate: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedDay by remember {
        val dayNum = initialDate.split("-").lastOrNull()?.toIntOrNull() ?: 15
        mutableStateOf(dayNum)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val formattedDate = String.format("2026-07-%02d", selectedDay)
                    onDateSelected(formattedDate)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron)
            ) {
                Text("Select Date", color = BackgroundCream)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = PrimarySaffron)
                Text(
                    text = "Select Calendar Date",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "July 2026",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimarySaffron),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val daysOfWeek = listOf("M", "T", "W", "T", "F", "S", "S")
                    daysOfWeek.forEach { day ->
                        Text(
                            text = day,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextMuted),
                            modifier = Modifier.width(32.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val startOffset = 2
                    val totalDays = 31
                    var currentDay = 1

                    for (week in 0..5) {
                        if (currentDay > totalDays) break
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (dayOfWeek in 0..6) {
                                if (week == 0 && dayOfWeek < startOffset) {
                                    Spacer(modifier = Modifier.size(32.dp))
                                } else if (currentDay <= totalDays) {
                                    val day = currentDay
                                    val isSelected = selectedDay == day
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) PrimarySaffron else Color.Transparent)
                                            .clickable { selectedDay = day }
                                            .testTag("date_picker_day_$day"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = day.toString(),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = if (isSelected) Color.White else OnBackgroundDark,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        )
                                    }
                                    currentDay++
                                } else {
                                    Spacer(modifier = Modifier.size(32.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        containerColor = SurfaceContainerLowest,
        shape = RoundedCornerShape(28.dp)
    )
}

// ----------------------------------------------------
// BOTTOM NAVIGATION SHAPES
// ----------------------------------------------------
@Composable
fun StudentBottomBar(
    activeTab: String,
    onTabClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        NavigationBar(
            containerColor = SurfaceContainerLowest,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, OutlineSaffronVariant, RoundedCornerShape(24.dp))
                .shadow(8.dp, RoundedCornerShape(24.dp))
                .testTag("student_bottom_bar")
        ) {
            NavigationBarItem(
                selected = activeTab == "explore",
                onClick = { onTabClick("explore") },
                icon = { Icon(imageVector = Icons.Default.Restaurant, contentDescription = "Explore") },
                label = { Text("Explore", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimarySaffron,
                    selectedTextColor = PrimarySaffron,
                    indicatorColor = PrimarySaffron.copy(alpha = 0.12f),
                    unselectedIconColor = TextMuted.copy(alpha = 0.6f),
                    unselectedTextColor = TextMuted.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("nav_explore")
            )
            NavigationBarItem(
                selected = activeTab == "meals",
                onClick = { onTabClick("meals") },
                icon = { Icon(imageVector = Icons.Default.CalendarToday, contentDescription = "Meals") },
                label = { Text("Meals", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimarySaffron,
                    selectedTextColor = PrimarySaffron,
                    indicatorColor = PrimarySaffron.copy(alpha = 0.12f),
                    unselectedIconColor = TextMuted.copy(alpha = 0.6f),
                    unselectedTextColor = TextMuted.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("nav_meals")
            )
            NavigationBarItem(
                selected = activeTab == "notifications",
                onClick = { onTabClick("notifications") },
                icon = { Icon(imageVector = Icons.AutoMirrored.Default.ReceiptLong, contentDescription = "Notifications") },
                label = { Text("Inbox", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimarySaffron,
                    selectedTextColor = PrimarySaffron,
                    indicatorColor = PrimarySaffron.copy(alpha = 0.12f),
                    unselectedIconColor = TextMuted.copy(alpha = 0.6f),
                    unselectedTextColor = TextMuted.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("nav_notifications")
            )
            NavigationBarItem(
                selected = activeTab == "account",
                onClick = { onTabClick("account") },
                icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Account") },
                label = { Text("Account", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimarySaffron,
                    selectedTextColor = PrimarySaffron,
                    indicatorColor = PrimarySaffron.copy(alpha = 0.12f),
                    unselectedIconColor = TextMuted.copy(alpha = 0.6f),
                    unselectedTextColor = TextMuted.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("nav_account")
            )
        }
    }
}

@Composable
fun AdminBottomBar(
    activeTab: String,
    onTabClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        NavigationBar(
            containerColor = SurfaceContainerLowest,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, OutlineSaffronVariant, RoundedCornerShape(24.dp))
                .shadow(8.dp, RoundedCornerShape(24.dp))
                .testTag("admin_bottom_bar")
        ) {
            NavigationBarItem(
                selected = activeTab == "dashboard",
                onClick = { onTabClick("dashboard") },
                icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                label = { Text("Dashboard", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimarySaffron,
                    selectedTextColor = PrimarySaffron,
                    indicatorColor = PrimarySaffron.copy(alpha = 0.12f),
                    unselectedIconColor = TextMuted.copy(alpha = 0.6f),
                    unselectedTextColor = TextMuted.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("admin_nav_dashboard")
            )
            NavigationBarItem(
                selected = activeTab == "account",
                onClick = { onTabClick("account") },
                icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Account") },
                label = { Text("Account", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimarySaffron,
                    selectedTextColor = PrimarySaffron,
                    indicatorColor = PrimarySaffron.copy(alpha = 0.12f),
                    unselectedIconColor = TextMuted.copy(alpha = 0.6f),
                    unselectedTextColor = TextMuted.copy(alpha = 0.6f)
                ),
                modifier = Modifier.testTag("admin_nav_account")
            )
        }
    }
}

// ----------------------------------------------------
// 10. SUPER ADMIN DASHBOARD SCREEN
// ----------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminDashboardScreen(
    viewModel: MainViewModel,
    onLogout: () -> Unit
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("super_admin_dashboard_root"),
        topBar = {
            TopAppBar(
                title = { Text("Super Admin Console", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceContainerLowest
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                modifier = Modifier.size(96.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Web Access Only",
                        tint = PrimarySaffron,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Console Moved to Web",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "The Super Admin Cockpit has been successfully migrated to a desktop-class web interface. This ensures robust and spacious control over system telemetry, accounts, review logs, and cafeterias.",
                fontSize = 14.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceContainerLowest,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SECURE ACCESS ADVISORY",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = PrimarySaffron,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "To access the Super Admin Cockpit, open your desktop web browser and navigate to the Development App Portal URL.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(imageVector = Icons.Default.ExitToApp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exit and Logout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SuperAdminDashboardScreenOld(
    viewModel: MainViewModel,
    onLogout: () -> Unit
) {
    var activeTab by remember { mutableStateOf("analytics") } // "analytics" | "users" | "messes" | "feedback"

    // Collect VM States
    val users by viewModel.superAdminUsers.collectAsState()
    val downloads by viewModel.downloadsCount.collectAsState()
    val activeUsers by viewModel.activeUsersCount.collectAsState()
    val systemHealth by viewModel.systemHealth.collectAsState()
    val logs by viewModel.systemLogs.collectAsState()
    val messes by viewModel.superAdminMesses.collectAsState(initial = emptyList())
    val feedbacks by viewModel.superAdminFeedback.collectAsState(initial = emptyList())

    // Dialog Dialog States
    var showAddUserDialog by remember { mutableStateOf(false) }
    var showAddMessDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("super_admin_dashboard_root"),
        topBar = {
            Surface(
                color = SurfaceContainerLowest,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Super Admin Workspace",
                                tint = PrimarySaffron,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Super Admin Cockpit",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = OnBackgroundDark
                                )
                            )
                        }
                        Text(
                            text = "Global Administration & System Metrics",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }

                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("super_admin_logout_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Log Out",
                            tint = TertiaryCrimson
                        )
                    }
                }
            }
        },
        containerColor = BackgroundCream
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Adaptive design: Sidebar on wide screen heights/widths, or top tabs.
            // Let's implement a clean left Sidebar Navigation row for tablet-desktop vibe
            // combined with flexible scroll panels!
            Column(
                modifier = Modifier
                    .width(80.dp)
                    .fillMaxHeight()
                    .background(SurfaceContainerLowest)
                    .border(BorderStroke(1.dp, OutlineSaffronVariant))
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Top)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Analytics Nav Icon
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeTab = "analytics" }
                        .padding(vertical = 8.dp)
                        .testTag("sa_tab_analytics")
                ) {
                    Icon(
                        imageVector = Icons.Default.Dashboard,
                        contentDescription = "Analytics",
                        tint = if (activeTab == "analytics") PrimarySaffron else TextMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Metrics",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "analytics") PrimarySaffron else TextMuted.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    )
                }

                // Users Nav Icon
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeTab = "users" }
                        .padding(vertical = 8.dp)
                        .testTag("sa_tab_users")
                ) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = "Users Directory",
                        tint = if (activeTab == "users") PrimarySaffron else TextMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Users",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "users") PrimarySaffron else TextMuted.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    )
                }

                // Messes Nav Icon
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeTab = "messes" }
                        .padding(vertical = 8.dp)
                        .testTag("sa_tab_messes")
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "Messes",
                        tint = if (activeTab == "messes") PrimarySaffron else TextMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Messes",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "messes") PrimarySaffron else TextMuted.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    )
                }

                // Feedback Nav Icon
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { activeTab = "feedback" }
                        .padding(vertical = 8.dp)
                        .testTag("sa_tab_feedback")
                ) {
                    Icon(
                        imageVector = Icons.Default.RateReview,
                        contentDescription = "Feedbacks",
                        tint = if (activeTab == "feedback") PrimarySaffron else TextMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Reviews",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "feedback") PrimarySaffron else TextMuted.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    )
                }
            }

            // Main Web-styled dashboard content container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp)
            ) {
                when (activeTab) {
                    "analytics" -> SuperAdminAnalyticsView(
                        downloads = downloads,
                        activeUsers = activeUsers,
                        messesCount = messes.size,
                        systemHealth = systemHealth,
                        logs = logs,
                        onIncrementDownloads = { viewModel.incrementDownloads() },
                        onCycleHealth = {
                            val nextHealth = when (systemHealth) {
                                "optimal" -> "maintenance"
                                "maintenance" -> "critical"
                                else -> "optimal"
                            }
                            viewModel.updateSystemHealth(nextHealth)
                        }
                    )
                    "users" -> SuperAdminUsersView(
                        usersList = users,
                        onAddUserClick = { showAddUserDialog = true },
                        onToggleStatus = { viewModel.toggleUserStatus(it) },
                        onDeleteUser = { viewModel.deleteUserRecord(it) }
                    )
                    "messes" -> SuperAdminMessesView(
                        messesList = messes,
                        onRegisterNewMessClick = { showAddMessDialog = true },
                        onUpdateMess = { viewModel.updateMessDetailsBySuperAdmin(it) }
                    )
                    "feedback" -> SuperAdminFeedbackView(
                        feedbacks = feedbacks
                    )
                }
            }
        }
    }

    // Add User Dialog
    if (showAddUserDialog) {
        var addName by remember { mutableStateOf("") }
        var addPhone by remember { mutableStateOf("") }
        var addEmail by remember { mutableStateOf("") }
        var addRole by remember { mutableStateOf("student") } // "student" | "owner"
        var addHostel by remember { mutableStateOf("Ramanujan Hostel") }
        var addDiet by remember { mutableStateOf("any") }
        var addError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddUserDialog = false },
            title = { Text("Register New Account", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = addName,
                        onValueChange = { addName = it; addError = false },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("sa_add_user_name"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant
                        )
                    )

                    OutlinedTextField(
                        value = addPhone,
                        onValueChange = { addPhone = it; addError = false },
                        label = { Text("Phone Number") },
                        placeholder = { Text("+91 XXXXX XXXXX") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("sa_add_user_phone"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant
                        )
                    )

                    OutlinedTextField(
                        value = addEmail,
                        onValueChange = { addEmail = it; addError = false },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("sa_add_user_email"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant
                        )
                    )

                    // Role Select
                    Text("Account Role", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = addRole == "student",
                            onClick = { addRole = "student" },
                            label = { Text("Student") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimarySaffron.copy(alpha = 0.12f),
                                selectedLabelColor = PrimarySaffron
                            )
                        )
                        FilterChip(
                            selected = addRole == "owner",
                            onClick = { addRole = "owner" },
                            label = { Text("Mess Owner") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimarySaffron.copy(alpha = 0.12f),
                                selectedLabelColor = PrimarySaffron
                            )
                        )
                    }

                    if (addRole == "student") {
                        OutlinedTextField(
                            value = addHostel,
                            onValueChange = { addHostel = it },
                            label = { Text("Hostel Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimarySaffron,
                                unfocusedBorderColor = OutlineSaffronVariant
                            )
                        )

                        Text("Dietary Preference", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("any", "veg", "non-veg").forEach { diet ->
                                FilterChip(
                                    selected = addDiet == diet,
                                    onClick = { addDiet = diet },
                                    label = { Text(diet.uppercase()) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrimarySaffron.copy(alpha = 0.12f),
                                        selectedLabelColor = PrimarySaffron
                                    )
                                )
                            }
                        }
                    }

                    if (addError) {
                        Text("Name & Phone cannot be empty!", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (addName.isBlank() || addPhone.isBlank()) {
                            addError = true
                        } else {
                            viewModel.addSuperAdminUser(
                                MainViewModel.UserRecord(
                                    phoneNumber = addPhone,
                                    role = addRole,
                                    userName = addName,
                                    userEmail = addEmail,
                                    dietaryPreference = if (addRole == "student") addDiet else "any",
                                    hostelName = if (addRole == "student") addHostel else "",
                                    status = "active"
                                )
                            )
                            showAddUserDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron)
                ) {
                    Text("Register Account", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddUserDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Add Mess Dialog
    if (showAddMessDialog) {
        var messName by remember { mutableStateOf("") }
        var messDesc by remember { mutableStateOf("") }
        var messAddress by remember { mutableStateOf("") }
        var messContact by remember { mutableStateOf("") }
        var messPriceStr by remember { mutableStateOf("3000") }
        var messOwner by remember { mutableStateOf("") }
        var messCuisine by remember { mutableStateOf("Veg, North Indian") }
        var messError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddMessDialog = false },
            title = { Text("Register New Campus Mess", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = messName,
                        onValueChange = { messName = it; messError = false },
                        label = { Text("Mess Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("sa_add_mess_name"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant
                        )
                    )

                    OutlinedTextField(
                        value = messDesc,
                        onValueChange = { messDesc = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant
                        )
                    )

                    OutlinedTextField(
                        value = messAddress,
                        onValueChange = { messAddress = it },
                        label = { Text("Physical Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant
                        )
                    )

                    OutlinedTextField(
                        value = messContact,
                        onValueChange = { messContact = it },
                        label = { Text("Contact Hotline") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant
                        )
                    )

                    OutlinedTextField(
                        value = messOwner,
                        onValueChange = { messOwner = it; messError = false },
                        label = { Text("Owner ID / Phone") },
                        placeholder = { Text("owner_annapurna") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = OutlineSaffronVariant
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = messPriceStr,
                            onValueChange = { messPriceStr = it },
                            label = { Text("Monthly Price (₹)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimarySaffron,
                                unfocusedBorderColor = OutlineSaffronVariant
                            )
                        )
                        OutlinedTextField(
                            value = messCuisine,
                            onValueChange = { messCuisine = it },
                            label = { Text("Cuisine Tags") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimarySaffron,
                                unfocusedBorderColor = OutlineSaffronVariant
                            )
                        )
                    }

                    if (messError) {
                        Text("Name, Owner ID & Price cannot be empty!", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = messPriceStr.toIntOrNull() ?: 3000
                        if (messName.isBlank() || messOwner.isBlank()) {
                            messError = true
                        } else {
                            val newId = messName.lowercase().replace(" ", "_")
                            viewModel.addMessBySuperAdmin(
                                Mess(
                                    messId = newId,
                                    ownerId = messOwner,
                                    name = messName,
                                    description = messDesc,
                                    address = messAddress,
                                    lat = 28.6139,
                                    lng = 77.2090,
                                    contactNumber = messContact,
                                    cuisineTags = messCuisine,
                                    coverImageUrl = "https://lh3.googleusercontent.com/aida-public/AB6AXuCphGZ7AGQobpBcKDXYXUTBsg6-2weeqq_3_qzs8czSH3w33e7ZAC6tZFETpnzfABY9RxNzB0VEFkCmQOhCKsrPa8tToCWSq4RihgiQp39j7FFdaBQELekYxdblN6W7eY7Z3hdmTyuOjOuonn_gsn5xOqZwYsQhF-vuDOSR22Yht2HLLDppSZ5GhrpBXgg_NL13b2qB24hXuLk-C8p3ilbZcZf8pl0HzQL7huZA7ystZXKkde5pIexMMiHh94wCJzOjZ-ERSIT1p5A",
                                    galleryImageUrls = "",
                                    status = "open",
                                    avgRating = 4.0,
                                    followerCount = 0,
                                    monthlyPrice = price
                                )
                            )
                            showAddMessDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron)
                ) {
                    Text("Register Mess", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddMessDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// ----------------------------------------------------
// SUB-VIEWS FOR SUPER ADMIN DASHBOARD
// ----------------------------------------------------

@Composable
fun SuperAdminAnalyticsView(
    downloads: Int,
    activeUsers: Int,
    messesCount: Int,
    systemHealth: String,
    logs: List<String>,
    onIncrementDownloads: () -> Unit,
    onCycleHealth: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "System Metrics Overview",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
        )

        // Analytics Row (4 Cards)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // installations
            Card(
                modifier = Modifier
                    .weight(1f)
                    .testTag("metric_downloads"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, OutlineSaffronVariant),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("App Downloads", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = downloads.toString(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = PrimarySaffron
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrimarySaffron.copy(alpha = 0.08f))
                            .clickable { onIncrementDownloads() }
                            .padding(vertical = 6.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Simulate",
                            tint = PrimarySaffron,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Simulate (+30)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PrimarySaffron
                            )
                        )
                    }
                }
            }

            // active sessions
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, OutlineSaffronVariant),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Active Users", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeUsers.toString(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = SecondaryGreen
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Connected Sockets: OK", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                }
            }

            // total messes
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, OutlineSaffronVariant),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Mapped Messes", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = messesCount.toString(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = OnBackgroundDark
                        )
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Live Room Cache", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                }
            }

            // health check status
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, OutlineSaffronVariant),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("System Health", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
                    Spacer(modifier = Modifier.height(4.dp))

                    val (healthColor, label) = when (systemHealth) {
                        "optimal" -> Pair(SecondaryGreen, "OPTIMAL")
                        "maintenance" -> Pair(PrimarySaffron, "MAINTENANCE")
                        else -> Pair(TertiaryCrimson, "CRITICAL")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(healthColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = healthColor
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(healthColor.copy(alpha = 0.08f))
                            .clickable { onCycleHealth() }
                            .padding(vertical = 6.dp, horizontal = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Cycle status",
                            tint = healthColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Toggle Mode",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = healthColor
                            )
                        )
                    }
                }
            }
        }

        // Custom Bezier Trend Line Chart (Canvas-based)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, OutlineSaffronVariant),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Weekly Installation Velocity (Simulated Logs)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                )
                Text(
                    text = "Growth rate and peak connection hours",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Canvas Area Drawing
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                ) {
                    val width = size.width
                    val height = size.height

                    // Drawing grid lines
                    val gridLines = 4
                    for (i in 0..gridLines) {
                        val y = (height / gridLines) * i
                        drawLine(
                            color = OutlineSaffronVariant.copy(alpha = 0.5f),
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1f
                        )
                    }

                    // Bezier values
                    val points = listOf(
                        Offset(0f, height * 0.8f),
                        Offset(width * 0.15f, height * 0.72f),
                        Offset(width * 0.33f, height * 0.45f),
                        Offset(width * 0.5f, height * 0.62f),
                        Offset(width * 0.66f, height * 0.25f),
                        Offset(width * 0.83f, height * 0.35f),
                        Offset(width, height * 0.12f)
                    )

                    // Draw Gradient below trend line
                    val fillPath = Path().apply {
                        moveTo(points[0].x, height)
                        lineTo(points[0].x, points[0].y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val control1 = Offset(prev.x + (curr.x - prev.x) / 2, prev.y)
                            val control2 = Offset(prev.x + (curr.x - prev.x) / 2, curr.y)
                            cubicTo(control1.x, control1.y, control2.x, control2.y, curr.x, curr.y)
                        }
                        lineTo(width, height)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(PrimarySaffron.copy(alpha = 0.24f), Color.Transparent)
                        )
                    )

                    // Draw actual stroke trend line
                    val strokePath = Path().apply {
                        moveTo(points[0].x, points[0].y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val control1 = Offset(prev.x + (curr.x - prev.x) / 2, prev.y)
                            val control2 = Offset(prev.x + (curr.x - prev.x) / 2, curr.y)
                            cubicTo(control1.x, control1.y, control2.x, control2.y, curr.x, curr.y)
                        }
                    }

                    drawPath(
                        path = strokePath,
                        color = PrimarySaffron,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 6f,
                            cap = StrokeCap.Round
                        )
                    )

                    // Draw circles on peak points
                    points.forEachIndexed { idx, pt ->
                        if (idx == 4 || idx == 6) {
                            drawCircle(
                                color = PrimarySaffron,
                                radius = 10f,
                                center = pt
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 5f,
                                center = pt
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Days Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextMuted.copy(alpha = 0.7f)
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Live Event Logs
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, OutlineSaffronVariant),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = "Terminal",
                        tint = OnBackgroundDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Realtime System Logs",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(OnBackgroundDark)
                        .padding(12.dp)
                ) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(logs) { log ->
                            Text(
                                text = log,
                                color = Color(0xFFE2E2E2),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuperAdminUsersView(
    usersList: List<MainViewModel.UserRecord>,
    onAddUserClick: () -> Unit,
    onToggleStatus: (String) -> Unit,
    onDeleteUser: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterRole by remember { mutableStateOf("all") } // "all" | "student" | "owner"

    // Filtered users
    val filteredUsers = usersList.filter {
        val matchesSearch = it.userName.contains(searchQuery, ignoreCase = true) ||
                it.phoneNumber.contains(searchQuery)
        val matchesRole = when (selectedFilterRole) {
            "all" -> true
            else -> it.role == selectedFilterRole
        }
        matchesSearch && matchesRole
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Global Accounts Directory",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                )
                Text(
                    text = "Search, filter, lock or purge accounts on the network.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }

            Button(
                onClick = onAddUserClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("sa_register_user_btn")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add User", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add User", color = Color.White, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
            }
        }

        // Search and filter row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by name or mobile...", style = MaterialTheme.typography.bodyMedium) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("sa_user_search_field"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimarySaffron,
                    unfocusedBorderColor = OutlineSaffronVariant
                )
            )

            // Role chips
            listOf("all" to "All", "student" to "Students", "owner" to "Owners").forEach { (role, label) ->
                FilterChip(
                    selected = selectedFilterRole == role,
                    onClick = { selectedFilterRole = role },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimarySaffron.copy(alpha = 0.12f),
                        selectedLabelColor = PrimarySaffron
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(40.dp)
                )
            }
        }

        // User accounts table/cards list
        if (filteredUsers.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Group,
                        contentDescription = "No records",
                        tint = TextMuted.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No accounts found matching search criteria.", color = TextMuted)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredUsers) { user ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, OutlineSaffronVariant),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (user.role == "student") PrimarySaffron.copy(alpha = 0.1f) else Color(0xFFF9E8E8)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = user.userName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (user.role == "student") PrimarySaffron else TertiaryCrimson
                                        )
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = user.userName,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = if (user.role == "student") SecondaryGreenContainer else TertiaryCrimsonContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = user.role.uppercase(),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (user.role == "student") SecondaryGreen else TertiaryCrimson
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${user.phoneNumber} • ${user.userEmail}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                    )
                                    if (user.role == "student") {
                                        Text(
                                            text = "Hostel: ${user.hostelName} • Diet: ${user.dietaryPreference.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted.copy(alpha = 0.8f))
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Status indicator
                                Surface(
                                    color = if (user.status == "active") SecondaryGreenContainer else TertiaryCrimsonContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = user.status.uppercase(),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (user.status == "active") SecondaryGreen else TertiaryCrimson
                                        )
                                    )
                                }

                                // Block Button
                                IconButton(
                                    onClick = { onToggleStatus(user.phoneNumber) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (user.status == "active") Icons.Default.Block else Icons.Default.CheckCircle,
                                        contentDescription = "Lock status",
                                        tint = if (user.status == "active") TertiaryCrimson else SecondaryGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Delete Button
                                IconButton(
                                    onClick = { onDeleteUser(user.phoneNumber) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Purge Account",
                                        tint = TextMuted.copy(alpha = 0.4f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuperAdminMessesView(
    messesList: List<Mess>,
    onRegisterNewMessClick: () -> Unit,
    onUpdateMess: (Mess) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Mapped Canteen Locations",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                )
                Text(
                    text = "Edit monthly pricing, override service statuses, and register messes.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }

            Button(
                onClick = onRegisterNewMessClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("sa_register_mess_btn")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Canteen", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Register Mess", color = Color.White, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
            }
        }

        if (messesList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No mess canteens found in database.", color = TextMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messesList) { mess ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OutlineSaffronVariant),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = mess.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                                    )
                                    Text(
                                        text = "Address: ${mess.address} • Contact: ${mess.contactNumber}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                    )
                                    Text(
                                        text = "Owner ID: ${mess.ownerId} • Cuisine: ${mess.cuisineTags}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted.copy(alpha = 0.8f))
                                    )
                                }

                                // Status pill selector
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("open", "closed", "unavail").forEach { st ->
                                        val isSel = mess.status == st
                                        val chipColor = when (st) {
                                            "open" -> SecondaryGreen
                                            "closed" -> PrimarySaffron
                                            else -> TertiaryCrimson
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSel) chipColor else chipColor.copy(alpha = 0.08f))
                                                .clickable { onUpdateMess(mess.copy(status = st)) }
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = st.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Black,
                                                    color = if (isSel) Color.White else chipColor,
                                                    fontSize = 8.sp
                                                )
                                            )
                                        }
                                    }
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 10.dp), color = OutlineSaffronVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Rating",
                                        tint = Color(0xFFFFB300),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${mess.avgRating} Avg Rating • ${mess.followerCount} Followers",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                                    )
                                }

                                // Monthly price quick adjustment
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Price: ₹${mess.monthlyPrice}/mo",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = PrimarySaffron)
                                    )

                                    // decrement button
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(OutlineSaffronVariant)
                                            .clickable {
                                                if (mess.monthlyPrice > 500) {
                                                    onUpdateMess(mess.copy(monthlyPrice = mess.monthlyPrice - 100))
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("-", fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                                    }

                                    // increment button
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(OutlineSaffronVariant)
                                            .clickable {
                                                onUpdateMess(mess.copy(monthlyPrice = mess.monthlyPrice + 100))
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("+", fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuperAdminFeedbackView(
    feedbacks: List<Feedback>
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = "Student Reviews Moderation Panel",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
            )
            Text(
                text = "View live comments, star ratings, and review system performance.",
                style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
            )
        }

        if (feedbacks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("No feedback records submitted yet.", color = TextMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(feedbacks) { fb ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, OutlineSaffronVariant),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainerLowest)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(PrimarySaffron.copy(alpha = 0.08f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = fb.studentName.take(1).uppercase(),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = PrimarySaffron)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = fb.studentName,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = OnBackgroundDark)
                                        )
                                        Text(
                                            text = "On Mess: ${fb.messId.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp)
                                        )
                                    }
                                }

                                // Stars
                                Row {
                                    for (i in 1..5) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Star",
                                            tint = if (i <= fb.rating) Color(0xFFFFB300) else TextMuted.copy(alpha = 0.15f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "\"${fb.comment}\"",
                                style = MaterialTheme.typography.bodyMedium.copy(color = OnBackgroundDark)
                            )
                        }
                    }
                }
            }
        }
    }
}
