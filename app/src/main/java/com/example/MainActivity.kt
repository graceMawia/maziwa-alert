package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ConsumerOrder
import com.example.data.DemandRequest
import com.example.data.MilkDatabase
import com.example.data.MilkRepository
import com.example.data.SupplyListing
import com.example.ui.LanguageManager
import com.example.ui.MilkViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MilkViewModel by lazy {
        val database = MilkDatabase.getDatabase(applicationContext)
        val repository = MilkRepository(database.milkDao())
        MilkViewModel(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        MilkHubMainApp(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun MilkHubMainApp(viewModel: MilkViewModel) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val language by viewModel.language.collectAsState()
    val selectedRole by viewModel.selectedRole.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val offlineActions by viewModel.offlineActions.collectAsState()
    val simSms by viewModel.simulatedSmsOutput.collectAsState()

    val t = { key: String -> LanguageManager.get(key, language) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAF7)) // Warm organic slate/sand background
    ) {
        // 1. BANNER: Connectivity Status Alert
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isOnline) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                .padding(vertical = 10.dp, horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOnline) t("online_banner") else t("offline_banner"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOnline) Color(0xFF2E7D32) else Color(0xFFC62828)
                    )
                    if (offlineActions.isNotEmpty()) {
                        Text(
                            text = String.format(t("sync_queues"), offlineActions.size),
                            fontSize = 11.sp,
                            color = Color(0xFF5D4037)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isOnline && offlineActions.isNotEmpty()) {
                        // Display sync pending badge inside offline mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFFF9800))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Queue: ${offlineActions.size}",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    
                    Text(
                        text = "SIM:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    
                    // Connection Simulation Toggle Switch
                    Switch(
                        checked = isOnline,
                        onCheckedChange = { viewModel.toggleOnlineStatus() },
                        modifier = Modifier
                            .testTag("network_toggle")
                            .scaleModifier(0.85f),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF2E7D32),
                            checkedTrackColor = Color(0xFFA5D6A7),
                            uncheckedThumbColor = Color(0xFFC62828),
                            uncheckedTrackColor = Color(0xFFEF9A9A)
                        )
                    )
                }
            }
        }

        // 2. HEADER BAR: App Name & Language Toggle
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "🥛",
                            fontSize = 28.sp,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Column {
                            Text(
                                text = t("app_title"),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF212121)
                            )
                            Text(
                                text = t("app_subtitle"),
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Flag styled Language button to toggling SW/EN with ease
                    Row {
                        OutlinedButton(
                            onClick = { viewModel.generateMockStarterData() },
                            modifier = Modifier
                                .testTag("demo_btn")
                                .padding(end = 4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF3E2723)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("⚡ DEMO", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.toggleLanguage() },
                            modifier = Modifier.testTag("lang_toggle"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF3E2723)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = if (language == "EN") "🇰🇪 SW" else "🇬🇧 EN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // 3. MULTI-USER ROLE SELECTION CARDS (Large touch targets >48dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val roles = listOf("HERDER", "MANAGER", "CONSUMER")
            val roleLabels = listOf("role_herder", "role_manager", "role_consumer")
            
            roles.forEachIndexed { idx, role ->
                val isSelected = selectedRole == role
                val cardColor = if (isSelected) Color(0xFF3E2723) else Color.White
                val textColor = if (isSelected) Color.White else Color(0xFF3E2723)
                
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .testTag("role_tab_$role")
                        .clickable { viewModel.setSelectedRole(role) },
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(10.dp),
                    border = if (!isSelected) BorderStyleSolid else null
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = t(roleLabels[idx]),
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // 4. SMART FIFO MATCH RECOMMENDATION BAR
        SmartMatchingTicker(viewModel, t)

        // 5. CURRENT VIEW / MODULE CONTENT
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(top = 4.dp)
        ) {
            when (selectedRole) {
                "HERDER" -> HerderModuleView(viewModel, t)
                "MANAGER" -> ManagerModuleView(viewModel, t)
                "CONSUMER" -> ConsumerModuleView(viewModel, t)
            }
        }
    }

    // Modal Simulation Dialogue for SMS fallback
    if (simSms != null) {
        Dialog(onDismissRequest = { viewModel.clearSmsOutput() }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🛰️ " + t("sms_sim_title"),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = t("sms_sim_desc"),
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Raw encrypted SMS representation box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF5F5F5))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = simSms ?: "",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = Color(0xFFC62828)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.clearSmsOutput() },
                        modifier = Modifier.testTag("sms_dismiss_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3E2723))
                    ) {
                        Text(t("sms_copy_dismiss"), color = Color.White)
                    }
                }
            }
        }
    }
}

// ------------------- SUB-VIEWS / USER MODULES -------------------

@Composable
fun HerderModuleView(viewModel: MilkViewModel, t: (String) -> String) {
    var farmerName by remember { mutableStateOf("") }
    var litresStr by remember { mutableStateOf("") }
    var locationName by remember { mutableStateOf("") }
    var hoursAgoStr by remember { mutableStateOf("") }

    val supplies by viewModel.allSupplies.collectAsState()
    val currentTime by viewModel.currentTime.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStyleSolid
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "🌾 " + t("add_milk_supply"),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723)
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = farmerName,
                    onValueChange = { farmerName = it },
                    label = { Text(t("farmer_name")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("herder_name_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = litresStr,
                        onValueChange = { litresStr = it },
                        label = { Text(t("litres_amt")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("herder_litres_input")
                            .padding(end = 4.dp),
                        singleLine = true
                    )
                    
                    OutlinedTextField(
                        value = hoursAgoStr,
                        onValueChange = { hoursAgoStr = it },
                        label = { Text(t("collected_hours_ago")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("herder_hours_input")
                            .padding(start = 4.dp),
                        placeholder = { Text("0.0") },
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = locationName,
                    onValueChange = { locationName = it },
                    label = { Text(t("location_lbl")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("herder_location_input"),
                    placeholder = { Text("e.g. Kajiado West") },
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Rural buttons configured with appropriate sizes
                Button(
                    onClick = {
                        val runLitres = litresStr.toDoubleOrNull() ?: 0.0
                        val runHours = hoursAgoStr.toDoubleOrNull() ?: 0.0
                        if (farmerName.isNotBlank() && runLitres > 0.0 && locationName.isNotBlank()) {
                            viewModel.addSupply(farmerName, runLitres, locationName, runHours)
                            // Clear fields
                            farmerName = ""
                            litresStr = ""
                            locationName = ""
                            hoursAgoStr = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("herder_save_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4037)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("📥 " + t("btn_dispatch_native"), fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        val runLitres = litresStr.toDoubleOrNull() ?: 0.0
                        if (farmerName.isNotBlank() && runLitres > 0.0 && locationName.isNotBlank()) {
                            viewModel.simulateSmsSubmission(farmerName, runLitres, locationName)
                            farmerName = ""
                            litresStr = ""
                            locationName = ""
                            hoursAgoStr = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("herder_sms_btn"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC62828))
                ) {
                    Text("🛰️ " + t("btn_dispatch_sms"), fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        
        // Expiry advice tip banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFFFF3E0))
                .border(1.dp, Color(0xFFFFB74D), RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            Text(
                text = t("best_selling_window"),
                fontSize = 11.sp,
                color = Color(0xFFE65100),
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Personal Listings subtitle
        Text(
            text = t("herder_title"),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723),
            modifier = Modifier.padding(vertical = 4.dp)
        )

        // ListView showing herder entries locally
        if (supplies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(t("no_incoming"), fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            supplies.forEach { item ->
                SupplyRowItem(item, currentTime, t)
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun ManagerModuleView(viewModel: MilkViewModel, t: (String) -> String) {
    var demandAmt by remember { mutableStateOf("") }
    var demandLoc by remember { mutableStateOf("") }

    val supplies by viewModel.allSupplies.collectAsState()
    val demands by viewModel.allDemands.collectAsState()
    val currentTime by viewModel.currentTime.collectAsState()

    // Analytics state collectors
    val savedLitres by viewModel.savedLitres.collectAsState()
    val soldLitres by viewModel.totalSoldLitres.collectAsState()
    val spoilageRate by viewModel.spoilageRate.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp)
    ) {
        // A. ANALYTICS METRICS DASHBOARD
        Text(
            text = "📊 " + t("metrics"),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723),
            modifier = Modifier.padding(vertical = 2.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AnalyticsCard(
                label = t("saved_milk"),
                value = String.format("%.1f L", savedLitres),
                subColor = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
            AnalyticsCard(
                label = t("total_sold"),
                value = String.format("%.1f L", soldLitres),
                subColor = Color(0xFF1565C0),
                modifier = Modifier.weight(1f)
            )
            AnalyticsCard(
                label = t("spoilage_rate"),
                value = String.format("%.1f%%", spoilageRate),
                subColor = if (spoilageRate < 15.0) Color(0xFF2E7D32) else Color(0xFFC62828),
                modifier = Modifier.weight(1f)
            )
        }

        // B. STREAM REGISTER & COUNTER FOR SPOILAGE (MANAGER ACTIONS)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStyleSolid
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "🥛 " + t("incoming_supply_stream"),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723)
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (supplies.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(t("no_incoming"), fontSize = 12.sp, color = Color.Gray)
                    }
                } else {
                    supplies.forEach { item ->
                        ManagerSupplyApprovalRowItem(item, currentTime, viewModel, t)
                    }
                }
            }
        }

        // C. POST DEMAND REQUEST
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStyleSolid
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "📢 " + t("post_demand"),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = demandAmt,
                        onValueChange = { demandAmt = it },
                        label = { Text(t("needed_litres")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manager_demand_amount")
                            .padding(end = 4.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = demandLoc,
                        onValueChange = { demandLoc = it },
                        label = { Text(t("location_lbl")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manager_demand_location")
                            .padding(start = 4.dp),
                        placeholder = { Text("Kajiado Hub") },
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val runDem = demandAmt.toDoubleOrNull() ?: 0.0
                        if (runDem > 0.0 && demandLoc.isNotBlank()) {
                            viewModel.addDemand(runDem, demandLoc)
                            demandAmt = ""
                            demandLoc = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("manager_post_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4E342E)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Publish Demands Offer", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // D. ACTIVE DEMAND LIST
        Text(
            text = "📋 " + t("active_demands"),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723),
            modifier = Modifier.padding(vertical = 4.dp)
        )

        if (demands.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No active purchase demands.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            demands.forEach { demand ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStyleSolid
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📍", fontSize = 18.sp, modifier = Modifier.padding(end = 6.dp))
                            Column {
                                Text(
                                    text = "${demand.neededLitres} Litres Required",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3E2723)
                                )
                                Text(
                                    text = "At: ${demand.location}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        
                        // Sync icon logic
                        SyncStatusBadge(demand.isSynced)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun ConsumerModuleView(viewModel: MilkViewModel, t: (String) -> String) {
    var consumerName by remember { mutableStateOf("") }
    var reserveLitresStr by remember { mutableStateOf("") }

    val orders by viewModel.allOrders.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStyleSolid
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "🛒 " + t("reserve_milk"),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3E2723)
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = consumerName,
                    onValueChange = { consumerName = it },
                    label = { Text(t("consumer_name")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("consumer_name_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = reserveLitresStr,
                    onValueChange = { reserveLitresStr = it },
                    label = { Text(t("consumer_litres")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("consumer_litres_input"),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val runLit = reserveLitresStr.toDoubleOrNull() ?: 0.0
                        if (consumerName.isNotBlank() && runLit > 0.0) {
                            viewModel.placeOrder(consumerName, runLit)
                            consumerName = ""
                            reserveLitresStr = ""
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("consumer_reserve_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5D4037)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(t("place_reservation"), fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = t("my_res_orders"),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF3E2723),
            modifier = Modifier.padding(vertical = 4.dp)
        )

        if (orders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No consumer reservations placed.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            orders.forEach { order ->
                ConsumerOrderRowItem(order, viewModel, t)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

// ------------------- DETAILED DISPLAY COMPONENTS -------------------

@Composable
fun SmartMatchingTicker(viewModel: MilkViewModel, t: (String) -> String) {
    val matchedSupplies by viewModel.prioritizedMatchedSupply.collectAsState()
    val demands by viewModel.allDemands.collectAsState()
    val orders by viewModel.allOrders.collectAsState()

    // Get active total demand required
    val totalDemandRequired = demands.filter { it.status == "ACTIVE" }.sumOf { it.neededLitres } +
            orders.filter { it.status == "RESERVED" }.sumOf { it.litresRequested }

    // Sort valid supplies (under 3 hours collect logs)
    val freshSupplies = matchedSupplies.filter { it.status == "ACCEPTED" || it.status == "PENDING" }

    if (freshSupplies.isNotEmpty() && totalDemandRequired > 0.0) {
        val oldestFresh = freshSupplies.first() // oldest collected = FIFO prioritized first

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFE3F2FD))
                .border(1.5.dp, Color(0xFF90CAF9), RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            Column {
                Text(
                    text = t("matching_header"),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1565C0),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
                Text(
                    text = String.format(t("oldest_milk_first"), oldestFresh.herderName, oldestFresh.litres),
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = Color(0xFF0D47A1),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun SupplyRowItem(item: SupplyListing, now: Long, t: (String) -> String) {
    val elapsed = now - item.timeCollected
    val limit = 3 * 60 * 60 * 1000L // 3 hours limit
    val remainingMs = limit - elapsed
    val isSpoiled = remainingMs <= 0 || item.status == "SPOILED"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStyleSolid
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (isSpoiled) "❌" else "🥛", fontSize = 24.sp, modifier = Modifier.padding(end = 8.dp))
                Column {
                    Text(
                        text = "${item.litres} L - ${item.herderName}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF3E2723)
                    )
                    Text(
                        text = "📍 ${item.location}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    
                    // Expiry timer
                    if (isSpoiled) {
                        Text(
                            text = t("spoiled"),
                            fontSize = 11.sp,
                            color = Color(0xFFC62828),
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        val minutesLeft = remainingMs / (60 * 1000)
                        val hr = minutesLeft / 60
                        val min = minutesLeft % 60
                        Text(
                            text = String.format(t("spoil_warning"), "${hr}h ${min}m"),
                            fontSize = 11.sp,
                            color = if (minutesLeft < 20) Color(0xFFC62828) else Color(0xFFE65100),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Sync Status Block
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Status badge
                val statusTextKey = when (item.status) {
                    "PENDING" -> "status_pending"
                    "ACCEPTED" -> "status_accepted"
                    "DECLINED" -> "status_declined"
                    else -> "spoiled"
                }

                val statusBadgeColor = when (item.status) {
                    "PENDING" -> Color(0xFFFFF3E0)
                    "ACCEPTED" -> Color(0xFFE8F5E9)
                    "DECLINED" -> Color(0xFFFEF2F2)
                    else -> Color(0xFFECEFF1)
                }

                val statusTextColor = when (item.status) {
                    "PENDING" -> Color(0xFFE65100)
                    "ACCEPTED" -> Color(0xFF2E7D32)
                    "DECLINED" -> Color(0xFFC62828)
                    else -> Color(0xFF37474F)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusBadgeColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = t(statusTextKey),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusTextColor
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                SyncStatusBadge(item.isSynced)
            }
        }
    }
}

@Composable
fun ManagerSupplyApprovalRowItem(
    item: SupplyListing,
    now: Long,
    viewModel: MilkViewModel,
    t: (String) -> String
) {
    val elapsed = now - item.timeCollected
    val limit = 3 * 60 * 60 * 1000L
    val remainingMs = limit - elapsed
    val isSpoiled = remainingMs <= 0 || item.status == "SPOILED"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .background(Color(0xFFFBFBFB))
            .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${item.herderName} (${item.litres} L)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E2E2E)
                )
                Text(text = "📍 " + item.location, fontSize = 11.sp, color = Color.Gray)
                
                if (isSpoiled) {
                    Text(
                        text = t("spoiled"),
                        fontSize = 11.sp,
                        color = Color(0xFFC62828),
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    val minutesLeft = remainingMs / (60 * 1000)
                    val hr = minutesLeft / 60
                    val min = minutesLeft % 60
                    
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (minutesLeft < 20) Color(0xFFFFEBEE) else Color(0xFFFFF3E0))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = String.format(t("spoil_warning"), "${hr}h ${min}m"),
                            fontSize = 10.sp,
                            color = if (minutesLeft < 20) Color(0xFFC62828) else Color(0xFFE65100),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                SyncStatusBadge(item.isSynced)
            }
        }

        // Action buttons: only show Accept/Decline if item is PENDING and not spoiled
        if (item.status == "PENDING" && !isSpoiled) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.acceptSupplyListing(item.id) },
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("accept_btn_${item.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("✓ " + t("status_accepted"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                OutlinedButton(
                    onClick = { viewModel.declineSupplyListing(item.id) },
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .testTag("decline_btn_${item.id}"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC62828))
                ) {
                    Text("✗ " + t("status_declined"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Display static status
            Spacer(modifier = Modifier.height(6.dp))
            val badgeText = if (isSpoiled) t("spoiled") else t("status_" + item.status.lowercase())
            Text(
                text = "Hali: $badgeText",
                fontSize = 11.sp,
                color = when (item.status) {
                    "ACCEPTED" -> Color(0xFF2E7D32)
                    "DECLINED" -> Color(0xFFC62828)
                    else -> Color.Gray
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ConsumerOrderRowItem(
    order: ConsumerOrder,
    viewModel: MilkViewModel,
    t: (String) -> String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStyleSolid
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🛍️", fontSize = 20.sp, modifier = Modifier.padding(end = 6.dp))
                    Column {
                        Text(
                            text = "${order.consumerName} (${order.litresRequested} L)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3E2723)
                        )
                        Text(
                            text = "Hali: " + t("order_status_" + order.status.lowercase()),
                            fontSize = 11.sp,
                            color = when (order.status) {
                                "RESERVED" -> Color(0xFFE65100)
                                "DELIVERED" -> Color(0xFF2E7D32)
                                else -> Color.Gray
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                SyncStatusBadge(order.isSynced)
            }

            // Deliver / Cancel options shown if RESERVED
            if (order.status == "RESERVED") {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.deliverConsumerOrder(order.id) },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(36.dp)
                            .testTag("deliver_btn_${order.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text("🤝 " + t("deliver_order_btn"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = { viewModel.cancelConsumerOrder(order.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .testTag("cancel_btn_${order.id}"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray)
                    ) {
                        Text(t("cancel_order_btn"), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsCard(label: String, value: String, subColor: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStyleSolid
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = subColor
            )
        }
    }
}

@Composable
fun SyncStatusBadge(isSynced: Boolean) {
    Box(
        modifier = Modifier
            .size(18.dp)
            .clip(CircleShape)
            .background(if (isSynced) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isSynced) "✓" else "⏳",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSynced) Color(0xFF2E7D32) else Color(0xFFE65100)
        )
    }
}

// Global visual style border to avoid generic UI slop
private val BorderStyleSolid = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0DB))

// Helper extension to scale small components
private fun Modifier.scaleModifier(scale: Float): Modifier = this.then(
    Modifier.padding(all = 2.dp)
)
