package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DifficultyLevel
import com.example.model.GameMode
import com.example.model.MistakeRecord
import com.example.model.Question
import com.example.model.TopicStat
import com.example.ui.components.GlassCard
import com.example.ui.theme.quantColors
import com.example.viewmodel.TutorChatMessage

@Composable
fun AiTutorScreen(
    messages: List<TutorChatMessage>,
    isBusy: Boolean,
    practiceSelections: Map<String, Int>,
    topicStats: List<TopicStat>,
    recentMistakes: List<MistakeRecord>,
    onSendPrompt: (String) -> Unit,
    onGeneratePractice: (GameMode, DifficultyLevel) -> Unit,
    onDiagnoseMistakes: () -> Unit,
    onExplainMistake: (MistakeRecord) -> Unit,
    onSelectPracticeAnswer: (String, Int) -> Unit
) {
    val colors = MaterialTheme.quantColors
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val chipColors = AssistChipDefaults.assistChipColors(
        containerColor = colors.cardSurfaceElevated,
        labelColor = MaterialTheme.colorScheme.onSurface,
        leadingIconContentColor = colors.electricBlue
    )
    val chipBorder = AssistChipDefaults.assistChipBorder(
        enabled = true,
        borderColor = colors.cardBorder
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tutor Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_ai_tutor_avatar),
                contentDescription = "QuantIQ AI Tutor",
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "QuantIQ AI Tutor",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Powered by Gemini • Step-by-step math mentor",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.electricBlue
                )
            }
            if (isBusy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = colors.electricBlue,
                    strokeWidth = 2.dp
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // Quick-Action Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                AssistChip(
                    onClick = onDiagnoseMistakes,
                    enabled = !isBusy,
                    label = { Text("Analyze Mistakes") },
                    leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = chipColors,
                    border = chipBorder,
                    modifier = Modifier.testTag("tutor_chip_analyze")
                )
            }
            item {
                AssistChip(
                    onClick = {
                        val weakest = topicStats.filter { it.answered > 0 }.minByOrNull { it.accuracyPercent }
                        val mode = when (weakest?.topic?.id) {
                            "MENTAL_MATHEMATICS" -> GameMode.SPEED_MATH
                            "LOGICAL_REASONING" -> GameMode.LOGICAL_REASONING
                            "PERCENTAGE", "RATIO_PROPORTION" -> GameMode.PERCENTAGE_RATIO
                            "PROBLEM_SOLVING" -> GameMode.REAL_LIFE_MISSIONS
                            else -> GameMode.NUMBER_SEQUENCE
                        }
                        val diff = weakest?.difficultyLevel ?: DifficultyLevel.INTERMEDIATE
                        onGeneratePractice(mode, diff)
                    },
                    enabled = !isBusy,
                    label = { Text("Generate Practice Q") },
                    colors = chipColors,
                    border = chipBorder,
                    modifier = Modifier.testTag("tutor_chip_generate")
                )
            }
            item {
                AssistChip(
                    onClick = {
                        onSendPrompt("Explain the most important formulas for Percentage, Profit/Loss, Compound Interest, and Relative Speed with quick examples.")
                    },
                    enabled = !isBusy,
                    label = { Text("Key Formulas") },
                    colors = chipColors,
                    border = chipBorder,
                    modifier = Modifier.testTag("tutor_chip_formulas")
                )
            }
            item {
                AssistChip(
                    onClick = {
                        onSendPrompt("Give me a tricky quantitative puzzle and a hint without telling me the answer yet.")
                    },
                    enabled = !isBusy,
                    label = { Text("Hint Challenge") },
                    leadingIcon = { Icon(Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = chipColors,
                    border = chipBorder,
                    modifier = Modifier.testTag("tutor_chip_hint")
                )
            }
        }

        if (recentMistakes.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(recentMistakes.take(4)) { mistake ->
                    Surface(
                        modifier = Modifier
                            .clickable(enabled = !isBusy) { onExplainMistake(mistake) }
                            .testTag("mistake_chip_${mistake.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.coral.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                        contentColor = colors.coral,
                        border = BorderStroke(1.dp, colors.coral.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "Explain: ${mistake.questionText.take(28)}...",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.coral,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // Chat Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                TutorBubble(
                    message = msg,
                    selectedOption = msg.practiceQuestion?.let { practiceSelections[it.id] },
                    onSelectOption = { qId, idx -> onSelectPracticeAnswer(qId, idx) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = {
                    Text(
                        text = "Ask any math question, formula, or hint...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.cardSurface,
                    unfocusedContainerColor = colors.cardSurface,
                    focusedBorderColor = colors.electricBlue,
                    unfocusedBorderColor = colors.cardBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = colors.electricBlue
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("tutor_input_field"),
                shape = RoundedCornerShape(16.dp),
                maxLines = 3
            )
            Spacer(Modifier.width(8.dp))
            val canSend = inputText.isNotBlank() && !isBusy
            Surface(
                shape = CircleShape,
                color = if (canSend) colors.electricBlue else colors.cardSurfaceElevated,
                contentColor = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(50.dp)
            ) {
                IconButton(
                    onClick = {
                        val toSend = inputText
                        inputText = ""
                        onSendPrompt(toSend)
                    },
                    enabled = canSend,
                    modifier = Modifier.testTag("tutor_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorBubble(
    message: TutorChatMessage,
    selectedOption: Int?,
    onSelectOption: (String, Int) -> Unit
) {
    val colors = MaterialTheme.quantColors
    val bubbleContainer = when {
        message.isFromUser -> MaterialTheme.colorScheme.secondaryContainer
        message.isError -> MaterialTheme.colorScheme.errorContainer
        else -> colors.cardSurface
    }
    val bubbleTextColor = when {
        message.isFromUser -> MaterialTheme.colorScheme.onSecondaryContainer
        message.isError -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val bubbleBorder = when {
        message.isFromUser -> colors.neonViolet.copy(alpha = 0.55f)
        message.isError -> colors.coral.copy(alpha = 0.55f)
        else -> colors.cardBorder
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (message.isFromUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 560.dp),
            shape = RoundedCornerShape(18.dp),
            color = bubbleContainer,
            contentColor = bubbleTextColor,
            border = BorderStroke(1.dp, bubbleBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = bubbleTextColor
                )
                message.practiceQuestion?.let { q ->
                    Spacer(Modifier.height(10.dp))
                    InteractivePracticeCard(
                        question = q,
                        selectedIndex = selectedOption,
                        onSelectOption = { idx -> onSelectOption(q.id, idx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InteractivePracticeCard(
    question: Question,
    selectedIndex: Int?,
    onSelectOption: (Int) -> Unit
) {
    val colors = MaterialTheme.quantColors
    var showHint by remember(question.id) { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentBorder = colors.electricBlue.copy(alpha = 0.45f)
    ) {
        Text(
            text = "${question.topic.displayName} • ${question.difficulty.label}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.cyberBlue
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = question.prompt,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        if (selectedIndex == null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (showHint) "Hint: ${question.hint}" else "Tap for Hint",
                style = MaterialTheme.typography.bodySmall,
                color = colors.amber,
                modifier = Modifier.clickable { showHint = !showHint }
            )
        }

        Spacer(Modifier.height(10.dp))
        question.options.forEachIndexed { idx, opt ->
            val answered = selectedIndex != null
            val isRight = idx == question.correctIndex
            val isChosen = idx == selectedIndex
            val border = when {
                !answered -> colors.cardBorder
                isRight -> colors.emerald
                isChosen -> colors.coral
                else -> colors.cardBorder.copy(alpha = 0.45f)
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable(enabled = !answered) { onSelectOption(idx) },
                shape = RoundedCornerShape(12.dp),
                color = when {
                    answered && isRight -> colors.emerald.copy(alpha = if (colors.isDark) 0.2f else 0.12f)
                    answered && isChosen -> colors.coral.copy(alpha = if (colors.isDark) 0.2f else 0.12f)
                    else -> colors.cardSurfaceElevated
                },
                contentColor = MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(1.dp, border)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (answered && isRight) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = colors.emerald, modifier = Modifier.size(18.dp))
                    } else if (answered && isChosen) {
                        Icon(Icons.Default.Close, contentDescription = "Incorrect", tint = colors.coral, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        if (selectedIndex != null) {
            Spacer(Modifier.height(8.dp))
            Text("Solution Steps:", style = MaterialTheme.typography.labelLarge, color = colors.electricBlue)
            question.solutionSteps.forEachIndexed { i, step ->
                Text(
                    text = "${i + 1}. $step",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
