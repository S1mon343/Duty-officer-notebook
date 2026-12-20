package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.HandbookContent
import com.example.model.ChapterId
import com.example.model.HandbookTab
import com.example.model.ReadingTheme
import com.example.ui.components.SearchOverlay
import com.example.ui.components.TemplateFillBottomSheet
import com.example.ui.screens.HandbookReaderScreen
import com.example.ui.screens.QuickRefScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.theme.AmberBadge
import com.example.ui.theme.DutyOfficerTheme
import com.example.ui.theme.LocalHandbookColors
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SignalCrimson
import com.example.viewmodel.HandbookUiState
import com.example.viewmodel.HandbookViewModel
import kotlinx.coroutines.launch

@Composable
fun DutyOfficerApp(
    viewModel: HandbookViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val copiedToastMessage = stringResource(R.string.toast_template_copied)

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(copiedToastMessage)
        }
    }

    fun shareText(subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }

    // Return to Handbook tab when pressing back on secondary tabs
    BackHandler(enabled = uiState.activeTab != HandbookTab.HANDBOOK && !uiState.isSearchOpen) {
        viewModel.selectTab(HandbookTab.HANDBOOK)
    }

    DutyOfficerTheme(readingTheme = uiState.readingTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp
            val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

            BackHandler(enabled = drawerState.isOpen) {
                coroutineScope.launch { drawerState.close() }
            }

            val mainScaffold: @Composable () -> Unit = {
                Scaffold(
                    containerColor = LocalHandbookColors.current.bodyBg,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        DutyOfficerTopBar(
                            uiState = uiState,
                            showMenuButton = !isExpanded,
                            onMenuClick = { coroutineScope.launch { drawerState.open() } },
                            onSearchClick = viewModel::openSearch,
                            onCycleTheme = viewModel::cycleTheme,
                            onShareHandbook = {
                                shareText(
                                    subject = "Duty Officer Handbook Summary",
                                    text = HandbookContent.buildPlainTextSummary(),
                                )
                            },
                        )
                    },
                    bottomBar = {
                        if (!isExpanded) {
                            DutyOfficerBottomBar(
                                activeTab = uiState.activeTab,
                                onSelectTab = viewModel::selectTab,
                            )
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (isExpanded) {
                            DutyOfficerNavigationRail(
                                activeTab = uiState.activeTab,
                                onSelectTab = viewModel::selectTab,
                            )
                            VerticalDivider(color = LocalHandbookColors.current.border)
                            if (uiState.activeTab == HandbookTab.HANDBOOK) {
                                ChapterSidebarContent(
                                    activeChapterId = uiState.currentChapter.id,
                                    onSelectChapter = viewModel::selectChapter,
                                    modifier = Modifier
                                        .width(276.dp)
                                        .fillMaxHeight(),
                                )
                                VerticalDivider(color = LocalHandbookColors.current.border)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        ) {
                            when (uiState.activeTab) {
                                HandbookTab.HANDBOOK -> {
                                    HandbookReaderScreen(
                                        chapter = uiState.currentChapter,
                                        chapterIndex = uiState.currentChapterIndex,
                                        totalChapters = uiState.chapters.size,
                                        canGoPrevious = uiState.canGoPrevious,
                                        canGoNext = uiState.canGoNext,
                                        isWideScreen = isExpanded,
                                        completedStepIds = uiState.completedStepIds,
                                        ackTimerState = uiState.ackTimer,
                                        onSelectChapter = viewModel::selectChapter,
                                        onPreviousChapter = viewModel::previousChapter,
                                        onNextChapter = viewModel::nextChapter,
                                        onToggleStep = viewModel::toggleStep,
                                        onResetChecklist = viewModel::resetSteps,
                                        onCopyTemplate = { tmpl ->
                                            copyToClipboard(tmpl.shortTitle, tmpl.rawText)
                                        },
                                        onOpenTemplateFill = viewModel::openTemplateFiller,
                                        onShareTemplate = { tmpl ->
                                            shareText(tmpl.shortTitle, tmpl.rawText)
                                        },
                                        onStartOrResumeTimer = viewModel::startOrResumeTimer,
                                        onPauseTimer = viewModel::pauseTimer,
                                        onAcknowledgeTimer = viewModel::acknowledgeTimer,
                                        onResetTimer = viewModel::resetTimer,
                                    )
                                }

                                HandbookTab.TEMPLATES -> {
                                    TemplatesScreen(
                                        isWideScreen = isExpanded,
                                        onCopyTemplate = { tmpl ->
                                            copyToClipboard(tmpl.shortTitle, tmpl.rawText)
                                        },
                                        onOpenTemplateFill = viewModel::openTemplateFiller,
                                        onShareTemplate = { tmpl ->
                                            shareText(tmpl.shortTitle, tmpl.rawText)
                                        },
                                        onJumpToChapter = viewModel::selectChapter,
                                    )
                                }

                                HandbookTab.QUICK_REF -> {
                                    QuickRefScreen(
                                        isWideScreen = isExpanded,
                                        ackTimerState = uiState.ackTimer,
                                        onStartOrResumeTimer = viewModel::startOrResumeTimer,
                                        onPauseTimer = viewModel::pauseTimer,
                                        onAcknowledgeTimer = viewModel::acknowledgeTimer,
                                        onResetTimer = viewModel::resetTimer,
                                        onSelectChapter = viewModel::selectChapter,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isExpanded) {
                mainScaffold()
            } else {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = LocalHandbookColors.current.cardBg,
                            drawerContentColor = LocalHandbookColors.current.textMain,
                            modifier = Modifier.width(300.dp),
                        ) {
                            ChapterSidebarContent(
                                activeChapterId = uiState.currentChapter.id,
                                onSelectChapter = { chapterId ->
                                    viewModel.selectChapter(chapterId)
                                    coroutineScope.launch { drawerState.close() }
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    },
                    content = mainScaffold,
                )
            }

            // Full-screen Search Overlay
            if (uiState.isSearchOpen) {
                SearchOverlay(
                    query = uiState.searchQuery,
                    results = uiState.searchResults,
                    onQueryChange = viewModel::updateSearchQuery,
                    onSelectResult = viewModel::selectChapter,
                    onDismiss = viewModel::closeSearch,
                )
            }

            // Template Quick-Fill Bottom Sheet
            val fillTemplate = uiState.activeFillTemplate
            if (fillTemplate != null) {
                TemplateFillBottomSheet(
                    template = fillTemplate,
                    fieldValues = uiState.templateFieldValues,
                    onFieldChange = viewModel::updateTemplateField,
                    onClearFields = viewModel::clearTemplateFields,
                    onCopyFilled = { text ->
                        copyToClipboard(fillTemplate.shortTitle, text)
                        viewModel.closeTemplateFiller()
                    },
                    onShareFilled = { text ->
                        shareText(fillTemplate.shortTitle, text)
                        viewModel.closeTemplateFiller()
                    },
                    onDismiss = viewModel::closeTemplateFiller,
                )
            }
        }
    }
}

@Composable
private fun DutyOfficerTopBar(
    uiState: HandbookUiState,
    showMenuButton: Boolean,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onCycleTheme: () -> Unit,
    onShareHandbook: () -> Unit,
) {
    val colors = LocalHandbookColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.readingProgress,
        label = "reading_progress",
    )

    val themeIcon = when (uiState.readingTheme) {
        ReadingTheme.LIGHT -> Icons.Rounded.LightMode
        ReadingTheme.SEPIA -> Icons.Rounded.Contrast
        ReadingTheme.DARK -> Icons.Rounded.DarkMode
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.headerBg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showMenuButton) {
                IconButton(
                    onClick = onMenuClick,
                    modifier = Modifier.testTag("open_toc_drawer_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = stringResource(R.string.action_open_drawer),
                        tint = colors.headerText,
                    )
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }

            // Tactical DO Badge
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SignalCrimson),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.badge_do),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black,
                    color = colors.headerText,
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.handbook_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headerText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.handbook_subtitle).uppercase(),
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    color = AmberBadge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.testTag("top_search_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.action_search),
                    tint = colors.headerText,
                )
            }

            IconButton(
                onClick = onCycleTheme,
                modifier = Modifier.testTag("theme_cycle_button"),
            ) {
                Icon(
                    imageVector = themeIcon,
                    contentDescription = stringResource(R.string.action_switch_theme),
                    tint = colors.headerText,
                )
            }

            IconButton(
                onClick = onShareHandbook,
                modifier = Modifier.testTag("share_summary_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.action_share_handbook),
                    tint = colors.headerText,
                )
            }
        }

        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp),
            color = colors.accentRed,
            trackColor = colors.headerActionBg,
        )
    }
}

@Composable
private fun DutyOfficerBottomBar(
    activeTab: HandbookTab,
    onSelectTab: (HandbookTab) -> Unit,
) {
    val colors = LocalHandbookColors.current
    NavigationBar(
        containerColor = colors.cardBg,
        contentColor = colors.textMain,
        tonalElevation = 0.dp,
    ) {
        NavigationBarItem(
            selected = activeTab == HandbookTab.HANDBOOK,
            onClick = { onSelectTab(HandbookTab.HANDBOOK) },
            icon = {
                Icon(
                    imageVector = if (activeTab == HandbookTab.HANDBOOK) {
                        Icons.Rounded.MenuBook
                    } else {
                        Icons.Outlined.MenuBook
                    },
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.nav_handbook)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = colors.accentRed,
                selectedTextColor = colors.accentRed,
                indicatorColor = colors.alertBg,
                unselectedIconColor = colors.textMuted,
                unselectedTextColor = colors.textMuted,
            ),
            modifier = Modifier.testTag("nav_tab_handbook"),
        )
        NavigationBarItem(
            selected = activeTab == HandbookTab.TEMPLATES,
            onClick = { onSelectTab(HandbookTab.TEMPLATES) },
            icon = {
                Icon(
                    imageVector = if (activeTab == HandbookTab.TEMPLATES) {
                        Icons.Rounded.Description
                    } else {
                        Icons.Outlined.Description
                    },
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.nav_templates)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = colors.accentRed,
                selectedTextColor = colors.accentRed,
                indicatorColor = colors.alertBg,
                unselectedIconColor = colors.textMuted,
                unselectedTextColor = colors.textMuted,
            ),
            modifier = Modifier.testTag("nav_tab_templates"),
        )
        NavigationBarItem(
            selected = activeTab == HandbookTab.QUICK_REF,
            onClick = { onSelectTab(HandbookTab.QUICK_REF) },
            icon = {
                Icon(
                    imageVector = if (activeTab == HandbookTab.QUICK_REF) {
                        Icons.Rounded.Speed
                    } else {
                        Icons.Outlined.Speed
                    },
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.nav_quick_ref)) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = colors.accentRed,
                selectedTextColor = colors.accentRed,
                indicatorColor = colors.alertBg,
                unselectedIconColor = colors.textMuted,
                unselectedTextColor = colors.textMuted,
            ),
            modifier = Modifier.testTag("nav_tab_quick_ref"),
        )
    }
}

@Composable
private fun DutyOfficerNavigationRail(
    activeTab: HandbookTab,
    onSelectTab: (HandbookTab) -> Unit,
) {
    val colors = LocalHandbookColors.current
    NavigationRail(
        containerColor = colors.cardBg,
        contentColor = colors.textMain,
    ) {
        Spacer(Modifier.height(12.dp))
        NavigationRailItem(
            selected = activeTab == HandbookTab.HANDBOOK,
            onClick = { onSelectTab(HandbookTab.HANDBOOK) },
            icon = {
                Icon(
                    imageVector = if (activeTab == HandbookTab.HANDBOOK) {
                        Icons.Rounded.MenuBook
                    } else {
                        Icons.Outlined.MenuBook
                    },
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.nav_handbook)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = colors.accentRed,
                selectedTextColor = colors.accentRed,
                indicatorColor = colors.alertBg,
                unselectedIconColor = colors.textMuted,
                unselectedTextColor = colors.textMuted,
            ),
            modifier = Modifier.testTag("rail_tab_handbook"),
        )
        NavigationRailItem(
            selected = activeTab == HandbookTab.TEMPLATES,
            onClick = { onSelectTab(HandbookTab.TEMPLATES) },
            icon = {
                Icon(
                    imageVector = if (activeTab == HandbookTab.TEMPLATES) {
                        Icons.Rounded.Description
                    } else {
                        Icons.Outlined.Description
                    },
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.nav_templates)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = colors.accentRed,
                selectedTextColor = colors.accentRed,
                indicatorColor = colors.alertBg,
                unselectedIconColor = colors.textMuted,
                unselectedTextColor = colors.textMuted,
            ),
            modifier = Modifier.testTag("rail_tab_templates"),
        )
        NavigationRailItem(
            selected = activeTab == HandbookTab.QUICK_REF,
            onClick = { onSelectTab(HandbookTab.QUICK_REF) },
            icon = {
                Icon(
                    imageVector = if (activeTab == HandbookTab.QUICK_REF) {
                        Icons.Rounded.Speed
                    } else {
                        Icons.Outlined.Speed
                    },
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.nav_quick_ref)) },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = colors.accentRed,
                selectedTextColor = colors.accentRed,
                indicatorColor = colors.alertBg,
                unselectedIconColor = colors.textMuted,
                unselectedTextColor = colors.textMuted,
            ),
            modifier = Modifier.testTag("rail_tab_quick_ref"),
        )
    }
}

@Composable
private fun ChapterSidebarContent(
    activeChapterId: ChapterId,
    onSelectChapter: (ChapterId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHandbookColors.current
    Column(
        modifier = modifier
            .background(colors.cardBg),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.nav_chapters_header).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.textMuted,
            )
            Text(
                text = stringResource(R.string.badge_operational),
                style = MaterialTheme.typography.labelSmall,
                color = colors.accentRed,
            )
        }

        HorizontalDivider(color = colors.borderSubtle)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ChapterId.entries.forEach { chapterId ->
                val selected = chapterId == activeChapterId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectChapter(chapterId) }
                        .testTag("drawer_chapter_${chapterId.key}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) colors.alertBg else colors.cardBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (selected) colors.accentRed else colors.insetBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = chapterId.badge,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selected) colors.headerText else colors.textMain,
                            )
                        }
                        Text(
                            text = chapterId.shortTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.alertText else colors.textMain,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = colors.borderSubtle)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.subtleBg)
                .padding(12.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.border),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.mandatory_benchmark_title).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accentRed,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.mandatory_benchmark_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                    )
                }
            }
        }
    }
}
