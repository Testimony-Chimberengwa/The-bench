package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*

data class NavigatorLocation(
  val id: String,
  val name: String,
  val icon: androidx.compose.ui.graphics.vector.ImageVector,
  val perimeterGuide: String,
  val last50mSteps: List<String>,
  val landmarks: List<Landmark>
)

data class Landmark(
  val name: String,
  val x: Float, // percentage coordinates 0..1 for drawing on Map Canvas
  val y: Float,
  val color: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FindScreen(viewModel: MainViewModel? = null) {
  val context = LocalContext.current
  var selectedLocation by remember { mutableStateOf<NavigatorLocation?>(null) }
  var isShieldActive by remember { mutableStateOf(false) }
  var isMapExpanded by remember { mutableStateOf(false) }
  var customSearchQuery by remember { mutableStateOf("") }

  val isDarkMode by if (viewModel != null) {
    viewModel.isDarkMode.collectAsState(initial = false)
  } else {
    remember { mutableStateOf(false) }
  }

  // Shadow static color definitions with dynamic MaterialTheme tokens to support dark mode adaptively
  val OffWhite = MaterialTheme.colorScheme.background
  val CardWhite = MaterialTheme.colorScheme.surface
  val BorderGrey = MaterialTheme.colorScheme.outline
  val DarkText = MaterialTheme.colorScheme.onBackground
  val NeutralText = MaterialTheme.colorScheme.onSurfaceVariant

  // Seed standard Zimbabwe campus directories
  val campusLocations = remember {
    listOf(
      NavigatorLocation(
        id = "clinic",
        name = "Campus Clinic",
        icon = Icons.Default.LocationOn,
        perimeterGuide = "Walk East 150m from the Main Library past the Computer Science Annex building. Turn North at the sports grounds fence. The Clinic is the beige single-story compound straight ahead on your left.",
        last50mSteps = listOf(
          "Approach from the quiet gravel walkway alongside the CS Annex to avoid the main paved square.",
          "Look for the smaller side entrance under the green porch (labeled Wellness Wing). This avoids entering the busy main reception hall.",
          "Walk straight inside to the second bench and sit down. This avoids having to sign the clinic's front-desk register."
        ),
        landmarks = listOf(
          Landmark("Library", 0.15f, 0.5f, ForestGreen),
          Landmark("CS Annex", 0.45f, 0.45f, WarmSand),
          Landmark("Sports Field", 0.75f, 0.3f, Color(0xFF8BC34A)),
          Landmark("Clinic", 0.82f, 0.65f, DangerRed)
        )
      ),
      NavigatorLocation(
        id = "counseling",
        name = "Counseling Office",
        icon = Icons.Default.Favorite,
        perimeterGuide = "From the Faculty of Arts central courtyard, head South towards Lecture Theatre 1. Walk past the student common pool and make a right. Block B is situated near the garden rows.",
        last50mSteps = listOf(
          "Use the rear sliding library fire exit corridor rather than passing the central block lobby counter.",
          "Take the staircase down to the ground floor. The corridor is generally silent with low student traffic.",
          "Walk right into Room 12 — there is no receptionist. Simply sit on the couch or wait next to the noticeboard."
        ),
        landmarks = listOf(
          Landmark("Arts Courtyard", 0.2f, 0.3f, WarmSand),
          Landmark("Theatre 1", 0.5f, 0.4f, ForestGreen),
          Landmark("Block B", 0.8f, 0.7f, ForestGreen)
        )
      ),
      NavigatorLocation(
        id = "testing",
        name = "HIV Testing Center",
        icon = Icons.Default.Lock,
        perimeterGuide = "Proceed to the far western campus quadrant, behind the high Science Laboratories block. The wellness testing annex is located 80 meters behind the chemistry wing.",
        last50mSteps = listOf(
          "Avoid using the main chemistry double-doors. Instead, walk down the paved side lawn path.",
          "Look for the quiet wooden door labeled 'Wellness Annex'. Slip straight inside without knocking.",
          "Take a seat on the second green bench next to the water dispenser. Peer testing kits are readily available."
        ),
        landmarks = listOf(
          Landmark("Main Square", 0.1f, 0.4f, WarmSand),
          Landmark("Chem Wing", 0.55f, 0.5f, ForestGreen),
          Landmark("Wellness Annex", 0.85f, 0.55f, DangerRed)
        )
      ),
      NavigatorLocation(
        id = "free_contraceptives",
        name = "Free Contraceptives",
        icon = Icons.Default.Info,
        perimeterGuide = "Stocked inside the Student Union Welfare hall. Go to the rear wing, situated behind the main dining complex and common lounge.",
        last50mSteps = listOf(
          "Enter through the side door marked 'Deliveries Only'—this lets you bypass the student cafeteria queues.",
          "Walk straight towards the self-help glass cabinet near the first aid station.",
          "Help yourself from the open containers. There is no supervisor, list, or check-out sheet required."
        ),
        landmarks = listOf(
          Landmark("Dining Hall", 0.25f, 0.4f, ForestGreen),
          Landmark("Welfare Hall", 0.75f, 0.6f, WarmSand)
        )
      ),
      NavigatorLocation(
        id = "arv_pickup",
        name = "ARV Pickup Point",
        icon = Icons.Default.Send,
        perimeterGuide = "Tucked behind the pharmaceutical classrooms block. Follow the gravel trail 100m West from the old dining gardens.",
        last50mSteps = listOf(
          "Approach path behind the green storage containers to shield yourself from people at the dining hall tables.",
          "Slide open the rear metal door labeled 'Study Lab D'—this is a discrete pharmacy dispensary.",
          "Place your collection slip in the plastic tray on the desk, then wait on the corner stool. A volunteer will fetch your kit shortly."
        ),
        landmarks = listOf(
          Landmark("Old Gardens", 0.3f, 0.3f, Color(0xFF4CAF50)),
          Landmark("Pharmacy Block", 0.75f, 0.7f, WarmSand)
        )
      ),
      NavigatorLocation(
        id = "safe_house",
        name = "Safe House / Crisis",
        icon = Icons.Default.Home,
        perimeterGuide = "In the quiet cottage quadrant behind university staff accommodation. Walk 300m West along the jacaranda-lined driveway from Residential Block C.",
        last50mSteps = listOf(
          "Approach via the Jacaranda tree row rather than using the main paved hostel lane.",
          "Open the small brown gate. Walk directly to the side cabin doors.",
          "The door is unlocked. Push inside and sit in the lounge; the crisis team duty officer will be with you instantly."
        ),
        landmarks = listOf(
          Landmark("Hostel Block C", 0.2f, 0.4f, ForestGreen),
          Landmark("Jacaranda Lane", 0.55f, 0.55f, Color(0xFF9C27B0)),
          Landmark("Safe House", 0.85f, 0.75f, ForestGreen)
        )
      )
    )
  }

  Box(modifier = Modifier.fillMaxSize()) {
    if (isShieldActive) {
      // ----------------------------------------------------
      // HIGH FIDELITY COVER SHIELD (Timetable Camouflage)
      // ----------------------------------------------------
      Column(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.White)
          .padding(20.dp)
          .clickable { isShieldActive = false } // Tap anywhere to dismiss cover instantly!
          .testTag("camouflage_shield_view")
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "UNIVERSITY OF ZIMBABWE",
            style = MaterialTheme.typography.labelMedium.copy(color = Color.DarkGray, fontWeight = FontWeight.Bold)
          )
          Text(
            text = "CODE: LTS-2026",
            style = MaterialTheme.typography.labelSmall.copy(color = Color.LightGray)
          )
        }
        Text(
          text = "Official Academic Lecture Timetable",
          style = MaterialTheme.typography.titleLarge.copy(color = Color.Black, fontWeight = FontWeight.Bold),
          modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
          text = "Semester 1 — Department of Science Education",
          style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray),
          modifier = Modifier.padding(bottom = 16.dp)
        )
        Divider(color = Color.LightGray)
        Spacer(modifier = Modifier.height(16.dp))

        listOf(
          "08:00 - 09:30" to "CHM301 - Organic Chemistry II (Science Annex B)",
          "09:30 - 11:00" to "CSC201 - Advanced Data Structures (CS Lab 3)",
          "11:00 - 12:30" to "MAT102 - Calculus & Science (MP Hall Gym)",
          "13:30 - 15:00" to "PHL101 - Engineering Methods (Room Arts 12)",
          "15:00 - 16:30" to "CSC205 - Discrete Mathematics (Block E)"
        ).forEach { (time, subject) ->
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            Text(
              text = time, 
              fontWeight = FontWeight.Bold, 
              color = Color.Gray, 
              fontSize = 12.sp, 
              modifier = Modifier.width(90.dp)
            )
            Text(
              text = subject, 
              color = Color.DarkGray, 
              fontSize = 12.sp
            )
          }
          Divider(color = Color.LightGray.copy(alpha = 0.5f))
        }

        Spacer(modifier = Modifier.weight(1f))
        Text(
          text = "Tapping anywhere on screen will slide back to previous view.",
          style = MaterialTheme.typography.bodySmall.copy(color = Color.LightGray),
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        )
      }
    } else {
      if (selectedLocation != null) {
        // ----------------------------------------------------
        // NAVIGATOR SCREEN (Two-Phase Sensory Directions)
        // ----------------------------------------------------
        val loc = selectedLocation!!
        var currentPhase by remember { mutableStateOf(0) } // 0 = Perimeter, 1 = Last 50 Meters
        var activeStepIndex by remember { mutableStateOf(0) }
        var showMoodCheckInDialog by remember { mutableStateOf(false) }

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
                    .padding(horizontal = 8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  IconButton(
                    onClick = { selectedLocation = null },
                    modifier = Modifier.testTag("navigator_back_btn")
                  ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(
                      text = loc.name,
                      style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                      )
                    )
                    Text(
                      text = "Discrete Campus Navigator",
                      style = MaterialTheme.typography.bodySmall.copy(
                        color = WarmSand.copy(alpha = 0.9f)
                      )
                    )
                  }
                }

                // Segments Tab Row
                TabRow(
                  selectedTabIndex = currentPhase,
                  containerColor = ForestGreen,
                  contentColor = Color.White,
                  indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                      Modifier.tabIndicatorOffset(tabPositions[currentPhase]),
                      color = WarmSand
                    )
                  }
                ) {
                  Tab(
                    selected = currentPhase == 0,
                    onClick = { currentPhase = 0 },
                    modifier = Modifier.testTag("segment_perimeter")
                  ) {
                    Box(modifier = Modifier.padding(12.dp)) {
                      Text("1. Perimeter Area", color = if (currentPhase == 0) WarmSand else Color.White)
                    }
                  }
                  Tab(
                    selected = currentPhase == 1,
                    onClick = { currentPhase = 1 },
                    modifier = Modifier.testTag("segment_stealth")
                  ) {
                    Box(modifier = Modifier.padding(12.dp)) {
                      Text("2. Last 50 Meters", color = if (currentPhase == 1) WarmSand else Color.White)
                    }
                  }
                }
              }
            }
          },
          floatingActionButton = {
            // Quick Shield floating trigger button!
            ExtendedFloatingActionButton(
              onClick = { isShieldActive = true },
              containerColor = DangerRed,
              contentColor = Color.White,
              icon = { Icon(Icons.Default.Lock, contentDescription = null) },
              text = { Text("Quick Shield", fontWeight = FontWeight.Bold) },
              modifier = Modifier.testTag("quick_shield_fab")
            )
          },
          containerColor = OffWhite
        ) { paddingValues ->
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(paddingValues)
              .padding(16.dp)
          ) {
            // Offline GPS Banner
            Card(
              colors = CardDefaults.cardColors(containerColor = WarmSand.copy(alpha = 0.5f)),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = ForestGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "Offline GPS Mode Active — No internet required",
                  style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen
                  )
                )
              }
            }

            if (currentPhase == 0) {
              // PHASE 1: PERIMETER MAP NAVIGATION
              var isLiveMapActive by remember { mutableStateOf(true) }
              
              Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Campus Location Area Map",
                  style = MaterialTheme.typography.titleMedium.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
                )
                
                // Toggle mode selection
                Row(
                  modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(BorderGrey)
                    .padding(2.dp)
                ) {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (isLiveMapActive) ForestGreen else Color.Transparent)
                      .clickable { isLiveMapActive = true }
                      .padding(horizontal = 10.dp, vertical = 6.dp)
                  ) {
                    Text("Live Map", color = if (isLiveMapActive) Color.White else ForestGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                  }
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(10.dp))
                      .background(if (!isLiveMapActive) ForestGreen else Color.Transparent)
                      .clickable { isLiveMapActive = false }
                      .padding(horizontal = 10.dp, vertical = 6.dp)
                  ) {
                    Text("Offline Guide", color = if (!isLiveMapActive) Color.White else ForestGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }

              if (isLiveMapActive) {
                // Search field
                TextField(
                  value = customSearchQuery,
                  onValueChange = { customSearchQuery = it },
                  placeholder = { Text("Search location (e.g. UZ Clinic)...", fontSize = 12.sp, color = NeutralText) },
                  leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ForestGreen) },
                  trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      if (customSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { customSearchQuery = "" }) {
                          Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = ForestGreen, modifier = Modifier.size(20.dp))
                        }
                      }
                      IconButton(
                        onClick = {
                          try {
                            val queryText = if (customSearchQuery.isNotEmpty()) customSearchQuery else (loc.name + " Harare")
                            val mapIntent = android.content.Intent(
                              android.content.Intent.ACTION_VIEW,
                              android.net.Uri.parse("https://www.google.com/maps/search/?api=1&query=${java.net.URLEncoder.encode(queryText, "UTF-8")}")
                            )
                            context.startActivity(mapIntent)
                          } catch (e: Exception) {
                            Toast.makeText(context, "Could not open map", Toast.LENGTH_SHORT).show()
                          }
                        }
                      ) {
                        Icon(
                          imageVector = Icons.Default.Share,
                          contentDescription = "Open in Maps App",
                          tint = ForestGreen,
                          modifier = Modifier.size(18.dp)
                        )
                      }
                    }
                  },
                  colors = TextFieldDefaults.colors(
                    focusedContainerColor = CardWhite,
                    unfocusedContainerColor = CardWhite,
                    focusedIndicatorColor = ForestGreen,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = ForestGreen
                  ),
                  shape = RoundedCornerShape(12.dp),
                  singleLine = true,
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .testTag("map_search_input")
                )

                // Quick suggestions row
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Quick pins:", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, color = NeutralText))
                  val options = listOf(
                    "UZ Campus Clinic" to "UZ Clinic",
                    "Parirenyatwa General Hospital" to "Parirenyatwa",
                    "New Start Centre Harare" to "New Start",
                    "Avenue Clinic" to "Avenue"
                  )
                  options.forEach { (searchVal, label) ->
                    Box(
                      modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (customSearchQuery == searchVal) ForestGreen else WarmSand.copy(alpha = 0.25f))
                        .clickable { customSearchQuery = searchVal }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                      Text(
                        text = label,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (customSearchQuery == searchVal) Color.White else ForestGreen
                      )
                    }
                  }
                }
              }

              Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(310.dp)
                  .padding(bottom = 16.dp)
              ) {
                Box(modifier = Modifier.fillMaxSize()) {
                  if (isLiveMapActive) {
                    val mapCenterLat: Double
                    val mapCenterLon: Double
                    when (loc.id) {
                      "clinic" -> {
                        mapCenterLat = -17.7840
                        mapCenterLon = 31.0530
                      }
                      "counseling" -> {
                        mapCenterLat = -17.7850
                        mapCenterLon = 31.0515
                      }
                      "testing" -> {
                        mapCenterLat = -17.7865
                        mapCenterLon = 31.0495
                      }
                      "free_contraceptives" -> {
                        mapCenterLat = -17.7845
                        mapCenterLon = 31.0520
                      }
                      "arv_pickup" -> {
                        mapCenterLat = -17.7855
                        mapCenterLon = 31.0505
                      }
                      "safe_house" -> {
                        mapCenterLat = -17.7950
                        mapCenterLon = 31.0500
                      }
                      else -> {
                        mapCenterLat = -17.7840
                        mapCenterLon = 31.0530
                      }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                      AndroidView(
                        factory = { ctx ->
                          WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.databaseEnabled = true
                            settings.allowFileAccess = true
                            settings.allowContentAccess = true
                            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            webViewClient = object : WebViewClient() {
                              override fun onReceivedSslError(view: WebView?, handler: android.webkit.SslErrorHandler?, error: android.net.http.SslError?) {
                                handler?.proceed()
                              }
                            }
                            webChromeClient = object : android.webkit.WebChromeClient() {}
                          }
                        },
                        update = { webView ->
                          val queryText = if (customSearchQuery.isNotEmpty()) {
                            customSearchQuery
                          } else {
                            "$mapCenterLat,$mapCenterLon"
                          }
                          val mapUrl = "https://maps.google.com/maps?q=${java.net.URLEncoder.encode(queryText, "UTF-8")}&z=16&output=embed"
                          webView.loadUrl(mapUrl)
                        },
                        modifier = Modifier.fillMaxSize()
                      )

                      // Floating expand icon in top-right corner to open fullscreen dialog upon request
                      SmallFloatingActionButton(
                        onClick = { isMapExpanded = true },
                        containerColor = ForestGreen,
                        contentColor = Color.White,
                        modifier = Modifier
                          .align(Alignment.TopEnd)
                          .padding(12.dp)
                          .testTag("expand_map_fab")
                      ) {
                        Icon(
                          imageVector = androidx.compose.material.icons.Icons.Default.Fullscreen,
                          contentDescription = "Expand Live Map",
                          modifier = Modifier.size(20.dp)
                        )
                      }
                    }
                  } else {
                    // Draw interactive Canvas map representations of UZ campus
                    Canvas(
                      modifier = Modifier
                        .fillMaxSize()
                        .testTag("canvas_map")
                    ) {
                      val w = size.width
                      val h = size.height

                      // Draw abstract roads/walkways
                      drawLine(
                        color = BorderGrey,
                        start = Offset(w * 0.1f, h * 0.5f),
                        end = Offset(w * 0.9f, h * 0.5f),
                        strokeWidth = 32f
                      )
                      drawLine(
                        color = BorderGrey,
                        start = Offset(w * 0.5f, h * 0.1f),
                        end = Offset(w * 0.5f, h * 0.9f),
                        strokeWidth = 24f
                      )

                      // Draw abstract lawns/gardens
                      drawRect(
                        color = Color(0xFFE8F5E9),
                        topLeft = Offset(w * 0.1f, h * 0.1f),
                        size = Size(w * 0.3f, h * 0.3f)
                      )

                      // Draw paths
                      drawLine(
                        color = WarmSand,
                        start = Offset(w * 0.15f, h * 0.5f),
                        end = Offset(w * 0.8f, h * 0.65f),
                        strokeWidth = 8f
                      )

                      // Draw landmarks and pins
                      loc.landmarks.forEach { lm ->
                        val lX = w * lm.x
                        val lY = h * lm.y
                        drawCircle(
                          color = lm.color,
                          radius = 16f,
                          center = Offset(lX, lY)
                        )
                        drawCircle(
                          color = Color.White,
                          radius = 8f,
                          center = Offset(lX, lY)
                        )
                      }
                    }

                    // Label overlay layout
                    loc.landmarks.forEach { lm ->
                      Box(
                        modifier = Modifier
                          .fillMaxSize()
                      ) {
                        Text(
                          text = lm.name,
                          fontWeight = FontWeight.Bold,
                          fontSize = 10.sp,
                          color = DarkText,
                          modifier = Modifier
                            .offset(
                              x = (lm.x * 240).dp, // approximate canvas projection scale
                              y = (lm.y * 220).dp
                            )
                            .background(CardWhite, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                      }
                    }
                  }
                }
              }

              Text(
                text = loc.perimeterGuide,
                style = MaterialTheme.typography.bodyMedium.copy(color = DarkText, lineHeight = 20.sp)
              )

              Spacer(modifier = Modifier.weight(1f))

              Button(
                onClick = { currentPhase = 1 },
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("perimeter_advance_btn"),
                shape = RoundedCornerShape(12.dp)
              ) {
                Text("Proceed to Last 50 Meters Walk-Through", fontWeight = FontWeight.Bold)
              }
            } else {
              // PHASE 2: SENSITIVE STEALTH DIRECTIONS
              Text(
                text = "Getting in discreetly — no eye contact needed.",
                style = MaterialTheme.typography.titleMedium.copy(color = ForestGreen, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 12.dp)
              )

              // Progress bar indicators
              Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                loc.last50mSteps.forEachIndexed { idx, _ ->
                  val isDone = idx <= activeStepIndex
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .height(6.dp)
                      .background(
                        color = if (isDone) ForestGreen else BorderGrey,
                        shape = RoundedCornerShape(3.dp)
                      )
                  )
                }
              }

              // Active step card content representation
              val activeStepContent = loc.last50mSteps[activeStepIndex]
              Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp).testTag("stealth_step_card")
              ) {
                Column(modifier = Modifier.padding(24.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                      color = WarmSand,
                      shape = CircleShape,
                      modifier = Modifier.size(36.dp)
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(
                          text = "${activeStepIndex + 1}",
                          color = ForestGreen,
                          fontWeight = FontWeight.Bold,
                          style = MaterialTheme.typography.titleMedium
                        )
                      }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                      text = "Stealth Instruction",
                      style = MaterialTheme.typography.labelMedium.copy(color = NeutralText, fontWeight = FontWeight.Bold)
                    )
                  }

                  Spacer(modifier = Modifier.height(16.dp))

                  Text(
                    text = activeStepContent,
                    style = MaterialTheme.typography.bodyLarge.copy(color = DarkText, lineHeight = 24.sp)
                  )
                }
              }

              Spacer(modifier = Modifier.weight(1f))

              // Bottom navigate controllers
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                if (activeStepIndex > 0) {
                  OutlinedButton(
                    onClick = { activeStepIndex-- },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("stealth_prev_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ForestGreen),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ForestGreen)
                  ) {
                    Text("Previous Step", fontWeight = FontWeight.Bold)
                  }
                }

                if (activeStepIndex < loc.last50mSteps.lastIndex) {
                  Button(
                    onClick = { activeStepIndex++ },
                    modifier = Modifier.weight(1.5f).height(48.dp).testTag("stealth_next_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    shape = RoundedCornerShape(12.dp)
                  ) {
                    Text("Next Step", fontWeight = FontWeight.Bold)
                  }
                } else {
                  // Finish and offer Checkout feedback rating mood
                  Button(
                    onClick = { showMoodCheckInDialog = true },
                    modifier = Modifier.weight(1.5f).height(48.dp).testTag("stealth_finish_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                    shape = RoundedCornerShape(12.dp)
                  ) {
                    Text("Finish Navigation", fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }

        // Mood scale rating popup checkout
        if (showMoodCheckInDialog) {
          AlertDialog(
            onDismissRequest = { showMoodCheckInDialog = false },
            title = {
              Text(
                text = "Mood Check-in",
                style = MaterialTheme.typography.titleMedium.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
              )
            },
            text = {
              Column {
                Text(
                  text = "How do you feel after visiting the spot?",
                  style = MaterialTheme.typography.bodyMedium.copy(color = DarkText),
                  modifier = Modifier.padding(bottom = 16.dp)
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceAround
                ) {
                  listOf("😔", "😕", "😐", "🙂", "😊").forEachIndexed { idx, emoji ->
                    Surface(
                      color = WarmSand,
                      shape = CircleShape,
                      modifier = Modifier
                        .size(44.dp)
                        .clickable {
                          Toast.makeText(context, "Feedback recorded. Take care!", Toast.LENGTH_SHORT).show()
                          showMoodCheckInDialog = false
                          selectedLocation = null // complete navigation and return to list
                        }
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = 20.sp)
                      }
                    }
                  }
                }
              }
            },
            confirmButton = {},
            dismissButton = {
              TextButton(onClick = { 
                showMoodCheckInDialog = false 
                selectedLocation = null
              }) {
                Text("Skip", color = NeutralText)
              }
            },
            containerColor = CardWhite,
            shape = RoundedCornerShape(24.dp)
          )
        }
      } else {
        // ----------------------------------------------------
        // ENTRY SCREEN (Find Tab - Tab 4) Grid directory
        // ----------------------------------------------------
        Column(
          modifier = Modifier
            .fillMaxSize()
            .background(OffWhite)
            .padding(16.dp)
        ) {
          Text(
            text = "Find a place",
            style = MaterialTheme.typography.headlineMedium.copy(
              color = DarkText,
              fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp).testTag("find_header_title")
          )
          Text(
            text = "Discrete directions — no sign-in book, no awkward questions.",
            style = MaterialTheme.typography.bodySmall.copy(
              color = NeutralText,
              lineHeight = 16.sp
            ),
            modifier = Modifier.padding(bottom = 16.dp)
          )

          LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
          ) {
            items(campusLocations) { loc ->
              Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(160.dp)
                  .clickable { selectedLocation = loc }
                  .testTag("location_grid_item_${loc.id}")
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center
                ) {
                  Surface(
                    color = WarmSand,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        imageVector = loc.icon,
                        contentDescription = loc.name,
                        tint = ForestGreen,
                        modifier = Modifier.size(24.dp)
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(10.dp))

                  Text(
                    text = loc.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                      color = DarkText,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp
                    ),
                    textAlign = TextAlign.Center
                  )

                  Spacer(modifier = Modifier.height(4.dp))

                  Text(
                    text = "Directions offline",
                    style = MaterialTheme.typography.bodySmall.copy(
                      color = NeutralText,
                      fontSize = 10.sp
                    ),
                    textAlign = TextAlign.Center
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (isMapExpanded && selectedLocation != null) {
     val loc = selectedLocation!!
     val mapCenterLat: Double
     val mapCenterLon: Double
     var popupText: String = ""
     when (loc.id) {
       "clinic" -> {
         mapCenterLat = -17.7840
         mapCenterLon = 31.0530
         popupText = "<h3>UZ Campus Clinic</h3>Wellness Wings. Discrete entries available via CS Annex garden trails."
       }
       "counseling" -> {
         mapCenterLat = -17.7850
         mapCenterLon = 31.0515
         popupText = "<h3>Student Counseling Office</h3>Faculty of Arts central courtyard Block B."
       }
       "testing" -> {
         mapCenterLat = -17.7865
         mapCenterLon = 31.0495
         popupText = "<h3>HIV & Wellness Testing Annex</h3>Discreet paved side lawn path."
       }
       "free_contraceptives" -> {
         mapCenterLat = -17.7845
         mapCenterLon = 31.0520
         popupText = "<h3>Student Union Welfare</h3>Self-help glass cabinets near food courts list."
       }
       "arv_pickup" -> {
         mapCenterLat = -17.7855
         mapCenterLon = 31.0505
         popupText = "<h3>ARV Pharmacy Dispensary</h3>Study Lab D, back storage shielded gate."
       }
       "safe_house" -> {
         mapCenterLat = -17.7950
         mapCenterLon = 31.0500
         popupText = "<h3>The Bench Safehouse Hub</h3>Harare cottage sanctuary zone."
       }
       else -> {
         mapCenterLat = -17.7840
         mapCenterLon = 31.0530
         popupText = "<h3>Wellness Zone</h3>"
       }
     }

     val tileUrl = if (isDarkMode) {
       "https://{s}.basemaps.cartocdn.com/rastertiles/dark_all/{z}/{x}/{y}{r}.png"
     } else {
       "https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png"
     }
     val popupTextCol = if (isDarkMode) "#e2efe5" else "#1e293b"
     val popupHeaderCol = if (isDarkMode) "#68b285" else "#1b4d3e"
     val popupBgCol = if (isDarkMode) "#1a1d1a" else "#ffffff"

     val latStr = String.format(java.util.Locale.US, "%.6f", mapCenterLat)
     val lonStr = String.format(java.util.Locale.US, "%.6f", mapCenterLon)
     val markerFillColor = if (isDarkMode) "#68b285" else "#1b4d3e"

     val expandedLeafletHtml = """
       <!DOCTYPE html>
       <html>
       <head>
         <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
         <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.css" />
         <script src="https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/leaflet.min.js"></script>
         <style>
           body, html, #map { margin: 0; padding: 0; height: 100%; width: 100%; background: ${if (isDarkMode) "#121412" else "#f8f9fa"}; }
           .custom-popup { font-family: 'Helvetica Neue', Arial, sans-serif; font-size: 13px; color: $popupTextCol; line-height: 1.4; }
           .custom-popup h3 { margin: 0 0 4px 0; color: $popupHeaderCol; font-size: 14px; font-weight: bold; }
           .leaflet-popup-content-wrapper, .leaflet-popup-tip {
             background: $popupBgCol !important;
             color: ${if (isDarkMode) "#ffffff" else "#000000"} !important;
             box-shadow: 0 3px 14px rgba(0,0,0,0.4);
             border-radius: 12px;
           }
         </style>
       </head>
       <body>
         <div id="map"></div>
         <script>
           var map = L.map('map', { zoomControl: true }).setView([$latStr, $lonStr], 14);
           
           L.tileLayer('$tileUrl', {
             attribution: '&copy; OpenStreetMap contributors'
           }).addTo(map);

           // Custom retina inline SVGs for Leaflet icons to evade CDN image load failures
           var mainIcon = L.divIcon({
             html: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12 2C8.13 2 5 5.13 5 9C5 14.25 12 22 12 22C12 22 19 14.25 19 9C19 5.13 15.87 2 12 2ZM12 11.5C10.62 11.5 9.5 10.38 9.5 9C9.5 7.62 10.62 6.5 12 6.5C13.38 6.5 14.5 7.62 14.5 9C14.5 10.38 13.38 11.5 12 11.5Z" fill="$markerFillColor"/></svg>',
             className: '',
             iconSize: [32, 32],
             iconAnchor: [16, 32],
             popupAnchor: [0, -32]
           });

           var altIcon = L.divIcon({
             html: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12 2C8.13 2 5 5.13 5 9C5 14.25 12 22 12 22C12 22 19 14.25 19 9C19 5.13 15.87 2 12 2ZM12 11.5C10.62 11.5 9.5 10.38 9.5 9C9.5 7.62 10.62 6.5 12 6.5C13.38 6.5 14.5 7.62 14.5 9C14.5 10.38 13.38 11.5 12 11.5Z" fill="#a2b3a8"/></svg>',
             className: '',
             iconSize: [24, 24],
             iconAnchor: [12, 24],
             popupAnchor: [0, -24]
           });

           // Add surrounding pins of clinics / medical centers
           L.marker([-17.7840, 31.0530], {icon: altIcon}).addTo(map).bindPopup("<div class='custom-popup'><h3>UZ Campus Clinic</h3>Wellness Wings.</div>");
           L.marker([-17.8016, 31.0489], {icon: altIcon}).addTo(map).bindPopup("<div class='custom-popup'><h3>Parirenyatwa General Hospital</h3>Mazowe St, Harare. Comprehensive counseling guide.</div>");
           L.marker([-17.8105, 31.0470], {icon: altIcon}).addTo(map).bindPopup("<div class='custom-popup'><h3>Avenue Clinic & Medical Centre</h3>Baines Ave, Harare. Confidential check-ins.</div>");
           L.marker([-17.7950, 31.0500], {icon: altIcon}).addTo(map).bindPopup("<div class='custom-popup'><h3>The Bench Hub / Safehouse</h3>Cottage wellness center.</div>");

           // Highlight active location marker
           var activeMarker = L.marker([$latStr, $lonStr], {icon: mainIcon}).addTo(map).bindPopup("<div class='custom-popup'>$popupText</div>").openPopup();

           // Force sizing rendering fix immediately
           setTimeout(function() {
             map.invalidateSize();
           }, 150);

           document.addEventListener("DOMContentLoaded", function() {
             setTimeout(function() {
               map.invalidateSize();
             }, 100);
           });
           window.onload = function() {
             setTimeout(function() {
               map.invalidateSize();
             }, 300);
             setTimeout(function() {
               map.invalidateSize();
             }, 800);
           };
         </script>
       </body>
       </html>
     """.trimIndent()

     Dialog(
       onDismissRequest = { isMapExpanded = false },
       properties = DialogProperties(usePlatformDefaultWidth = false)
     ) {
       Surface(
         modifier = Modifier.fillMaxSize(),
         color = OffWhite
       ) {
         Box(modifier = Modifier.fillMaxSize()) {
           Column(modifier = Modifier.fillMaxSize()) {
             // Custom Header
             Row(
               modifier = Modifier
                 .fillMaxWidth()
                 .background(ForestGreen)
                 .statusBarsPadding()
                 .height(64.dp)
                 .padding(horizontal = 12.dp),
               verticalAlignment = Alignment.CenterVertically
             ) {
               IconButton(
                 onClick = { isMapExpanded = false },
                 modifier = Modifier.testTag("dialog_close_map_btn")
               ) {
                 Icon(Icons.Default.Close, contentDescription = "Close Map", tint = Color.White)
               }
               Spacer(modifier = Modifier.width(8.dp))
               Column {
                 Text(
                   text = loc.name,
                   style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                 )
                 Text(
                   text = "Interactive Live Map — Zoom & Drag to Explore",
                   style = MaterialTheme.typography.bodySmall.copy(color = WarmSand.copy(alpha = 0.8f))
                 )
               }
             }

             // Maximize WebView map
             AndroidView(
               factory = { ctx ->
                 WebView(ctx).apply {
                   settings.javaScriptEnabled = true
                   settings.domStorageEnabled = true
                   settings.databaseEnabled = true
                   settings.allowFileAccess = true
                   settings.allowContentAccess = true
                   settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                   webViewClient = object : WebViewClient() {
                     override fun onReceivedSslError(view: WebView?, handler: android.webkit.SslErrorHandler?, error: android.net.http.SslError?) {
                       handler?.proceed()
                     }
                   }
                   webChromeClient = object : android.webkit.WebChromeClient() {}
                 }
               },
               update = { webView ->
                 val queryText = if (customSearchQuery.isNotEmpty()) customSearchQuery else "$mapCenterLat,$mapCenterLon"
                  webView.loadUrl("https://maps.google.com/maps?q=${java.net.URLEncoder.encode(queryText, "UTF-8")}&z=16&output=embed")
               },
               modifier = Modifier.fillMaxSize().weight(1f)
             )
           }

           // Bottom localized card guidance overlay in the map
           Card(
             shape = RoundedCornerShape(20.dp),
             colors = CardDefaults.cardColors(containerColor = CardWhite),
             border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey),
             modifier = Modifier
               .align(Alignment.BottomCenter)
               .padding(16.dp)
               .navigationBarsPadding()
               .fillMaxWidth()
           ) {
             Column(modifier = Modifier.padding(16.dp)) {
               Row(verticalAlignment = Alignment.CenterVertically) {
                 Icon(Icons.Default.LocationOn, contentDescription = null, tint = ForestGreen)
                 Spacer(modifier = Modifier.width(8.dp))
                 Text(
                   text = "Support Hub Guide",
                   style = MaterialTheme.typography.titleMedium.copy(color = ForestGreen, fontWeight = FontWeight.Bold)
                 )
               }
               Spacer(modifier = Modifier.height(4.dp))
               Text(
                 text = "Drag or zoom the map to find active safehouses, hospitals like Parirenyatwa General, and campus spots. Click any marker pin to view precise entries details.",
                 style = MaterialTheme.typography.bodySmall.copy(color = NeutralText)
               )
             }
           }
         }
       }
     }
  }
}
