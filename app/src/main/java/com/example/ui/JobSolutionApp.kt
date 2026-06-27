package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Question
import com.example.data.SubjectInfo
import com.example.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobSolutionApp(viewModel: JobSolutionViewModel) {
    val context = LocalContext.current
    val currentScreen = viewModel.currentScreen
    val snackbarHostState = remember { SnackbarHostState() }

    // Collect Bengali Toasts/Snackbar Events
    LaunchedEffect(key1 = true) {
        viewModel.toastEvent.collectLatest { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    // Handle system Back button natively
    BackHandler(enabled = viewModel.screenStack.size > 1) {
        viewModel.navigateBack()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentScreen != Screen.PRACTICE) {
                CustomBottomNavigation(
                    currentScreen = currentScreen,
                    onTabSelected = { screen ->
                        if (screen == Screen.HOME) {
                            viewModel.navigateHome()
                        } else {
                            viewModel.navigateTo(screen)
                        }
                    }
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
                when (screen) {
                    Screen.HOME -> HomeScreen(viewModel)
                    Screen.SUBJECT_LIST -> SubjectListScreen(viewModel)
                    Screen.PRACTICE -> PracticeScreen(viewModel)
                    Screen.RESULT -> ResultScreen(viewModel)
                    Screen.BOOKMARKS -> BookmarksScreen(viewModel)
                    Screen.HISTORY -> HistoryScreen(viewModel)
                    Screen.PROFILE -> ProfileScreen(viewModel)
                }
            }
        }
    }
}

// --- CUSTOM BOTTOM NAVIGATION (Matching HTML precisely) ---
@Composable
fun CustomBottomNavigation(
    currentScreen: Screen,
    onTabSelected: (Screen) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Color.White),
        color = Color.White,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 1: পরীক্ষা (History/Exam)
            BottomNavItem(
                icon = Icons.Outlined.DateRange,
                label = "পরীক্ষা",
                isSelected = currentScreen == Screen.HISTORY,
                onClick = { onTabSelected(Screen.HISTORY) },
                modifier = Modifier.weight(1f).testTag("nav_history")
            )

            // Tab 2: পছন্দের (Bookmarks)
            BottomNavItem(
                icon = Icons.Outlined.FavoriteBorder,
                label = "পছন্দের",
                isSelected = currentScreen == Screen.BOOKMARKS,
                onClick = { onTabSelected(Screen.BOOKMARKS) },
                modifier = Modifier.weight(1f).testTag("nav_bookmarks")
            )

            // Central Tab 3: হোম (Home Round Button)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .offset(y = (-14).dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable(onClick = { onTabSelected(Screen.HOME) })
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .shadow(6.dp, CircleShape)
                            .background(PrimaryGreen, CircleShape)
                            .testTag("nav_home"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = "Home",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "হোম",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                }
            }

            // Tab 4: প্রোফাইল
            BottomNavItem(
                icon = Icons.Outlined.Person,
                label = "প্রোফাইল",
                isSelected = currentScreen == Screen.PROFILE,
                onClick = { onTabSelected(Screen.PROFILE) },
                modifier = Modifier.weight(1f).testTag("nav_profile")
            )

            // Tab 5: মেনু (Subjects list)
            BottomNavItem(
                icon = Icons.Outlined.Menu,
                label = "মেনু",
                isSelected = currentScreen == Screen.SUBJECT_LIST,
                onClick = { onTabSelected(Screen.SUBJECT_LIST) },
                modifier = Modifier.weight(1f).testTag("nav_menu")
            )
        }
    }
}

@Composable
fun BottomNavItem(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = label,
            tint = if (isSelected) PrimaryGreen else Color.Gray,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) PrimaryGreen else Color.Gray
        )
    }
}

// --- SCREEN 1: HOME SCREEN ---
@Composable
fun HomeScreen(viewModel: JobSolutionViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // App Gradient Top Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PrimaryGreen, Color(0xFF388E3C))
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo Icon "CJS"
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .shadow(2.dp, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CJS",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title and Subtitle
                Column {
                    Text(
                        text = "Common Job Solution",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "চাকরির প্রস্তুতির সেরা সঙ্গী",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                // Icons (🔔 & ✉️)
                IconButton(onClick = { viewModel.showToast("কোনো নতুন নোটিফিকেশন নেই") }) {
                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White
                    )
                }
                IconButton(onClick = { viewModel.showToast("বার্তা বক্স খালি") }) {
                    Icon(
                        imageVector = Icons.Filled.Email,
                        contentDescription = "Messages",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                placeholder = { Text("৩,০০,০০০+ প্রশ্ন থেকে খুঁজুন...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = PrimaryGreen) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = PrimaryGreen)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(4.dp, RoundedCornerShape(26.dp))
                    .testTag("home_search_bar"),
                shape = RoundedCornerShape(26.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    disabledContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                singleLine = true
            )
        }

        // Search Results state or Scrollable Main Content
        if (searchQuery.isNotEmpty()) {
            SearchResultsList(searchResults, viewModel)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 80.dp)
            ) {
                // Category Icons Horizontally
                item {
                    HorizontalCategoriesRow(viewModel)
                }

                // Banner Illustration
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_banner),
                            contentDescription = "Academic banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Latest Job Question Bank Card
                item {
                    LatestJobQuestionBankCard(viewModel)
                }

                // Job Solution Grid Title
                item {
                    SectionHeader(
                        titleEmoji = "🎓",
                        titleText = "জব সলিউশন",
                        onSeeAllClick = { viewModel.navigateTo(Screen.SUBJECT_LIST) }
                    )
                }

                // Job Solution Grid items
                item {
                    Box(modifier = Modifier.height(230.dp)) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize(),
                            userScrollEnabled = false
                        ) {
                            items(viewModel.jobSolutionsList) { jobInfo ->
                                JobSolutionGridCard(jobInfo) {
                                    viewModel.startPractice(jobInfo.name)
                                }
                            }
                        }
                    }
                }

                // Subject Wise Title
                item {
                    SectionHeader(
                        titleEmoji = "📖",
                        titleText = "বিষয় ভিত্তিক প্রস্তুতি",
                        onSeeAllClick = { viewModel.navigateTo(Screen.SUBJECT_LIST) }
                    )
                }

                // Subject Wise Grid items (limited to 6 on home screen)
                item {
                    Box(modifier = Modifier.height(340.dp)) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize(),
                            userScrollEnabled = false
                        ) {
                            items(viewModel.subjectsList.take(6)) { subject ->
                                SubjectGridCard(subject) {
                                    viewModel.startPractice(subject.name)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultsList(results: List<Question>, viewModel: JobSolutionViewModel) {
    if (results.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "No result",
                    tint = Color.Gray,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "কোনো প্রশ্ন পাওয়া যায়নি!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
                Text(
                    text = "অন্য কোনো শব্দ দিয়ে খুঁজুন",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "অনুসন্ধানের ফলাফল (${results.size} টি প্রশ্ন)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen,
                modifier = Modifier.padding(14.dp)
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(results) { question ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // clicking search result lets you practice that topic instantly!
                                viewModel.startPractice(question.subject)
                            },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE8F5E9)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .background(CorrectPale, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = question.subject,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGreen
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = question.questionText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "সঠিক উত্তর: " + question.options[question.correctIndex],
                                fontSize = 12.sp,
                                color = PrimaryGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HorizontalCategoriesRow(viewModel: JobSolutionViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        CategoryItem(icon = "📅", label = "সাপ্তাহিক", badge = "3", badgeColor = TertiaryAmber) {
            viewModel.showToast("সাপ্তাহিক পরীক্ষা — শীঘ্রই আসছে!")
        }
        CategoryItem(icon = "⭐", label = "স্পেশাল", badge = "0", badgeColor = Color.LightGray) {
            viewModel.showToast("স্পেশাল টপিক — শীঘ্রই আসছে!")
        }
        CategoryItem(icon = "📝", label = "ফ্রি টেস্ট", badge = "10", badgeColor = TertiaryAmber) {
            viewModel.showToast("ফ্রি টেস্ট প্র্যাকটিস — শীঘ্রই আসছে!")
        }
        CategoryItem(icon = "💡", label = "ব্যাখ্যা যুক্ত", badge = "৫৩১৪", badgeColor = WrongRed) {
            viewModel.showToast("সব প্রশ্নই ব্যাখ্যা যুক্ত!")
        }
        CategoryItem(icon = "🎯", label = "লাইভ MCQ", badge = null, badgeColor = Color.Transparent) {
            viewModel.showToast("লাইভ MCQ পরীক্ষা — শীঘ্রই আসছে!")
        }
    }
}

@Composable
fun CategoryItem(
    icon: String,
    label: String,
    badge: String?,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .background(PaleGreenBg, RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFFC8E6C9), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = icon, fontSize = 24.sp)
            if (badge != null && badge != "0") {
                Box(
                    modifier = Modifier
                        .offset(x = 18.dp, y = (-18).dp)
                        .background(badgeColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badge,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.DarkGray
        )
    }
}

@Composable
fun LatestJobQuestionBankCard(viewModel: JobSolutionViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                viewModel.startPractice("সর্বশেষ চাকুরির প্রশ্ন")
            },
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
        border = BorderStroke(1.dp, Color(0xFFC8E6C9)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "📚 সর্বশেষ চাকুরির প্রশ্ন ব্যাংক",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(text = "আপডেট পরীক্ষার প্রশ্নপত্র ", fontSize = 11.sp, color = Color.Gray)
                Text(text = "» ১৪২ টি", fontSize = 11.sp, color = TertiaryAmber, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Points
            UpdateBulletPoint(text = "বিসিএস → প্রমোশন অফিসার পরীক্ষা — ১৯.৬.২৬")
            UpdateBulletPoint(text = "পরিবেশ অধিদপ্তর → নমুনা সংগ্রহকারী — ১৯.৬.২৬")
            UpdateBulletPoint(text = "বিসিএস → ফার্মাসি কর্মকর্তা — ১৯.৬.২৬")

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { viewModel.startPractice("সর্বশেষ চাকুরির প্রশ্ন") },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .height(36.dp)
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
            ) {
                Text(text = "আপডেট প্রশ্ন প্র্যাকটিস", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun UpdateBulletPoint(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(SecondaryGreen, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            color = Color.DarkGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(
    titleEmoji: String,
    titleText: String,
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = titleEmoji, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = titleText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        Text(
            text = "সব দেখুন »",
            fontSize = 12.sp,
            color = PrimaryGreen,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clickable(onClick = onSeeAllClick)
                .padding(4.dp)
        )
    }
}

@Composable
fun JobSolutionGridCard(
    info: SubjectInfo,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clickable(onClick = onClick)
            .shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE8F5E9)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = info.icon, fontSize = 30.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = info.name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "প্রশ্ন ${info.questionCount}",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun SubjectGridCard(
    info: SubjectInfo,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .clickable(onClick = onClick)
            .shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = info.icon, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = info.name,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "প্রশ্ন ${info.questionCount}",
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
}

// --- SCREEN 2: SUBJECT LIST SCREEN ---
@Composable
fun SubjectListScreen(viewModel: JobSolutionViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        // App Custom Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryGreen)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateHome() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "📚 বিষয় তালিকা",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9FBF9)),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(viewModel.subjectsList) { subject ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(1.dp, RoundedCornerShape(12.dp))
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                        .clickable { viewModel.startPractice(subject.name) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = subject.icon, fontSize = 26.sp)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subject.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            text = "${subject.questionCount} টি প্রশ্ন",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start",
                        tint = SecondaryGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// --- SCREEN 3: MCQ PRACTICE SCREEN ---
@Composable
fun PracticeScreen(viewModel: JobSolutionViewModel) {
    val topic = viewModel.currentTopic.value
    val questions = viewModel.currentQuestions
    val currentIndex = viewModel.currentQuestionIndex.value
    val isAnswered = viewModel.isAnswered.value
    val selectedIndex = viewModel.selectedOptionIndex.value
    val isBookmarked by viewModel.isCurrentQuestionBookmarked.collectAsStateWithLifecycle()

    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryGreen)
        }
        return
    }

    val currentQuestion = questions[currentIndex]
    val letters = listOf("ক", "খ", "গ", "ঘ")

    Column(modifier = Modifier.fillMaxSize()) {
        // App Custom Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryGreen)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = topic,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            // Dynamic Bookmark Action
            IconButton(onClick = { viewModel.toggleBookmarkCurrentQuestion() }) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Bookmark",
                    tint = if (isBookmarked) Color.Red else Color.White
                )
            }
        }

        // Main Quiz area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9FBF9))
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Horizontal Linear Progress
            val totalQuestions = questions.size
            val progress = (currentIndex + 1).toFloat() / totalQuestions.toFloat()
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimaryGreen,
                trackColor = Color.LightGray
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "প্রশ্ন ${currentIndex + 1} / $totalQuestions",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Main Question Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(14.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "প্রশ্ন ${currentIndex + 1}",
                        fontSize = 11.sp,
                        color = PrimaryGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = currentQuestion.questionText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Options List
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                currentQuestion.options.forEachIndexed { idx, option ->
                    val isCorrectOption = idx == currentQuestion.correctIndex
                    val isSelectedOption = idx == selectedIndex

                    // Calculate color schemes dynamically based on answered status
                    val (cardBg, cardBorder, textStyleColor, letterBg, letterText) = when {
                        !isAnswered -> {
                            // Default state
                            listOf(Color.White, Color(0xFFE0E0E0), Color.Black, Color(0xFFF0F0F0), Color.DarkGray)
                        }
                        isCorrectOption -> {
                            // Correct state (always green when answered)
                            listOf(CorrectPale, CorrectGreen, CorrectGreen, CorrectGreen, Color.White)
                        }
                        isSelectedOption && !isCorrectOption -> {
                            // Wrong state (red)
                            listOf(WrongPale, WrongRed, WrongRed, WrongRed, Color.White)
                        }
                        else -> {
                            // Non-selected standard option when another is selected
                            listOf(Color.White, Color(0xFFE0E0E0), Color.Gray, Color(0xFFF0F0F0), Color.Gray)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(1.dp, RoundedCornerShape(12.dp))
                            .background(cardBg as Color, RoundedCornerShape(12.dp))
                            .border(2.dp, cardBorder as Color, RoundedCornerShape(12.dp))
                            .clickable {
                                if (!isAnswered) {
                                    viewModel.selectOption(idx)
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("option_$idx"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Circle Option Letter
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .background(letterBg as Color, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letters[idx],
                                color = letterText as Color,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = option,
                            fontSize = 14.sp,
                            fontWeight = if (isSelectedOption || (isAnswered && isCorrectOption)) FontWeight.Bold else FontWeight.Medium,
                            color = textStyleColor as Color,
                            modifier = Modifier.weight(1f)
                        )

                        // Icon checkmark / cross on right
                        if (isAnswered) {
                            if (isCorrectOption) {
                                Icon(Icons.Default.Check, contentDescription = "Correct", tint = CorrectGreen)
                            } else if (isSelectedOption) {
                                Icon(Icons.Default.Clear, contentDescription = "Wrong", tint = WrongRed)
                            }
                        }
                    }
                }
            }

            // Explanation section (Fades in when answered)
            AnimatedVisibility(
                visible = isAnswered,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ExplanationYellow),
                        border = BorderStroke(1.dp, Color(0xFFFFE082)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp)) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Explanation",
                                tint = TertiaryAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "ব্যাখ্যা:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF5D4037)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = currentQuestion.explanation,
                                    fontSize = 13.sp,
                                    color = Color(0xFF5D40 brownHexCodeValue()),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Action Row: Skip and Next Question
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isAnswered) {
                    Button(
                        onClick = { viewModel.skipQuestion() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "এড়িয়ে যান", color = Color.DarkGray, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { viewModel.nextQuestion() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    modifier = Modifier
                        .weight(if (isAnswered) 2f else 1f)
                        .height(48.dp)
                        .testTag("btn_next_question"),
                    shape = RoundedCornerShape(12.dp),
                    enabled = isAnswered // Enabled only after answering
                ) {
                    Text(
                        text = if (currentIndex < questions.size - 1) "পরবর্তী প্রশ্ন →" else "🏁 ফলাফল দেখুন",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

private fun Color.Companion.brownHexCodeValue(): Color = Color(0xFF5D4037)

// --- SCREEN 4: RESULT SCREEN ---
@Composable
fun ResultScreen(viewModel: JobSolutionViewModel) {
    val correct = viewModel.correctCount.value
    val wrong = viewModel.wrongCount.value
    val skipped = viewModel.skippedCount.value
    val total = viewModel.currentQuestions.size
    val pct = if (total > 0) (correct.toFloat() / total * 100).toInt() else 0

    val (title, subtitle) = when {
        pct >= 80 -> Pair("অসাধারণ! 🎉", "আপনি চমৎকার পারফর্ম করেছেন!")
        pct >= 60 -> Pair("ভালো করেছেন! 👍", "আরও একটু মনোযোগ দিন।")
        pct >= 40 -> Pair("চেষ্টা অব্যাহত রাখুন 💪", "নিয়মিত অনুশীলন করলে উন্নতি হবে।")
        else -> Pair("হাল ছাড়বেন না! 📚", "আরও পড়াশুনা করুন, সফলতা আসবে।")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryGreen)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ফলাফল",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF9FBF9))
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Score circular badge
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .shadow(8.dp, CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PrimaryGreen, SecondaryGreen)
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$correct/$total",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "স্কোর",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 14.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Statistics Grid Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBox(
                    num = correct.toString(),
                    lbl = "সঠিক",
                    color = CorrectGreen,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    num = wrong.toString(),
                    lbl = "ভুল",
                    color = WrongRed,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    num = skipped.toString(),
                    lbl = "বাকি",
                    color = TertiaryAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Buttons
            Button(
                onClick = { viewModel.startPractice(viewModel.currentTopic.value) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_retry_quiz"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "🔄 আবার চেষ্টা করুন", color = Color.White, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = { viewModel.navigateHome() },
                border = BorderStroke(2.dp, PrimaryGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
            ) {
                Text(text = "🏠 হোমে ফিরুন", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun StatBox(
    num: String,
    lbl: String,
    color: Color,
    modifier: Modifier
) {
    Card(
        modifier = modifier.shadow(2.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = num,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = lbl,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

// --- SCREEN 5: BOOKMARKS / FAVORITES SCREEN ---
@Composable
fun BookmarksScreen(viewModel: JobSolutionViewModel) {
    val bookmarks by viewModel.bookmarkedQuestions.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryGreen)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "❤️ পছন্দের প্রশ্নসমূহ",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        if (bookmarks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF9FBF9))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = "Empty",
                        tint = Color.LightGray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "পছন্দের তালিকা খালি!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "MCQ প্র্যাকটিস করার সময় প্রশ্নের ওপরে হার্ট আইকনে চাপ দিয়ে প্রশ্ন এখানে সংরক্ষণ করুন।",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF9FBF9)),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(bookmarks) { question ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE8F5E9)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(CorrectPale, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = question.subject,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGreen
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.removeBookmark(question.questionText) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Filled.Favorite, contentDescription = "Remove", tint = Color.Red, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = question.questionText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "সঠিক উত্তর: " + question.options[question.correctIndex],
                                fontSize = 12.sp,
                                color = PrimaryGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ব্যাখ্যা: " + question.explanation,
                                fontSize = 11.sp,
                                color = Color.DarkGray,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 6: EXAM HISTORY SCREEN ---
@Composable
fun HistoryScreen(viewModel: JobSolutionViewModel) {
    val attempts by viewModel.quizAttempts.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PrimaryGreen)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "📝 অনুশীলনের ইতিহাস",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            if (attempts.isNotEmpty()) {
                IconButton(onClick = { viewModel.clearAllHistory() }) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear all", tint = Color.White)
                }
            }
        }

        if (attempts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF9FBF9))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Empty",
                        tint = Color.LightGray,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "অনুশীলনের কোনো ইতিহাস নেই!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "MCQ প্র্যাকটিস সম্পন্ন করার পর আপনার ফলাফল ও স্কোর এখানে স্বয়ংক্রিয়ভাবে সংরক্ষিত হবে।",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF9FBF9)),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(attempts) { attempt ->
                    val pct = if (attempt.totalCount > 0) (attempt.correctCount.toFloat() / attempt.totalCount * 100).toInt() else 0
                    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                    val dateStr = sdf.format(Date(attempt.timestamp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE8F5E9)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left Circular Percent Indicator
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .background(
                                        if (pct >= 60) CorrectPale else WrongPale,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$pct%",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (pct >= 60) CorrectGreen else WrongRed
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            // Details
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.subject,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row {
                                    Text(text = "সঠিক: ${attempt.correctCount} ", fontSize = 11.sp, color = CorrectGreen, fontWeight = FontWeight.SemiBold)
                                    Text(text = "ভুল: ${attempt.wrongCount} ", fontSize = 11.sp, color = WrongRed, fontWeight = FontWeight.SemiBold)
                                    Text(text = "বাকি: ${attempt.skippedCount}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Text(
                                    text = dateStr,
                                    fontSize = 10.sp,
                                    color = Color.LightGray
                                )
                            }

                            // Score text
                            Text(
                                text = "${attempt.correctCount}/${attempt.totalCount}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 7: USER PROFILE SCREEN ---
@Composable
fun ProfileScreen(viewModel: JobSolutionViewModel) {
    val attempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    var editMode by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf(viewModel.userName.value) }
    var tempEmail by remember { mutableStateOf(viewModel.userEmail.value) }

    // Calc overall stats
    val totalQuizzes = attempts.size
    val totalCorrect = attempts.sumOf { it.correctCount }
    val totalQuestions = attempts.sumOf { it.totalCount }
    val avgScorePct = if (totalQuestions > 0) (totalCorrect.toFloat() / totalQuestions * 100).toInt() else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FBF9))
            .verticalScroll(rememberScrollState())
    ) {
        // Top Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PrimaryGreen, Color(0xFF388E3C))
                    )
                )
                .padding(vertical = 24.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Avatar Circle
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Color.White, CircleShape)
                        .border(3.dp, TertiaryAmber, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "👤",
                        fontSize = 44.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (editMode) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(52.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = tempEmail,
                        onValueChange = { tempEmail = it },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .height(52.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    IconButton(
                        onClick = {
                            viewModel.userName.value = tempName
                            viewModel.userEmail.value = tempEmail
                            editMode = false
                            viewModel.showToast("প্রোফাইল সংরক্ষণ করা হয়েছে")
                        }
                    ) {
                        Icon(Icons.Filled.Done, contentDescription = "Save", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                } else {
                    Text(
                        text = viewModel.userName.value,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = viewModel.userEmail.value,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    IconButton(
                        onClick = {
                            tempName = viewModel.userName.value
                            tempEmail = viewModel.userEmail.value
                            editMode = true
                        }
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "📊 আপনার প্রস্তুতি অগ্রগতি",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Overall Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    title = "মোট পরীক্ষা",
                    value = totalQuizzes.toString(),
                    icon = "📝",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "গড় অর্জন",
                    value = "$avgScorePct%",
                    icon = "🎯",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "সঠিক উত্তর",
                    value = totalCorrect.toString(),
                    icon = "✅",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Progress meters
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🎓 প্রিপারেশন লেভেল",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val scoreLevel = when {
                        avgScorePct >= 80 -> "এক্সপার্ট (Expert) 🌟"
                        avgScorePct >= 60 -> "উন্নত (Advanced) 👍"
                        avgScorePct >= 40 -> "মধ্যম (Intermediate) 📈"
                        totalQuizzes > 0 -> "প্রাথমিক (Beginner) 📚"
                        else -> "শুরু করা হয়নি"
                    }
                    Text(
                        text = scoreLevel,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { avgScorePct.toFloat() / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(CircleShape),
                        color = TertiaryAmber,
                        trackColor = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "নিয়মিত অনুশীলন করুন এবং ১০০% প্রস্তুতির লক্ষ্য অর্জন করুন।",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: String,
    modifier: Modifier
) {
    Card(
        modifier = modifier.shadow(1.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE8F5E9)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = title,
                fontSize = 10.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

// --- UTIL MODIFIERS & HELPERS ---
