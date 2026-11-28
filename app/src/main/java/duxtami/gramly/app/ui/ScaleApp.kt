@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package duxtami.gramly.app.ui

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.viewmodel.compose.viewModel
import duxtami.gramly.app.domain.Calculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class Screen { Home, RateWeight, Piece, Convert, Settings }

private data class NavDestination(
    val screen: Screen,
    val label: (AppStrings) -> String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
)

private val topLevelDestinations = listOf(
    NavDestination(Screen.Home, { it.navHome }, Icons.Outlined.Home, Icons.Filled.Home),
    NavDestination(Screen.RateWeight, { it.navRateWeight }, Icons.Outlined.Calculate, Icons.Filled.Calculate),
    NavDestination(Screen.Piece, { it.navPiece }, Icons.Outlined.Numbers, Icons.Filled.Numbers),
    NavDestination(Screen.Convert, { it.navConvert }, Icons.Outlined.Scale, Icons.Filled.Scale),
)

/**
 * Top-level adaptive Material 3 Expressive navigation shell inspired by LastTrack:
 * - NavigationBar on phones, NavigationRail on tablets/wide displays (>= 600dp)
 * - Predictive back gesture from detail/calculator screens back to Home
 */
@Composable
fun ScaleApp(vm: ScaleViewModel = viewModel()) {
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    val animationsEnabled = rememberAnimationsEnabled()

    val backProgress = remember { Animatable(0f) }
    var swipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }

    PredictiveBackHandler(enabled = screen != Screen.Home) { events ->
        try {
            events.collect { event ->
                swipeEdge = event.swipeEdge
                backProgress.snapTo(event.progress)
            }
            screen = Screen.Home
            backProgress.snapTo(0f)
        } catch (e: CancellationException) {
            backProgress.animateTo(0f)
        }
    }

    val wide = LocalConfiguration.current.screenWidthDp >= 600
    val showNav = screen != Screen.Settings

    CompositionLocalProvider(LocalStrings provides stringsFor(vm.language)) {
        val strings = LocalStrings.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            Row(Modifier.fillMaxSize()) {
                if (wide && showNav) {
                    NavigationRail {
                        Spacer(Modifier.size(12.dp))
                        topLevelDestinations.forEach { dest ->
                            val selected = screen == dest.screen
                            NavigationRailItem(
                                selected = selected,
                                onClick = { screen = dest.screen },
                                icon = {
                                    Icon(
                                        if (selected) dest.selectedIcon else dest.icon,
                                        contentDescription = dest.label(strings),
                                    )
                                },
                                label = { Text(dest.label(strings)) },
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    contentWindowInsets = WindowInsets(0),
                    bottomBar = {
                        if (!wide && showNav) {
                            NavigationBar {
                                topLevelDestinations.forEach { dest ->
                                    val selected = screen == dest.screen
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { screen = dest.screen },
                                        icon = {
                                            Icon(
                                                if (selected) dest.selectedIcon else dest.icon,
                                                contentDescription = dest.label(strings),
                                            )
                                        },
                                        label = { Text(dest.label(strings)) },
                                    )
                                }
                            }
                        }
                    },
                ) { padding ->
                    val insetModifier = when {
                        wide && showNav -> Modifier
                            .navigationBarsPadding()
                            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End))
                        wide -> Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        else -> Modifier
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .then(insetModifier),
                    ) {
                        AnimatedContent(
                            targetState = screen,
                            modifier = Modifier.graphicsLayer {
                                val p = if (animationsEnabled) backProgress.value else 0f
                                if (p > 0f) {
                                    val scale = lerp(1f, 0.9f, p)
                                    scaleX = scale
                                    scaleY = scale
                                    translationX =
                                        (if (swipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f) * p * 32.dp.toPx()
                                    val corner = lerp(0f, 28.dp.toPx(), p)
                                    shape = RoundedCornerShape(corner)
                                    clip = true
                                    alpha = lerp(1f, 0.6f, p)
                                }
                            },
                            transitionSpec = {
                                if (!animationsEnabled) {
                                    EnterTransition.None togetherWith ExitTransition.None
                                } else {
                                    val forward = targetState.ordinal > initialState.ordinal
                                    val dir = if (forward) 1 else -1
                                    (slideInHorizontally { w -> dir * (w / 5) } + fadeIn())
                                        .togetherWith(slideOutHorizontally { w -> -dir * (w / 5) } + fadeOut())
                                }
                            },
                            label = "screen",
                        ) { current ->
                            when (current) {
                                Screen.Home -> HomeScreen(
                                    vm = vm,
                                    onOpenRateWeight = { screen = Screen.RateWeight },
                                    onOpenPiece = { screen = Screen.Piece },
                                    onOpenConvert = { screen = Screen.Convert },
                                    onOpenSettings = { screen = Screen.Settings },
                                )

                                Screen.RateWeight -> RateWeightScreen(
                                    vm = vm,
                                    animationsEnabled = animationsEnabled,
                                    onOpenSettings = { screen = Screen.Settings },
                                )

                                Screen.Piece -> PieceScreen(
                                    vm = vm,
                                    animationsEnabled = animationsEnabled,
                                    onOpenSettings = { screen = Screen.Settings },
                                )

                                Screen.Convert -> ConvertScreen(
                                    vm = vm,
                                    animationsEnabled = animationsEnabled,
                                    onOpenSettings = { screen = Screen.Settings },
                                )

                                Screen.Settings -> SettingsScreen(
                                    vm = vm,
                                    onBack = { screen = Screen.Home },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RateWeightScreen(
    vm: ScaleViewModel,
    animationsEnabled: Boolean,
    onOpenSettings: () -> Unit,
) {
    val strings = LocalStrings.current
    val tabLabels = listOf(strings.tabRate, strings.tabWeight)
    val pagerState = rememberPagerState(pageCount = { tabLabels.size })
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboardManager.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val onCopy: (String) -> Unit = { value ->
        clipboard.setText(AnnotatedString(value))
        scope.launch { snackbarHostState.showSnackbar(strings.copiedPrefix + value) }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(strings.rateWeightTitle, fontWeight = FontWeight.Bold) },
                subtitle = { Text(strings.rateWeightSubtitle) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = strings.settingsTitle)
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            CustomerSessionBar(vm = vm)

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                ) {
                    tabLabels.forEachIndexed { index, title ->
                        ToggleButton(
                            checked = pagerState.currentPage == index,
                            onCheckedChange = { scope.launch { pagerState.animateScrollToPage(index) } },
                            shapes = if (index == 0) {
                                ButtonGroupDefaults.connectedLeadingButtonShapes()
                            } else {
                                ButtonGroupDefaults.connectedTrailingButtonShapes()
                            },
                            colors = ToggleButtonDefaults.toggleButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                checkedContainerColor = MaterialTheme.colorScheme.primary,
                                checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            contentPadding = PaddingValues(vertical = 10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(title, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                val onImeNext: () -> Unit = {
                    scope.launch { pagerState.animateScrollToPage(1 - page) }
                }
                when (page) {
                    0 -> RateTab(vm, animationsEnabled, onCopy, onImeNext)
                    else -> WeightTab(vm, animationsEnabled, onCopy, onImeNext)
                }
            }
        }
    }
}

/** Expressive customer session pills replacing the plain tab row. */
@Composable
private fun CustomerSessionBar(vm: ScaleViewModel) {
    val strings = LocalStrings.current
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            vm.sessions.forEachIndexed { index, session ->
                val selected = vm.currentSessionIndex == index
                val bg by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    label = "sessionBg",
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "sessionFg",
                )
                val sessionTotal = session.rateItems.sumOf { it.amount }

                Surface(
                    shape = CircleShape,
                    color = bg,
                    contentColor = fg,
                    border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary) else null,
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .clickable { vm.switchSession(index) },
                ) {
                    Row(
                        modifier = Modifier.padding(
                            start = 12.dp,
                            end = if (vm.sessions.size > 1) 6.dp else 12.dp,
                            top = 6.dp,
                            bottom = 6.dp,
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Filled.Person,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "${strings.customerLabel} ${index + 1}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                        if (session.rateItems.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            ) {
                                Text(
                                    text = Calculator.formatRupees(sessionTotal),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                        if (vm.sessions.size > 1) {
                            IconButton(
                                onClick = { vm.removeSession(index) },
                                modifier = Modifier.size(22.dp),
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Remove",
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (vm.sessions.size < 10) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { vm.addSession() },
                    modifier = Modifier.heightIn(min = 38.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = strings.addCustomer, modifier = Modifier.size(16.dp))
                        if (vm.sessions.size == 1) {
                            Text(
                                text = strings.addCustomer,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}
