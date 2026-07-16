package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val navController = rememberNavController()
                    val viewModel: MainViewModel = viewModel()

                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH
                    ) {
                        composable(Routes.SPLASH) {
                            SplashScreen(viewModel = viewModel) { route ->
                                navController.navigate(route) {
                                    popUpTo(Routes.SPLASH) { inclusive = true }
                                }
                            }
                        }

                        composable(Routes.ONBOARDING) {
                            OnboardingScreen {
                                navController.navigate(Routes.AUTH) {
                                    popUpTo(Routes.ONBOARDING) { inclusive = true }
                                }
                            }
                        }

                        composable(Routes.AUTH) {
                            AuthScreen(viewModel = viewModel) { targetRoute ->
                                navController.navigate(targetRoute) {
                                    popUpTo(Routes.AUTH) { inclusive = true }
                                }
                            }
                        }

                        composable(Routes.ROLE_SELECTION) {
                            RoleSelectionScreen(viewModel = viewModel) { route ->
                                navController.navigate(route) {
                                    popUpTo(Routes.ROLE_SELECTION) { inclusive = true }
                                }
                            }
                        }

                        composable(Routes.WIZARD) {
                            WizardScreen(viewModel = viewModel) {
                                navController.navigate(Routes.ADMIN_DASHBOARD) {
                                    popUpTo(Routes.WIZARD) { inclusive = true }
                                }
                            }
                        }

                        composable(Routes.STUDENT_HOME) {
                            StudentHomeScreen(
                                viewModel = viewModel,
                                onNavigateDetail = { id ->
                                    viewModel.selectMess(id)
                                    navController.navigate(Routes.MESS_DETAIL)
                                },
                                onNavigateMeals = {
                                    navController.navigate(Routes.MENU_HISTORY) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateNotifications = {
                                    navController.navigate(Routes.NOTIFICATIONS) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateProfile = {
                                    navController.navigate(Routes.PROFILE) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onLogout = {
                                    viewModel.logout {
                                        navController.navigate(Routes.AUTH) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(Routes.MESS_DETAIL) {
                            StudentMessDetailScreen(
                                viewModel = viewModel,
                                onBack = {
                                    navController.popBackStack()
                                },
                                onNavigateFeedback = {
                                    navController.navigate(Routes.FEEDBACK)
                                },
                                onNavigateHistory = {
                                    navController.navigate(Routes.MENU_HISTORY)
                                },
                                onNavigateExplore = {
                                    navController.navigate(Routes.STUDENT_HOME) {
                                        popUpTo(Routes.STUDENT_HOME) { inclusive = true }
                                    }
                                },
                                onNavigateMeals = {
                                    navController.navigate(Routes.MENU_HISTORY) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateNotifications = {
                                    navController.navigate(Routes.NOTIFICATIONS) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateProfile = {
                                    navController.navigate(Routes.PROFILE) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable(Routes.MENU_HISTORY) {
                            MenuHistoryScreen(
                                viewModel = viewModel,
                                onNavigateExplore = {
                                    navController.navigate(Routes.STUDENT_HOME) {
                                        popUpTo(Routes.STUDENT_HOME) { inclusive = true }
                                    }
                                },
                                onNavigateNotifications = {
                                    navController.navigate(Routes.NOTIFICATIONS) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateProfile = {
                                    navController.navigate(Routes.PROFILE) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateDetail = { id ->
                                    viewModel.selectMess(id)
                                    navController.navigate(Routes.MESS_DETAIL)
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                viewModel = viewModel,
                                onNavigateExplore = {
                                    navController.navigate(Routes.STUDENT_HOME) {
                                        popUpTo(Routes.STUDENT_HOME) { inclusive = true }
                                    }
                                },
                                onNavigateMeals = {
                                    navController.navigate(Routes.MENU_HISTORY) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateProfile = {
                                    navController.navigate(Routes.PROFILE) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Routes.FEEDBACK) {
                            StudentFeedbackScreen(
                                viewModel = viewModel,
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Routes.ADMIN_DASHBOARD) {
                            AdminDashboardScreen(
                                viewModel = viewModel,
                                onNavigateEditMenu = {
                                    navController.navigate(Routes.ADMIN_EDIT_MENU)
                                },
                                onNavigateProfile = {
                                    navController.navigate(Routes.PROFILE)
                                },
                                onLogout = {
                                    viewModel.logout {
                                        navController.navigate(Routes.AUTH) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(Routes.SUPER_ADMIN_DASHBOARD) {
                            SuperAdminDashboardScreen(
                                viewModel = viewModel,
                                onLogout = {
                                    viewModel.logout {
                                        navController.navigate(Routes.AUTH) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(Routes.ADMIN_EDIT_MENU) {
                            AdminEditMenuScreen(
                                viewModel = viewModel,
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                viewModel = viewModel,
                                onNavigateExplore = {
                                    navController.navigate(Routes.STUDENT_HOME) {
                                        popUpTo(Routes.STUDENT_HOME) { inclusive = true }
                                    }
                                },
                                onNavigateMeals = {
                                    navController.navigate(Routes.MENU_HISTORY) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateNotifications = {
                                    navController.navigate(Routes.NOTIFICATIONS) {
                                        popUpTo(Routes.STUDENT_HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onBack = {
                                    navController.popBackStack()
                                },
                                onLogout = {
                                    viewModel.logout {
                                        navController.navigate(Routes.AUTH) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
