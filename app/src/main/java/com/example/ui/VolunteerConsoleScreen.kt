package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun VolunteerConsoleScreen(
  viewModel: MainViewModel,
  onLogout: () -> Unit
) {
  val volunteer by viewModel.activeVolunteerUser.collectAsStateWithLifecycle()
  val sessions by viewModel.allChatSessions.collectAsStateWithLifecycle()
  
  var selectedSession by remember { mutableStateOf<ChatSession?>(null) }
  val activeVol = volunteer ?: return

  val showCall by viewModel.showCallInterface.collectAsStateWithLifecycle()
  val isVideoCall by viewModel.isCallVideo.collectAsStateWithLifecycle()

  if (showCall) {
    DailyCallOverlay(viewModel = viewModel, isVideo = isVideoCall)
  }

  // Filter sessions that are directed to this volunteer
  val filteredSessions = sessions.filter { it.volunteer_id == activeVol.id }

  Scaffold(
    topBar = {
      Surface(
        color = ForestGreen,
        contentColor = Color.White,
        tonalElevation = 6.dp
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(56.dp)
            .padding(horizontal = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { 
                if (selectedSession != null) {
                  selectedSession = null
                } else {
                  onLogout()
                }
              },
              modifier = Modifier.testTag("vol_console_back")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(
                text = if (selectedSession != null) "Chatting with Student" else "Volunteer Dashboard",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 18.sp,
                  color = Color.White
                )
              )
              Text(
                text = "${activeVol.displayName} (${activeVol.role.uppercase()})",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = WarmSand.copy(alpha = 0.9f)
                )
              )
            }
          }

          Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = WarmSand, contentColor = ForestGreen),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.padding(end = 8.dp).testTag("vol_logout_btn")
          ) {
            Text("Logout", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
          }
        }
      }
    },
    containerColor = OffWhite
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      AnimatedContent(
        targetState = selectedSession,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "console_chat_switch"
      ) { session ->
        if (session != null) {
          // Open Active Chat Thread
          ConsoleChatThreadView(
            viewModel = viewModel,
            session = session,
            onCloseChat = { selectedSession = null }
          )
        } else {
          // Main Dashboard: Status & Pending Sessions
          ConsoleMainDashboard(
            viewModel = viewModel,
            volunteer = activeVol,
            sessions = filteredSessions,
            onSelectSession = { selectedSession = it }
          )
        }
      }
    }
  }
}

@Composable
fun ConsoleMainDashboard(
  viewModel: MainViewModel,
  volunteer: Volunteer,
  sessions: List<ChatSession>,
  onSelectSession: (ChatSession) -> Unit
) {
  var isAvailable by remember { mutableStateOf(volunteer.isAvailable) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(16.dp)
  ) {
    // 1. Volunteer Profile Card
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              color = WarmSand,
              shape = CircleShape,
              modifier = Modifier.size(48.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Person,
                  contentDescription = null,
                  tint = ForestGreen,
                  modifier = Modifier.size(24.dp)
                )
              }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = volunteer.displayName,
                style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold)
              )
              Text(
                text = "Campus: ${volunteer.campus}",
                style = MaterialTheme.typography.bodySmall.copy(color = NeutralText)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = BorderGrey, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(16.dp))

        // Availability Toggle
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Counseling Support Status",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = DarkText)
            )
            Text(
              text = if (isAvailable) "You are currently online. Students can see you and chat." else "You are offline. Students see you as offline.",
              style = MaterialTheme.typography.bodySmall.copy(color = NeutralText),
              lineHeight = 14.sp
            )
          }
          
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = if (isAvailable) "ONLINE 🟢" else "OFFLINE ⚪",
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = if (isAvailable) ForestGreen else NeutralText
              ),
              modifier = Modifier.padding(end = 6.dp)
            )
            Switch(
              checked = isAvailable,
              onCheckedChange = { checked ->
                isAvailable = checked
                viewModel.toggleVolunteerAvailability(volunteer.id, checked)
              },
              colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ForestGreen,
                uncheckedThumbColor = Color.LightGray,
                uncheckedTrackColor = BorderGrey
              ),
              modifier = Modifier.testTag("console_availability_toggle")
            )
          }
        }
      }
    }

    // 2. Student Chat Sessions Header
    Text(
      text = "Student Conversations (${sessions.size})",
      style = MaterialTheme.typography.titleLarge.copy(color = DarkText, fontWeight = FontWeight.Bold),
      modifier = Modifier.padding(bottom = 12.dp)
    )

    if (sessions.isEmpty()) {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(32.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = Icons.Default.ChatBubbleOutline,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(44.dp)
          )
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "No Student Chats Yet",
            style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold),
            textAlign = TextAlign.Center
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "To test this role, return as a student, navigate to the 'Talk' tab, click 'Talk to Peer Supporter' or 'Faith Leader', pick ${volunteer.displayName}, and send a chat message! Since SQLite resides locally on this phone, it will instantly appear in this list.",
            style = MaterialTheme.typography.bodySmall.copy(color = NeutralText, textAlign = TextAlign.Center),
            lineHeight = 16.sp
          )
        }
      }
    } else {
      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f)
      ) {
        items(sessions) { session ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onSelectSession(session) }
              .testTag("console_session_item_${session.id}")
          ) {
            Row(
              modifier = Modifier.padding(16.dp).fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                  color = WarmSand,
                  shape = CircleShape,
                  modifier = Modifier.size(36.dp)
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Default.Sms,
                      contentDescription = null,
                      tint = ForestGreen,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "Student - ${session.session_token}",
                    style = MaterialTheme.typography.titleSmall.copy(color = DarkText, fontWeight = FontWeight.Bold)
                  )
                  Text(
                    text = "Active session: ${session.id.take(8)}...",
                    style = MaterialTheme.typography.bodySmall.copy(color = NeutralText)
                  )
                }
              }
              
              Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = BorderGrey
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun ConsoleChatThreadView(
  viewModel: MainViewModel,
  session: ChatSession,
  onCloseChat: () -> Unit
) {
  val messagesFlow = remember(session.id) { viewModel.getChatMessagesForSession(session.id) }
  val messages by messagesFlow.collectAsStateWithLifecycle(emptyList())
  
  var inputText by remember { mutableStateOf("") }
  val focusManager = LocalFocusManager.current
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()

  // Scroll to bottom when a new message comes in or starts
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.size - 1)
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // 1. Thread Header
    Surface(
      color = CardWhite,
      border = androidx.compose.foundation.BorderStroke(0.5.dp, BorderGrey),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text(
            text = "Connected with Student Session",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = ForestGreen)
          )
          Text(
            text = "Code: ${session.session_token}",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, color = DarkText)
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { viewModel.initiateVoiceOrVideoCallFromVolunteer(session.id, isVideo = false) },
            modifier = Modifier.testTag("console_voice_call_btn")
          ) {
            Icon(Icons.Default.Phone, contentDescription = "Start Voice Call", tint = ForestGreen)
          }

          IconButton(
            onClick = { viewModel.initiateVoiceOrVideoCallFromVolunteer(session.id, isVideo = true) },
            modifier = Modifier.testTag("console_video_call_btn")
          ) {
            Icon(Icons.Default.Videocam, contentDescription = "Start Video Call", tint = ForestGreen)
          }

          Spacer(modifier = Modifier.width(4.dp))

          IconButton(
            onClick = onCloseChat,
            modifier = Modifier.testTag("console_close_chat_btn")
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close session window", tint = NeutralText)
          }
        }
      }
    }

    // 2. Chat bubbles
    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .background(OffWhite)
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      items(messages) { msg ->
        val isCallMessage = msg.content.startsWith("[CALL_URL_")
        if (isCallMessage) {
          val callType = if (msg.content.startsWith("[CALL_URL_VIDEO]")) "Video Call" else "Voice Call"
          val callUrl = msg.content.substringAfter(":")
          
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center
          ) {
            Card(
              shape = RoundedCornerShape(20.dp),
              colors = CardDefaults.cardColors(containerColor = if (msg.sender == "student") WarmSand else ForestGreen),
              border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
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
                    tint = if (msg.sender == "student") DarkText else Color.White,
                    modifier = Modifier.size(24.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = if (msg.sender == "student") "Incoming $callType" else "$callType Placed",
                    color = if (msg.sender == "student") DarkText else Color.White,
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
                    containerColor = if (msg.sender == "student") ForestGreen else Color.White,
                    contentColor = if (msg.sender == "student") Color.White else ForestGreen
                  ),
                  shape = RoundedCornerShape(12.dp)
                ) {
                  Text("Join Call", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
              }
            }
          }
        } else {
          val isFromStudent = msg.sender == "student"
          
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isFromStudent) Arrangement.Start else Arrangement.End
          ) {
            Column(
              horizontalAlignment = if (isFromStudent) Alignment.Start else Alignment.End,
              modifier = Modifier.fillMaxWidth(0.85f)
            ) {
              Surface(
                shape = RoundedCornerShape(
                  topStart = 16.dp,
                  topEnd = 16.dp,
                  bottomStart = if (isFromStudent) 2.dp else 16.dp,
                  bottomEnd = if (isFromStudent) 16.dp else 2.dp
                ),
                color = if (isFromStudent) WarmSand else ForestGreen,
                border = if (isFromStudent) androidx.compose.foundation.BorderStroke(1.dp, BorderGrey) else null,
                modifier = Modifier.wrapContentSize()
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(
                    text = msg.content,
                    color = if (isFromStudent) DarkText else Color.White,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
                  )
                }
              }
              Text(
                text = if (isFromStudent) "Student" else "You",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold,
                  color = NeutralText
                ),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
              )
            }
          }
        }
      }
    }

    // 3. Message Input Panel
    Surface(
      color = CardWhite,
      tonalElevation = 2.dp,
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      modifier = Modifier
        .fillMaxWidth()
        .imePadding()
    ) {
      Row(
        modifier = Modifier
          .padding(12.dp)
          .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = inputText,
          onValueChange = { inputText = it },
          placeholder = { Text("Write a professional supportive message...") },
          singleLine = false,
          maxLines = 4,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ForestGreen,
            unfocusedBorderColor = BorderGrey
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("console_message_input"),
          shape = RoundedCornerShape(20.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
          onClick = {
            if (inputText.isNotBlank()) {
              viewModel.sendMsgFromVolunteer(session.id, inputText)
              inputText = ""
              focusManager.clearFocus()
            }
          },
          enabled = inputText.isNotBlank(),
          modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (inputText.isNotBlank()) ForestGreen else Color.LightGray)
            .testTag("console_message_send"),
          colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
        ) {
          Icon(
            imageVector = Icons.Default.Send,
            contentDescription = "Send reply message"
          )
        }
      }
    }
  }
}
