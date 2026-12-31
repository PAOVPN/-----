package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ads.InterstitialAdController
import com.example.audio.DualTtsManager
import com.example.audio.SpeechLanguage
import com.example.audio.TtsEvent
import com.example.data.PhraseRepository
import com.example.data.UserPreferencesRepository
import com.example.data.model.PhraseItem
import com.example.data.model.ThemeMode
import com.example.ui.AppDestination
import com.example.ui.PhrasebookUiState
import com.example.ui.PhrasebookViewModel
import com.example.ui.components.SlowSpeedToggle
import com.example.ui.components.ThemeToggleButton
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PhraseListScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.MyanmarFontFamily
import com.example.ui.theme.PhrasebookTheme
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var ttsManager: DualTtsManager
    private lateinit var interstitialController: InterstitialAdController

    private val viewModel: PhrasebookViewModel by viewModels {
        PhrasebookViewModel.Factory(
            preferencesRepository = UserPreferencesRepository(applicationContext),
            interstitialController = interstitialController,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        MobileAds.initialize(this) {}
        ttsManager = DualTtsManager(applicationContext)
        interstitialController = InterstitialAdController(applicationContext).apply {
            preload()
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val activeSpeakingKey by ttsManager.activeKey.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            PhrasebookTheme(darkTheme = isDarkTheme) {
                PhrasebookApp(
                    uiState = uiState,
                    activeSpeakingKey = activeSpeakingKey,
                    isDarkTheme = isDarkTheme,
                    ttsManager = ttsManager,
                    viewModel = viewModel,
                    activity = this,
                )
            }
        }
    }

    override fun onDestroy() {
        if (::ttsManager.isInitialized) {
            ttsManager.release()
        }
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PhrasebookApp(
    uiState: PhrasebookUiState,
    activeSpeakingKey: String?,
    isDarkTheme: Boolean,
    ttsManager: DualTtsManager,
    viewModel: PhrasebookViewModel,
    activity: ComponentActivity,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val thaiMissingMsg = stringResource(R.string.tts_thai_missing)
    val englishMissingMsg = stringResource(R.string.tts_english_missing)
    val ttsInitMsg = stringResource(R.string.tts_initializing)
    val copiedMsg = stringResource(R.string.copied_snackbar)

    LaunchedEffect(ttsManager) {
        ttsManager.events.collect { event ->
            val msg = when (event) {
                TtsEvent.ThaiVoiceMissing -> thaiMissingMsg
                TtsEvent.EnglishVoiceMissing -> englishMissingMsg
                TtsEvent.Initializing -> ttsInitMsg
            }
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short,
            )
        }
    }

    val onSpeak: (PhraseItem, SpeechLanguage) -> Unit = { phrase, lang ->
        val text = when (lang) {
            SpeechLanguage.THAI -> phrase.thai
            SpeechLanguage.ENGLISH -> phrase.english
        }
        ttsManager.speak(
            phraseId = phrase.id,
            text = text,
            language = lang,
            slowSpeed = uiState.isSlowSpeed,
        )
    }

    val onCopy: (PhraseItem) -> Unit = { phrase ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipText = buildString {
            appendLine(phrase.burmese)
            appendLine(phrase.thai)
            appendLine(phrase.phoneticMy)
            append(phrase.english)
        }
        clipboard.setPrimaryClip(ClipData.newPlainText("Phrase", clipText))
        coroutineScope.launch {
            snackbarHostState.showSnackbar(
                message = copiedMsg,
                duration = SnackbarDuration.Short,
            )
        }
    }

    val topTitle = when (val dest = uiState.currentDestination) {
        AppDestination.Home -> stringResource(R.string.app_name)
        is AppDestination.CategoryPhrases -> PhraseRepository.categoryById(dest.categoryId).titleMy
        AppDestination.Search -> stringResource(R.string.nav_search)
        AppDestination.Favorites -> stringResource(R.string.favorites_title)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    navigationIcon = {
                        if (uiState.currentDestination is AppDestination.CategoryPhrases) {
                            IconButton(
                                onClick = { viewModel.navigateBackToHome() },
                                modifier = Modifier.testTag("top_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.back_cd),
                                )
                            }
                        }
                    },
                    title = {
                        Text(
                            text = topTitle,
                            fontFamily = MyanmarFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    actions = {
                        SlowSpeedToggle(
                            isSlowSpeed = uiState.isSlowSpeed,
                            onToggle = { viewModel.toggleSlowSpeed() },
                        )
                        ThemeToggleButton(
                            isDarkTheme = isDarkTheme,
                            onToggle = { viewModel.toggleThemeMode(isDarkTheme) },
                        )
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    PhrasebookBottomBar(
                        currentDestination = uiState.currentDestination,
                        favoriteCount = uiState.favoriteIds.size,
                        onSelectTab = { viewModel.selectTab(it) },
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            ) {
                if (useRail) {
                    PhrasebookNavigationRail(
                        currentDestination = uiState.currentDestination,
                        favoriteCount = uiState.favoriteIds.size,
                        onSelectTab = { viewModel.selectTab(it) },
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    )
                }

                AnimatedContent(
                    targetState = uiState.currentDestination,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "screen_transition",
                    modifier = Modifier.weight(1f),
                ) { destination ->
                    when (destination) {
                        AppDestination.Home -> {
                            HomeScreen(
                                categories = uiState.categories,
                                totalPhraseCount = uiState.totalPhraseCount,
                                darkTheme = isDarkTheme,
                                onCategoryClick = { catId ->
                                    viewModel.openCategory(catId, activity)
                                },
                                onSearchBarClick = {
                                    viewModel.selectTab(AppDestination.Search)
                                },
                            )
                        }

                        is AppDestination.CategoryPhrases -> {
                            val category = PhraseRepository.categoryById(destination.categoryId)
                            val filtered = remember(uiState.allPhrases, destination.categoryId, uiState.categorySearchQuery) {
                                viewModel.filterPhrases(
                                    phrases = PhraseRepository.phrasesForCategory(destination.categoryId),
                                    query = uiState.categorySearchQuery,
                                )
                            }
                            PhraseListScreen(
                                category = category,
                                phrases = filtered,
                                searchQuery = uiState.categorySearchQuery,
                                favoriteIds = uiState.favoriteIds,
                                activeSpeakingKey = activeSpeakingKey,
                                darkTheme = isDarkTheme,
                                onSearchQueryChange = { viewModel.updateCategorySearchQuery(it) },
                                onSpeak = onSpeak,
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onCopy = onCopy,
                                onBack = { viewModel.navigateBackToHome() },
                            )
                        }

                        AppDestination.Search -> {
                            val results = remember(
                                uiState.allPhrases,
                                uiState.globalSearchQuery,
                                uiState.selectedSearchCategory,
                            ) {
                                viewModel.filterPhrases(
                                    phrases = uiState.allPhrases,
                                    query = uiState.globalSearchQuery,
                                    categoryFilter = uiState.selectedSearchCategory,
                                )
                            }
                            SearchScreen(
                                query = uiState.globalSearchQuery,
                                selectedCategory = uiState.selectedSearchCategory,
                                categories = uiState.categories,
                                results = results,
                                favoriteIds = uiState.favoriteIds,
                                activeSpeakingKey = activeSpeakingKey,
                                onQueryChange = { viewModel.updateGlobalSearchQuery(it) },
                                onCategoryFilterChange = { viewModel.selectSearchCategoryFilter(it) },
                                onSpeak = onSpeak,
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onCopy = onCopy,
                                onBackToHome = { viewModel.navigateBackToHome() },
                            )
                        }

                        AppDestination.Favorites -> {
                            FavoritesScreen(
                                favoritePhrases = uiState.favoritePhrases,
                                activeSpeakingKey = activeSpeakingKey,
                                onSpeak = onSpeak,
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onCopy = onCopy,
                                onBrowseCategories = { viewModel.navigateBackToHome() },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhrasebookBottomBar(
    currentDestination: AppDestination,
    favoriteCount: Int,
    onSelectTab: (AppDestination) -> Unit,
) {
    val homeSelected = currentDestination is AppDestination.Home ||
        currentDestination is AppDestination.CategoryPhrases
    val searchSelected = currentDestination is AppDestination.Search
    val favoritesSelected = currentDestination is AppDestination.Favorites

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
    ) {
        NavigationBarItem(
            selected = homeSelected,
            onClick = { onSelectTab(AppDestination.Home) },
            icon = {
                Icon(
                    imageVector = if (homeSelected) Icons.Rounded.Home else Icons.Outlined.Home,
                    contentDescription = stringResource(R.string.nav_home),
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_home),
                    fontFamily = MyanmarFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            },
            modifier = Modifier.testTag("nav_home"),
        )
        NavigationBarItem(
            selected = searchSelected,
            onClick = { onSelectTab(AppDestination.Search) },
            icon = {
                Icon(
                    imageVector = if (searchSelected) Icons.Rounded.Search else Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.nav_search),
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_search),
                    fontFamily = MyanmarFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            },
            modifier = Modifier.testTag("nav_search"),
        )
        NavigationBarItem(
            selected = favoritesSelected,
            onClick = { onSelectTab(AppDestination.Favorites) },
            icon = {
                BadgedBox(
                    badge = {
                        if (favoriteCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ) {
                                Text(favoriteCount.toString())
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (favoritesSelected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.nav_favorites),
                    )
                }
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_favorites),
                    fontFamily = MyanmarFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            },
            modifier = Modifier.testTag("nav_favorites"),
        )
    }
}

@Composable
private fun PhrasebookNavigationRail(
    currentDestination: AppDestination,
    favoriteCount: Int,
    onSelectTab: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val homeSelected = currentDestination is AppDestination.Home ||
        currentDestination is AppDestination.CategoryPhrases
    val searchSelected = currentDestination is AppDestination.Search
    val favoritesSelected = currentDestination is AppDestination.Favorites

    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier,
    ) {
        NavigationRailItem(
            selected = homeSelected,
            onClick = { onSelectTab(AppDestination.Home) },
            icon = {
                Icon(
                    imageVector = if (homeSelected) Icons.Rounded.Home else Icons.Outlined.Home,
                    contentDescription = stringResource(R.string.nav_home),
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_home),
                    fontFamily = MyanmarFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            },
            modifier = Modifier.testTag("rail_home"),
        )
        NavigationRailItem(
            selected = searchSelected,
            onClick = { onSelectTab(AppDestination.Search) },
            icon = {
                Icon(
                    imageVector = if (searchSelected) Icons.Rounded.Search else Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.nav_search),
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_search),
                    fontFamily = MyanmarFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            },
            modifier = Modifier.testTag("rail_search"),
        )
        NavigationRailItem(
            selected = favoritesSelected,
            onClick = { onSelectTab(AppDestination.Favorites) },
            icon = {
                BadgedBox(
                    badge = {
                        if (favoriteCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ) {
                                Text(favoriteCount.toString())
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (favoritesSelected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.nav_favorites),
                    )
                }
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_favorites),
                    fontFamily = MyanmarFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            },
            modifier = Modifier.testTag("rail_favorites"),
        )
    }
}
