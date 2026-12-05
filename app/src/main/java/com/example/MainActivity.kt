package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.db.NimblyDatabase
import com.example.data.repository.NimblyRepository
import com.example.ui.NimblyViewModel
import com.example.ui.components.Dice3DController
import com.example.ui.components.Dice3DOverlay
import com.example.ui.components.RollResultOverlay
import com.example.ui.navigation.*
import com.example.ui.screens.*
import com.example.ui.theme.LocalFolioPalette
import com.example.ui.theme.NimblyTheme
import kotlinx.coroutines.flow.collectLatest

private data class NavTab(
    val route: Any,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = NimblyDatabase.getInstance(applicationContext)
        val repository = NimblyRepository(db.nimblyDao(), applicationContext)

        setContent {
            val viewModel: NimblyViewModel = viewModel(
                factory = NimblyViewModel.Factory(repository)
            )
            val isDark by viewModel.darkTheme.collectAsStateWithLifecycle()

            NimblyTheme(darkTheme = isDark) {
                NimblyAppShell(viewModel = viewModel, isDark = isDark)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NimblyAppShell(
    viewModel: NimblyViewModel,
    isDark: Boolean
) {
    val p = LocalFolioPalette.current
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentDest = backStack?.destination

    val heroes by viewModel.heroes.collectAsStateWithLifecycle()
    val activeHero by viewModel.activeHero.collectAsStateWithLifecycle()
    val rollHistory by viewModel.rollHistory.collectAsStateWithLifecycle()
    val lastRoll by viewModel.lastRoll.collectAsStateWithLifecycle()
    val sheetRollMode by viewModel.sheetRollMode.collectAsStateWithLifecycle()
    val dice3dEnabled by viewModel.dice3dEnabled.collectAsStateWithLifecycle()
    val builderDraft by viewModel.builderDraft.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    val dice3dController = remember(scope) { Dice3DController(scope) }
    val latestIsDark by rememberUpdatedState(isDark)

    DisposableEffect(viewModel, dice3dController) {
        viewModel.attachDice3dThrower { notations ->
            val hex = if (latestIsDark) "#c8452e" else "#9e2f1c"
            dice3dController.roll3d(notations, hex)
        }
        onDispose {
            viewModel.attachDice3dThrower(null)
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.statusMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    val navTabs = remember {
        listOf(
            NavTab(RosterRoute, "Roster", Icons.Filled.Home, "nav_roster"),
            NavTab(SheetRoute(), "Sheet", Icons.Filled.Description, "nav_sheet"),
            NavTab(BuilderRoute, "Build", Icons.Filled.Build, "nav_builder"),
            NavTab(CodexRoute, "Codex", Icons.Filled.MenuBook, "nav_codex"),
            NavTab(DiceRoute, "Dice", Icons.Filled.Casino, "nav_dice"),
            NavTab(RulesRoute, "Rules", Icons.Filled.Gavel, "nav_rules")
        )
    }

    fun navigateToTab(route: Any) {
        if (route is BuilderRoute && currentDest?.hasRoute(BuilderRoute::class) != true) {
            if (builderDraft.classId.isBlank()) viewModel.startNewHeroBuilder()
        }
        navController.navigate(route) {
            popUpTo(RosterRoute) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    @Suppress("UnusedBoxWithConstraintsScope")
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = p.paperBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = p.topBarBg,
                        titleContentColor = p.topBarInk
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = p.topBarInk)
                            Column {
                                Text("NIMBLY", style = MaterialTheme.typography.titleLarge, color = p.topBarInk)
                                Text("CHARACTER FOLIO", style = MaterialTheme.typography.labelSmall, color = p.topBarMuted)
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = viewModel::toggleTheme,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = if (isDark) "Switch to Light Parchment theme" else "Switch to Dark Ink theme",
                                tint = p.topBarInk
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        containerColor = p.topBarBg,
                        contentColor = p.topBarInk
                    ) {
                        navTabs.forEach { tab ->
                            val selected = when (tab.route) {
                                is RosterRoute -> currentDest?.hasRoute(RosterRoute::class) == true
                                is SheetRoute -> currentDest?.hasRoute(SheetRoute::class) == true
                                is BuilderRoute -> currentDest?.hasRoute(BuilderRoute::class) == true
                                is CodexRoute -> currentDest?.hasRoute(CodexRoute::class) == true
                                is DiceRoute -> currentDest?.hasRoute(DiceRoute::class) == true
                                is RulesRoute -> currentDest?.hasRoute(RulesRoute::class) == true
                                else -> false
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = p.topBarInk,
                                    selectedTextColor = p.topBarInk,
                                    indicatorColor = p.wax,
                                    unselectedIconColor = p.topBarMuted,
                                    unselectedTextColor = p.topBarMuted
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = p.topBarBg,
                        contentColor = p.topBarInk
                    ) {
                        navTabs.forEach { tab ->
                            val selected = when (tab.route) {
                                is RosterRoute -> currentDest?.hasRoute(RosterRoute::class) == true
                                is SheetRoute -> currentDest?.hasRoute(SheetRoute::class) == true
                                is BuilderRoute -> currentDest?.hasRoute(BuilderRoute::class) == true
                                is CodexRoute -> currentDest?.hasRoute(CodexRoute::class) == true
                                is DiceRoute -> currentDest?.hasRoute(DiceRoute::class) == true
                                is RulesRoute -> currentDest?.hasRoute(RulesRoute::class) == true
                                else -> false
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = p.topBarInk,
                                    selectedTextColor = p.topBarInk,
                                    indicatorColor = p.wax,
                                    unselectedIconColor = p.topBarMuted,
                                    unselectedTextColor = p.topBarMuted
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = RosterRoute,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    composable<RosterRoute> {
                        DashboardScreen(
                            heroes = heroes,
                            isWideLayout = isWide,
                            onBuildHero = {
                                viewModel.startNewHeroBuilder()
                                navigateToTab(BuilderRoute)
                            },
                            onOpenHero = { hero ->
                                viewModel.selectHero(hero.id)
                                navController.navigate(SheetRoute(hero.id))
                            },
                            onDuplicateHero = viewModel::duplicateHero,
                            onDeleteHero = viewModel::deleteHero,
                            onExportHeroJson = viewModel::exportHeroJson,
                            onExportRosterJson = viewModel::exportRosterJson,
                            onImportUri = viewModel::importHeroesFromUri,
                            onExportUri = viewModel::exportJsonToUri,
                            onOpenLibrary = { navigateToTab(CodexRoute) },
                            onOpenDice = { navigateToTab(DiceRoute) },
                            onOpenRules = { navigateToTab(RulesRoute) }
                        )
                    }

                    composable<SheetRoute> {
                        SheetScreen(
                            hero = activeHero,
                            rollMode = sheetRollMode,
                            dice3dEnabled = dice3dEnabled,
                            lastRoll = lastRoll,
                            onDismissRoll = viewModel::dismissLastRoll,
                            onSetRollMode = viewModel::setSheetRollMode,
                            onToggleDice3d = viewModel::toggleDice3d,
                            onBackToRoster = { navigateToTab(RosterRoute) },
                            onBuildHero = {
                                viewModel.startNewHeroBuilder()
                                navigateToTab(BuilderRoute)
                            },
                            onEditHero = { h ->
                                viewModel.editHeroInBuilder(h)
                                navigateToTab(BuilderRoute)
                            },
                            onUpdateHero = viewModel::updateHero,
                            onUpdatePortrait = viewModel::updateHeroPortrait,
                            onLevelUp = viewModel::levelUpHero,
                            onApplyDamage = viewModel::applyDamage,
                            onApplyHeal = viewModel::applyHealing,
                            onSetTempHp = viewModel::adjustTempHp,
                            onAdjustWounds = viewModel::adjustWounds,
                            onCatchBreath = { h, water -> viewModel.spendHitDie(h, false, water) },
                            onMakeCamp = { h, water -> viewModel.spendHitDie(h, true, water) },
                            onSafeRest = viewModel::performSafeRest,
                            onRollLodging = viewModel::rollLodgingBoon,
                            onRollWeapon = viewModel::rollWeaponAttack,
                            onRollSpell = viewModel::rollSpell,
                            onRollSave = viewModel::rollSave,
                            onRollSkill = viewModel::rollSkillCheck,
                            onRollInitiative = viewModel::rollInitiative,
                            onRollChaosTable = viewModel::rollChaosTable
                        )
                    }

                    composable<BuilderRoute> {
                        LaunchedEffect(Unit) {
                            if (builderDraft.classId.isBlank()) {
                                viewModel.startNewHeroBuilder()
                            }
                        }
                        BuilderScreen(
                            draft = builderDraft,
                            isWideLayout = isWide,
                            onSelectClass = viewModel::selectBuilderClass,
                            onApplyStatArray = viewModel::applyBuilderStatArray,
                            onSwapStats = viewModel::swapBuilderStats,
                            onAdjustSkill = viewModel::adjustBuilderSkill,
                            onUpdateDraft = viewModel::updateBuilderDraft,
                            onFinalize = {
                                viewModel.finalizeBuilderHero { id ->
                                    navController.navigate(SheetRoute(id)) {
                                        popUpTo(RosterRoute) { inclusive = false }
                                    }
                                }
                            }
                        )
                    }

                    composable<CodexRoute> {
                        LibraryScreen(
                            onRollChaosTable = {
                                viewModel.rollChaosTable(activeHero)
                                navigateToTab(DiceRoute)
                            }
                        )
                    }

                    composable<DiceRoute> {
                        DiceScreen(
                            heroes = heroes,
                            activeHero = activeHero,
                            lastRoll = lastRoll,
                            rollHistory = rollHistory,
                            dice3dEnabled = dice3dEnabled,
                            onToggleDice3d = viewModel::toggleDice3d,
                            onDismissRoll = viewModel::dismissLastRoll,
                            onRollExpression = viewModel::rollCustomExpression,
                            onRollChaosTable = viewModel::rollChaosTable,
                            onRollLodgingBoon = viewModel::rollLodgingBoon,
                            onClearHistory = viewModel::clearRollHistory
                        )
                    }

                    composable<RulesRoute> {
                        RulesScreen()
                    }
                }
            }
        }

        Dice3DOverlay(
            controller = dice3dController,
            enabled = dice3dEnabled,
            isDark = isDark
        )

        // Result sits in the corner on top of everything (including the settled 3D dice),
        // so it never takes a row away from the page and the page stays usable.
        RollResultOverlay(
            roll = lastRoll,
            onDismiss = viewModel::dismissLastRoll,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = if (isWide) 20.dp else 92.dp)
                .zIndex(60f)
        )
    }
}
