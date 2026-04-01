package com.khlamov.notebook.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.khlamov.notebook.ui.screens.edit.EditNoteDestination
import com.khlamov.notebook.ui.screens.edit.EditNoteScreen
import com.khlamov.notebook.ui.screens.edit.EditNoteViewModel
import com.khlamov.notebook.ui.screens.list.NoteListDestination
import com.khlamov.notebook.ui.screens.list.NoteListScreen

@Composable
fun AppNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = NoteListDestination.route
    ) {
        composable(NoteListDestination.route) {
            NoteListScreen(
                onNoteClick = { navController.navigate(EditNoteDestination.route) }
            )
        }

        composable(EditNoteDestination.route) {
            val viewModel: EditNoteViewModel = viewModel()

            EditNoteScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
