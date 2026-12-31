package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.APP_NAME
import com.example.data.APP_SUBTITLE
import com.example.data.AppLang
import com.example.data.L
import com.example.ui.components.BioGradientBackground
import com.example.ui.components.GlassCard
import com.example.ui.components.MandatoryCreditBanner
import com.example.ui.theme.LocalBioColors

@Composable
fun AuthGateScreen(
    lang: AppLang,
    darkTheme: Boolean,
    errorMessage: String?,
    onToggleLang: () -> Unit,
    onToggleTheme: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onContinueGuest: () -> Unit,
    onClearError: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_biobeans_hero_1798734275747) else null
    val previewIcon = if (LocalInspectionMode.current) painterResource(R.drawable.img_biobeans_icon_1798734274049) else null

    BioGradientBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top quick toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("auth_theme_btn")) {
                        Icon(
                            if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Theme",
                            tint = cs.secondary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = cs.primaryContainer,
                        onClick = onToggleLang,
                        modifier = Modifier.testTag("auth_lang_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Translate, contentDescription = "Language", tint = cs.onPrimaryContainer, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (lang == AppLang.BN) "বাংলা" else "EN",
                                style = MaterialTheme.typography.labelLarge,
                                color = cs.onPrimaryContainer
                            )
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Hero Card with seamless gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(24.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_biobeans_hero_1798734275747,
                        contentDescription = "BioBeans Universe",
                        placeholder = previewHero,
                        error = previewHero,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.CenterStart
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xB3041216),
                                        Color(0xD9041216),
                                        Color(0xFF041216)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = R.drawable.img_biobeans_icon_1798734274049,
                                contentDescription = "BioBeans Emblem",
                                placeholder = previewIcon,
                                error = previewIcon,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = APP_NAME,
                                    style = MaterialTheme.typography.displayLarge.copy(color = Color.White)
                                )
                                Text(
                                    text = APP_SUBTITLE,
                                    style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFF00E5A0))
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = L(
                                lang,
                                "নবম-দশম শ্রেণীর জীববিজ্ঞানের অফলাইন-ফার্স্ট 3D ল্যাব, বই, BeanAI টিউটর ও এক্সাম ওয়ার-রুম।",
                                "Offline-first 3D Biology lab, smart textbook, BeanAI tutor & exam war-room for Class 9–10."
                            ),
                            style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFE6FAF5))
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Mandatory Creator Credit prominently on Splash/Login screen
                MandatoryCreditBanner()

                Spacer(Modifier.height(16.dp))

                // Auth Glass Card
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = cs.primary
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0; onClearError() },
                            text = { Text(L(lang, "লগইন (Sign In)", "Sign In"), fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("tab_signin")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1; onClearError() },
                            text = { Text(L(lang, "নতুন অ্যাকাউন্ট", "Sign Up"), fontWeight = FontWeight.Bold) },
                            modifier = Modifier.testTag("tab_signup")
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    AnimatedVisibility(visible = selectedTab == 1) {
                        Column {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text(L(lang, "তোমার নাম", "Full Name")) },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("auth_name_input")
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; onClearError() },
                        label = { Text(L(lang, "ইমেইল ঠিকানা", "Email Address")) },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; onClearError() },
                        label = { Text(L(lang, "পাসওয়ার্ড", "Password")) },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extras.crimson.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, extras.crimson.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                color = extras.crimson,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (selectedTab == 0) onSignIn(email, password)
                            else onSignUp(name, email, password)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = cs.primary)
                    ) {
                        Icon(Icons.Filled.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (selectedTab == 0) L(lang, "ড্যাশবোর্ডে প্রবেশ করো", "Enter BioBeans")
                            else L(lang, "অ্যাকাউন্ট তৈরি করো", "Create Account"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = onContinueGuest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("continue_guest_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, cs.secondary.copy(alpha = 0.7f))
                    ) {
                        Icon(Icons.Filled.Science, contentDescription = null, tint = cs.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = L(lang, "অতিথি হিসেবে চালিয়ে যাও (Guest)", "Continue as Guest"),
                            color = cs.secondary,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = L(
                            lang,
                            "গেস্ট মোডে লোকাল প্রোফাইল আইডি তৈরি হবে এবং সব প্রোগ্রেস অফলাইনে সেভ থাকবে। পরে এক ক্লিকে ফুল অ্যাকাউন্টে আপগ্রেড করা যাবে।",
                            "Guest mode creates a local profile ID saving everything offline. Upgrade to a full account in one tap anytime."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Bolt, contentDescription = null, tint = extras.amber, modifier = Modifier.size(16.dp))
                    Text(
                        text = L(lang, "অফলাইন-ফার্স্ট • ১৪টি অধ্যায় • ৫৬+ MCQ • ৯টি 3D মডেল", "Offline-First • 14 Chapters • 56+ MCQs • 9 3D Models"),
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
