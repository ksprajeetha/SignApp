package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.SignCatalog
import com.example.data.SignFeedbackRepository
import com.example.data.SignProgressRepository
import com.example.firebase.authStateFlow
import com.example.firebase.signOutUser
import com.example.model.SignClassTab
import com.example.model.UiState
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.PacksScreen
import com.example.ui.screens.PracticeCameraScreen
import com.example.ui.screens.ProgressScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = { /* AuthStateListener updates state automatically */ })
    } else {
        key(user.uid) {
            SignClassAuthenticatedShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "SignClass Learner",
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun SignClassAuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: SignClassViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SignClassViewModel(
                    progressRepository = SignProgressRepository(db),
                    feedbackRepository = SignFeedbackRepository(),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName
                )
            }
        }
    )

    LaunchedEffect(viewModel) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val selectedPackFilter by viewModel.selectedPackFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val activePackDetailId by viewModel.activePackDetailId.collectAsStateWithLifecycle()
    val activeLessonId by viewModel.activeLessonId.collectAsStateWithLifecycle()
    val practiceLessonId by viewModel.practiceLessonId.collectAsStateWithLifecycle()
    val feedbackState by viewModel.feedbackState.collectAsStateWithLifecycle()

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val progressState by viewModel.signProgressState.collectAsStateWithLifecycle()
    val logsState by viewModel.practiceLogsState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val progressMap = (progressState as? UiState.Success)?.data.orEmpty()
    val practiceLogs = (logsState as? UiState.Success)?.data.orEmpty()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail && activeLessonId == null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        SignClassTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && activeLessonId == null) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        SignClassTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.TopCenter,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.widthIn(max = 720.dp).fillMaxSize()) {
                        val activeLesson = activeLessonId?.let { SignCatalog.lessonById(it) }
                        if (activeLesson != null) {
                            LessonDetailScreen(
                                lesson = activeLesson,
                                progress = progressMap[activeLesson.id],
                                onBack = viewModel::closeLesson,
                                onPracticeWithCamera = { viewModel.startPractice(activeLesson.id) },
                                onToggleMastered = { viewModel.toggleMastered(activeLesson) },
                                onToggleBookmark = { viewModel.toggleBookmark(activeLesson) }
                            )
                        } else {
                            when (selectedTab) {
                                SignClassTab.LEARN -> LearnScreen(
                                    profile = profile,
                                    fallbackName = userDisplayName,
                                    progressMap = progressMap,
                                    onOpenPack = viewModel::openPack,
                                    onOpenLesson = viewModel::openLesson,
                                    onStartCameraPractice = viewModel::startPractice
                                )

                                SignClassTab.PACKS -> PacksScreen(
                                    selectedPackFilter = selectedPackFilter,
                                    searchQuery = searchQuery,
                                    activePackDetailId = activePackDetailId,
                                    progressMap = progressMap,
                                    onSelectFilter = viewModel::setPackFilter,
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onOpenPack = viewModel::openPack,
                                    onClosePackDetail = viewModel::closePackDetail,
                                    onOpenLesson = viewModel::openLesson,
                                    onToggleBookmark = viewModel::toggleBookmark
                                )

                                SignClassTab.PRACTICE -> PracticeCameraScreen(
                                    selectedLessonId = practiceLessonId,
                                    feedbackState = feedbackState,
                                    onSelectLesson = viewModel::selectPracticeLesson,
                                    onAnalyzeBitmap = viewModel::analyzeSignBitmap,
                                    onResetFeedback = viewModel::resetFeedback,
                                    onOpenLessonGuide = viewModel::openLesson
                                )

                                SignClassTab.PROGRESS -> ProgressScreen(
                                    profile = profile,
                                    fallbackName = userDisplayName,
                                    userEmail = userEmail,
                                    progressMap = progressMap,
                                    practiceLogs = practiceLogs,
                                    onUpdateRole = viewModel::updateRole,
                                    onOpenLesson = viewModel::openLesson,
                                    onDeleteLog = viewModel::deletePracticeLog,
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: SignClassTab, selected: Boolean): ImageVector = when (tab) {
    SignClassTab.LEARN -> if (selected) Icons.Rounded.AutoStories else Icons.Outlined.AutoStories
    SignClassTab.PACKS -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
    SignClassTab.PRACTICE -> if (selected) Icons.Rounded.CameraAlt else Icons.Outlined.CameraAlt
    SignClassTab.PROGRESS -> if (selected) Icons.Rounded.Insights else Icons.Outlined.Insights
}
