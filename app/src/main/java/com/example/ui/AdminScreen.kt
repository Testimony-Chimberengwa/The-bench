package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminScreen(
  viewModel: MainViewModel,
  onBack: () -> Unit
) {
  var selectedTab by remember { mutableStateOf(0) }
  val pendingTestimonials by viewModel.pendingTestimonials.collectAsStateWithLifecycle()
  val allAdvicePosts by viewModel.allAdvicePosts.collectAsStateWithLifecycle()
  val allVolunteersAdmin by viewModel.allVolunteersAdmin.collectAsStateWithLifecycle()
  val volunteerApplications by viewModel.volunteerApplications.collectAsStateWithLifecycle()

  // Pull latest data from backend on load
  LaunchedEffect(Unit) {
    viewModel.syncAdminData()
  }

  Scaffold(
    topBar = {
      Surface(
        color = ForestGreen,
        contentColor = Color.White,
        tonalElevation = 6.dp
      ) {
        Column {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .statusBarsPadding()
              .height(56.dp)
              .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.testTag("admin_back_btn")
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
                text = "The Bench Administration",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 20.sp,
                  color = Color.White
                )
              )
              Text(
                text = "Zimbabwe Campus Moderation Desk",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = WarmSand.copy(alpha = 0.9f)
                )
              )
            }
          }

          // Tabs
          TabRow(
            selectedTabIndex = selectedTab,
            containerColor = ForestGreen,
            contentColor = Color.White,
            indicator = { tabPositions ->
              TabRowDefaults.SecondaryIndicator(
                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                color = WarmSand
              )
            }
          ) {
            Tab(
              selected = selectedTab == 0,
              onClick = { selectedTab = 0 },
              modifier = Modifier.testTag("admin_tab_testimonials")
            ) {
              Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                Text(
                  "Stories", 
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                    color = if (selectedTab == 0) WarmSand else Color.White.copy(alpha = 0.8f)
                  )
                )
              }
            }
            Tab(
              selected = selectedTab == 1,
              onClick = { selectedTab = 1 },
              modifier = Modifier.testTag("admin_tab_advice")
            ) {
              Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                Text(
                  "Advice Guides", 
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                    color = if (selectedTab == 1) WarmSand else Color.White.copy(alpha = 0.8f)
                  )
                )
              }
            }
            Tab(
              selected = selectedTab == 2,
              onClick = { selectedTab = 2 },
              modifier = Modifier.testTag("admin_tab_volunteers")
            ) {
              Box(modifier = Modifier.padding(14.dp), contentAlignment = Alignment.Center) {
                Text(
                  "Volunteers", 
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium,
                    color = if (selectedTab == 2) WarmSand else Color.White.copy(alpha = 0.8f)
                  )
                )
              }
            }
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
      when (selectedTab) {
        0 -> TestimonialsModerationTab(
          pendingTestimonials = pendingTestimonials,
          onApprove = viewModel::approveTestimonial,
          onReject = viewModel::rejectTestimonial
        )
        1 -> AdvicePostsTab(
          posts = allAdvicePosts,
          onAddPost = viewModel::addAdvicePost,
          onDeletePost = viewModel::deleteAdvicePost
        )
        2 -> VolunteersManagementTab(
          volunteers = allVolunteersAdmin,
          applications = volunteerApplications,
          onToggleAvailability = viewModel::toggleVolunteerAvailability,
          onOnboard = viewModel::addVolunteer,
          onPromote = viewModel::promoteApplication,
          onDeleteApplication = { id -> viewModel.rejectTestimonial(id) /* reuses simple clean function or we can add deleteApp method */ }
        )
      }
    }
  }
}

// ----------------------------------------------------
// TAB 1: TESTIMONIALS MODERATION
// ----------------------------------------------------
@Composable
fun TestimonialsModerationTab(
  pendingTestimonials: List<Testimonial>,
  onApprove: (String) -> Unit,
  onReject: (String) -> Unit
) {
  if (pendingTestimonials.isEmpty()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(24.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Surface(
        color = WarmSand,
        shape = CircleShape,
        modifier = Modifier.size(72.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = "No submissions",
            tint = ForestGreen,
            modifier = Modifier.size(32.dp)
          )
        }
      }
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "All Stories Moderated",
        style = MaterialTheme.typography.titleLarge.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "The review queue is completely clean! Fresh submissions from Zim students will appear here for review.",
        style = MaterialTheme.typography.bodyMedium.copy(color = DarkText, textAlign = TextAlign.Center),
        modifier = Modifier.padding(horizontal = 16.dp)
      )
    }
  } else {
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      item {
        Text(
          text = "Pending Student Stories (${pendingTestimonials.size})",
          style = MaterialTheme.typography.titleLarge.copy(color = DarkText, fontWeight = FontWeight.Bold),
          modifier = Modifier.padding(bottom = 8.dp)
        )
      }
      items(pendingTestimonials, key = { it.id }) { item ->
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = CardWhite),
          border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
          modifier = Modifier.fillMaxWidth().testTag("pending_item_${item.id}")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Surface(
                color = ForestGreen,
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  text = item.category,
                  color = Color.White,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
              Text(
                text = item.handle,
                style = MaterialTheme.typography.labelMedium.copy(
                  color = NeutralText,
                  fontWeight = FontWeight.Bold
                )
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = item.content,
              style = MaterialTheme.typography.bodyMedium.copy(
                color = DarkText,
                lineHeight = 20.sp
              )
            )

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = BorderGrey)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically
            ) {
              TextButton(
                onClick = { onReject(item.id) },
                colors = ButtonDefaults.textButtonColors(contentColor = DangerRed),
                modifier = Modifier.testTag("reject_btn_${item.id}")
              ) {
                Icon(Icons.Default.Delete, contentDescription = "Reject", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Delete / Reject", fontWeight = FontWeight.Bold)
              }

              Spacer(modifier = Modifier.width(16.dp))

              Button(
                onClick = { onApprove(item.id) },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .height(40.dp)
                  .testTag("approve_btn_${item.id}")
              ) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Approve", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Approve & Publish", fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }
}

// ----------------------------------------------------
// TAB 2: ADVICE POSTS TAB
// ----------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvicePostsTab(
  posts: List<AdvicePost>,
  onAddPost: (String, String, String) -> Unit,
  onDeletePost: (String) -> Unit
) {
  val scrollState = rememberScrollState()
  var titleInput by remember { mutableStateOf("") }
  var tagInput by remember { mutableStateOf("") }
  var bodyInput by remember { mutableStateOf("") }
  var isPublishing by remember { mutableStateOf(false) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(16.dp)
  ) {
    // A: Add Advice Guide Card Form
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = "Onboard Campus Advisory Guide",
          style = MaterialTheme.typography.titleLarge.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
        )
        Text(
          text = "Compose a peer health guide to support Zimbabwe students.",
          style = MaterialTheme.typography.bodySmall.copy(color = NeutralText),
          modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
          value = titleInput,
          onValueChange = { titleInput = it },
          label = { Text("Article Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("advice_title_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen)
        )

        OutlinedTextField(
          value = tagInput,
          onValueChange = { tagInput = it },
          label = { Text("Category Tag (e.g. Exams, HIV, Addiction, Anxiety)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("advice_tag_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen)
        )

        OutlinedTextField(
          value = bodyInput,
          onValueChange = { bodyInput = it },
          label = { Text("Supportive Guidance Content (CBT Focus)") },
          modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .padding(bottom = 16.dp)
            .testTag("advice_body_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen),
          maxLines = 10
        )

        Button(
          onClick = {
            if (titleInput.isNotEmpty() && tagInput.isNotEmpty() && bodyInput.isNotEmpty()) {
              onAddPost(titleInput, tagInput, bodyInput)
              titleInput = ""
              tagInput = ""
              bodyInput = ""
            }
          },
          enabled = titleInput.isNotEmpty() && tagInput.isNotEmpty() && bodyInput.isNotEmpty(),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("advice_publish_btn"),
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text("Publish Guide Offline & Live", fontWeight = FontWeight.Bold)
        }
      }
    }

    // B: Existing advisory list
    Text(
      text = "Active advisory entries (${posts.size})",
      style = MaterialTheme.typography.titleLarge.copy(color = DarkText, fontWeight = FontWeight.Bold),
      modifier = Modifier.padding(bottom = 12.dp)
    )

    posts.forEach { item ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp)
          .testTag("guide_item_${item.id}")
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Surface(
                color = WarmSand,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.padding(bottom = 6.dp)
              ) {
                Text(
                  text = item.tag,
                  color = ForestGreen,
                  fontWeight = FontWeight.Bold,
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
              Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold)
              )
            }
            IconButton(
              onClick = { onDeletePost(item.id) },
              modifier = Modifier.testTag("delete_guide_btn_${item.id}")
            ) {
              Icon(Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed)
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = item.body,
            style = MaterialTheme.typography.bodySmall.copy(color = DarkText, lineHeight = 16.sp),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

// ----------------------------------------------------
// TAB 3: VOLUNTEERS & APPLICATIONS TAB
// ----------------------------------------------------
@Composable
fun VolunteersManagementTab(
  volunteers: List<Volunteer>,
  applications: List<VolunteerApplication>,
  onToggleAvailability: (String, Boolean) -> Unit,
  onOnboard: (String, String, String, String, String, String, String) -> Unit,
  onPromote: (String) -> Unit,
  onDeleteApplication: (String) -> Unit
) {
  val scrollState = rememberScrollState()

  // Onboard manual states
  var nameIn by remember { mutableStateOf("") }
  var roleIn by remember { mutableStateOf("peer") }
  var campusIn by remember { mutableStateOf("") }
  var phoneIn by remember { mutableStateOf("") }
  var whatsappIn by remember { mutableStateOf("") }
  var emailIn by remember { mutableStateOf("") }
  var bioIn by remember { mutableStateOf("") }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(16.dp)
  ) {
    // Segment A: Student Application Queue
    Text(
      text = "Volunteer Candidate Applications (${applications.size})",
      style = MaterialTheme.typography.titleLarge.copy(color = DarkText, fontWeight = FontWeight.Bold),
      modifier = Modifier.padding(bottom = 12.dp)
    )

    if (applications.isEmpty()) {
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
      ) {
        Column(
          modifier = Modifier.padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Icon(Icons.Default.Group, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(36.dp))
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = "No pending candidate petitions.",
            style = MaterialTheme.typography.bodyMedium.copy(color = DarkText, fontWeight = FontWeight.Medium),
            textAlign = TextAlign.Center
          )
        }
      }
    } else {
      applications.forEach { item ->
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = CardWhite),
          border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
          modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("app_item_${item.id}")
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Requested Role: " + item.role.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
              )
              Text(
                text = "Contact: " + item.contact,
                style = MaterialTheme.typography.labelSmall.copy(color = NeutralText, fontWeight = FontWeight.Bold)
              )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Campus: " + item.campus,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = DarkText)
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = item.bio,
              style = MaterialTheme.typography.bodySmall.copy(color = DarkText, lineHeight = 16.sp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center
            ) {
              Button(
                onClick = { onPromote(item.id) },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("promote_btn_${item.id}")
              ) {
                Icon(Icons.Default.Check, contentDescription = "Approve")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Promote to Peer Counselor", fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Segment B: Add Peer Counselor Card (Manual Onboarding)
    Card(
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = CardWhite),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = "Onboard Peer Counselor Manually",
          style = MaterialTheme.typography.titleLarge.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
        )
        Text(
          text = "Instantly register a clinical professional, peer educator, or pastor.",
          style = MaterialTheme.typography.bodySmall.copy(color = NeutralText),
          modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
          value = nameIn,
          onValueChange = { nameIn = it },
          label = { Text("Display Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("v_name_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen)
        )

        // Simple input for Role selector
        OutlinedTextField(
          value = roleIn,
          onValueChange = { roleIn = it },
          label = { Text("Designated Role (peer, clinical, pastor)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("v_role_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen)
        )

        OutlinedTextField(
          value = campusIn,
          onValueChange = { campusIn = it },
          label = { Text("Assigned University") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("v_campus_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen)
        )

        OutlinedTextField(
          value = phoneIn,
          onValueChange = { phoneIn = it },
          label = { Text("Contact Phone") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("v_phone_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen)
        )

        OutlinedTextField(
          value = whatsappIn,
          onValueChange = { whatsappIn = it },
          label = { Text("WhatsApp details (or phone)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("v_whatsapp_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen)
        )

        OutlinedTextField(
          value = emailIn,
          onValueChange = { emailIn = it },
          label = { Text("Email address") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("v_email_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen)
        )

        OutlinedTextField(
          value = bioIn,
          onValueChange = { bioIn = it },
          label = { Text("Private background bio brief") },
          modifier = Modifier.fillMaxWidth().height(80.dp).padding(bottom = 16.dp).testTag("v_bio_input"),
          colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ForestGreen),
          maxLines = 4
        )

        Button(
          onClick = {
            if (nameIn.isNotEmpty() && campusIn.isNotEmpty() && phoneIn.isNotEmpty()) {
              onOnboard(nameIn, roleIn, campusIn, phoneIn, whatsappIn, emailIn, bioIn)
              nameIn = ""
              campusIn = ""
              phoneIn = ""
              whatsappIn = ""
              emailIn = ""
              bioIn = ""
            }
          },
          enabled = nameIn.isNotEmpty() && campusIn.isNotEmpty() && phoneIn.isNotEmpty(),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("v_submit_btn"),
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(Icons.Default.Add, contentDescription = null)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Onboard and Activate", fontWeight = FontWeight.Bold)
        }
      }
    }

    // Segment C: Active list of Peer Counselors
    Text(
      text = "Active Counselors database (${volunteers.size})",
      style = MaterialTheme.typography.titleLarge.copy(color = DarkText, fontWeight = FontWeight.Bold),
      modifier = Modifier.padding(bottom = 12.dp)
    )

    volunteers.forEach { item ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp)
          .testTag("vol_card_${item.id}")
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = item.displayName,
                style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold)
              )
              Text(
                text = "Campus: " + item.campus,
                style = MaterialTheme.typography.bodySmall.copy(color = NeutralText)
              )
              Text(
                text = "Role: " + item.role.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
              )
            }

            // Simple availability toggle switch
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = if (item.isAvailable) "ONLINE 🟢" else "OFFLINE ⚪",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  color = if (item.isAvailable) ForestGreen else NeutralText
                ),
                modifier = Modifier.padding(end = 6.dp)
              )
              Switch(
                checked = item.isAvailable,
                onCheckedChange = { checked -> onToggleAvailability(item.id, checked) },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = ForestGreen,
                  uncheckedThumbColor = Color.LightGray,
                  uncheckedTrackColor = BorderGrey
                ),
                modifier = Modifier.testTag("vol_toggle_${item.id}")
              )
            }
          }
        }
      }
    }
  }
}
