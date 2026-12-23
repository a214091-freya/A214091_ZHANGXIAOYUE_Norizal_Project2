package com.example.a214091_norizal_project2

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val INITIAL_BALANCE = 143.26

// Project 2：汇率页的三种状态（加载中 / 成功 / 失败）
sealed interface RatesUiState {
    object Loading : RatesUiState
    data class Success(val date: String, val rates: Map<String, Double>) : RatesUiState
    data class Error(val message: String) : RatesUiState
}

// ===== ViewModel：连接三个数据来源（Room / Web API / Firestore）与 UI =====
class DaunPayViewModel(
    private val repository: TransactionRepository,          // Room：我的交易
    private val currencyRepository: CurrencyRepository,     // Web API：实时汇率
    private val fundRepository: FundRepository              // Firestore：社区捐款
) : ViewModel() {

    // ================= Room：交易记录 & 余额 =================

    // 所有交易记录（来自 Room，最新记录排在最前面）
    val transactions: StateFlow<List<TopUpTransaction>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 当前余额：初始余额 + 所有交易的带符号金额（充值 +，付款/捐款 -）
    val balance: StateFlow<Double> = transactions
        .map { list -> INITIAL_BALANCE + list.sumOf { it.signedAmount } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = INITIAL_BALANCE
        )

    // 最近一笔交易（Receipt 页显示）
    var lastTransaction by mutableStateOf<TopUpTransaction?>(null)
        private set

    // 用户在 History 页点击的那一笔交易（Detail 页显示）
    var selectedTransaction by mutableStateOf<TopUpTransaction?>(null)
        private set

    // 共用：把一笔交易写进 Room，并记为“最近一笔”
    private fun saveTransaction(amount: Double, method: String, type: String) {
        // 先清空上一笔，避免 Receipt 页在插入完成前短暂显示旧交易
        lastTransaction = null

        viewModelScope.launch {
            val formattedTime = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                .format(Date())

            val newTx = TopUpTransaction(
                amount = amount,
                method = method,
                time = formattedTime,
                type = type
            )

            val insertedId = repository.insert(newTx).toInt()
            lastTransaction = newTx.copy(id = insertedId)
        }
    }

    // 充值
    fun topUp(amount: Double, method: String) {
        saveTransaction(amount, method, TxType.TOPUP)
    }

    // Project 2：扫码付款。余额不够就返回 false，不扣钱
    fun pay(amount: Double, merchant: String): Boolean {
        if (amount > balance.value) return false
        saveTransaction(amount, merchant, TxType.PAYMENT)
        return true
    }

    // 选中某笔交易查看详情
    fun selectTransaction(transaction: TopUpTransaction) {
        selectedTransaction = transaction
    }

    // ================= Web API：实时汇率 =================

    // 要显示的货币（代码 → 名字），给 UI 用
    val currencyNames: Map<String, String> = currencyRepository.currencies

    var ratesState by mutableStateOf<RatesUiState>(RatesUiState.Loading)
        private set

    // 打开 Global 页 / 按刷新时调用
    fun loadRates() {
        viewModelScope.launch {
            ratesState = RatesUiState.Loading
            ratesState = try {
                val response = currencyRepository.getLatestRates()
                RatesUiState.Success(date = response.date, rates = response.rates)
            } catch (e: Exception) {
                // 没网、网址错、服务器出错……都会来到这里，App 不会崩
                RatesUiState.Error("Unable to load rates. Check your internet connection.")
            }
        }
    }

    // ================= Firestore：社区捐款 =================

    // 读取云端错误（例如 Firestore 规则不允许）
    var fundError by mutableStateOf<String?>(null)
        private set

    // 社区所有人的捐款（实时）
    val donations: StateFlow<List<Donation>> = fundRepository.donationsFlow()
        .catch { e ->
            fundError = "Cannot load community fund: ${e.message}"
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // 正在上传捐款（按钮显示“Sending…”并禁用，避免按两次）
    var isDonating by mutableStateOf(false)
        private set

    // 捐款结果提示（成功 / 失败）
    var donationMessage by mutableStateOf<String?>(null)
        private set

    // Project 2：捐款 = 先写云端（社区看得到），成功后再写 Room 扣自己的钱
    fun donate(amount: Double, name: String, message: String) {
        if (amount > balance.value) {
            donationMessage = "Insufficient balance."
            return
        }
        isDonating = true
        donationMessage = null

        viewModelScope.launch {
            try {
                val donation = Donation(
                    name = name.ifBlank { "Anonymous" },
                    amount = amount,
                    message = message,
                    timestamp = System.currentTimeMillis()
                )
                fundRepository.addDonation(donation)                 // ① 云端 Firestore
                saveTransaction(amount, "Community Fund", TxType.DONATION) // ② 本地 Room
                donationMessage = "Thank you! RM %.2f donated.".format(amount)
            } catch (e: Exception) {
                donationMessage = "Donation failed: ${e.message}"
            } finally {
                isDonating = false
            }
        }
    }

    fun clearDonationMessage() {
        donationMessage = null
    }
}

// ===== Factory：用于创建带参数的 DaunPayViewModel =====
class DaunPayViewModelFactory(
    private val repository: TransactionRepository,
    private val currencyRepository: CurrencyRepository,
    private val fundRepository: FundRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DaunPayViewModel::class.java)) {
            return DaunPayViewModel(repository, currencyRepository, fundRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
