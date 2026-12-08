package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurriculumRepository
import com.example.model.UserState
import com.example.ui.components.ChunkyButton
import com.example.ui.components.ChunkyOptionButton
import com.example.ui.components.HooshinaCard
import com.example.ui.components.HooshinaProgressBar
import com.example.ui.components.NeuralNetworkBackground
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBlueButtonBrush
import com.example.ui.theme.DarkRoyalBlue
import com.example.ui.theme.DarkRoyalBlueDeep
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.LocalHooshinaColors
import com.example.ui.theme.RobotCyanGlow
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.XpGold
import com.example.ui.theme.XpGoldDark
import com.example.util.formatJoinDatePersian
import com.example.util.offsetDateKey
import com.example.util.persianShortWeekday
import com.example.util.toPersianDigits

@Composable
fun ProfileScreen(
    userState: UserState,
    level: Int,
    xpRange: Pair<Int, Int>,
    achievementProgress: (String) -> Int,
    onUpdateProfile: (name: String, avatar: String) -> Unit,
    onOpenGlossary: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val (lvlStart, lvlEnd) = xpRange
    val lvlProgress = ((userState.totalXp - lvlStart).toFloat() / (lvlEnd - lvlStart).coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                // Header Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "پروفایل و دستاوردها",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row {
                        IconButton(
                            onClick = onOpenGlossary,
                            modifier = Modifier.testTag("profile_glossary_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = "واژه‌نامه", tint = LocalHooshinaColors.current.primary)
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("profile_settings_button"),
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = "تنظیمات", tint = LocalHooshinaColors.current.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // User Card
                HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(LocalHooshinaColors.current.primarySoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = userState.profile.avatarEmoji, fontSize = 34.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userState.profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "عضویت از ${formatJoinDatePersian(userState.profile.joinDateEpochMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalHooshinaColors.current.mutedText,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "سطح ${toPersianDigits(level)} • لیگ ${userState.league.tier}",
                                style = MaterialTheme.typography.labelLarge,
                                color = LocalHooshinaColors.current.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "ویرایش پروفایل")
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HooshinaProgressBar(progress = lvlProgress, fillColor = DarkRoyalBlue, height = 10.dp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${toPersianDigits(userState.totalXp)} / ${toPersianDigits(lvlEnd)} XP تا سطح ${toPersianDigits(level + 1)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalHooshinaColors.current.mutedText,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Navigation to Glossary & Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ChunkyButton(
                        onClick = onOpenGlossary,
                        brush = DarkBlueButtonBrush,
                        shadowColor = DarkRoyalBlueDeep,
                        height = 46.dp,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("واژه‌نامه (${toPersianDigits(CurriculumRepository.glossaryTerms.size)})")
                    }
                    ChunkyButton(
                        onClick = onOpenSettings,
                        brush = DarkBlueButtonBrush,
                        shadowColor = DarkRoyalBlueDeep,
                        height = 46.dp,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تنظیمات")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2x2 Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProfileStatBox("امتیاز کل", "${toPersianDigits(userState.totalXp)} XP", if (LocalHooshinaColors.current.isDark) XpGold else XpGoldDark, Modifier.weight(1f))
                    ProfileStatBox("رکورد استریک", "${toPersianDigits(userState.bestStreak)} روز 🔥", StreakOrange, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProfileStatBox("درس‌های کامل", "${toPersianDigits(userState.completedLessonIds.size)} از ۴۰", LocalHooshinaColors.current.primary, Modifier.weight(1f))
                    ProfileStatBox("درس بی‌نقص", "${toPersianDigits(userState.perfectLessonsCount)} 🎯", SuccessGreen, Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 7-Day XP Bar Chart
                SevenDayXpChartCard(dailyXpHistory = userState.dailyXpHistory)

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "نشان‌های افتخار (${toPersianDigits(userState.unlockedAchievementIds.size)} از ${toPersianDigits(CurriculumRepository.achievements.size)})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        items(CurriculumRepository.achievements, key = { it.id }) { def ->
            val unlocked = def.id in userState.unlockedAchievementIds
            val prog = achievementProgress(def.id).coerceAtMost(def.target)
            val ratio = (prog.toFloat() / def.target.coerceAtLeast(1)).coerceIn(0f, 1f)

            HooshinaCard(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .alpha(if (unlocked) 1f else 0.78f),
                borderColor = if (unlocked) XpGold else LocalHooshinaColors.current.cardBorder,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (unlocked) XpGold.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (unlocked) {
                            Text(text = def.emoji, fontSize = 26.sp)
                        } else {
                            Icon(Icons.Rounded.Lock, contentDescription = "قفل", tint = LocalHooshinaColors.current.mutedText)
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = def.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            if (unlocked) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "باز شده", tint = SuccessGreen, modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            text = def.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalHooshinaColors.current.mutedText,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            HooshinaProgressBar(
                                progress = ratio,
                                fillColor = if (unlocked) XpGold else DarkRoyalBlue,
                                height = 8.dp,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${toPersianDigits(prog)}/${toPersianDigits(def.target)}",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        var editedName by remember { mutableStateOf(userState.profile.name) }
        var editedAvatar by remember { mutableStateOf(userState.profile.avatarEmoji) }
        val avatars = listOf("🤖", "🦊", "🦁", "🦋", "🚀", "🧠", "⚡", "🌟", "🎓", "🎨")

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("ویرایش پروفایل", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { if (it.length <= 28) editedName = it },
                        label = { Text("نام نمایشی") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("آواتار دلخواه:", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        avatars.forEach { emoji ->
                            val selected = editedAvatar == emoji
                            ChunkyOptionButton(
                                onClick = { editedAvatar = emoji },
                                selected = selected,
                                fillMaxWidth = false,
                                minHeight = 46.dp,
                                fillBrush = if (selected) LocalHooshinaColors.current.softSpectrumBrush else null,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                borderColor = if (selected) LocalHooshinaColors.current.optionSelectedBorder else LocalHooshinaColors.current.cardBorder,
                                lipColor = if (selected) LocalHooshinaColors.current.optionSelectedLip else LocalHooshinaColors.current.cardBorder,
                                cornerRadius = 14.dp,
                                lipHeight = 3.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Text(emoji, fontSize = 22.sp, modifier = Modifier.align(Alignment.Center))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateProfile(editedName, editedAvatar)
                    showEditDialog = false
                }) {
                    Text("ذخیره", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("انصراف")
                }
            },
        )
    }
}

@Composable
private fun ProfileStatBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    HooshinaCard(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = LocalHooshinaColors.current.mutedText,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = color,
        )
    }
}

@Composable
private fun SevenDayXpChartCard(dailyXpHistory: Map<String, Int>) {
    val days = remember(dailyXpHistory) {
        (-6..0).map { delta ->
            val key = offsetDateKey(delta)
            Triple(key, persianShortWeekday(key), dailyXpHistory[key] ?: 0)
        }
    }
    val maxXp = (days.maxOfOrNull { it.third } ?: 0).coerceAtLeast(20)
    val barColor = LocalHooshinaColors.current.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    HooshinaCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "نمودار فعالیت ۷ روز اخیر (XP)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(14.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
        ) {
            val count = days.size
            val slotW = size.width / count
            val barW = slotW * 0.44f
            days.forEachIndexed { idx, (_, _, xp) ->
                val centerX = slotW * idx + slotW / 2f
                val left = centerX - barW / 2f
                // Background track
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(left, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                )
                val fillRatio = (xp.toFloat() / maxXp).coerceIn(0f, 1f)
                val barH = (size.height * fillRatio).coerceAtLeast(if (xp > 0) 10.dp.toPx() else 0f)
                if (barH > 0f) {
                    drawRoundRect(
                        color = if (idx == days.lastIndex) CyanAccent else barColor,
                        topLeft = Offset(left, size.height - barH),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { (_, weekday, xp) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = weekday,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = toPersianDigits(xp),
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalHooshinaColors.current.mutedText,
                    )
                }
            }
        }
    }
}

@Composable
fun GlossaryScreen(
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedUnit by remember { mutableIntStateOf(0) } // 0 = all

    val filtered = remember(searchQuery, selectedUnit) {
        val q = searchQuery.trim().lowercase()
        CurriculumRepository.glossaryTerms.filter { term ->
            val unitOk = selectedUnit == 0 || term.unitId == selectedUnit
            val queryOk = q.isEmpty() ||
                term.persianTerm.lowercase().contains(q) ||
                term.englishTerm.lowercase().contains(q) ||
                term.definition.lowercase().contains(q)
            unitOk && queryOk
        }
    }

    NeuralNetworkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                    Text(
                        text = "واژه‌نامه هوش مصنوعی",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("جستجو به فارسی یا انگلیسی...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("glossary_search_input"),
                )

                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        val isAll = selectedUnit == 0
                        ChunkyOptionButton(
                            onClick = { selectedUnit = 0 },
                            selected = isAll,
                            fillMaxWidth = false,
                            minHeight = 42.dp,
                            fillBrush = if (isAll) DarkBlueButtonBrush else null,
                            contentColor = if (isAll) Color.White else MaterialTheme.colorScheme.onSurface,
                            borderColor = if (isAll) DarkRoyalBlue else LocalHooshinaColors.current.cardBorder,
                            lipColor = if (isAll) DarkRoyalBlueDeep else LocalHooshinaColors.current.cardBorder,
                            cornerRadius = 14.dp,
                            lipHeight = 3.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = "همه (${toPersianDigits(CurriculumRepository.glossaryTerms.size)})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isAll) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }
                    }
                    items(CurriculumRepository.allUnits, key = { it.id }) { unit ->
                        val isSel = selectedUnit == unit.id
                        ChunkyOptionButton(
                            onClick = { selectedUnit = unit.id },
                            selected = isSel,
                            fillMaxWidth = false,
                            minHeight = 42.dp,
                            fillBrush = if (isSel) DarkBlueButtonBrush else null,
                            contentColor = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                            borderColor = if (isSel) DarkRoyalBlue else LocalHooshinaColors.current.cardBorder,
                            lipColor = if (isSel) DarkRoyalBlueDeep else LocalHooshinaColors.current.cardBorder,
                            cornerRadius = 14.dp,
                            lipHeight = 3.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = "فصل ${toPersianDigits(unit.id)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.align(Alignment.Center),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "واژه‌ای با این عبارت پیدا نشد 🔍",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { term ->
                            HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = term.persianTerm,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LocalHooshinaColors.current.primary,
                                    )
                                    Surface(
                                        color = LocalHooshinaColors.current.primarySoft,
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            text = term.englishTerm,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LocalHooshinaColors.current.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = term.definition,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "مثال: ${term.example}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LocalHooshinaColors.current.mutedText,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    userState: UserState,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onChangeDailyGoal: (Int) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onResetProgress: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onExportJson().toByteArray(Charsets.UTF_8))
                }
                statusNotice = "فایل پشتیبان با موفقیت ذخیره شد! 💾"
            } catch (_: Throwable) {
                statusNotice = "خطا در ذخیره فایل پشتیبان."
            }
        }
    }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            try {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
                val ok = onImportJson(text)
                statusNotice = if (ok) "پیشرفت با موفقیت بازیابی شد! 🎉" else "فایل انتخاب‌شده معتبر نیست."
            } catch (_: Throwable) {
                statusNotice = "خطا در خواندن فایل."
            }
        }
    }

    NeuralNetworkBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
                    }
                    Text(
                        text = "تنظیمات هوشینا",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (statusNotice != null) {
                        Surface(
                            color = LocalHooshinaColors.current.primarySoft,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = statusNotice!!,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = LocalHooshinaColors.current.primary,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    // 2 Themes: White (تم سفید) & Black (تم سیاه) + Sound
                    HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = LocalHooshinaColors.current.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("انتخاب تم سیاه و سفید", fontWeight = FontWeight.Bold)
                                Text(
                                    "تغییر ظاهر اپلیکیشن بین تم سفید و تم سیاه",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LocalHooshinaColors.current.mutedText,
                                )
                            }
                            Switch(
                                checked = userState.settings.darkMode,
                                onCheckedChange = onToggleDarkMode,
                                modifier = Modifier.testTag("settings_dark_mode_switch"),
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            val isWhite = !userState.settings.darkMode
                            val isBlack = userState.settings.darkMode
                            ChunkyOptionButton(
                                onClick = { onToggleDarkMode(false) },
                                selected = isWhite,
                                fillBrush = if (isWhite) DarkBlueButtonBrush else null,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                borderColor = if (isWhite) DarkRoyalBlue else LocalHooshinaColors.current.cardBorder,
                                lipColor = if (isWhite) DarkRoyalBlueDeep else LocalHooshinaColors.current.cardBorder,
                                cornerRadius = 14.dp,
                                lipHeight = 4.dp,
                                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 12.dp),
                                modifier = Modifier.weight(1f),
                                testTag = "theme_white_button",
                            ) {
                                Text(
                                    text = "☀️ تم سفید",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isWhite) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                            ChunkyOptionButton(
                                onClick = { onToggleDarkMode(true) },
                                selected = isBlack,
                                fillBrush = if (isBlack) DarkBlueButtonBrush else null,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                borderColor = if (isBlack) LocalHooshinaColors.current.optionSelectedBorder else LocalHooshinaColors.current.cardBorder,
                                lipColor = if (isBlack) DarkRoyalBlueDeep else LocalHooshinaColors.current.cardBorder,
                                cornerRadius = 14.dp,
                                lipHeight = 4.dp,
                                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 12.dp),
                                modifier = Modifier.weight(1f),
                                testTag = "theme_black_button",
                            ) {
                                Text(
                                    text = "🌙 تم سیاه",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isBlack) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = if (LocalHooshinaColors.current.isDark) RobotCyanGlow else CyanAccent)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("جلوه‌های صوتی", fontWeight = FontWeight.Bold)
                                Text(
                                    "پخش صدای پاسخ درست، اشتباه و پایان درس",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LocalHooshinaColors.current.mutedText,
                                )
                            }
                            Switch(
                                checked = userState.settings.soundEnabled,
                                onCheckedChange = onToggleSound,
                                modifier = Modifier.testTag("settings_sound_switch"),
                            )
                        }
                    }

                    // Daily Goal
                    HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                        Text("هدف روزانه (XP)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(10, 20, 30, 50).forEach { goal ->
                                val selected = userState.settings.dailyGoalXp == goal
                                ChunkyOptionButton(
                                    onClick = { onChangeDailyGoal(goal) },
                                    selected = selected,
                                    fillBrush = if (selected) DarkBlueButtonBrush else null,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    borderColor = if (selected) DarkRoyalBlue else LocalHooshinaColors.current.cardBorder,
                                    lipColor = if (selected) DarkRoyalBlueDeep else LocalHooshinaColors.current.cardBorder,
                                    cornerRadius = 14.dp,
                                    lipHeight = 4.dp,
                                    contentPadding = PaddingValues(vertical = 10.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = toPersianDigits(goal),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.align(Alignment.Center),
                                    )
                                }
                            }
                        }
                    }

                    // Export / Import JSON
                    HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                        Text("پشتیبان‌گیری از پیشرفت (JSON)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "می‌توانی تمام پیشرفت، امتیازها و نشان‌هایت را به صورت فایل JSON ذخیره یا بازیابی کنی.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalHooshinaColors.current.mutedText,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ChunkyButton(
                            onClick = { createDocLauncher.launch("hooshina_backup.json") },
                            brush = DarkBlueButtonBrush,
                            shadowColor = DarkRoyalBlueDeep,
                            height = 46.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ذخیره فایل پشتیبان JSON")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ChunkyButton(
                                onClick = {
                                    openDocLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                height = 44.dp,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("باز کردن فایل")
                            }
                            ChunkyButton(
                                onClick = { showImportDialog = true },
                                height = 44.dp,
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("ورود متن JSON")
                            }
                        }
                    }

                    // Reset Progress
                    HooshinaCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = ErrorRed.copy(alpha = 0.45f),
                    ) {
                        ChunkyButton(
                            onClick = { showResetConfirm = true },
                            containerColor = ErrorRed,
                            shadowColor = ErrorRedDark,
                            height = 48.dp,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "settings_reset_button",
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("بازنشانی کامل پیشرفت", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("پاک کردن تمام پیشرفت؟", fontWeight = FontWeight.Bold) },
            text = { Text("تمام امتیازها، استریک، الماس‌ها و درس‌های کامل‌شده پاک می‌شوند و این کار قابل بازگشت نیست.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetProgress()
                }) {
                    Text("بله، پاک کن", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("انصراف")
                }
            },
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("بازیابی از متن JSON", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("محتوای JSON پشتیبان را اینجا جای‌گذاری کن") },
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val ok = onImportJson(importText)
                    statusNotice = if (ok) "پیشرفت بازیابی شد! 🎉" else "متن JSON معتبر نیست."
                    showImportDialog = false
                }) {
                    Text("بازیابی", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("انصراف")
                }
            },
        )
    }
}
