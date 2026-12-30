package com.example.suitmedia_assignment.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.suitmedia_assignment.ui.screens.FirstScreen
import com.example.suitmedia_assignment.ui.screens.SecondScreen
import com.example.suitmedia_assignment.ui.screens.ThirdScreen
import com.example.suitmedia_assignment.ui.viewmodel.MainViewModel
import com.example.suitmedia_assignment.ui.viewmodel.UsersViewModel

private object Routes {
    const val FIRST = "first_screen"
    const val SECOND = "second_screen"
    const val THIRD = "third_screen"
}

@Composable
fun SuitmediaApp(
    mainViewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    val mainUiState by mainViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.FIRST
    ) {
        composable(Routes.FIRST) {
            FirstScreen(
                name = mainUiState.nameInput,
                palindrome = mainUiState.palindromeInput,
                onNameChange = mainViewModel::onNameInputChanged,
                onPalindromeChange = mainViewModel::onPalindromeInputChanged,
                onNextClick = {
                    mainViewModel.submitName()
                    navController.navigate(Routes.SECOND)
                }
            )
        }

        composable(Routes.SECOND) {
            SecondScreen(
                userName = mainUiState.submittedName,
                selectedUserName = mainUiState.selectedUserName,
                onBackClick = { navController.popBackStack() },
                onChooseUserClick = { navController.navigate(Routes.THIRD) }
            )
        }

        composable(Routes.THIRD) {
            val usersViewModel: UsersViewModel = viewModel(factory = UsersViewModel.factory())
            ThirdScreen(
                viewModel = usersViewModel,
                onBackClick = { navController.popBackStack() },
                onUserSelected = { user ->
                    mainViewModel.selectUser(user.fullName)
                    navController.popBackStack()
                }
            )
        }
    }
}
