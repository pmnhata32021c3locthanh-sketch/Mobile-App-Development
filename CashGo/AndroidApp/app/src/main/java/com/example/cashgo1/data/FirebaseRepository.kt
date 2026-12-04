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

    // 1. Lưu thông tin người dùng
    suspend fun saveUser() {
        val user = auth.currentUser
            ?: error("Bạn chưa đăng nhập")

        val ref = db.collection("users")
            .document(user.uid)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(ref)

            if (!snapshot.exists()) {
                val data = hashMapOf(
                    "uid" to user.uid,
                    "fullName" to (user.displayName ?: ""),
                    "email" to (user.email ?: ""),
                    "createdAt" to FieldValue.serverTimestamp()
                )

                transaction.set(ref, data)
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

    // 6. Lấy số dư ví từ Firestore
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
}
