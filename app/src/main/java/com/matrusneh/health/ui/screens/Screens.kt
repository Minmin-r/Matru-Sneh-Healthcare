package com.matrusneh.health.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.matrusneh.health.viewmodel.HealthViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

// --- Shared Components ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleTopAppBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = Color.White,
            navigationIconContentColor = Color.White
        )
    )
}

// --- Splash Screen ---
@Composable
fun SplashScreen(navController: NavController, viewModel: HealthViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    
    LaunchedEffect(key1 = currentUser) {
        delay(2000)
        if (currentUser != null) {
            navController.navigate("home") { popUpTo("splash") { inclusive = true } }
        } else {
            navController.navigate("login") { popUpTo("splash") { inclusive = true } }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.Favorite,
                contentDescription = "Logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Matru-Sneh Health",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "ಮಾತೃ-ಸ್ನೇಹ",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

// --- Home Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: HealthViewModel) {
    val nextCheckup by viewModel.nextCheckup.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val todayNutrition by viewModel.todayNutrition.collectAsState()
    
    val currentWeek = remember(currentUser) {
        val lmp = currentUser?.lmpDateInMillis ?: 0L
        if (lmp == 0L) 0
        else {
            val diff = System.currentTimeMillis() - lmp
            (diff / (1000L * 60 * 60 * 24 * 7)).toInt()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Matru-Sneh Health", fontWeight = FontWeight.Bold, color = Color.White) },
                actions = {
                    IconButton(onClick = { navController.navigate("profile_edit") }) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Dashboard Summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pregnancy Week / ಗರ್ಭಧಾರಣೆಯ ವಾರ", fontSize = 16.sp)
                    Text("Week $currentWeek", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val checkupText = nextCheckup?.let {
                        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                        "Next ${it.type}: ${sdf.format(Date(it.dateInMillis))}"
                    } ?: "No upcoming checkups"
                    
                    Text(checkupText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalDrink, contentDescription = "Water", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hydration Tracker", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("${todayNutrition.waterGlasses} / 8 Glasses Today", color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        onClick = { viewModel.logWater() },
                        modifier = Modifier.background(MaterialTheme.colorScheme.primary, CircleShape)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Water", tint = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Services / ಸೇವೆಗಳು", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            // Grid of Actions
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                HomeCard(Modifier.weight(1f), "Kick Counter\n(ಮಗುವಿನ ಒದೆತ)", Icons.Default.DirectionsRun) { navController.navigate("kick_counter") }
                HomeCard(Modifier.weight(1f), "Nutrition\n(ಪೋಷಣೆ)", Icons.Default.LocalDining) { navController.navigate("nutrition") }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                HomeCard(Modifier.weight(1f), "Baby Growth\n(ಮಗುವಿನ ಬೆಳವಣಿಗೆ)", Icons.Default.ChildCare) { navController.navigate("baby_growth") }
                HomeCard(Modifier.weight(1f), "Checkups\n(ತಪಾಸಣೆ)", Icons.Default.CalendarMonth) { navController.navigate("checkup") }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                HomeCard(Modifier.weight(1f), "Reports\n(ವರದಿಗಳು)", Icons.Default.Assessment) { navController.navigate("reports") }
                HomeCard(Modifier.weight(1f), "Danger Signs\n(ಅಪಾಯದ ಚಿಹ್ನೆಗಳು)", Icons.Default.Warning, Color(0xFFD32F2F)) { navController.navigate("danger_signs") }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                HomeCard(Modifier.weight(1f), "Contraction Timer\n(ನೋವು ಟೈಮರ್)", Icons.Default.AccessTime) { navController.navigate("contraction_timer") }
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun HomeCard(modifier: Modifier = Modifier, title: String, icon: ImageVector, iconColor: Color = MaterialTheme.colorScheme.primary, onClick: () -> Unit) {
    Card(
        modifier = modifier
            .height(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, textAlign = TextAlign.Center, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

// --- Kick Counter Screen ---
@Composable
fun KickCounterScreen(navController: NavController, viewModel: HealthViewModel) {
    val kicksToday by viewModel.todayKicks.collectAsState()

    Scaffold(topBar = { SimpleTopAppBar("Kick Counter", onBack = { navController.popBackStack() }) }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Today's Kicks / ಇಂದಿನ ಒದೆತಗಳು", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(kicksToday.toString(), fontSize = 64.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            
            Spacer(modifier = Modifier.height(48.dp))

            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary)
                    .clickable { viewModel.addKick() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Baby Kicked!\nಮಗು ಒದ್ದಿದೆ!",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { viewModel.resetKicks() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("Reset History (ಹೊಸ ದಿನ)")
            }
        }
    }
}

// --- Nutrition Screen ---
@Composable
fun NutritionScreen(navController: NavController, viewModel: HealthViewModel) {
    val todayNutrition by viewModel.todayNutrition.collectAsState()

    Scaffold(topBar = { SimpleTopAppBar("Daily Nutrition", onBack = { navController.popBackStack() }) }) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Text("Have you eaten these today?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("ಇಂದು ನೀವು ಇವುಗಳನ್ನು ತಿಂದಿದ್ದೀರಾ?", fontSize = 18.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))

            NutritionCheckbox("Ragi (ರಾಗಿ) - For Iron", todayNutrition.ragi) { viewModel.updateNutrition(ragi = it) }
            NutritionCheckbox("Greens (ಸೊಪ್ಪು) - For Vitamins", todayNutrition.greens) { viewModel.updateNutrition(greens = it) }
            NutritionCheckbox("Pulses (ಕಾಳುಗಳು) - For Protein", todayNutrition.pulses) { viewModel.updateNutrition(pulses = it) }
            NutritionCheckbox("Milk (ಹಾಲು) - For Calcium", todayNutrition.milk) { viewModel.updateNutrition(milk = it) }
            NutritionCheckbox("Fruits (ಹಣ್ಣುಗಳು) - For Energy", todayNutrition.fruits) { viewModel.updateNutrition(fruits = it) }
            NutritionCheckbox("Eggs (ಮೊಟ್ಟೆ) - For Protein", todayNutrition.eggs) { viewModel.updateNutrition(eggs = it) }

            Spacer(modifier = Modifier.weight(1f))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Health Tip: Drink at least 8 glasses of water today.\nಆರೋಗ್ಯ ಸಲಹೆ: ದಿನಕ್ಕೆ ಕನಿಷ್ಠ ೮ ಲೋಟ ನೀರು ಕುಡಿಯಿರಿ.",
                    modifier = Modifier.padding(16.dp),
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun NutritionCheckbox(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.size(48.dp))
        Text(label, fontSize = 18.sp, modifier = Modifier.padding(start = 8.dp))
    }
}

// --- Baby Growth Screen ---
@Composable
fun BabyGrowthScreen(navController: NavController, viewModel: HealthViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    
    val currentWeek = remember(currentUser) {
        val lmp = currentUser?.lmpDateInMillis ?: 0L
        if (lmp == 0L) 0
        else {
            val diff = System.currentTimeMillis() - lmp
            (diff / (1000L * 60 * 60 * 24 * 7)).toInt()
        }
    }
    
    val (fruit, fruitKannada) = when (currentWeek) {
        in 0..4 -> "Poppy seed" to "ಗಸಗಸೆ"
        in 5..8 -> "Blueberry" to "ಬೆರಿಹಣ್ಣು"
        in 9..12 -> "Plum" to "ಪ್ಲಮ್"
        in 13..16 -> "Avocado" to "ಆವಕಾಡೊ"
        in 17..20 -> "Banana" to "ಬಾಳೆಹಣ್ಣು"
        in 21..24 -> "Cantaloupe" to "ಕರಬೂಜ"
        in 25..28 -> "Eggplant" to "ಬದನೆಕಾಯಿ"
        in 29..32 -> "Squash" to "ಕುಂಬಳಕಾಯಿ"
        in 33..36 -> "Papaya" to "ಪರಂಗಿ ಹಣ್ಣು"
        else -> "Watermelon" to "ಕಲ್ಲಂಗಡಿ"
    }

    Scaffold(topBar = { SimpleTopAppBar("Baby Growth", onBack = { navController.popBackStack() }) }) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Week $currentWeek", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            
            // Placeholder for Baby Illustration
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFF9C4)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ChildCare, contentDescription = null, tint = Color(0xFFFBC02D), modifier = Modifier.size(100.dp))
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "Your baby is the size of a $fruit.",
                fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            Text(
                "ನಿಮ್ಮ ಮಗು $fruitKannada ಗಾತ್ರದಲ್ಲಿದೆ.",
                fontSize = 18.sp, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Mother Care Tips / ತಾಯಿಯ ಆರೈಕೆ:", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• Rest well on your left side.\n• ಎಡಭಾಗಕ್ಕೆ ತಿರುಗಿ ಮಲಗಿ.")
                }
            }
        }
    }
}

// --- Danger Signs Screen ---
@Composable
fun DangerSignsScreen(navController: NavController, viewModel: HealthViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    var hasEmergency by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(topBar = { SimpleTopAppBar("Danger Signs", onBack = { navController.popBackStack() }) }) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Text("Select if you have any of these:", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("ನಿಮಗೆ ಈ ಲಕ್ಷಣಗಳಿದ್ದರೆ ಆಯ್ಕೆಮಾಡಿ:", fontSize = 18.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))

            val symptoms = listOf(
                "High swelling (ತೀವ್ರ ಊತ)",
                "Heavy bleeding (ಅತಿಯಾದ ರಕ್ತಸ್ರಾವ)",
                "Severe headache (ತೀವ್ರ ತಲೆನೋವು)",
                "Fever (ಜ್ವರ)",
                "Reduced baby movement (ಮಗುವಿನ ಚಲನೆ ಕಡಿಮೆ)"
            )

            symptoms.forEach { symptom ->
                var checked by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { 
                            checked = it 
                            hasEmergency = true // Any check triggers emergency
                        },
                        modifier = Modifier.size(48.dp)
                    )
                    Text(symptom, fontSize = 18.sp, modifier = Modifier.padding(start = 8.dp))
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (hasEmergency) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFD32F2F)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                        Text(
                            "EMERGENCY! / ತುರ್ತು!",
                            color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Visit nearest hospital immediately or contact ASHA worker.\nತಕ್ಷಣ ಹತ್ತಿರದ ಆಸ್ಪತ್ರೆಗೆ ಭೇಟಿ ನೀಡಿ ಅಥವಾ ಆಶಾ ಕಾರ್ಯಕರ್ತೆಯನ್ನು ಸಂಪರ್ಕಿಸಿ.",
                            color = Color.White, fontSize = 16.sp, textAlign = TextAlign.Center
                        )
                        val phone = currentUser?.emergencyContact
                        if (!phone.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                        data = android.net.Uri.parse("tel:$phone")
                                    }
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFFD32F2F))
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = "Call")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Call Emergency Contact")
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Checkup Screen ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckupScreen(navController: NavController, viewModel: HealthViewModel) {
    var selectedType by remember { mutableStateOf("Checkup") }
    var showSuccess by remember { mutableStateOf(false) }

    Scaffold(topBar = { SimpleTopAppBar("Reminders", onBack = { navController.popBackStack() }) }) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Text("Schedule Next Visit / ಮುಂದಿನ ಭೇಟಿಯನ್ನು ನಿಗದಿಪಡಿಸಿ", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                FilterChip(
                    selected = selectedType == "Checkup",
                    onClick = { selectedType = "Checkup" },
                    label = { Text("Check-up", fontSize = 18.sp) }
                )
                FilterChip(
                    selected = selectedType == "Vaccination",
                    onClick = { selectedType = "Vaccination" },
                    label = { Text("Vaccination", fontSize = 18.sp) }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    // For dummy MVP, we schedule it for tomorrow
                    val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
                    viewModel.scheduleCheckup(tomorrow, selectedType)
                    showSuccess = true
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Set for Tomorrow (ನಾಳೆ ನಿಗದಿಪಡಿಸಿ)", fontSize = 18.sp)
            }

            if (showSuccess) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Reminder Saved Successfully!\nಜ್ಞಾಪನೆಯನ್ನು ಯಶಸ್ವಿಯಾಗಿ ಉಳಿಸಲಾಗಿದೆ!",
                    color = Color(0xFF388E3C), fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// --- Reports Screen ---
@Composable
fun ReportsScreen(navController: NavController, viewModel: HealthViewModel) {
    val allKicks by viewModel.allKicks.collectAsState()
    val allCheckups by viewModel.allCheckups.collectAsState()

    Scaffold(topBar = { SimpleTopAppBar("Reports", onBack = { navController.popBackStack() }) }) { paddingValues ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            item {
                Text("Health Summary / ಆರೋಗ್ಯದ ಸಾರಾಂಶ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
            }
            item {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Kicks Recorded: ${allKicks.size}", fontSize = 18.sp)
                        Text("Upcoming Checkups: ${allCheckups.size}", fontSize = 18.sp)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
            item {
                Text("Recent Kicks / ಇತ್ತೀಚಿನ ಒದೆತಗಳು", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
            }
            items(allKicks.take(5)) { kick ->
                val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                Text(
                    "• ${sdf.format(Date(kick.timestamp))}",
                    fontSize = 16.sp, modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}
