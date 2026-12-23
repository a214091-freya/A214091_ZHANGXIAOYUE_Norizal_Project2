package com.example.a214091_norizal_project2

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// ================================================================
// Project 2：Firebase Firestore（云端数据库）
// 保存“社区共享”的捐款记录：所有用户都能看到，而且实时更新
// 云端结构：donations（集合）→ 每笔捐款是一个文档
// ================================================================

// 1. 数据模型：一笔捐款（每个参数都有默认值，Firestore 才能自动把文档转成对象）
data class Donation(
    val name: String = "",
    val amount: Double = 0.0,
    val message: String = "",
    val timestamp: Long = 0L     // 捐款时间（毫秒），用来排序
)

// 2. Repository：负责跟 Firestore 读写
class FundRepository {

    // lazy：第一次用到时才连接 Firestore
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    // 实时监听：云端一有新捐款，就自动推送最新列表（别的手机捐款，这里也会马上看到）
    fun donationsFlow(): Flow<List<Donation>> = callbackFlow {
        val registration = db.collection(COLLECTION)
            .orderBy("timestamp", Query.Direction.DESCENDING) // 最新的排最前面
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error) // 出错（例如规则不允许）→ 结束这个 Flow
                    return@addSnapshotListener
                }
                val list = snapshot?.documents
                    ?.mapNotNull { it.toObject(Donation::class.java) }
                    ?: emptyList()
                trySend(list)
            }
        // 页面离开、不再需要时，取消监听，避免浪费流量
        awaitClose { registration.remove() }
    }

    // 新增一笔捐款到云端（await = 等云端确认写入成功）
    suspend fun addDonation(donation: Donation) {
        db.collection(COLLECTION).add(donation).await()
    }

    companion object {
        const val COLLECTION = "donations"
    }
}
