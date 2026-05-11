package com.stephen.nafsicare.ui.screens.tips

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.firestore.FirebaseFirestore
import androidx.core.graphics.toColorInt
import com.stephen.nafsicare.ui.theme.*
import kotlin.math.absoluteValue

data class Tip(
    val icon: String,
    val category: String,
    val title: String,
    val body: String,
    val color: Color,
    val isFeatured: Boolean = false
)

// ─── Built-in tips shown when Firestore collection is empty ──────────────────
val defaultTips = listOf(
    Tip("💧", "Hydration", "Morning Hydration", "Start your morning with 2 glasses of water to kickstart your metabolism and flush out toxins from overnight.", ElectricBlue, true),
    Tip("🌙", "Sleep", "Dark Room Benefit", "Sleeping in a completely dark room boosts melatonin production, improving sleep depth and duration.", MintGreen, true),
    Tip("🧘", "Mental", "Box Breathing", "Breathe in for 4 seconds, hold for 4, out for 4, hold for 4. Repeat 4 times to instantly reduce stress.", WarningAmber, true),
    Tip("🏃", "Exercise", "Evening Walks", "A 20-minute walk after dinner helps regulate blood sugar and improves digestion.", MintGreen, true),
    Tip("🥗", "Nutrition", "Eat the Rainbow", "Aim to eat 5 different coloured fruits or vegetables daily to maximise your nutrient intake.", ElectricBlue, true),
    Tip("💧", "Hydration", "Hydration Goal", "Aim for 8 glasses (2 litres) of water daily. Set hourly reminders if you forget easily.", ElectricBlue),
    Tip("🌙", "Sleep", "Screen Curfew", "Avoid screens at least 30 minutes before bed. Blue light suppresses melatonin and delays sleep onset.", MintGreen),
    Tip("🧘", "Mental", "Gratitude Practice", "Writing 3 things you are grateful for each morning rewires the brain toward positivity over time.", WarningAmber),
    Tip("🏃", "Exercise", "10,000 Steps", "Walking 10,000 steps daily reduces the risk of heart disease, diabetes, and depression significantly.", MintGreen),
    Tip("🥗", "Nutrition", "Protein at Breakfast", "Including protein at breakfast reduces hunger hormones and keeps you full for up to 4 hours.", ElectricBlue),
    Tip("💧", "Hydration", "Thirst vs Hunger", "Often when you feel hungry, you are actually dehydrated. Drink a glass of water first and wait 10 minutes.", ElectricBlue),
    Tip("🌙", "Sleep", "Consistent Wake Time", "Waking up at the same time every day — even weekends — is the single most powerful sleep habit you can build.", MintGreen),
    Tip("🧘", "Mental", "Digital Detox Hour", "Spend at least one hour a day completely away from your phone. Your focus and mood will improve noticeably.", WarningAmber),
    Tip("🏃", "Exercise", "Stretch Daily", "5 minutes of stretching every morning reduces injury risk, improves posture, and boosts morning energy.", MintGreen),
    Tip("🥗", "Nutrition", "Limit Added Sugar", "Most adults consume 3x the recommended sugar limit. Cutting sugary drinks alone can transform your health.", ElectricBlue)
)

@Composable
fun TipsScreen(navController: NavController) {
    val isInPreview = LocalInspectionMode.current
    var tips by remember { mutableStateOf<List<Tip>>(emptyList()) }
    var isLoading by remember { mutableStateOf(!isInPreview) }

    LaunchedEffect(Unit) {
        if (isInPreview) {
            tips = defaultTips
            return@LaunchedEffect
        }

        FirebaseFirestore.getInstance().collection("tips").get()
            .addOnSuccessListener { snapshot ->
                val firestoreTips = snapshot.documents.mapNotNull { doc ->
                    val colorHex = doc.getString("color") ?: "#4CC9F0"
                    Tip(
                        icon = doc.getString("icon") ?: "💡",
                        category = doc.getString("category") ?: "General",
                        title = doc.getString("title") ?: "",
                        body = doc.getString("body") ?: "",
                        color = try { Color(colorHex.toColorInt()) } catch (_: Exception) { ElectricBlue },
                        isFeatured = doc.getBoolean("featured") ?: false
                    )
                }
                // ✅ Use Firestore tips if available, otherwise show built-in defaults
                tips = if (firestoreTips.isNotEmpty()) firestoreTips else defaultTips
                isLoading = false
            }
            .addOnFailureListener {
                // ✅ Even on network failure, show default tips instead of blank screen
                tips = defaultTips
                isLoading = false
            }
    }

    TipsContent(tips = tips, isLoading = isLoading)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipsContent(tips: List<Tip>, isLoading: Boolean) {
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    val categories = listOf("All", "Sleep", "Hydration", "Mental", "Exercise", "Nutrition")
    val haptic = LocalHapticFeedback.current

    val filteredTips = tips.filter {
        (selectedCategory == "All" || it.category == selectedCategory) &&
                (it.title.contains(searchQuery, ignoreCase = true) || it.body.contains(searchQuery, ignoreCase = true))
    }

    val featuredTips = tips.filter { it.isFeatured }.take(5)

    Scaffold(
        containerColor = NavyDark,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                Text("Health Intelligence 🧠", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(12.dp))
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search expert tips...", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = MintGreen) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = NavyMedium,
                        unfocusedContainerColor = NavyMedium,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )
            }
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MintGreen)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding), contentPadding = PaddingValues(bottom = 100.dp)) {
                if (featuredTips.isNotEmpty()) {
                    item {
                        Text("Featured", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                        FeaturedTipsPager(featuredTips)
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }

                item {
                    Text("Explore Categories", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)) {
                        items(categories) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCategory = cat
                                },
                                label = { Text(cat) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MintGreen,
                                    selectedLabelColor = NavyDark,
                                    containerColor = NavyMedium,
                                    labelColor = TextMuted
                                ),
                                border = null
                            )
                        }
                    }
                }

                if (filteredTips.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                            Text("No tips found", color = TextMuted)
                        }
                    }
                } else {
                    items(filteredTips) { tip -> TipCard(tip) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeaturedTipsPager(featured: List<Tip>) {
    val pagerState = rememberPagerState(pageCount = { featured.size })
    Column {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 40.dp),
            modifier = Modifier.height(180.dp)
        ) { page ->
            val tip = featured[page]
            Card(
                modifier = Modifier
                    .graphicsLayer {
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                        lerp(start = 0.85f, stop = 1f, fraction = 1f - pageOffset.coerceIn(0f, 1f)).also { scale ->
                            scaleX = scale
                            scaleY = scale
                        }
                        alpha = lerp(start = 0.5f, stop = 1f, fraction = 1f - pageOffset.coerceIn(0f, 1f))
                    }
                    .fillMaxSize().padding(8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = tip.color.copy(alpha = 0.2f)),
                border = BorderStroke(1.dp, tip.color.copy(alpha = 0.5f))
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    Column {
                        Text(tip.category.uppercase(), color = tip.color, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(tip.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(tip.icon, fontSize = 40.sp, modifier = Modifier.align(Alignment.BottomEnd))
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.Center) {
            repeat(featured.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) MintGreen else NavyMedium
                Box(modifier = Modifier.padding(2.dp).size(6.dp).background(color, CircleShape))
            }
        }
    }
}

@Composable
fun TipCard(tip: Tip) {
    var expanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    Card(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            expanded = !expanded
        },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp).animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NavyMedium)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).background(tip.color.copy(0.1f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Text(tip.icon, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(tip.category.uppercase(), color = tip.color, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Text(tip.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Text(if (expanded) "−" else "+", color = MintGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(tip.body, color = TextMuted, fontSize = 14.sp, lineHeight = 22.sp)
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun TipsScreenPreview() {
    NafsiCareTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = NavyDark) {
            TipsContent(tips = defaultTips, isLoading = false)
        }
    }
}