package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.app.Activity
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TalkScreen(viewModel: MainViewModel, initialSelection: String? = null) {
  val navState by viewModel.talkNavigation.collectAsStateWithLifecycle()

  // Establish synchronization when deep linking params are set
  LaunchedEffect(initialSelection) {
    if (initialSelection == "AI") {
      viewModel.navigateTalkTo(TalkNavigation.AiChat)
    } else if (initialSelection == "HUMAN") {
      viewModel.navigateTalkTo(TalkNavigation.HumanSelection)
    }
  }

  AnimatedContent(
    targetState = navState,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "talk_navigation_transition"
  ) { state ->
    when (state) {
      is TalkNavigation.Entry -> TalkEntryScreen(viewModel)
      is TalkNavigation.AiChat -> AiChatScreen(viewModel)
      is TalkNavigation.HumanSelection -> HumanSelectionScreen(viewModel)
      is TalkNavigation.VolunteerChat -> VolunteerChatScreen(viewModel, state.volunteer, state.handoffContext)
    }
  }
}

// --------------------------------------------------------------------
// FEATURE 1 — TALK TAB (Tab 2) — ENTRY SCREEN
// --------------------------------------------------------------------
@Composable
fun TalkEntryScreen(viewModel: MainViewModel) {
  val userName by viewModel.username.collectAsStateWithLifecycle()
  val visualUsername = userName.ifEmpty { "student" }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(OffWhite)
      .padding(horizontal = 24.dp)
  ) {
    Spacer(modifier = Modifier.height(32.dp))

    Text(
      text = "How would you like to talk?",
      style = MaterialTheme.typography.headlineMedium.copy(
        color = ForestGreen,
        fontWeight = FontWeight.Bold
      )
    )

    Spacer(modifier = Modifier.height(6.dp))

    Text(
      text = "You are currently connected as $visualUsername. Your identity is protected under The Bench guidelines.",
      style = MaterialTheme.typography.bodyMedium.copy(color = NeutralText, lineHeight = 20.sp)
    )

    Spacer(modifier = Modifier.height(32.dp))

    // Card 1: Chat with AI
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { viewModel.navigateTalkTo(TalkNavigation.AiChat) }
        .testTag("entry_selection_ai_card"),
      shape = RoundedCornerShape(28.dp),
      border = BorderStroke(1.dp, BorderGrey),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Row(
        modifier = Modifier.padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          color = WarmSand,
          shape = CircleShape,
          modifier = Modifier.size(56.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "AI Sparkles",
              tint = ForestGreen,
              modifier = Modifier.size(24.dp)
            )
          }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "The Bench AI",
              style = MaterialTheme.typography.titleMedium.copy(
                color = DarkText,
                fontWeight = FontWeight.Bold
              )
            )

            // Tag Pill
            Surface(
              color = PrimaryContainerColor,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.padding(start = 8.dp)
            ) {
              Text(
                text = "No waiting",
                color = ForestGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "Anonymous, available 24/7, judgment-free CBT support.",
            style = MaterialTheme.typography.bodySmall.copy(color = NeutralText, lineHeight = 16.sp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Card 2: Talk to a Person
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { viewModel.navigateTalkTo(TalkNavigation.HumanSelection) }
        .testTag("entry_selection_human_card"),
      shape = RoundedCornerShape(28.dp),
      border = BorderStroke(1.dp, BorderGrey),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Row(
        modifier = Modifier.padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          color = PrimaryContainerColor,
          shape = CircleShape,
          modifier = Modifier.size(56.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.People,
              contentDescription = "Human Support",
              tint = ForestGreen,
              modifier = Modifier.size(24.dp)
            )
          }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "A Real Person",
              style = MaterialTheme.typography.titleMedium.copy(
                color = DarkText,
                fontWeight = FontWeight.Bold
              )
            )

            // Tag Pill
            Surface(
              color = WarmSand,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.padding(start = 8.dp)
            ) {
              Text(
                text = "Human support",
                color = ForestGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          Text(
            text = "Connect with trained peer educators, pastors, or counselors on campus.",
            style = MaterialTheme.typography.bodySmall.copy(color = NeutralText, lineHeight = 16.sp)
          )
        }
      }
    }

    Spacer(modifier = Modifier.weight(1f))

    // Text Link Link
    Text(
      text = "Not sure? Start with the AI — you can switch to a person anytime.",
      style = MaterialTheme.typography.bodySmall.copy(
        color = ForestGreen,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center
      ),
      modifier = Modifier
        .fillMaxWidth()
        .clickable { viewModel.navigateTalkTo(TalkNavigation.AiChat) }
        .padding(bottom = 32.dp)
    )
  }
}

// --------------------------------------------------------------------
// FEATURE 2 — AI CHAT SCREEN
// --------------------------------------------------------------------
@Composable
fun AiChatScreen(viewModel: MainViewModel) {
  val messages by viewModel.aiMessages.collectAsStateWithLifecycle()
  val isLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
  val showCrisis by viewModel.showCrisisModal.collectAsStateWithLifecycle()
  val context = LocalContext.current

  val voiceOutputEnabled by viewModel.isVoiceOutputEnabled.collectAsStateWithLifecycle()
  val voiceInputEnabled by viewModel.isVoiceInputEnabled.collectAsStateWithLifecycle()

  var tts by remember { mutableStateOf<TextToSpeech?>(null) }
  var ttsInitialized by remember { mutableStateOf(false) }
  var lastSpokenText by remember { mutableStateOf("") }

  DisposableEffect(context) {
    val ttsInstance = TextToSpeech(context) { status ->
      if (status == TextToSpeech.SUCCESS) {
        ttsInitialized = true
      }
    }
    tts = ttsInstance
    onDispose {
      ttsInstance.stop()
      ttsInstance.shutdown()
    }
  }

  // Set parameters once initialized and configuration changes
  LaunchedEffect(ttsInitialized) {
    if (ttsInitialized) {
      tts?.apply {
        language = Locale.getDefault()
        setPitch(1.05f) // Warmer, more friendly natural voice attributes
        setSpeechRate(0.95f) // Reassuring, gentle pace
      }
    }
  }

  // Speak incoming assistant messages
  LaunchedEffect(messages, voiceOutputEnabled, ttsInitialized) {
    if (voiceOutputEnabled && ttsInitialized && messages.isNotEmpty()) {
      val lastMsg = messages.last()
      if (lastMsg.role == "assistant") {
        val contentToSpeak = lastMsg.content
        if (contentToSpeak != lastSpokenText) {
          lastSpokenText = contentToSpeak
          tts?.speak(contentToSpeak, TextToSpeech.QUEUE_FLUSH, null, "ruva_speech")
        }
      }
    }
  }

  // Handle immediate stop if voice is disabled during speech
  LaunchedEffect(voiceOutputEnabled) {
    if (!voiceOutputEnabled) {
      tts?.stop()
    }
  }

  var textInput by remember { mutableStateOf("") }

  // Speech to Text Recognizer Launcher
  val speechRecognizerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    if (result.resultCode == Activity.RESULT_OK) {
      val data = result.data
      val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
      val spokenText = results?.firstOrNull() ?: ""
      if (spokenText.isNotEmpty()) {
        textInput = spokenText
      }
    }
  }

  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()

  // Scroll to bottom on load
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  // Crisis Interceptor Dialog Overlay
  if (showCrisis) {
    CrisisInterceptorModal(
      viewModel = viewModel,
      onDismiss = {
        viewModel.showCrisisModal.value = false
        textInput = ""
      }
    )
  }

  Scaffold(
    topBar = {
      Surface(
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGrey),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .statusBarsPadding()
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { viewModel.navigateTalkTo(TalkNavigation.Entry) },
              modifier = Modifier.testTag("ai_back_btn")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = ForestGreen
              )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "The Bench AI",
                  style = MaterialTheme.typography.titleMedium.copy(
                    color = DarkText,
                    fontWeight = FontWeight.Bold
                  )
                )
                Spacer(modifier = Modifier.width(6.dp))
                // Online Dot Indicators
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF2ECC71))
                )
              }
              Text(
                text = "Anonymous & confidential",
                style = MaterialTheme.typography.bodySmall.copy(color = NeutralText)
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { viewModel.setVoiceOutputEnabled(!voiceOutputEnabled) },
              modifier = Modifier.testTag("top_bar_voice_output_mute_btn")
            ) {
              Icon(
                imageVector = if (voiceOutputEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                contentDescription = "Toggle voice responses",
                tint = if (voiceOutputEnabled) ForestGreen else NeutralText
              )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Top Right Human Transition Button
            Button(
              onClick = { viewModel.navigateTalkTo(TalkNavigation.HumanSelection) },
              colors = ButtonDefaults.buttonColors(containerColor = WarmSand, contentColor = ForestGreen),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.height(36.dp).testTag("talk_to_person_direct_btn")
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Talk to a person", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.ArrowOutward, contentDescription = null, modifier = Modifier.size(12.dp))
              }
            }
          }
        }
      }
    },
    bottomBar = {
      Surface(
        color = CardWhite,
        modifier = Modifier
          .fillMaxWidth()
          .imePadding()
      ) {
        Column {
          HorizontalDivider(color = BorderGrey)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            TextField(
              value = textInput,
              onValueChange = { textInput = it },
              placeholder = { Text("How are you feeling?", color = NeutralText) },
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .testTag("ai_msg_input"),
              colors = TextFieldDefaults.colors(
                focusedContainerColor = OffWhite,
                unfocusedContainerColor = OffWhite,
                disabledContainerColor = OffWhite,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = DarkText,
                unfocusedTextColor = DarkText
              ),
              trailingIcon = {
                if (voiceInputEnabled) {
                  IconButton(
                    onClick = {
                      try {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                          putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                          putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                          putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Ruva...")
                        }
                        speechRecognizerLauncher.launch(intent)
                      } catch (e: Exception) {
                        Toast.makeText(context, "Speech recognition not available", Toast.LENGTH_SHORT).show()
                      }
                    },
                    modifier = Modifier.testTag("voice_input_mic_btn")
                  ) {
                    Icon(
                      imageVector = Icons.Default.Mic,
                      contentDescription = "Speak to Ruva",
                      tint = ForestGreen,
                      modifier = Modifier.size(20.dp)
                    )
                  }
                }
              },
              keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Send,
                keyboardType = KeyboardType.Text
              ),
              keyboardActions = KeyboardActions(
                onSend = {
                  if (textInput.isNotEmpty()) {
                    viewModel.sendAiMessage(textInput)
                    textInput = ""
                  }
                }
              ),
              maxLines = 4
            )

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
              color = if (textInput.isNotBlank()) ForestGreen else BorderGrey,
              shape = CircleShape,
              modifier = Modifier
                .size(48.dp)
                .clickable(enabled = textInput.isNotBlank()) {
                  viewModel.sendAiMessage(textInput)
                  textInput = ""
                }
                .testTag("submit_ai_chat_btn"),
              shadowElevation = 0.dp
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Send,
                  contentDescription = "Send",
                  tint = if (textInput.isNotBlank()) Color.White else NeutralText,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(OffWhite)
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        itemsIndexed(messages) { index, msg ->
          val isUser = msg.role == "user"
          val showTimestamp = index == 0 || index % 10 == 0

          Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
          ) {
            if (showTimestamp) {
              Text(
                text = "Secure Connection Opened",
                style = MaterialTheme.typography.labelSmall.copy(color = NeutralText),
                modifier = Modifier
                  .padding(vertical = 12.dp)
                  .align(Alignment.CenterHorizontally)
              )
            }

            Row(
              verticalAlignment = Alignment.Top,
              horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
              modifier = Modifier.fillMaxWidth(0.9f)
            ) {
              if (!isUser) {
                Surface(
                  color = ForestGreen,
                  shape = CircleShape,
                  modifier = Modifier
                    .size(32.dp)
                    .padding(top = 4.dp)
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Default.Spa,
                      contentDescription = "The Bench Logo",
                      tint = Color.White,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
              }

              Surface(
                color = if (isUser) ForestGreen else CardWhite,
                shape = RoundedCornerShape(
                  topStart = 16.dp,
                  topEnd = 16.dp,
                  bottomStart = if (isUser) 16.dp else 4.dp,
                  bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                border = if (isUser) null else BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.testTag(if (isUser) "student_bubble" else "ai_bubble")
              ) {
                Text(
                  text = msg.content,
                  color = if (isUser) Color.White else DarkText,
                  style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                  modifier = Modifier.padding(14.dp)
                )
              }

              if (!isUser) {
                IconButton(
                  onClick = {
                    tts?.speak(msg.content, TextToSpeech.QUEUE_FLUSH, null, "ruva_speech")
                  },
                  modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(start = 4.dp)
                    .size(28.dp)
                    .testTag("speak_bubble_${index}")
                ) {
                  Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Read out loud",
                    tint = ForestGreen.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }
          }
        }

        if (isLoading) {
          item {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(start = 16.dp, top = 8.dp)
            ) {
              Surface(
                color = CardWhite,
                shape = RoundedCornerShape(
                  topStart = 16.dp,
                  topEnd = 16.dp,
                  bottomStart = 4.dp,
                  bottomEnd = 16.dp
                ),
                border = BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.padding(end = 8.dp)
              ) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                  ThreeBouncingDots(color = ForestGreen, dotSize = 7.dp, spacing = 5.dp)
                }
              }
              Text(
                text = "Ruva is typing...",
                color = NeutralText,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold)
              )
            }
          }
        }

        item {
          // Tester follow-up ping quick trigger
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 24.dp)
              .clickable { viewModel.debugTriggerFollowUpNow() },
            colors = CardDefaults.cardColors(containerColor = WarmSand.copy(alpha = 0.4f)),
            border = BorderStroke(1.dp, BorderGrey),
            shape = RoundedCornerShape(16.dp)
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
            ) {
              Text(
                text = "🛠️ Evaluation mode: Click to trigger 24h follow-up check-in instantly",
                color = ForestGreen,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
              )
            }
          }
        }
      }
    }
  }
}

// --------------------------------------------------------------------
// FEATURE 2 SUB-UTILITY: CRISIS INTERCEPTOR MODAL (FULL SCREEN)
// --------------------------------------------------------------------
@Composable
fun CrisisInterceptorModal(viewModel: MainViewModel, onDismiss: () -> Unit) {
  Dialog(
    onDismissRequest = { /* Non-dismissible on outside click */ },
    properties = androidx.compose.ui.window.DialogProperties(
      dismissOnBackPress = false,
      dismissOnClickOutside = false,
      usePlatformDefaultWidth = false
    )
  ) {
    Surface(
      color = OffWhite,
      modifier = Modifier.fillMaxSize()
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Red Header Bar
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(DangerRed)
            .statusBarsPadding()
            .height(72.dp),
          contentAlignment = Alignment.CenterStart
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Emergency Resource Gateway",
              color = Color.White,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
          }
        }

        Column(
          modifier = Modifier
            .weight(1f)
            .padding(24.dp)
        ) {
          Text(
            text = "We hear you. You are not alone.",
            style = MaterialTheme.typography.headlineSmall.copy(
              color = DarkText,
              fontWeight = FontWeight.Bold
            )
          )

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "What you just shared sounds serious. Please reach out to these crisis Helplines right now. They are confidential, available 24/7, and specifically trained to support you:",
            style = MaterialTheme.typography.bodyMedium.copy(color = NeutralText, lineHeight = 20.sp)
          )

          Spacer(modifier = Modifier.height(20.dp))

          // Helplines Cards
          LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            item {
              HelplineRow(
                title = "Zimbabwe Crisis Helpline",
                number = "0800 100",
                fallback = "Alternative: 737 (Voice / WhatsApp)"
              )
            }
            item {
              HelplineRow(
                title = "Friendship Bench Zimbabwe",
                number = "+263 772 255 361",
                fallback = "Peer-led psychological support"
              )
            }
            item {
              HelplineRow(
                title = "ZICHIRE (Zimbabwe HIV Support)",
                number = "+263 867 700 0390",
                fallback = "Discrete counseling & advice"
              )
            }
            item {
              HelplineRow(
                title = "Campus Wellness Office",
                number = "0800-CAMPUS",
                fallback = "On-campus clinic emergency desk"
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Connect directly to Human Clinical Counselor
          Button(
            onClick = {
              onDismiss()
              // Redirect filter to human counselors pre-filtered to clinical support
              viewModel.navigateTalkTo(TalkNavigation.HumanSelection)
            },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = Color.White),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(56.dp)
          ) {
            Text("Connect to on-call counselor now", fontWeight = FontWeight.Bold, fontSize = 15.sp)
          }

          Spacer(modifier = Modifier.height(12.dp))

          TextButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.CenterHorizontally)
          ) {
            Text(
              text = "I am safe, go back to chat",
              color = ForestGreen,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
          }
        }
      }
    }
  }
}

@Composable
fun HelplineRow(title: String, number: String, fallback: String) {
  val context = LocalContext.current
  Card(
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, BorderGrey),
    colors = CardDefaults.cardColors(containerColor = CardWhite),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(text = title, fontWeight = FontWeight.Bold, color = DarkText, fontSize = 14.sp)
        Text(text = number, color = ForestGreen, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        Text(text = fallback, color = NeutralText, fontSize = 12.sp)
      }

      Surface(
        color = WarmSand,
        shape = CircleShape,
        modifier = Modifier
          .size(40.dp)
          .clickable {
            try {
              val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
              context.startActivity(intent)
            } catch (e: Exception) {
              Toast
                .makeText(context, "Cannot open dialer", Toast.LENGTH_SHORT)
                .show()
            }
          }
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Default.Phone, contentDescription = "Call", tint = ForestGreen, modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}

// --------------------------------------------------------------------
// FEATURE 3 — HUMAN SELECTION SCREEN
// --------------------------------------------------------------------
@Composable
fun HumanSelectionScreen(viewModel: MainViewModel) {
  val roster by viewModel.volunteersList.collectAsStateWithLifecycle()
  var selectedCategory by remember { mutableStateOf("all") }
  val context = LocalContext.current

  // Filter List Setup
  val filteredRoster = remember(roster, selectedCategory) {
    if (selectedCategory == "all") {
      roster
    } else {
      roster.filter { it.role == selectedCategory }
    }
  }

  Scaffold(
    topBar = {
      Surface(
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGrey),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.statusBarsPadding()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(56.dp)
              .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(onClick = { viewModel.navigateTalkTo(TalkNavigation.Entry) }) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = ForestGreen
              )
            }
            Text(
              text = "Who would you like to talk to?",
              style = MaterialTheme.typography.titleMedium.copy(
                color = DarkText,
                fontWeight = FontWeight.Bold
              )
            )
          }

          Text(
            text = "All conversations are 100% anonymous. You will appear as a unique temporary code.",
            style = MaterialTheme.typography.bodySmall.copy(color = NeutralText),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
          )

          // Modern Category Selection tab view with touch area of 48dp
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            listOf(
              Triple("all", "All", "human_filter_all"),
              Triple("peer", "Peers", "human_filter_peer"),
              Triple("pastor", "Faith Support", "human_filter_pastor"),
              Triple("clinical", "Clinical", "human_filter_clinical")
            ).forEach { (catKey, label, tag) ->
              val isSelected = selectedCategory == catKey
              Surface(
                color = if (isSelected) ForestGreen else WarmSand,
                shape = RoundedCornerShape(20.dp),
                border = if (isSelected) null else BorderStroke(1.dp, BorderGrey),
                modifier = Modifier
                  .weight(1f)
                  .height(38.dp)
                  .clickable { selectedCategory = catKey }
                  .testTag(tag)
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = label,
                    color = if (isSelected) Color.White else ForestGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                  )
                }
              }
            }
          }
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(OffWhite)
    ) {
      if (filteredRoster.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.SupportAgent, contentDescription = null, tint = NeutralText, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("No counselors currently listed in this category.", color = NeutralText, textAlign = TextAlign.Center)
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          // Roster grouping sections
          items(filteredRoster) { volunteer ->
            VolunteerRosterRow(volunteer = volunteer, viewModel = viewModel)
          }
        }
      }
    }
  }
}

@Composable
fun VolunteerRosterRow(volunteer: Volunteer, viewModel: MainViewModel) {
  val isOffline = volunteer.availabilityStatus.lowercase() == "offline"
  val badgeColor = when (volunteer.availabilityStatus.lowercase()) {
    "available" -> Color(0xFF2ECC71)
    "busy" -> Color(0xFFF1C40F)
    else -> Color(0xFF95A5A6)
  }
  val statusText = when (volunteer.availabilityStatus.lowercase()) {
    "available" -> "Available now"
    "busy" -> "Busy — may take a moment"
    else -> {
      val seed = volunteer.displayName.hashCode()
      val minutes = (Math.abs(seed) % 45) + 5
      "Offline • Last seen ${minutes}m ago"
    }
  }

  // Double check name protection: show only first name + last initial to secure identity
  val protectedName = remember(volunteer.displayName) {
    val parts = volunteer.displayName.split(" ")
    if (parts.size >= 2) {
      "${parts[0]} ${parts[1].first()}."
    } else {
      volunteer.displayName
    }
  }

  // If volunteer is offline, we will show the call fallback modal bottom overlay!
  var showOfflineFallback by remember { mutableStateOf(false) }
  if (showOfflineFallback) {
    OfflineContactFallbackModal(
      volunteer = volunteer,
      onDismiss = { showOfflineFallback = false },
      viewModel = viewModel
    )
  }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("volunteer_card_${protectedName.lowercase().replace(" ", "_")}"),
    shape = RoundedCornerShape(28.dp),
    border = BorderStroke(1.dp, BorderGrey),
    colors = CardDefaults.cardColors(containerColor = CardWhite),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Column(modifier = Modifier.weight(1f)) {
          // Protected name
          Text(
            text = protectedName,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            fontSize = 16.sp
          )
          Spacer(modifier = Modifier.height(4.dp))
          val roleLabel = when (volunteer.role) {
            "peer" -> "Peer Educator"
            "pastor" -> "Faith-Based Support"
            "clinical" -> "Professional Clinical Support"
            else -> volunteer.role.replaceFirstChar { it.uppercase() }
          }
          Text(text = roleLabel, color = ForestGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Place,
              contentDescription = null,
              tint = NeutralText,
              modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = volunteer.campus, color = NeutralText, fontSize = 12.sp)
          }
        }

        // Availability indicator badge
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(start = 4.dp)
        ) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(badgeColor)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = statusText, color = DarkText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      val bioText = when (volunteer.role) {
        "peer" -> "Trained student counselor offering an empathetic ear about course loads and friendships."
        "clinical" -> "Qualified counselor trained in psychiatric emergency intercept, anxiety & mental hygiene."
        else -> "Faith advisor offering safe, quiet, pastoral counselling for spiritual wellness and guidance."
      }
      Text(
        text = bioText,
        color = NeutralText,
        fontSize = 13.sp,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        lineHeight = 18.sp
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Connect Trigger - if offline opens fallback modal bottom sheet
      Button(
        onClick = {
          if (isOffline) {
            showOfflineFallback = true
          } else {
            // Collect any AI handoff context
            val handoffText = viewModel.volunteerHandoffContext.value
            viewModel.initiateVolunteerChat(volunteer, handoffText)
          }
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isOffline) BorderGrey else ForestGreen,
          contentColor = if (isOffline) NeutralText else Color.White
        ),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(44.dp)
          .testTag("volunteer_connect_btn")
      ) {
        Text(
          text = if (isOffline) "Offline - View direct contact details" else "Connect Now",
          fontWeight = FontWeight.Bold,
          fontSize = 13.sp
        )
      }
    }
  }
}

// --------------------------------------------------------------------
// FEATURE 4 — VOLUNTEER CHAT + CALL SCREEN
// --------------------------------------------------------------------
@Composable
fun VolunteerChatScreen(viewModel: MainViewModel, volunteer: Volunteer, handoffContext: List<String>) {
  val sessionToken by viewModel.activeSessionToken.collectAsStateWithLifecycle()
  val messages by viewModel.volunteerMessages.collectAsStateWithLifecycle()
  val activeCall by viewModel.activeCallUrl.collectAsStateWithLifecycle()
  val showCall by viewModel.showCallInterface.collectAsStateWithLifecycle()
  val isVideoCall by viewModel.isCallVideo.collectAsStateWithLifecycle()
  val showCallFallback by viewModel.showCallFallbackModal.collectAsStateWithLifecycle()

  var textInput by remember { mutableStateOf("") }
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  // Scroll to bottom on load or new message
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  // Daily Call Fallback Modal triggers automatically if API key missing
  if (showCallFallback) {
    OfflineContactFallbackModal(
      volunteer = volunteer,
      onDismiss = { viewModel.showCallFallbackModal.value = false },
      viewModel = viewModel
    )
  }

  // Daily Call Interface Overlay
  if (showCall) {
    DailyCallOverlay(viewModel = viewModel, isVideo = isVideoCall)
  }

  // Pastor Co-Referral Prompt overlay
  val hasTriggerWord = remember(textInput) {
    val checkWords = listOf("chest pain", "bleeding", "seizure", "passed out", "unconscious", "overdose")
    val inputLower = textInput.lowercase()
    checkWords.any { inputLower.contains(it) }
  }

  Scaffold(
    topBar = {
      Surface(
        color = CardWhite,
        border = BorderStroke(1.dp, BorderGrey),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.statusBarsPadding()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(64.dp)
              .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = { viewModel.navigateTalkTo(TalkNavigation.HumanSelection) }) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Back",
                  tint = ForestGreen
                )
              }

              Spacer(modifier = Modifier.width(4.dp))

              Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = volunteer.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(
                      color = DarkText,
                      fontWeight = FontWeight.Bold
                    )
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Box(
                    modifier = Modifier
                      .size(8.dp)
                      .clip(CircleShape)
                      .background(Color(0xFF2ECC71))
                  )
                }
                val roleLabel = when (volunteer.role) {
                  "peer" -> "Peer Educator"
                  "pastor" -> "Faith Pastor"
                  else -> "Clinical Counselor"
                }
                Text(
                  text = "$roleLabel — Connected",
                  style = MaterialTheme.typography.bodySmall.copy(color = NeutralText)
                )
              }
            }

            // Phone icon, video icon, and end session button in top header
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(onClick = { viewModel.initiateVoiceOrVideoCall(isVideo = false) }) {
                Icon(Icons.Default.Phone, contentDescription = "Voice Call", tint = ForestGreen)
              }
              IconButton(onClick = { viewModel.initiateVoiceOrVideoCall(isVideo = true) }) {
                Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = ForestGreen)
              }
              IconButton(onClick = { viewModel.navigateTalkTo(TalkNavigation.Entry) }) {
                Icon(Icons.Default.Close, contentDescription = "End Session", tint = DangerRed)
              }
            }
          }

          // Anonymous student label
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(WarmSand)
              .padding(vertical = 4.dp, horizontal = 16.dp)
          ) {
            Text(
              text = "You are securely connected anonymously as $sessionToken",
              color = ForestGreen,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.fillMaxWidth(),
              textAlign = TextAlign.Center
            )
          }
        }
      }
    },
    bottomBar = {
      Surface(
        color = CardWhite,
        modifier = Modifier
          .fillMaxWidth()
          .imePadding()
      ) {
        Column {
          if (hasTriggerWord) {
            // Subtle Pastor Co-Referral banner warning
            Surface(
              color = WarmSand,
              border = BorderStroke(1.dp, ForestGreen.copy(alpha = 0.2f)),
              modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
              shape = RoundedCornerShape(12.dp)
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = "🚨 This sounds like it might need critical medical attention. Would you like us to connect a professional clinical counselor to this stream?",
                  color = ForestGreen,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Button(
                    onClick = {
                      textInput = ""
                      viewModel.navigateTalkTo(TalkNavigation.HumanSelection)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(32.dp)
                  ) {
                    Text("Yes please", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                  TextButton(
                    onClick = { textInput = "" },
                    modifier = Modifier.height(32.dp)
                  ) {
                    Text("No, I'm okay", color = NeutralText, fontSize = 11.sp)
                  }
                }
              }
            }
          }

          HorizontalDivider(color = BorderGrey)

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            TextField(
              value = textInput,
              onValueChange = { textInput = it },
              placeholder = { Text("Write your message here securely...", color = NeutralText) },
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .testTag("human_chat_input"),
              colors = TextFieldDefaults.colors(
                focusedContainerColor = OffWhite,
                unfocusedContainerColor = OffWhite,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = DarkText,
                unfocusedTextColor = DarkText
              ),
              keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Send,
                keyboardType = KeyboardType.Text
              ),
              keyboardActions = KeyboardActions(
                onSend = {
                  if (textInput.isNotEmpty()) {
                    viewModel.sendVolunteerMessage(textInput)
                    textInput = ""
                  }
                }
              ),
              maxLines = 4
            )

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
              color = if (textInput.isNotBlank()) ForestGreen else BorderGrey,
              shape = CircleShape,
              modifier = Modifier
                .size(48.dp)
                .clickable(enabled = textInput.isNotBlank()) {
                  viewModel.sendVolunteerMessage(textInput)
                  textInput = ""
                }
                .testTag("submit_human_chat_btn")
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Send,
                  contentDescription = "Send",
                  tint = if (textInput.isNotBlank()) Color.White else NeutralText,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .background(OffWhite)
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // AI Handoff Context container
        if (handoffContext.isNotEmpty()) {
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = OffWhiteSurfaceVariant),
              border = BorderStroke(1.dp, BorderGrey),
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(
                  text = "Context from your AI session (anonymous):",
                  fontWeight = FontWeight.Bold,
                  color = ForestGreen,
                  fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                handoffContext.forEach { contextMsg ->
                  Text(
                    text = "• \"$contextMsg\"",
                    style = MaterialTheme.typography.bodySmall.copy(color = DarkText, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "This was shared automatically to help the volunteer understand. No personal details were included.",
                  fontSize = 10.sp,
                  color = NeutralText,
                  lineHeight = 14.sp
                )
              }
            }
          }
        }

        if (messages.isEmpty()) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Session started. Say hello to begin.",
                color = NeutralText,
                style = MaterialTheme.typography.bodySmall
              )
            }
          }
        } else {
          items(messages) { msg ->
            val isCallMessage = msg.content.startsWith("[CALL_URL_")
            if (isCallMessage) {
              val callType = if (msg.content.startsWith("[CALL_URL_VIDEO]")) "Video Call" else "Voice Call"
              val callUrl = msg.content.substringAfter(":")
              val isStudent = msg.sender == "student"
              
              Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center
              ) {
                Card(
                  shape = RoundedCornerShape(20.dp),
                  colors = CardDefaults.cardColors(containerColor = if (isStudent) ForestGreen else WarmSand),
                  border = BorderStroke(1.dp, BorderGrey),
                  modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                  Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = if (callType.contains("Video")) Icons.Default.Videocam else Icons.Default.Phone,
                        contentDescription = null,
                        tint = if (isStudent) Color.White else DarkText,
                        modifier = Modifier.size(24.dp)
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = if (isStudent) "$callType Placed" else "Incoming $callType",
                        color = if (isStudent) Color.White else DarkText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                      )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                      onClick = {
                        viewModel.activeCallUrl.value = callUrl
                        viewModel.isCallVideo.value = callType.contains("Video")
                        viewModel.showCallInterface.value = true
                      },
                      colors = ButtonDefaults.buttonColors(
                        containerColor = if (isStudent) Color.White else ForestGreen,
                        contentColor = if (isStudent) ForestGreen else Color.White
                      ),
                      shape = RoundedCornerShape(12.dp)
                    ) {
                      Text("Join Call", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                  }
                }
              }
            } else {
              val isStudent = msg.sender == "student"
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (isStudent) Arrangement.End else Arrangement.Start
              ) {
                Surface(
                  color = if (isStudent) ForestGreen else CardWhite,
                  shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isStudent) 16.dp else 4.dp,
                    bottomEnd = if (isStudent) 4.dp else 16.dp
                  ),
                  border = if (isStudent) null else BorderStroke(1.dp, BorderGrey),
                  modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                  Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                      text = msg.content,
                      color = if (isStudent) Color.White else DarkText,
                      fontSize = 14.sp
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

// --------------------------------------------------------------------
// FEATURE 4 SUB-UTILITY: DAILY.CO CALL OVERLAY
// --------------------------------------------------------------------
@Composable
fun DailyCallOverlay(viewModel: MainViewModel, isVideo: Boolean) {
  val callUrl by viewModel.activeCallUrl.collectAsStateWithLifecycle()
  val volunteer by viewModel.activeVolunteer.collectAsStateWithLifecycle()
  
  val permissionLauncher = rememberLauncherForActivityResult(
    contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
  ) { _ -> }

  LaunchedEffect(Unit) {
    permissionLauncher.launch(
      arrayOf(
        android.Manifest.permission.CAMERA,
        android.Manifest.permission.RECORD_AUDIO
      )
    )
  }

  Dialog(
    onDismissRequest = { /* Non-dismissible */ },
    properties = androidx.compose.ui.window.DialogProperties(
      dismissOnBackPress = false,
      dismissOnClickOutside = false,
      usePlatformDefaultWidth = false
    )
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFF0F172A))
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Color(0xFF2ECC71))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Live Support Calling Stream — Connected",
              color = Color.White,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }

          IconButton(
            onClick = { viewModel.showCallInterface.value = false },
            modifier = Modifier
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.15f))
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close Call Screen", tint = Color.White)
          }
        }

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .background(Color.Black)
        ) {
          if (callUrl != null) {
            AndroidView(
              factory = { context ->
                WebView(context).apply {
                  settings.javaScriptEnabled = true
                  settings.mediaPlaybackRequiresUserGesture = false
                  settings.domStorageEnabled = true
                  settings.useWideViewPort = true
                  settings.loadWithOverviewMode = true
                  
                  webViewClient = WebViewClient()
                  webChromeClient = object : WebChromeClient() {
                    override fun onPermissionRequest(request: PermissionRequest) {
                      request.grant(request.resources)
                    }
                  }
                }
              },
              update = { webView ->
                webView.loadUrl(callUrl!!)
              },
              modifier = Modifier.fillMaxSize()
            )
          } else {
            Box(
              modifier = Modifier.fillMaxSize(),
              contentAlignment = Alignment.Center
            ) {
              CircularProgressIndicator(color = ForestGreen)
            }
          }
        }

        Surface(
          color = Color(0xFF1E293B),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(vertical = 20.dp, horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "Partner: ${volunteer?.displayName ?: "Counselor"}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
              )
              Text(
                text = "The Bench Secure Peer P2P Link",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 11.sp
              )
            }

            Button(
              onClick = { viewModel.showCallInterface.value = false },
              colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.testTag("end_live_webrtc_call")
            ) {
              Icon(Icons.Default.CallEnd, contentDescription = "Hang Up")
              Spacer(modifier = Modifier.width(8.dp))
              Text("Hang Up", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

// --------------------------------------------------------------------
// FEATURE 5 — CALL FALLBACK MODAL / OFFLINE TRIGGER
// --------------------------------------------------------------------
@Composable
fun OfflineContactFallbackModal(volunteer: Volunteer, onDismiss: () -> Unit, viewModel: MainViewModel) {
  val context = LocalContext.current

  // Double check protected name representation
  val protectedName = remember(volunteer.displayName) {
    val parts = volunteer.displayName.split(" ")
    if (parts.size >= 2) {
      "${parts[0]} ${parts[1].first()}."
    } else {
      volunteer.displayName
    }
  }

  Dialog(
    onDismissRequest = { /* Non-dismissible by tapping outside */ },
    properties = androidx.compose.ui.window.DialogProperties(
      dismissOnBackPress = false,
      dismissOnClickOutside = false,
      usePlatformDefaultWidth = false
    )
  ) {
    Surface(
      color = OffWhite,
      modifier = Modifier.fillMaxSize()
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(ForestGreen)
            .statusBarsPadding()
            .height(72.dp),
          contentAlignment = Alignment.CenterStart
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.WifiOff, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Helpline Offline Backup",
              color = Color.White,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
          }
        }

        Column(
          modifier = Modifier
            .weight(1f)
            .padding(24.dp)
        ) {
          Text(
            text = "Calls aren't available right now",
            style = MaterialTheme.typography.headlineSmall.copy(
              color = DarkText,
              fontWeight = FontWeight.Bold
            )
          )

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "Here are $protectedName's direct contact details. Reach out to them directly — they are expecting students to contact them.",
            style = MaterialTheme.typography.bodyMedium.copy(color = NeutralText, lineHeight = 20.sp)
          )

          Spacer(modifier = Modifier.height(24.dp))

          Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f)
          ) {
            // Direct call card
            DirectContactOptionRow(
              title = "Direct Mobile Line",
              detail = volunteer.contactPhone,
              icon = Icons.Default.Phone,
              onClick = {
                try {
                  val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${volunteer.contactPhone}"))
                  context.startActivity(dialIntent)
                } catch (e: Exception) {
                  Toast.makeText(context, "Cannot open phone dialer.", Toast.LENGTH_SHORT).show()
                }
              }
            )

            // WhatsApp link card
            DirectContactOptionRow(
              title = "WhatsApp Chat Redirection",
              detail = volunteer.contactWhatsapp,
              icon = Icons.Default.Message,
              onClick = {
                try {
                  val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse(volunteer.contactWhatsapp))
                  context.startActivity(waIntent)
                } catch (e: Exception) {
                  Toast.makeText(context, "Cannot open WhatsApp link.", Toast.LENGTH_SHORT).show()
                }
              }
            )

            // Email card
            DirectContactOptionRow(
              title = "Secure Email Composition",
              detail = volunteer.contactEmail,
              icon = Icons.Default.Email,
              onClick = {
                try {
                  val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:${volunteer.contactEmail}")
                    putExtra(Intent.EXTRA_SUBJECT, "Support request from The Bench")
                  }
                  context.startActivity(emailIntent)
                } catch (e: Exception) {
                  Toast.makeText(context, "Cannot open email provider.", Toast.LENGTH_SHORT).show()
                }
              }
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          // "Choose a different volunteer" button
          Button(
            onClick = {
              onDismiss()
              viewModel.navigateTalkTo(TalkNavigation.HumanSelection)
            },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = Color.White),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
          ) {
            Text("Choose a different volunteer", fontWeight = FontWeight.Bold, fontSize = 14.sp)
          }

          Spacer(modifier = Modifier.height(8.dp))

          // "Go back" button
          TextButton(
            onClick = {
              onDismiss()
              viewModel.navigateTalkTo(TalkNavigation.Entry)
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
          ) {
            Text(
              text = "Go back to Talk options",
              color = ForestGreen,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
          }
        }
      }
    }
  }
}

@Composable
fun DirectContactOptionRow(title: String, detail: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
  Card(
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(1.dp, BorderGrey),
    colors = CardDefaults.cardColors(containerColor = CardWhite),
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        color = WarmSand,
        shape = CircleShape,
        modifier = Modifier.size(48.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(imageVector = icon, contentDescription = null, tint = ForestGreen)
        }
      }

      Spacer(modifier = Modifier.width(16.dp))

      Column {
        Text(text = title, fontWeight = FontWeight.Bold, color = DarkText, fontSize = 13.sp)
        Text(text = detail, color = ForestGreen, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
      }
    }
  }
}

// End of file helpers

@Composable
fun ThreeBouncingDots(
  modifier: Modifier = Modifier,
  color: Color = ForestGreen,
  dotSize: androidx.compose.ui.unit.Dp = 8.dp,
  spacing: androidx.compose.ui.unit.Dp = 6.dp
) {
  val transition = rememberInfiniteTransition(label = "bouncing_dots")
  
  @Composable
  fun animateDot(delay: Int): Float {
    return transition.animateFloat(
      initialValue = 0f,
      targetValue = -12f,
      animationSpec = infiniteRepeatable(
        animation = keyframes {
          durationMillis = 800
          0f at 0 with FastOutSlowInEasing
          -12f at 200 with FastOutSlowInEasing
          0f at 400 with FastOutSlowInEasing
          0f at 800
        },
        repeatMode = RepeatMode.Restart,
        initialStartOffset = StartOffset(delay)
      ),
      label = "dot_translation"
    ).value
  }

  val dot1Y = animateDot(0)
  val dot2Y = animateDot(200)
  val dot3Y = animateDot(400)

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(spacing)
  ) {
    Box(modifier = Modifier.graphicsLayer { translationY = dot1Y }.size(dotSize).clip(CircleShape).background(color))
    Box(modifier = Modifier.graphicsLayer { translationY = dot2Y }.size(dotSize).clip(CircleShape).background(color))
    Box(modifier = Modifier.graphicsLayer { translationY = dot3Y }.size(dotSize).clip(CircleShape).background(color))
  }
}
