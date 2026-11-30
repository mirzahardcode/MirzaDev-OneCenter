package com.mirzadev.onecenter

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.mirzadev.onecenter.data.PrefsCache
import com.mirzadev.onecenter.state.AppState
import com.mirzadev.onecenter.state.rememberAppState
import com.mirzadev.onecenter.ui.design.AppBackground
import com.mirzadev.onecenter.ui.design.GlassMode
import com.mirzadev.onecenter.ui.design.LocalGlassMode
import com.mirzadev.onecenter.ui.design.isGlassActive
import com.mirzadev.onecenter.ui.navigation.GlassNavigationBar
import com.mirzadev.onecenter.ui.navigation.NavBarMetrics
import com.mirzadev.onecenter.ui.navigation.NavItem
import com.mirzadev.onecenter.ui.screens.ApksScreen
import com.mirzadev.onecenter.ui.screens.HomeScreen
import com.mirzadev.onecenter.ui.screens.PrivateScreen
import com.mirzadev.onecenter.ui.screens.SettingsScreen
import com.mirzadev.onecenter.ui.theme.MirzaDevCenterTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NativeSecurity.initializeSecurity(applicationContext)
        enableEdgeToEdge()

        // Window configuration for a clean immersive look
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val initialGlassMode = PrefsCache.getGlassMode(this)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            if (initialGlassMode == GlassMode.OFF) {
                show(WindowInsetsCompat.Type.statusBars())
            } else {
                hide(WindowInsetsCompat.Type.statusBars())
            }
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        setContent {
            MirzaDevCenterTheme {
                val appState = rememberAppState()

                // FLAG_SECURE tracks the private session root.
                val view = LocalView.current
                val isPrivateUnlocked = appState.private.isLoggedIn

                DisposableEffect(isPrivateUnlocked) {
                    val window = (view.context as? ComponentActivity)?.window
                    if (isPrivateUnlocked) {
                        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    } else {
                        window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                    onDispose {
                        window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }

                CompositionLocalProvider(
                    LocalGlassMode provides appState.settings.glassMode
                ) {
                    MirzaDevCenter(appState = appState)
                }
            }
        }
    }
}

@Composable
fun MirzaDevCenter(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val lightStatusBar = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val glassActive = isGlassActive()

    LaunchedEffect(glassActive, lightStatusBar) {
        val window = (view.context as? ComponentActivity)?.window
            ?: return@LaunchedEffect
        val controller = WindowInsetsControllerCompat(window, view)

        if (glassActive) {
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
            controller.isAppearanceLightStatusBars = lightStatusBar
        }
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    val navItems = remember {
        listOf(
            NavItem("Utama", Icons.Default.Home),
            NavItem("Aplikasi", Icons.Default.Folder),
            NavItem("Bocoran", Icons.Default.Lock),
            NavItem("Pengaturan", Icons.Default.Settings)
        )
    }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { navItems.size }
    )

    val scope = rememberCoroutineScope()

    fun animateToPage(target: Int) {
        scope.launch {
            pagerState.animateScrollToPage(target)
        }
    }

    // Single source of truth for screen layout metrics
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val screenPadding = PaddingValues(
        top = topInset,
        bottom = NavBarMetrics.contentClearance(bottomInset)
    )

    if (glassActive) {
        AppBackground(
            modifier = modifier.fillMaxSize(),
            type = appState.settings.backgroundType,
            overlay = { backdrop ->
                GlassNavigationBar(
                    selectedIndex = pagerState.currentPage,
                    items = navItems,
                    onSelect = ::animateToPage,
                    backdrop = backdrop,
                    position = { pagerState.currentPage + pagerState.currentPageOffsetFraction },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        ) {
            ScreenPagerContent(
                appState = appState,
                pagerState = pagerState,
                contentPadding = screenPadding,
                onNavigate = ::animateToPage
            )
        }
    } else {
        val colorScheme = MaterialTheme.colorScheme
        val outlinedIcons = remember {
            listOf(
                Icons.Outlined.Home,
                Icons.Outlined.Folder,
                Icons.Outlined.Lock,
                Icons.Outlined.Settings
            )
        }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = colorScheme.background,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                NavigationBar(containerColor = colorScheme.surfaceContainer) {
                    navItems.forEachIndexed { index, item ->
                        val selected = pagerState.currentPage == index
                        NavigationBarItem(
                            selected = selected,
                            onClick = { animateToPage(index) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.icon else outlinedIcons[index],
                                    contentDescription = null
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = colorScheme.primary,
                                selectedTextColor = colorScheme.primary,
                                indicatorColor = colorScheme.secondaryContainer,
                                unselectedIconColor = colorScheme.onSurfaceVariant,
                                unselectedTextColor = colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            val imeBottomInset = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
            val contentBottom = (
                innerPadding.calculateBottomPadding() - imeBottomInset
                ).coerceAtLeast(0.dp)
            val m3ScreenPadding = PaddingValues(
                top = topInset,
                bottom = contentBottom
            )

            ScreenPagerContent(
                appState = appState,
                pagerState = pagerState,
                contentPadding = m3ScreenPadding,
                onNavigate = ::animateToPage
            )
        }
    }
}

@Composable
private fun ScreenPagerContent(
    appState: AppState,
    pagerState: PagerState,
    contentPadding: PaddingValues,
    onNavigate: (Int) -> Unit
) {
    HorizontalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        pageSpacing = 0.dp,
        beyondViewportPageCount = 0
    ) { page ->
        when (page) {
            0 -> HomeScreen(
                state = appState.home,
                apkCount = appState.apks.apks.size,
                contentPadding = contentPadding,
                onApksClick = { onNavigate(1) },
                onPrivateClick = { onNavigate(2) }
            )

            1 -> ApksScreen(
                state = appState.apks,
                contentPadding = contentPadding
            )

            2 -> PrivateScreen(
                state = appState.private,
                contentPadding = contentPadding
            )

            3 -> SettingsScreen(
                state = appState.settings,
                contentPadding = contentPadding
            )
        }
    }
}
