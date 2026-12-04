
package com.example.cashgo1.navigation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.cashgo1.ui.screens.auth.GoogleAuthClient
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.cashgo1.ui.screens.splash.SplashScreen

import com.example.cashgo1.ui.screens.onboarding.Onboarding1Screen
import com.example.cashgo1.ui.screens.onboarding.Onboarding2Screen
import com.example.cashgo1.ui.screens.onboarding.Onboarding3Screen

import com.example.cashgo1.ui.screens.auth.LoginScreen
import com.example.cashgo1.ui.screens.auth.RegisterScreen
import com.example.cashgo1.ui.screens.auth.OtpScreen
import com.example.cashgo1.ui.screens.auth.ForgotPasswordScreen
import com.example.cashgo1.ui.screens.auth.ResetPasswordScreen

import com.example.cashgo1.ui.screens.home.HomeScreen
import com.example.cashgo1.ui.screens.home.OrdersScreen
import com.example.cashgo1.ui.screens.home.OrderDetailScreen
import com.example.cashgo1.ui.screens.home.WalletScreen
import com.example.cashgo1.ui.screens.home.WithdrawScreen
import com.example.cashgo1.ui.screens.home.ProfileScreen

object CashGoRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING_1 = "onboarding1"
    const val ONBOARDING_2 = "onboarding2"
    const val ONBOARDING_3 = "onboarding3"

    const val LOGIN = "login"
    const val REGISTER = "register"
    const val OTP = "otp"
    const val OTP_RESET = "otp_reset"
    const val FORGOT_PASSWORD = "forgot_password"
    const val RESET_PASSWORD = "reset_password"

    const val HOME = "home"
    const val ORDERS = "orders"
    const val ORDER_DETAIL = "order_detail"
    const val WALLET = "wallet"
    const val WITHDRAW = "withdraw"
    const val PROFILE = "profile"
}

@Composable
fun CashGoNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val googleAuthClient = remember {
        GoogleAuthClient(context)
    }
    NavHost(
        navController = navController,
        startDestination = CashGoRoutes.SPLASH
    ) {

        // SPLASH
        composable(CashGoRoutes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(CashGoRoutes.ONBOARDING_1) {
                        popUpTo(CashGoRoutes.SPLASH) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ONBOARDING 1
        composable(CashGoRoutes.ONBOARDING_1) {
            Onboarding1Screen(
                onContinue = {
                    navController.navigate(CashGoRoutes.ONBOARDING_2)
                }
            )
        }

        // ONBOARDING 2
        composable(CashGoRoutes.ONBOARDING_2) {
            Onboarding2Screen(
                onContinue = {
                    navController.navigate(CashGoRoutes.ONBOARDING_3)
                }
            )
        }

        // ONBOARDING 3
        composable(CashGoRoutes.ONBOARDING_3) {
            Onboarding3Screen(
                onContinue = {
                    navController.navigate(CashGoRoutes.LOGIN)
                }
            )
        }

        // LOGIN
        composable(CashGoRoutes.LOGIN) {
            LoginScreen(
                onLogin = {
                    navController.navigate(CashGoRoutes.HOME) {
                        popUpTo(CashGoRoutes.LOGIN) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onRegister = {
                    navController.navigate(CashGoRoutes.REGISTER)
                },
                onForgotPassword = {
                    navController.navigate(CashGoRoutes.FORGOT_PASSWORD)
                },
                onGoogleSignIn = {
                    scope.launch {
                        val result = googleAuthClient.signIn()

                        result.onSuccess {
                            navController.navigate(CashGoRoutes.HOME) {
                                popUpTo(CashGoRoutes.LOGIN) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        }.onFailure { error ->
                            android.widget.Toast.makeText(
                                context,
                                "Đăng nhập Google thất bại: ${error.message}",
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            )
        }

        // REGISTER
        composable(CashGoRoutes.REGISTER) {
            RegisterScreen(
                onRegister = {
                    navController.navigate(CashGoRoutes.OTP)
                },
                onLogin = {
                    navController.popBackStack()
                }
            )
        }

        // OTP REGISTER
        composable(CashGoRoutes.OTP) {
            OtpScreen(
                onVerify = {
                    navController.navigate(CashGoRoutes.LOGIN) {
                        popUpTo(CashGoRoutes.LOGIN) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onResend = {}
            )
        }

        // OTP RESET PASSWORD
        composable(CashGoRoutes.OTP_RESET) {
            OtpScreen(
                onVerify = {
                    navController.navigate(CashGoRoutes.RESET_PASSWORD) {
                        popUpTo(CashGoRoutes.FORGOT_PASSWORD) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onResend = {}
            )
        }

        // FORGOT PASSWORD
        composable(CashGoRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onSendCode = {
                    navController.navigate(CashGoRoutes.OTP_RESET)
                },
                onBackToLogin = {
                    navController.popBackStack(
                        CashGoRoutes.LOGIN,
                        false
                    )
                }
            )
        }

        // RESET PASSWORD
        composable(CashGoRoutes.RESET_PASSWORD) {
            ResetPasswordScreen(
                onResetPassword = {
                    navController.navigate(CashGoRoutes.LOGIN) {
                        popUpTo(CashGoRoutes.LOGIN) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                },
                onBackToLogin = {
                    navController.popBackStack(
                        CashGoRoutes.LOGIN,
                        false
                    )
                }
            )
        }

        // TRANG CHỦ
        composable(CashGoRoutes.HOME) {
            HomeScreen(
                onProfileClick = {
                    navController.navigate(CashGoRoutes.PROFILE) {
                        launchSingleTop = true
                    }
                },
                onOrdersClick = {
                    navController.navigate(CashGoRoutes.ORDERS) {
                        launchSingleTop = true
                    }
                },
                onWalletClick = {
                    navController.navigate(CashGoRoutes.WALLET) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // ĐƠN HÀNG
        composable(CashGoRoutes.ORDERS) {
            OrdersScreen(
                onHomeClick = {
                    navController.popBackStack(CashGoRoutes.HOME, false)
                },
                onWalletClick = {
                    navController.navigate(CashGoRoutes.WALLET) {
                        launchSingleTop = true
                    }
                },
                onProfileClick = {
                    navController.navigate(CashGoRoutes.PROFILE) {
                        launchSingleTop = true
                    }
                },
                onOrderClick = {
                    navController.navigate(CashGoRoutes.ORDER_DETAIL) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // CHI TIẾT ĐƠN HÀNG
        composable(CashGoRoutes.ORDER_DETAIL) {
            OrderDetailScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // VÍ TIỀN
        composable(CashGoRoutes.WALLET) {
            WalletScreen(
                onHomeClick = {
                    navController.popBackStack(
                        CashGoRoutes.HOME,
                        false
                    )
                },
                onOrdersClick = {
                    navController.navigate(CashGoRoutes.ORDERS) {
                        launchSingleTop = true
                    }
                },
                onProfileClick = {
                    navController.navigate(CashGoRoutes.PROFILE) {
                        launchSingleTop = true
                    }
                },
                onWithdrawClick = {
                    navController.navigate(CashGoRoutes.WITHDRAW)
                }
            )
        }

        // RÚT TIỀN
        composable(CashGoRoutes.WITHDRAW) {
            WithdrawScreen()
        }


        // TÀI KHOẢN
        composable(CashGoRoutes.PROFILE) {
            ProfileScreen(
                onHomeClick = {
                    navController.popBackStack(
                        CashGoRoutes.HOME,
                        false
                    )
                },
                onOrdersClick = {
                    navController.navigate(CashGoRoutes.ORDERS) {
                        launchSingleTop = true
                    }
                },
                onWalletClick = {
                    navController.navigate(CashGoRoutes.WALLET) {
                        launchSingleTop = true
                    }
                },
                onLogout = {
                    navController.navigate(CashGoRoutes.LOGIN) {
                        popUpTo(CashGoRoutes.HOME) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
