package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ActivityNotification
import com.example.data.model.AiChatMessage
import com.example.data.model.AudiencePersona
import com.example.data.model.AudienceSegment
import com.example.data.model.BudgetItem
import com.example.data.model.Campaign
import com.example.data.model.CampaignRecommendation
import com.example.data.model.CategoryDistribution
import com.example.data.model.ChannelAllocation
import com.example.data.model.InsightPeriod
import com.example.data.model.SegmentBuilderDraft
import com.example.data.model.SegmentSortOption
import com.example.data.model.SegmentaEngine
import com.example.data.model.SegmentationCategory
import com.example.data.model.User
import com.example.data.repository.SegmentaAiRepository
import com.example.data.repository.SegmentaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class SegmentaViewModel(
    private val repository: SegmentaRepository,
    private val aiRepository: SegmentaAiRepository
) : ViewModel() {

    private val _isInitializing = MutableStateFlow(true)
    val isInitializing: StateFlow<Boolean> = _isInitializing.asStateFlow()

    val user: StateFlow<User?> = repository.userFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    val segments: StateFlow<List<AudienceSegment>> = repository.segmentsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val campaigns: StateFlow<List<Campaign>> = repository.campaignsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val notifications: StateFlow<List<ActivityNotification>> = repository.notificationsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _builderDraft = MutableStateFlow(SegmentBuilderDraft())
    val builderDraft: StateFlow<SegmentBuilderDraft> = _builderDraft.asStateFlow()

    val liveDraftPreview: StateFlow<AudienceSegment> = _builderDraft
        .map { draft -> SegmentaEngine.calculateDraftMetrics(draft) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SegmentaEngine.calculateDraftMetrics(SegmentBuilderDraft())
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _categoryFilter = MutableStateFlow<SegmentationCategory?>(null)
    val categoryFilter: StateFlow<SegmentationCategory?> = _categoryFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(SegmentSortOption.MATCH_SCORE)
    val sortOption: StateFlow<SegmentSortOption> = _sortOption.asStateFlow()

    val filteredSegments: StateFlow<List<AudienceSegment>> = combine(
        segments,
        _searchQuery,
        _categoryFilter,
        _sortOption
    ) { allSegments, query, catFilter, sort ->
        allSegments
            .filter { seg ->
                val matchesCat = catFilter == null || seg.primaryCategory == catFilter
                val q = query.trim().lowercase()
                val matchesQuery = q.isBlank() ||
                    seg.name.lowercase().contains(q) ||
                    seg.interests.any { it.lowercase().contains(q) } ||
                    seg.locations.any { it.lowercase().contains(q) }
                matchesCat && matchesQuery
            }
            .let { list ->
                when (sort) {
                    SegmentSortOption.MATCH_SCORE -> list.sortedByDescending { it.matchScore }
                    SegmentSortOption.AUDIENCE_SIZE -> list.sortedByDescending { it.audienceSize }
                    SegmentSortOption.ENGAGEMENT -> list.sortedByDescending { it.engagementRate }
                }
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _selectedSegmentId = MutableStateFlow<String?>(null)
    val selectedSegmentId: StateFlow<String?> = _selectedSegmentId.asStateFlow()

    val selectedSegment: StateFlow<AudienceSegment?> = combine(
        segments,
        _selectedSegmentId
    ) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null
    )

    private val _insightPeriod = MutableStateFlow(InsightPeriod.DAYS_30)
    val insightPeriod: StateFlow<InsightPeriod> = _insightPeriod.asStateFlow()

    private val _aiMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "ai-welcome",
                isUser = false,
                text = "Halo! Saya Segmenta AI. Pilih segmen audiens lalu tekan \"Analisis Audiens\" atau ajukan pertanyaan seputar strategi komunikasi, platform, maupun ide konten."
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    val isLiveGeminiEnabled: Boolean get() = aiRepository.isLiveGeminiEnabled

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    // Dashboard live aggregates
    val dashboardDistribution: StateFlow<CategoryDistribution> = segments
        .map { list -> computeDashboardDistribution(list) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CategoryDistribution(34, 26, 22, 18)
        )

    val dashboardTotalReachFormatted: StateFlow<String> = segments
        .map { list ->
            if (list.isEmpty()) "0"
            else {
                // Multi-channel lookalike reach projection based on saved segments
                val totalCore = list.sumOf { it.audienceSize }
                val projected = (totalCore * 1.5738).roundToInt()
                SegmentaEngine.formatAudienceCount(projected)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "2,4 jt"
        )

    val dashboardMonthlyGrowthText: StateFlow<String> = segments
        .map { list ->
            if (list.isEmpty()) "+0,0% bulan ini"
            else {
                val pct = (8.2 + (list.size * 0.84)).let {
                    String.format("%.1f", it).replace('.', ',')
                }
                "+$pct% bulan ini"
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = "+12,4% bulan ini"
        )

    init {
        viewModelScope.launch {
            try {
                repository.ensureSeeded()
            } finally {
                _isInitializing.value = false
            }
        }
    }

    private fun computeDashboardDistribution(list: List<AudienceSegment>): CategoryDistribution {
        if (list.isEmpty()) return CategoryDistribution(25, 25, 25, 25)
        // Weighted by matchScore & primary category presence
        var p = 0.0
        var b = 0.0
        var d = 0.0
        var g = 0.0
        list.forEach { seg ->
            val w = seg.matchScore.toDouble()
            p += seg.distribution.psikografis * w + if (seg.primaryCategory == SegmentationCategory.PSIKOGRAFIS) 380 else 0
            b += seg.distribution.perilaku * w + if (seg.primaryCategory == SegmentationCategory.PERILAKU) 340 else 0
            d += seg.distribution.demografis * w + if (seg.primaryCategory == SegmentationCategory.DEMOGRAFIS) 300 else 0
            g += seg.distribution.geografis * w + if (seg.primaryCategory == SegmentationCategory.GEOGRAFIS) 260 else 0
        }
        val total = (p + b + d + g).coerceAtLeast(1.0)
        val pPct = ((p * 100.0) / total).roundToInt()
        val bPct = ((b * 100.0) / total).roundToInt()
        val dPct = ((d * 100.0) / total).roundToInt()
        val gPct = (100 - pPct - bPct - dPct).coerceAtLeast(1)
        return CategoryDistribution(pPct, bPct, dPct, gPct)
    }

    // Auth / Onboarding actions
    fun enterDemoMode() {
        viewModelScope.launch {
            repository.enterDemoMode()
            emitEvent("Masuk ke Mode Demo (Data Simulasi)")
        }
    }

    fun loginOrRegisterLocal(name: String, email: String, role: String, isRegister: Boolean) {
        viewModelScope.launch {
            repository.loginOrRegisterLocal(name, email, role, isRegister)
            emitEvent(if (isRegister) "Akun lokal berhasil dibuat" else "Berhasil masuk")
        }
    }

    fun updateProfile(name: String, email: String, role: String, avatarIndex: Int) {
        val current = user.value ?: return
        viewModelScope.launch {
            repository.updateProfile(
                current.copy(
                    name = name.trim().ifBlank { current.name },
                    email = email.trim().ifBlank { current.email },
                    role = role.trim().ifBlank { current.role },
                    avatarIndex = avatarIndex
                )
            )
            emitEvent("Profil berhasil diperbarui")
        }
    }

    fun logout() {
        val current = user.value ?: return
        viewModelScope.launch {
            repository.logout(current)
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData(keepLoggedIn = true)
            _builderDraft.value = SegmentBuilderDraft()
            emitEvent("Data simulasi dikembalikan ke kondisi awal")
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    // Segment Builder updates
    fun updateDraftName(name: String) {
        _builderDraft.update { it.copy(name = name) }
    }

    fun updateDraftCategoryOverride(category: SegmentationCategory?) {
        _builderDraft.update { it.copy(primaryCategory = category) }
    }

    fun updateDraftAgeRange(min: Int, max: Int) {
        _builderDraft.update { it.copy(ageMin = min.coerceAtMost(max), ageMax = max.coerceAtLeast(min)) }
    }

    fun updateDraftGender(gender: String) {
        _builderDraft.update { it.copy(gender = gender) }
    }

    fun toggleDraftStatus(status: String) {
        _builderDraft.update { draft ->
            val next = draft.statuses.toMutableSet()
            if (next.contains(status)) next.remove(status) else next.add(status)
            draft.copy(statuses = next)
        }
    }

    fun toggleDraftIncome(income: String) {
        _builderDraft.update { draft ->
            val next = draft.incomeLevels.toMutableSet()
            if (next.contains(income)) next.remove(income) else next.add(income)
            draft.copy(incomeLevels = next)
        }
    }

    fun toggleDraftLocation(location: String) {
        _builderDraft.update { draft ->
            val next = draft.locations.toMutableSet()
            if (next.contains(location)) next.remove(location) else next.add(location)
            draft.copy(locations = next)
        }
    }

    fun addCustomLocation(location: String) {
        val clean = location.trim()
        if (clean.isBlank()) return
        _builderDraft.update { draft ->
            draft.copy(
                locations = draft.locations + clean,
                customLocations = (draft.customLocations + clean).distinct()
            )
        }
    }

    fun toggleDraftInterest(interest: String) {
        _builderDraft.update { draft ->
            val next = draft.interests.toMutableSet()
            if (next.contains(interest)) next.remove(interest) else next.add(interest)
            draft.copy(interests = next)
        }
    }

    fun addCustomInterest(interest: String) {
        val clean = interest.trim()
        if (clean.isBlank()) return
        _builderDraft.update { draft ->
            draft.copy(
                interests = draft.interests + clean,
                customInterests = (draft.customInterests + clean).distinct()
            )
        }
    }

    fun updateDraftSocialActivity(value: String) {
        _builderDraft.update { it.copy(socialActivity = value) }
    }

    fun updateDraftShoppingHabit(value: String) {
        _builderDraft.update { it.copy(shoppingHabit = value) }
    }

    fun updateDraftActiveTime(value: String) {
        _builderDraft.update { it.copy(activeTimeWindow = value) }
    }

    fun updateDraftEngagementFreq(value: String) {
        _builderDraft.update { it.copy(engagementFrequency = value) }
    }

    fun toggleDraftPlatform(platform: String) {
        _builderDraft.update { draft ->
            val next = draft.preferredPlatforms.toMutableSet()
            if (next.contains(platform)) {
                if (next.size > 1) next.remove(platform)
            } else {
                next.add(platform)
            }
            draft.copy(preferredPlatforms = next)
        }
    }

    fun loadSegmentForEdit(segment: AudienceSegment) {
        val defaultLocs = setOf("Jakarta", "Bogor", "Depok", "Tangerang", "Bekasi")
        val defaultInts = setOf("Eco-friendly", "Kuliner", "Musik", "Fashion", "Gaming")
        _builderDraft.value = SegmentBuilderDraft(
            editingSegmentId = segment.id,
            name = segment.name,
            primaryCategory = segment.primaryCategory,
            ageMin = segment.ageMin,
            ageMax = segment.ageMax,
            gender = segment.gender,
            statuses = segment.statuses.toSet(),
            incomeLevels = segment.incomeLevels.toSet(),
            locations = segment.locations.toSet(),
            customLocations = segment.locations.filter { it !in defaultLocs },
            interests = segment.interests.toSet(),
            customInterests = segment.interests.filter { it !in defaultInts },
            socialActivity = segment.socialActivity,
            shoppingHabit = segment.shoppingHabit,
            activeTimeWindow = segment.activeTimeWindow,
            engagementFrequency = segment.engagementFrequency,
            preferredPlatforms = segment.preferredPlatforms.toSet()
        )
    }

    fun resetBuilderDraft() {
        _builderDraft.value = SegmentBuilderDraft()
    }

    fun saveDraftSegment(customName: String? = null, onSaved: (AudienceSegment) -> Unit = {}) {
        val draft = _builderDraft.value.let {
            if (!customName.isNullOrBlank()) it.copy(name = customName.trim()) else it
        }
        val computed = SegmentaEngine.calculateDraftMetrics(draft)
        val isEdit = draft.editingSegmentId != null
        viewModelScope.launch {
            repository.saveSegment(computed, isEdit = isEdit)
            _selectedSegmentId.value = computed.id
            _builderDraft.value = SegmentBuilderDraft()
            emitEvent(
                if (isEdit) "Segmen \"${computed.name}\" diperbarui"
                else "Segmen \"${computed.name}\" berhasil disimpan"
            )
            onSaved(computed)
        }
    }

    fun deleteSegment(segment: AudienceSegment) {
        viewModelScope.launch {
            repository.deleteSegment(segment)
            if (_selectedSegmentId.value == segment.id) {
                _selectedSegmentId.value = null
            }
            emitEvent("Segmen \"${segment.name}\" dihapus")
        }
    }

    // Search & filter on Saved Segments
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategoryFilter(category: SegmentationCategory?) {
        _categoryFilter.value = category
    }

    fun updateSortOption(sort: SegmentSortOption) {
        _sortOption.value = sort
    }

    fun selectSegment(segmentId: String) {
        _selectedSegmentId.value = segmentId
    }

    fun updateInsightPeriod(period: InsightPeriod) {
        _insightPeriod.value = period
    }

    // Campaign creation & brief generation
    fun createCampaign(
        name: String,
        goal: String,
        brandOrOrg: String,
        segment: AudienceSegment,
        keyMessage: String,
        platforms: List<String>,
        budgetIdr: Long,
        period: String,
        customBudgetAllocation: List<BudgetItem>? = null,
        onCreated: (Campaign) -> Unit
    ) {
        val rec = SegmentaEngine.generateRecommendation(segment)
        val chosenPlatforms = platforms.ifEmpty { rec.recommendedChannels.map { it.platform } }
        val channelStrategy = buildChannelAllocations(chosenPlatforms, rec.recommendedChannels)
        val finalBudgetAllocation = customBudgetAllocation?.takeIf {
            it.isNotEmpty() && it.sumOf { item -> item.percentage } == 100
        } ?: rec.budgetAllocation
        val newCampaign = Campaign(
            id = "camp-${System.currentTimeMillis()}",
            name = name.trim(),
            goal = goal.trim(),
            brandOrOrg = brandOrOrg.trim(),
            segmentId = segment.id,
            segmentName = segment.name,
            keyMessage = keyMessage.trim(),
            platforms = chosenPlatforms,
            budgetIdr = budgetIdr,
            period = period.trim(),
            briefSummary = "Kampanye ${name.trim()} oleh ${brandOrOrg.trim()} dirancang untuk tujuan ${goal.trim().lowercase()} kepada segmen ${segment.name} selama $period dengan total anggaran ${SegmentaEngine.formatCurrencyIdr(budgetIdr)}.",
            targetAudienceSummary = "${segment.name} (${SegmentaEngine.formatAudienceCount(segment.audienceSize)} audiens • Skor kecocokan ${segment.matchScore}/100 • Usia ${segment.ageMin}–${segment.ageMax} thn • ${segment.locations.joinToString(", ").ifBlank { "Urban" }}).",
            kpis = listOf(
                "Estimasi Reach: ${SegmentaEngine.formatAudienceCount((segment.audienceSize * 0.72).roundToInt())} impresi (Simulasi)",
                "Target Engagement Rate: >= ${segment.engagementRate.toString().replace('.', ',')}%",
                "Target Konversi / Aksi CTA: >= ${segment.conversionRate.toString().replace('.', ',')}% pada ${chosenPlatforms.firstOrNull() ?: "kanal utama"}"
            ),
            channelStrategy = channelStrategy,
            budgetAllocation = finalBudgetAllocation,
            contentIdeas = rec.contentIdeas,
            status = "Aktif",
            createdAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveCampaign(newCampaign)
            emitEvent("Campaign brief \"${newCampaign.name}\" berhasil dibuat")
            onCreated(newCampaign)
        }
    }

    private fun buildChannelAllocations(
        selectedPlatforms: List<String>,
        fallback: List<ChannelAllocation>
    ): List<ChannelAllocation> {
        if (selectedPlatforms.isEmpty()) return fallback
        val weights = when (selectedPlatforms.size) {
            1 -> listOf(100)
            2 -> listOf(60, 40)
            3 -> listOf(45, 35, 20)
            4 -> listOf(40, 30, 20, 10)
            else -> {
                val base = 100 / selectedPlatforms.size
                val rem = 100 - base * selectedPlatforms.size
                List(selectedPlatforms.size) { idx -> if (idx == 0) base + rem else base }
            }
        }
        return selectedPlatforms.mapIndexed { idx, p ->
            val note = fallback.firstOrNull { it.platform.equals(p, ignoreCase = true) }?.formatNote
                ?: "Konten visual & CTA interaktif terarah"
            ChannelAllocation(p, weights[idx], note)
        }
    }

    fun deleteCampaign(campaign: Campaign) {
        viewModelScope.launch {
            repository.deleteCampaign(campaign)
            emitEvent("Kampanye \"${campaign.name}\" dihapus")
        }
    }

    // Segmenta AI
    fun askSegmentaAi(prompt: String) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isBlank()) return
        val currentSeg = selectedSegment.value
        val persona: AudiencePersona? = currentSeg?.let { SegmentaEngine.generatePersona(it) }
        val rec: CampaignRecommendation? = currentSeg?.let { SegmentaEngine.generateRecommendation(it) }

        val userMsg = AiChatMessage(
            id = "u-${System.currentTimeMillis()}",
            isUser = true,
            text = cleanPrompt
        )
        _aiMessages.update { it + userMsg }
        _aiError.value = null
        _isAiLoading.value = true

        viewModelScope.launch {
            try {
                val result = aiRepository.analyzeSegment(currentSeg, persona, rec, cleanPrompt)
                result.onSuccess { reply ->
                    _aiMessages.update {
                        it + AiChatMessage(
                            id = "ai-${System.currentTimeMillis()}",
                            isUser = false,
                            text = reply
                        )
                    }
                }.onFailure { err ->
                    _aiError.value = err.localizedMessage ?: "Gagal memproses analisis AI."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiError.value = e.localizedMessage ?: "Terjadi kesalahan saat menganalisis."
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    fun emitEvent(message: String) {
        viewModelScope.launch {
            _events.emit(message)
        }
    }

    class Factory(
        private val repository: SegmentaRepository,
        private val aiRepository: SegmentaAiRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SegmentaViewModel(repository, aiRepository) as T
        }
    }
}
