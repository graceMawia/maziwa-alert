package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "supply_listings")
data class SupplyListing(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val herderName: String,
    val litres: Double,
    val timeCollected: Long, // timestamp
    val location: String,
    val status: String = "PENDING", // PENDING, ACCEPTED, DECLINED, SPOILED
    val isSynced: Boolean = false
)

@Entity(tableName = "demand_requests")
data class DemandRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val neededLitres: Double,
    val postedTime: Long,
    val location: String,
    val status: String = "ACTIVE", // ACTIVE, FILLED
    val isSynced: Boolean = false
)

@Entity(tableName = "consumer_orders")
data class ConsumerOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val consumerName: String,
    val litresRequested: Double,
    val orderTime: Long,
    val status: String = "RESERVED", // RESERVED, DELIVERED, CANCELLED
    val isSynced: Boolean = false
)

@Entity(tableName = "offline_actions")
data class OfflineQueueAction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actionType: String, // ADD_SUPPLY, DECIDE_SUPPLY, ADD_DEMAND, PLACE_ORDER, DELIVER_ORDER, CANCEL_ORDER
    val payloadJson: String,
    val timestamp: Long = System.currentTimeMillis()
)
