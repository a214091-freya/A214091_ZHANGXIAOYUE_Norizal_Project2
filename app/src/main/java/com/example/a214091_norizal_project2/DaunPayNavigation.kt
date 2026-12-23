package com.example.a214091_norizal_project2

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// ===== Routes：每个页面的名字（Project 2：5 个 → 8 个）=====
enum class DaunPayScreen {
    Home,
    TopUp,
    Receipt,
    History,
    Detail,
    ScanPay,       // Project 2：⑥ 扫码付款（传感器：相机）
    Global,        // Project 2：⑦ 实时汇率（Web API）
    CommunityFund  // Project 2：⑧ 社区基金（Firebase Firestore）
}

// ===== 整个 App 的导航 =====
@Composable
fun DaunPayApp(
    repository: TransactionRepository,
    currencyRepository: CurrencyRepository,
    fundRepository: FundRepository,
    modifier: Modifier = Modifier,
    viewModel: DaunPayViewModel = viewModel(
        factory = DaunPayViewModelFactory(repository, currencyRepository, fundRepository)
    ),
    navController: NavHostController = rememberNavController()
) {
    val balance by viewModel.balance.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    NavHost(
        navController = navController,
        startDestination = DaunPayScreen.Home.name,
        modifier = modifier
    ) {
        // 页面 ①：Home
        composable(route = DaunPayScreen.Home.name) {
            DaunPayHome(
                balance = balance,
                onTopUpClick = { navController.navigate(DaunPayScreen.TopUp.name) },
                onQuickTopUp = { amount -> viewModel.topUp(amount, "Quick Top Up") },
                onHistoryClick = { navController.navigate(DaunPayScreen.History.name) },
                onScanClick = { navController.navigate(DaunPayScreen.ScanPay.name) },
                onGlobalClick = { navController.navigate(DaunPayScreen.Global.name) },
                onFundClick = { navController.navigate(DaunPayScreen.CommunityFund.name) }
            )
        }

        // 页面 ②：Top Up
        composable(route = DaunPayScreen.TopUp.name) {
            TopUpScreen(
                balance = balance,
                onConfirm = { amount, method ->
                    viewModel.topUp(amount, method)
                    navController.navigate(DaunPayScreen.Receipt.name)
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 页面 ③：Receipt（充值和付款共用）
        composable(route = DaunPayScreen.Receipt.name) {
            ReceiptScreen(
                transaction = viewModel.lastTransaction,
                balance = balance,
                onDone = {
                    navController.popBackStack(DaunPayScreen.Home.name, inclusive = false)
                }
            )
        }

        // 页面 ④：History（交易记录列表）
        composable(route = DaunPayScreen.History.name) {
            HistoryScreen(
                transactions = transactions,
                onItemClick = { transaction ->
                    viewModel.selectTransaction(transaction)
                    navController.navigate(DaunPayScreen.Detail.name)
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 页面 ⑤：Detail（单笔交易详情）
        composable(route = DaunPayScreen.Detail.name) {
            DetailScreen(
                transaction = viewModel.selectedTransaction,
                onBack = { navController.popBackStack() }
            )
        }

        // 页面 ⑥：Scan & Pay（相机扫码 → 输入金额 → 付款）
        composable(route = DaunPayScreen.ScanPay.name) {
            ScanPayScreen(
                balance = balance,
                onPay = { amount, merchant ->
                    val success = viewModel.pay(amount, merchant)
                    if (success) {
                        // 付款成功：跳到收据页，并把扫码页从返回栈拿掉
                        navController.navigate(DaunPayScreen.Receipt.name) {
                            popUpTo(DaunPayScreen.Home.name)
                        }
                    }
                    success // 告诉扫码页：成功了没有（失败会显示“余额不足”）
                },
                onBack = { navController.popBackStack() }
            )
        }

        // 页面 ⑦：Global（实时汇率）
        composable(route = DaunPayScreen.Global.name) {
            // 一进入页面就去 API 拿最新汇率
            LaunchedEffect(Unit) { viewModel.loadRates() }
            GlobalScreen(
                ratesState = viewModel.ratesState,
                currencyNames = viewModel.currencyNames,
                balance = balance,
                onRefresh = { viewModel.loadRates() },
                onBack = { navController.popBackStack() }
            )
        }

        // 页面 ⑧：Community Fund（社区基金）
        composable(route = DaunPayScreen.CommunityFund.name) {
            // 只有在这个页面才监听 Firestore（离开 5 秒后自动停止）
            val donations by viewModel.donations.collectAsState()
            CommunityFundScreen(
                donations = donations,
                balance = balance,
                isDonating = viewModel.isDonating,
                donationMessage = viewModel.donationMessage,
                fundError = viewModel.fundError,
                onDonate = { amount, name, message -> viewModel.donate(amount, name, message) },
                onBack = {
                    viewModel.clearDonationMessage()
                    navController.popBackStack()
                }
            )
        }
    }
}
