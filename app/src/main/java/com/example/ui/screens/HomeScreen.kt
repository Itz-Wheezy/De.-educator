package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.EduBottomNavBar
import com.example.ui.components.EduTopAppBar
import com.example.ui.components.HomeFeatureCard
import com.example.ui.theme.BentoCardBorder
import com.example.ui.theme.BentoGreenDark
import com.example.ui.theme.BentoGreenPrimary
import com.example.ui.theme.BentoMintContainer
import com.example.ui.theme.GhanaGoldAccent
import com.example.ui.theme.OffWhiteBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextDarkPrimary
import com.example.ui.theme.TextDarkSecondary
import com.example.ui.viewmodels.AuthViewModel

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    onNavigateCard: (route: String) -> Unit
) {
    val userProfile by authViewModel.userProfile.collectAsState()
    val studentName = userProfile?.name ?: "Ghanaian Student"
    val studentLevel = userProfile?.levelName ?: "Senior High School"
    val streakDays = userProfile?.streakDays ?: 7

    var quickAskQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            EduTopAppBar(
                title = "EduMate Ghana AI",
                subtitle = "Empowering Ghanaian Learning 🇬🇭"
            )
        },
        bottomBar = {
            EduBottomNavBar(
                currentRoute = "home",
                onNavigate = { route -> onNavigateCard(route) }
            )
        },
        containerColor = OffWhiteBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Student Bento Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(1.dp, BentoCardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(BentoGreenDark, BentoGreenPrimary)
                            )
                        )
                        .padding(22.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Hello, $studentName 👋",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = PureWhite,
                                        fontSize = 22.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Surface(
                                    color = PureWhite.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = studentLevel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = PureWhite,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // Streak pill
                            Surface(
                                color = GhanaGoldAccent,
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = "Streak",
                                        tint = TextDarkPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "$streakDays Day Streak",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextDarkPrimary
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Quick AI Question Input Bar
                        OutlinedTextField(
                            value = quickAskQuery,
                            onValueChange = { quickAskQuery = it },
                            placeholder = {
                                Text(
                                    "Ask AI a question or problem...",
                                    color = TextDarkSecondary.copy(alpha = 0.7f),
                                    fontSize = 14.sp
                                )
                            },
                            trailingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(GhanaGoldAccent)
                                        .clickable {
                                            if (quickAskQuery.isNotBlank()) {
                                                onNavigateCard("ai_helper")
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Ask",
                                        tint = TextDarkPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_quick_ai_input"),
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite,
                                focusedBorderColor = GhanaGoldAccent,
                                unfocusedBorderColor = PureWhite
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Learning Hub",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextDarkPrimary,
                        fontSize = 20.sp
                    )
                )
                Surface(
                    color = BentoMintContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Bento Grid",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = BentoGreenDark,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // BENTO GRID CARDS LAYOUT:
            // 1. Ask AI (Full Width Hero Bento Tile)
            // 2. Scan Homework (1/2 Tile)
            // 3. Quiz (1/2 Tile)
            // 4. Subjects (Full Width Hero Bento Tile)
            // 5. Study Planner (1/2 Tile)
            // 6. Progress (1/2 Tile)

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Card 1: Ask AI (Hero Bento Card)
                HomeFeatureCard(
                    title = "Ask AI",
                    subtitle = "Instant GES & WASSCE step-by-step explanations & solved examples",
                    icon = Icons.Default.AutoAwesome,
                    badgeText = "AI Powered • Instant Solutions",
                    gradientColors = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32)),
                    onClick = { onNavigateCard("ai_helper") },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "card_ask_ai",
                    cardHeight = 160.dp,
                    footerTags = listOf("Math", "Science", "GES Syllabus")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Card 2: Scan Homework
                    HomeFeatureCard(
                        title = "Scan Homework",
                        subtitle = "Photo math & science OCR solver",
                        icon = Icons.Default.CameraAlt,
                        badgeText = "Camera AI",
                        gradientColors = listOf(Color(0xFF0284C7), Color(0xFF0EA5E9)),
                        onClick = { onNavigateCard("scan_homework") },
                        modifier = Modifier.weight(1f),
                        testTag = "card_scan_homework",
                        cardHeight = 155.dp,
                        footerTags = listOf("Snap OCR", "Solves")
                    )

                    // Card 3: Quiz
                    HomeFeatureCard(
                        title = "Quiz",
                        subtitle = "Practice questions & instant scoring",
                        icon = Icons.Default.Quiz,
                        badgeText = "Interactive",
                        gradientColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B)),
                        onClick = { onNavigateCard("quiz") },
                        modifier = Modifier.weight(1f),
                        testTag = "card_quiz",
                        cardHeight = 155.dp,
                        footerTags = listOf("BECE", "WASSCE")
                    )
                }

                // Card 4: Subjects (Hero Bento Card)
                HomeFeatureCard(
                    title = "Subjects",
                    subtitle = "Comprehensive notes for Primary, JHS, SHS, TVET & University",
                    icon = Icons.Default.Book,
                    badgeText = "5 Academic Levels • GES Aligned",
                    gradientColors = listOf(Color(0xFF6D28D9), Color(0xFF8B5CF6)),
                    onClick = { onNavigateCard("subjects") },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "card_subjects",
                    cardHeight = 160.dp,
                    footerTags = listOf("Primary", "JHS", "SHS", "TVET", "Uni")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Card 5: Study Planner
                    HomeFeatureCard(
                        title = "Study Planner",
                        subtitle = "Timetable & daily assignment tracker",
                        icon = Icons.Default.CalendarMonth,
                        badgeText = "Timetable",
                        gradientColors = listOf(Color(0xFF047857), Color(0xFF10B981)),
                        onClick = { onNavigateCard("study_planner") },
                        modifier = Modifier.weight(1f),
                        testTag = "card_study_planner",
                        cardHeight = 155.dp,
                        footerTags = listOf("Timetable", "Tasks")
                    )

                    // Card 6: Progress
                    HomeFeatureCard(
                        title = "Progress",
                        subtitle = "Subject mastery & quiz score stats",
                        icon = Icons.Default.TrendingUp,
                        badgeText = "Analytics",
                        gradientColors = listOf(Color(0xFFBE123C), Color(0xFFF43F5E)),
                        onClick = { onNavigateCard("progress") },
                        modifier = Modifier.weight(1f),
                        testTag = "card_progress",
                        cardHeight = 155.dp,
                        footerTags = listOf("Mastery", "Stats")
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Study Motivation Bento Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = BentoMintContainer),
                border = BorderStroke(1.dp, BentoCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GhanaGoldAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "Tip",
                            tint = TextDarkPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "BECE / WASSCE Exam Tip 💡",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDarkPrimary
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Solving 3 practice questions daily improves exam retention by up to 85%. Start a quiz today!",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextDarkSecondary,
                                lineHeight = 16.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

