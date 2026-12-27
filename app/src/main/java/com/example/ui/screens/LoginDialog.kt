package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CloudAuthState
import com.example.data.UserRole
import com.example.data.UserSession
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalAdhyayanTokens

@Composable
fun LoginDialog(
    userSession: UserSession,
    cloudAuth: CloudAuthState,
    isGoogleSigningIn: Boolean,
    googleAuthError: String?,
    isHindi: Boolean,
    errorMessage: String?,
    onGoogleSignIn: () -> Unit,
    onGoogleSignOut: () -> Unit,
    onDismiss: () -> Unit,
    onClearError: () -> Unit,
    onStudentLogin: (name: String, studentClass: Int, studentId: String) -> Unit,
    onAdminLogin: (password: String) -> Unit,
    onOpenAdminPanel: () -> Unit,
    onLogout: () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Student, 1 = Admin

    var studentName by remember { mutableStateOf("") }
    var studentClass by remember { mutableIntStateOf(12) }
    var studentId by remember { mutableStateOf("") }

    var adminPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            GlassCard(
                strong = true,
                accentBorder = if (userSession.role == UserRole.ADMIN || selectedTab == 1) {
                    tokens.warmGlow
                } else {
                    tokens.primaryGlow
                },
                cornerRadius = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(tokens.primaryGlow, tokens.secondaryGlow)
                                        )
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (userSession.role == UserRole.ADMIN || selectedTab == 1) {
                                        Icons.Rounded.AdminPanelSettings
                                    } else {
                                        Icons.Rounded.AccountCircle
                                    },
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = when {
                                        userSession.role == UserRole.ADMIN -> if (isHindi) "एडमिन अकाउंट" else "Admin Account"
                                        userSession.role == UserRole.STUDENT -> if (isHindi) "छात्र प्रोफ़ाइल" else "Student Profile"
                                        isHindi -> "लॉगिन केंद्र"
                                        else -> "Account Login"
                                    },
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = tokens.textPrimary,
                                )
                                Text(
                                    text = if (isHindi) "CBSE HUB 11th 12th ONLY • उपयोगकर्ता एवं एडमिन" else "CBSE HUB 11th 12th ONLY • Student & Admin",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.textSecondary,
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("login_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isHindi) "बंद करें" else "Close",
                                tint = tokens.textSecondary,
                            )
                        }
                    }

                    // Cloud Sync Google Account Section (shared for live updates & Admin publishing)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (cloudAuth.isSignedIn) tokens.correct.copy(alpha = 0.12f) else tokens.secondaryGlow.copy(alpha = 0.12f),
                        border = BorderStroke(
                            1.dp,
                            if (cloudAuth.isSignedIn) tokens.correct.copy(alpha = 0.4f) else tokens.secondaryGlow.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (cloudAuth.isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                                    contentDescription = null,
                                    tint = if (cloudAuth.isSignedIn) tokens.correct else tokens.secondaryGlow,
                                    modifier = Modifier.size(18.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            cloudAuth.isVerifiedAdmin && isHindi -> "Google Admin क्लाउड सक्रिय"
                                            cloudAuth.isVerifiedAdmin -> "Verified Admin Cloud Active"
                                            cloudAuth.isSignedIn && isHindi -> "Google क्लाउड सिंक सक्रिय"
                                            cloudAuth.isSignedIn -> "Google Cloud Sync Active"
                                            isHindi -> "लाइव नोट्स के लिए Google साइन-इन"
                                            else -> "Google Sign-In for Live Sync"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (cloudAuth.isSignedIn) tokens.correct else tokens.textPrimary,
                                    )
                                    Text(
                                        text = if (cloudAuth.isSignedIn) {
                                            cloudAuth.email.ifBlank { cloudAuth.displayName }
                                        } else {
                                            if (isHindi) "नए नोट्स व नोटिस डाउनलोड होकर ऑफ़लाइन भी सेव रहते हैं" else "New notes & notices sync and cache offline"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.textSecondary,
                                    )
                                }
                            }

                            if (!googleAuthError.isNullOrBlank()) {
                                Text(
                                    text = googleAuthError,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.wrong,
                                )
                            }

                            if (cloudAuth.isSignedIn) {
                                OutlinedButton(
                                    onClick = onGoogleSignOut,
                                    border = BorderStroke(1.dp, tokens.glassBorder),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("google_sign_out_button"),
                                ) {
                                    Text(
                                        text = if (isHindi) "Google अकाउंट बदलें / साइन-आउट" else "Switch / Sign out Google",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = tokens.textPrimary,
                                    )
                                }
                            } else {
                                Button(
                                    onClick = onGoogleSignIn,
                                    enabled = !isGoogleSigningIn,
                                    colors = ButtonDefaults.buttonColors(containerColor = tokens.secondaryGlow),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("dialog_google_sign_in_button"),
                                ) {
                                    if (isGoogleSigningIn) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Text(
                                            text = if (isHindi) "Google से साइन-इन करें" else "Sign in with Google",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (userSession.role != UserRole.GUEST) {
                        // Logged-in profile card
                        val isAdmin = userSession.role == UserRole.ADMIN
                        val badgeColor = if (isAdmin) tokens.warmGlow else tokens.primaryGlow
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = badgeColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = if (isAdmin) {
                                        if (isHindi) "एडमिन एक्सेस सक्रिय" else "Admin Access Active"
                                    } else {
                                        if (isHindi) "लॉगिन सफल • छात्र" else "Logged In • Student"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = badgeColor,
                                )
                                Text(
                                    text = userSession.name.ifBlank { if (isAdmin) "Admin" else "Student" },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = tokens.textPrimary,
                                )
                                if (!isAdmin) {
                                    Text(
                                        text = buildString {
                                            append(if (isHindi) "कक्षा ${userSession.studentClass}" else "Class ${userSession.studentClass}")
                                            if (userSession.studentId.isNotBlank()) {
                                                append(" • ${userSession.studentId}")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary,
                                    )
                                } else {
                                    Text(
                                        text = if (isHindi) {
                                            "आप नए अध्याय, नोट्स, प्रश्न, MCQ क्विज़ और सूचनाएँ जोड़ सकते हैं।"
                                        } else {
                                            "You can add new chapters, notes, questions, MCQs & notices."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = tokens.textSecondary,
                                    )
                                }
                            }
                        }

                        if (isAdmin) {
                            Button(
                                onClick = onOpenAdminPanel,
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.warmGlow),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("open_admin_panel_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DashboardCustomize,
                                    contentDescription = null,
                                    tint = Color.Black,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isHindi) "एडमिन पैनल खोलें (नई चीज़ें जोड़ें)" else "Open Admin Panel (Add Content)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black,
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onLogout,
                            border = BorderStroke(1.dp, tokens.wrong.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("logout_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = tokens.wrong,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "लॉगआउट / अकाउंट बदलें" else "Logout / Switch Account",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = tokens.wrong,
                            )
                        }
                    } else {
                        // Role selector tabs: Student vs Admin
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = tokens.surface.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, tokens.glassBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                val tabItems = listOf(
                                    Triple(0, Icons.Rounded.Person, if (isHindi) "छात्र लॉगिन" else "Student Login"),
                                    Triple(1, Icons.Rounded.AdminPanelSettings, if (isHindi) "एडमिन लॉगिन" else "Admin Login"),
                                )
                                tabItems.forEach { (idx, icon, label) ->
                                    val active = selectedTab == idx
                                    val activeBg = if (idx == 1) tokens.warmGlow else tokens.primaryGlow
                                    val activeText = if (idx == 1) Color.Black else Color.White
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) activeBg else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                selectedTab = idx
                                                onClearError()
                                            }
                                            .testTag(if (idx == 0) "login_tab_student" else "login_tab_admin"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = if (active) activeText else tokens.textSecondary,
                                                modifier = Modifier.size(17.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (active) activeText else tokens.textSecondary,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedTab == 0) {
                            // Student Login Form
                            val fieldColors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = tokens.primaryGlow,
                                unfocusedBorderColor = tokens.glassBorder,
                                focusedContainerColor = tokens.surface.copy(alpha = 0.55f),
                                unfocusedContainerColor = tokens.surface.copy(alpha = 0.35f),
                                focusedTextColor = tokens.textPrimary,
                                unfocusedTextColor = tokens.textPrimary,
                            )

                            OutlinedTextField(
                                value = studentName,
                                onValueChange = {
                                    studentName = it
                                    onClearError()
                                },
                                label = {
                                    Text(if (isHindi) "आपका नाम *" else "Your Name *")
                                },
                                placeholder = {
                                    Text(if (isHindi) "जैसे: अलतमश अंसारी" else "e.g. Altamash Ansari")
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = tokens.primaryGlow)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("student_name_input"),
                            )

                            Text(
                                text = if (isHindi) "अपनी कक्षा चुनें:" else "Select Your Class:",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.textSecondary,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                listOf(11, 12).forEach { cls ->
                                    val selected = studentClass == cls
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) tokens.primaryGlow.copy(alpha = 0.22f) else tokens.glassCard,
                                        border = BorderStroke(
                                            1.2.dp,
                                            if (selected) tokens.primaryGlow else tokens.glassBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { studentClass = cls },
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.School,
                                                contentDescription = null,
                                                tint = if (selected) tokens.primaryGlow else tokens.textSecondary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (isHindi) "कक्षा $cls" else "Class $cls",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (selected) tokens.primaryGlow else tokens.textPrimary,
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = studentId,
                                onValueChange = { studentId = it },
                                label = {
                                    Text(if (isHindi) "रोल नं. / मोबाइल (वैकल्पिक)" else "Roll No. / Phone (Optional)")
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = tokens.textSecondary)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = { onStudentLogin(studentName, studentClass, studentId) }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("student_id_input"),
                            )

                            if (!errorMessage.isNullOrBlank()) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = tokens.wrong,
                                )
                            }

                            Button(
                                onClick = { onStudentLogin(studentName, studentClass, studentId) },
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.primaryGlow),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("student_login_submit_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Login,
                                    contentDescription = null,
                                    tint = Color.White,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isHindi) "छात्र लॉगिन करें" else "Login as Student",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                )
                            }
                        } else {
                            // Admin Login Form (Passcode protected)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = tokens.warmGlow.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, tokens.warmGlow.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (isHindi) {
                                        "एडमिन लॉगिन से आप ऐप में नए अध्याय, नोट्स, महत्वपूर्ण प्रश्न, MCQ क्विज़ और सूचनाएँ जोड़ सकते हैं।"
                                    } else {
                                        "Admin access lets you add new chapters, study notes, important questions, MCQs, and notices."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textPrimary,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }

                            OutlinedTextField(
                                value = adminPassword,
                                onValueChange = {
                                    adminPassword = it
                                    onClearError()
                                },
                                label = {
                                    Text(if (isHindi) "एडमिन पासवर्ड दर्ज करें *" else "Enter Admin Password *")
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = tokens.warmGlow)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (showPassword) {
                                                if (isHindi) "पासवर्ड छिपाएँ" else "Hide password"
                                            } else {
                                                if (isHindi) "पासवर्ड दिखाएँ" else "Show password"
                                            },
                                            tint = tokens.textSecondary,
                                        )
                                    }
                                },
                                visualTransformation = if (showPassword) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = tokens.warmGlow,
                                    unfocusedBorderColor = tokens.glassBorder,
                                    focusedContainerColor = tokens.surface.copy(alpha = 0.55f),
                                    unfocusedContainerColor = tokens.surface.copy(alpha = 0.35f),
                                    focusedTextColor = tokens.textPrimary,
                                    unfocusedTextColor = tokens.textPrimary,
                                ),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { onAdminLogin(adminPassword) }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_password_input"),
                            )

                            if (!errorMessage.isNullOrBlank()) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = tokens.wrong,
                                    modifier = Modifier.testTag("admin_login_error"),
                                )
                            }

                            Button(
                                onClick = { onAdminLogin(adminPassword) },
                                colors = ButtonDefaults.buttonColors(containerColor = tokens.warmGlow),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("admin_login_submit_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color.Black,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isHindi) "एडमिन पैनल खोलें" else "Unlock Admin",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
