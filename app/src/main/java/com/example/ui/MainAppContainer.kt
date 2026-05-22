package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*

@Composable
fun MainAppContainer(viewModel: MainViewModel) {
  val context = LocalContext.current
  val isOnboardingDone by viewModel.isOnboardingComplete.collectAsStateWithLifecycle()
  val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

  val selectedTab by viewModel.selectedTabState.collectAsStateWithLifecycle()
  var talkExtraParam by remember { mutableStateOf<String?>(null) } // "AI" or "HUMAN"
  var showAdminDashboard by remember { mutableStateOf(false) }
  val activeVolunteerUser by viewModel.activeVolunteerUser.collectAsStateWithLifecycle()

  // Monitor ViewModel notifications and show native android notifications
  LaunchedEffect(toastMessage) {
    toastMessage?.let {
      Toast.makeText(context, it, Toast.LENGTH_LONG).show()
      viewModel.clearToastMessage()
    }
  }

  AnimatedContent(
    targetState = isOnboardingDone,
    transitionSpec = {
      fadeIn() togetherWith fadeOut()
    },
    label = "app_onboarding_switch_anim"
  ) { onboardingComplete ->
    if (!onboardingComplete) {
      OnboardingScreens(
        viewModel = viewModel,
        onComplete = {
          // Callback when onboarding is successfully entered
          viewModel.completeOnboarding()
        }
      )
    } else {
      if (activeVolunteerUser != null) {
        VolunteerConsoleScreen(
          viewModel = viewModel,
          onLogout = { viewModel.activeVolunteerUser.value = null }
        )
      } else if (showAdminDashboard) {
        AdminScreen(
          viewModel = viewModel,
          onBack = { showAdminDashboard = false }
        )
      } else {
        // Main Application with Bottom Navigation
        Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
               .windowInsetsPadding(WindowInsets.navigationBars)
               .testTag("app_navigation_bar")
          ) {
            val items = listOf(
              Triple("Home", Icons.Default.Home, "nav_home"),
              Triple("Talk", Icons.Default.Send, "nav_talk"),
              Triple("Stories", Icons.Default.Favorite, "nav_stories"),
              Triple("Find", Icons.Default.Place, "nav_find"),
              Triple("Profile", Icons.Default.Person, "nav_profile")
            )

            items.forEachIndexed { index, (label, icon, tag) ->
              NavigationBarItem(
                selected = selectedTab == index,
                onClick = {
                  viewModel.selectedTabState.value = index
                  if (index != 1) {
                    talkExtraParam = null // clear Talk extra context
                  }
                },
                icon = {
                  Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(24.dp)
                  )
                },
                label = {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = Color.White,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  indicatorColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag(tag)
              )
            }
          }
        }
      ) { innerPadding ->
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
        ) {
          // --- PERSISTENT TOLL-FREE CRISIS HOTLINE BANNER (Material Design 3 Accent) ---
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(DangerRed)
              .padding(horizontal = 14.dp, vertical = 6.dp)
              .testTag("crisis_banner"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Crisis Support: 24/7 Helpline Active",
                color = Color.White,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Text(
              text = "CALL 116 / 08080222",
              color = WarmSand,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
            )
          }

          Box(
            modifier = Modifier
              .fillMaxSize()
              .weight(1f)
          ) {
            AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
              fadeIn() togetherWith fadeOut()
            },
            label = "tab_views_switcher"
          ) { tab ->
            when (tab) {
              0 -> HomeScreen(
                viewModel = viewModel,
                onNavigateToTab = { tabIndex, extra ->
                  viewModel.selectedTabState.value = tabIndex
                  talkExtraParam = extra
                }
              )
              1 -> TalkScreen(
                viewModel = viewModel,
                initialSelection = talkExtraParam
              )
              2 -> StoriesScreen(viewModel = viewModel)
              3 -> FindScreen(viewModel = viewModel)
              4 -> ProfileScreen(
                viewModel = viewModel,
                onResetApp = {
                  // Resets onboarding so they can view and test onboarding screenshots easily
                  viewModel.clearAllData()
                  viewModel.selectedTabState.value = 0
                  talkExtraParam = null
                },
                onNavigateToAdmin = {
                  showAdminDashboard = true
                }
              )
            }
          }
        }
      }
      } // Closing showAdminDashboard else
      
      // 24HR Follow-Up Check-in Modal Dialog representation
      val showCheckInModal by viewModel.showCheckInModal.collectAsStateWithLifecycle()
      val userName by viewModel.username.collectAsStateWithLifecycle()
      
      if (showCheckInModal) {
        AlertDialog(
          onDismissRequest = { viewModel.showCheckInModal.value = false },
          title = {
            Text(
              text = "Hey ${userName.ifEmpty { "student" }}, how are you feeling?",
              style = MaterialTheme.typography.titleLarge.copy(
                color = ForestGreen,
                fontWeight = FontWeight.Bold
              )
            )
          },
          text = {
            Text(
              text = "Just checking in. We are here whenever you need a supportive ear.",
              color = DarkText,
              style = MaterialTheme.typography.bodyMedium
            )
          },
          confirmButton = {
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Button(
                onClick = { viewModel.handleCheckInOption("Better") },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = Color.White),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
              ) {
                Text("Better 😊", fontWeight = FontWeight.Bold)
              }
              
              Button(
                onClick = { viewModel.handleCheckInOption("Struggling") },
                colors = ButtonDefaults.buttonColors(containerColor = WarmSand, contentColor = ForestGreen),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
              ) {
                Text("Still struggling 😔", fontWeight = FontWeight.Bold)
              }
              
              TextButton(
                onClick = { viewModel.showCheckInModal.value = false },
                modifier = Modifier.align(Alignment.CenterHorizontally)
              ) {
                Text("Skip", color = NeutralText, fontWeight = FontWeight.SemiBold)
              }
            }
          },
          dismissButton = null,
          containerColor = CardWhite,
          shape = RoundedCornerShape(28.dp)
        )
      }
    }
  }
}
}
