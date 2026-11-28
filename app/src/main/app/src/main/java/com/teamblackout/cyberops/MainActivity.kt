package com.teamblackout.cyberops

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF05060D)
private val Panel = Color(0xFF0B0F1E)
private val Cyan = Color(0xFF00F0FF)
private val Pink = Color(0xFFFF2BD6)
private val Green = Color(0xFF39FF14)
private const val ADMIN_PASS = "blackout2026"

data class Post(val title: String, val body: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Cyan, background = Bg, surface = Panel)) {
                App()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    var tab by remember { mutableStateOf(0) }
    var isAdmin by remember { mutableStateOf(false) }
    val posts = remember {
        mutableStateListOf(
            Post("Welcome to Team Blackout", "Our new home for security news and services."),
            Post("Threat Brief", "Stay patched, enable MFA, monitor your logs.")
        )
    }
    val tabs = listOf("Home", "Services", "Posts", "Admin")

    Scaffold(
        containerColor = Bg,
        topBar = {
            TopAppBar(
                title = { Text("BLACKOUT//OPS", color = Cyan, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg)
            )
        },
        bottomBar = {
            Column {
                NavigationBar(containerColor = Panel) {
                    tabs.forEachIndexed { i, t ->
                        NavigationBarItem(
                            selected = tab == i, onClick = { tab = i },
                            icon = { Text(if (tab == i) "●" else "○", color = if (tab == i) Pink else Cyan) },
                            label = { Text(t, color = Cyan, fontSize = 11.sp) }
                        )
                    }
                }
                Text(
                    "All rights reserved 2026 • Team Blackout Cyber Ops",
                    color = Pink, fontSize = 11.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().background(Bg).padding(8.dp)
                )
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize().padding(16.dp)) {
            when (tab) {
                0 -> Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                    Text("TEAM BLACKOUT", color = Pink, fontSize = 34.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    Text("> Cyber Ops. Defend. Detect. Respond._", color = Green, fontFamily = FontFamily.Monospace)
                }
                1 -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listOf(
                        Post("Penetration Testing", "Authorized assessments of apps and networks."),
                        Post("Threat Monitoring", "24/7 detection and incident response."),
                        Post("Security Training", "Awareness and hands-on workshops.")
                    )) { NeonCard(it) }
                }
                2 -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(posts) { p -> NeonCard(p) { if (isAdmin) TextButton({ posts.remove(p) }) { Text("Delete", color = Pink) } } }
                }
                3 -> AdminScreen(isAdmin, { isAdmin = it }, { posts.add(0, it) })
            }
        }
    }
}

@Composable
fun NeonCard(p: Post, extra: @Composable () -> Unit = {}) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        border = BorderStroke(1.dp, Cyan), modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(p.title, color = Green, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(6.dp))
            Text(p.body, color = Color(0xFFD6E4FF))
            extra()
        }
    }
}

@Composable
fun AdminScreen(isAdmin: Boolean, setAdmin: (Boolean) -> Unit, addPost: (Post) -> Unit) {
    var pass by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!isAdmin) {
            Text("Administrator Access", color = Cyan, fontSize = 20.sp)
            OutlinedTextField(pass, { pass = it }, label = { Text("Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (error) Text("Access denied", color = Pink)
            Button({ if (pass == ADMIN_PASS) { setAdmin(true); error = false } else error = true }) { Text("Login") }
        } else {
            Text("Publish a Post", color = Cyan, fontSize = 20.sp)
            OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(body, { body = it }, label = { Text("Content") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button({ if (title.isNotBlank() && body.isNotBlank()) { addPost(Post(title, body)); title = ""; body = "" } }) { Text("Publish") }
                OutlinedButton({ setAdmin(false); pass = "" }) { Text("Logout") }
            }
        }
    }
}
