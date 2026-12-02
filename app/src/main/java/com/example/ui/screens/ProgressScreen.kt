package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AdaptiveEngine
import com.example.model.BrainTopic
import com.example.model.ChartSpec
import com.example.model.GameMode
import com.example.model.GameSessionRecord
import com.example.model.LeaderboardEntry
import com.example.model.TopicStat
import com.example.model.UserProfile
import com.example.ui.components.AnimatedXpBar
import com.example.ui.components.AvatarBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveChartView
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.quantColors
import com.example.viewmodel.UiState

@Composable
fun ProgressScreen(
    currentUserId: String,
    profile: UserProfile,
    topicStats: List<TopicStat>,
    sessions: List<GameSessionRecord>,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    aiRecommendationState: UiState<String>,
    onRefreshRecommendation: () -> Unit,
    onStartRecommendedMode: (GameMode) -> Unit
) {
    val colors = MaterialTheme.quantColors
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Brain Profile, 1 = Leaderboard

    val segmentedColors = SegmentedButtonDefaults.colors(
        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
        activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        activeBorderColor = colors.electricBlue,
        inactiveContainerColor = colors.cardSurface,
        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        inactiveBorderColor = colors.cardBorder
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Text(
                    text = "Progress & Ranks",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(10.dp))
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        colors = segmentedColors,
                        icon = { Icon(Icons.Default.Psychology, contentDescription = null) },
                        modifier = Modifier.testTag("progress_tab_brain")
                    ) {
                        Text("AI Brain Profile")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        colors = segmentedColors,
                        icon = { Icon(Icons.Default.Leaderboard, contentDescription = null) },
                        modifier = Modifier.testTag("progress_tab_leaderboard")
                    ) {
                        Text("Leaderboard")
                    }
                }
            }
        }

        if (selectedTab == 0) {
            val (strongest, weakest) = AdaptiveEngine.findStrongestAndWeakestTopics(topicStats)
            val recommendedMode = AdaptiveEngine.recommendNextMode(topicStats)

            // Strongest & Weakest Topic Cards
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        accentBorder = colors.emerald.copy(alpha = 0.48f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = colors.emerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("STRONGEST", style = MaterialTheme.typography.labelSmall, color = colors.emerald)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strongest?.topic?.displayName ?: "Play to unlock",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (strongest != null) "${strongest.accuracyPercent}% accuracy" else "0 answered",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    GlassCard(
                        modifier = Modifier.weight(1f),
                        accentBorder = colors.amber.copy(alpha = 0.48f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = colors.amber, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("FOCUS NEXT", style = MaterialTheme.typography.labelSmall, color = colors.amber)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = weakest?.topic?.displayName ?: "All balanced",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (weakest != null) "${weakest.accuracyPercent}% accuracy" else "Play more modes",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // AI-Generated Learning Recommendation
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    accentBorder = colors.neonViolet.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = colors.neonViolet)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "AI Learning Recommendation",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = onRefreshRecommendation, modifier = Modifier.testTag("refresh_ai_rec_button")) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh recommendation",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    when (aiRecommendationState) {
                        UiState.Loading -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = colors.electricBlue,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Analyzing your performance history...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        is UiState.Success -> {
                            Text(
                                text = aiRecommendationState.data,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        is UiState.Error -> {
                            Text(
                                text = aiRecommendationState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.amber
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onStartRecommendedMode(recommendedMode) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("recommended_challenge_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.electricBlue,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Recommended Next: ${recommendedMode.title}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Improvement Over Time Chart (from actual recorded sessions)
            item {
                val recentReversed = sessions.take(6).reversed()
                if (recentReversed.size >= 2) {
                    val points = recentReversed.mapIndexed { idx, s ->
                        "S${idx + 1}" to s.accuracyPercent.toFloat()
                    }
                    InteractiveChartView(
                        chartSpec = ChartSpec.LineGraphSpec(
                            title = "Accuracy Improvement Over Recent Sessions (%)",
                            unit = "%",
                            points = points
                        ),
                        modifier = Modifier.widthIn(max = 720.dp)
                    )
                } else {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                    ) {
                        Text(
                            text = "Improvement Over Time",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Complete at least 2 game sessions to plot your real accuracy progression chart.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // All 7 Topics Skill Breakdown
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                ) {
                    Text(
                        text = "Topic-Wise Brain Profile",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(12.dp))
                    BrainTopic.entries.forEach { topic ->
                        val stat = topicStats.firstOrNull { it.topic == topic }
                        val acc = stat?.accuracyPercent ?: 0
                        val answered = stat?.answered ?: 0L
                        val diff = stat?.difficultyLevel?.label ?: "Beginner"

                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = topic.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (answered > 0) "$acc% • $diff" else "Not tested",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (answered > 0) colors.cyberBlue else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            AnimatedXpBar(
                                progress = if (answered > 0) acc / 100f else 0.04f,
                                height = 8.dp
                            )
                        }
                    }
                }
            }
        } else {
            // Leaderboard Tab
            when (leaderboardState) {
                UiState.Loading -> {
                    item {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(24.dp),
                            color = colors.electricBlue
                        )
                    }
                }
                is UiState.Error -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
                            Text(leaderboardState.message, color = colors.coral)
                        }
                    }
                }
                is UiState.Success -> {
                    val entries = leaderboardState.data
                    if (entries.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
                                Text(
                                    text = "No leaderboard entries yet. Complete a game to claim #1!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    } else {
                        itemsIndexed(entries) { idx, entry ->
                            val isMe = entry.userId == currentUserId
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 720.dp),
                                shape = RoundedCornerShape(18.dp),
                                color = if (isMe) colors.electricBlue.copy(alpha = if (colors.isDark) 0.18f else 0.12f)
                                else colors.cardSurface.copy(alpha = 0.94f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isMe) colors.electricBlue else colors.cardBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = when (idx) {
                                            0 -> colors.amber
                                            1 -> colors.cyberBlue
                                            2 -> colors.neonViolet
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.width(38.dp)
                                    )
                                    AvatarBadge(avatarId = entry.avatarId, size = 40.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isMe) "${entry.username} (You)" else entry.username,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Lv.${entry.level} • ${entry.accuracyPercent}% Acc • ${entry.streakDays}d streak",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "${entry.xp} XP",
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = colors.electricBlue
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
