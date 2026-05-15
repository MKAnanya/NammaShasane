package com.example.nammashasane

import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

data class Inscription(
    val id: String,
    val title: String,
    val locationName: String,
    val period: String,
    val king: String,
    val language: String,
    val script: String,
    val originalText: String,
    val translation: String,
    val significance: String,
    val imageUrl: String,
    val status: String = "safe"
)

enum class ViewState {
    SPLASH, LOGIN, REGISTER, MAP, STORY, TAG, REPORT, PROFILE, HISTORY
}

val HeritageGold = Color(0xFFC5A059)
val HeritageRed = Color(0xFF8B0000)
val StoneDark = Color(0xFF1A1A1A)
val ParchmentLight = Color(0xFFF4ECE1)
val ParchmentText = Color(0xFF2C241C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = HeritageGold,
                    background = Color.Black,
                    surface = StoneDark
                )
            ) {
                NammaShasaneApp()
            }
        }
    }
}

@Composable
fun NammaShasaneApp() {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    var currentView by remember { 
        mutableStateOf(ViewState.SPLASH) 
    }
    var selectedInscription by remember { mutableStateOf<Inscription?>(null) }

    val inscriptions = remember {
        mutableStateListOf(

            Inscription(
                id = "1",
                title = "Halebidu Hoysaleswara Temple Inscription",
                locationName = "Halebidu, Hassan",
                period = "12th Century CE",
                king = "Hoysala Vishnuvardhana",
                language = "Halegannada (Old Kannada)",
                script = "Medieval Kannada Script",
                originalText = "ಶ್ರೀ ಹೊಯ್ಸಳೇಶ್ವರಾಯ ನಮಃ...",
                translation = "Records grants and endowments made to the Hoysaleswara Temple.",
                significance = "Evidence of Hoysala temple patronage and administration in Dwarasamudra.",
                imageUrl = "halebidu_placeholder"
            ),

            Inscription(
                id = "2",
                title = "Badami Cave Temple Inscription",
                locationName = "Badami Cave Temple, Bagalkot",
                period = "578 CE",
                king = "Mangalesha",
                language = "Sanskrit / Old Kannada",
                script = "Old Chalukyan Script",
                originalText = "स्वस्ति श्री मंगलेशस्य...",
                translation = "Commemorates the dedication of the cave temple by Mangalesha.",
                significance = "Important early Chalukya inscription tied to Badami cave architecture.",
                imageUrl = "badami_placeholder"
            ),

            Inscription(
                id = "3",
                title = "Aihole Inscription (Aihole Prashasti)",
                locationName = "Meguti Jain Temple, Aihole",
                period = "634 CE",
                king = "Pulakeshin II",
                language = "Sanskrit",
                script = "Early Kannada-Telugu Script",
                originalText = "जयति सत्याश्रयः पृथ्वीवल्लभः...",
                translation = "Eulogy composed by Ravikirti praising Pulakeshin II and his victories.",
                significance = "One of the most important inscriptions for Chalukya history.",
                imageUrl = "aihole_placeholder"
            ),

            Inscription(
                id = "15",
                title = "Brahmagiri Ashokan Edict",
                locationName = "Brahmagiri, Chitradurga",
                period = "3rd Century BCE",
                king = "Ashoka the Great",
                language = "Prakrit",
                script = "Brahmi Script",
                originalText = "𑀤𑀾𑀯𑀸𑀦𑀁𑀧𑀺𑀬𑁂𑀦 𑀧𑀺𑀬𑀤𑀲𑀺𑀦𑀸 𑀮𑀸𑀚𑀺𑀦𑀸...",
                translation = "Exhorts officials to serve the people and promote Dhamma.",
                significance = "The earliest known written document in Karnataka and a key Mauryan artifact.",
                imageUrl = "brahmagiri_placeholder"
            ),

            Inscription(
                id = "16",
                title = "Kolaramma Tamil Inscription",
                locationName = "Kolaramma Temple, Kolar",
                period = "11th Century CE",
                king = "Rajendra Chola I",
                language = "Tamil",
                script = "Grantha / Tamil Script",
                originalText = "திருமகள் போல பெருநிலச் செல்வியும்...",
                translation = "Records victories of the Chola king and grants to the Goddess Durga.",
                significance = "Highlights Chola influence and administration in eastern Karnataka.",
                imageUrl = "kolaramma_tamil_placeholder"
            ),

            Inscription(
                id = "4",
                title = "Shravanabelagola Jain Inscription",
                locationName = "Shravanabelagola, Hassan",
                period = "c. 650–1100 CE",
                king = "Western Ganga Dynasty Patrons",
                language = "Kannada / Sanskrit",
                script = "Ganga-Kannada Script",
                originalText = "श्री गोम्मटेश्वराय नमः...",
                translation = "Records Jain donations, monks, and religious patronage.",
                significance = "Major epigraphic source for Jain heritage in Karnataka.",
                imageUrl = "shravanabelagola_placeholder"
            ),

            Inscription(
                id = "5",
                title = "Belur Chennakeshava Temple Inscription",
                locationName = "Belur, Hassan",
                period = "1117 CE",
                king = "Hoysala Vishnuvardhana",
                language = "Halegannada",
                script = "Hoysala Kannada Script",
                originalText = "ಶ್ರೀ ಚೆನ್ನಕೇಶವ ದೇವಾಲಯ ಸಮರ್ಪಿತಂ...",
                translation = "Commemorates the consecration of Chennakeshava Temple.",
                significance = "Documents Hoysala temple building and royal patronage.",
                imageUrl = "belur_placeholder"
            ),

            Inscription(
                id = "6",
                title = "Mahakuta Pillar Inscription",
                locationName = "Mahakuta, Bagalkot",
                period = "c. 595–602 CE",
                king = "Mangalesha",
                language = "Sanskrit",
                script = "Old Kannada Script",
                originalText = "स्वस्ति श्री पृथ्वीवल्लभ...",
                translation = "Genealogical record praising the Early Chalukyas.",
                significance = "Key source for Early Chalukya dynasty chronology.",
                imageUrl = "mahakuta_placeholder"
            ),

            Inscription(
                id = "7",
                title = "Lakkundi Temple Inscription",
                locationName = "Lakkundi, Gadag",
                period = "11th Century CE",
                king = "Western Chalukyas of Kalyani",
                language = "Kannada",
                script = "Kalyani Chalukya Script",
                originalText = "ಶ್ರೀ ತ್ರಿಭುವನಮಲ್ಲ ದೇವರ ಶಾಸನ...",
                translation = "Records grants to temples and civic institutions.",
                significance = "Reflects prosperity of Western Chalukya Karnataka.",
                imageUrl = "lakkundi_placeholder"
            ),

            Inscription(
                id = "8",
                title = "Hampi Virupaksha Temple Inscription",
                locationName = "Virupaksha Temple, Hampi",
                period = "14th Century CE",
                king = "Harihara I / Early Vijayanagara",
                language = "Kannada",
                script = "Vijayanagara Kannada Script",
                originalText = "ಶ್ರೀ ವಿರೂಪಾಕ್ಷಾಯ ನಮಃ...",
                translation = "Records grants made to Virupaksha Temple.",
                significance = "Important source for early Vijayanagara state formation.",
                imageUrl = "hampi_placeholder",
                status = "at-risk"
            ),

            Inscription(
                id = "9",
                title = "Pattadakal Temple Records",
                locationName = "Pattadakal, Bagalkot",
                period = "8th Century CE",
                king = "Vikramaditya II / Early Chalukyas",
                language = "Sanskrit / Old Kannada",
                script = "Old Chalukyan Script",
                originalText = "स्वस्ति श्री विक्रमादित्यदेवस्य...",
                translation = "Temple inscriptions commemorating Chalukyan patronage and victories.",
                significance = "Important evidence of Early Chalukya temple architecture and royal patronage.",
                imageUrl = "pattadakal_placeholder"
            ),

            Inscription(
                id = "10",
                title = "Talakadu Panchalinga Record",
                locationName = "Talakadu, Mysuru",
                period = "10th–11th Century CE",
                king = "Western Ganga / Chola Period",
                language = "Kannada / Tamil",
                script = "Ganga-Chola Script",
                originalText = "ಶ್ರೀ ಪಂಚಲಿಂಗೇಶ್ವರಾಯ ನಮಃ...",
                translation = "Records grants and temple endowments in Talakadu.",
                significance = "Documents Talakadu’s role as a major medieval religious center.",
                imageUrl = "talakadu_placeholder"
            ),

            Inscription(
                id = "11",
                title = "Banavasi Madhukeshwara Record",
                locationName = "Banavasi, Uttara Kannada",
                period = "4th–6th Century CE",
                king = "Kadamba Dynasty",
                language = "Halegannada",
                script = "Kadamba Script",
                originalText = "स्वस्ति श्री मधुकेश्वरदेवाय...",
                translation = "Records religious grants associated with Banavasi.",
                significance = "Banavasi was one of Karnataka’s earliest capitals under the Kadambas.",
                imageUrl = "banavasi_placeholder"
            ),

            Inscription(
                id = "12",
                title = "Somanathapura Temple Inscription",
                locationName = "Somanathapura, Mysuru",
                period = "1268 CE",
                king = "Hoysala Narasimha III",
                language = "Kannada",
                script = "Hoysala Kannada Script",
                originalText = "ಶ್ರೀ ಕೇಶವ ದೇವಾಲಯ ಸಮರ್ಪಿತಂ...",
                translation = "Commemorates the construction of the Keshava Temple.",
                significance = "Documents late Hoysala architecture and temple patronage.",
                imageUrl = "somanathapura_placeholder"
            ),

            Inscription(
                id = "13",
                title = "Mysore Palace Archival Record",
                locationName = "Mysuru",
                period = "19th–20th Century CE",
                king = "Wodeyar Dynasty",
                language = "Modern Kannada",
                script = "Modern Kannada Script",
                originalText = "ಶ್ರೀ ವಡಯಾರ್ ಮಹಾರಾಜಾಧಿರಾಜಸ್ಯ...",
                translation = "Documents royal construction and administration under the Mysore Wodeyars.",
                significance = "Represents modern royal heritage of Karnataka.",
                imageUrl = "mysorepalace_placeholder"
            ),

            Inscription(
                id = "14",
                title = "Kolaramma Temple Inscription",
                locationName = "Kolar",
                period = "10th Century CE",
                king = "Chola Influence / Local Chiefs",
                language = "Tamil / Kannada",
                script = "Tamil-Grantha Script",
                originalText = "स्वस्ति श्री कोलارम्मदेव्यै नमः...",
                translation = "Records temple grants and renovations.",
                significance = "Shows Chola-era influence in eastern Karnataka.",
                imageUrl = "kolaramma_placeholder"
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (currentView) {
            ViewState.SPLASH -> SplashScreen {
                currentView = if (auth.currentUser != null) ViewState.MAP else ViewState.LOGIN
            }

            ViewState.LOGIN -> LoginScreen(
                onLoginSuccess = { 
                    currentView = ViewState.MAP 
                },
                onNavigateToRegister = { currentView = ViewState.REGISTER }
            )

            ViewState.REGISTER -> RegisterScreen(
                onRegisterSuccess = { 
                    currentView = ViewState.MAP 
                },
                onBackToLogin = { currentView = ViewState.LOGIN }
            )

            ViewState.MAP -> MapScreen(
                inscriptions = inscriptions,
                onSelect = {
                    selectedInscription = it
                    currentView = ViewState.STORY
                },
                onAdd = {
                    currentView = ViewState.TAG
                },
                onProfile = {
                    currentView = ViewState.PROFILE
                },
                onHistory = {
                    currentView = ViewState.HISTORY
                },
                onDiscoverNearby = {
                    val extraSites = listOf(
                        Inscription(
                            id = "100",
                            title = "Talagunda Pillar Inscription",
                            locationName = "Shikaripura, Shivamogga",
                            period = "c. 450 CE",
                            king = "Shantivarma / Kadamba Dynasty",
                            language = "Sanskrit",
                            script = "Box-headed Kadamba Script",
                            originalText = "स्वस्ति विजय शिव...",
                            translation = "Detailed genealogy of the Kadamba kings and the origin of the dynasty.",
                            significance = "One of the earliest and most important Sanskrit inscriptions in Karnataka.",
                            imageUrl = "talagunda_placeholder"
                        ),
                        Inscription(
                            id = "101",
                            title = "Halmidi Shasana (The First Kannada Record)",
                            locationName = "Halmidi, Hassan",
                            period = "c. 450 CE",
                            king = "Kakusthavarma / Kadamba Dynasty",
                            language = "Halegannada",
                            script = "Old Kannada Script",
                            originalText = "ಶ್ರೀಮತ್ ಕದಂಬಪನ್...",
                            translation = "Records a land grant and tax exemptions to a person named Vijaya.",
                            significance = "The earliest known Kannada inscription, proving the language's antiquity.",
                            imageUrl = "halmidi_placeholder"
                        )
                    )
                    extraSites.forEach { site ->
                        if (inscriptions.none { it.title == site.title }) {
                            inscriptions.add(site)
                        }
                    }
                }
            )

            ViewState.STORY -> selectedInscription?.let {
                StoryScreen(
                    inscription = it,
                    onBack = { currentView = ViewState.MAP },
                    onReport = { currentView = ViewState.REPORT }
                )
            }

            ViewState.REPORT -> selectedInscription?.let {
                ReportScreen(
                    inscription = it,
                    onBack = { currentView = ViewState.STORY },
                    onComplete = { currentView = ViewState.MAP }
                )
            }

            ViewState.TAG -> TagScreen(
                onBack = { currentView = ViewState.MAP },
                onSave = { 
                    try {
                        val newId = (inscriptions.maxOfOrNull { it.id.toInt() } ?: 0) + 1
                        val newDiscovery = Inscription(
                            id = newId.toString(),
                            title = "New Discovery: Multilingual Script",
                            locationName = "Current Location",
                            period = "Waiting for analysis...",
                            king = "Analyzing Patron...",
                            language = "Detected: Ancient Script Mixture",
                            script = "Brahmi / Tigalari / Grantha Influence",
                            originalText = "Decoding symbols...",
                            translation = "Translation will appear here...",
                            significance = "You have discovered a piece of history containing ancient multilingual scripts! Our experts are analyzing the cross-cultural connections.",
                            imageUrl = "https://example.com/captured.jpg"
                        )
                        inscriptions.add(0, newDiscovery)
                        selectedInscription = newDiscovery
                        currentView = ViewState.STORY
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error saving discovery: ${e.message}", Toast.LENGTH_LONG).show()
                        currentView = ViewState.MAP
                    }
                }
            )

            ViewState.HISTORY -> HistoryScreen(
                inscriptions = inscriptions.filter { it.id.toInt() > 14 },
                onSelect = {
                    selectedInscription = it
                    currentView = ViewState.STORY
                },
                onBack = { currentView = ViewState.MAP },
                onAdd = { currentView = ViewState.TAG },
                onProfile = { currentView = ViewState.PROFILE }
            )

            ViewState.PROFILE -> ProfileScreen(
                onLogout = {
                    auth.signOut()
                    currentView = ViewState.LOGIN
                },
                onBack = { currentView = ViewState.MAP },
                onAdd = { currentView = ViewState.TAG },
                onHistory = { currentView = ViewState.HISTORY }
            )
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit, onNavigateToRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = androidx.compose.ui.platform.LocalContext.current
    val auth = FirebaseAuth.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = HeritageGold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Welcome Back",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = HeritageGold
        )

        Text(
            "Login to explore Karnataka's heritage",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(48.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = HeritageGold,
                focusedLabelColor = HeritageGold,
                unfocusedTextColor = Color.White,
                focusedTextColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = HeritageGold,
                focusedLabelColor = HeritageGold,
                unfocusedTextColor = Color.White,
                focusedTextColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { 
                if (email.isNotEmpty() && password.isNotEmpty()) {
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                onLoginSuccess(email)
                            } else {
                                Toast.makeText(context, "Login Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                } else {
                    Toast.makeText(context, "Please enter email and password", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HeritageGold),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Login", fontSize = 18.sp, color = StoneDark, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = onNavigateToRegister) {
            Text("New user? Create an account", color = Color.Gray)
        }
    }
}

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onBackToLogin: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Female") }
    var dob by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackToLogin) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = HeritageGold)
            }
            Text(
                "Create Account",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = HeritageGold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        RegisterField(value = name, onValueChange = { name = it }, label = "Full Name")
        RegisterField(value = phone, onValueChange = { phone = it }, label = "Phone Number")
        RegisterField(value = email, onValueChange = { email = it }, label = "Email Address")
        RegisterField(value = password, onValueChange = { password = it }, label = "Password", isPassword = true)
        RegisterField(value = dob, onValueChange = { dob = it }, label = "Date of Birth (DD/MM/YYYY)")
        RegisterField(value = address, onValueChange = { address = it }, label = "Address", singleLine = false)

        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text("Gender", color = HeritageGold, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = gender == "Male", onClick = { gender = "Male" }, colors = RadioButtonDefaults.colors(selectedColor = HeritageGold))
                Text("Male", color = Color.White)
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(selected = gender == "Female", onClick = { gender = "Female" }, colors = RadioButtonDefaults.colors(selectedColor = HeritageGold))
                Text("Female", color = Color.White)
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(selected = gender == "Other", onClick = { gender = "Other" }, colors = RadioButtonDefaults.colors(selectedColor = HeritageGold))
                Text("Other", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (email.isNotEmpty() && password.isNotEmpty()) {
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val userId = auth.currentUser?.uid
                                if (userId != null) {
                                    val userMap = hashMapOf(
                                        "name" to name,
                                        "phone" to phone,
                                        "email" to email,
                                        "gender" to gender,
                                        "dob" to dob,
                                        "address" to address
                                    )
                                    db.collection("users").document(userId).set(userMap)
                                        .addOnSuccessListener {
                                            onRegisterSuccess()
                                        }
                                        .addOnFailureListener { e ->
                                            Toast.makeText(context, "Error saving data: ${e.message}", Toast.LENGTH_LONG).show()
                                        }
                                }
                            } else {
                                Toast.makeText(context, "Registration Failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                } else {
                    Toast.makeText(context, "Email and Password are required", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = HeritageGold),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Register", fontSize = 18.sp, color = StoneDark, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun RegisterField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        singleLine = singleLine,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HeritageGold,
            focusedLabelColor = HeritageGold,
            unfocusedTextColor = Color.White,
            focusedTextColor = Color.White,
            unfocusedLabelColor = Color.Gray,
            unfocusedBorderColor = Color.Gray
        )
    )
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(800)
        onTimeout()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(100.dp), tint = HeritageGold)
        Spacer(modifier = Modifier.height(16.dp))
        Text("ನಮ್ಮ ಶಾಸನ", fontSize = 42.sp, color = HeritageGold, fontWeight = FontWeight.Bold)
        Text("Namma-Shasane", fontSize = 18.sp, color = Color.Gray, fontStyle = FontStyle.Italic)
    }
}

@Composable
fun MapScreen(
    inscriptions: List<Inscription>,
    onSelect: (Inscription) -> Unit,
    onAdd: () -> Unit,
    onProfile: () -> Unit,
    onHistory: () -> Unit,
    onDiscoverNearby: () -> Unit
) {
    Scaffold(
        bottomBar = {
            BottomNavBar(
                current = "map", 
                onAdd = onAdd, 
                onProfile = onProfile,
                onHistory = onHistory
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            item {
                val auth = FirebaseAuth.getInstance()
                val db = FirebaseFirestore.getInstance()
                var userName by remember { mutableStateOf("Explorer") }
                
                LaunchedEffect(auth.currentUser?.uid) {
                    auth.currentUser?.uid?.let { uid ->
                        db.collection("users").document(uid).get()
                            .addOnSuccessListener { doc ->
                                userName = doc.getString("name") ?: auth.currentUser?.email?.substringBefore("@") ?: "Explorer"
                            }
                    }
                }
                
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Namaste, $userName",
                        fontSize = 18.sp,
                        color = Color.Gray
                    )
                    Text(
                        "Heritage Trail",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = HeritageGold
                    )
                }
            }

            items(inscriptions) { ins ->
                InscriptionCard(ins) {
                    onSelect(ins)
                }
            }

            item {
                Button(
                    onClick = onDiscoverNearby,
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = HeritageGold)
                ) {
                    Text("Explore Nearby Heritage", color = StoneDark)
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun InscriptionCard(ins: Inscription, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = StoneDark),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                if (ins.imageUrl.contains("placeholder")) {
                    Icon(Icons.Default.History, contentDescription = null, tint = HeritageGold)
                } else {
                    AsyncImage(
                        model = ins.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Column(
                modifier = Modifier.padding(start = 16.dp)
            ) {
                Text(ins.title, color = Color.White, fontWeight = FontWeight.Bold)
                Text(ins.locationName, color = Color.Gray)

                if (ins.status != "safe") {
                    Text(
                        ins.status.uppercase(),
                        color = HeritageRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun StoryScreen(
    inscription: Inscription,
    onBack: () -> Unit,
    onReport: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Box {
            AsyncImage(
                model = inscription.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentScale = ContentScale.Crop
            )

            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Color.White)
            }
        }

        Column(
            modifier = Modifier
                .background(ParchmentLight)
                .padding(24.dp)
        ) {
            Text(inscription.title, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = ParchmentText)
            Text(inscription.period, color = Color.Gray, fontStyle = FontStyle.Italic)
            Text("Patron: ${inscription.king}", color = ParchmentText, fontWeight = FontWeight.Medium)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row {
                Text("Language: ", fontWeight = FontWeight.Bold, color = ParchmentText)
                Text(inscription.language, color = ParchmentText)
            }
            Row {
                Text("Script: ", fontWeight = FontWeight.Bold, color = ParchmentText)
                Text(inscription.script, color = ParchmentText)
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Historical Significance", fontWeight = FontWeight.Bold, color = HeritageRed, fontSize = 18.sp)
            Text(inscription.significance, color = ParchmentText)

            Spacer(modifier = Modifier.height(16.dp))

            Text("Original Text", fontWeight = FontWeight.Bold)
            Text(inscription.originalText, color = ParchmentText)

            Spacer(modifier = Modifier.height(16.dp))

            Text("Translation", fontWeight = FontWeight.Bold)
            Text(inscription.translation, color = ParchmentText)

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onReport,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = HeritageRed)
            ) {
                Icon(Icons.Default.Shield, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Report Damage")
            }
        }
    }
}

@Composable
fun TagScreen(onBack: () -> Unit, onSave: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            context.checkSelfPermission(android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var isScanning by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            Toast.makeText(context, "Camera Permission Granted", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Camera Permission Denied", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            isScanning = true
        }
    }

    if (isScanning) {
        LaunchedEffect(Unit) {
            delay(2000)
            Toast.makeText(context, "Inscription Decoded!", Toast.LENGTH_SHORT).show()
            onSave()
        }
        Column(
            modifier = Modifier.fillMaxSize().background(Color.Black),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(color = HeritageGold)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Decoding Heritage...", color = HeritageGold, fontSize = 20.sp)
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                if (hasCameraPermission) Icons.Default.CameraAlt else Icons.Default.Shield,
                contentDescription = null,
                tint = HeritageGold,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                if (hasCameraPermission) "Ready to Scan" else "Camera Access Required",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                if (hasCameraPermission) 
                    "Scan a new stone inscription to decode it." 
                else 
                    "To tag discoveries, we need access to your camera.",
                textAlign = TextAlign.Center,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (hasCameraPermission) {
                        cameraLauncher.launch(null)
                    } else {
                        permissionLauncher.launch(android.Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HeritageGold),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (hasCameraPermission) "Open Scanner" else "Grant Permission",
                    color = StoneDark,
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(onClick = onBack) {
                Text("Back to Map", color = Color.Gray)
            }
        }
    }
}

@Composable
fun ReportScreen(
    inscription: Inscription,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Default.ArrowBack, contentDescription = null)
        }

        Text("Reporting damage for ${inscription.title}")

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("What is happening to the stone?") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Preservation Alert")
        }
    }
}

@Composable
fun BottomNavBar(
    current: String, 
    onAdd: () -> Unit, 
    onProfile: () -> Unit,
    onHistory: () -> Unit
) {
    NavigationBar(containerColor = StoneDark) {
        NavigationBarItem(
            selected = current == "map",
            onClick = {},
            icon = {
                Icon(Icons.Default.Map, contentDescription = null)
            }
        )

        NavigationBarItem(
            selected = current == "history",
            onClick = onHistory,
            icon = {
                Icon(Icons.Default.History, contentDescription = null)
            }
        )

        NavigationBarItem(
            selected = false,
            onClick = onAdd,
            icon = {
                Icon(Icons.Default.AddAPhoto, contentDescription = null)
            }
        )

        NavigationBarItem(
            selected = current == "profile",
            onClick = onProfile,
            icon = {
                Icon(Icons.Default.Person, contentDescription = null)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    inscriptions: List<Inscription>,
    onSelect: (Inscription) -> Unit,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onProfile: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Discovery History", color = HeritageGold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = HeritageGold)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Black)
            )
        },
        bottomBar = {
            BottomNavBar(
                current = "history",
                onAdd = onAdd,
                onProfile = onProfile,
                onHistory = {}
            )
        }
    ) { padding ->
        if (inscriptions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No discoveries yet. Start scanning!", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(inscriptions) { ins ->
                    InscriptionCard(ins) { onSelect(ins) }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(onLogout: () -> Unit, onBack: () -> Unit, onAdd: () -> Unit, onHistory: () -> Unit) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val userId = auth.currentUser?.uid
    
    var name by remember { mutableStateOf("Loading...") }
    var phone by remember { mutableStateOf("Loading...") }
    var email by remember { mutableStateOf(auth.currentUser?.email ?: "N/A") }
    var gender by remember { mutableStateOf("Loading...") }
    var dob by remember { mutableStateOf("Loading...") }
    var address by remember { mutableStateOf("Loading...") }

    LaunchedEffect(userId) {
        if (userId != null) {
            db.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    if (document != null && document.exists()) {
                        name = document.getString("name") ?: "Explorer"
                        phone = document.getString("phone") ?: "N/A"
                        gender = document.getString("gender") ?: "N/A"
                        dob = document.getString("dob") ?: "N/A"
                        address = document.getString("address") ?: "N/A"
                    } else {
                        // If document doesn't exist, use fallbacks
                        name = auth.currentUser?.email?.substringBefore("@") ?: "Explorer"
                        phone = "Not provided"
                        gender = "Not provided"
                        dob = "Not provided"
                        address = "Not provided"
                    }
                }
                .addOnFailureListener { e ->
                    // Handle failure (e.g. no permission)
                    name = "Error loading data"
                    address = e.message ?: "Unknown error"
                }
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                current = "profile",
                onAdd = onAdd,
                onProfile = {},
                onHistory = onHistory
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Icon(
            Icons.Default.Person,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = HeritageGold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text("User Profile", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = HeritageGold)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        ProfileItem(label = "Full Name", value = name)
        ProfileItem(label = "Phone Number", value = phone)
        ProfileItem(label = "Email Address", value = email)
        ProfileItem(label = "Gender", value = gender)
        ProfileItem(label = "Date of Birth", value = dob)
        ProfileItem(label = "Address", value = address)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = HeritageRed)
        ) {
            Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
        }
        
        TextButton(onClick = onBack) {
            Text("Back to Map", color = Color.Gray)
        }
    }
}
}

@Composable
fun ProfileItem(label: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(StoneDark, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(label, color = HeritageGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 16.sp)
    }
}
