
package com.example.cashgo1.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

object FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private fun requireUid(): String {
        return auth.currentUser?.uid
            ?: error("Bạn chưa đăng nhập")
    }

    // 1. Lưu thông tin người dùng và tạo ví

    suspend fun saveUser() {

        val user = auth.currentUser
            ?: error("Bạn chưa đăng nhập")

        val userRef = db.collection("users")
            .document(user.uid)

        val walletRef = db.collection("wallets")
            .document(user.uid)

        db.runTransaction { transaction ->

            val userSnapshot = transaction.get(userRef)
            val walletSnapshot = transaction.get(walletRef)

            if (!userSnapshot.exists()) {

                val userData = hashMapOf(
                    "uid" to user.uid,
                    "fullName" to (user.displayName ?: ""),
                    "email" to (user.email ?: ""),
                    "createdAt" to FieldValue.serverTimestamp()
                )

                transaction.set(userRef, userData)
            }

            if (!walletSnapshot.exists()) {

                val walletData = hashMapOf(
                    "balance" to 0L,
                    "pendingCashback" to 0L,
                    "totalCashback" to 0L,
                    "totalWithdrawn" to 0L
                )

                transaction.set(walletRef, walletData)
            }

        }.await()
    }

    // 2. Lấy thông tin người dùng

    suspend fun getUser(): DocumentSnapshot {

        return db.collection("users")
            .document(requireUid())
            .get()
            .await()
    }

    // 3. Cập nhật tên người dùng

    suspend fun updateUserName(fullName: String) {

        require(fullName.isNotBlank()) {
            "Họ tên không được để trống"
        }

        db.collection("users")
            .document(requireUid())
            .update("fullName", fullName.trim())
            .await()
    }

    // 4. Lấy danh sách đơn hàng

    suspend fun getOrders(): List<DocumentSnapshot> {

        return db.collection("orders")
            .whereEqualTo("userId", requireUid())
            .get()
            .await()
            .documents
    }

    // 5. Theo dõi đơn hàng theo thời gian thực

    fun observeOrders(
        onResult: (List<DocumentSnapshot>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {

        return db.collection("orders")
            .whereEqualTo("userId", requireUid())
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(error)
                } else {
                    onResult(snapshot?.documents.orEmpty())
                }
            }
    }

    // 6. Lấy số dư ví

    suspend fun getWallet(): DocumentSnapshot {

        return db.collection("wallets")
            .document(requireUid())
            .get()
            .await()
    }

    // 7. Theo dõi số dư ví theo thời gian thực

    fun observeWallet(
        onResult: (DocumentSnapshot?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {

        return db.collection("wallets")
            .document(requireUid())
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(error)
                } else {
                    onResult(snapshot)
                }
            }
    }

    // 8. Lưu lịch sử chuyển đổi link Affiliate demo

    suspend fun saveAffiliateLink(
        originalLink: String,
        affiliateLink: String,
        platform: String
    ): String {

        require(originalLink.isNotBlank()) {
            "Link sản phẩm không được để trống"
        }

        require(affiliateLink.isNotBlank()) {
            "Link Affiliate không được để trống"
        }

        require(
            platform == "Shopee" || platform == "TikTok"
        ) {
            "Nền tảng không hợp lệ"
        }

        require(
            AffiliateService.detectPlatform(originalLink) == platform
        ) {
            "Link không đúng nền tảng"
        }

        val data = hashMapOf(
            "userId" to requireUid(),
            "originalLink" to originalLink.trim(),
            "affiliateLink" to affiliateLink.trim(),
            "platform" to platform,
            "isDemo" to true,
            "createdAt" to FieldValue.serverTimestamp()
        )

        val document = db.collection("affiliateLinks")
            .add(data)
            .await()

        return document.id
    }

    // 9. Lấy lịch sử chuyển đổi link

    suspend fun getAffiliateLinks(): List<DocumentSnapshot> {

        return db.collection("affiliateLinks")
            .whereEqualTo("userId", requireUid())
            .get()
            .await()
            .documents
            .sortedByDescending {
                it.getTimestamp("createdAt")
                    ?.toDate()?.time ?: 0L
            }
    }

    // 10. Tạo đơn hàng mô phỏng

    suspend fun createDemoOrder(
        productName: String,
        productLink: String,
        platform: String,
        price: Long
    ): String {

        val uid = requireUid()

        require(productName.isNotBlank()) {
            "Tên sản phẩm không được để trống"
        }

        require(price in 1000L..100000000L) {
            "Giá sản phẩm demo không hợp lệ"
        }

        require(
            platform == "Shopee" || platform == "TikTok"
        ) {
            "Nền tảng không hợp lệ"
        }

        require(
            AffiliateService.detectPlatform(productLink) == platform
        ) {
            "Link sản phẩm không hợp lệ"
        }

        // Tỷ lệ hoàn tiền mô phỏng: 5%

        val cashback = price * 5L / 100L

        val orderRef = db.collection("demoOrders")
            .document()

        val walletRef = db.collection("demoWallets")
            .document(uid)

        db.runTransaction { transaction ->

            val wallet = transaction.get(walletRef)

            val orderData = hashMapOf(
                "userId" to uid,
                "productName" to productName.trim(),
                "productLink" to productLink.trim(),
                "platform" to platform,
                "price" to price,
                "cashbackRate" to 5L,
                "cashback" to cashback,
                "status" to "pending",
                "isDemo" to true,
                "createdAt" to FieldValue.serverTimestamp()
            )

            transaction.set(orderRef, orderData)

            if (!wallet.exists()) {

                val walletData = hashMapOf(
                    "userId" to uid,
                    "isDemo" to true,
                    "balance" to 0L,
                    "pendingCashback" to cashback,
                    "totalCashback" to 0L,
                    "totalWithdrawn" to 0L
                )

                transaction.set(walletRef, walletData)

            } else {

                transaction.update(
                    walletRef,
                    "pendingCashback",
                    FieldValue.increment(cashback)
                )
            }

        }.await()

        return orderRef.id
    }

    // 11. Lấy danh sách đơn hàng mô phỏng

    suspend fun getDemoOrders(): List<DocumentSnapshot> {

        return db.collection("demoOrders")
            .whereEqualTo("userId", requireUid())
            .get()
            .await()
            .documents
            .sortedByDescending {
                it.getTimestamp("createdAt")
                    ?.toDate()?.time ?: 0L
            }
    }

    // 12. Theo dõi đơn hàng mô phỏng

    fun observeDemoOrders(
        onResult: (List<DocumentSnapshot>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {

        return db.collection("demoOrders")
            .whereEqualTo("userId", requireUid())
            .addSnapshotListener { snapshot, error ->

                if (error != null) {

                    onError(error)

                } else {

                    val orders = snapshot?.documents
                        .orEmpty()
                        .sortedByDescending {
                            it.getTimestamp("createdAt")
                                ?.toDate()?.time ?: 0L
                        }

                    onResult(orders)
                }
            }
    }

    // 13. Xác nhận hoàn tiền mô phỏng

    suspend fun approveDemoOrder(orderId: String) {

        val uid = requireUid()

        val orderRef = db.collection("demoOrders")
            .document(orderId)

        val walletRef = db.collection("demoWallets")
            .document(uid)

        db.runTransaction { transaction ->

            val order = transaction.get(orderRef)
            val wallet = transaction.get(walletRef)

            require(order.exists()) {
                "Đơn hàng không tồn tại"
            }

            require(order.getString("userId") == uid) {
                "Bạn không có quyền xử lý đơn hàng này"
            }

            require(order.getBoolean("isDemo") == true) {
                "Chỉ được xử lý đơn hàng mô phỏng"
            }

            require(order.getString("status") == "pending") {
                "Đơn hàng đã được xử lý"
            }

            require(wallet.exists()) {
                "Ví demo không tồn tại"
            }

            val cashback = order.getLong("cashback")
                ?: error("Tiền hoàn không hợp lệ")

            val pending = wallet.getLong("pendingCashback")
                ?: 0L

            require(cashback > 0L && pending >= cashback) {
                "Số tiền chờ duyệt không hợp lệ"
            }

            transaction.update(
                orderRef,
                mapOf(
                    "status" to "approved",
                    "approvedAt" to FieldValue.serverTimestamp()
                )
            )

            transaction.update(
                walletRef,
                mapOf(
                    "balance" to FieldValue.increment(cashback),

                    "pendingCashback" to
                            FieldValue.increment(-cashback),

                    "totalCashback" to
                            FieldValue.increment(cashback)
                )
            )

        }.await()
    }

    // 14. Lấy thông tin ví mô phỏng

    suspend fun getDemoWallet(): DocumentSnapshot {

        return db.collection("demoWallets")
            .document(requireUid())
            .get()
            .await()
    }

    // 15. Theo dõi ví mô phỏng theo thời gian thực

    fun observeDemoWallet(
        onResult: (DocumentSnapshot?) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {

        return db.collection("demoWallets")
            .document(requireUid())
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(error)
                } else {
                    onResult(snapshot)
                }
            }
    }

    // 16. Rút tiền mô phỏng

    suspend fun withdrawDemoMoney(amount: Long): String {

        val uid = requireUid()

        require(amount >= 1000L) {
            "Số tiền rút demo tối thiểu là 1.000đ"
        }

        val walletRef = db.collection("demoWallets")
            .document(uid)

        val withdrawalRef = db.collection("demoWithdrawals")
            .document()

        db.runTransaction { transaction ->

            val wallet = transaction.get(walletRef)

            require(wallet.exists()) {
                "Ví demo chưa được tạo"
            }

            val balance = wallet.getLong("balance") ?: 0L

            require(balance >= amount) {
                "Số dư ví demo không đủ"
            }

            transaction.update(
                walletRef,
                mapOf(
                    "balance" to FieldValue.increment(-amount),

                    "totalWithdrawn" to
                            FieldValue.increment(amount)
                )
            )

            val withdrawalData = hashMapOf(
                "userId" to uid,
                "amount" to amount,
                "status" to "completed",
                "isDemo" to true,
                "method" to "simulation",
                "createdAt" to FieldValue.serverTimestamp()
            )

            transaction.set(
                withdrawalRef,
                withdrawalData
            )

        }.await()

        return withdrawalRef.id
    }

    // 17. Lấy lịch sử rút tiền mô phỏng

    suspend fun getDemoWithdrawals(): List<DocumentSnapshot> {

        return db.collection("demoWithdrawals")
            .whereEqualTo("userId", requireUid())
            .get()
            .await()
            .documents
            .sortedByDescending {
                it.getTimestamp("createdAt")
                    ?.toDate()?.time ?: 0L
            }
    }
}
