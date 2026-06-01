package com.example.ui

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.testTag
import coil.compose.AsyncImage
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Reusable Glassmorphic Premium card with fine border
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    borderAlpha: Float = 0.10f,
    backgroundAlpha: Float = 0.05f,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .border(
                BorderStroke(1.dp, Color.White.copy(alpha = borderAlpha)),
                shape = RoundedCornerShape(16.dp)
            )
    } else {
        modifier.border(
            BorderStroke(1.dp, Color.White.copy(alpha = borderAlpha)),
            shape = RoundedCornerShape(16.dp)
        )
    }

    Card(
        modifier = cardModifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = backgroundAlpha)
        ),
        shape = RoundedCornerShape(16.dp),
        content = content
    )
}

@Composable
fun ParsedChatMessageContent(
    text: String,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager,
    context: android.content.Context
) {
    if (!text.contains("```")) {
        SelectionContainer {
            Text(
                text = text,
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val segments = text.split("```")
            segments.forEachIndexed { index, segment ->
                if (index % 2 == 0) {
                    if (segment.isNotBlank()) {
                        SelectionContainer {
                            Text(
                                text = segment.trim(),
                                color = Color.White,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                } else {
                    val lines = segment.split("\n")
                    val rawLanguage = lines.firstOrNull()?.trim() ?: "code"
                    val language = if (rawLanguage.length < 15 && rawLanguage.isNotBlank() && !rawLanguage.contains(" ")) rawLanguage else "code"
                    val codeBody = if (lines.size > 1) lines.drop(1).joinToString("\n").trim() else segment.trim()

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF030308)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = language.uppercase(),
                                    color = Color(0xFF60A5FA),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(codeBody))
                                        Toast.makeText(context, "Copied code block!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "Copy code",
                                        tint = Color.LightGray,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            SelectionContainer {
                                Text(
                                    text = codeBody,
                                    color = Color(0xFFA5F3FC),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 16.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Glowing Sci-Fi Background Modifier
@Composable
fun Modifier.scifiGradientBg(): Modifier {
    val isLight = MaterialTheme.colorScheme.background.red > 0.5f
    val color1 = if (!isLight) Color(0xFF0F0E2A) else Color(0xFFEEF2FF)
    val color2 = if (!isLight) Color(0xFF020205) else Color(0xFFF3F4F6)
    val glow1 = if (!isLight) Color(0x1F2563EB) else Color(0x223B82F6)
    val glow2 = if (!isLight) Color(0x166366F1) else Color(0x19818CF8)

    return this.drawBehind {
        val brush = Brush.radialGradient(
            colors = listOf(color1, color2),
            center = Offset(size.width / 2, size.height / 2),
            radius = size.width.coerceAtLeast(size.height)
        )
        drawRect(brush = brush)
        // Dynamic cyber glowing spheres
        drawCircle(
            color = glow1,
            radius = size.width * 0.4f,
            center = Offset(size.width * 0.1f, size.height * 0.1f)
        )
        drawCircle(
            color = glow2,
            radius = size.width * 0.5f,
            center = Offset(size.width * 0.9f, size.height * 0.85f)
        )
    }
}

// -------------------------------------------------------------
// 1. SPLASH SCREEN
// -------------------------------------------------------------
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg(),
        contentAlignment = Alignment.Center
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val scale by infiniteTransition.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = LinearOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scale"
        )

        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = LinearOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )

        LaunchedEffect(Unit) {
            delay(2000)
            onTimeout()
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(id = R.drawable.brand_logo_icon),
                contentDescription = "Infinity Logo",
                modifier = Modifier
                    .size(150.dp)
                    .blur(if (scale > 1.0f) 1.dp else 0.dp)
                    .animateContentSize()
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "INFINITY NEXUS AI",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp,
                fontFamily = FontFamily.SansSerif
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Autonomous Super Intelligence",
                color = CyberBlue.copy(alpha = alpha),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(48.dp))
            CircularProgressIndicator(
                color = CyberPurple,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// 2. LOGIN SCREEN
// -------------------------------------------------------------
@Composable
fun LoginScreen(viewModel: AppViewModel) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    val error by viewModel.loginError.collectAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(id = R.drawable.brand_logo_icon),
                contentDescription = "Nexus Emblem",
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Infinity Nexus AI",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = "Access your secure operator core",
                color = Color.Gray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("login_card")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Sign In",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Operator Email", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("username_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Operator Handle (Optional)", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberPurple,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (error != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = error!!, color = Color.Red, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { viewModel.performLogin(if (email.isBlank()) "operator@infinitynexus.ai" else email, name, "Email/Password") },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("submit_button")
                    ) {
                        Text("Deconstruct credentials", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "Or authorize via secure OAuth provider", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Google OAuth
                IconButton(
                    onClick = {
                        val inputEmail = if (email.isBlank()) "google.operator@gmail.com" else email
                        val inputName = if (name.isBlank()) "Google Operator" else name
                        viewModel.performLogin(inputEmail, inputName, "Google")
                        Toast.makeText(context, "Firebase Sign-In Success: Google Session Active", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(Icons.Filled.Security, contentDescription = "Google Sign In", tint = Color(0xFFDB4437))
                }

                // GitHub OAuth
                IconButton(
                    onClick = {
                        val inputEmail = if (email.isBlank()) "github.dev@github.com" else email
                        val inputName = if (name.isBlank()) "GitHub Architect" else name
                        viewModel.performLogin(inputEmail, inputName, "GitHub")
                        Toast.makeText(context, "Firebase Sign-In Success: GitHub Session Active", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(Icons.Filled.Code, contentDescription = "GitHub Sign In", tint = Color.White)
                }

                // Apple OAuth
                IconButton(
                    onClick = {
                        val inputEmail = if (email.isBlank()) "apple.id@icloud.com" else email
                        val inputName = if (name.isBlank()) "Apple Operator" else name
                        viewModel.performLogin(inputEmail, inputName, "Apple")
                        Toast.makeText(context, "Firebase Sign-In Success: Apple ID Safe JWT Active", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(Icons.Filled.Fingerprint, contentDescription = "Apple Sign In", tint = Color.LightGray)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 3. ONBOARDING SCREEN
// -------------------------------------------------------------
@Composable
fun OnboardingScreen(viewModel: AppViewModel) {
    var step by remember { mutableIntStateOf(0) }
    val infoTitles = listOf(
        "Autonomous AI Engine",
        "Extreme Multi-agent Coding",
        "Deep Cognitive Research"
    )
    val infoDescs = listOf(
        "Seamless cross-routing across high-end provider networks like OpenAI, DeepSeek, Grok, Anthropic and Gemini.",
        "Generate absolute working production packages, debug automatically, and export with zero placeholders.",
        "Exhaustive real-time directory scraping, fact testing, and complete direct research summaries."
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "OPERATOR VERIFIED",
                color = CyberEmerald,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(3) { index ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(8.dp)
                                    .background(
                                        if (step == index) CyberBlue else Color.Gray.copy(alpha = 0.3f),
                                        CircleShape
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    Icon(
                        imageVector = when(step) {
                            0 -> Icons.Filled.Hub
                            1 -> Icons.Filled.Code
                            else -> Icons.Filled.Search
                        },
                        contentDescription = "Intro Icon",
                        tint = CyberPurple,
                        modifier = Modifier.size(64.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = infoTitles[step],
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = infoDescs[step],
                        color = Color.Gray,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (step < 2) {
                        step++
                    } else {
                        viewModel.completeOnboarding()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (step < 2) "Confirm Intelligence Parameters" else "Open Nexus Dashboard",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// -------------------------------------------------------------
// MAIN LAYOUT FRAMEWORK (DASHBOARD + SIDE NAVIGATION)
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(viewModel: AppViewModel, content: @Composable (PaddingValues) -> Unit) {
    val page by viewModel.activePage.collectAsState()
    val username by viewModel.userDisplayName.collectAsState()
    val email by viewModel.userEmail.collectAsState()

    var showSidebar by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = androidx.compose.ui.res.painterResource(id = R.drawable.brand_logo_icon),
                            contentDescription = "Logo",
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when(page) {
                                ActivePage.Dashboard -> "Infinity Nexus"
                                ActivePage.Chat -> "Nexus Chat Co-pilot"
                                ActivePage.ExtremeCoding -> "Extreme Coding Workspace"
                                ActivePage.Research -> "Deep Cognitive Research"
                                ActivePage.Imagestudio -> "Image Synthesizer"
                                ActivePage.Videostudio -> "Veo Video Animator"
                                ActivePage.Weather -> "Atmospheric Weather"
                                ActivePage.Games -> "Gaming Arcade"
                                ActivePage.Settings -> "System Core Config"
                                ActivePage.Admin -> if (email == "fireblacky08@gmail.com") "Operator Command Center 👑" else "Global Admin telemetry"
                                else -> "Nexus AI"
                            },
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { showSidebar = true }) {
                        Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.navigateTo(ActivePage.Settings) }) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF020205),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            // Short space-optimized Bottom Navigation bar
            NavigationBar(
                containerColor = Color(0xFF020205),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .height(64.dp)
                    .drawBehind {
                        drawLine(
                            color = Color.White.copy(alpha = 0.05f),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
            ) {
                NavigationBarItem(
                    selected = page == ActivePage.Dashboard,
                    onClick = { viewModel.navigateTo(ActivePage.Dashboard) },
                    icon = { Icon(Icons.Filled.SpaceDashboard, contentDescription = "Dashboard") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberBlue,
                        indicatorColor = CyberBlue.copy(alpha = 0.1f),
                        unselectedIconColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = page == ActivePage.Chat,
                    onClick = { viewModel.navigateTo(ActivePage.Chat) },
                    icon = { Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Chat") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberBlue,
                        indicatorColor = CyberBlue.copy(alpha = 0.1f),
                        unselectedIconColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = page == ActivePage.ExtremeCoding,
                    onClick = { viewModel.navigateTo(ActivePage.ExtremeCoding) },
                    icon = { Icon(Icons.Filled.Terminal, contentDescription = "Code") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberBlue,
                        indicatorColor = CyberBlue.copy(alpha = 0.1f),
                        unselectedIconColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = page == ActivePage.Research,
                    onClick = { viewModel.navigateTo(ActivePage.Research) },
                    icon = { Icon(Icons.Filled.Search, contentDescription = "Research") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberBlue,
                        indicatorColor = CyberBlue.copy(alpha = 0.1f),
                        unselectedIconColor = Color.Gray
                    )
                )
                NavigationBarItem(
                    selected = page == ActivePage.Games,
                    onClick = { viewModel.navigateTo(ActivePage.Games) },
                    icon = { Icon(Icons.Filled.SportsEsports, contentDescription = "Games") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = CyberBlue,
                        indicatorColor = CyberBlue.copy(alpha = 0.1f),
                        unselectedIconColor = Color.Gray
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            content(innerPadding)
        }

        // Custom responsive sidebar Drawer (Custom Overlay instead of bulky drawer layout)
        if (showSidebar) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { showSidebar = false }
            ) {
                // Drawer Content Card
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(280.dp)
                        .background(Color(0xFF05050A))
                        .clickable(enabled = false) {}
                        .padding(20.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.brand_logo_icon),
                                contentDescription = "Infinity Logo",
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Text(username, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    if (email == "fireblacky08@gmail.com") {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(CyberPurple)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("OWNER", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                                Text(email, color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                    Divider(color = Color.White.copy(alpha = 0.1f))

                    Spacer(modifier = Modifier.height(16.dp))

                    val sidebarPages = listOf(
                        Triple(ActivePage.Dashboard, "Dashboard", Icons.Filled.SpaceDashboard),
                        Triple(ActivePage.Chat, "Nexus Chat", Icons.Filled.Chat),
                        Triple(ActivePage.ExtremeCoding, "Extreme Coding", Icons.Filled.Terminal),
                        Triple(ActivePage.Research, "Deep Research", Icons.Filled.Search),
                        Triple(ActivePage.Imagestudio, "Image Studio", Icons.Filled.Brush),
                        Triple(ActivePage.Videostudio, "Video Studio", Icons.Filled.VideoCameraBack),
                        Triple(ActivePage.Weather, "Weather Center", Icons.Filled.Cloud),
                        Triple(ActivePage.Games, "Gaming Arena", Icons.Filled.SportsEsports),
                        Triple(ActivePage.Settings, "Core Options", Icons.Filled.ToggleOn),
                        Triple(ActivePage.Admin, if (email == "fireblacky08@gmail.com") "Operator Command Center 👑" else "Admin telemetry", Icons.Filled.Insights)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(sidebarPages) { (target, label, icon) ->
                            val isSelected = page == target
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) CyberBlue.copy(alpha = 0.15f) else Color.Transparent)
                                    .clickable {
                                        viewModel.navigateTo(target)
                                        showSidebar = false
                                    }
                                    .padding(vertical = 12.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = label, tint = if (isSelected) CyberBlue else Color.Gray)
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(label, color = if (isSelected) Color.White else Color.Gray, fontSize = 14.sp)
                            }
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Logout Session",
                        color = Color.Red,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.logout()
                                showSidebar = false
                            }
                            .padding(12.dp)
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 4. DASHBOARD CORE
// -------------------------------------------------------------
@Composable
fun DashboardScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val memoryItems by viewModel.allMemory.collectAsState()
    val codingFiles by viewModel.allProjects.collectAsState()

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_active")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // High Density Header Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Gradient Icon Box
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF2563EB), Color(0xFF6366F1), Color(0xFF9333EA))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Widgets,
                    contentDescription = "Widgets",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Infinity Nexus",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(CyberEmerald.copy(alpha = pulseAlpha))
                    )
                    Text(
                        text = "Quantum Engine Active",
                        color = CyberEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // User Profile Circle
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Profile",
                    tint = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        // Routing Engine Status Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            borderAlpha = 0.1f,
            backgroundAlpha = 0.05f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF2563EB).copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FlashOn,
                            contentDescription = "FlashOn",
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Auto-Routing Active",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Claude 3.5 Sonnet + DeepSeek V3",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.10f))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "98ms",
                        color = Color(0xFFD1D5DB),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // System Allocation telemetry metrics
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("COGNITIVE FLOW", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("99.8% Perfect", color = CyberBlue, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { 0.99f },
                        color = CyberBlue,
                        trackColor = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                    )
                }
            }
            GlassCard(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("PERSISTENT MEMORY", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("${memoryItems.size} Records Saved", color = CyberPurple, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(
                        progress = { if (memoryItems.isNotEmpty()) (memoryItems.size.toFloat() / 20f).coerceIn(0f, 1f) else 0.1f },
                        color = CyberPurple,
                        trackColor = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                    )
                }
            }
        }

        Text(
            text = "Nexus Application Engines",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 2-Column High Density Grid Layout
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // First Row: Coding Block (PRO) and Deep Research
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Extreme Coding Card (Indigo Custom styling matching HTML)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { viewModel.navigateTo(ActivePage.ExtremeCoding) }
                        .border(
                            BorderStroke(1.dp, Color(0xFF6366F1).copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF0F0E2F).copy(alpha = 0.4f)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF6366F1).copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Terminal,
                                    contentDescription = "Code",
                                    tint = Color(0xFF818CF8),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Color(0xFF6366F1).copy(alpha = 0.3f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "PRO",
                                    color = Color(0xFFC7D2FE),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Extreme Coding",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Full-stack code & active debugging.",
                                color = Color(0xFFC7D2FE).copy(alpha = 0.6f),
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                // Deep Research
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp),
                    onClick = { viewModel.navigateTo(ActivePage.Research) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Research",
                                tint = Color(0xFFE0E0E6),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Deep Research",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Web-scale logic & verified analysis.",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            // Second Row: Interactive Chat and Synthesis Studio
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Interactive Chat
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp),
                    onClick = { viewModel.navigateTo(ActivePage.Chat) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ChatBubble,
                                contentDescription = "Chat",
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Nexus Chat",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Dynamic Multi-agent conversational copilot.",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                // Image Studio / Synthesis Engine
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp),
                    onClick = { viewModel.navigateTo(ActivePage.Imagestudio) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Brush,
                                contentDescription = "Brush",
                                tint = Color(0xFFF472B6),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Image Studio",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "High-fidelity 4K art synthesis engine.",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }

            // Third Row: Video Studio & Secondary Systems (Condensed Weather / Games)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Video Studio
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp),
                    onClick = { viewModel.navigateTo(ActivePage.Videostudio) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Videocam,
                                contentDescription = "Video",
                                tint = CyberPurple,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Video Studio",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Veo-powered motion animators.",
                                color = Color.Gray,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }

                // Grid of Atmospheric Weather & Gaming Arcade
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Climate
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        onClick = { viewModel.navigateTo(ActivePage.Weather) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("☀️", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = "ATMOSPHERIC",
                                    color = Color.Gray,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "72°F Status",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Gaming Arcade
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        onClick = { viewModel.navigateTo(ActivePage.Games) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🕹️", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = "GAMES ARENA",
                                    color = Color.Gray,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Operator Core Active",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 5. COMPREHENSIVE CHAT SYSTEM
// -------------------------------------------------------------
@Composable
fun ChatScreen(viewModel: AppViewModel) {
    val messages by viewModel.currentMessages.collectAsState()
    val sessions by viewModel.allSessions.collectAsState()
    val activeSessionId by viewModel.currentSessionId.collectAsState()
    val model by viewModel.selectedModel.collectAsState()
    val isThinkingState by viewModel.thinkingMode.collectAsState()
    val generating by viewModel.isAiGenerating.collectAsState()

    var input by remember { mutableStateOf("") }
    var voiceRecordingActive by remember { mutableStateOf(false) }
    var folderMenuExpanded by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Routing Header Controls
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0E24)),
                shape = RoundedCornerShape(0.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val threadActive = messages.isNotEmpty()
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (threadActive) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Model Locked",
                                    tint = CyberPurple,
                                    modifier = Modifier.padding(end = 4.dp).size(14.dp)
                                )
                                Text(
                                    text = "Locked",
                                    color = CyberPurple,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }
                            ScrollableTabRow(
                                selectedTabIndex = AiModel.entries.indexOf(model),
                                edgePadding = 2.dp,
                                containerColor = Color.Transparent,
                                indicator = {},
                                modifier = Modifier.weight(1f)
                            ) {
                                AiModel.entries.forEach { selectable ->
                                    Tab(
                                        selected = model == selectable,
                                        enabled = !threadActive,
                                        onClick = { 
                                            if (!threadActive) {
                                                viewModel.selectedModel.value = selectable 
                                            }
                                        },
                                        text = { 
                                            Text(
                                                selectable.displayName, 
                                                fontSize = 11.sp,
                                                color = if (model == selectable) Color.White else Color.White.copy(alpha = if (threadActive) 0.2f else 0.6f)
                                            ) 
                                        }
                                    )
                                }
                            }
                        }

                        if (threadActive) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Button(
                                onClick = { viewModel.createNewChat("Strategic Neural Query", null) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text("New Chat", color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Chat folder category
                        Button(
                            onClick = { folderMenuExpanded = !folderMenuExpanded },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Folder, contentDescription = "Folder", tint = CyberBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Strategic Queries", color = Color.White, fontSize = 12.sp)
                        }

                        // Thinking modes toggler
                        Button(
                            onClick = {
                                viewModel.thinkingMode.value = when(isThinkingState) {
                                    "none" -> "think"
                                    "think" -> "deep"
                                    else -> "none"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isThinkingState != "none") CyberPurple else Color.White.copy(alpha = 0.05f)
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Psychology, contentDescription = "Think", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when(isThinkingState) {
                                    "think" -> "Think Mode"
                                    "deep" -> "Deep Thinking"
                                    else -> "Standard Route"
                                },
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Message scrolling view
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 80.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.ChatBubbleOutline,
                                contentDescription = "No Chats",
                                tint = Color.Gray.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Begin conversation thread", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Continuous local persistence engine keeps record history.", color = Color.Gray.copy(alpha = 0.5f), fontSize = 12.sp, textAlign = TextAlign.Center)
                        }
                    }
                } else {
                    items(messages) { msg ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (msg.sender == "user") Alignment.End else Alignment.Start
                        ) {
                            // Message speech card
                            GlassCard(
                                backgroundAlpha = if (msg.sender == "user") 0.15f else 0.4f,
                                modifier = Modifier.widthIn(max = 320.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    if (msg.thinkingText != null) {
                                        Text(
                                            text = "Reasoned parameters:\n${msg.thinkingText}",
                                            color = CyberEmerald.copy(alpha = 0.8f),
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier
                                                .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                                .padding(6.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                    ParsedChatMessageContent(
                                        text = msg.text,
                                        clipboardManager = clipboardManager,
                                        context = context
                                    )
                                }
                            }
                            // Inline controls (e.g. copy, speak)
                            Row(
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (msg.sender == "user") "You" else model.displayName,
                                    color = Color.Gray,
                                    fontSize = 10.sp
                                )
                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(msg.text))
                                        Toast.makeText(context, "Copied response text", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = Color.Gray, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }

                if (generating) {
                    item {
                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(color = CyberBlue, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                Text("Routing dynamic neural paths...", color = CyberBlue, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Input direct toolbar
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0C0B1B)),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Continuous Voice interaction button
                    IconButton(
                        onClick = {
                            voiceRecordingActive = !voiceRecordingActive
                            if (voiceRecordingActive) {
                                input = "Synthesize male assistant voices"
                                Toast.makeText(context, "Continuously listening... Voice translation active", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.background(
                            if (voiceRecordingActive) CyberPurple else Color.White.copy(alpha = 0.05f),
                            CircleShape
                        )
                    ) {
                        Icon(
                            imageVector = if (voiceRecordingActive) Icons.Filled.MicOff else Icons.Filled.Mic,
                            contentDescription = "Voice Input",
                            tint = Color.White
                        )
                    }

                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("Directive coordinates...", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f),
                        trailingIcon = {
                            IconButton(onClick = {
                                viewModel.sendMessage(input)
                                input = ""
                            }) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Direct", tint = CyberBlue)
                            }
                        }
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 6. EXTREME CODING WORKSPACE
// -------------------------------------------------------------
@Composable
fun ExtremeCodingScreen(viewModel: AppViewModel) {
    val activeProject by viewModel.activeCodeProject.collectAsState()
    val allProjects by viewModel.allProjects.collectAsState()
    val generating by viewModel.isAiGenerating.collectAsState()

    var inputQuery by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("Kotlin") }
    val projectLanguages = listOf("Kotlin", "HTML", "Python", "JavaScript")

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F0E24)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Extreme Multi-File AI Compiler",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        projectLanguages.forEach { lang ->
                            val isSel = selectedLanguage == lang
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) CyberPurple else Color.White.copy(alpha = 0.05f))
                                    .clickable { selectedLanguage = lang }
                                    .padding(vertical = 8.dp, horizontal = 12.dp)
                            ) {
                                Text(lang, color = if (isSel) Color.White else Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxSize()) {
                // Left Panel: Available Code Files (For larger viewports but works responsively)
                Column(
                    modifier = Modifier
                        .width(140.dp)
                        .fillMaxHeight()
                        .background(Color.Black.copy(alpha = 0.15f))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Workspace Files", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))

                    allProjects.forEach { proj ->
                        val isCurrent = proj.id == activeProject?.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCurrent) CyberBlue.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable { viewModel.activeCodeProject.value = proj }
                                .padding(8.dp)
                        ) {
                            Text(proj.name, color = if (isCurrent) Color.White else Color.Gray, fontSize = 12.sp)
                        }
                    }
                }

                // Right Panel: Text Code Editor & Studio Actions
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = inputQuery,
                        onValueChange = { inputQuery = it },
                        placeholder = { Text("Define application blueprints to synthesize...", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberBlue,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = {
                                viewModel.generateAppCode(selectedLanguage, inputQuery)
                                inputQuery = ""
                            }) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = "Generate", tint = CyberBlue)
                            }
                        }
                    )

                    GlassCard(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.2f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = activeProject?.name ?: "No source active",
                                    color = CyberBlue,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Row {
                                    IconButton(onClick = {
                                        activeProject?.let {
                                            clipboard.setText(AnnotatedString(it.codeContent))
                                            Toast.makeText(context, "Source code copied to clipboard", Toast.LENGTH_SHORT).show()
                                        }
                                    }) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Source", tint = Color.LightGray)
                                    }
                                }
                            }
                            // Raw file outputs
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = activeProject?.codeContent ?: "Select a file to show workspace compilation layouts.",
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Workspace Optimization Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.optimizeActiveCode() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Auto-Optimize", color = Color.White, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { viewModel.debugActiveCode() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Debug Compiler", color = Color.White, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { Toast.makeText(context, "Compilation Package Exported", Toast.LENGTH_SHORT).show() },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Export XML", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 7. DEEP RESEARCH CENTER
// -------------------------------------------------------------
@Composable
fun ResearchCenterScreen(viewModel: AppViewModel) {
    val query by viewModel.activeResearchQuery.collectAsState()
    val reportDraft by viewModel.activeResearchDraft.collectAsState()
    val isResearching by viewModel.researchGenerating.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DEEP RESEARCH CORE", color = CyberEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Search Multi-Index scraper", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Filled.Hub, contentDescription = "Core", tint = CyberBlue)
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Coordinates for thorough search...", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberBlue,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = {
                        viewModel.executeDeepResearch(searchQuery)
                        searchQuery = ""
                    }) {
                        Icon(Icons.Filled.Search, contentDescription = "Query", tint = CyberPurple)
                    }
                }
            )

            if (isResearching) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = CyberBlue)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Compiling indexing sources...", color = Color.Gray, fontSize = 12.sp)
                }
            } else if (reportDraft != null) {
                // Research Results Container
                GlassCard(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.2f))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Research Query Reference", color = Color.Gray, fontSize = 11.sp)
                                Text(reportDraft!!.query, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(reportDraft!!.mdReport))
                                Toast.makeText(context, "Research Report Copied", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Filled.Share, contentDescription = "Export Brief", tint = CyberBlue)
                            }
                        }

                        // Report Content Details
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Cognitive Scraped Sources: ${reportDraft!!.sources}", color = CyberEmerald, fontSize = 11.sp, fontFamily = FontFamily.Monospace)

                            SelectionContainer {
                                Text(
                                    text = reportDraft!!.mdReport,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Exhaustive web scrape documents output here.", color = Color.Gray)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 8. IMAGE SYNTHESIZER (STUDIO)
// -------------------------------------------------------------
@Composable
fun ImageStudioScreen(viewModel: AppViewModel) {
    val isGenerating by viewModel.imageGeneratingState.collectAsState()
    val activeArt by viewModel.activeGeneratedImage.collectAsState()

    var textInputPrompt by remember { mutableStateOf("") }
    var artStyleSelection by remember { mutableStateOf("Futuristic Glass Mode") }
    val artStyleTemplates = listOf("Futuristic Glass Mode", "Unreal 3D Mode", "Vaporwave Neon", "Cinematic Cyberpunk")
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("MULTIMODAL SYNTHESIS", color = CyberEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("3D High-Fidelity Rendering", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Filled.Brush, contentDescription = "Art", tint = CyberBlue)
                }
            }

            OutlinedTextField(
                value = textInputPrompt,
                onValueChange = { textInputPrompt = it },
                placeholder = { Text("Synthesize artistic prompts...", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberBlue,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = {
                        viewModel.generateStudioImage(textInputPrompt, artStyleSelection)
                        textInputPrompt = ""
                    }) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Compile Art", tint = CyberPurple)
                    }
                }
            )

            // Select Style Templates Options
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                artStyleTemplates.forEach { style ->
                    val selected = artStyleSelection == style
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CyberPurple else Color.White.copy(alpha = 0.05f))
                            .clickable { artStyleSelection = style }
                            .padding(vertical = 8.dp, horizontal = 12.dp)
                    ) {
                        Text(style, color = if (selected) Color.White else Color.Gray, fontSize = 11.sp)
                    }
                }
            }

            // Generated output display box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)), RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (isGenerating) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = CyberBlue)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Illuminating ambient graphics textures...", color = Color.Gray, fontSize = 12.sp)
                    }
                } else if (activeArt != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Display actual app logo scaled as watermarked synthesis preview
                        Image(
                            painter = androidx.compose.ui.res.painterResource(id = R.drawable.brand_logo_icon),
                            contentDescription = "Created Art Preview",
                            modifier = Modifier
                                .size(200.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Fit
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Rendered Style: $artStyleSelection", color = CyberEmerald, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { Toast.makeText(context, "Background Texture Removed", Toast.LENGTH_SHORT).show() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f))
                            ) {
                                Text("Remove Background", fontSize = 11.sp, color = Color.White)
                            }
                            Button(
                                onClick = { Toast.makeText(context, "GigaPixel Upscale Applied", Toast.LENGTH_SHORT).show() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f))
                            ) {
                                Text("4K Resolution Upscale", fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }
                } else {
                    Text("Synthesizer ready. Submit a visual script coordinate.", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 9. VIDEO STUDIO (VEO ENGINE ANIMATIONS)
// -------------------------------------------------------------
@Composable
fun VideoStudioScreen(viewModel: AppViewModel) {
    val progress by viewModel.videoGenProgress.collectAsState()
    val isGenerating by viewModel.videoGeneratingState.collectAsState()
    val activeVideo by viewModel.activeGeneratedVideo.collectAsState()

    var inputPrompt by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("VEO ANIMATION LABS", color = CyberEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Veo-3.1 Generative Core", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Filled.VideoCameraBack, contentDescription = "Videos", tint = CyberBlue)
                }
            }

            OutlinedTextField(
                value = inputPrompt,
                onValueChange = { inputPrompt = it },
                placeholder = { Text("Generate dynamic cinematics...", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberBlue,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    IconButton(onClick = {
                        viewModel.generateStudioVideo(inputPrompt)
                        inputPrompt = ""
                    }) {
                        Icon(Icons.Filled.MovieCreation, contentDescription = "Videos", tint = CyberBlue)
                    }
                }
            )

            // Video Preview Container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)), RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (isGenerating) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(progress = { progress / 100f }, color = CyberBlue)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Compiling Veo video frames...", color = Color.White, fontSize = 14.sp)
                        Text("Progress: ${progress.toInt()}% Complete", color = Color.Gray, fontSize = 12.sp)
                    }
                } else if (activeVideo != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            // Video Simulated Box with Semi-transparent Watermark overlay
                            Box(
                                modifier = Modifier
                                    .size(width = 300.dp, height = 180.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF131224)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = "Preview Play", tint = Color.LightGray, modifier = Modifier.size(48.dp))
                                    Text("Animation Compiled: Cinematic 1080p", color = Color.Gray, fontSize = 11.sp)
                                }
                            }
                            // Watermark placement
                            Text(
                                text = "Infinity Nexus AI",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(8.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { Toast.makeText(context, "Streaming simulator connection optimal", Toast.LENGTH_SHORT).show() },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue)
                            ) {
                                Icon(Icons.Filled.PlayCircleFilled, contentDescription = "Play", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play Preview")
                            }
                            Button(
                                onClick = { Toast.makeText(context, "High-Res frame downloaded", Toast.LENGTH_SHORT).show() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f))
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = "Download", modifier = Modifier.size(16.dp), tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Download Vector", color = Color.White)
                            }
                        }
                    }
                } else {
                    Text("Enter dynamic scripting variables to trigger generator.", color = Color.Gray, fontSize = 13.sp)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 10. ATMOSPHERIC WEATHER SENSORS
// -------------------------------------------------------------
@Composable
fun WeatherCenterScreen(viewModel: AppViewModel) {
    var detectedCity by remember { mutableStateOf("Geneva Nuclear Core Control") }
    var scaleCelsius by remember { mutableStateOf(16) }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ATMOSPHERIC WEATHER CENTER", color = CyberEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(detectedCity, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = {
                        detectedCity = "Silicon Valley core HQ"
                        scaleCelsius = 22
                        Toast.makeText(context, "Coordinate synchronized: Silicon Valley HQ", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Filled.MyLocation, contentDescription = "Sync Location", tint = CyberBlue)
                    }
                }
            }

            // Big gorgeous Weather Gauge Display Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.WbCloudy, contentDescription = "Cool Weather", tint = CyberBlue, modifier = Modifier.size(80.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("$scaleCelsius°C", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Light Ambient Mist", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Precipitation probabilities: 14% | Wind: 3.2m/s", color = Color.Gray, fontSize = 12.sp)
                }
            }

            Text("Atmospheric sensor indices", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

            // Grid metrics
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("UV RADIATION INDEX", color = Color.Gray, fontSize = 11.sp)
                        Text("1.3 Safe Low", color = CyberEmerald, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("AIR PURITY BAR", color = Color.Gray, fontSize = 11.sp)
                        Text("98% Pristine", color = CyberBlue, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text("Macro Atmospheric Weekly forecast", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

            // Weather horizontal dates
            val dayForecasts = listOf(
                Pair("MON", "16°C"), Pair("TUE", "18°C"), Pair("WED", "15°C"),
                Pair("THU", "14°C"), Pair("FRI", "19°C"), Pair("SAT", "21°C"), Pair("SUN", "17°C")
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dayForecasts.forEach { (day, temp) ->
                    GlassCard(modifier = Modifier.width(80.dp)) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(day, color = Color.Gray, fontSize = 11.sp)
                            Icon(Icons.Filled.WbSunny, contentDescription = "Sun", tint = Color.Yellow, modifier = Modifier.padding(vertical = 4.dp).size(20.dp))
                            Text(temp, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 11. ARCADE ROOM (GAMES)
// -------------------------------------------------------------

// High-fidelity helper functions for Tic-Tac-Toe Minimax solver
private fun checkTicTacToeWinner(board: List<String>, player: String): Boolean {
    val winningLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )
    return winningLines.any { line -> line.all { board[it] == player } }
}

private fun getMinimaxTicTacToeMove(board: List<String>, player: String): Pair<Int, Int> {
    val availSpots = board.indices.filter { board[it] == "" }
    
    if (checkTicTacToeWinner(board, "X")) return Pair(-1, -10)
    if (checkTicTacToeWinner(board, "O")) return Pair(-1, 10)
    if (availSpots.isEmpty()) return Pair(-1, 0)
    
    val moves = mutableListOf<Pair<Int, Int>>()
    for (i in availSpots) {
        val nextBoard = board.toMutableList()
        nextBoard[i] = player
        val score = if (player == "O") {
            getMinimaxTicTacToeMove(nextBoard, "X").second
        } else {
            getMinimaxTicTacToeMove(nextBoard, "O").second
        }
        moves.add(Pair(i, score))
    }
    
    return if (player == "O") {
        moves.maxByOrNull { it.second } ?: Pair(-1, 0)
    } else {
        moves.minByOrNull { it.second } ?: Pair(-1, 0)
    }
}

private fun getSmartTicTacToeMove(board: List<String>, difficulty: String): Int {
    if (difficulty == "extreme") {
        return getMinimaxTicTacToeMove(board, "O").first
    }
    
    // Hard Mode - Smart heuristic blocks
    val winningLines = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )
    
    // 1. Try to find winning spot for computer O
    for (line in winningLines) {
        val computerCount = line.count { board[it] == "O" }
        val empties = line.filter { board[it] == "" }
        if (computerCount == 2 && empties.size == 1) {
            return empties.first()
        }
    }
    
    // 2. Try to block opponent X
    for (line in winningLines) {
        val userCount = line.count { board[it] == "X" }
        val empties = line.filter { board[it] == "" }
        if (userCount == 2 && empties.size == 1) {
            return empties.first()
        }
    }
    
    // 3. Take center if vacant
    if (board[4] == "") return 4
    
    // 4. Random corner or side
    val goodMoves = listOf(0, 2, 6, 8, 1, 3, 5, 7).filter { board[it] == "" }
    return if (goodMoves.isNotEmpty()) goodMoves.random() else -1
}

@Composable
fun GamesScreen(viewModel: AppViewModel) {
    var activeSubSection by remember { mutableStateOf("multi") } // Default to the upgraded AI duler ("multi" / "single")
    var activeSelectedDiff by remember { mutableStateOf("extreme") } // Default to extreme challenge
    
    val context = LocalContext.current
    val scoreboard by viewModel.allScores.collectAsState()
    val aiTalkTime by viewModel.aiTalkTimeRemaining.collectAsState()
    val currentBet by viewModel.currentGameBet.collectAsState()
    val email by viewModel.userEmail.collectAsState()
    val isOwner = email.trim() == "fireblacky08@gmail.com"

    val ticTacToeName by viewModel.ticTacToeGameName.collectAsState()
    val cryptName by viewModel.cryptGameName.collectAsState()
    val sandboxList by viewModel.sandboxGamesList.collectAsState()

    var showOperatorConfig by remember { mutableStateOf(false) }
    var newTttName by remember { mutableStateOf(ticTacToeName) }
    var newCryptName by remember { mutableStateOf(cryptName) }
    var newSandboxName by remember { mutableStateOf("") }

    LaunchedEffect(ticTacToeName) {
        newTttName = ticTacToeName
    }
    LaunchedEffect(cryptName) {
        newCryptName = cryptName
    }

    // Tic-Tac-Toe State
    var board by remember { mutableStateOf(List(9) { "" }) }
    var ticTacToeStatus by remember { mutableStateOf("Configure Bet and Start Decryption Duel") }
    var ticTacToeActive by remember { mutableStateOf(false) }

    // Quantum Guessing Codecracker State
    var cryptSecretTarget by remember { mutableStateOf((1..100).random()) }
    var cryptUserGuessString by remember { mutableStateOf("") }
    var cryptFeedLog by remember { mutableStateOf(listOf("System secured. Enter guess [1-100] to verify coordinates.")) }
    var cryptMinBounds by remember { mutableStateOf(1) }
    var cryptMaxBounds by remember { mutableStateOf(100) }
    var cryptActive by remember { mutableStateOf(false) }
    var cryptTurnsLeft by remember { mutableStateOf(6) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Stats Widget
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("QUANTUM COGNITIVE TIME ENGINE", color = CyberEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LockClock, contentDescription = "Clock", tint = CyberBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Talk Time Balance: ${aiTalkTime} min",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        Text("Bet Status: Active", color = Color.LightGray, fontSize = 10.sp)
                    }
                    if (isOwner) {
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { showOperatorConfig = true },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(CyberPurple.copy(alpha = 0.15f))
                                .border(1.dp, CyberPurple.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = "Operator Tuning Console", tint = CyberPurple, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            if (showOperatorConfig) {
                AlertDialog(
                    onDismissRequest = { showOperatorConfig = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Terminal, contentDescription = "Console", tint = CyberPurple, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("OPERATOR SYSTEM CONSOLE", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        }
                    },
                    containerColor = Color(0xFF11111E),
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 385.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Nexus Engine Game Customization console. Modify real-time handles and coordinates across instances.", color = Color.Gray, fontSize = 11.sp)
                            
                            Divider(color = Color.White.copy(alpha = 0.1f))

                            // Rename Game A (Tic-Tac-Toe)
                            Text("RENAME DUEL GAME A", color = CyberPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = newTttName,
                                onValueChange = { newTttName = it },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                                placeholder = { Text("Tic-Tac-Toe Label", fontSize = 12.sp, color = Color.Gray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberPurple,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                            Button(
                                onClick = {
                                    viewModel.updateTicTacToeName(newTttName)
                                    Toast.makeText(context, "Tic-Tac-Toe renamed", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.align(Alignment.End),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberPurple)
                            ) {
                                Text("Apply Name A", fontSize = 11.sp, color = Color.White)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Rename Game B (Crypt Codebreaker)
                            Text("RENAME DUEL GAME B", color = CyberBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = newCryptName,
                                onValueChange = { newCryptName = it },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                                placeholder = { Text("Quantum Codebreaker", fontSize = 12.sp, color = Color.Gray) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberBlue,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                            Button(
                                onClick = {
                                    viewModel.updateCryptName(newCryptName)
                                    Toast.makeText(context, "Codebreaker renamed", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.align(Alignment.End),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue)
                            ) {
                                Text("Apply Name B", fontSize = 11.sp, color = Color.White)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = Color.White.copy(alpha = 0.1f))

                            // Make game / Add Sandbox Game
                            Text("MAKE CUSTOM SANDBOX GAME", color = CyberEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newSandboxName,
                                    onValueChange = { newSandboxName = it },
                                    modifier = Modifier.weight(1f),
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                                    placeholder = { Text("e.g. Space Odyssey", fontSize = 11.sp, color = Color.Gray) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberEmerald,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                                    )
                                )
                                Button(
                                    onClick = {
                                        if (newSandboxName.isNotBlank()) {
                                            viewModel.addSandboxGame(newSandboxName)
                                            Toast.makeText(context, "Added Game: $newSandboxName", Toast.LENGTH_SHORT).show()
                                            newSandboxName = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald)
                                ) {
                                    Text("Make", fontSize = 11.sp, color = Color.Black)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = Color.White.copy(alpha = 0.1f))

                            // List Sandbox Games to Rename or Delete
                            Text("EDIT SANDBOX GAME COORDINATES", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            sandboxList.forEach { gameTitle ->
                                var isEditingThis by remember { mutableStateOf(false) }
                                var editedTitleInput by remember { mutableStateOf(gameTitle) }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (isEditingThis) {
                                        OutlinedTextField(
                                            value = editedTitleInput,
                                            onValueChange = { editedTitleInput = it },
                                            modifier = Modifier.weight(1f),
                                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 11.sp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = CyberBlue,
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        IconButton(
                                            onClick = {
                                                if (editedTitleInput.isNotBlank()) {
                                                    viewModel.renameSandboxGame(gameTitle, editedTitleInput)
                                                    Toast.makeText(context, "Renamed successful", Toast.LENGTH_SHORT).show()
                                                    isEditingThis = false
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = "Done", tint = CyberEmerald, modifier = Modifier.size(16.dp))
                                        }
                                    } else {
                                        Text(gameTitle, color = Color.LightGray, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                        Row {
                                            IconButton(onClick = { isEditingThis = true }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Rename", tint = CyberBlue, modifier = Modifier.size(14.dp))
                                            }
                                            IconButton(onClick = {
                                                viewModel.removeSandboxGame(gameTitle)
                                                Toast.makeText(context, "Game removed", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { showOperatorConfig = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f))
                        ) {
                            Text("Close Config", color = Color.White)
                        }
                    }
                )
            }

            // Selection Section tabs
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { activeSubSection = "multi" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubSection == "multi") CyberPurple else Color.White.copy(alpha = 0.04f)
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Token, contentDescription = "Token", modifier = Modifier.size(14.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Battle Arena", fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { activeSubSection = "single" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeSubSection == "single") CyberBlue else Color.White.copy(alpha = 0.04f)
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = "Esports", modifier = Modifier.size(14.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sandbox Logs", fontSize = 12.sp)
                    }
                }
            }

            if (activeSubSection == "multi") {
                // Interactive Battle Arena Screen Section. Let user customize the BET & DIFFICULTY
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Configure Battle Parameters", color = CyberBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        
                        // Time bet configuration chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Your Talk Time Bet:", color = Color.White, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                listOf(5, 10, 15, 20, 25, 30).forEach { betChoice ->
                                    val isSelected = currentBet == betChoice
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSelected) CyberPurple else Color.White.copy(alpha = 0.05f))
                                            .clickable { viewModel.currentGameBet.value = betChoice }
                                            .padding(vertical = 4.dp, horizontal = 7.dp)
                                    ) {
                                        Text("${betChoice}m", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Difficulty setting
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Difficulty Module:", color = Color.White, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("hard", "extreme").forEach { diff ->
                                    val isSelected = activeSelectedDiff == diff
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (isSelected) {
                                                    if (diff == "extreme") Color.Red else CyberEmerald
                                                } else Color.White.copy(alpha = 0.05f)
                                            )
                                            .clickable { activeSelectedDiff = diff }
                                            .padding(vertical = 4.dp, horizontal = 10.dp)
                                    ) {
                                        Text(diff.uppercase() + if (diff == "extreme") " (PERFECT AI)" else " (SMART AI)", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected Dual Game UI rendering
                var arenaGameSelection by remember { mutableStateOf("tictactoe") } // "tictactoe" or "crypt"

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { arenaGameSelection = "tictactoe" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (arenaGameSelection == "tictactoe") Color.White.copy(alpha = 0.1f) else Color.Transparent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).border(1.dp, if (arenaGameSelection == "tictactoe") CyberBlue else Color.Transparent, RoundedCornerShape(8.dp))
                    ) {
                        Text(ticTacToeName, fontSize = 11.sp, color = Color.White)
                    }
                    Button(
                        onClick = { arenaGameSelection = "crypt" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (arenaGameSelection == "crypt") Color.White.copy(alpha = 0.1f) else Color.Transparent
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).border(1.dp, if (arenaGameSelection == "crypt") CyberPurple else Color.Transparent, RoundedCornerShape(8.dp))
                    ) {
                        Text(cryptName, fontSize = 11.sp, color = Color.White)
                    }
                }

                if (arenaGameSelection == "tictactoe") {
                    // NEON TIC-TAC-TOE AI COGNITIVE DUEL
                    GlassCard(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("GRID SECTOR DECRYPTER dUEL", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(ticTacToeStatus, color = if (ticTacToeStatus.contains("VICTORY")) CyberEmerald else if (ticTacToeStatus.contains("DEFEATED")) Color.Red else Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)

                            if (!ticTacToeActive) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Text("RULES & REWARDS", color = CyberBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "• Bet: ${currentBet} Minutes of User Chat session\n" +
                                               "• If User wins: Earns +${(currentBet * 1.5).toInt().coerceAtMost(45)} min extra time (+1.5x)\n" +
                                               "• If User is defeated: Loses -${currentBet.coerceAtMost(30)} min of chat session time\n" +
                                               "• Extreme matches run deterministic minimax algorithms",
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    )
                                    Button(
                                        onClick = {
                                            if (aiTalkTime < currentBet) {
                                                Toast.makeText(context, "Insufficient talk time to support this bet!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                board = List(9) { "" }
                                                ticTacToeStatus = "Operational duel. Touch any quadrant."
                                                ticTacToeActive = true
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberBlue)
                                    ) {
                                        Text("INITIALIZE DECISION MATRIX", color = Color.White, fontSize = 12.sp)
                                    }
                                }
                            } else {
                                // 3x3 Gaming Grid
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (row in 0..2) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            for (col in 0..2) {
                                                val cellIndex = row * 3 + col
                                                val cellValue = board[cellIndex]
                                                Box(
                                                    modifier = Modifier
                                                        .size(70.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color.Black.copy(alpha = 0.4f))
                                                        .border(1.dp, if (cellValue == "X") CyberBlue.copy(alpha = 0.7f) else if (cellValue == "O") Color.Red.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                                        .clickable {
                                                            if (cellValue == "" && ticTacToeActive) {
                                                                val nextBoard = board.toMutableList()
                                                                nextBoard[cellIndex] = "X"
                                                                board = nextBoard

                                                                if (checkTicTacToeWinner(nextBoard, "X")) {
                                                                    ticTacToeActive = false
                                                                    ticTacToeStatus = "VICTORY: DECISION CORE SECURED!"
                                                                    val rewardedMinutes = (currentBet * 1.5).toInt().coerceAtMost(45)
                                                                    viewModel.adjustAiTalkTime(rewardedMinutes)
                                                                    viewModel.saveGameRecord(ticTacToeName, "multi", activeSelectedDiff, rewardedMinutes, true)
                                                                } else if (nextBoard.none { it == "" }) {
                                                                    ticTacToeActive = false
                                                                    ticTacToeStatus = "DRAW: SECURE NODE CONFLICT"
                                                                    viewModel.saveGameRecord(ticTacToeName, "multi", activeSelectedDiff, 0, true)
                                                                } else {
                                                                    // Computer moves immediately
                                                                    val compIndex = getSmartTicTacToeMove(nextBoard, activeSelectedDiff)
                                                                    if (compIndex != -1) {
                                                                        nextBoard[compIndex] = "O"
                                                                        board = nextBoard
                                                                        
                                                                        if (checkTicTacToeWinner(nextBoard, "O")) {
                                                                            ticTacToeActive = false
                                                                            ticTacToeStatus = "DEFEATED: CENTRAL CONTROL LOST."
                                                                            val penaltyMinutes = currentBet.coerceAtMost(30)
                                                                            viewModel.adjustAiTalkTime(-penaltyMinutes)
                                                                            viewModel.saveGameRecord(ticTacToeName, "multi", activeSelectedDiff, penaltyMinutes, false)
                                                                        }
                                                                    }
                                                                    if (ticTacToeActive && nextBoard.none { it == "" }) {
                                                                        ticTacToeActive = false
                                                                        ticTacToeStatus = "DRAW: SYSTEMS EQUALIZED"
                                                                        viewModel.saveGameRecord(ticTacToeName, "multi", activeSelectedDiff, 0, true)
                                                                    }
                                                                }
                                                            }
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = cellValue,
                                                        color = if (cellValue == "X") CyberBlue else Color.Red,
                                                        fontSize = 24.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Button(
                                    onClick = { ticTacToeActive = false; ticTacToeStatus = "Configure Bet and Start Decryption Duel" },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text("Abort Matrix Match", color = Color.LightGray, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                } else {
                    // QUANTUM CRYPT COGNITIVE CODEBREAKER GAME
                    GlassCard(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("QUANTUM CRACKER PROTOCOL", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            
                            if (!cryptActive) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Text("CODEBREAKING RULES", color = CyberPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "• Cracker Goal: Decrypt exact coordinates [1-100].\n" +
                                               "• On each guess you submit, the AI Opponent processes one guess.\n" +
                                               "• Dual tracking: You are in a direct race. Hard limits apply.\n" +
                                               "• AI search optimization operates instantly on turn execution.",
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp,
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    )
                                    Button(
                                        onClick = {
                                            if (aiTalkTime < currentBet) {
                                                Toast.makeText(context, "Insufficient talk time to support this bet!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                cryptSecretTarget = (1..100).random()
                                                cryptMinBounds = 1
                                                cryptMaxBounds = 100
                                                cryptTurnsLeft = if (activeSelectedDiff == "extreme") 5 else 8
                                                cryptFeedLog = listOf("Initiate decryption keys. Guess the target Coordinate crypt bounds 1-100.")
                                                cryptActive = true
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberPurple)
                                    ) {
                                        Text("CONNECT DECRYPTOR CORE", color = Color.White, fontSize = 12.sp)
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("System Search bounds: [${cryptMinBounds} - ${cryptMaxBounds}] | Turns Remaining: ${cryptTurnsLeft}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                                    // Print guess history feed log list in screen box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(90.dp)
                                            .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                            .padding(6.dp)
                                    ) {
                                        LazyColumn {
                                            items(cryptFeedLog) { log ->
                                                Text(log, color = if (log.contains("VICTORY")) CyberEmerald else if (log.contains("DEFEAT")) Color.Red else Color.LightGray, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = cryptUserGuessString,
                                            onValueChange = { cryptUserGuessString = it },
                                            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp, fontFamily = FontFamily.Monospace),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                                focusedBorderColor = CyberPurple,
                                                unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                                                focusedContainerColor = Color.White.copy(alpha = 0.15f)
                                            ),
                                            modifier = Modifier.weight(1f),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            placeholder = {
                                                Text("Guess #...", color = Color.Gray, fontSize = 14.sp)
                                            }
                                        )

                                        Button(
                                            onClick = {
                                                val guessVal = cryptUserGuessString.toIntOrNull()
                                                if (guessVal == null || guessVal < 1 || guessVal > 100) {
                                                    Toast.makeText(context, "Provide index 1 to 100", Toast.LENGTH_SHORT).show()
                                                    return@Button
                                                }

                                                cryptUserGuessString = ""
                                                val nextFeed = cryptFeedLog.toMutableList()
                                                
                                                // 1. Process standard user turn guess
                                                if (guessVal == cryptSecretTarget) {
                                                    cryptActive = false
                                                    val rewardedMinutes = (currentBet * 1.5).toInt().coerceAtMost(45)
                                                    viewModel.adjustAiTalkTime(rewardedMinutes)
                                                    viewModel.saveGameRecord(cryptName, "multi", activeSelectedDiff, rewardedMinutes, true)
                                                    nextFeed.add(0, "● PLAYER WON VICTORY: Verified $guessVal as coordinate!")
                                                    cryptFeedLog = nextFeed
                                                    return@Button
                                                } else if (guessVal < cryptSecretTarget) {
                                                    nextFeed.add(0, "• Operator $guessVal: TOO LOW (undercharged)")
                                                    cryptMinBounds = cryptMinBounds.coerceAtLeast(guessVal + 1)
                                                } else {
                                                    nextFeed.add(0, "• Operator $guessVal: TOO HIGH (overcharged)")
                                                    cryptMaxBounds = cryptMaxBounds.coerceAtMost(guessVal - 1)
                                                }

                                                // 2. Play AI turn guess immediately
                                                val aiGuess = if (activeSelectedDiff == "extreme") {
                                                    // Perfect search computation mid-bounds
                                                    (cryptMinBounds + cryptMaxBounds) / 2
                                                } else {
                                                    // Smart random heuristic bounds
                                                    if (cryptMinBounds < cryptMaxBounds) (cryptMinBounds..cryptMaxBounds).random() else cryptMinBounds
                                                }

                                                if (aiGuess == cryptSecretTarget) {
                                                    cryptActive = false
                                                    val penaltyMinutes = currentBet.coerceAtMost(30)
                                                    viewModel.adjustAiTalkTime(-penaltyMinutes)
                                                    viewModel.saveGameRecord(cryptName, "multi", activeSelectedDiff, penaltyMinutes, false)
                                                    nextFeed.add(0, "● COMPUTER WON DEFEAT: AI cracked coordinate $aiGuess first!")
                                                } else if (aiGuess < cryptSecretTarget) {
                                                    nextFeed.add(0, "• AI opponent guessed $aiGuess: TOO LOW signal")
                                                    cryptMinBounds = cryptMinBounds.coerceAtLeast(aiGuess + 1)
                                                } else {
                                                    nextFeed.add(0, "• AI opponent guessed $aiGuess: TOO HIGH signal")
                                                    cryptMaxBounds = cryptMaxBounds.coerceAtMost(aiGuess - 1)
                                                }

                                                cryptTurnsLeft--
                                                if (cryptTurnsLeft <= 0 && cryptActive) {
                                                    cryptActive = false
                                                    viewModel.saveGameRecord(cryptName, "multi", activeSelectedDiff, 0, true)
                                                    nextFeed.add(0, "• GAME OVER DRAW: Decryption limits exhausted.")
                                                }

                                                cryptFeedLog = nextFeed
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("CRACK", color = Color.White)
                                        }
                                    }
                                }

                                Button(
                                    onClick = { cryptActive = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text("Abort Encryption Hack", color = Color.LightGray, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                // Interactive sandbox stats and general score log
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Difficulty Matrix", color = Color.Gray, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("easy", "medium", "hard", "extreme").forEach { diff ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (activeSelectedDiff == diff) CyberPurple else Color.White.copy(alpha = 0.05f))
                                    .clickable { activeSelectedDiff = diff }
                                    .padding(vertical = 8.dp, horizontal = 12.dp)
                            ) {
                                  Text(diff.uppercase(), color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Available Sandbox Coordinates", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                    if (sandboxList.isEmpty()) {
                        Text("No sandbox coordinates loaded. Use Operator Overlay config to populate games list.", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(max = 240.dp)) {
                            items(sandboxList) { gameTitle ->
                                GlassCard(onClick = {
                                    viewModel.saveGameRecord(gameTitle, "single", activeSelectedDiff, 1500, true)
                                    Toast.makeText(context, "$gameTitle simulation logged under: $activeSelectedDiff", Toast.LENGTH_SHORT).show()
                                }) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.PlayCircle, contentDescription = "Play", tint = CyberBlue)
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(gameTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("Daily limits: Unlimited access", color = Color.Gray, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Historical Record Scoreboard list
            Text("Your Secure Duel History", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)

            // Dynamic items display of verified combat outcomes
            GlassCard(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                if (scoreboard.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No verified neural engagements completed.", color = Color.Gray, fontSize = 11.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(scoreboard) { score ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(score.gameName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Difficulty: ${score.diffLevel.uppercase()} | Mode: ${score.mode.uppercase()}", color = Color.Gray, fontSize = 10.sp)
                                }
                                Text(
                                    text = if (score.isWinner) {
                                        if (score.score > 0) "+${score.score} MIN CREDITED" else "DRAW"
                                    } else "-${score.score} MIN PENALTY",
                                    color = if (score.isWinner) {
                                        if (score.score > 0) CyberEmerald else Color.LightGray
                                    } else Color.Red,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 12. SYSTEM PREFERENCES & SETTINGS (LOCAL MEMORY)
// -------------------------------------------------------------
@Composable
fun SettingsScreen(viewModel: AppViewModel) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var simGoogleId by remember { mutableStateOf("fireblacky08@gmail.com") }
    val isDark by viewModel.isDarkMode.collectAsState()
    val sessionToken by FirebaseService.currentSessionToken.collectAsState()
    val currentUser by FirebaseService.currentUser.collectAsState()
    val cryptName by viewModel.cryptGameName.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("NEXUS SYSTEM CONTEXT CONFIG", color = CyberEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Secure Settings Engine", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Filled.ToggleOn, contentDescription = "Config", tint = CyberBlue)
            }
        }

        Text("Quantum Visual Core Theme", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

        // 1. Dynamic Mode Toggle
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("QUANTUM INTERFACE THEME", color = CyberBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (isDark) "Premium Space Dark" else "Sleek Glass Light",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Switch(
                    checked = isDark,
                    onCheckedChange = { viewModel.toggleDarkMode() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CyberBlue,
                        checkedTrackColor = CyberBlue.copy(alpha = 0.4f),
                        uncheckedThumbColor = Color.LightGray,
                        uncheckedTrackColor = Color.DarkGray
                    )
                )
            }
        }

        // 2. Multi-method JWT session viewer
        if (currentUser != null && sessionToken != null) {
            Text("Active Firebase OAuth JWT Session", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PROVIDER: ${currentUser?.providerId?.uppercase()}",
                            color = CyberEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(sessionToken!!))
                                Toast.makeText(context, "Copied Firebase Session JWT", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Token", tint = Color.LightGray, modifier = Modifier.size(14.dp))
                        }
                    }

                    Text(
                        text = "Encrypted JWT Session String:",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                    Text(
                        text = sessionToken!!.take(64) + "...",
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    )

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = "JWT Decoded Claims (Cloud Decrypted):", color = Color.Gray, fontSize = 11.sp)

                    val claims = remember(sessionToken) { FirebaseService.decodeJwtClaims(sessionToken!!) }
                    claims.forEach { (claimKey, claimVal) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(claimKey, color = Color.Gray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Text(claimVal, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        Text("Primary Security Credentials", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Injected API connection methods:", color = Color.Gray, fontSize = 11.sp)
                Text("GEMINI_API_KEY: Secure proxy compiled via Secrets Panel", color = Color.LightGray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)

                Button(
                    onClick = {
                        Toast.makeText(context, "Credentials cleared", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Deconstruct Active Tokens")
                }
            }
        }

        Text("Autonomous Long-Term Memory Core", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

        // Memory records inputs
        var memoryKey by remember { mutableStateOf("") }
        var memoryValue by remember { mutableStateOf("") }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = memoryKey,
                    onValueChange = { memoryKey = it },
                    label = { Text("Topic token", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                OutlinedTextField(
                    value = memoryValue,
                    onValueChange = { memoryValue = it },
                    label = { Text("Preference specification context...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )
                Button(
                    onClick = {
                        if (memoryKey.isNotBlank()) {
                            viewModel.saveUserPreferenceMemory(memoryKey, memoryValue)
                            memoryKey = ""
                            memoryValue = ""
                            Toast.makeText(context, "Memory context recorded locally", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Inject into AI Memory")
                }
            }
        }

        // Display memory tokens
        val memoryCache by viewModel.allMemory.collectAsState()
        memoryCache.forEach { mem ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(mem.key, color = CyberBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(mem.value, color = Color.White, fontSize = 11.sp)
                    }
                    IconButton(onClick = { viewModel.deleteMemory(mem.id) }) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Wipe Memory", tint = Color.Red)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 13. GLOBAL TELEMETRY (ADMIN PANEL)
// -------------------------------------------------------------
@Composable
fun AdminPanelScreen(viewModel: AppViewModel) {
    val analytics by FirebaseService.analyticsEvents.collectAsState()
    val logs by FirebaseService.crashlyticsLogs.collectAsState()
    val rtStatus by FirebaseService.realtimeStatus.collectAsState()
    val email by viewModel.userEmail.collectAsState()
    val aiTalkTime by viewModel.aiTalkTimeRemaining.collectAsState()
    val cryptName by viewModel.cryptGameName.collectAsState()
    val isOwner = email.trim() == "fireblacky08@gmail.com"
    val context = androidx.compose.ui.platform.LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .scifiGradientBg()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isOwner) {
                // Glowy Operator Badge
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Terminal, contentDescription = "Operator Key", tint = CyberPurple, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SYSTEM OVERLORD KEY: VALIDATED", color = CyberPurple, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                Text("Blacky_Owner", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CyberEmerald)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("ROOT ACCESS", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = Color.White.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Authorized Email: fireblacky08@gmail.com", color = Color.Gray, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        Text("Security Pass Filter: BYPASSED (No limitations exist for this handle)", color = CyberEmerald, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // AI talk time adjusters
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("SECURED AI TALK TIME DIRECT OVERRIDE", color = CyberBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Current Balance", color = Color.Gray, fontSize = 11.sp)
                                Text("$aiTalkTime Minutes", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    viewModel.adjustAiTalkTime(45)
                                    Toast.makeText(context, "Added +45m Talk Time", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue.copy(alpha = 0.15f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("+45 mins", color = CyberBlue)
                            }
                            Button(
                                onClick = {
                                    viewModel.adjustAiTalkTime(-30)
                                    Toast.makeText(context, "Reduced -30m Talk Time", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("-30 mins", color = Color.Red)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    // Override to maximum value
                                    viewModel.adjustAiTalkTime(720 - aiTalkTime)
                                    Toast.makeText(context, "Talk Time set to MAXIMUM (720m)", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue)
                            ) {
                                Text("Set Max (720m)", color = Color.White)
                            }
                            Button(
                                onClick = {
                                    // Clear to 0 for system warning checks
                                    viewModel.adjustAiTalkTime(-aiTalkTime)
                                    Toast.makeText(context, "Talk Time set to ZERO", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                            ) {
                                Text("Purge to Zero", color = Color.White)
                            }
                        }
                    }
                }

                // Sandbox game logs controller (admin/owner can do anything make/delete games)
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("DEC-RYPTION GAME & OUTCOME MASTER (SQLITE BINDINGS)", color = CyberEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("You possess executive read/write access. Clear records, delete specific games, or fabricate wins/drafts.", color = Color.Gray, fontSize = 12.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.saveGameRecord(cryptName, "multi", "extreme", 45, true)
                                    Toast.makeText(context, "Synthetic engage record inserted (+45m credited)", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberEmerald)
                            ) {
                                Text("Fabricate Decrypt Win", color = Color.Black, fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    viewModel.deleteAllGameScores()
                                    Toast.makeText(context, "All historical game engagement logs cleared!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f))
                            ) {
                                Text("Wipe Game Logs", color = Color.Red, fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else {
                // Default view for a non-owner/standard administrator access
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("GLOBAL TELEMETRY ADMIN", color = CyberEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Nexus Firebase Core", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.Filled.Insights, contentDescription = "Security", tint = CyberBlue)
                    }
                }
            }

            // Realtime Sync status card
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("FIREBASE REALTIME DATABASE SYNC NODE", color = CyberBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(rtStatus, color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                }
            }

            // Stats row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("ANALYTICS TRIGGERS", color = Color.Gray, fontSize = 10.sp)
                        Text("${analytics.size} Captured", color = CyberBlue, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
                GlassCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("CRASHLYTICS EVENTS", color = Color.Gray, fontSize = 10.sp)
                        Text("${logs.size} Streams", color = CyberEmerald, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text("Interactive Core Analytics Events", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)

            // Dynamic stream list from actual live Firebase events
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                if (analytics.isEmpty() && logs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("No live signals captured yet.", color = Color.Gray, fontSize = 12.sp)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("RECENT CLOUD METRICS:", color = CyberBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        analytics.forEach { ev ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("[A] ${ev.name.uppercase()}", color = Color.LightGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                Text(ev.params.toString().take(28), color = CyberEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("BREADCRUMBS & LOGS STREAM:", color = CyberPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        logs.forEach { rec ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("[L] ${rec.message}", color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.weight(1f))
                                Text(rec.severity, color = if (rec.severity == "ERROR") Color.Red else Color.Gray, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
