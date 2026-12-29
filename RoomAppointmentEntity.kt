package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "room_appointments")
data class RoomAppointmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val roomId: Long,
    val roomTitle: String,
    val roomLocality: String,
    val roomRent: Int,
    val ownerName: String,
    val ownerPhone: String,
    val ownerProperty: String,
    val ownerAddress: String,
    val tenantName: String,
    val tenantPhone: String,
    val tenantOccupation: String,
    val tenantAddress: String,
    val tenantIdType: String,
    val tenantMaskedDoc: String = "",
    val ownerIdType: String = "",
    val ownerMaskedDoc: String = "",
    val tenantPhotoPath: String? = null,
    val status: String = "Confirmed",
    val createdAt: Long = System.currentTimeMillis()
)
