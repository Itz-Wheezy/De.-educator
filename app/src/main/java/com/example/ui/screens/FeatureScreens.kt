package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.StudyTaskEntity
import com.example.ui.components.EduBottomNavBar
import com.example.ui.components.EduTopAppBar
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldGreenLight
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.GhanaGoldAccent
import com.example.ui.theme.GhanaGoldContainer
import com.example.ui.theme.MintGreenContainer
import com.example.ui.theme.OffWhiteBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextDarkPrimary
import com.example.ui.theme.TextDarkSecondary
import com.example.ui.viewmodels.AuthViewModel
import com.example.ui.viewmodels.QuizViewModel
import com.example.ui.viewmodels.StudyPlannerViewModel

// --- QUIZ SCREEN ---
@Composable
fun QuizScreen(
    quizViewModel: QuizViewModel,
    onNavigateBack: () -> Unit
) {
    val questions by quizViewModel.questions.collectAsState()
    val currentIndex by quizViewModel.currentQuestionIndex.collectAsState()
    val selectedAnswers by quizViewModel.selectedAnswers.collectAsState()
    val isSubmitted by quizViewModel.isQuizSubmitted.collectAsState()
    val score by quizViewModel.score.collectAsState()

    val currentQ = questions.getOrNull(currentIndex)

    Scaffold(
        topBar = {
            EduTopAppBar(
                title = "Practice Quiz",
                subtitle = "BECE / WASSCE Exam Revision Questions",
                showBackButton = true,
                onBackClick = onNavigateBack
            )
        },
        containerColor = OffWhiteBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            if (isSubmitted) {
                // Result Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldGreenPrimary)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Trophy",
                            tint = GhanaGoldAccent,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Quiz Completed!",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Your Score: $score / ${questions.size}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = GhanaGoldAccent,
                                fontSize = 28.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { quizViewModel.loadQuiz("C_MATH") },
                            colors = ButtonDefaults.buttonColors(containerColor = GhanaGoldAccent),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Try Another Quiz", color = TextDarkPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (currentQ != null) {
                // Progress Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentIndex + 1} of ${questions.size}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDarkPrimary
                        )
                    )
                    Surface(
                        color = MintGreenContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "WASSCE Core Maths",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreenDark
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = EmeraldGreenPrimary,
                    trackColor = Color.LightGray
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Question Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = currentQ.question,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDarkPrimary,
                                fontSize = 18.sp,
                                lineHeight = 24.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Options List
                        currentQ.options.forEachIndexed { optIndex, optionText ->
                            val isSelected = selectedAnswers[currentIndex] == optIndex
                            Surface(
                                color = if (isSelected) MintGreenContainer else OffWhiteBg,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable {
                                        quizViewModel.selectAnswer(currentIndex, optIndex)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { quizViewModel.selectAnswer(currentIndex, optIndex) },
                                        colors = RadioButtonDefaults.colors(selectedColor = EmeraldGreenPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = TextDarkPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Question Navigation Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { quizViewModel.previousQuestion() },
                        enabled = currentIndex > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                    ) {
                        Text("Previous")
                    }

                    if (currentIndex == questions.size - 1) {
                        Button(
                            onClick = { quizViewModel.submitQuiz() },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Submit Quiz", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { quizViewModel.nextQuestion() },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Next Question", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- STUDY PLANNER SCREEN ---
@Composable
fun StudyPlannerScreen(
    studyPlannerViewModel: StudyPlannerViewModel,
    onNavigateBack: () -> Unit
) {
    val tasks by studyPlannerViewModel.tasks.collectAsState()
    var showAddTaskDialog by remember { mutableStateOf(false) }

    var newTitle by remember { mutableStateOf("") }
    var newSubject by remember { mutableStateOf("Core Maths") }
    var newPriority by remember { mutableStateOf("High") }

    Scaffold(
        topBar = {
            EduTopAppBar(
                title = "Study Planner",
                subtitle = "Timetable & Daily Task Manager",
                showBackButton = true,
                onBackClick = onNavigateBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTaskDialog = true },
                containerColor = EmeraldGreenPrimary,
                contentColor = PureWhite,
                modifier = Modifier.testTag("planner_add_task_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        },
        containerColor = OffWhiteBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "My Study Schedule & Tasks",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDarkPrimary
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(tasks) { task ->
                    TaskCardItem(
                        task = task,
                        onToggle = { studyPlannerViewModel.toggleTaskCompleted(task) },
                        onDelete = { studyPlannerViewModel.deleteTask(task.id) }
                    )
                }
            }
        }

        if (showAddTaskDialog) {
            AlertDialog(
                onDismissRequest = { showAddTaskDialog = false },
                title = { Text("Add New Study Task") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text("Task Title") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newSubject,
                            onValueChange = { newSubject = it },
                            label = { Text("Subject") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            studyPlannerViewModel.addTask(
                                title = newTitle,
                                subject = newSubject,
                                dueDate = "Today",
                                time = "17:00",
                                priority = newPriority
                            )
                            newTitle = ""
                            showAddTaskDialog = false
                        }
                    ) {
                        Text("Add Task")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddTaskDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun TaskCardItem(
    task: StudyTaskEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { onToggle() },
                    colors = CheckboxDefaults.colors(checkedColor = EmeraldGreenPrimary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (task.isCompleted) Color.Gray else TextDarkPrimary
                        )
                    )
                    Text(
                        text = "${task.subject} • Due ${task.dueDate} at ${task.time}",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextDarkSecondary)
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f))
            }
        }
    }
}

// --- PROGRESS SCREEN ---
@Composable
fun ProgressScreen(
    authViewModel: AuthViewModel,
    quizViewModel: QuizViewModel,
    onNavigateBack: () -> Unit
) {
    val userProfile by authViewModel.userProfile.collectAsState()
    val quizHistory by quizViewModel.quizHistory.collectAsState()

    Scaffold(
        topBar = {
            EduTopAppBar(
                title = "Study Progress & Analytics",
                subtitle = "Track your learning journey",
                showBackButton = true,
                onBackClick = onNavigateBack
            )
        },
        containerColor = OffWhiteBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // High Level Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatMetricCard(
                    title = "Study Hours",
                    value = "${userProfile?.totalStudyHours ?: 14.5} hrs",
                    icon = Icons.Default.Schedule,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    title = "Avg Quiz Score",
                    value = "${userProfile?.averageScorePercent ?: 88}%",
                    icon = Icons.Default.Star,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Subject Mastery Breakdown
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Subject Mastery Levels",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDarkPrimary
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SubjectMasteryBar("Core Mathematics", 0.92f)
                    SubjectMasteryBar("Integrated Science", 0.85f)
                    SubjectMasteryBar("English Language", 0.90f)
                    SubjectMasteryBar("Social Studies", 0.78f)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Recent Quiz History",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextDarkPrimary
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            quizHistory.forEach { qResult ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(qResult.subject, fontWeight = FontWeight.Bold)
                            Text(qResult.dateFormatted, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        Text(
                            text = "${qResult.score}/${qResult.totalQuestions}",
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldGreenPrimary,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMetricCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = EmeraldGreenPrimary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Text(title, style = MaterialTheme.typography.bodySmall.copy(color = TextDarkSecondary))
        }
    }
}

@Composable
private fun SubjectMasteryBar(subjectName: String, progress: Float) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(subjectName, fontWeight = FontWeight.Medium)
            Text("${(progress * 100).toInt()}%", fontWeight = FontWeight.Bold, color = EmeraldGreenPrimary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = EmeraldGreenPrimary,
            trackColor = MintGreenContainer
        )
    }
}

// --- PROFILE SCREEN ---
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit,
    onLogoutDone: () -> Unit
) {
    val userProfile by authViewModel.userProfile.collectAsState()

    Scaffold(
        topBar = {
            EduTopAppBar(
                title = "Student Profile",
                subtitle = "Account & Settings"
            )
        },
        bottomBar = {
            EduBottomNavBar(
                currentRoute = "profile",
                onNavigate = onNavigate
            )
        },
        containerColor = OffWhiteBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Avatar Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(EmeraldGreenPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userProfile?.name?.take(1)?.uppercase() ?: "K",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = PureWhite,
                                fontSize = 36.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = userProfile?.name ?: "Kwame Mensah",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDarkPrimary
                        )
                    )

                    Text(
                        text = userProfile?.email ?: "kwame@edumate.gh",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextDarkSecondary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        color = GhanaGoldContainer,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = userProfile?.levelName ?: "Senior High School (SHS)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDarkPrimary
                            ),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "🏫 ${userProfile?.schoolName ?: "Prempeh College, Kumasi"}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextDarkSecondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Badges & Achievements
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Student Badges 🏆",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextDarkPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        BadgeItem("WASSCE Scholar", Icons.Default.EmojiEvents)
                        BadgeItem("7-Day Streak", Icons.Default.LocalFireDepartment)
                        BadgeItem("Math Master", Icons.Default.AutoAwesome)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Logout Button
            Button(
                onClick = {
                    authViewModel.logout(onLogoutDone)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_logout_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDC2626),
                    contentColor = PureWhite
                )
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BadgeItem(name: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(GhanaGoldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = name, tint = GhanaGoldAccent)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
    }
}
