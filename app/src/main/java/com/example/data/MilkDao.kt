package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MilkDao {

    // Supply listings
    @Query("SELECT * FROM supply_listings ORDER BY timeCollected DESC")
    fun getAllSupplyListings(): Flow<List<SupplyListing>>

    @Query("SELECT * FROM supply_listings WHERE id = :id LIMIT 1")
    suspend fun getSupplyById(id: Int): SupplyListing?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupply(supply: SupplyListing): Long

    @Update
    suspend fun updateSupply(supply: SupplyListing)

    @Query("UPDATE supply_listings SET status = :status WHERE id = :id")
    suspend fun updateSupplyStatus(id: Int, status: String)

    @Query("UPDATE supply_listings SET isSynced = :isSynced WHERE id = :id")
    suspend fun updateSupplySynced(id: Int, isSynced: Boolean)

    @Query("UPDATE supply_listings SET isSynced = 1")
    suspend fun markAllSupplySynced()


    // Demand Requests
    @Query("SELECT * FROM demand_requests ORDER BY postedTime DESC")
    fun getAllDemandRequests(): Flow<List<DemandRequest>>

    @Query("SELECT * FROM demand_requests WHERE id = :id LIMIT 1")
    suspend fun getDemandById(id: Int): DemandRequest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDemand(demand: DemandRequest): Long

    @Update
    suspend fun updateDemand(demand: DemandRequest)

    @Query("UPDATE demand_requests SET status = :status WHERE id = :id")
    suspend fun updateDemandStatus(id: Int, status: String)

    @Query("UPDATE demand_requests SET isSynced = 1")
    suspend fun markAllDemandSynced()


    // Consumer Orders
    @Query("SELECT * FROM consumer_orders ORDER BY orderTime DESC")
    fun getAllConsumerOrders(): Flow<List<ConsumerOrder>>

    @Query("SELECT * FROM consumer_orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: Int): ConsumerOrder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: ConsumerOrder): Long

    @Update
    suspend fun updateOrder(order: ConsumerOrder)

    @Query("UPDATE consumer_orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: Int, status: String)

    @Query("UPDATE consumer_orders SET isSynced = 1")
    suspend fun markAllOrdersSynced()


    // Offline Queue Actions
    @Query("SELECT * FROM offline_actions ORDER BY timestamp ASC")
    fun getAllOfflineActionsFlow(): Flow<List<OfflineQueueAction>>

    @Query("SELECT * FROM offline_actions ORDER BY timestamp ASC")
    suspend fun getAllOfflineActions(): List<OfflineQueueAction>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOfflineAction(action: OfflineQueueAction): Long

    @Query("DELETE FROM offline_actions WHERE id = :id")
    suspend fun deleteOfflineAction(id: Int)

    @Query("DELETE FROM offline_actions")
    suspend fun clearOfflineActions()
}
