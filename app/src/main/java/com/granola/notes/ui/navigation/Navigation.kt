package com.granola.notes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.granola.notes.data.ai.PlaceholderTranscriptionService
import com.granola.notes.data.database.AppDatabase
import com.granola.notes.data.repository.MeetingRepository
import com.granola.notes.ui.screens.MeetingDetailScreen
import com.granola.notes.ui.screens.MeetingListScreen
import com.granola.notes.ui.screens.RecordingScreen
import com.granola.notes.viewmodel.MeetingDetailViewModel
import com.granola.notes.viewmodel.MeetingListViewModel
import com.granola.notes.viewmodel.RecordingViewModel

sealed class Screen(val route: String) {
    object MeetingList : Screen("meeting_list")
    object Recording : Screen("recording")
    object MeetingDetail : Screen("meeting_detail/{meetingId}") {
        fun createRoute(meetingId: Long) = "meeting_detail/$meetingId"
    }
}

@Composable
fun GranolaNavigation(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val database = AppDatabase.getDatabase(context)
    val repository = MeetingRepository(database.meetingDao(), database.noteDao())
    val transcriptionService = PlaceholderTranscriptionService()

    NavHost(
        navController = navController,
        startDestination = Screen.MeetingList.route
    ) {
        composable(Screen.MeetingList.route) {
            val viewModel = MeetingListViewModel(repository)
            MeetingListScreen(
                viewModel = viewModel,
                onMeetingClick = { meetingId ->
                    navController.navigate(Screen.MeetingDetail.createRoute(meetingId))
                },
                onNewMeetingClick = {
                    navController.navigate(Screen.Recording.route)
                }
            )
        }

        composable(Screen.Recording.route) {
            val viewModel = RecordingViewModel(repository, transcriptionService)
            RecordingScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.MeetingDetail.route,
            arguments = listOf(
                navArgument("meetingId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val meetingId = backStackEntry.arguments?.getLong("meetingId") ?: 0L
            val viewModel = MeetingDetailViewModel(repository, transcriptionService, meetingId)
            MeetingDetailScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
