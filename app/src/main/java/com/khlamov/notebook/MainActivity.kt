package com.khlamov.notebook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.khlamov.notebook.data.NoteStore
import com.khlamov.notebook.ui.navigation.AppNavigation
import com.khlamov.notebook.ui.theme.NotebookAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NoteStore.init(filesDir)

        setContent {
            NotebookAppTheme {
                val navController = rememberNavController()
                AppNavigation(navController = navController)
            }
        }
    }
}
