package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AppUserEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DynamicFeatureEntity
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.RoomAppointmentEntity
import com.example.data.model.RoomListingEntity
import com.example.data.model.SecurityAlertEntity
import com.example.data.model.SupportTicketEntity

@Database(
    entities = [
        RoomListingEntity::class,
        ChatMessageEntity::class,
        DynamicFeatureEntity::class,
        SupportTicketEntity::class,
        RoomAppointmentEntity::class,
        PaymentTransactionEntity::class,
        SecurityAlertEntity::class,
        AppUserEntity::class
    ],
    version = 11,
    exportSchema = false
)
abstract class RoomMitraDatabase : RoomDatabase() {
    abstract fun roomMitraDao(): RoomMitraDao

    companion object {
        @Volatile
        private var INSTANCE: RoomMitraDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE room_listings ADD COLUMN videoPath TEXT")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `room_appointments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `roomId` INTEGER NOT NULL,
                        `roomTitle` TEXT NOT NULL,
                        `roomLocality` TEXT NOT NULL,
                        `roomRent` INTEGER NOT NULL,
                        `ownerName` TEXT NOT NULL,
                        `ownerPhone` TEXT NOT NULL,
                        `ownerProperty` TEXT NOT NULL,
                        `ownerAddress` TEXT NOT NULL,
                        `tenantName` TEXT NOT NULL,
                        `tenantPhone` TEXT NOT NULL,
                        `tenantOccupation` TEXT NOT NULL,
                        `tenantAddress` TEXT NOT NULL,
                        `tenantIdType` TEXT NOT NULL,
                        `tenantPhotoPath` TEXT,
                        `status` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE room_listings ADD COLUMN isBooked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE room_listings ADD COLUMN bookedByPhone TEXT")
                db.execSQL("ALTER TABLE room_listings ADD COLUMN ownerIdType TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE room_listings ADD COLUMN ownerMaskedDoc TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE room_appointments ADD COLUMN tenantMaskedDoc TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE room_appointments ADD COLUMN ownerIdType TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE room_appointments ADD COLUMN ownerMaskedDoc TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE support_tickets ADD COLUMN state TEXT NOT NULL DEFAULT 'All India'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `payment_transactions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `payerPhone` TEXT NOT NULL,
                        `amountInr` INTEGER NOT NULL,
                        `purpose` TEXT NOT NULL,
                        `state` TEXT NOT NULL,
                        `utrRef` TEXT NOT NULL,
                        `planTitle` TEXT,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `security_alerts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `alertType` TEXT NOT NULL,
                        `severity` TEXT NOT NULL,
                        `messageHi` TEXT NOT NULL,
                        `messageEn` TEXT NOT NULL,
                        `actorMasked` TEXT NOT NULL,
                        `actionTaken` TEXT NOT NULL,
                        `integrityHash` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `app_users` (
                        `phoneKey` TEXT NOT NULL PRIMARY KEY,
                        `role` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `firstSeenAt` INTEGER NOT NULL,
                        `lastActiveAt` INTEGER NOT NULL,
                        `loginCount` INTEGER NOT NULL,
                        `isCurrentlyActive` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE payment_transactions ADD COLUMN proofImagePath TEXT")
                db.execSQL("ALTER TABLE payment_transactions ADD COLUMN approvalStatus TEXT NOT NULL DEFAULT 'APPROVED'")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE payment_transactions ADD COLUMN payerName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE payment_transactions ADD COLUMN payerRole TEXT NOT NULL DEFAULT 'Tenant'")
                db.execSQL("ALTER TABLE payment_transactions ADD COLUMN aiDetectedUtr TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE payment_transactions ADD COLUMN aiVerificationNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE payment_transactions ADD COLUMN utrMatched INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE payment_transactions ADD COLUMN rejectionReason TEXT")
            }
        }

        fun getInstance(context: Context): RoomMitraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoomMitraDatabase::class.java,
                    "room_mitra.db"
                )
                    .addMigrations(
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object SeedListings {
    // Zero fake/sample rooms — fresh app shows ONLY genuinely posted real rooms
    fun initialRooms(now: Long = System.currentTimeMillis()): List<RoomListingEntity> = emptyList()

    fun initialFeatures(): List<DynamicFeatureEntity> = listOf(
        DynamicFeatureEntity(
            titleEn = "Room Posting",
            titleHi = "रूम पोस्टिंग",
            description = "Allow Room Owners to list and publish new rooms.",
            category = "module",
            isEnabled = true,
            isBuiltIn = true
        ),
        DynamicFeatureEntity(
            titleEn = "Sadasyata Plans",
            titleHi = "सदस्यता प्लान",
            description = "Show the Golden Sadasyata banner and Membership tab.",
            category = "module",
            isEnabled = true,
            isBuiltIn = true
        ),
        DynamicFeatureEntity(
            titleEn = "5 km Radius Filter",
            titleHi = "5 किमी दायरा फ़िल्टर",
            description = "Restrict Search results to listings inside the configured GPS radius.",
            category = "module",
            isEnabled = true,
            isBuiltIn = true
        ),
        DynamicFeatureEntity(
            titleEn = "Live Chat & Call",
            titleHi = "सीधी चैट और कॉल",
            description = "Allow unlocked tenants to call or chat with room owners (Blocked by default for safety).",
            category = "module",
            isEnabled = false,
            isBuiltIn = true
        ),
        DynamicFeatureEntity(
            titleEn = "One-Time Unlock Pass",
            titleHi = "एक-बार अनलॉक पास",
            description = "Unlock all nearby rooms, owner mobile numbers, and chat for one login session.",
            category = "membership",
            priceInr = 10,
            isEnabled = true,
            isBuiltIn = true
        ),
        DynamicFeatureEntity(
            titleEn = "Kirayedar Silver (30 Days)",
            titleHi = "किरायेदार सिल्वर (30 दिन)",
            description = "Priority owner callbacks, unlimited saves, and AI Fraud Shield alerts.",
            category = "membership",
            priceInr = 99,
            isEnabled = true,
            isBuiltIn = true
        ),
        DynamicFeatureEntity(
            titleEn = "Owner Gold Partner",
            titleHi = "ओनर गोल्ड पार्टनर",
            description = "Verified Gold badge on rooms, instant AI verification priority & featured ranking.",
            category = "membership",
            priceInr = 199,
            isEnabled = true,
            isBuiltIn = true
        )
    )
}
