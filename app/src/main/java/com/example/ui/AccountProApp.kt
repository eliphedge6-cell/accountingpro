package com.example.ui

import android.app.Application
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AiRepository
import com.example.data.FirestoreRepository
import com.example.data.authStateFlow
import com.example.data.signOutUser
import com.example.model.LessonTopic
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.GoldBadge
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DocumentSolverScreen
import com.example.ui.screens.ExamCentreScreen
import com.example.ui.screens.NoteGeneratorScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.TutorScreen
import com.example.ui.theme.AntiqueGold
import com.example.viewmodel.AccountProViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class NavDest(
    val label: String,
    val title: String,
    val icon: ImageVector,
    val testTag: String,
    val isPrimaryMobileTab: Boolean = false
) {
    HOME("Home", "AccountPro AI", Icons.Rounded.Home, "nav_home", true),
    TUTOR("AI Tutor", "AI Accounting Tutor", Icons.Rounded.AutoAwesome, "nav_tutor", true),
    COURSES("Courses", "Accounting Library", Icons.Rounded.MenuBook, "nav_courses", true),
    EXAMS("Exams", "Exam Practice Centre", Icons.Rounded.Quiz, "nav_exams", true),
    TOOLKIT("Toolkit", "Study Toolkit", Icons.Rounded.GridView, "nav_toolkit", true),
    CALCULATOR("Calculator", "AI Accounting Calculator", Icons.Rounded.Calculate, "nav_calculator"),
    NOTES("AI Notes", "AI Note Generator", Icons.Rounded.EditNote, "nav_notes"),
    SOLVER("Doc Solver", "Document & Image Solver", Icons.Rounded.DocumentScanner, "nav_solver"),
    PLANNER("Planner", "Personal Study Planner", Icons.Rounded.CalendarMonth, "nav_planner"),
    COMMUNITY("Community", "Student Community", Icons.Rounded.Forum, "nav_community"),
    PROFILE("Profile", "Student Profile", Icons.Rounded.Person, "nav_profile"),
    PLANS("Plans", "Membership & Plans", Icons.Rounded.WorkspacePremium, "nav_plans"),
    ADMIN("Admin", "Administrator Console", Icons.Rounded.AdminPanelSettings, "nav_admin")
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { /* Reactive authStateFlow handles transition */ })
    } else {
        key(user.uid) {
            AuthenticatedAccountProRoot(firebaseUser = user)
        }
    }
}

@Composable
private fun AuthenticatedAccountProRoot(firebaseUser: FirebaseUser) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AccountProViewModel = viewModel(
        key = firebaseUser.uid,
        factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] ?: application
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                AccountProViewModel(
                    firestoreRepo = FirestoreRepository(db = db),
                    aiRepo = AiRepository(),
                    currentUserId = firebaseUser.uid,
                    firebaseUser = firebaseUser
                )
            }
        }
    )

    AccountProMainShell(
        viewModel = viewModel,
        firebaseUser = firebaseUser,
        onSignOut = {
            signOutUser(
                credentialManager = credentialManager,
                scope = scope
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountProMainShell(
    viewModel: AccountProViewModel,
    firebaseUser: FirebaseUser,
    onSignOut: () -> Unit
) {
    var activeDest by remember { mutableStateOf(NavDest.HOME) }
    var selectedLesson by remember { mutableStateOf<LessonTopic?>(null) }
    var sidebarExpanded by remember { mutableStateOf(true) }

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val savedNotesState by viewModel.savedNotesState.collectAsStateWithLifecycle()
    val examAttemptsState by viewModel.examAttemptsState.collectAsStateWithLifecycle()
    val studyPlansState by viewModel.studyPlansState.collectAsStateWithLifecycle()
    val communityPostsState by viewModel.communityPostsState.collectAsStateWithLifecycle()
    val publishedCoursesState by viewModel.publishedCoursesState.collectAsStateWithLifecycle()
    val selectedRepliesState by viewModel.selectedPostRepliesState.collectAsStateWithLifecycle()

    val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
    val tutorLoading by viewModel.tutorLoading.collectAsStateWithLifecycle()
    val tutorError by viewModel.tutorError.collectAsStateWithLifecycle()

    val calcAiState by viewModel.calcAiState.collectAsStateWithLifecycle()
    val examQuestions by viewModel.examQuestions.collectAsStateWithLifecycle()
    val examLoading by viewModel.examLoading.collectAsStateWithLifecycle()
    val examError by viewModel.examError.collectAsStateWithLifecycle()
    val openGradingFeedback by viewModel.openGradingFeedback.collectAsStateWithLifecycle()

    val noteGenState by viewModel.noteGenState.collectAsStateWithLifecycle()
    val flashcardsState by viewModel.flashcardsState.collectAsStateWithLifecycle()
    val solverState by viewModel.solverState.collectAsStateWithLifecycle()
    val studyAdviceState by viewModel.studyAdviceState.collectAsStateWithLifecycle()

    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val adminReportsState by viewModel.adminReportsState.collectAsStateWithLifecycle()
    val adminCoursesState by viewModel.adminCoursesState.collectAsStateWithLifecycle()
    val adminPostsState by viewModel.adminPostsState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    val fallbackProfile = remember(firebaseUser) {
        UserProfile(
            userId = firebaseUser.uid,
            displayName = firebaseUser.displayName ?: "Accounting Scholar",
            email = firebaseUser.email ?: ""
        )
    }
    val profile = when (val p = profileState) {
        is UiState.Success -> p.data ?: fallbackProfile
        else -> fallbackProfile
    }
    val savedNotes = (savedNotesState as? UiState.Success)?.data.orEmpty()
    val examAttempts = (examAttemptsState as? UiState.Success)?.data.orEmpty()
    val studyPlans = (studyPlansState as? UiState.Success)?.data.orEmpty()
    val communityPosts = (communityPostsState as? UiState.Success)?.data.orEmpty()
    val publishedCourses = (publishedCoursesState as? UiState.Success)?.data.orEmpty()
    val selectedReplies = (selectedRepliesState as? UiState.Success)?.data.orEmpty()

    val sidebarItems = remember(isAdmin) {
        NavDest.entries.filter {
            it != NavDest.TOOLKIT && (it != NavDest.ADMIN || isAdmin)
        }
    }
    val mobileTabs = remember { NavDest.entries.filter { it.isPrimaryMobileTab } }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        BackHandler(enabled = activeDest != NavDest.HOME) {
            activeDest = if (!isWideScreen && !activeDest.isPrimaryMobileTab) {
                NavDest.TOOLKIT
            } else {
                NavDest.HOME
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWideScreen) {
                CollapsibleSidebar(
                    expanded = sidebarExpanded,
                    onToggleExpanded = { sidebarExpanded = !sidebarExpanded },
                    items = sidebarItems,
                    activeDest = activeDest,
                    profile = profile,
                    onSelectDest = { activeDest = it }
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    val showBackOnCompact = !isWideScreen && !activeDest.isPrimaryMobileTab
                    CenterAlignedTopAppBar(
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        navigationIcon = {
                            if (showBackOnCompact) {
                                IconButton(
                                    onClick = { activeDest = NavDest.TOOLKIT },
                                    modifier = Modifier.testTag("top_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to Toolkit"
                                    )
                                }
                            } else if (!isWideScreen) {
                                IconButton(
                                    onClick = { activeDest = NavDest.PLANS },
                                    modifier = Modifier.testTag("top_plans_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = "Membership plans",
                                        tint = AntiqueGold
                                    )
                                }
                            }
                        },
                        title = {
                            Text(
                                text = activeDest.title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        actions = {
                            if (isAdmin && !isWideScreen) {
                                IconButton(
                                    onClick = { activeDest = NavDest.ADMIN },
                                    modifier = Modifier.testTag("top_admin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AdminPanelSettings,
                                        contentDescription = "Admin console",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            IconButton(
                                onClick = { activeDest = NavDest.PROFILE },
                                modifier = Modifier.testTag("top_profile_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = profile.displayName.firstOrNull()?.uppercase() ?: "A",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isWideScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            mobileTabs.forEach { dest ->
                                val selected = activeDest == dest ||
                                    (dest == NavDest.TOOLKIT && !activeDest.isPrimaryMobileTab)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeDest = dest },
                                    icon = { Icon(dest.icon, contentDescription = dest.label) },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp)
                    ) {
                        if (profileState is UiState.Loading) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                    Text(
                                        "Syncing student ledger & progress...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        } else if (profileState is UiState.Error) {
                            val errMsg = (profileState as UiState.Error).message
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = errMsg,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            when (activeDest) {
                                NavDest.HOME -> DashboardScreen(
                                    profile = profile,
                                    examAttempts = examAttempts,
                                    studyPlans = studyPlans,
                                    onContinueLearning = { lesson ->
                                        selectedLesson = lesson
                                        activeDest = NavDest.COURSES
                                    },
                                    onOpenTutor = { activeDest = NavDest.TUTOR },
                                    onOpenCalculator = { activeDest = NavDest.CALCULATOR },
                                    onOpenExamCentre = { activeDest = NavDest.EXAMS },
                                    onOpenNotes = { activeDest = NavDest.NOTES },
                                    onOpenSolver = { activeDest = NavDest.SOLVER },
                                    onOpenPlanner = { activeDest = NavDest.PLANNER },
                                    onOpenProfile = { activeDest = NavDest.PROFILE }
                                )

                                NavDest.TUTOR -> TutorScreen(
                                    messages = tutorMessages,
                                    isLoading = tutorLoading,
                                    errorMessage = tutorError,
                                    onSendMessage = { viewModel.sendTutorMessage(it) },
                                    onClearChat = { viewModel.clearTutorConversation() }
                                )

                                NavDest.COURSES -> CoursesScreen(
                                    profile = profile,
                                    customLessons = publishedCourses,
                                    initialSelectedLesson = selectedLesson,
                                    onClearInitialLesson = { selectedLesson = null },
                                    onToggleComplete = { id, mins -> viewModel.toggleLessonCompleted(id, mins) },
                                    onToggleBookmark = { id -> viewModel.toggleBookmarkLesson(id) },
                                    onToggleDifficult = { topic -> viewModel.toggleDifficultTopic(topic) },
                                    onAskTutor = { prompt ->
                                        activeDest = NavDest.TUTOR
                                        viewModel.sendTutorMessage(prompt)
                                    }
                                )

                                NavDest.EXAMS -> ExamCentreScreen(
                                    questions = examQuestions,
                                    isLoading = examLoading,
                                    errorMessage = examError,
                                    openGradingFeedback = openGradingFeedback,
                                    pastAttempts = examAttempts,
                                    onGenerateAiExam = { body, lvl, crs, topic, mode, count ->
                                        viewModel.generateAiExam(body, lvl, crs, topic, mode, count)
                                    },
                                    onLoadCurated = { crs -> viewModel.loadCuratedPractice(crs) },
                                    onGradeOpenAnswer = { q, ans -> viewModel.gradeOpenExamAnswer(q, ans) },
                                    onSubmitAttempt = { body, lvl, crs, topic, mode, total, correct, secs, summary ->
                                        viewModel.submitExamAttempt(body, lvl, crs, topic, mode, total, correct, secs, summary)
                                    }
                                )

                                NavDest.TOOLKIT -> ToolkitHubScreen(
                                    isAdmin = isAdmin,
                                    onSelectDest = { activeDest = it }
                                )

                                NavDest.CALCULATOR -> CalculatorScreen(
                                    calcAiState = calcAiState,
                                    onClearAi = { viewModel.clearCalcAi() },
                                    onExplainWithAi = { res, q -> viewModel.explainCalculationWithAi(res, q) },
                                    onPrepareJournalEntry = { tx, curr -> viewModel.prepareAiJournalEntry(tx, curr) }
                                )

                                NavDest.NOTES -> NoteGeneratorScreen(
                                    noteGenState = noteGenState,
                                    flashcardsState = flashcardsState,
                                    savedNotes = savedNotes,
                                    onGenerate = { subj, topic, mode -> viewModel.generateAiNotes(subj, topic, mode) },
                                    onSaveNote = { title, subj, topic, mode, body ->
                                        viewModel.saveGeneratedNote(title, subj, topic, mode, body)
                                    },
                                    onDeleteNote = { id -> viewModel.deleteSavedNote(id) }
                                )

                                NavDest.SOLVER -> DocumentSolverScreen(
                                    solverState = solverState,
                                    onSolve = { bmps, instr -> viewModel.solveUploadedDocument(bmps, instr) }
                                )

                                NavDest.PLANNER -> StudyPlannerScreen(
                                    profile = profile,
                                    studyPlans = studyPlans,
                                    studyAdviceState = studyAdviceState,
                                    onAddPlan = { title, subj, day, slot, date, mins, milestone ->
                                        viewModel.addStudyPlan(title, subj, day, slot, date, mins, milestone)
                                    },
                                    onToggleCompleted = { id, done -> viewModel.toggleStudyPlan(id, done) },
                                    onDeletePlan = { id -> viewModel.deleteStudyPlan(id) },
                                    onToggleDifficultTopic = { topic -> viewModel.toggleDifficultTopic(topic) },
                                    onGenerateRecommendations = { viewModel.generateRevisionRecommendations() }
                                )

                                NavDest.COMMUNITY -> CommunityScreen(
                                    posts = communityPosts,
                                    selectedReplies = selectedReplies,
                                    onSelectPost = { viewModel.selectCommunityPost(it) },
                                    onCreatePost = { cat, grp, title, body ->
                                        viewModel.createCommunityPost(cat, grp, title, body)
                                    },
                                    onAddReply = { postId, body -> viewModel.addCommunityReply(postId, body) },
                                    onReportContent = { type, id, reason ->
                                        viewModel.reportCommunityContent(type, id, reason)
                                    }
                                )

                                NavDest.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    examAttempts = examAttempts,
                                    savedNotes = savedNotes,
                                    onUpdateProfile = { name, inst, dept, lvl, goal ->
                                        viewModel.updateStudentProfile(name, inst, dept, lvl, goal)
                                    },
                                    onSignOut = onSignOut
                                )

                                NavDest.PLANS -> SubscriptionScreen(
                                    profile = profile,
                                    onSwitchPlan = { viewModel.switchPlanTier(it) }
                                )

                                NavDest.ADMIN -> AdminScreen(
                                    isAdmin = isAdmin,
                                    students = (adminUsersState as? UiState.Success)?.data.orEmpty(),
                                    reports = (adminReportsState as? UiState.Success)?.data.orEmpty(),
                                    courses = (adminCoursesState as? UiState.Success)?.data.orEmpty(),
                                    posts = (adminPostsState as? UiState.Success)?.data.orEmpty(),
                                    onPublishCourse = { subj, topic, title, summary, content, ex, lvl ->
                                        viewModel.publishAdminCourse(subj, topic, title, summary, content, ex, lvl)
                                    },
                                    onToggleCoursePublished = { id, pub -> viewModel.adminToggleCoursePublished(id, pub) },
                                    onTogglePostFlagged = { id, fl -> viewModel.adminTogglePostFlagged(id, fl) },
                                    onResolveReport = { id, st -> viewModel.adminResolveReport(id, st) },
                                    onUpdateStudentPlan = { uid, tier -> viewModel.adminSetUserPlan(uid, tier) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CollapsibleSidebar(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    items: List<NavDest>,
    activeDest: NavDest,
    profile: UserProfile,
    onSelectDest: (NavDest) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxHeight()
            .width(if (expanded) 240.dp else 76.dp)
    ) {
        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "AccountPro AI",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            profile.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier.testTag("sidebar_collapse_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.MenuOpen, contentDescription = "Collapse sidebar")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                Spacer(modifier = Modifier.height(8.dp))

                items.forEach { dest ->
                    NavigationDrawerItem(
                        selected = activeDest == dest,
                        onClick = { onSelectDest(dest) },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .padding(vertical = 2.dp)
                            .testTag("sidebar_${dest.testTag}")
                    )
                }
            }
        } else {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                header = {
                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier.testTag("sidebar_expand_button")
                    ) {
                        Icon(Icons.Rounded.Menu, contentDescription = "Expand sidebar")
                    }
                },
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                items.forEach { dest ->
                    NavigationRailItem(
                        selected = activeDest == dest,
                        onClick = { onSelectDest(dest) },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label, maxLines = 1) },
                        modifier = Modifier.testTag("rail_${dest.testTag}")
                    )
                }
            }
        }
    }
}

private data class ToolkitEntry(
    val dest: NavDest,
    val title: String,
    val subtitle: String,
    val badge: String
)

@Composable
private fun ToolkitHubScreen(
    isAdmin: Boolean,
    onSelectDest: (NavDest) -> Unit
) {
    val entries = remember(isAdmin) {
        buildList {
            add(
                ToolkitEntry(
                    NavDest.CALCULATOR,
                    "AI Accounting Calculator",
                    "12 deterministic modes: Depreciation, Ratios, Statements, Variances, Break-Even & NPV.",
                    "6-Step Working"
                )
            )
            add(
                ToolkitEntry(
                    NavDest.NOTES,
                    "AI Note & Flashcard Generator",
                    "Create lecture notes, summaries, everyday analogies, flashcards & exportable guides.",
                    "Export & Share"
                )
            )
            add(
                ToolkitEntry(
                    NavDest.SOLVER,
                    "Document & Image Solver",
                    "Upload exam question photos or PDF papers for step-by-step worked accounting solutions.",
                    "Photo & PDF"
                )
            )
            add(
                ToolkitEntry(
                    NavDest.PLANNER,
                    "Personal Study Planner",
                    "Track exam milestones, weekly study blocks, tough topics & 7-day AI revision coaching.",
                    "Timetable"
                )
            )
            add(
                ToolkitEntry(
                    NavDest.COMMUNITY,
                    "Student Learning Community",
                    "Join ICAN, ACCA & University study circles, answer weekly challenges & share ideas.",
                    "Peer Q&A"
                )
            )
            add(
                ToolkitEntry(
                    NavDest.PROFILE,
                    "Student Profile & Achievements",
                    "Update your academic track, institution, daily study goal & view earned badges.",
                    "Portfolio"
                )
            )
            add(
                ToolkitEntry(
                    NavDest.PLANS,
                    "Membership & Academic Plans",
                    "Compare Free vs Premium Academic tiers in NGN ₦ or USD $.",
                    "Free / Pro"
                )
            )
            if (isAdmin) {
                add(
                    ToolkitEntry(
                        NavDest.ADMIN,
                        "Administrator Console",
                        "Publish curriculum lessons, moderate community reports & manage student quotas.",
                        "Admin RBAC"
                    )
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Accounting Study Toolkit", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Specialized calculators, multimodal document solvers, planners, and peer circles.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(entries, key = { it.dest.name }) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectDest(item.dest) }
                    .testTag("toolkit_card_${item.dest.name.lowercase()}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = item.dest.icon,
                                contentDescription = item.title,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            GoldBadge(text = item.badge)
                        }
                        Text(
                            text = item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
