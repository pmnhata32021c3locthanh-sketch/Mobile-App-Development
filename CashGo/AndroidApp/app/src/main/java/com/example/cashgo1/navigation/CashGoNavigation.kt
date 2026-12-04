
package com.example.cashgo1.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

import com.example.cashgo1.ui.screens.auth.GoogleAuthClient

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
import com.example.cashgo1.ui.screens.home.AffiliateHistoryScreen

// DANH SACH ROUTE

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

    const val ORDER_ID = "orderId"

    const val ORDER_DETAIL_ROUTE =
        "$ORDER_DETAIL/{$ORDER_ID}"

    const val WALLET = "wallet"
    const val WITHDRAW = "withdraw"
    const val PROFILE = "profile"

    const val AFFILIATE_HISTORY = "affiliate_history"

    // TAO ROUTE CHI TIET DON HANG

    fun orderDetail(orderId: String): String {

        return "$ORDER_DETAIL/${Uri.encode(orderId)}"
    }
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

                    navController.navigate(
                        CashGoRoutes.ONBOARDING_1
                    ) {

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

                    navController.navigate(
                        CashGoRoutes.ONBOARDING_2
                    )
                }
            )
        }

        // ONBOARDING 2

        composable(CashGoRoutes.ONBOARDING_2) {

            Onboarding2Screen(

                onContinue = {

                    navController.navigate(
                        CashGoRoutes.ONBOARDING_3
                    )
                }
            )
        }

        // ONBOARDING 3

        composable(CashGoRoutes.ONBOARDING_3) {

            Onboarding3Screen(

                onContinue = {

                    navController.navigate(
                        CashGoRoutes.LOGIN
                    )
                }
            )
        }

        // DANG NHAP

        composable(CashGoRoutes.LOGIN) {

            LoginScreen(

                onLogin = {

                    navController.navigate(
                        CashGoRoutes.HOME
                    ) {

                        popUpTo(CashGoRoutes.LOGIN) {

                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onRegister = {

                    navController.navigate(
                        CashGoRoutes.REGISTER
                    )
                },

                onForgotPassword = {

                    navController.navigate(
                        CashGoRoutes.FORGOT_PASSWORD
                    )
                },

                // DANG NHAP GOOGLE

                onGoogleSignIn = {

                    scope.launch {

                        val result =
                            googleAuthClient.signIn()

                        result.onSuccess {

                            navController.navigate(
                                CashGoRoutes.HOME
                            ) {

                                popUpTo(
                                    CashGoRoutes.LOGIN
                                ) {

                                    inclusive = true
                                }

                                launchSingleTop = true
                            }

                        }.onFailure { error ->

                            Toast.makeText(

                                context,

                                "Đăng nhập Google thất bại: " +
                                        "${error.message}",

                                Toast.LENGTH_LONG

                            ).show()
                        }
                    }
                }
            )
        }

        // DANG KY

        composable(CashGoRoutes.REGISTER) {

            RegisterScreen(

                onRegister = {

                    navController.navigate(
                        CashGoRoutes.OTP
                    )
                },

                onLogin = {

                    navController.popBackStack()
                }
            )
        }

        // OTP DANG KY

        composable(CashGoRoutes.OTP) {

            OtpScreen(

                onVerify = {

                    navController.navigate(
                        CashGoRoutes.LOGIN
                    ) {

                        popUpTo(CashGoRoutes.LOGIN) {

                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onResend = {}
            )
        }

        // OTP QUEN MAT KHAU

        composable(CashGoRoutes.OTP_RESET) {

            OtpScreen(

                onVerify = {

                    navController.navigate(
                        CashGoRoutes.RESET_PASSWORD
                    ) {

                        popUpTo(
                            CashGoRoutes.FORGOT_PASSWORD
                        ) {

                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onResend = {}
            )
        }

        // QUEN MAT KHAU

        composable(CashGoRoutes.FORGOT_PASSWORD) {

            ForgotPasswordScreen(

                onSendCode = {

                    navController.navigate(
                        CashGoRoutes.OTP_RESET
                    )
                },

                onBackToLogin = {

                    navController.popBackStack(

                        CashGoRoutes.LOGIN,

                        false
                    )
                }
            )
        }

        // DAT LAI MAT KHAU

        composable(CashGoRoutes.RESET_PASSWORD) {

            ResetPasswordScreen(

                onResetPassword = {

                    navController.navigate(
                        CashGoRoutes.LOGIN
                    ) {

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

        // TRANG CHU

        composable(CashGoRoutes.HOME) {

            HomeScreen(

                onProfileClick = {

                    navController.navigate(
                        CashGoRoutes.PROFILE
                    ) {

                        launchSingleTop = true
                    }
                },

                onOrdersClick = {

                    navController.navigate(
                        CashGoRoutes.ORDERS
                    ) {

                        launchSingleTop = true
                    }
                },

                onWalletClick = {

                    navController.navigate(
                        CashGoRoutes.WALLET
                    ) {

                        launchSingleTop = true
                    }
                },

                // LICH SU AFFILIATE

                onAffiliateHistoryClick = {

                    navController.navigate(
                        CashGoRoutes.AFFILIATE_HISTORY
                    ) {

                        launchSingleTop = true
                    }
                }
            )
        }

        // LICH SU CHUYEN DOI LINK

        composable(
            CashGoRoutes.AFFILIATE_HISTORY
        ) {

            AffiliateHistoryScreen(

                onBackClick = {

                    navController.popBackStack()
                }
            )
        }

        // DANH SACH DON HANG

        composable(CashGoRoutes.ORDERS) {

            OrdersScreen(

                onHomeClick = {

                    navController.popBackStack(

                        CashGoRoutes.HOME,

                        false
                    )
                },

                onWalletClick = {

                    navController.navigate(
                        CashGoRoutes.WALLET
                    ) {

                        launchSingleTop = true
                    }
                },

                onProfileClick = {

                    navController.navigate(
                        CashGoRoutes.PROFILE
                    ) {

                        launchSingleTop = true
                    }
                },

                // MO CHI TIET DON HANG THEO ID

                onOrderClick = { orderId: String ->

                    if (orderId.isNotBlank()) {

                        navController.navigate(

                            CashGoRoutes.orderDetail(
                                orderId
                            )

                        ) {

                            launchSingleTop = true
                        }

                    } else {

                        Toast.makeText(

                            context,

                            "Không tìm thấy mã đơn hàng",

                            Toast.LENGTH_SHORT

                        ).show()
                    }
                }
            )
        }

        // CHI TIET DON HANG

        composable(

            route = CashGoRoutes.ORDER_DETAIL_ROUTE,

            arguments = listOf(

                navArgument(
                    CashGoRoutes.ORDER_ID
                ) {

                    type = NavType.StringType
                }
            )

        ) { backStackEntry ->

            // NHAN MA DON HANG TU NAVIGATION

            val orderId = backStackEntry
                .arguments
                ?.getString(
                    CashGoRoutes.ORDER_ID
                )
                .orEmpty()

            OrderDetailScreen(

                orderId = orderId,

                onBackClick = {

                    navController.popBackStack()
                },

                onSupportClick = {

                    Toast.makeText(

                        context,

                        "Chức năng hỗ trợ đang được phát triển",

                        Toast.LENGTH_SHORT

                    ).show()
                }
            )
        }

        // VI TIEN

        composable(CashGoRoutes.WALLET) {

            WalletScreen(

                onHomeClick = {

                    navController.popBackStack(

                        CashGoRoutes.HOME,

                        false
                    )
                },

                onOrdersClick = {

                    navController.navigate(
                        CashGoRoutes.ORDERS
                    ) {

                        launchSingleTop = true
                    }
                },

                onProfileClick = {

                    navController.navigate(
                        CashGoRoutes.PROFILE
                    ) {

                        launchSingleTop = true
                    }
                },

                onWithdrawClick = {

                    navController.navigate(
                        CashGoRoutes.WITHDRAW
                    )
                }
            )
        }

        // RUT TIEN

        composable(CashGoRoutes.WITHDRAW) {

            WithdrawScreen()
        }

        // TAI KHOAN

        composable(CashGoRoutes.PROFILE) {

            ProfileScreen(

                onHomeClick = {

                    navController.popBackStack(

                        CashGoRoutes.HOME,

                        false
                    )
                },

                onOrdersClick = {

                    navController.navigate(
                        CashGoRoutes.ORDERS
                    ) {

                        launchSingleTop = true
                    }
                },

                onWalletClick = {

                    navController.navigate(
                        CashGoRoutes.WALLET
                    ) {

                        launchSingleTop = true
                    }
                },

                // DANG XUAT

                onLogout = {

                    navController.navigate(
                        CashGoRoutes.LOGIN
                    ) {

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
