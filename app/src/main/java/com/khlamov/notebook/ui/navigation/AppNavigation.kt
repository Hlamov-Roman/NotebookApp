package com.khlamov.notebook.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.khlamov.notebook.ui.screens.edit.EditNoteDestination
import com.khlamov.notebook.ui.screens.edit.EditNoteScreen
import com.khlamov.notebook.ui.screens.edit.EditNoteViewModel
import com.khlamov.notebook.ui.screens.list.NoteListDestination
import com.khlamov.notebook.ui.screens.list.NoteListScreen
import com.khlamov.notebook.ui.screens.list.NoteListViewModel

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = NoteListDestination.route
    ) {
        composable(NoteListDestination.route) {
            val viewModel: NoteListViewModel = viewModel(factory = NoteListViewModel.Factory)

            NoteListScreen(
                viewModel = viewModel,
                onNoteClick = { noteId ->
                    navController.navigate(EditNoteDestination.createRoute(noteId))
                },
                onAddNote = {
                    navController.navigate(EditNoteDestination.createRoute())
                }
            )
        }

        composable(
            route = EditNoteDestination.routeWithArgs,
            arguments = listOf(
                navArgument(EditNoteDestination.NOTE_ID_ARG) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            val viewModel: EditNoteViewModel = viewModel(factory = EditNoteViewModel.Factory)

            EditNoteScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
