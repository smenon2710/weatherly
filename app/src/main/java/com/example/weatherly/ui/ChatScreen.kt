package com.example.weatherly.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherly.util.precipWord
import com.example.weatherly.data.advice.AdviceIntent
import com.example.weatherly.data.advice.WeatherAdvisor
import com.example.weatherly.data.model.AnswerSource
import com.example.weatherly.data.model.ChatMessage
import com.example.weatherly.data.repository.AiAvailability
import com.example.weatherly.data.model.ChatRole
import com.example.weatherly.data.model.UnitSystem
import com.example.weatherly.data.model.WeatherData
import com.example.weatherly.ui.components.Amber
import com.example.weatherly.ui.components.AppBackground
import com.example.weatherly.ui.components.Coral
import com.example.weatherly.ui.components.Cyan
import com.example.weatherly.ui.components.Green
import com.example.weatherly.ui.components.Purple
import com.example.weatherly.ui.components.Teal
import com.example.weatherly.ui.components.TextPrimary
import com.example.weatherly.ui.components.TextSecondary
import com.example.weatherly.ui.components.WeatherGlyph

private data class Suggestion(val label: String, val question: String, val intent: AdviceIntent)

private val Suggestions = listOf(
    Suggestion("☂️ Umbrella?", "Should I carry an umbrella today?", AdviceIntent.UMBRELLA),
    Suggestion("🧥 Jacket?", "Do I need a jacket?", AdviceIntent.JACKET),
    Suggestion("🚶 Walk / jog", "Is it good for a walk or jog right now?", AdviceIntent.WALKING),
    Suggestion("🚗 Driving", "Is it safe for driving right now?", AdviceIntent.DRIVING),
    Suggestion("🥾 Hiking", "Is today a good day for hiking?", AdviceIntent.HIKING),
    Suggestion("👕 What to wear", "What should I wear today?", AdviceIntent.CLOTHING)
)

private fun suggestionTint(intent: AdviceIntent): Color = when (intent) {
    AdviceIntent.UMBRELLA -> Cyan
    AdviceIntent.JACKET   -> Purple
    AdviceIntent.WALKING  -> Green
    AdviceIntent.DRIVING  -> Amber
    AdviceIntent.HIKING   -> Teal
    AdviceIntent.CLOTHING -> Coral
}

@Composable
fun ChatScreen(
    weatherViewModel: WeatherViewModel,
    onBack: () -> Unit,
    chatViewModel: ChatViewModel = viewModel()
) {
    val weatherState by weatherViewModel.state.collectAsStateWithLifecycle()
    val units by weatherViewModel.units.collectAsStateWithLifecycle()
    val messages by chatViewModel.messages.collectAsStateWithLifecycle()
    val sending by chatViewModel.sending.collectAsStateWithLifecycle()
    val streamingText by chatViewModel.streamingText.collectAsStateWithLifecycle()
    val availability by chatViewModel.availability.collectAsStateWithLifecycle()

    val weather: WeatherData? = (weatherState as? WeatherUiState.Success)?.data

    var input by remember { mutableStateOf("") }

    BackHandler(onBack = onBack)

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, sending, streamingText.isNotEmpty()) {
        val count = messages.size + if (sending) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    fun submit(text: String) {
        chatViewModel.send(text, weather, units)
        input = ""
    }

    // Suggestion chips use the local rule engine; streaming simulates LLM-style output.
    fun answerLocally(s: Suggestion) {
        chatViewModel.sendLocal(s.intent, s.question, weather, units)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            ChatHeader(
                subtitle = weather?.locationName?.let { "Grounded in $it" }
                    ?: "Open the weather screen to load conditions",
                onBack = onBack,
                onNewChat = { chatViewModel.clear() }
            )
            if (weather != null) WeatherContextStrip(weather, units)

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item { EmptyState(availability = availability, onQueryClick = { input = it }) }
                }
                itemsIndexed(messages) { _, msg -> MessageBubble(msg) }
                if (sending) {
                    item {
                        if (streamingText.isNotEmpty()) StreamingBubble(streamingText)
                        else TypingBubble()
                    }
                }
            }

            SuggestionRow(enabled = !sending, onPick = { answerLocally(it) })

            InputBar(
                value = input,
                onValueChange = { input = it },
                onSend = { submit(input) },
                enabled = !sending
            )
        }
    }
}

@Composable
private fun WeatherContextStrip(weather: WeatherData, units: UnitSystem) {
    // The peak over the next 6 hours only, labelled as such: mixing in today's figure made it
    // disagree, unlabelled, with the weather screen's Today row (C1d).
    // Same function the local answers use for their "in the next 6 hours" figure (C3).
    val rainChance = WeatherAdvisor.rainNext6Hours(weather)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // No place name here: the header already says "Grounded in <place>", and at large text
        // sizes the name was squeezed down to its first letter ("T…" for Tokyo).
        WeatherGlyph(code = weather.currentIcon, isDay = weather.isDay, size = 16.dp, contentDescription = null)
        Text("${weather.currentTempC}${units.tempLabel}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        if (rainChance > 0) Text("·  ${rainChance}% ${precipWord(weather.daily.firstOrNull()?.snowfallSum)} in 6h", color = TextSecondary, fontSize = 13.sp)
        weather.uvIndex?.let { Text("·  UV $it", color = TextSecondary, fontSize = 13.sp) }
    }
}

@Composable
private fun ChatHeader(subtitle: String, onBack: () -> Unit, onNewChat: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Cyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ask SkySpeak", color = TextPrimary, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                }
                Text(subtitle, color = TextSecondary, fontSize = 12.sp)
            }
            IconButton(onClick = onNewChat) {
                Icon(Icons.Filled.Edit, contentDescription = "New chat", tint = TextSecondary)
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
    }
}

@Composable
private fun EmptyState(availability: AiAvailability, onQueryClick: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🌤️", fontSize = 44.sp)
        Spacer(Modifier.height(10.dp))
        Text("Ask me about your weather", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Tap a quick question below, or type your own.",
            color = TextSecondary, fontSize = 13.sp
        )
        Spacer(Modifier.height(20.dp))
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // "Packing for 4 days — what should I bring?" was removed 2026-12-11: the AI chat
            // didn't answer it correctly, and an example the app can't answer well shouldn't be
            // offered as one.
            listOf(
                "Best day this week for a long run?",
                "What should I wear today?"
            ).forEach { query ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onQueryClick(query) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("\"$query\"", color = TextSecondary, fontSize = 14.sp)
                }
            }
        }
        val note = when (availability) {
            AiAvailability.ON_DEVICE -> "AI answers run on this phone — what you type stays on it."
            AiAvailability.PREPARING -> "On-device AI is being set up on this phone. Quick questions work meanwhile."
            AiAvailability.OWN_KEY -> "AI answers use your OpenRouter key."
            AiAvailability.NONE -> "This phone has no on-device AI. Quick questions always work; add your own OpenRouter key in Settings for AI answers."
            AiAvailability.CHECKING -> null
        }
        if (note != null) {
            Spacer(Modifier.height(16.dp))
            Text(
                note,
                color = TextSecondary.copy(alpha = 0.60f),
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

/**
 * Minimal inline-markdown renderer: bold via **text** only. The system prompt already asks the
 * model to avoid markdown, but that's a soft instruction general-purpose models don't reliably
 * follow — this is the actual enforcement, since the chat screen has no other formatting path and
 * would otherwise show literal asterisks. Safe mid-stream: an unclosed ** (the closing pair
 * hasn't streamed in yet) is left as literal text rather than swallowed, so nothing is lost while
 * an emphasis span is still in flight.
 */
private fun renderChatText(raw: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < raw.length) {
        if (raw.startsWith("**", i)) {
            val end = raw.indexOf("**", i + 2)
            if (end != -1 && end > i + 2) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(raw.substring(i + 2, end))
                }
                i = end + 2
                continue
            }
        }
        append(raw[i])
        i++
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage) {
    val isUser = msg.role == ChatRole.USER
    val bubbleColor = when {
        msg.isError -> Coral.copy(alpha = 0.14f)
        isUser -> Cyan
        else -> MaterialTheme.colorScheme.surface
    }
    val textColor = when {
        msg.isError -> Coral
        isUser -> Color.White
        else -> TextPrimary
    }
    val shape = RoundedCornerShape(
        topStart = 18.dp, topEnd = 18.dp,
        bottomStart = if (isUser) 18.dp else 4.dp,
        bottomEnd = if (isUser) 4.dp else 18.dp
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Text(
            text = renderChatText(msg.text),
            color = textColor,
            fontSize = 15.sp,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(shape)
                .background(bubbleColor)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )
        val sourceLabel = when (msg.source) {
            AnswerSource.ON_DEVICE -> "On-device AI"
            AnswerSource.OPENROUTER -> "OpenRouter"
            null -> null
        }
        if (sourceLabel != null) {
            Text(
                sourceLabel,
                color = TextSecondary.copy(alpha = 0.7f),
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 6.dp, top = 3.dp)
            )
        }
    }
}

@Composable
private fun StreamingBubble(text: String) {
    val transition = rememberInfiniteTransition(label = "cursor")
    val cursorAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 530, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink"
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Text(
            text = buildAnnotatedString {
                append(renderChatText(text))
                withStyle(SpanStyle(color = Cyan.copy(alpha = cursorAlpha))) { append("│") }
            },
            color = TextPrimary,
            fontSize = 15.sp,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp, topEnd = 18.dp,
                        bottomStart = 4.dp, bottomEnd = 18.dp
                    )
                )
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun TypingBubble() {
    Row(horizontalArrangement = Arrangement.Start, modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            CircularProgressIndicator(
                color = Cyan,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text("Thinking…", color = TextSecondary, fontSize = 14.sp)
        }
    }
}

@Composable
private fun SuggestionRow(enabled: Boolean, onPick: (Suggestion) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Suggestions) { s ->
            val tint = suggestionTint(s.intent)
            AssistChip(
                onClick = { onPick(s) },
                enabled = enabled,
                label = { Text(s.label) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = tint.copy(alpha = 0.14f),
                    labelColor = TextPrimary
                )
            )
        }
    }
}

@Composable
private fun InputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    enabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Ask about the weather…") },
            maxLines = 4,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { if (enabled) onSend() })
        )
        Spacer(Modifier.width(8.dp))
        val canSend = enabled && value.isNotBlank()
        IconButton(
            onClick = onSend,
            enabled = canSend,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(50))
                .background(if (canSend) Cyan else Cyan.copy(alpha = 0.4f))
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
        }
    }
}
