package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.DifficultyLevel
import com.example.model.Question
import com.example.ui.components.GlassCard
import com.example.ui.components.InteractiveChartView
import com.example.ui.components.QuantIQBackground
import com.example.ui.components.StatBadgePill
import com.example.ui.components.onThemedAccent
import com.example.ui.components.themedAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.quantColors
import com.example.viewmodel.GameplayPhase

@Composable
fun GameplayOverlayScreen(
    phase: GameplayPhase,
    onSelectDifficulty: (DifficultyLevel) -> Unit,
    onToggleAiQuestions: (Boolean) -> Unit,
    onStartGame: () -> Unit,
    onToggleHint: () -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onAskAiTutor: (Question, String?) -> Unit,
    onRetry: () -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    QuantIQBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            when (phase) {
                GameplayPhase.Idle -> Unit

                is GameplayPhase.Instructions -> {
                    InstructionsContent(
                        phase = phase,
                        onSelectDifficulty = onSelectDifficulty,
                        onToggleAiQuestions = onToggleAiQuestions,
                        onStartGame = onStartGame,
                        onExit = onExit
                    )
                }

                is GameplayPhase.Playing -> {
                    PlayingContent(
                        phase = phase,
                        onToggleHint = onToggleHint,
                        onSelectAnswer = onSelectAnswer,
                        onNextQuestion = onNextQuestion,
                        onAskAiTutor = onAskAiTutor,
                        onExit = onExit
                    )
                }

                is GameplayPhase.Results -> {
                    ResultsContent(
                        phase = phase,
                        onRetry = onRetry,
                        onExit = onExit,
                        onAskAiTutor = onAskAiTutor
                    )
                }
            }
        }
    }
}

@Composable
private fun InstructionsContent(
    phase: GameplayPhase.Instructions,
    onSelectDifficulty: (DifficultyLevel) -> Unit,
    onToggleAiQuestions: (Boolean) -> Unit,
    onStartGame: () -> Unit,
    onExit: () -> Unit
) {
    val colors = MaterialTheme.quantColors
    val modeAccent = phase.mode.themedAccent(colors)
    val onModeAccent = phase.mode.onThemedAccent(colors)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onExit, modifier = Modifier.testTag("instructions_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (phase.isDailyChallenge) "Daily Brain Challenge" else phase.mode.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentBorder = modeAccent.copy(alpha = 0.5f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = modeIcon(phase.mode),
                    contentDescription = phase.mode.title,
                    tint = modeAccent,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (phase.isDailyChallenge) "6-Mode Mixed Gauntlet" else phase.mode.subtitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (phase.isDailyChallenge) "6 Questions • +60 Bonus XP"
                        else "${phase.mode.questionCount} Questions • ${phase.mode.timePerQuestionSec}s per question",
                        style = MaterialTheme.typography.bodySmall,
                        color = modeAccent
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("How to Play", style = MaterialTheme.typography.titleSmall, color = colors.cyberBlue)
            Spacer(Modifier.height(4.dp))
            Text(
                text = phase.mode.instructions,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Select Difficulty (Adaptive Recommended)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            // 2x2 grid so longer labels like "Intermediate" never clip on compact screens
            val diffRows = DifficultyLevel.entries.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                diffRows.forEach { rowDiffs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowDiffs.forEach { diff ->
                            val selected = phase.difficulty == diff
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectDifficulty(diff) },
                                label = {
                                    Text(
                                        text = diff.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = colors.cardSurfaceElevated,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = colors.cardBorder,
                                    selectedBorderColor = colors.electricBlue
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("diff_chip_${diff.name}")
                            )
                        }
                    }
                }
            }

            if (!phase.isDailyChallenge) {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = colors.neonViolet, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Include Gemini AI Question",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Generate a fresh verified challenge via Gemini AI",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = phase.includeAiQuestions,
                        onCheckedChange = onToggleAiQuestions,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = colors.electricBlue
                        ),
                        modifier = Modifier.testTag("include_ai_switch")
                    )
                }
            }
        }

        Button(
            onClick = onStartGame,
            enabled = !phase.isPreparing,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("start_game_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = modeAccent,
                contentColor = onModeAccent
            )
        ) {
            if (phase.isPreparing) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = onModeAccent, strokeWidth = 2.5.dp)
                Spacer(Modifier.width(10.dp))
                Text("Preparing Questions...", style = MaterialTheme.typography.titleMedium)
            } else {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Begin Challenge", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun PlayingContent(
    phase: GameplayPhase.Playing,
    onToggleHint: () -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onAskAiTutor: (Question, String?) -> Unit,
    onExit: () -> Unit
) {
    val colors = MaterialTheme.quantColors
    val modeAccent = phase.mode.themedAccent(colors)
    val q = phase.currentQuestion
    val timerFraction by animateFloatAsState(
        targetValue = (phase.remainingSeconds.toFloat() / phase.totalSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(350),
        label = "timer"
    )
    val timerColor = when {
        phase.remainingSeconds <= 5 -> colors.coral
        phase.remainingSeconds <= 10 -> colors.amber
        else -> colors.electricBlue
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top HUD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onExit, modifier = Modifier.testTag("gameplay_exit_button")) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Exit game",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Q ${phase.currentIndex + 1} / ${phase.questions.size}",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${q.topic.displayName} • ${q.difficulty.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = modeAccent
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (phase.currentStreak >= 2) {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = "Streak", tint = colors.streak, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${phase.currentStreak}x ",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.streak
                    )
                }
                Text(
                    text = "${phase.totalScore} pts",
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = colors.amber
                )
            }
        }

        // Countdown Timer Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LinearProgressIndicator(
                progress = { timerFraction },
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = timerColor,
                trackColor = colors.cardSurfaceElevated
            )
            Text(
                text = "${phase.remainingSeconds}s",
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = timerColor
            )
        }

        // Optional Mission Banner or AI Badge
        if (q.missionTitle != null || q.isAiGenerated) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                q.missionTitle?.let { mTitle ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        border = BorderStroke(1.dp, colors.neonViolet.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "$mTitle • ${q.missionRewardLabel ?: "Mission"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                if (q.isAiGenerated) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = "Gemini AI Generated",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Chart for Mode E (Data Interpretation)
        q.chartSpec?.let { spec ->
            InteractiveChartView(chartSpec = spec)
        }

        // Question Prompt Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentBorder = modeAccent.copy(alpha = 0.48f)
        ) {
            Text(
                text = q.prompt,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!phase.isSubmitted && q.hint.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleHint() }
                        .padding(vertical = 4.dp, horizontal = 6.dp)
                        .testTag("hint_toggle_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Lightbulb, contentDescription = "Hint", tint = colors.amber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (phase.showHint) "Hide Hint" else "Need a Hint?",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.amber
                    )
                }
                AnimatedVisibility(visible = phase.showHint) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = if (colors.isDark) 0.55f else 0.85f),
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        Text(
                            text = q.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // Four Multiple-Choice Options
        q.options.forEachIndexed { idx, optionText ->
            val isSelected = phase.selectedOptionIndex == idx
            val isCorrectOption = idx == q.correctIndex

            val borderColor = when {
                !phase.isSubmitted -> colors.cardBorder
                isCorrectOption -> colors.emerald
                isSelected -> colors.coral
                else -> colors.cardBorder.copy(alpha = 0.45f)
            }
            val bgColor = when {
                !phase.isSubmitted -> colors.cardSurface.copy(alpha = 0.94f)
                isCorrectOption -> colors.emerald.copy(alpha = if (colors.isDark) 0.22f else 0.14f)
                isSelected -> colors.coral.copy(alpha = if (colors.isDark) 0.22f else 0.14f)
                else -> colors.cardSurface.copy(alpha = 0.65f)
            }
            val badgeBgColor = when {
                phase.isSubmitted && isCorrectOption -> colors.emerald
                phase.isSubmitted && isSelected -> colors.coral
                else -> colors.cardSurfaceElevated
            }
            val badgeTextColor = when {
                phase.isSubmitted && (isCorrectOption || isSelected) -> Color.White
                else -> MaterialTheme.colorScheme.onSurface
            }
            val letter = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !phase.isSubmitted) { onSelectAnswer(idx) }
                    .testTag("answer_option_$idx"),
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.5.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = badgeBgColor,
                        contentColor = badgeTextColor,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = badgeTextColor
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (phase.isSubmitted && isCorrectOption) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = colors.emerald)
                    } else if (phase.isSubmitted && isSelected) {
                        Icon(Icons.Default.Close, contentDescription = "Incorrect", tint = colors.coral)
                    }
                }
            }
        }

        // Feedback & Explanation Card
        AnimatedVisibility(visible = phase.isSubmitted) {
            val wasCorrect = phase.selectedOptionIndex == q.correctIndex
            val timedOut = phase.selectedOptionIndex == null
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = if (wasCorrect) colors.emerald else colors.coral
            ) {
                Text(
                    text = when {
                        wasCorrect -> "Correct! Great quantitative thinking."
                        timedOut -> "Time's Up! Correct answer: ${q.correctAnswer}"
                        else -> "Not quite! Correct answer: ${q.correctAnswer}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (wasCorrect) colors.emerald else colors.coral
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = q.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!wasCorrect) {
                        OutlinedButton(
                            onClick = {
                                val chosen = phase.selectedOptionIndex?.let { q.options.getOrNull(it) }
                                onAskAiTutor(q, chosen)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ask_ai_tutor_explain_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.neonViolet.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.neonViolet)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("AI Tutor")
                        }
                    }
                    Button(
                        onClick = onNextQuestion,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("next_question_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.electricBlue,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = if (phase.currentIndex + 1 >= phase.questions.size) "View Results" else "Next Question",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultsContent(
    phase: GameplayPhase.Results,
    onRetry: () -> Unit,
    onExit: () -> Unit,
    onAskAiTutor: (Question, String?) -> Unit
) {
    val colors = MaterialTheme.quantColors
    val r = phase.result
    val avgSec = "%.1fs".format(r.avgResponseMs / 1000f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = "Session Complete",
            tint = colors.amber,
            modifier = Modifier.size(56.dp)
        )
        Text(
            text = if (r.accuracyPercent >= 80) "Outstanding Performance!" else "Challenge Complete!",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${r.mode.title} • ${r.difficulty.label}",
            style = MaterialTheme.typography.bodyMedium,
            color = r.mode.themedAccent(colors)
        )

        if (r.newBestScore) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.amber.copy(alpha = if (colors.isDark) 0.2f else 0.12f),
                contentColor = colors.amber,
                border = BorderStroke(1.dp, colors.amber)
            ) {
                Text(
                    text = "NEW PERSONAL BEST!",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.amber,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadgePill("Accuracy", "${r.accuracyPercent}%", colors.emerald, Modifier.weight(1f))
                StatBadgePill("Total Points", "${r.totalPoints}", colors.electricBlue, Modifier.weight(1f))
                StatBadgePill("Avg Time", avgSec, colors.cyberBlue, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadgePill("Questions", "${r.totalQuestions}", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
                StatBadgePill("Correct", "${r.correctAnswers}", colors.emerald, Modifier.weight(1f))
                StatBadgePill("Incorrect", "${r.incorrectAnswers}", colors.coral, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadgePill("XP Earned", "+${r.xpEarned}", colors.neonViolet, Modifier.weight(1f))
                StatBadgePill("Coins Earned", "+${r.coinsEarned}", colors.amber, Modifier.weight(1f))
            }
        }

        if (r.newlyUnlockedAchievements.isNotEmpty()) {
            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = colors.amber) {
                Text("Achievements Unlocked!", style = MaterialTheme.typography.titleMedium, color = colors.amber)
                Spacer(Modifier.height(8.dp))
                r.newlyUnlockedAchievements.forEach { badge ->
                    Text(
                        text = "• ${badge.title} (+${badge.coinReward} coins) — ${badge.description}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        val firstMissed = r.attempts.firstOrNull { !it.isCorrect }
        if (firstMissed != null) {
            OutlinedButton(
                onClick = {
                    val chosen = firstMissed.selectedIndex?.let { firstMissed.question.options.getOrNull(it) }
                    onAskAiTutor(firstMissed.question, chosen)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("results_review_ai_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.neonViolet.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.neonViolet)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = colors.neonViolet)
                Spacer(Modifier.width(8.dp))
                Text("Review Missed Question with AI Tutor")
            }
        }

        if (phase.isSaving) {
            Text("Syncing rewards to cloud...", style = MaterialTheme.typography.bodySmall, color = colors.cyberBlue)
        } else if (phase.saveError != null) {
            Text("Sync note: ${phase.saveError}", style = MaterialTheme.typography.bodySmall, color = colors.coral)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onExit,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("results_dashboard_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.cardBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
            ) {
                Text("Dashboard", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("results_retry_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.electricBlue,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Play Again", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
