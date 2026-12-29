package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.AppUserEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DynamicFeatureEntity
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.RoomAppointmentEntity
import com.example.data.model.RoomListingEntity
import com.example.data.model.SecurityAlertEntity
import com.example.data.model.SupportTicketEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RoomMitraDao {
    // Listings
    @Query("SELECT * FROM room_listings ORDER BY isOwnerCreated DESC, createdAt DESC")
    fun observeAllListings(): Flow<List<RoomListingEntity>>

    @Query("SELECT COUNT(*) FROM room_listings")
    suspend fun getListingCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: RoomListingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListings(listings: List<RoomListingEntity>)

    @Query("UPDATE room_listings SET isSaved = :saved WHERE id = :id")
    suspend fun updateSavedState(id: Long, saved: Boolean)

    @Query("UPDATE room_listings SET moderationStatus = :status WHERE id = :id")
    suspend fun updateModerationStatus(id: Long, status: String)

    @Query("UPDATE room_listings SET isBooked = :isBooked, bookedByPhone = :bookedByPhone WHERE id = :id")
    suspend fun updateBookingState(id: Long, isBooked: Boolean, bookedByPhone: String?)

    @Query("DELETE FROM room_listings WHERE id = :id")
    suspend fun deleteListingById(id: Long)

    @Query("DELETE FROM room_listings WHERE isOwnerCreated = 0 OR isSampleAnchored = 1")
    suspend fun deleteSampleRooms()

    // Chat messages
    @Query("SELECT * FROM chat_messages WHERE roomId = :roomId ORDER BY timestamp ASC")
    fun observeMessagesForRoom(roomId: Long): Flow<List<ChatMessageEntity>>

    @Query("SELECT roomId, COUNT(*) as count FROM chat_messages WHERE isFromOwner = 0 GROUP BY roomId")
    fun observeUserMessageCounts(): Flow<List<RoomMessageCount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("SELECT roomId, COUNT(*) as count FROM chat_messages GROUP BY roomId")
    fun observeAllChatRoomCounts(): Flow<List<RoomMessageCount>>

    @Query("SELECT COUNT(*) FROM chat_messages WHERE roomId = :roomId")
    suspend fun getMessageCountForRoom(roomId: Long): Int

    @Query("DELETE FROM chat_messages WHERE roomId = :roomId")
    suspend fun deleteMessagesForRoom(roomId: Long)

    @Query("DELETE FROM chat_messages")
    suspend fun deleteAllChatMessages()

    @Query("DELETE FROM chat_messages WHERE roomId NOT IN (SELECT id FROM room_listings)")
    suspend fun deleteOrphanedChatMessages()

    // Dynamic Features & Membership Plans (Admin Feature Manager)
    @Query("SELECT * FROM dynamic_features ORDER BY category ASC, id ASC")
    fun observeDynamicFeatures(): Flow<List<DynamicFeatureEntity>>

    @Query("SELECT COUNT(*) FROM dynamic_features")
    suspend fun getFeatureCount(): Int

    @Query("SELECT COUNT(*) FROM dynamic_features WHERE category = 'module' AND LOWER(titleEn) = LOWER(:titleEn)")
    suspend fun countModuleByTitle(titleEn: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeature(feature: DynamicFeatureEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeatures(features: List<DynamicFeatureEntity>)

    @Query("UPDATE dynamic_features SET isEnabled = :enabled WHERE id = :id")
    suspend fun updateFeatureEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM dynamic_features WHERE id = :id")
    suspend fun deleteFeatureById(id: Long)

    // Support Tickets & Fraud Reports
    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun observeSupportTickets(): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportTicket(ticket: SupportTicketEntity): Long

    @Query("UPDATE support_tickets SET adminReply = :reply, status = :status WHERE id = :id")
    suspend fun replyToTicket(id: Long, reply: String, status: String)

    // Appointments (Two-way Owner & Kirayedar detail exchange after ₹10 tenant payment)
    @Query("SELECT * FROM room_appointments ORDER BY createdAt DESC")
    fun observeAppointments(): Flow<List<RoomAppointmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: RoomAppointmentEntity): Long

    @Query("UPDATE room_appointments SET status = :status WHERE id = :id")
    suspend fun updateAppointmentStatus(id: Long, status: String)

    @Query("DELETE FROM room_appointments WHERE id = :id")
    suspend fun deleteAppointmentById(id: Long)

    // Admin Daily Payment Wallet Transactions
    @Query("SELECT * FROM payment_transactions ORDER BY createdAt DESC")
    fun observePaymentTransactions(): Flow<List<PaymentTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentTransaction(transaction: PaymentTransactionEntity): Long

    @Query("SELECT * FROM payment_transactions WHERE id = :id LIMIT 1")
    suspend fun getPaymentTransactionById(id: Long): PaymentTransactionEntity?

    @Query("SELECT * FROM payment_transactions WHERE utrRef = :utr AND approvalStatus IN ('PENDING_APPROVAL', 'PENDING', 'APPROVED') LIMIT 1")
    suspend fun findActivePaymentByUtr(utr: String): PaymentTransactionEntity?

    @Query("UPDATE payment_transactions SET approvalStatus = :status WHERE id = :id")
    suspend fun updatePaymentApprovalStatus(id: Long, status: String)

    @Query("UPDATE payment_transactions SET approvalStatus = :status, rejectionReason = :rejectionReason WHERE id = :id")
    suspend fun updatePaymentDecision(id: Long, status: String, rejectionReason: String?)

    // Self-Protected Append-Only Security Alerts (READ-ONLY: intentionally NO delete/update queries)
    @Query("SELECT * FROM security_alerts ORDER BY createdAt DESC LIMIT 100")
    fun observeSecurityAlerts(): Flow<List<SecurityAlertEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSecurityAlert(alert: SecurityAlertEntity): Long

    // Real App Users / Role Analytics (Admin Overview)
    @Query("SELECT * FROM app_users ORDER BY lastActiveAt DESC")
    fun observeAppUsers(): Flow<List<AppUserEntity>>

    @Query("SELECT * FROM app_users WHERE phoneKey = :phoneKey LIMIT 1")
    suspend fun getAppUser(phoneKey: String): AppUserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppUser(user: AppUserEntity)

    @Query("UPDATE app_users SET isCurrentlyActive = 0, lastActiveAt = :now WHERE phoneKey = :phoneKey")
    suspend fun markUserInactive(phoneKey: String, now: Long)
}

data class RoomMessageCount(
    val roomId: Long,
    val count: Int
)
