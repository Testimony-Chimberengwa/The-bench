package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
  viewModel: MainViewModel,
  onResetApp: () -> Unit, // Reset app callback to show onboarding again
  onNavigateToAdmin: () -> Unit
) {
  val username by viewModel.username.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scrollState = rememberScrollState()

  // Shadow static color definitions with dynamic MaterialTheme tokens
  val OffWhite = MaterialTheme.colorScheme.background
  val CardWhite = MaterialTheme.colorScheme.surface
  val BorderGrey = MaterialTheme.colorScheme.outline
  val DarkText = MaterialTheme.colorScheme.onBackground
  val NeutralText = MaterialTheme.colorScheme.onSurfaceVariant

  var showNameChangeDialog by remember { mutableStateOf(false) }
  var showClearConfirmDialog by remember { mutableStateOf(false) }
  var showVolunteerDialog by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(OffWhite)
      .verticalScroll(scrollState)
      .padding(20.dp)
  ) {
    // ----------------------------------------------------
    // USER CARD HEADER
    // ----------------------------------------------------
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 20.dp),
      shape = RoundedCornerShape(28.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Surface(
          color = WarmSand,
          shape = CircleShape,
          modifier = Modifier.size(80.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.Person,
              contentDescription = "User Avatar",
              tint = ForestGreen,
              modifier = Modifier.size(40.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = username,
          style = MaterialTheme.typography.headlineMedium.copy(
            color = DarkText,
            fontWeight = FontWeight.Bold
          ),
          modifier = Modifier.testTag("profile_large_username")
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = "This name is only stored on your phone",
          style = MaterialTheme.typography.bodySmall.copy(
            color = NeutralText,
            fontWeight = FontWeight.Medium
          )
        )
      }
    }

    // ----------------------------------------------------
    // PROFILE ACTIONS / OPTIONS LIST
    // ----------------------------------------------------
    Text(
      text = "App Administration",
      style = MaterialTheme.typography.titleLarge.copy(
        color = DarkText,
        fontWeight = FontWeight.Bold
      ),
      modifier = Modifier.padding(bottom = 12.dp)
    )

    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 20.dp),
      shape = RoundedCornerShape(28.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Column {
        // Option A: Change Username
        ProfileOptionRow(
          label = "Change my name",
          icon = Icons.Default.Edit,
          testTag = "option_change_name",
          onClick = { showNameChangeDialog = true }
        )
        
        Divider(color = BorderGrey, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

        // Option A.5: Dark Mode Theme Toggle
        val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.setDarkMode(!isDarkMode) }
            .testTag("option_toggle_dark_mode")
            .padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
              color = WarmSand,
              shape = CircleShape,
              modifier = Modifier.size(36.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Info,
                  contentDescription = null,
                  tint = ForestGreen,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
            
            Spacer(modifier = Modifier.width(16.dp))

            Column {
              Text(
                text = "Dark Mode Theme",
                style = MaterialTheme.typography.titleMedium.copy(
                  color = DarkText,
                  fontWeight = FontWeight.SemiBold
                )
              )
              Text(
                text = "Easier on your eyes in dim lighting",
                style = MaterialTheme.typography.bodySmall.copy(color = NeutralText)
              )
            }
          }

          Switch(
            checked = isDarkMode,
            onCheckedChange = { viewModel.setDarkMode(it) },
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = ForestGreen
            ),
            modifier = Modifier.testTag("dark_mode_switch")
          )
        }

        Divider(color = BorderGrey, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

        // Option A.6: Voice Output Setting (Voice Output / Speak responses)
        val isVoiceOutputEnabled by viewModel.isVoiceOutputEnabled.collectAsStateWithLifecycle()
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.setVoiceOutputEnabled(!isVoiceOutputEnabled) }
            .testTag("option_toggle_voice_output")
            .padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
              color = WarmSand,
              shape = CircleShape,
              modifier = Modifier.size(36.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.VolumeUp,
                  contentDescription = null,
                  tint = ForestGreen,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
            
            Spacer(modifier = Modifier.width(16.dp))

            Column {
              Text(
                text = "Voice Output (Talk to Me)",
                style = MaterialTheme.typography.titleMedium.copy(
                  color = DarkText,
                  fontWeight = FontWeight.SemiBold
                )
              )
              Text(
                text = "Have Ruva read messages out loud",
                style = MaterialTheme.typography.bodySmall.copy(color = NeutralText)
              )
            }
          }

          Switch(
            checked = isVoiceOutputEnabled,
            onCheckedChange = { viewModel.setVoiceOutputEnabled(it) },
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = ForestGreen
            ),
            modifier = Modifier.testTag("voice_output_switch")
          )
        }

        Divider(color = BorderGrey, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

        // Option A.7: Voice Input Setting (Mic Support)
        val isVoiceInputEnabled by viewModel.isVoiceInputEnabled.collectAsStateWithLifecycle()
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.setVoiceInputEnabled(!isVoiceInputEnabled) }
            .testTag("option_toggle_voice_input")
            .padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Surface(
              color = WarmSand,
              shape = CircleShape,
              modifier = Modifier.size(36.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Mic,
                  contentDescription = null,
                  tint = ForestGreen,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
            
            Spacer(modifier = Modifier.width(16.dp))

            Column {
              Text(
                text = "Voice Input Support (Mic)",
                style = MaterialTheme.typography.titleMedium.copy(
                  color = DarkText,
                  fontWeight = FontWeight.SemiBold
                )
              )
              Text(
                text = "Enable mic to speak your inquiries",
                style = MaterialTheme.typography.bodySmall.copy(color = NeutralText)
              )
            }
          }

          Switch(
            checked = isVoiceInputEnabled,
            onCheckedChange = { viewModel.setVoiceInputEnabled(it) },
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = ForestGreen
            ),
            modifier = Modifier.testTag("voice_input_switch")
          )
        }

        Divider(color = BorderGrey, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

        // Option B: Clear My Chat History
        ProfileOptionRow(
          label = "Clear my chat history",
          icon = Icons.Default.Block,
          testTag = "option_clear_history",
          textColor = DangerRed,
          iconColor = DangerRed,
          onClick = { showClearConfirmDialog = true }
        )
        
        Divider(color = BorderGrey, thickness = 0.5.dp, modifier = Modifier.padding(horizontal = 16.dp))

        // Option C: Volunteer with The Bench
        ProfileOptionRow(
          label = "Volunteer with The Bench",
          icon = Icons.Default.VolunteerActivism,
          testTag = "option_volunteer",
          onClick = { showVolunteerDialog = true }
        )
      }
    }

    // ----------------------------------------------------
    // PRIVACY POLICY STATEMENT CARD
    // ----------------------------------------------------
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 24.dp),
      shape = RoundedCornerShape(28.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
      Row(
        modifier = Modifier.padding(20.dp),
        verticalAlignment = Alignment.Top
      ) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = "Privacy Information",
          tint = ForestGreen,
          modifier = Modifier.size(24.dp).padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column {
          Text(
            text = "Privacy Notice",
            style = MaterialTheme.typography.titleSmall.copy(
              color = ForestGreen,
              fontWeight = FontWeight.Bold
            )
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "The Bench stores your username and mood check-ins only on this device. Your AI conversations never leave your phone. When you connect with a volunteer, you appear as a random code — never your username or any personal detail.",
            style = MaterialTheme.typography.bodySmall.copy(
              color = DarkText,
              lineHeight = 18.sp
            )
          )
        }
      }
    }

    var versionTapCount by remember { mutableStateOf(0) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf(false) }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "Version 1.0.2 (Zimbabwe Demo Build)",
        style = MaterialTheme.typography.bodySmall.copy(color = NeutralText, textAlign = TextAlign.Center),
        modifier = Modifier
          .clickable {
            versionTapCount++
            if (versionTapCount >= 3) {
              versionTapCount = 0
              showPasswordDialog = true
            }
          }
          .testTag("app_version_tag")
      )
    }

    if (showPasswordDialog) {
      AlertDialog(
        onDismissRequest = { 
          showPasswordDialog = false 
          passwordInput = ""
          passwordError = false
        },
        title = {
          Text(
            text = "Enter Code / Credentials",
            style = MaterialTheme.typography.titleMedium.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
          )
        },
        text = {
          Column {
            Text(
              text = "Enter admin password (bench2026) or volunteer test credentials to log in as a professional:\n\n• pastor123 (Pastor Chipo Moyo)\n• counselor123 / doctor123 (Dr. Farai Mpofu)\n• peer123 (Tinashe Shumba)",
              style = MaterialTheme.typography.bodyMedium.copy(color = DarkText),
              modifier = Modifier.padding(bottom = 12.dp)
            )
            OutlinedTextField(
              value = passwordInput,
              onValueChange = { 
                passwordInput = it
                passwordError = false
              },
              placeholder = { Text("Password or Test Code") },
              singleLine = true,
              visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
              isError = passwordError,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = BorderGrey,
                focusedLabelColor = ForestGreen
              ),
              modifier = Modifier.fillMaxWidth().testTag("admin_password_input")
            )
            if (passwordError) {
              Text(
                text = "Unregistered code. Please try again.",
                style = MaterialTheme.typography.bodySmall.copy(color = DangerRed),
                modifier = Modifier.padding(top = 4.dp).testTag("admin_password_error")
              )
            }
          }
        },
        confirmButton = {
          Button(
            onClick = {
              if (passwordInput == "bench2026") {
                showPasswordDialog = false
                passwordInput = ""
                onNavigateToAdmin()
              } else if (viewModel.loginAsVolunteer(passwordInput)) {
                showPasswordDialog = false
                passwordInput = ""
                Toast.makeText(context, "Volunteer Console Activated!", Toast.LENGTH_SHORT).show()
              } else {
                passwordError = true
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
            modifier = Modifier.testTag("admin_password_confirm")
          ) {
            Text("Access", fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          TextButton(
            onClick = { 
              showPasswordDialog = false 
              passwordInput = ""
              passwordError = false
            }
          ) {
            Text("Cancel", color = NeutralText)
          }
        },
        containerColor = CardWhite,
        shape = RoundedCornerShape(20.dp)
      )
    }

    // ----------------------------------------------------
    // DIALOGS
    // ----------------------------------------------------

    // Change Name Dialog
    if (showNameChangeDialog) {
      var currentInput by remember { mutableStateOf(username) }
      var errText by remember { mutableStateOf<String?>(null) }
      
      Dialog(onDismissRequest = { showNameChangeDialog = false }) {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = CardWhite),
          modifier = Modifier.padding(12.dp)
        ) {
          Column(modifier = Modifier.padding(24.dp)) {
            Text(
              text = "Pick a name to go by",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = DarkText
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            
            Text(
              text = "Choose any custom handle. tindoZ, anonymous7, or whatever you find comfortable.",
              style = MaterialTheme.typography.bodySmall,
              color = NeutralText
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
              value = currentInput,
              onValueChange = { input ->
                currentInput = input.replace(" ", "")
                errText = when {
                  currentInput.length < 3 -> "Must be at least 3 characters."
                  currentInput.any { it.isWhitespace() } -> "No spaces allowed."
                  else -> null
                }
              },
              placeholder = { Text("Enter a nickname...") },
              isError = errText != null,
              singleLine = true,
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = BorderGrey
              ),
              supportingText = {
                if (errText != null) {
                  Text(errText!!, color = DangerRed)
                }
              },
              modifier = Modifier.fillMaxWidth().testTag("profile_username_field")
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End
            ) {
              TextButton(onClick = { showNameChangeDialog = false }) {
                Text("Cancel", color = NeutralText)
              }
              Spacer(modifier = Modifier.width(8.dp))
              Button(
                onClick = {
                  if (currentInput.length >= 3 && errText == null) {
                    viewModel.setUsername(currentInput)
                    showNameChangeDialog = false
                    Toast.makeText(context, "Username updated!", Toast.LENGTH_SHORT).show()
                  }
                },
                enabled = currentInput.length >= 3 && errText == null,
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
              ) {
                Text("Save")
              }
            }
          }
        }
      }
    }

    // Confirm Clear Dialog
    if (showClearConfirmDialog) {
      AlertDialog(
        onDismissRequest = { showClearConfirmDialog = false },
        confirmButton = {
          Button(
            onClick = {
              viewModel.clearAllData()
              showClearConfirmDialog = false
              onResetApp()
              Toast.makeText(context, "Storage and chat state cleared!", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
          ) {
            Text("Clear Everything")
          }
        },
        dismissButton = {
          TextButton(onClick = { showClearConfirmDialog = false }) {
            Text("Cancel", color = NeutralText)
          }
        },
        title = { Text("Are you absolutely sure?") },
        text = { Text("This handles total device storage erasure. All local keys, local mood check-ins, and local preferences settings will be wiped permanent.") },
        containerColor = CardWhite,
        modifier = Modifier.testTag("clear_dialog")
      )
    }

    // Volunteer Application Dialog
    if (showVolunteerDialog) {
      var selectedRole by remember { mutableStateOf("peer") }
      var textCampus by remember { mutableStateOf("") }
      var textContact by remember { mutableStateOf("") }
      var textBio by remember { mutableStateOf("") }

      Dialog(onDismissRequest = { showVolunteerDialog = false }) {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = CardWhite),
          modifier = Modifier.padding(4.dp)
        ) {
          Column(
            modifier = Modifier
              .padding(24.dp)
              .verticalScroll(rememberScrollState())
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Volunteer Application",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText
              )
              IconButton(onClick = { showVolunteerDialog = false }) {
                Icon(Icons.Default.Close, contentDescription = "Close dialog")
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Select Role Interest", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(modifier = Modifier.height(6.dp))

            // Choose role via flow chips
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              listOf(
                Pair("peer", "Peer Supporter"),
                Pair("pastor", "Faith Pastor"),
                Pair("clinical", "Clinical Aid")
              ).forEach { (rKey, label) ->
                val isSel = selectedRole == rKey
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { selectedRole = rKey }
                    .background(if (isSel) ForestGreen else OffWhite)
                    .border(1.dp, if (isSel) ForestGreen else BorderGrey, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                  Text(label, fontSize = 11.sp, color = if (isSel) Color.White else DarkText, fontWeight = FontWeight.Bold)
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Campus Room Field
            OutlinedTextField(
              value = textCampus,
              onValueChange = { textCampus = it },
              placeholder = { Text("University of Zimbabwe, HIT, NUST...") },
              label = { Text("Campus") },
              singleLine = true,
              colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen),
              modifier = Modifier.fillMaxWidth().testTag("volunteer_field_campus")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Contact Field
            OutlinedTextField(
              value = textContact,
              onValueChange = { textContact = it },
              placeholder = { Text("+263 77 111 2222") },
              label = { Text("Contact Phone / Whatsapp") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
              colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen),
              modifier = Modifier.fillMaxWidth().testTag("volunteer_field_contact")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Short Bio Field
            OutlinedTextField(
              value = textBio,
              onValueChange = { textBio = it },
              placeholder = { Text("Write a brief description of why you\'d like to assist other students...") },
              label = { Text("Short Bio") },
              minLines = 3,
              colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen),
              modifier = Modifier.fillMaxWidth().testTag("volunteer_field_bio")
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
              onClick = {
                if (textCampus.isNotBlank() && textContact.isNotBlank() && textBio.isNotBlank()) {
                  viewModel.applyAsVolunteer(
                    role = selectedRole,
                    campus = textCampus,
                    contact = textContact,
                    bio = textBio
                  ) {
                    viewModel.setToastMessage("Volunteer application submitted. Thank you for your leadership!")
                  }
                  showVolunteerDialog = false
                }
              },
              enabled = textCampus.isNotBlank() && textContact.isNotBlank() && textBio.isNotBlank(),
              colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("volunteer_submit_btn")
            ) {
              Text("Submit Application", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

@Composable
fun ProfileOptionRow(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  testTag: String,
  textColor: Color = MaterialTheme.colorScheme.onBackground,
  iconColor: Color = ForestGreen,
  onClick: () -> Unit
) {
  val BorderGrey = MaterialTheme.colorScheme.outline
  val WarmSand = MaterialTheme.colorScheme.tertiary
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .testTag(testTag)
      .padding(18.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Surface(
        color = if (iconColor == DangerRed) Color(0xFFFCE8E6) else WarmSand,
        shape = CircleShape,
        modifier = Modifier.size(36.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(18.dp)
          )
        }
      }
      
      Spacer(modifier = Modifier.width(16.dp))

      Text(
        text = label,
        style = MaterialTheme.typography.titleMedium.copy(
          color = textColor,
          fontWeight = FontWeight.SemiBold
        )
      )
    }

    Icon(
      imageVector = androidx.compose.material.icons.Icons.Default.Close,
      contentDescription = null,
      tint = BorderGrey.copy(alpha = 0.8f),
      modifier = Modifier.size(16.dp)
    )
  }
}
