package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurriculumRepository
import com.example.model.UserState
import com.example.ui.components.ChunkyButton
import com.example.ui.components.HooshinaCard
import com.example.ui.components.HooshinaProgressBar
import com.example.ui.components.HoshiMascot
import com.example.ui.components.HoshiMood
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanAccentDark
import com.example.ui.theme.DarkBlueButtonBrush
import com.example.ui.theme.DarkRoyalBlue
import com.example.ui.theme.DarkRoyalBlueDeep
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.LocalHooshinaColors
import com.example.ui.theme.RobotCyanGlow
import com.example.ui.theme.StreakOrange
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenDark
import com.example.ui.theme.XpGold
import com.example.ui.theme.XpGoldDark
import com.example.util.formatCountdownPersian
import com.example.util.toPersianDigits
import com.example.viewmodel.HooshinaViewModel
import com.example.viewmodel.LeaderboardEntry

@Composable
fun PracticeScreen(
    userState: UserState,
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mistakeItems = userState.mistakesForReview.mapNotNull { record ->
        CurriculumRepository.getExercise(record.exerciseId)?.let { ex -> record to ex }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Text(
                    text = "تمرین و مرور اشتباه‌ها",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(14.dp))

                HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HoshiMascot(
                            mood = HoshiMood.HAPPY,
                            outfitId = userState.equippedOutfit,
                            size = 86.dp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مرور هوشمند با هوشی",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (mistakeItems.isEmpty()) {
                                    "اشتباه بی‌پاسخی نداری! با مرور درس‌های قبلی یک قلب جدید ❤️ و ۱۰ XP بگیر."
                                } else {
                                    "${toPersianDigits(mistakeItems.size)} مفهوم نیاز به تمرین دوباره دارند. با این تمرین هم مسلط‌تر می‌شی هم قلب می‌گیری!"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalHooshinaColors.current.mutedText,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                        Text(
                            text = "قلب‌های فعلی: ${toPersianDigits(userState.hearts)} از ۵",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    ChunkyButton(
                        onClick = onStartPractice,
                        brush = DarkBlueButtonBrush,
                        shadowColor = DarkRoyalBlueDeep,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "start_practice_button",
                    ) {
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "شروع تمرین (+۱ ❤️ و ۱۰ XP)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "سوالات نیازمند مرور (${toPersianDigits(mistakeItems.size)})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (mistakeItems.isEmpty()) {
            item {
                HooshinaCard(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(44.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "حافظه‌ات مثل الماس تمیزه! 💎",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "هنوز هیچ سوال غلطی برای مرور باقی نمونده. می‌تونی همین الان تمرین عمومی رو شروع کنی.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalHooshinaColors.current.mutedText,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            items(mistakeItems, key = { it.first.exerciseId }) { (record, ex) ->
                HooshinaCard(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                ) {
                    Text(
                        text = ex.prompt,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ex.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalHooshinaColors.current.mutedText,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "تعداد خطا: ${toPersianDigits(record.wrongCount)} بار",
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed,
                    )
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    userState: UserState,
    entries: List<LeaderboardEntry>,
    nowEpochMs: Long,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalHooshinaColors.current.isDark
    val tier = userState.league.tier
    val tierColor = when (tier) {
        "الماسی" -> if (isDark) RobotCyanGlow else CyanAccentDark
        "طلایی" -> if (isDark) XpGold else XpGoldDark
        "نقره‌ای" -> if (isDark) Color(0xFFCBD5E1) else Color(0xFF64748B)
        else -> if (isDark) Color(0xFFFDBA74) else Color(0xFFB45309)
    }
    val remainingMs = (userState.league.weekStartEpochMs + HooshinaViewModel.WEEK_MS - nowEpochMs).coerceAtLeast(0L)
    val remainingDays = (remainingMs / (24L * 60L * 60L * 1000L)).toInt()
    val remainingHours = ((remainingMs % (24L * 60L * 60L * 1000L)) / (60L * 60L * 1000L)).toInt()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = tierColor.copy(alpha = 0.14f),
                    border = BorderStroke(2.dp, tierColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = "نشان لیگ $tier",
                            tint = tierColor,
                            modifier = Modifier.size(46.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "لیگ هفتگی $tier",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = tierColor,
                            )
                            Text(
                                text = "۵ نفر برتر در پایان هفته به لیگ بالاتر صعود می‌کنند!",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "زمان باقی‌مانده: ${toPersianDigits(remainingDays)} روز و ${toPersianDigits(remainingHours)} ساعت",
                                style = MaterialTheme.typography.labelSmall,
                                color = LocalHooshinaColors.current.mutedText,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        items(entries, key = { it.id }) { entry ->
            val inPromoZone = entry.rank <= 5
            val bg = when {
                entry.isCurrentUser -> LocalHooshinaColors.current.primarySoft
                inPromoZone -> LocalHooshinaColors.current.successBg.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.surface
            }
            val border = when {
                entry.isCurrentUser -> LocalHooshinaColors.current.primary
                inPromoZone -> SuccessGreen.copy(alpha = 0.5f)
                else -> LocalHooshinaColors.current.cardBorder
            }

            Surface(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = bg,
                border = BorderStroke(if (entry.isCurrentUser) 2.dp else 1.dp, border),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val rankText = when (entry.rank) {
                        1 -> "🥇"
                        2 -> "🥈"
                        3 -> "🥉"
                        else -> toPersianDigits(entry.rank)
                    }
                    Text(
                        text = rankText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.width(34.dp),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = entry.avatarEmoji, fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (entry.isCurrentUser) "${entry.name} (تو)" else entry.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (entry.isCurrentUser) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (entry.isCurrentUser) LocalHooshinaColors.current.primary else MaterialTheme.colorScheme.onSurface,
                        )
                        if (inPromoZone) {
                            val promoColor = if (LocalHooshinaColors.current.isDark) Color(0xFF4ADE80) else SuccessGreenDark
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = null,
                                    tint = promoColor,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = "منطقه صعود",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = promoColor,
                                )
                            }
                        }
                    }
                    Text(
                        text = "${toPersianDigits(entry.xp)} XP",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (LocalHooshinaColors.current.isDark) XpGold else XpGoldDark,
                    )
                }
            }
        }
    }
}

@Composable
fun QuestsScreen(
    userState: UserState,
    onClaimReward: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Text(
                    text = "مأموریت‌های روزانه",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "هر روز مأموریت‌ها را کامل کن و الماس جایزه بگیر!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalHooshinaColors.current.mutedText,
                )
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        items(userState.dailyQuests, key = { it.id }) { quest ->
            val ratio = (quest.progress.toFloat() / quest.target.coerceAtLeast(1)).coerceIn(0f, 1f)
            val canClaim = quest.progress >= quest.target && !quest.claimed

            HooshinaCard(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                borderColor = if (quest.claimed) SuccessGreen else LocalHooshinaColors.current.cardBorder,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = quest.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        color = CyanAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "+${toPersianDigits(quest.rewardGems)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (LocalHooshinaColors.current.isDark) RobotCyanGlow else CyanAccentDark,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HooshinaProgressBar(
                        progress = ratio,
                        fillColor = if (quest.progress >= quest.target) SuccessGreen else DarkRoyalBlue,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${toPersianDigits(quest.progress)}/${toPersianDigits(quest.target)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (canClaim || quest.claimed) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ChunkyButton(
                        onClick = { onClaimReward(quest.id) },
                        enabled = canClaim,
                        brush = if (canClaim) DarkBlueButtonBrush else null,
                        containerColor = SuccessGreen,
                        shadowColor = if (canClaim) DarkRoyalBlueDeep else SuccessGreenDark,
                        height = 44.dp,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "claim_quest_${quest.id}",
                    ) {
                        Text(
                            text = if (quest.claimed) "جایزه دریافت شد ✓" else "دریافت جایزه (+${toPersianDigits(quest.rewardGems)} 💎)",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            HooshinaCard(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HoshiMascot(mood = HoshiMood.WINKING, outfitId = userState.equippedOutfit, size = 70.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "نکته هوشی: اگر با دقت ۱۰۰٪ درس را تمام کنی، ۵ امتیاز XP تشویقی اضافه هم می‌گیری!",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalHooshinaColors.current.mutedText,
                    )
                }
            }
        }
    }
}

@Composable
fun ShopScreen(
    userState: UserState,
    nowEpochMs: Long,
    onBuyItem: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val powerups = CurriculumRepository.shopItems.filter { it.category == "powerup" }
    val outfits = CurriculumRepository.shopItems.filter { it.category == "outfit" }
    val doubleXpActive = userState.doubleXpUntilEpochMs > nowEpochMs

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = LocalHooshinaColors.current.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "فروشگاه هوشینا",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Surface(
                        color = CyanAccent.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = toPersianDigits(userState.gems),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (LocalHooshinaColors.current.isDark) RobotCyanGlow else CyanAccentDark,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Hoshi fitting room preview
                HooshinaCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HoshiMascot(
                            mood = HoshiMood.HAPPY,
                            outfitId = userState.equippedOutfit,
                            size = 90.dp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "اتاق پرو هوشی 🤖",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "محافظ استریک موجود: ${toPersianDigits(userState.streakFreezes)} عدد 🧊",
                                style = MaterialTheme.typography.bodySmall,
                                color = LocalHooshinaColors.current.mutedText,
                            )
                            if (doubleXpActive) {
                                Text(
                                    text = "بوستر ۲× فعال: ${formatCountdownPersian(userState.doubleXpUntilEpochMs - nowEpochMs)} ⚡",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StreakOrange,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "قدرت‌ها و کمک‌یارها ⚡",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        items(powerups, key = { it.id }) { item ->
            HooshinaCard(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = item.emoji, fontSize = 44.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalHooshinaColors.current.mutedText,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    ChunkyButton(
                        onClick = { onBuyItem(item.id) },
                        enabled = userState.gems >= item.priceGems,
                        brush = DarkBlueButtonBrush,
                        shadowColor = DarkRoyalBlueDeep,
                        height = 48.dp,
                        testTag = "buy_${item.id}",
                    ) {
                        Text("${toPersianDigits(item.priceGems)} 💎", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "لباس‌ها و استایل هوشی 👕",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        items(outfits, key = { it.id }) { item ->
            val owned = item.id in userState.ownedOutfits
            val equipped = userState.equippedOutfit == item.id

            HooshinaCard(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                borderColor = if (equipped) LocalHooshinaColors.current.primary else LocalHooshinaColors.current.cardBorder,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = item.emoji, fontSize = 44.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalHooshinaColors.current.mutedText,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    ChunkyButton(
                        onClick = { onBuyItem(item.id) },
                        enabled = owned || userState.gems >= item.priceGems,
                        containerColor = if (equipped) SuccessGreen else DarkRoyalBlue,
                        shadowColor = if (equipped) SuccessGreenDark else DarkRoyalBlueDeep,
                        height = 48.dp,
                        testTag = "shop_outfit_${item.id}",
                    ) {
                        Text(
                            text = when {
                                equipped -> "پوشیده ✓"
                                owned -> "بپوش"
                                else -> "${toPersianDigits(item.priceGems)} 💎"
                            },
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
