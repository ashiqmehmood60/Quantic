package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdaptiveEngine
import com.example.model.ALL_ACHIEVEMENTS
import com.example.model.GameMode
import com.example.model.LevelProgression
import com.example.model.TopicStat
import com.example.model.UserProfile
import com.example.ui.components.AnimatedXpBar
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.QuantIQLogo
import com.example.ui.components.WeeklyTrendChart
import com.example.ui.components.themedAccent
import com.example.ui.theme.AmberGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.quantColors

@Composable
fun HomeScreen(
    profile: UserProfile,
    topicStats: List<TopicStat>,
    onStartMode: (GameMode, Boolean) -> Unit,
    onNavigateToPlay: () -> Unit,
    onNavigateToTutor: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val colors = MaterialTheme.quantColors
    val levelInfo = LevelProgression.compute(profile.xp.toInt())
    val todayIso = AdaptiveEngine.todayIsoString()
    val dailyDone = profile.dailyChallengeDate == todayIso && profile.dailyChallengeDone
    val continueMode = if (profile.lastModePlayed.isNotBlank()) {
        GameMode.fromId(profile.lastModePlayed)
    } else {
        AdaptiveEngine.recommendNextMode(topicStats)
    }
    val continueAccent = continueMode.themedAccent(colors)
    val unlockedBadges = ALL_ACHIEVEMENTS.filter { it.id in profile.unlockedAchievements }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Header Card: QuantIQ Logo + Player Identity (safe padded container)
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                accentBorder = colors.electricBlue.copy(alpha = 0.42f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuantIQLogo(compact = true)
                    Spacer(Modifier.width(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onNavigateToProfile() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("home_profile_chip")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = profile.username,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Lv.${levelInfo.level} ${levelInfo.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.cyberBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        AvatarBadge(avatarId = profile.avatarId, size = 48.dp)
                    }
                }
            }
        }

        // 2. Player Level, XP Bar, Coins & Daily Streak
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                accentBorder = colors.electricBlue.copy(alpha = 0.42f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Level ${levelInfo.level} • ${levelInfo.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${levelInfo.currentLevelXp} / ${levelInfo.nextLevelXp} XP to next rank",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${profile.xp} XP",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = colors.electricBlue
                    )
                }
                Spacer(Modifier.height(10.dp))
                AnimatedXpBar(progress = levelInfo.progressFraction)
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricChip(
                        icon = Icons.Default.MonetizationOn,
                        label = "Coins",
                        value = "${profile.coins}",
                        color = colors.amber,
                        modifier = Modifier.weight(1f)
                    )
                    MetricChip(
                        icon = Icons.Default.LocalFireDepartment,
                        label = "Streak",
                        value = "${profile.streakDays}d",
                        color = colors.streak,
                        modifier = Modifier.weight(1f)
                    )
                    MetricChip(
                        icon = Icons.Default.Calculate,
                        label = "Accuracy",
                        value = "${profile.accuracyPercent}%",
                        color = colors.emerald,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Daily Challenge Card (Dedicated Dark Cosmic Hero Surface — crisp light ink in both themes)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0E1638),
                contentColor = Color.White,
                border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.65f))
            ) {
                Box {
                    Image(
                        painter = painterResource(id = R.drawable.img_quantiq_hero),
                        contentDescription = "Daily Challenge Banner",
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop,
                        alpha = 0.30f
                    )
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(colors.heroGradientStart, colors.heroGradientEnd)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (dailyDone) Icons.Default.CheckCircle else Icons.Default.Bolt,
                                    contentDescription = "Daily Challenge",
                                    tint = if (dailyDone) EmeraldSuccess else AmberGold
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "DAILY BRAIN CHALLENGE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (dailyDone) EmeraldSuccess else AmberGold
                                )
                            }
                            Text(
                                text = "+60 Bonus XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (dailyDone) {
                                "Today's 6-mode gauntlet completed! Play again to sharpen your reflexes."
                            } else {
                                "6 mixed questions across every quantitative domain. Keep your streak alive!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFF1F5F9)
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onStartMode(GameMode.NUMBER_SEQUENCE, true) },
                            modifier = Modifier.testTag("daily_challenge_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (dailyDone) EmeraldSuccess else ElectricBlue,
                                contentColor = DeepNavy
                            )
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (dailyDone) "Replay Daily Mix" else "Start Daily Challenge",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // 4. Continue Playing + AI Tutor Shortcut
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .weight(1.35f)
                        .clickable { onStartMode(continueMode, false) }
                        .testTag("continue_playing_card"),
                    accentBorder = continueAccent.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "CONTINUE PLAYING",
                        style = MaterialTheme.typography.labelSmall,
                        color = continueAccent
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = continueMode.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Best: ${profile.bestScoreFor(continueMode)} pts",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Resume",
                            style = MaterialTheme.typography.labelLarge,
                            color = continueAccent
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Resume",
                            tint = continueAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTutor() }
                        .testTag("home_ai_tutor_card"),
                    accentBorder = colors.neonViolet.copy(alpha = 0.5f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Tutor",
                        tint = colors.neonViolet,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "AI Tutor",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Hints, formulas & custom drills",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }

        // 5. Available Game Modes
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Game Modes",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "See all",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.electricBlue,
                        modifier = Modifier
                            .clickable { onNavigateToPlay() }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("see_all_modes_button")
                    )
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(GameMode.entries) { mode ->
                        val accent = mode.themedAccent(colors)
                        GlassCard(
                            modifier = Modifier
                                .width(168.dp)
                                .clickable { onStartMode(mode, false) }
                                .testTag("home_mode_${mode.id}"),
                            accentBorder = accent.copy(alpha = 0.48f)
                        ) {
                            Icon(
                                imageVector = modeIcon(mode),
                                contentDescription = mode.title,
                                tint = accent,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = mode.shortTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${mode.questionCount} Qs • ${mode.timePerQuestionSec}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }
                }
            }
        }

        // 6. Weekly Performance Summary
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                accentBorder = colors.cyberBlue.copy(alpha = 0.38f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Weekly Performance",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${profile.weeklyChallengeCount} sessions • ${profile.weeklyXp} XP this week",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${profile.gamesPlayed} total",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.cyberBlue
                    )
                }
                Spacer(Modifier.height(12.dp))
                WeeklyTrendChart(values = profile.weeklyTrend)
            }
        }

        // 7. Recent Achievements
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                accentBorder = colors.amber.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Achievements",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${unlockedBadges.size}/${ALL_ACHIEVEMENTS.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.amber
                    )
                }
                Spacer(Modifier.height(10.dp))
                if (unlockedBadges.isEmpty()) {
                    Text(
                        text = "Complete your first game round to unlock your First Spark badge!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(unlockedBadges.takeLast(5).reversed()) { badge ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.amber.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = badge.title,
                                        tint = colors.amber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(badge.title, style = MaterialTheme.typography.labelLarge, color = colors.amber)
                                        Text(
                                            text = badge.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun MetricChip(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.quantColors.isDark
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = if (isDark) 0.14f else 0.10f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, color.copy(alpha = if (isDark) 0.36f else 0.32f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = color
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

fun modeIcon(mode: GameMode): ImageVector = when (mode) {
    GameMode.NUMBER_SEQUENCE -> Icons.Default.Timeline
    GameMode.SPEED_MATH -> Icons.Default.Bolt
    GameMode.LOGICAL_REASONING -> Icons.Default.Psychology
    GameMode.PERCENTAGE_RATIO -> Icons.Default.Percent
    GameMode.DATA_INTERPRETATION -> Icons.Default.BarChart
    GameMode.REAL_LIFE_MISSIONS -> Icons.Default.Explore
}
