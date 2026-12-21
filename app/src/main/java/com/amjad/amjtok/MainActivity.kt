
package com.amjad.amjtok

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import java.io.File

private val Purple = Color(0xFF9B5CFF)
private val DeepPurple = Color(0xFF4B168A)
private val DarkBg = Color(0xFF09070F)
private val LightBg = Color(0xFFF4F0FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AmjTokApp() }
    }
}

private enum class Page {
    HOME, FRIENDS, CREATE, MESSAGES, PROFILE,
    SETTINGS, COLLECTIONS, REPLAY, DASHBOARD
}

@Composable
private fun AmjTokApp() {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("amjtok_prefs", 0)
    }

    var dark by remember {
        mutableStateOf(prefs.getBoolean("dark", true))
    }

    var stage by remember {
        mutableStateOf(
            if (prefs.getBoolean("role_saved", false)) "app"
            else "splash"
        )
    }

    var owner by remember {
        mutableStateOf(prefs.getBoolean("owner_session", false))
    }

    var page by remember { mutableStateOf(Page.HOME) }
    var selectedVideo by remember { mutableStateOf<String?>(null) }
    var ownerCode by remember { mutableStateOf("") }
    var ownerError by remember { mutableStateOf(false) }

    val bg = if (dark) DarkBg else LightBg
    val fg = if (dark) Color.White else Color(0xFF21172D)
    val surface = if (dark) Color(0xFF191323) else Color.White.copy(alpha = .76f)

    LaunchedEffect(stage) {
        if (stage == "splash") {
            delay(5000)
            stage = "role"
        }
    }

    MaterialTheme(
        colorScheme = if (dark) {
            darkColorScheme(
                primary = Purple,
                background = DarkBg,
                surface = Color(0xFF191323),
                onBackground = Color.White,
                onSurface = Color.White
            )
        } else {
            lightColorScheme(
                primary = DeepPurple,
                background = LightBg,
                surface = Color.White,
                onBackground = Color(0xFF21172D),
                onSurface = Color(0xFF21172D)
            )
        }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(bg)
        ) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(240.dp)
                    .blur(70.dp)
                    .background(Purple.copy(alpha = .22f), CircleShape)
            )

            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .size(220.dp)
                    .blur(75.dp)
                    .background(DeepPurple.copy(alpha = .18f), CircleShape)
            )

            AnimatedContent(
                targetState = stage,
                label = "app-stage"
            ) { current ->
                when (current) {
                    "splash" -> SplashScreen()

                    "role" -> RoleScreen(
                        dark = dark,
                        onGuest = {
                            prefs.edit()
                                .putBoolean("role_saved", true)
                                .putBoolean("owner_session", false)
                                .apply()

                            owner = false
                            stage = "app"
                        },
                        onOwner = {
                            stage = "owner"
                        }
                    )

                    "owner" -> OwnerEntryScreen(
                        code = ownerCode,
                        onCode = { ownerCode = it },
                        error = ownerError,
                        onBack = {
                            stage = "role"
                        },
                        onContinue = {
                            ownerError = true
                        }
                    )

                    "app" -> {
                        if (selectedVideo != null) {
                            VideoScreen(
                                fileName = selectedVideo!!,
                                dark = dark,
                                onBack = { selectedVideo = null }
                            )
                        } else {
                            MainShell(
                                page = page,
                                onPage = { page = it },
                                dark = dark,
                                owner = owner,
                                surface = surface,
                                fg = fg,
                                onTheme = {
                                    dark = !dark
                                    prefs.edit()
                                        .putBoolean("dark", dark)
                                        .apply()
                                },
                                onVideo = {
                                    selectedVideo = it
                                }
                            )
                        }
                    }

                    else -> SplashScreen()
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    var show by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(250)
        show = true
    }

    val scale by animateFloatAsState(
        targetValue = if (show) 1f else .72f,
        animationSpec = tween(
            900,
            easing = FastOutSlowInEasing
        ),
        label = "logo"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    listOf(
                        Color(0xFF35105F),
                        Color(0xFF10091A),
                        Color.Black
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(scale)
        ) {
            Box(
                Modifier
                    .size(116.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFFCB9BFF),
                                Color(0xFF6423B4),
                                Color(0xFF210B3C)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Color.White.copy(alpha = .42f),
                        RoundedCornerShape(34.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "AMJ",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun RoleScreen(
    dark: Boolean,
    onGuest: () -> Unit,
    onOwner: () -> Unit
) {
    val fg = if (dark) Color.White else Color(0xFF21172D)

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "AMJTOK",
            color = Purple,
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "Choose how to enter",
            color = fg.copy(alpha = .72f),
            fontSize = 14.sp
        )

        Spacer(Modifier.height(34.dp))

        GlassRoleCard(
            "GUEST",
            "Explore AMJTOK",
            Icons.Filled.Person,
            dark,
            onGuest
        )

        Spacer(Modifier.height(16.dp))

        GlassRoleCard(
            "OWNER",
            "Creator access",
            Icons.Filled.Shield,
            dark,
            onOwner
        )
    }
}

@Composable
private fun GlassRoleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    dark: Boolean,
    onClick: () -> Unit
) {
    val base = if (dark) {
        Color.White.copy(alpha = .08f)
    } else {
        Color.White.copy(alpha = .72f)
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(base)
            .border(
                1.dp,
                Purple.copy(alpha = .48f),
                RoundedCornerShape(26.dp)
            )
            .clickable { onClick() }
            .padding(22.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            null,
            tint = Purple,
            modifier = Modifier.size(34.dp)
        )

        Spacer(Modifier.width(18.dp))

        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = if (dark) Color.White else Color(0xFF21172D),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Text(
                subtitle,
                color = if (dark) Color.White.copy(.62f) else Color.DarkGray,
                fontSize = 12.sp
            )
        }

        Icon(
            Icons.Filled.ArrowForwardIos,
            null,
            tint = Purple,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun OwnerEntryScreen(
    code: String,
    onCode: (String) -> Unit,
    error: Boolean,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Filled.Shield,
            null,
            tint = Purple,
            modifier = Modifier.size(54.dp)
        )

        Spacer(Modifier.height(18.dp))

        Text(
            "OWNER ACCESS",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "Owner verification must be connected to a secure server before release.",
            color = Color.LightGray,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(22.dp))

        OutlinedTextField(
            value = code,
            onValueChange = onCode,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Owner access code") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )

        if (error) {
            Text(
                "Owner authentication is not configured yet. Do not use a client-side hardcoded code.",
                color = Color(0xFFFF8A8A),
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Verify owner")
        }

        TextButton(onClick = onBack) {
            Text("Back")
        }
    }
}

@Composable
private fun MainShell(
    page: Page,
    onPage: (Page) -> Unit,
    dark: Boolean,
    owner: Boolean,
    surface: Color,
    fg: Color,
    onTheme: () -> Unit,
    onVideo: (String) -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            Surface(
                color = surface.copy(alpha = .92f),
                tonalElevation = 0.dp,
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(64.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavItem(
                        label = "Home",
                        icon = Icons.Filled.Home,
                        selected = page == Page.HOME,
                        modifier = Modifier.weight(1f)
                    ) {
                        onPage(Page.HOME)
                    }

                    NavItem(
                        label = "Friends",
                        icon = Icons.Filled.People,
                        selected = page == Page.FRIENDS,
                        modifier = Modifier.weight(1f)
                    ) {
                        onPage(Page.FRIENDS)
                    }

                    NavItem(
                        label = "Create",
                        icon = Icons.Filled.AddCircle,
                        selected = page == Page.CREATE,
                        modifier = Modifier.weight(1f)
                    ) {
                        onPage(Page.CREATE)
                    }

                    NavItem(
                        label = "Messages",
                        icon = Icons.Filled.ChatBubble,
                        selected = page == Page.MESSAGES,
                        modifier = Modifier.weight(1f)
                    ) {
                        onPage(Page.MESSAGES)
                    }

                    NavItem(
                        label = "Profile",
                        icon = Icons.Filled.AccountCircle,
                        selected = page == Page.PROFILE,
                        modifier = Modifier.weight(1f)
                    ) {
                        onPage(Page.PROFILE)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "AMJTOK",
                    color = Purple,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.weight(1f)
                )

                if (owner) {
                    Icon(
                        Icons.Filled.Verified,
                        null,
                        tint = Purple,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }

                IconButton(onClick = onTheme) {
                    Icon(
                        if (dark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        "Change theme",
                        tint = fg
                    )
                }

                IconButton(onClick = { onPage(Page.SETTINGS) }) {
                    Icon(
                        Icons.Filled.Settings,
                        "Settings",
                        tint = fg
                    )
                }
            }

            when (page) {
                Page.HOME -> HomePage(dark, fg, surface, onVideo)

                Page.FRIENDS -> SimplePage(
                    "Friends",
                    "Your friend activity will appear here.",
                    Icons.Filled.People,
                    fg
                )

                Page.CREATE -> SimplePage(
                    "Create",
                    "Add MP4 files to app/src/main/assets/videos/ then rebuild.",
                    Icons.Filled.AddCircle,
                    fg
                )

                Page.MESSAGES -> SimplePage(
                    "Messages",
                    "Messaging will be connected when the online backend is added.",
                    Icons.Filled.ChatBubble,
                    fg
                )

                Page.PROFILE -> ProfilePage(owner, fg, surface)

                Page.SETTINGS -> SettingsPage(dark, fg, onTheme)

                Page.COLLECTIONS -> SimplePage(
                    "Video Collections",
                    "Organize videos into your own collections.",
                    Icons.Filled.Collections,
                    fg
                )

                Page.REPLAY -> SimplePage(
                    "AMJ Replay",
                    "Your recently watched local videos.",
                    Icons.Filled.History,
                    fg
                )

                Page.DASHBOARD -> SimplePage(
                    "Creator Dashboard",
                    "Local demo statistics will appear here.",
                    Icons.Filled.Analytics,
                    fg
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tint = if (selected) Purple else Color.Gray

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onClick() }
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(23.dp)
        )

        Spacer(Modifier.height(3.dp))

        Text(
            text = label,
            color = tint,
            fontSize = 9.sp,
            maxLines = 1,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )

        if (selected) {
            Spacer(Modifier.height(3.dp))

            Box(
                Modifier
                    .width(16.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(Purple)
            )
        }
    }
}

@Composable
private fun HomePage(
    dark: Boolean,
    fg: Color,
    surface: Color,
    onVideo: (String) -> Unit
) {
    val context = LocalContext.current

    val videos = remember {
        context.assets.list("videos")
            ?.filter { it.endsWith(".mp4", true) }
            ?.sorted()
            ?: emptyList()
    }

    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "For You",
                    color = fg,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Local video library",
                    color = fg.copy(alpha = .58f),
                    fontSize = 12.sp
                )
            }

            Surface(
                color = Purple.copy(alpha = .16f),
                shape = CircleShape
            ) {
                Text(
                    "${videos.size} VIDEOS",
                    color = Purple,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (videos.isEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(surface),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        Icons.Filled.VideoLibrary,
                        null,
                        tint = Purple,
                        modifier = Modifier.size(56.dp)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "No videos yet",
                        color = fg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    Text(
                        "Add MP4 files to app/src/main/assets/videos/",
                        color = fg.copy(alpha = .62f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp
                    )

                    Text(
                        "Example: vd1.mp4, vd2.mp4",
                        color = Purple,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(videos) { name ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(surface)
                            .clickable { onVideo(name) }
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.PlayCircle,
                            null,
                            tint = Purple,
                            modifier = Modifier.size(36.dp)
                        )

                        Spacer(Modifier.width(14.dp))

                        Text(
                            name,
                            color = fg,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            Icons.Filled.ArrowForwardIos,
                            null,
                            tint = Purple,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoScreen(
    fileName: String,
    dark: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val exoPlayer = remember(fileName) {
        val temp = File(context.cacheDir, fileName)

        context.assets.open("videos/$fileName").use { input ->
            temp.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(temp)))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Filled.ArrowBack,
                    null,
                    tint = Color.White
                )
            }

            Text(
                fileName,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            update = { view ->
                view.player = exoPlayer
                view.useController = true
            }
        )
    }
}

@Composable
private fun ProfilePage(
    owner: Boolean,
    fg: Color,
    surface: Color
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(top = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Purple, DeepPurple)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "A",
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(Modifier.width(16.dp))

            Column {
                Text(
                    if (owner) "AMJAD" else "Guest",
                    color = fg,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    if (owner) "OWNER • CREATOR" else "@guest",
                    color = Purple,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Profile Studio",
            color = fg,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        Spacer(Modifier.height(10.dp))

        ProfileRow("Video Collections", Icons.Filled.Collections, fg, surface)
        ProfileRow("AMJ Replay", Icons.Filled.History, fg, surface)
        ProfileRow("Creator Dashboard", Icons.Filled.Analytics, fg, surface)

        if (owner) {
            ProfileRow(
                "Owner Control Center",
                Icons.Filled.AdminPanelSettings,
                fg,
                surface
            )
        }
    }
}

@Composable
private fun ProfileRow(
    title: String,
    icon: ImageVector,
    fg: Color,
    surface: Color
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(surface)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Purple)

        Spacer(Modifier.width(12.dp))

        Text(
            title,
            color = fg,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SettingsPage(
    dark: Boolean,
    fg: Color,
    onTheme: () -> Unit
) {
    Column {
        Text(
            "Settings",
            color = fg,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        ProfileRow(
            "Appearance: ${if (dark) "Dark" else "Light"}",
            Icons.Filled.Contrast,
            fg,
            Color.White.copy(alpha = if (dark) .08f else .8f)
        )

        Button(onClick = onTheme) {
            Text("Switch appearance")
        }

        ProfileRow(
            "AMJ Ghost",
            Icons.Filled.VisibilityOff,
            fg,
            Color.White.copy(alpha = if (dark) .08f else .8f)
        )

        ProfileRow(
            "AMJ Lock",
            Icons.Filled.Lock,
            fg,
            Color.White.copy(alpha = if (dark) .08f else .8f)
        )

        ProfileRow(
            "AMJ Offline",
            Icons.Filled.Download,
            fg,
            Color.White.copy(alpha = if (dark) .08f else .8f)
        )

        Text(
            "Some features are UI foundations and need backend/device integration.",
            color = fg.copy(alpha = .55f),
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 14.dp)
        )
    }
}

@Composable
private fun SimplePage(
    title: String,
    subtitle: String,
    icon: ImageVector,
    fg: Color
) {
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                icon,
                null,
                tint = Purple,
                modifier = Modifier.size(54.dp)
            )

            Spacer(Modifier.height(12.dp))

            Text(
                title,
                color = fg,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                subtitle,
                color = fg.copy(alpha = .62f),
                textAlign = TextAlign.Center,
                fontSize = 13.sp
            )
        }
    }
}
