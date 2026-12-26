package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.SubjectType
import com.example.data.SubjectUiModel
import com.example.data.UserRole
import com.example.data.UserSession
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.EconomicsAccent
import com.example.ui.theme.GeographyAccent
import com.example.ui.theme.HindiAccent
import com.example.ui.theme.HistoryAccent
import com.example.ui.theme.LocalAdhyayanTokens
import com.example.ui.theme.PhysicalEdAccent
import com.example.ui.theme.PolSciAccent
import com.example.ui.theme.PsychologyAccent
import com.example.ui.theme.SociologyAccent

@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    val glowAlpha = if (tokens.isDark) 0.24f else 0.12f
    val secondaryAlpha = if (tokens.isDark) 0.22f else 0.08f
    val warmAlpha = if (tokens.isDark) 0.14f else 0.10f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
            .drawBehind {
                // Teal aurora glow top-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.primaryGlow.copy(alpha = glowAlpha), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.08f),
                        radius = size.maxDimension * 0.55f,
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                )
                // Royal violet glow top-right / mid
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.secondaryGlow.copy(alpha = secondaryAlpha), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.28f),
                        radius = size.maxDimension * 0.52f,
                    ),
                    radius = size.maxDimension * 0.52f,
                    center = Offset(size.width * 0.92f, size.height * 0.28f),
                )
                // Warm gold glow bottom-left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(tokens.warmGlow.copy(alpha = warmAlpha), Color.Transparent),
                        center = Offset(size.width * 0.22f, size.height * 0.90f),
                        radius = size.maxDimension * 0.48f,
                    ),
                    radius = size.maxDimension * 0.48f,
                    center = Offset(size.width * 0.22f, size.height * 0.90f),
                )
            }
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    strong: Boolean = false,
    accentBorder: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = LocalAdhyayanTokens.current
    val shape = RoundedCornerShape(cornerRadius)
    val bg = if (strong) tokens.glassCardStrong else tokens.glassCard
    val borderColor = accentBorder?.copy(alpha = 0.48f) ?: tokens.glassBorder

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = bg,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 0.dp,
            modifier = modifier,
        ) {
            Column(content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = bg,
            border = BorderStroke(1.dp, borderColor),
            tonalElevation = 0.dp,
            modifier = modifier,
        ) {
            Column(content = content)
        }
    }
}

@Composable
fun AdhyayanTopBar(
    title: String,
    subtitle: String? = null,
    isHindi: Boolean,
    themeMode: AppThemeMode,
    userSession: UserSession,
    showBack: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSelectTheme: (AppThemeMode) -> Unit,
    onOpenLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = LocalAdhyayanTokens.current
    var themeMenuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = tokens.surface.copy(alpha = if (tokens.isDark) 0.72f else 0.88f),
        border = BorderStroke(0.5.dp, tokens.glassBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showBack) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isHindi) "पीछे जाएँ" else "Go back",
                        tint = tokens.textPrimary,
                    )
                }
            } else {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(tokens.primaryGlow, tokens.secondaryGlow)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // EN / हिंदी toggle pill (48dp touch target)
            Surface(
                shape = RoundedCornerShape(50),
                color = tokens.primaryGlow.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, tokens.primaryGlow.copy(alpha = 0.55f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleLanguage)
                    .testTag("language_toggle_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = if (isHindi) "भाषा बदलें" else "Switch language",
                        tint = tokens.primaryGlow,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = if (isHindi) "हिंदी" else "EN",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = tokens.textPrimary,
                    )
                }
            }

            // 3-Theme Switcher menu
            Box {
                IconButton(
                    onClick = { themeMenuExpanded = true },
                    modifier = Modifier.testTag("theme_switcher_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = if (isHindi) "थीम बदलें" else "Switch theme",
                        tint = tokens.warmGlow,
                    )
                }
                DropdownMenu(
                    expanded = themeMenuExpanded,
                    onDismissRequest = { themeMenuExpanded = false },
                    modifier = Modifier.background(tokens.surface),
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        val icon = when (mode) {
                            AppThemeMode.AURORA_DARK -> Icons.Rounded.DarkMode
                            AppThemeMode.WARM_PAPER -> Icons.Rounded.WbSunny
                            AppThemeMode.OCEAN_SLATE -> Icons.Rounded.Water
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isHindi) mode.labelHi else mode.labelEn,
                                    color = tokens.textPrimary,
                                    fontWeight = if (mode == themeMode) FontWeight.Bold else FontWeight.Normal,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (mode == themeMode) tokens.primaryGlow else tokens.textSecondary,
                                )
                            },
                            trailingIcon = {
                                if (mode == themeMode) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = tokens.primaryGlow,
                                    )
                                }
                            },
                            onClick = {
                                onSelectTheme(mode)
                                themeMenuExpanded = false
                            },
                        )
                    }
                }
            }

            // Side Login / Account IconButton (48dp touch target)
            val isAdmin = userSession.role == UserRole.ADMIN
            val isStudent = userSession.role == UserRole.STUDENT
            val accountIcon = when (userSession.role) {
                UserRole.ADMIN -> Icons.Rounded.AdminPanelSettings
                UserRole.STUDENT -> Icons.Rounded.AccountCircle
                UserRole.GUEST -> Icons.Rounded.PersonOutline
            }
            val accountTint = when (userSession.role) {
                UserRole.ADMIN -> tokens.warmGlow
                UserRole.STUDENT -> tokens.primaryGlow
                UserRole.GUEST -> tokens.textPrimary
            }
            IconButton(
                onClick = onOpenLogin,
                modifier = Modifier.testTag("top_bar_login_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                when (userSession.role) {
                                    UserRole.ADMIN -> tokens.warmGlow.copy(alpha = 0.22f)
                                    UserRole.STUDENT -> tokens.primaryGlow.copy(alpha = 0.20f)
                                    UserRole.GUEST -> tokens.glassBorder.copy(alpha = 0.35f)
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = accountIcon,
                            contentDescription = when {
                                isAdmin && isHindi -> "एडमिन अकाउंट"
                                isAdmin -> "Admin account"
                                isStudent && isHindi -> "छात्र अकाउंट"
                                isStudent -> "Student account"
                                isHindi -> "लॉगिन करें"
                                else -> "Login"
                            },
                            tint = accountTint,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    if (isAdmin || isStudent) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (isAdmin) tokens.warmGlow else tokens.correct)
                        )
                    }
                }
            }
        }
    }
}

fun subjectAccentColor(subject: SubjectType): Color = when (subject) {
    SubjectType.HISTORY -> HistoryAccent
    SubjectType.HINDI -> HindiAccent
    SubjectType.PE -> PhysicalEdAccent
    SubjectType.POLSCI -> PolSciAccent
    SubjectType.SOCIOLOGY -> SociologyAccent
    SubjectType.PSYCHOLOGY -> PsychologyAccent
    SubjectType.GEOGRAPHY -> GeographyAccent
    SubjectType.ECONOMICS -> EconomicsAccent
}

fun subjectAccentColor(accentKey: String): Color = when (accentKey) {
    "history", "amber" -> HistoryAccent
    "hindi", "pink" -> HindiAccent
    "pe", "teal" -> PhysicalEdAccent
    "polsci", "violet" -> PolSciAccent
    "sociology", "cyan" -> SociologyAccent
    "psychology", "rose" -> PsychologyAccent
    "geography", "emerald" -> GeographyAccent
    "economics", "indigo" -> EconomicsAccent
    else -> PhysicalEdAccent
}

fun subjectAccentColor(subject: SubjectUiModel): Color =
    subject.builtInType?.let(::subjectAccentColor) ?: subjectAccentColor(subject.accentKey)

val subjectAccentSwatches: List<Triple<String, String, String>> = listOf(
    Triple("emerald", "हरा", "Emerald"),
    Triple("indigo", "नीला", "Indigo"),
    Triple("cyan", "आसमानी", "Cyan"),
    Triple("rose", "गुलाबी लाल", "Rose"),
    Triple("amber", "सुनहरा", "Amber"),
    Triple("pink", "मजेंटा", "Pink"),
    Triple("teal", "टीएल", "Teal"),
    Triple("violet", "बैंगनी", "Violet"),
)
