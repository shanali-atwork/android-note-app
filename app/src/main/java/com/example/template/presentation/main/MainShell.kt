package com.example.template.presentation.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.template.R
import com.example.template.presentation.dashboard.DashboardScreen
import com.example.template.presentation.history.HistoryScreen
import com.example.template.presentation.navigation.Routes
import com.example.template.presentation.notes.NoteEditorScreen
import com.example.template.presentation.notes.NotesListScreen
import com.example.template.presentation.profile.ProfileScreen
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShell(
    onLogout: () -> Unit,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(Unit) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                MainUiEffect.NavigateToLogin -> onLogout()
            }
        }
    }

    if (state.showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(MainUiEvent.DismissLogoutDialog) },
            title = { Text(stringResource(R.string.logout)) },
            text = { Text(stringResource(R.string.logout_message)) },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.onEvent(MainUiEvent.ConfirmLogout) },
                    modifier = Modifier.testTag("logout_confirm_yes"),
                ) {
                    Text(stringResource(R.string.yes))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.onEvent(MainUiEvent.DismissLogoutDialog)
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.testTag("logout_confirm_no"),
                ) {
                    Text(stringResource(R.string.no))
                }
            },
            modifier = Modifier.testTag("logout_dialog"),
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.testTag("side_drawer")) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = state.userName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("drawer_user_name"),
                    )
                    Text(
                        text = state.userEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("drawer_user_email"),
                    )
                }
                HorizontalDivider()
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.dashboard)) },
                    selected = currentRoute == Routes.Dashboard.route,
                    onClick = {
                        navController.navigateSingleTop(Routes.Dashboard.route)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                    modifier = Modifier.testTag("drawer_dashboard"),
                )
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.notes)) },
                    selected = currentRoute?.startsWith("notes") == true ||
                        currentRoute?.startsWith("note_editor") == true,
                    onClick = {
                        navController.navigateSingleTop(Routes.NotesList.route)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Notes, contentDescription = null) },
                    modifier = Modifier.testTag("drawer_notes"),
                )
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.profile)) },
                    selected = currentRoute == Routes.Profile.route,
                    onClick = {
                        navController.navigateSingleTop(Routes.Profile.route)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.testTag("drawer_profile"),
                )
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.history)) },
                    selected = currentRoute == Routes.History.route,
                    onClick = {
                        navController.navigateSingleTop(Routes.History.route)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    modifier = Modifier.testTag("drawer_history"),
                )
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.logout)) },
                    selected = false,
                    onClick = {
                        viewModel.onEvent(MainUiEvent.LogoutClicked)
                        scope.launch { drawerState.close() }
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    modifier = Modifier.testTag("drawer_logout"),
                )
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            when {
                                currentRoute == Routes.Profile.route -> stringResource(R.string.profile)
                                currentRoute == Routes.History.route -> stringResource(R.string.history)
                                currentRoute == Routes.NotesList.route -> stringResource(R.string.notes)
                                currentRoute?.startsWith("note_editor") == true -> stringResource(R.string.edit_note)
                                else -> stringResource(R.string.dashboard)
                            }
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("menu_button"),
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                )
            },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                MainNavHost(
                    navController = navController,
                    userName = state.userName,
                    userEmail = state.userEmail,
                )
            }
        }
    }
}

@Composable
private fun MainNavHost(
    navController: NavHostController,
    userName: String,
    userEmail: String,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Dashboard.route,
    ) {
        composable(Routes.Dashboard.route) {
            DashboardScreen(
                userName = userName,
                onOpenNotes = { navController.navigateSingleTop(Routes.NotesList.route) },
            )
        }
        composable(Routes.NotesList.route) {
            NotesListScreen(
                onAddNote = { navController.navigate(Routes.NoteEditor.create()) },
                onEditNote = { id -> navController.navigate(Routes.NoteEditor.create(id)) },
            )
        }
        composable(
            route = "note_editor?noteId={noteId}",
            arguments = listOf(
                navArgument(Routes.NoteEditor.ARG_NOTE_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            ),
        ) { entry ->
            val noteId = entry.arguments?.getString(Routes.NoteEditor.ARG_NOTE_ID)?.toLongOrNull()
            NoteEditorScreen(
                noteId = noteId,
                onDone = { navController.popBackStack() },
            )
        }
        composable(Routes.Profile.route) {
            ProfileScreen(userName = userName, userEmail = userEmail)
        }
        composable(Routes.History.route) {
            HistoryScreen()
        }
    }
}

private fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
