package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*

// Data structure for the Action Cards
data class ActionCardData(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val routeIndex: Int, // Navigation Tab Index
  val extraInfo: String = "" // Optional metadata for AI vs Human flag
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun HomeScreen(
  viewModel: MainViewModel,
  onNavigateToTab: (tabIndex: Int, extra: String?) -> Unit
) {
  val username by viewModel.username.collectAsStateWithLifecycle()
  val todayMood by viewModel.todayMood.collectAsStateWithLifecycle()
  val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()

  val scrollState = rememberScrollState()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(OffWhite)
  ) {
    // ----------------------------------------------------
    // OFFLINE BANNER
    // ----------------------------------------------------
    AnimatedVisibility(
      visible = !isOnline,
      enter = slideInVertically() + fadeIn(),
      exit = slideOutVertically() + fadeOut()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFFFFF3CD)) // Soft Amber
          .border(1.dp, Color(0xFFFFEEBA), RoundedCornerShape(0.dp))
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
      ) {
        Icon(
          imageVector = Icons.Default.WifiOff,
          contentDescription = "Offline icon",
          tint = Color(0xFF856404),
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "You\'re offline — AI and calls unavailable. Navigator and stories still work.",
          color = Color(0xFF856404),
          style = MaterialTheme.typography.bodySmall,
          fontWeight = FontWeight.Medium,
          textAlign = TextAlign.Center
        )
      }
    }

    // Main scrollable content
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(20.dp)
    ) {
      // ----------------------------------------------------
      // APP HEADER WITH TITLE & LOGO
      // ----------------------------------------------------
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text(
            text = "Hey $username 👋",
            style = MaterialTheme.typography.headlineLarge.copy(
              color = DarkText,
              fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.testTag("home_user_greeting")
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "What do you need today?",
            style = MaterialTheme.typography.titleMedium.copy(
              color = NeutralText,
              fontWeight = FontWeight.Medium
            )
          )
        }
        
        Surface(
          color = PrimaryContainerColor,
          shape = CircleShape,
          modifier = Modifier.size(48.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.Eco,
              contentDescription = "Logo icon",
              tint = ForestGreen,
              modifier = Modifier.size(24.dp)
            )
          }
        }
      }

      // ----------------------------------------------------
      // MOOD CHECK-IN CARD
      // ----------------------------------------------------
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 24.dp)
          .testTag("mood_widget_card"),
        shape = RoundedCornerShape(28.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "How are you feeling right now?",
            style = MaterialTheme.typography.titleMedium.copy(
              color = DarkText,
              fontWeight = FontWeight.SemiBold
            ),
            textAlign = TextAlign.Center
          )
          
          Spacer(modifier = Modifier.height(16.dp))

          // Five emoji representations: 😔 😟 😐 🙂 😊
          val emojis = listOf(
            Pair("😔", 1),
            Pair("😟", 2),
            Pair("😐", 3),
            Pair("🙂", 4),
            Pair("😊", 5)
          )

          if (todayMood != null) {
            val selectedEmoji = emojis.find { it.second == todayMood }?.first ?: "😐"
            
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PrimaryContainerColor)
                .padding(12.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "You checked in today: $selectedEmoji",
                style = MaterialTheme.typography.bodyLarge.copy(
                  color = ForestGreen,
                  fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
              )
            }
          } else {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceEvenly,
              verticalAlignment = Alignment.CenterVertically
            ) {
              emojis.forEach { (emoji, score) ->
                Box(
                  modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .clickable {
                      viewModel.recordMood(score)
                    }
                    .background(OffWhite)
                    .border(1.dp, BorderGrey, CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = emoji,
                    fontSize = 28.sp,
                    textAlign = TextAlign.Center
                  )
                }
              }
            }
          }
        }
      }

      // ----------------------------------------------------
      // ACTION CARDS (GRID OF 4 ITEMS)
      // ----------------------------------------------------
      Text(
        text = "Quick Support Options",
        style = MaterialTheme.typography.titleLarge.copy(
          color = DarkText,
          fontWeight = FontWeight.Bold
        ),
        modifier = Modifier.padding(bottom = 12.dp)
      )

      val actions = listOf(
        ActionCardData("Chat with AI", "Anonymous, judgment-free", Icons.Default.AutoAwesome, 1, "AI"),
        ActionCardData("Talk to a Person", "Peer, pastor, or counselor", Icons.Default.Forum, 1, "HUMAN"),
        ActionCardData("Find a Place", "Discrete directions on campus", Icons.Default.Place, 3),
        ActionCardData("Read Stories", "You are not alone", Icons.Default.MenuBook, 2)
      )

      // Implementing grid of 4 cards nicely with standard Row/Column
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        for (i in 0 until 2) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            val item1 = actions[i * 2]
            val item2 = actions[i * 2 + 1]
            
            Box(modifier = Modifier.weight(1f)) {
              ActionCard(action = item1, onClick = {
                onNavigateToTab(item1.routeIndex, item1.extraInfo.ifEmpty { null })
              })
            }
            Box(modifier = Modifier.weight(1f)) {
              ActionCard(action = item2, onClick = {
                onNavigateToTab(item2.routeIndex, item2.extraInfo.ifEmpty { null })
              })
            }
          }
        }
      }
      
      Spacer(modifier = Modifier.height(24.dp))
      
      // Warm reassuring quote card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
      ) {
        Row(
          modifier = Modifier.padding(20.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "🌻",
            fontSize = 24.sp,
            modifier = Modifier.padding(end = 12.dp)
          )
          Text(
            text = "Remember, no logs of your chats are ever stored on any server. You are in a safe space.",
            style = MaterialTheme.typography.bodyMedium.copy(
              color = ForestGreen,
              lineHeight = 20.sp
            )
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Harare Tagline layout
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Text(
          text = "THE BENCH • HARARE",
          style = MaterialTheme.typography.labelSmall.copy(
            color = ForestGreen.copy(alpha = 0.4f),
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold
          )
        )
      }
    }
  }
}

@Composable
fun ActionCard(
  action: ActionCardData,
  onClick: () -> Unit
) {
  val isAiChat = action.title == "Chat with AI"
  val cardBg = if (isAiChat) ForestGreen else CardWhite
  val contentColor = if (isAiChat) Color.White else DarkText
  val subtitleColor = if (isAiChat) Color.White.copy(alpha = 0.7f) else NeutralText
  val iconBg = if (isAiChat) Color.White.copy(alpha = 0.2f) else WarmSand
  val iconTint = if (isAiChat) Color.White else ForestGreen
  val borderStroke = if (isAiChat) null else androidx.compose.foundation.BorderStroke(1.dp, BorderGrey)

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .height(148.dp)
      .clickable { onClick() }
      .testTag("action_card_${action.title.lowercase().replace(" ", "_")}"),
    shape = RoundedCornerShape(28.dp),
    border = borderStroke,
    colors = CardDefaults.cardColors(containerColor = cardBg),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(18.dp),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Surface(
        color = iconBg,
        shape = CircleShape,
        modifier = Modifier.size(40.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = action.icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
          )
        }
      }

      Column {
        Text(
          text = action.title,
          style = MaterialTheme.typography.titleMedium.copy(
            color = contentColor,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
          )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = action.subtitle,
          style = MaterialTheme.typography.bodySmall.copy(
            color = subtitleColor,
            lineHeight = 13.sp,
            fontSize = 11.sp
          )
        )
      }
    }
  }
}
