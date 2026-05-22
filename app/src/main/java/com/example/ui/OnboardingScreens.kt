package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun OnboardingScreens(
  viewModel: MainViewModel,
  onComplete: () -> Unit
) {
  var currentStep by remember { mutableStateOf(1) }
  var pickedName by remember { mutableStateOf("") }
  var nameError by remember { mutableStateOf<String?>(null) }
  val focusManager = LocalFocusManager.current

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = if (currentStep == 1) ForestGreen else OffWhite
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      AnimatedContent(
        targetState = currentStep,
        transitionSpec = {
          fadeIn() togetherWith fadeOut()
        },
        label = "onboarding_step_anim"
      ) { step ->
        when (step) {
          1 -> Screen1Welcome(onNext = { currentStep = 2 })
          2 -> Screen2Anonymous(onNext = { currentStep = 3 })
          3 -> Screen3Storage(onNext = { currentStep = 4 })
          4 -> Screen4Control(onNext = { currentStep = 5 })
          5 -> Screen5UsernamePicker(
            pickedName = pickedName,
            nameError = nameError,
            onNameChange = { input ->
              pickedName = input.replace(" ", "") // No spaces allowed
              nameError = when {
                pickedName.length < 3 -> "Name must be at least 3 characters."
                pickedName.any { it.isWhitespace() } -> "No spaces allowed."
                else -> null
              }
            },
            onSubmit = {
              if (pickedName.length >= 3 && !pickedName.any { it.isWhitespace() }) {
                viewModel.setUsername(pickedName)
                viewModel.completeOnboarding()
                onComplete()
              } else {
                nameError = "Please enter a valid username."
              }
            }
          )
        }
      }
    }
  }
}

// ----------------------------------------------------
// SCREEN 1: Welcome Full Green Screen
// ----------------------------------------------------
@Composable
fun Screen1Welcome(onNext: () -> Unit) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(ForestGreen)
      .padding(24.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Surface(
      color = Color.White.copy(alpha = 0.15f),
      shape = CircleShape,
      modifier = Modifier.size(110.dp)
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Default.Eco,
          contentDescription = "The Bench Logo",
          tint = WarmSand,
          modifier = Modifier.size(64.dp)
        )
      }
    }
    
    Spacer(modifier = Modifier.height(28.dp))
    
    Text(
      text = "The Bench",
      style = MaterialTheme.typography.displayMedium.copy(
        color = WarmSand,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
      )
    )
    
    Spacer(modifier = Modifier.height(8.dp))
    
    Text(
      text = "Someone\'s been where you are.",
      style = MaterialTheme.typography.titleLarge.copy(
        color = WarmSand.copy(alpha = 0.85f),
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center
      )
    )
    
    Spacer(modifier = Modifier.height(48.dp))
    
    Button(
      onClick = onNext,
      colors = ButtonDefaults.buttonColors(containerColor = WarmSand, contentColor = ForestGreen),
      shape = RoundedCornerShape(28.dp),
      modifier = Modifier
        .fillMaxWidth(0.85f)
        .height(56.dp)
        .testTag("onboarding_get_started_btn"),
      elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
      Text(
        text = "Get Started",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
      )
    }
  }
}

// ----------------------------------------------------
// SHARED INFO SCREEN TEMPLATE FOR STEP 2, 3, 4
// ----------------------------------------------------
@Composable
fun InfoStepTemplate(
  icon: ImageVector,
  heading: String,
  body: String,
  progressIndex: Int,
  buttonLabel: String,
  onButtonClick: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    verticalArrangement = Arrangement.SpaceBetween,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    // Header Logo/Title to preserve identity
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(top = 16.dp)
    ) {
      Icon(Icons.Default.Eco, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(24.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("The Bench", color = ForestGreen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }

    // Mid section Card
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      shape = RoundedCornerShape(28.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Surface(
          color = WarmSand,
          shape = CircleShape,
          modifier = Modifier.size(80.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = ForestGreen,
              modifier = Modifier.size(40.dp)
            )
          }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
          text = heading,
          style = MaterialTheme.typography.headlineSmall.copy(
            color = DarkText,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
          )
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
          text = body,
          style = MaterialTheme.typography.bodyLarge.copy(
            color = NeutralText,
            lineHeight = 26.sp,
            textAlign = TextAlign.Center
          )
        )
      }
    }

    // Progress Dots & Buttons at Bottom
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(bottom = 24.dp)
    ) {
      // Dots
      Row(
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth()
      ) {
        for (i in 0 until 3) {
          Box(
            modifier = Modifier
              .padding(horizontal = 4.dp)
              .size(10.dp)
              .clip(CircleShape)
              .background(if (i == progressIndex) ForestGreen else BorderGrey)
          )
        }
      }
      
      Spacer(modifier = Modifier.height(24.dp))
      
      Button(
        onClick = onButtonClick,
        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = Color.White),
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp)
          .testTag("onboarding_next_btn_$progressIndex")
      ) {
        Text(
          text = buttonLabel,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
      }
    }
  }
}

// Screen 2: Anonymous info
@Composable
fun Screen2Anonymous(onNext: () -> Unit) {
  InfoStepTemplate(
    icon = Icons.Default.Shield,
    heading = "Everything here is anonymous",
    body = "We never ask for your name, student ID, or email. Nobody can trace this back to you.",
    progressIndex = 0,
    buttonLabel = "Next",
    onButtonClick = onNext
  )
}

// Screen 3: Local chats info
@Composable
fun Screen3Storage(onNext: () -> Unit) {
  InfoStepTemplate(
    icon = Icons.Default.PhonelinkLock,
    heading = "Your conversations stay on your phone",
    body = "Your chats with the AI are stored only on your device. We cannot read them even if we wanted to.",
    progressIndex = 1,
    buttonLabel = "Next",
    onButtonClick = onNext
  )
}

// Screen 4: Control info
@Composable
fun Screen4Control(onNext: () -> Unit) {
  InfoStepTemplate(
    icon = Icons.Default.Handshake,
    heading = "You are in control",
    body = "Go at your own pace. Talk to AI, talk to a real person, or just read stories. No pressure, no judgment.",
    progressIndex = 2,
    buttonLabel = "Choose your name",
    onButtonClick = onNext
  )
}

// ----------------------------------------------------
// SCREEN 5: Username picker
// ----------------------------------------------------
@Composable
fun Screen5UsernamePicker(
  pickedName: String,
  nameError: String?,
  onNameChange: (String) -> Unit,
  onSubmit: () -> Unit
) {
  val focusManager = LocalFocusManager.current

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    verticalArrangement = Arrangement.SpaceBetween,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(top = 16.dp)
    ) {
      Icon(Icons.Default.Eco, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(24.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("The Bench", color = ForestGreen, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }

    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 16.dp),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
      shape = RoundedCornerShape(28.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Surface(
          color = WarmSand,
          shape = CircleShape,
          modifier = Modifier.size(80.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.EmojiEmotions,
              contentDescription = null,
              tint = ForestGreen,
              modifier = Modifier.size(40.dp)
            )
          }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Text(
          text = "Choose your nickname",
          style = MaterialTheme.typography.headlineSmall.copy(
            color = DarkText,
            fontWeight = FontWeight.Bold
          )
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
          text = "Make it up: taku123, nobody99, sadgirl_harare. Anything works. This is just for personalization; we do not ask for any personal details.",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = NeutralText,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
          )
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        OutlinedTextField(
          value = pickedName,
          onValueChange = onNameChange,
          placeholder = { Text("Enter any nickname...") },
          isError = nameError != null,
          singleLine = true,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ForestGreen,
            unfocusedBorderColor = BorderGrey,
            errorBorderColor = DangerRed
          ),
          keyboardOptions = KeyboardOptions.Default.copy(
            imeAction = ImeAction.Done
          ),
          keyboardActions = KeyboardActions(onDone = {
            focusManager.clearFocus()
          }),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("username_input"),
          supportingText = {
            if (nameError != null) {
              Text(nameError, color = DangerRed)
            } else {
              Text("Minimum 3 letters, no spaces")
            }
          }
        )
      }
    }

    Button(
      onClick = onSubmit,
      enabled = pickedName.trim().length >= 3 && nameError == null,
      colors = ButtonDefaults.buttonColors(
        containerColor = ForestGreen,
        contentColor = Color.White,
        disabledContainerColor = BorderGrey,
        disabledContentColor = NeutralText
      ),
      shape = RoundedCornerShape(28.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(56.dp)
        .padding(bottom = 24.dp)
        .testTag("enter_bench_btn")
    ) {
      Text(
        text = "Enter The Bench",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
      )
    }
  }
}
