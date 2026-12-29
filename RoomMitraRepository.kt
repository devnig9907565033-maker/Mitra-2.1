package com.example.data.repository

import com.example.data.local.RoomMessageCount
import com.example.data.local.RoomMitraDao
import com.example.data.local.SeedListings
import com.example.data.model.AppUserEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DynamicFeatureEntity
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.RoomAppointmentEntity
import com.example.data.model.RoomListingEntity
import com.example.data.model.SecurityAlertEntity
import com.example.data.model.SupportTicketEntity
import kotlinx.coroutines.flow.Flow

class RoomMitraRepository(private val dao: RoomMitraDao) {
    val allListings: Flow<List<RoomListingEntity>> = dao.observeAllListings()
    val userMessageCounts: Flow<List<RoomMessageCount>> = dao.observeUserMessageCounts()
    val allChatRoomCounts: Flow<List<RoomMessageCount>> = dao.observeAllChatRoomCounts()
    val dynamicFeatures: Flow<List<DynamicFeatureEntity>> = dao.observeDynamicFeatures()
    val supportTickets: Flow<List<SupportTicketEntity>> = dao.observeSupportTickets()
    val appointments: Flow<List<RoomAppointmentEntity>> = dao.observeAppointments()
    val paymentTransactions: Flow<List<PaymentTransactionEntity>> = dao.observePaymentTransactions()
    val securityAlerts: Flow<List<SecurityAlertEntity>> = dao.observeSecurityAlerts()
    val appUsers: Flow<List<AppUserEntity>> = dao.observeAppUsers()

    suspend fun seedIfEmpty() {
        // Fresh app policy: purge any legacy sample/fake listings and orphaned chats
        dao.deleteSampleRooms()
        dao.deleteOrphanedChatMessages()
        if (dao.getFeatureCount() == 0) {
            dao.insertFeatures(SeedListings.initialFeatures())
        } else if (dao.countModuleByTitle("Room Posting") == 0) {
            dao.insertFeature(
                DynamicFeatureEntity(
                    titleEn = "Room Posting",
                    titleHi = "रूम पोस्टिंग",
                    description = "Allow Room Owners to list and publish new rooms.",
                    category = "module",
                    isEnabled = true,
                    isBuiltIn = true
                )
            )
        }
    }

    suspend fun toggleSaved(roomId: Long, newSavedState: Boolean) {
        dao.updateSavedState(roomId, newSavedState)
    }

    suspend fun addListing(listing: RoomListingEntity): Long {
        val insertedId = dao.insertListing(listing)
        dao.insertMessage(
            ChatMessageEntity(
                roomId = insertedId,
                isFromOwner = true,
                senderName = listing.ownerName,
                text = "Namaste! Thanks for checking out ${listing.title}. ${listing.mitraNote}"
            )
        )
        return insertedId
    }

    suspend fun updateModerationStatus(roomId: Long, status: String) {
        dao.updateModerationStatus(roomId, status)
    }

    suspend fun updateBookingState(roomId: Long, isBooked: Boolean, bookedByPhone: String?) {
        dao.updateBookingState(roomId, isBooked, bookedByPhone)
    }

    suspend fun deleteListing(roomId: Long) {
        dao.deleteMessagesForRoom(roomId)
        dao.deleteListingById(roomId)
    }

    fun observeMessages(roomId: Long): Flow<List<ChatMessageEntity>> =
        dao.observeMessagesForRoom(roomId)

    suspend fun ensureWelcomeMessage(room: RoomListingEntity) {
        if (dao.getMessageCountForRoom(room.id) == 0) {
            dao.insertMessage(
                ChatMessageEntity(
                    roomId = room.id,
                    isFromOwner = true,
                    senderName = room.ownerName,
                    text = "Namaste! I'm ${room.ownerName}. ${room.mitraNote}"
                )
            )
        }
    }

    suspend fun sendUserMessage(roomId: Long, text: String) {
        dao.insertMessage(
            ChatMessageEntity(
                roomId = roomId,
                isFromOwner = false,
                senderName = "You",
                text = text.trim()
            )
        )
    }

    suspend fun deleteMessagesForRoom(roomId: Long) {
        dao.deleteMessagesForRoom(roomId)
    }

    suspend fun deleteAllChatMessages() {
        dao.deleteAllChatMessages()
    }

    // Dynamic Features & Membership Plans
    suspend fun addFeature(feature: DynamicFeatureEntity): Long =
        dao.insertFeature(feature)

    suspend fun toggleFeature(id: Long, enabled: Boolean) {
        dao.updateFeatureEnabled(id, enabled)
    }

    suspend fun deleteFeature(id: Long) {
        dao.deleteFeatureById(id)
    }

    // Support Tickets & Fraud Reports
    suspend fun submitSupportTicket(ticket: SupportTicketEntity): Long =
        dao.insertSupportTicket(ticket)

    suspend fun replyToTicket(id: Long, reply: String, status: String = "Resolved") {
        dao.replyToTicket(id, reply.trim(), status)
    }

    // Appointments (Two-way detail exchange)
    suspend fun bookAppointment(appointment: RoomAppointmentEntity): Long =
        dao.insertAppointment(appointment)

    suspend fun updateAppointmentStatus(id: Long, status: String) {
        dao.updateAppointmentStatus(id, status)
    }

    suspend fun deleteAppointment(id: Long) {
        dao.deleteAppointmentById(id)
    }

    // Admin Daily Payment Wallet
    suspend fun recordPaymentTransaction(transaction: PaymentTransactionEntity): Long =
        dao.insertPaymentTransaction(transaction)

    suspend fun getPaymentTransactionById(id: Long): PaymentTransactionEntity? =
        dao.getPaymentTransactionById(id)

    suspend fun findActivePaymentByUtr(utr: String): PaymentTransactionEntity? =
        dao.findActivePaymentByUtr(utr)

    suspend fun updatePaymentApprovalStatus(id: Long, status: String) =
        dao.updatePaymentApprovalStatus(id, status)

    suspend fun updatePaymentDecision(id: Long, status: String, rejectionReason: String?) =
        dao.updatePaymentDecision(id, status, rejectionReason)

    // Self-Protected Append-Only Security Alerts
    suspend fun logSecurityAlert(alert: SecurityAlertEntity): Long =
        dao.insertSecurityAlert(alert)

    // Real App Users / Role Analytics
    suspend fun recordUserActivity(
        phoneKey: String,
        roleHint: String? = null,
        displayName: String = "",
        isLoginEvent: Boolean = false
    ) {
        if (phoneKey.length != 10) return
        val now = System.currentTimeMillis()
        val existing = dao.getAppUser(phoneKey)
        val mergedRole = when {
            existing == null -> roleHint ?: "USER"
            roleHint == null || roleHint == "USER" -> existing.role
            existing.role == "USER" -> roleHint
            existing.role == "BOTH" || existing.role == roleHint -> existing.role
            else -> "BOTH"
        }
        val mergedName = displayName.trim().ifBlank { existing?.displayName.orEmpty() }
        dao.upsertAppUser(
            AppUserEntity(
                phoneKey = phoneKey,
                role = mergedRole,
                displayName = mergedName,
                firstSeenAt = existing?.firstSeenAt ?: now,
                lastActiveAt = now,
                loginCount = if (isLoginEvent) (existing?.loginCount ?: 0) + 1 else (existing?.loginCount ?: 1),
                isCurrentlyActive = true
            )
        )
    }

    suspend fun markUserLoggedOut(phoneKey: String) {
        if (phoneKey.length != 10) return
        dao.markUserInactive(phoneKey, System.currentTimeMillis())
    }
}
