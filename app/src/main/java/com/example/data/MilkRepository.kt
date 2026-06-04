package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import java.net.URLDecoder
import java.net.URLEncoder

class MilkRepository(private val milkDao: MilkDao) {

    // Network simulation toggle
    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    // Sync state
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    fun setOnlineStatus(online: Boolean) {
        _isOnline.value = online
    }

    // Flows for UI
    val allSupplies: Flow<List<SupplyListing>> = milkDao.getAllSupplyListings()
    val allDemands: Flow<List<DemandRequest>> = milkDao.getAllDemandRequests()
    val allOrders: Flow<List<ConsumerOrder>> = milkDao.getAllConsumerOrders()
    val offlineActionsFlow: Flow<List<OfflineQueueAction>> = milkDao.getAllOfflineActionsFlow()

    // --- Action Handlers ---

    suspend fun addSupply(herderName: String, litres: Double, location: String, timeCollected: Long): Int {
        val supply = SupplyListing(
            herderName = herderName,
            litres = litres,
            location = location,
            timeCollected = timeCollected,
            status = "PENDING",
            isSynced = _isOnline.value
        )
        val newId = milkDao.insertSupply(supply).toInt()

        if (!_isOnline.value) {
            val payload = "id=$newId&herderName=${encode(herderName)}&litres=$litres&location=${encode(location)}&timeCollected=$timeCollected"
            milkDao.insertOfflineAction(
                OfflineQueueAction(actionType = "ADD_SUPPLY", payloadJson = payload)
            )
        }
        return newId
    }

    suspend fun decideSupply(id: Int, status: String) {
        milkDao.updateSupplyStatus(id, status)
        if (_isOnline.value) {
            milkDao.updateSupplySynced(id, true)
        } else {
            val payload = "id=$id&status=$status"
            milkDao.insertOfflineAction(
                OfflineQueueAction(actionType = "DECIDE_SUPPLY", payloadJson = payload)
            )
        }
    }

    suspend fun addDemand(neededLitres: Double, location: String): Int {
        val demand = DemandRequest(
            neededLitres = neededLitres,
            postedTime = System.currentTimeMillis(),
            location = location,
            status = "ACTIVE",
            isSynced = _isOnline.value
        )
        val newId = milkDao.insertDemand(demand).toInt()

        if (!_isOnline.value) {
            val payload = "id=$newId&neededLitres=$neededLitres&location=${encode(location)}"
            milkDao.insertOfflineAction(
                OfflineQueueAction(actionType = "ADD_DEMAND", payloadJson = payload)
            )
        }
        return newId
    }

    suspend fun placeOrder(consumerName: String, litresRequested: Double): Int {
        val order = ConsumerOrder(
            consumerName = consumerName,
            litresRequested = litresRequested,
            orderTime = System.currentTimeMillis(),
            status = "RESERVED",
            isSynced = _isOnline.value
        )
        val newId = milkDao.insertOrder(order).toInt()

        if (!_isOnline.value) {
            val payload = "id=$newId&consumerName=${encode(consumerName)}&litresRequested=$litresRequested"
            milkDao.insertOfflineAction(
                OfflineQueueAction(actionType = "PLACE_ORDER", payloadJson = payload)
            )
        }
        return newId
    }

    suspend fun deliverOrder(id: Int) {
        milkDao.updateOrderStatus(id, "DELIVERED")
        if (_isOnline.value) {
            milkDao.markOrderSynced(id)
        } else {
            val payload = "id=$id&status=DELIVERED"
            milkDao.insertOfflineAction(
                OfflineQueueAction(actionType = "DELIVER_ORDER", payloadJson = payload)
            )
        }
    }

    suspend fun cancelOrder(id: Int) {
        milkDao.updateOrderStatus(id, "CANCELLED")
        if (_isOnline.value) {
            milkDao.markOrderSynced(id)
        } else {
            val payload = "id=$id&status=CANCELLED"
            milkDao.insertOfflineAction(
                OfflineQueueAction(actionType = "CANCEL_ORDER", payloadJson = payload)
            )
        }
    }

    // Individual helper method
    private suspend fun MilkDao.markOrderSynced(id: Int) {
        val order = getOrderById(id)
        if (order != null) {
            updateOrder(order.copy(isSynced = true))
        }
    }

    // --- Offline Synchronisation Core Engine ---

    suspend fun syncPendingQueue(): Boolean {
        if (!_isOnline.value) return false
        _isSyncing.value = true
        
        // Simulate low-bandwidth sync delays (network latency simulation)
        kotlinx.coroutines.delay(1200)

        val pendingActions = milkDao.getAllOfflineActions()
        for (action in pendingActions) {
            val params = parsePayload(action.payloadJson)
            val id = params["id"]?.toIntOrNull() ?: 0

            when (action.actionType) {
                "ADD_SUPPLY" -> {
                    val herderName = params["herderName"] ?: "Unknown herder"
                    val litres = params["litres"]?.toDoubleOrNull() ?: 0.0
                    val location = params["location"] ?: "Kajiado"
                    val timeCollected = params["timeCollected"]?.toLongOrNull() ?: System.currentTimeMillis()
                    
                    // Mark local entry as synced (it was already inserted offline)
                    milkDao.updateSupplySynced(id, true)
                }
                "DECIDE_SUPPLY" -> {
                    val status = params["status"] ?: "ACCEPTED"
                    milkDao.updateSupplyStatus(id, status)
                    milkDao.updateSupplySynced(id, true)
                }
                "ADD_DEMAND" -> {
                    val demand = milkDao.getDemandById(id)
                    if (demand != null) {
                        milkDao.updateDemand(demand.copy(isSynced = true))
                    }
                }
                "PLACE_ORDER" -> {
                    val order = milkDao.getOrderById(id)
                    if (order != null) {
                        milkDao.updateOrder(order.copy(isSynced = true))
                    }
                }
                "DELIVER_ORDER" -> {
                    milkDao.updateOrderStatus(id, "DELIVERED")
                    val order = milkDao.getOrderById(id)
                    if (order != null) {
                        milkDao.updateOrder(order.copy(isSynced = true))
                    }
                }
                "CANCEL_ORDER" -> {
                    milkDao.updateOrderStatus(id, "CANCELLED")
                    val order = milkDao.getOrderById(id)
                    if (order != null) {
                        milkDao.updateOrder(order.copy(isSynced = true))
                    }
                }
            }
            // Delete processed action from offline queues
            milkDao.deleteOfflineAction(action.id)
        }

        // Complete synchronization
        milkDao.markAllSupplySynced()
        milkDao.markAllDemandSynced()
        milkDao.markAllOrdersSynced()

        _isSyncing.value = false
        return true
    }

    // Helper utilities for QueryString serialization/deserialization to minimize app weight
    private fun encode(value: String): String {
        return try {
            URLEncoder.encode(value, "UTF-8")
        } catch (e: Exception) {
            value
        }
    }

    private fun decode(value: String): String {
        return try {
            URLDecoder.decode(value, "UTF-8")
        } catch (e: Exception) {
            value
        }
    }

    private fun parsePayload(payload: String): Map<String, String> {
        val result = mutableMapOf<String, String>()
        if (payload.isBlank()) return result
        val pairs = payload.split("&")
        for (pair in pairs) {
            val parts = pair.split("=")
            if (parts.size == 2) {
                result[parts[0]] = decode(parts[1])
            }
        }
        return result
    }
}
