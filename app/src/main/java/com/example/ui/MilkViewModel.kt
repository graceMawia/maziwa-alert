package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ConsumerOrder
import com.example.data.DemandRequest
import com.example.data.MilkRepository
import com.example.data.SupplyListing
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MilkViewModel(private val repository: MilkRepository) : ViewModel() {

    // Language state: "EN" (English) or "SW" (Swahili)
    private val _language = MutableStateFlow("EN")
    val language: StateFlow<String> = _language.asStateFlow()

    // Current selected view/role: "HERDER", "MANAGER", "CONSUMER"
    private val _selectedRole = MutableStateFlow("HERDER")
    val selectedRole: StateFlow<String> = _selectedRole.asStateFlow()

    // Time ticker for real-time spoilage counting
    private val _currentTime = MutableStateFlow(System.currentTimeMillis())
    val currentTime: StateFlow<Long> = _currentTime.asStateFlow()

    // Toast/Alert message channels
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    // Active state from repository
    val isOnline: StateFlow<Boolean> = repository.isOnline
    val isSyncing: StateFlow<Boolean> = repository.isSyncing

    val allSupplies: StateFlow<List<SupplyListing>> = repository.allSupplies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDemands: StateFlow<List<DemandRequest>> = repository.allDemands
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<ConsumerOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offlineActions = repository.offlineActionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Simulated SMS Output state for herders backup
    private val _simulatedSmsOutput = MutableStateFlow<String?>(null)
    val simulatedSmsOutput: StateFlow<String?> = _simulatedSmsOutput.asStateFlow()

    private var timeTickerJob: Job? = null

    init {
        // Start simulated time clock ticking every 5 seconds to update milk spoilage meters
        timeTickerJob = viewModelScope.launch {
            while (true) {
                _currentTime.value = System.currentTimeMillis()
                delay(5000)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timeTickerJob?.cancel()
    }

    // Language Toggle
    fun toggleLanguage() {
        _language.value = if (_language.value == "EN") "SW" else "EN"
    }

    fun setLanguage(lang: String) {
        _language.value = lang
    }

    // Role switcher
    fun setSelectedRole(role: String) {
        _selectedRole.value = role
    }

    // Sync state togglings
    fun toggleOnlineStatus() {
        val nextOnline = !repository.isOnline.value
        repository.setOnlineStatus(nextOnline)
        viewModelScope.launch {
            if (nextOnline) {
                _toastMessage.emit(if (_language.value == "EN") "Network Restored! Syncing pending changes..." else "Mtandao Umerudi! Inasawazisha mabadiliko...")
                syncOfflineData()
            } else {
                _toastMessage.emit(if (_language.value == "EN") "Switched to Local Cache (Offline)" else "Umehamisha kwenye Hifadhi ya Ndani (Bila Mtandao)")
            }
        }
    }

    fun syncOfflineData() {
        viewModelScope.launch {
            val success = repository.syncPendingQueue()
            if (success) {
                _toastMessage.emit(if (_language.value == "EN") "Database completely synchronized!" else "Hifadhi imesawazishwa kikamilifu!")
            }
        }
    }

    // --- HERDER ACTIONS ---

    fun addSupply(herderName: String, litres: Double, location: String, hoursAgo: Double = 0.0) {
        viewModelScope.launch {
            val collectedTime = System.currentTimeMillis() - (hoursAgo * 60 * 60 * 1000).toLong()
            repository.addSupply(herderName, litres, location, collectedTime)
            
            val successMsg = if (_language.value == "EN") {
                "Milk supply of $litres L added successfully!"
            } else {
                "Safi! Ugavi wa maziwa lita $litres kimeongezwa!"
            }
            _toastMessage.emit(successMsg)
        }
    }

    fun simulateSmsSubmission(herderName: String, litres: Double, location: String) {
        // Herder is in remote area, formats encoded text SMS fallback
        val textString = "MAZIWA ALERT: SUPPLY | Herder: $herderName | Litres: $litres L | Loc: $location | Time: Now"
        _simulatedSmsOutput.value = textString
        viewModelScope.launch {
            _toastMessage.emit(if (_language.value == "EN") "SMS Dispatch Simulated!" else "Tuma kupitia SMS kumeigizwa!")
            // Also save locally as normal so the offline UX is preserved
            repository.addSupply(herderName, litres, location, System.currentTimeMillis())
        }
    }

    fun clearSmsOutput() {
        _simulatedSmsOutput.value = null
    }

    // --- SHOP MANAGER ACTIONS ---

    fun acceptSupplyListing(id: Int) {
        viewModelScope.launch {
            repository.decideSupply(id, "ACCEPTED")
            _toastMessage.emit(if (_language.value == "EN") "Supply listing status: ACCEPTED" else "Maziwa yamekubaliwa!")
        }
    }

    fun declineSupplyListing(id: Int) {
        viewModelScope.launch {
            repository.decideSupply(id, "DECLINED")
            _toastMessage.emit(if (_language.value == "EN") "Supply listing status: DECLINED" else "Maziwa yamekataliwa!")
        }
    }

    fun addDemand(neededLitres: Double, location: String) {
        viewModelScope.launch {
            repository.addDemand(neededLitres, location)
            _toastMessage.emit(if (_language.value == "EN") "Demand of $neededLitres L published" else "Hitaji la lita $neededLitres Limechapishwa")
        }
    }

    // --- CONSUMER ACTIONS ---

    fun placeOrder(consumerName: String, litresRequested: Double) {
        viewModelScope.launch {
            repository.placeOrder(consumerName, litresRequested)
            _toastMessage.emit(if (_language.value == "EN") "Reserved $litresRequested L successfully!" else "Umeweka akiba ya lita $litresRequested!")
        }
    }

    fun deliverConsumerOrder(id: Int) {
        viewModelScope.launch {
            repository.deliverOrder(id)
            _toastMessage.emit(if (_language.value == "EN") "Order marked DELIVERED" else "Maziwa yamekabidhiwa!")
        }
    }

    fun cancelConsumerOrder(id: Int) {
        viewModelScope.launch {
            repository.cancelOrder(id)
            _toastMessage.emit(if (_language.value == "EN") "Order CANCELLED" else "Agizo limefutwa!")
        }
    }

    // --- SMART MATCHING ENGINE (FIFO & SPOILAGE ALGORITHMS) ---

    // Prioritized Supply: Unexpired ACCEPTED or PENDING logs arranged FIFO
    val prioritizedMatchedSupply: StateFlow<List<SupplyListing>> = repository.allSupplies
        .combine(_currentTime) { supplies, now ->
            supplies.filter { 
                it.status == "ACCEPTED" || it.status == "PENDING"
            }.map { supply ->
                val remaining = (3 * 60 * 60 * 1000L) - (now - supply.timeCollected)
                if (remaining <= 0 && supply.status != "SPOILED" && supply.status != "DECLINED") {
                    supply.copy(status = "SPOILED")
                } else {
                    supply
                }
            }.sortedBy { it.timeCollected } // FIFO: oldest first
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- CORE METRICS CALCULATOR ---

    val savedLitres: StateFlow<Double> = repository.allSupplies
        .combine(_currentTime) { supplies, now ->
            supplies.filter { 
                (it.status == "ACCEPTED" || it.status == "PENDING") && 
                ((3 * 60 * 60 * 1000L) - (now - it.timeCollected) > 0)
            }.sumOf { it.litres }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalSoldLitres: StateFlow<Double> = repository.allOrders
        .map { orders ->
            orders.filter { it.status == "DELIVERED" }.sumOf { it.litresRequested }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val spoilageRate: StateFlow<Double> = repository.allSupplies
        .combine(_currentTime) { supplies, now ->
            val total = supplies.size.toDouble()
            if (total == 0.0) return@combine 0.0
            val spoiledCount = supplies.count { 
                it.status == "SPOILED" || 
                ((it.status == "PENDING" || it.status == "ACCEPTED") && ((3 * 60 * 60 * 1000L) - (now - it.timeCollected) <= 0))
            }
            (spoiledCount / total) * 100
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Prep populate virtual starter listings for stunning visual demo experience
    fun generateMockStarterData() {
        viewModelScope.launch {
            // Check if lists are already populated to prevent double mock insertion
            val currentSupplies = repository.allSupplies.first()
            if (currentSupplies.isNotEmpty()) {
                _toastMessage.emit(if (_language.value == "EN") "Starter data already exists" else "Mifano tayari ipo")
                return@launch
            }

            // Mock listings with relative older timestamps inside the 3-hour limit
            // Mawia herder: 1.2 hours ago
            repository.addSupply(
                herderName = "Mawia Grace",
                litres = 18.0,
                location = "Kajiado West",
                timeCollected = System.currentTimeMillis() - (1.2 * 60 * 60 * 1000L).toLong()
            )

            // Let herder Mawia's first list be pre-accepted to simulate active system FIFO matching
            val supplies = repository.allSupplies.first()
            if (supplies.isNotEmpty()) {
                repository.decideSupply(supplies.first().id, "ACCEPTED")
            }

            // Saitoti herder: 0.5 hours ago
            repository.addSupply(
                herderName = "Saitoti Ole Sena",
                litres = 24.5,
                location = "Enoomatasiani",
                timeCollected = System.currentTimeMillis() - (0.5 * 60 * 60 * 1000L).toLong()
            )

            // Lemayan herder: 2.8 hours ago (DANGER! Spoilage imminent, remaining ~10 minutes)
            repository.addSupply(
                herderName = "Lemayan Kipen",
                litres = 12.0,
                location = "Sultan Hamud",
                timeCollected = System.currentTimeMillis() - (2.85 * 60 * 60 * 1000L).toLong()
            )

            // Shop management demand requests
            repository.addDemand(neededLitres = 50.0, location = "Kajiado Market Town")
            repository.addDemand(neededLitres = 35.0, location = "Kajiado Central Depot")

            // Consumer bookings
            repository.placeOrder(consumerName = "Amina Wanjiku", litresRequested = 6.0)
            repository.placeOrder(consumerName = "Naisula Lekinyi", litresRequested = 10.0)

            _toastMessage.emit(if (_language.value == "EN") "Kajiado demo state generated! (Imewekwa!)" else "Kajiado mifano ya kuanza imewekwa!")
        }
    }
}
