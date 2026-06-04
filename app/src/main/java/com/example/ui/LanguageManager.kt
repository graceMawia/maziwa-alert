package com.example.ui

object LanguageManager {

    private val translations = mapOf(
        "EN" to mapOf(
            "app_title" to "Maziwa Alert",
            "app_subtitle" to "Kajiado District Milk Hub",
            "offline_banner" to "📴 Offline Mode (Local Database Mode)",
            "online_banner" to "📶 Connected (Real-Time Cloud Connected)",
            "sync_queues" to "Unsynced Action Queue: %d pending entries",
            "sync_btn" to "Sync Now (Imarisha)",
            "demo_btn" to "Load Demo Data (Mifano ya Kwanza)",
            "toggle_net" to "Toggle Connectivity Simulator",
            "role_herder" to "👨🏽🌾 Pastoralist herder\n(Mfugaji)",
            "role_manager" to "🏪 Shop Manager\n(Meneja)",
            "role_consumer" to "🧑🏽🤝🧑🏽 Consumer\n(Mteja)",
            
            // Herder Screen
            "herder_title" to "Herders Milk Dispatch Registry",
            "add_milk_supply" to "Add Milk Supply Listing",
            "farmer_name" to "Farmer / Herder Name",
            "litres_amt" to "Litres Amount (Lita)",
            "location_lbl" to "Kajiado Location / Village",
            "collected_hours_ago" to "Collected (Hours Ago)",
            "btn_dispatch_native" to "Register Local Supply",
            "btn_dispatch_sms" to "Backup: Dispatch SMS alert",
            "best_selling_window" to "💡 Crucial Tip: Best selling time window is within 3 hours. Standard rural temperatures spoil un-refrigerated milk quickly!",
            
            // Manager Dashboard
            "manager_title" to "Shop Central Dashboard",
            "metrics" to "Coordination Analytics Dashboard",
            "total_sold" to "Total Litres Sold",
            "saved_milk" to "Milk Saved (Litres)",
            "spoilage_rate" to "Spoilage Rate",
            "avg_response" to "Average Response",
            "active_demands" to "Active Demand Requests",
            "needed_litres" to "Needed Litres",
            "post_demand" to "Post Demand Request",
            "incoming_supply_stream" to "Live Supply Registrations & Spoils Alerts",
            "spoil_warning" to "Will spoil in %s",
            "spoiled" to "⚠️ SPOILED (Imeharibika)",
            "status_pending" to "PENDING DECISION",
            "status_accepted" to "ACCEPTED",
            "status_declined" to "DECLINED",
            "no_incoming" to "No incoming supply registered yet.",
            
            // Consumer Screen
            "consumer_title" to "Consumer Place Reservation",
            "reserve_milk" to "Reserve Milk Stock",
            "consumer_name" to "Your Name",
            "consumer_litres" to "Litres to Reserve",
            "place_reservation" to "Lock In Reservation",
            "my_res_orders" to "Current Consumer Reservations status",
            "order_status_reserved" to "RESERVED (Weka Akiba)",
            "order_status_delivered" to "DELIVERED (Umepewa)",
            "order_status_cancelled" to "CANCELLED (Imefutwa)",
            "deliver_order_btn" to "Process Hand-Over",
            "cancel_order_btn" to "Dismiss Reservation",
            
            // Smart Match
            "matching_header" to "🧠 Smart FIFO Match Engine recommendations",
            "oldest_milk_first" to "FIFO Priority Engine auto-matched herder %s (Oldest Fresh Litres: %.1fL) directly to demand/orders for immediate delivery!",
            
            // Dialogs / Info
            "sms_sim_title" to "SMS Dispatch Fallback Simulation Code",
            "sms_sim_desc" to "In deep rural zones without internet, pastoral herders trigger SMS alerts to the shop. Copy the simulated network payload:",
            "sms_copy_dismiss" to "Dismiss Simulation",
            "urgency_high" to "URGENT BUY",
            "urgency_normal" to "FRESH",
            "urgency_critical" to "CRITICAL SPOILAGE DANGER",
            "urgency_expired" to "EXPIRED"
        ),
        "SW" to mapOf(
            "app_title" to "Maziwa Alert",
            "app_subtitle" to "Mji wa Maziwa wa Kajiado",
            "offline_banner" to "📴 Bila Mtandao (Ulinzi wa Ndani pekee)",
            "online_banner" to "📶 Mtandao Upo (Umeunganishwa kwenye Cloud)",
            "sync_queues" to "Mlolongo Ushiosawazishwa: %d inasubiri",
            "sync_btn" to "Sawazisha Sasa",
            "demo_btn" to "Weka Mifano ya Kuanza",
            "toggle_net" to "Badilisha Hali ya Mtandao",
            "role_herder" to "👨🏽🌾 Pastoralist herder\n(Mfugaji)",
            "role_manager" to "🏪 Shop Manager\n(Meneja)",
            "role_consumer" to "🧑🏽🤝🧑🏽 Consumer\n(Mteja)",
            
            // Herder Screen
            "herder_title" to "Msajili wa Ugavi wa Maziwa wa Wafugaji",
            "add_milk_supply" to "Sajili Ugavi Mpya wa Maziwa",
            "farmer_name" to "Jina la Mfugaji",
            "litres_amt" to "Kiasi cha Lita",
            "location_lbl" to "Kijiji cha Kajiado",
            "collected_hours_ago" to "Masaa tangu Yakusanywe",
            "btn_dispatch_native" to "Hifadhi Ugavi wa Ndani",
            "btn_dispatch_sms" to "Njia Mbadala: Tuma kwa SMS",
            "best_selling_window" to "💡 Ushauri: Kipindi kizuri cha uuzaji wa maziwa ni chini ya masaa 3. Joto kali huharibu maziwa haraka sana!",
            
            // Manager Dashboard
            "manager_title" to "Dashibodi Kuu ya Duka",
            "metrics" to "Takwimu za Uratibu wa Maziwa",
            "total_sold" to "Lita Zilizonunuliwa",
            "saved_milk" to "Lita Zilizookolewa",
            "spoilage_rate" to "Kiwango cha Kuharibika",
            "avg_response" to "Muda wa Maoni",
            "active_demands" to "Mahitaji Yanayofanya Kazi",
            "needed_litres" to "Lita Zinazohitajika",
            "post_demand" to "Sajili Hitaji la Duka",
            "incoming_supply_stream" to "Ugavi wa Mubashara & Onyo la Kuharibika",
            "spoil_warning" to "Maziwa yataharibika baada ya %s",
            "spoiled" to "⚠️ IMEHARIBIKA (Spoiled)",
            "status_pending" to "YAKO KWENYE MZUNGUKO",
            "status_accepted" to "YAMEKUBALIKA",
            "status_declined" to "YAMEKATALIWA",
            "no_incoming" to "Hakuna mzigo wa wafugaji uliosajiliwa bado.",
            
            // Consumer Screen
            "consumer_title" to "Uhifadhi wa Mteja",
            "reserve_milk" to "Weka Akiba ya Maziwa mapema",
            "consumer_name" to "Jina Lako",
            "consumer_litres" to "Lita Unazoweka Akiba",
            "place_reservation" to "Weka Akiba Kikamilifu",
            "my_res_orders" to "Hali ya Agizo la Mteja sasa",
            "order_status_reserved" to "IMEHIFADHIWA",
            "order_status_delivered" to "IMEKABIDHIWA",
            "order_status_cancelled" to "IMEFUTWA",
            "deliver_order_btn" to "Kamilisha Makabidhiano",
            "cancel_order_btn" to "Futa Uhifadhi",
            
            // Smart Match
            "matching_header" to "🧠 Mapendekezo ya Moja kwa Moja (Kulingana na FIFO)",
            "oldest_milk_first" to "Mtambo wa FIFO unalinganisha mfugaji %s (Lita safi zaidi: %.1fL) moja kwa moja na agizo kwa uwasilishaji wa haraka!",
            
            // Dialogs / Info
            "sms_sim_title" to "Uigizaji wa Njia Mbadala ya SMS",
            "sms_sim_desc" to "Wakati hakuna mtandao vijijini, wafugaji wanaweza kutuma taarifa kwa SMS. Copy ujumbe huu wa mfano unavyotumwa:",
            "sms_copy_dismiss" to "Funga Maonyesho",
            "urgency_high" to "NUNUA SASA HAPA",
            "urgency_normal" to "MABASHARA",
            "urgency_critical" to "HATARI YA KUHARIBIKA",
            "urgency_expired" to "IMEHARIBIKA"
        )
    )

    fun get(key: String, lang: String): String {
        return translations[lang]?.get(key) ?: key
    }
}
