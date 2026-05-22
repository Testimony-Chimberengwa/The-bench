package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.SafetyCheck
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.data.AdvicePost
import com.example.data.Testimonial
import com.example.ui.theme.*

@Composable
fun StoriesScreen(viewModel: MainViewModel) {
  var activeSubTab by remember { mutableStateOf("STORIES") } // STORIES | ADVICE
  val testimonials by viewModel.approvedTestimonials.collectAsStateWithLifecycle()
  val advicePosts by viewModel.allAdvicePosts.collectAsStateWithLifecycle()

  var showShareModal by remember { mutableStateOf(false) }
  var selectedPostForModal by remember { mutableStateOf<AdvicePost?>(null) }
  val context = LocalContext.current

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(OffWhite)
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // ----------------------------------------------------
      // PINNED CHIP SELECTORS AT TOP
      // ----------------------------------------------------
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Button(
          onClick = { activeSubTab = "STORIES" },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (activeSubTab == "STORIES") ForestGreen else WarmSand,
            contentColor = if (activeSubTab == "STORIES") Color.White else ForestGreen
          ),
          shape = RoundedCornerShape(28.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("stories_subtab_pill_stories")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Student Stories", fontWeight = FontWeight.Bold)
          }
        }

        Button(
          onClick = { activeSubTab = "ADVICE" },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (activeSubTab == "ADVICE") ForestGreen else WarmSand,
            contentColor = if (activeSubTab == "ADVICE") Color.White else ForestGreen
          ),
          shape = RoundedCornerShape(28.dp),
          modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .testTag("stories_subtab_pill_advice")
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Advice Posts", fontWeight = FontWeight.Bold)
          }
        }
      }

      // ----------------------------------------------------
      // SECTION RENDERER
      // ----------------------------------------------------
      AnimatedContent(
        targetState = activeSubTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "stories_section_anim"
      ) { subTab ->
        when (subTab) {
          "STORIES" -> StoriesSectionList(
            testimonials = testimonials,
            viewModel = viewModel
          )
          "ADVICE" -> AdviceSectionList(
            posts = advicePosts,
            onPostClick = { selectedPostForModal = it }
          )
        }
      }
    }

    // ----------------------------------------------------
    // FLOATING ACTION BUTTON (Only shown for Student Stories subtab)
    // ----------------------------------------------------
    AnimatedVisibility(
      visible = activeSubTab == "STORIES",
      enter = scaleIn() + fadeIn(),
      exit = scaleOut() + fadeOut(),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(bottom = 24.dp, end = 20.dp)
    ) {
      FloatingActionButton(
        onClick = { showShareModal = true },
        containerColor = ForestGreen,
        contentColor = Color.White,
        modifier = Modifier.testTag("share_story_fab"),
        shape = CircleShape
      ) {
        Icon(Icons.Default.Add, contentDescription = "Share your story")
      }
    }

    // ----------------------------------------------------
    // MODAL DIALOGS
    // ----------------------------------------------------
    if (showShareModal) {
      ShareStoryDialog(
        onDismiss = { showShareModal = false },
        onSubmit = { content, category ->
          viewModel.shareStory(content, category) {
            viewModel.setToastMessage("Your story is in review. Thank you for your courage.")
          }
          showShareModal = false
        }
      )
    }

    if (selectedPostForModal != null) {
      AdviceDetailDialog(
        post = selectedPostForModal!!,
        onDismiss = { selectedPostForModal = null }
      )
    }
  }
}

// ----------------------------------------------------
// TESTIMONIALS SECTION LIST
// ----------------------------------------------------
@Composable
fun StoriesSectionList(
  testimonials: List<Testimonial>,
  viewModel: MainViewModel
) {
  if (testimonials.isEmpty()) {
    Box(
      modifier = Modifier.fillMaxSize().padding(32.dp),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("🌻", fontSize = 48.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          "No student stories posted yet.",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = DarkText
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          "Tap the '+' icon to share your experience anonymized.",
          style = MaterialTheme.typography.bodySmall,
          color = NeutralText,
          textAlign = TextAlign.Center
        )
      }
    }
  } else {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      items(testimonials, key = { it.id }) { testimonial ->
        TestimonialCard(
          testimonial = testimonial,
          hasReacted = viewModel.hasReactedToTestimonial(testimonial.id),
          onReactClick = { viewModel.reactToTestimonial(testimonial.id) }
        )
      }
      item {
        Spacer(modifier = Modifier.height(80.dp)) // Padding for FAB
      }
    }
  }
}

@Composable
fun TestimonialCard(
  testimonial: Testimonial,
  hasReacted: Boolean,
  onReactClick: () -> Unit
) {
  var isExpanded by remember { mutableStateOf(false) }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("testimonial_card_${testimonial.id}"),
    shape = RoundedCornerShape(28.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
    colors = CardDefaults.cardColors(containerColor = CardWhite),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      // Top row: Campus nickname + Category badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Text(
          text = testimonial.handle,
          style = MaterialTheme.typography.titleMedium.copy(
            color = DarkText,
            fontWeight = FontWeight.Bold
          )
        )

        // Custom categorized tags
        Surface(
          color = PrimaryContainerColor,
          shape = RoundedCornerShape(8.dp)
        ) {
          Text(
            text = testimonial.category,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = ForestGreen,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Main Text Body
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { isExpanded = !isExpanded }
      ) {
        Text(
          text = testimonial.content,
          style = MaterialTheme.typography.bodyMedium.copy(
            color = DarkText,
            lineHeight = 22.sp
          ),
          maxLines = if (isExpanded) Int.MAX_VALUE else 4,
          overflow = TextOverflow.Ellipsis
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
          text = if (isExpanded) "Show less" else "Read more",
          color = ForestGreen,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Divider(
        modifier = Modifier.padding(vertical = 14.dp),
        color = BorderGrey
      )

      // Reaction counts
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onReactClick() }
            .testTag("reaction_heart_${testimonial.id}")
            .padding(6.dp)
        ) {
          Icon(
            imageVector = if (hasReacted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = "Me-Too Like count",
            tint = if (hasReacted) DangerRed else NeutralText,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Me too (${testimonial.reactionsCount})",
            color = if (hasReacted) DangerRed else NeutralText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
          )
        }

        // Subtext showing the local note indicators
        Text(
          text = "Anonymous share",
          fontSize = 12.sp,
          color = NeutralText
        )
      }
    }
  }
}

// ----------------------------------------------------
// ADVICE POSTS SECTION LIST
// ----------------------------------------------------
@Composable
fun AdviceSectionList(
  posts: List<AdvicePost>,
  onPostClick: (AdvicePost) -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    items(posts, key = { it.id }) { post ->
      AdvicePostCard(post = post, onClick = { onPostClick(post) })
    }
    item {
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
fun AdvicePostCard(post: AdvicePost, onClick: () -> Unit) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable { onClick() }
      .testTag("advice_card_${post.title.lowercase().replace(" ", "_").take(15)}"),
    shape = RoundedCornerShape(28.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
    colors = CardDefaults.cardColors(containerColor = CardWhite),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Column(modifier = Modifier.padding(20.dp)) {
      Surface(
        color = WarmSand,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.align(Alignment.Start)
      ) {
        Text(
          text = post.tag,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = DarkText,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = post.title,
        style = MaterialTheme.typography.titleMedium.copy(
          color = DarkText,
          fontWeight = FontWeight.Bold
        )
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = post.body,
        style = MaterialTheme.typography.bodyMedium.copy(
          color = NeutralText,
          lineHeight = 20.sp
        ),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
      )

      Spacer(modifier = Modifier.height(12.dp))

      Text(
        text = "Read advice post • 1-2 min read",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = ForestGreen
      )
    }
  }
}

// ----------------------------------------------------
// SHARE TESTIMONIAL BOTTOM-DIALOG (MODAL FORM)
// ----------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShareStoryDialog(
  onDismiss: () -> Unit,
  onSubmit: (content: String, category: String) -> Unit
) {
  var storyText by remember { mutableStateOf("") }
  var chosenCategory by remember { mutableStateOf("Mental Health") }

  val categories = listOf("Mental Health", "Relationships", "Substance Use", "HIV", "General")

  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight()
        .padding(4.dp),
      shape = RoundedCornerShape(28.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
      Column(
        modifier = Modifier.padding(24.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Share your story",
            style = MaterialTheme.typography.titleMedium.copy(
              color = DarkText,
              fontWeight = FontWeight.Bold
            )
          )
          
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close dialog")
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Reassurance card
        Card(
          colors = CardDefaults.cardColors(containerColor = PrimaryContainerColor.copy(alpha = 0.5f)),
          modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.SafetyCheck, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              "Full anonymity: We strip all metadata from your text before processing.",
              color = ForestGreen,
              style = MaterialTheme.typography.bodySmall,
              lineHeight = 14.sp
            )
          }
        }

        Text(
          text = "Select Category",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = DarkText,
          modifier = Modifier.padding(bottom = 8.dp)
        )

        // Select Category via lovely Flow Row chips
        FlowRow(
          modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          categories.forEach { cat ->
            val isSelected = cat == chosenCategory
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable { chosenCategory = cat }
                .background(if (isSelected) ForestGreen else OffWhite)
                .border(1.dp, if (isSelected) ForestGreen else BorderGrey, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
              Text(
                text = cat,
                fontSize = 12.sp,
                color = if (isSelected) Color.White else DarkText,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }

        OutlinedTextField(
          value = storyText,
          onValueChange = { storyText = it },
          placeholder = { Text("Write anything ... No names, no student IDs, or any other private particulars.") },
          minLines = 5,
          maxLines = 8,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ForestGreen,
            unfocusedBorderColor = BorderGrey
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("write_story_textarea"),
          keyboardOptions = KeyboardOptions.Default.copy(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Default
          )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
          onClick = {
            if (storyText.trim().isNotEmpty()) {
              onSubmit(storyText, chosenCategory)
            }
          },
          enabled = storyText.trim().isNotEmpty(),
          colors = ButtonDefaults.buttonColors(
            containerColor = ForestGreen,
            contentColor = Color.White,
            disabledContainerColor = BorderGrey,
            disabledContentColor = NeutralText
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("submit_story_btn")
        ) {
          Text("Submit Anonymously", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

// ----------------------------------------------------
// FULL ADVICE POST DETAIL DIALOG
// ----------------------------------------------------
@Composable
fun AdviceDetailDialog(
  post: AdvicePost,
  onDismiss: () -> Unit
) {
  Dialog(onDismissRequest = onDismiss) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight()
        .padding(4.dp),
      shape = RoundedCornerShape(28.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
      colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
      Column(
        modifier = Modifier.padding(24.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            color = WarmSand,
            shape = RoundedCornerShape(8.dp)
          ) {
            Text(
              text = post.tag,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = DarkText,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
          }

          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close dialog")
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
          text = post.title,
          style = MaterialTheme.typography.titleLarge.copy(
            color = DarkText,
            fontWeight = FontWeight.Bold
          )
        )

        Spacer(modifier = Modifier.height(14.dp))

        Divider(color = BorderGrey)

        Spacer(modifier = Modifier.height(14.dp))

        // Scrollable story body
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 280.dp)
        ) {
          Text(
            text = post.body.replace("\\n", "\n"),
            style = MaterialTheme.typography.bodyMedium.copy(
              color = DarkText,
              lineHeight = 22.sp
            ),
            modifier = Modifier.fillMaxWidth()
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
          onClick = onDismiss,
          colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        ) {
          Text("Back to Advice", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}
