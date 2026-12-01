package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.SegmentaDatabase
import com.example.data.model.AudienceSegment
import com.example.data.model.Campaign
import com.example.data.model.SegmentaEngine
import com.example.data.repository.PdfReportGenerator
import com.example.data.repository.PlaceholderSegmentaAiRepository
import com.example.data.repository.SegmentaRepository
import com.example.ui.components.SegmentaFloatingBottomBar
import com.example.ui.components.SegmentaLogoMark
import com.example.ui.components.SegmentaSideRail
import com.example.ui.components.SegmentaTab
import com.example.ui.screens.CampaignHubScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.InsightScreen
import com.example.ui.screens.OnboardingAuthScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedSegmentsScreen
import com.example.ui.screens.SegmentBuilderScreen
import com.example.ui.screens.SegmentDetailScreen
import com.example.ui.screens.SegmentaAiScreen
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.SegmentaTheme
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.SegmentaViewModel

private const val ROUTE_SAVED_SEGMENTS = "saved_segments"
private const val ROUTE_SEGMENT_DETAIL = "segment_detail/{segmentId}"
private const val ROUTE_SEGMENTA_AI = "segmenta_ai"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SegmentaTheme {
                SegmentaRootApp()
            }
        }
    }
}

private data class PendingPdfExport(
    val segment: AudienceSegment,
    val campaign: Campaign?
)

@Composable
fun SegmentaRootApp() {
    val context = LocalContext.current
    val repository = remember {
        val db = SegmentaDatabase.getInstance(context.applicationContext)
        SegmentaRepository(db.segmentaDao())
    }
    val aiRepository = remember { PlaceholderSegmentaAiRepository() }

    val viewModel: SegmentaViewModel = viewModel(
        factory = SegmentaViewModel.Factory(repository, aiRepository)
    )

    val isInitializing by viewModel.isInitializing.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()

    if (isInitializing || user == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color(0xFF135C6B), DeepTeal, Color(0xFF0A3942))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SegmentaLogoMark()
                CircularProgressIndicator(color = CoralAccent)
            }
        }
        return
    }

    val currentUser = user!!
    if (!currentUser.isLoggedIn) {
        OnboardingAuthScreen(
            onStartDemo = { viewModel.enterDemoMode() },
            onLoginOrRegisterLocal = { name, email, role, isReg ->
                viewModel.loginOrRegisterLocal(name, email, role, isReg)
            }
        )
        return
    }

    val segments by viewModel.segments.collectAsStateWithLifecycle()
    val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val builderDraft by viewModel.builderDraft.collectAsStateWithLifecycle()
    val liveDraftPreview by viewModel.liveDraftPreview.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val categoryFilter by viewModel.categoryFilter.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val filteredSegments by viewModel.filteredSegments.collectAsStateWithLifecycle()
    val selectedSegment by viewModel.selectedSegment.collectAsStateWithLifecycle()
    val insightPeriod by viewModel.insightPeriod.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val totalReachFormatted by viewModel.dashboardTotalReachFormatted.collectAsStateWithLifecycle()
    val monthlyGrowthText by viewModel.dashboardMonthlyGrowthText.collectAsStateWithLifecycle()
    val distribution by viewModel.dashboardDistribution.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var openCampaignCreateSheet by remember { mutableStateOf(false) }
    var pendingPdfExport by remember { mutableStateOf<PendingPdfExport?>(null) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val exportReq = pendingPdfExport
        if (uri != null && exportReq != null) {
            runCatching {
                val persona = SegmentaEngine.generatePersona(exportReq.segment)
                val rec = SegmentaEngine.generateRecommendation(exportReq.segment)
                val insight = SegmentaEngine.generateInsightSummary(
                    segments = segments,
                    period = insightPeriod,
                    peakDay = "Jumat",
                    peakHour = "21"
                )
                PdfReportGenerator.writeSegmentReportToUri(
                    context = context,
                    uri = uri,
                    segment = exportReq.segment,
                    persona = persona,
                    recommendation = rec,
                    insightText = insight,
                    campaign = exportReq.campaign
                )
            }.onSuccess {
                viewModel.emitEvent("Laporan PDF berhasil disimpan")
            }.onFailure { err ->
                viewModel.emitEvent("Gagal menyimpan PDF: ${err.localizedMessage ?: "error"}")
            }
        }
        pendingPdfExport = null
    }

    fun navigateToTab(tab: SegmentaTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    val showBottomBar = currentRoute != ROUTE_SEGMENTA_AI

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = WarmCream,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { _ ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                if (isWideScreen && showBottomBar) {
                    SegmentaSideRail(
                        currentRoute = currentRoute,
                        onSelectTab = { tab -> navigateToTab(tab) }
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    val bottomPad = if (!isWideScreen && showBottomBar) 96.dp else 24.dp

                    NavHost(
                        navController = navController,
                        startDestination = SegmentaTab.HOME.route,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(SegmentaTab.HOME.route) {
                            HomeDashboardScreen(
                                user = currentUser,
                                totalReachFormatted = totalReachFormatted,
                                monthlyGrowthText = monthlyGrowthText,
                                distribution = distribution,
                                segments = segments,
                                notifications = notifications,
                                onOpenNotifications = { viewModel.markAllNotificationsRead() },
                                onOpenSavedSegments = { navController.navigate(ROUTE_SAVED_SEGMENTS) },
                                onOpenBuilder = { navigateToTab(SegmentaTab.BUILDER) },
                                onOpenSegmentDetail = { seg ->
                                    viewModel.selectSegment(seg.id)
                                    navController.navigate("segment_detail/${seg.id}")
                                },
                                onOpenAiAssistant = { navController.navigate(ROUTE_SEGMENTA_AI) },
                                bottomContentPadding = bottomPad
                            )
                        }

                        composable(SegmentaTab.BUILDER.route) {
                            SegmentBuilderScreen(
                                draft = builderDraft,
                                livePreview = liveDraftPreview,
                                savedCount = segments.size,
                                onNameChange = viewModel::updateDraftName,
                                onCategoryOverrideChange = viewModel::updateDraftCategoryOverride,
                                onAgeRangeChange = viewModel::updateDraftAgeRange,
                                onGenderChange = viewModel::updateDraftGender,
                                onToggleStatus = viewModel::toggleDraftStatus,
                                onToggleIncome = viewModel::toggleDraftIncome,
                                onToggleLocation = viewModel::toggleDraftLocation,
                                onAddCustomLocation = viewModel::addCustomLocation,
                                onToggleInterest = viewModel::toggleDraftInterest,
                                onAddCustomInterest = viewModel::addCustomInterest,
                                onSocialActivityChange = viewModel::updateDraftSocialActivity,
                                onShoppingHabitChange = viewModel::updateDraftShoppingHabit,
                                onActiveTimeChange = viewModel::updateDraftActiveTime,
                                onEngagementFreqChange = viewModel::updateDraftEngagementFreq,
                                onTogglePlatform = viewModel::toggleDraftPlatform,
                                onResetDraft = viewModel::resetBuilderDraft,
                                onSaveSegment = { customName ->
                                    viewModel.saveDraftSegment(customName) {
                                        navController.navigate(ROUTE_SAVED_SEGMENTS)
                                    }
                                },
                                onOpenSavedSegments = { navController.navigate(ROUTE_SAVED_SEGMENTS) },
                                bottomContentPadding = bottomPad
                            )
                        }

                        composable(ROUTE_SAVED_SEGMENTS) {
                            SavedSegmentsScreen(
                                segments = filteredSegments,
                                searchQuery = searchQuery,
                                categoryFilter = categoryFilter,
                                sortOption = sortOption,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onCategoryFilterChange = viewModel::updateCategoryFilter,
                                onSortOptionChange = viewModel::updateSortOption,
                                onBack = { navController.popBackStack() },
                                onCreateNew = {
                                    viewModel.resetBuilderDraft()
                                    navigateToTab(SegmentaTab.BUILDER)
                                },
                                onOpenDetail = { seg ->
                                    viewModel.selectSegment(seg.id)
                                    navController.navigate("segment_detail/${seg.id}")
                                },
                                onEditSegment = { seg ->
                                    viewModel.loadSegmentForEdit(seg)
                                    navigateToTab(SegmentaTab.BUILDER)
                                },
                                onDeleteSegment = viewModel::deleteSegment,
                                onUseForCampaign = { seg ->
                                    viewModel.selectSegment(seg.id)
                                    openCampaignCreateSheet = true
                                    navigateToTab(SegmentaTab.CAMPAIGN)
                                },
                                bottomContentPadding = bottomPad
                            )
                        }

                        composable(
                            route = ROUTE_SEGMENT_DETAIL,
                            arguments = listOf(navArgument("segmentId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val segId = backStackEntry.arguments?.getString("segmentId")
                            val seg = segments.firstOrNull { it.id == segId } ?: selectedSegment
                            SegmentDetailScreen(
                                segment = seg,
                                onBack = { navController.popBackStack() },
                                onEdit = { target ->
                                    viewModel.loadSegmentForEdit(target)
                                    navigateToTab(SegmentaTab.BUILDER)
                                },
                                onUseForCampaign = { target ->
                                    viewModel.selectSegment(target.id)
                                    openCampaignCreateSheet = true
                                    navigateToTab(SegmentaTab.CAMPAIGN)
                                },
                                onAskAi = { target ->
                                    viewModel.selectSegment(target.id)
                                    navController.navigate(ROUTE_SEGMENTA_AI)
                                },
                                onExportPdf = { target ->
                                    pendingPdfExport = PendingPdfExport(target, null)
                                },
                                bottomContentPadding = bottomPad
                            )
                        }

                        composable(SegmentaTab.INSIGHT.route) {
                            InsightScreen(
                                segments = segments,
                                period = insightPeriod,
                                onPeriodChange = viewModel::updateInsightPeriod,
                                onOpenAiAssistant = { navController.navigate(ROUTE_SEGMENTA_AI) },
                                bottomContentPadding = bottomPad
                            )
                        }

                        composable(ROUTE_SEGMENTA_AI) {
                            SegmentaAiScreen(
                                segments = segments,
                                selectedSegment = selectedSegment,
                                messages = aiMessages,
                                isLoading = isAiLoading,
                                errorMessage = aiError,
                                isLiveGeminiEnabled = viewModel.isLiveGeminiEnabled,
                                onSelectSegment = viewModel::selectSegment,
                                onSendMessage = viewModel::askSegmentaAi,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SegmentaTab.CAMPAIGN.route) {
                            CampaignHubScreen(
                                segments = segments,
                                selectedSegment = selectedSegment,
                                campaigns = campaigns,
                                initialShowCreateSheet = openCampaignCreateSheet,
                                onConsumeCreateTrigger = { openCampaignCreateSheet = false },
                                onSelectSegment = viewModel::selectSegment,
                                onCreateCampaign = { name, goal, brand, seg, keyMsg, platforms, budget, period, budgetAllocation, onDone ->
                                    viewModel.createCampaign(
                                        name = name,
                                        goal = goal,
                                        brandOrOrg = brand,
                                        segment = seg,
                                        keyMessage = keyMsg,
                                        platforms = platforms,
                                        budgetIdr = budget,
                                        period = period,
                                        customBudgetAllocation = budgetAllocation,
                                        onCreated = onDone
                                    )
                                },
                                onDeleteCampaign = viewModel::deleteCampaign,
                                onExportSegmentPdf = { seg, camp ->
                                    pendingPdfExport = PendingPdfExport(seg, camp)
                                },
                                bottomContentPadding = bottomPad
                            )
                        }

                        composable(SegmentaTab.PROFILE.route) {
                            ProfileScreen(
                                user = currentUser,
                                segmentsCount = segments.size,
                                campaignsCount = campaigns.size,
                                onUpdateProfile = viewModel::updateProfile,
                                onResetDemoData = viewModel::resetDemoData,
                                onLogout = viewModel::logout,
                                bottomContentPadding = bottomPad
                            )
                        }
                    }

                    if (!isWideScreen && showBottomBar) {
                        val activeNavTab = when {
                            currentRoute == ROUTE_SAVED_SEGMENTS || currentRoute?.startsWith("segment_detail") == true ->
                                SegmentaTab.BUILDER.route
                            else -> currentRoute
                        }
                        SegmentaFloatingBottomBar(
                            currentRoute = activeNavTab,
                            onSelectTab = { tab -> navigateToTab(tab) },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }
    }

    pendingPdfExport?.let { exportReq ->
        AlertDialog(
            onDismissRequest = { pendingPdfExport = null },
            containerColor = CardWhite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.PictureAsPdf,
                    contentDescription = null,
                    tint = CoralAccent,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = { Text("Ekspor Laporan PDF") },
            text = {
                Text(
                    text = "Laporan profesional untuk segmen \"${exportReq.segment.name}\" mencakup persona, ukuran audiens, skor kecocokan, insight, rekomendasi kanal, ide konten, dan alokasi anggaran 100%.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val fileName = "Segmenta_${exportReq.segment.name.replace(Regex("[^a-zA-Z0-9]+"), "_")}.pdf"
                            savePdfLauncher.launch(fileName)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepTeal)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan PDF ke Perangkat")
                    }

                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val persona = SegmentaEngine.generatePersona(exportReq.segment)
                                val rec = SegmentaEngine.generateRecommendation(exportReq.segment)
                                val insight = SegmentaEngine.generateInsightSummary(
                                    segments = segments,
                                    period = insightPeriod,
                                    peakDay = "Jumat",
                                    peakHour = "21"
                                )
                                val uri = PdfReportGenerator.generateSegmentReportToCache(
                                    context = context,
                                    segment = exportReq.segment,
                                    persona = persona,
                                    recommendation = rec,
                                    insightText = insight,
                                    campaign = exportReq.campaign
                                )
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    putExtra(Intent.EXTRA_SUBJECT, "Laporan Segmenta: ${exportReq.segment.name}")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan PDF"))
                            }.onFailure { err ->
                                viewModel.emitEvent("Gagal membagikan PDF: ${err.localizedMessage ?: "error"}")
                            }
                            pendingPdfExport = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = CoralAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Bagikan / Buka PDF", color = DeepTeal)
                    }

                    TextButton(
                        onClick = { pendingPdfExport = null },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Batal")
                    }
                }
            }
        )
    }
}
