package com.example.a214091_norizal_project2

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// ================================================================
// Project 2：Web API（Retrofit）
// 从免费的 Frankfurter API 拿实时汇率，不需要 API key
// 例子：https://api.frankfurter.dev/v1/latest?base=MYR&symbols=USD,SGD
// 返回：{"amount":1.0,"base":"MYR","date":"2026-12-11","rates":{"SGD":0.3106,"USD":0.23964}}
// ================================================================

// 1. 数据模型：和 API 返回的 JSON 一一对应（Gson 会自动把 JSON 填进来）
data class RatesResponse(
    val amount: Double,
    val base: String,               // 基础货币，这里是 MYR
    val date: String,               // 汇率日期
    val rates: Map<String, Double>  // 例如 "USD" to 0.2396 → 1 MYR = 0.2396 USD
)

// 2. API 接口：告诉 Retrofit 要请求哪个网址、带什么参数
interface FrankfurterApi {
    @GET("v1/latest")
    suspend fun getLatestRates(
        @Query("base") base: String,      // → ?base=MYR
        @Query("symbols") symbols: String // → &symbols=USD,SGD,...
    ): RatesResponse
}

// 3. Retrofit 实例：整个 App 只建一个（object = 单例）
object RetrofitClient {
    private const val BASE_URL = "https://api.frankfurter.dev/"

    val api: FrankfurterApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON → Kotlin 对象
            .build()
            .create(FrankfurterApi::class.java)
    }
}

// 4. Repository：ViewModel 只跟它打交道，不用管网络细节
class CurrencyRepository(
    private val api: FrankfurterApi = RetrofitClient.api
) {
    // 要显示的货币（代码 → 名字）
    val currencies = linkedMapOf(
        "USD" to "US Dollar",
        "SGD" to "Singapore Dollar",
        "CNY" to "Chinese Yuan",
        "EUR" to "Euro",
        "GBP" to "British Pound",
        "JPY" to "Japanese Yen",
        "THB" to "Thai Baht",
        "IDR" to "Indonesian Rupiah"
    )

    suspend fun getLatestRates(): RatesResponse {
        return api.getLatestRates(
            base = "MYR",
            symbols = currencies.keys.joinToString(",")
        )
    }
}
