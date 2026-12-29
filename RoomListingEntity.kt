package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.R

@Entity(tableName = "room_listings")
data class RoomListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val state: String,
    val city: String,
    val locality: String,
    val landmark: String,
    val rentPerMonth: Int,
    val deposit: Int,
    val roomType: String, // "1RK", "1BHK", "PG/Hostel", "Family Flat"
    val tenantPref: String, // "Any", "Students", "Working Pros", "Family"
    val tagsCsv: String,
    val mitraNote: String,
    val ownerName: String,
    val ownerPhone: String,
    val imageKey: String, // "studio", "shared", "balcony", "loft"
    val photoPathsCsv: String = "", // Local paths of owner-uploaded real room photos
    val videoPath: String? = null, // Local path of optional 10-20s owner room video
    val latitude: Double = 22.7533,
    val longitude: Double = 75.8937,
    val isSampleAnchored: Boolean = false,
    val isVerified: Boolean = true,
    val noBrokerage: Boolean = true,
    val availableFrom: String = "Available Now",
    val isSaved: Boolean = false,
    val isOwnerCreated: Boolean = false,
    val moderationStatus: String = "approved", // "approved", "flagged", "blocked"
    val aiVerificationNote: String = "Verified Authentic",
    val aiRiskScore: Int = 8,
    val isBooked: Boolean = false,
    val bookedByPhone: String? = null,
    val ownerIdType: String = "",
    val ownerMaskedDoc: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val tags: List<String>
        get() = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val uploadedPhotoPaths: List<String>
        get() = photoPathsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    @DrawableRes
    fun resolveDrawableRes(): Int = when (imageKey) {
        "shared" -> R.drawable.img_room_shared
        "balcony" -> R.drawable.img_room_balcony
        "loft" -> R.drawable.img_room_loft
        else -> R.drawable.img_room_studio
    }
}

object RoomFilterOptions {
    val indianStates: List<String> = listOf(
        "All States",
        "Andaman & Nicobar Islands",
        "Andhra Pradesh",
        "Arunachal Pradesh",
        "Assam",
        "Bihar",
        "Chandigarh",
        "Chhattisgarh",
        "Dadra & Nagar Haveli and Daman & Diu",
        "Delhi",
        "Goa",
        "Gujarat",
        "Haryana",
        "Himachal Pradesh",
        "Jammu & Kashmir",
        "Jharkhand",
        "Karnataka",
        "Kerala",
        "Ladakh",
        "Lakshadweep",
        "Madhya Pradesh",
        "Maharashtra",
        "Manipur",
        "Meghalaya",
        "Mizoram",
        "Nagaland",
        "Odisha",
        "Puducherry",
        "Punjab",
        "Rajasthan",
        "Sikkim",
        "Tamil Nadu",
        "Telangana",
        "Tripura",
        "Uttar Pradesh",
        "Uttarakhand",
        "West Bengal"
    )

    val postableStates: List<String> = indianStates.drop(1)

    val roomTypes: List<String> = listOf(
        "All",
        "1RK",
        "1BHK",
        "PG/Hostel",
        "Family Flat"
    )

    val postableRoomTypes: List<String> = roomTypes.drop(1)

    val presetFacilities: List<String> = listOf(
        "WiFi",
        "RO Water",
        "Attached Washroom",
        "24x7 Power",
        "AC",
        "Balcony",
        "Parking",
        "Meals Included"
    )

    val photoTemplates = listOf(
        "studio" to "Bright Room",
        "shared" to "PG / Shared",
        "balcony" to "Balcony Flat",
        "loft" to "Modern 1BHK"
    )
}

fun formatRupees(amount: Int): String {
    val str = amount.toString()
    if (str.length <= 3) return "₹$str"
    val lastThree = str.takeLast(3)
    val rest = str.dropLast(3)
    val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
    return "₹$grouped,$lastThree"
}
