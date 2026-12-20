package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HandbookContent
import com.example.data.HandbookPreferences
import com.example.model.Chapter
import com.example.model.ChapterId
import com.example.model.HandbookTab
import com.example.model.MessageTemplate
import com.example.model.ReadingTheme
import com.example.model.SearchEntry
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AckTimerStatus {
    IDLE,
    RUNNING,
    PAUSED,
    ACKNOWLEDGED,
    EXPIRED,
}

data class AckTimerState(
    val totalSeconds: Int = 360,
    val remainingSeconds: Int = 360,
    val status: AckTimerStatus = AckTimerStatus.IDLE,
) {
    val progress: Float
        get() = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)

    val formattedTime: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return "%d:%02d".format(mins, secs)
        }
}

data class HandbookUiState(
    val activeTab: HandbookTab = HandbookTab.HANDBOOK,
    val currentChapterIndex: Int = 0,
    val readingTheme: ReadingTheme = ReadingTheme.LIGHT,
    val completedStepIds: Set<String> = emptySet(),
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val searchResults: List<SearchEntry> = emptyList(),
    val activeFillTemplate: MessageTemplate? = null,
    val templateFieldValues: Map<String, String> = emptyMap(),
    val ackTimer: AckTimerState = AckTimerState(),
) {
    val chapters: List<Chapter>
        get() = HandbookContent.chapters

    val currentChapter: Chapter
        get() = chapters[currentChapterIndex.coerceIn(chapters.indices)]

    val readingProgress: Float
        get() = (currentChapterIndex + 1).toFloat() / chapters.size.toFloat()

    val canGoPrevious: Boolean
        get() = currentChapterIndex > 0

    val canGoNext: Boolean
        get() = currentChapterIndex < chapters.lastIndex
}

class HandbookViewModel(
    private val preferences: HandbookPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HandbookUiState())
    val uiState: StateFlow<HandbookUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            preferences.preferencesFlow.collect { stored ->
                val idx = HandbookContent.chapters.indexOfFirst { it.id == stored.lastChapterId }
                    .takeIf { it >= 0 } ?: 0
                _uiState.update { current ->
                    current.copy(
                        readingTheme = stored.readingTheme,
                        currentChapterIndex = idx,
                        completedStepIds = stored.completedStepIds,
                    )
                }
            }
        }
    }

    fun selectTab(tab: HandbookTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectChapter(chapterId: ChapterId) {
        val idx = HandbookContent.chapters.indexOfFirst { it.id == chapterId }
        if (idx == -1) return
        _uiState.update {
            it.copy(
                activeTab = HandbookTab.HANDBOOK,
                currentChapterIndex = idx,
                isSearchOpen = false,
                searchQuery = "",
                searchResults = emptyList(),
            )
        }
        viewModelScope.launch {
            preferences.saveLastChapter(chapterId)
        }
    }

    fun nextChapter() {
        val current = _uiState.value
        if (current.canGoNext) {
            selectChapter(current.chapters[current.currentChapterIndex + 1].id)
        }
    }

    fun previousChapter() {
        val current = _uiState.value
        if (current.canGoPrevious) {
            selectChapter(current.chapters[current.currentChapterIndex - 1].id)
        }
    }

    fun cycleTheme() {
        val next = _uiState.value.readingTheme.next()
        setTheme(next)
    }

    fun setTheme(theme: ReadingTheme) {
        _uiState.update { it.copy(readingTheme = theme) }
        viewModelScope.launch {
            preferences.saveTheme(theme)
        }
    }

    fun toggleStep(stepId: String) {
        val updated = _uiState.value.completedStepIds.toMutableSet().apply {
            if (!add(stepId)) remove(stepId)
        }
        _uiState.update { it.copy(completedStepIds = updated) }
        viewModelScope.launch {
            preferences.saveCompletedSteps(updated)
        }
    }

    fun resetSteps(stepIds: List<String>) {
        val updated = _uiState.value.completedStepIds - stepIds.toSet()
        _uiState.update { it.copy(completedStepIds = updated) }
        viewModelScope.launch {
            preferences.saveCompletedSteps(updated)
        }
    }

    fun openSearch() {
        _uiState.update { it.copy(isSearchOpen = true) }
    }

    fun closeSearch() {
        _uiState.update {
            it.copy(
                isSearchOpen = false,
                searchQuery = "",
                searchResults = emptyList(),
            )
        }
    }

    fun updateSearchQuery(query: String) {
        val trimmed = query.trim().lowercase()
        val matches = if (trimmed.isEmpty()) {
            emptyList()
        } else {
            HandbookContent.searchIndex.filter { entry ->
                entry.title.lowercase().contains(trimmed) ||
                    entry.description.lowercase().contains(trimmed) ||
                    entry.chapterId.shortTitle.lowercase().contains(trimmed)
            }
        }
        _uiState.update {
            it.copy(
                searchQuery = query,
                searchResults = matches,
            )
        }
    }

    fun openTemplateFiller(template: MessageTemplate) {
        _uiState.update {
            it.copy(
                activeFillTemplate = template,
                templateFieldValues = emptyMap(),
            )
        }
    }

    fun closeTemplateFiller() {
        _uiState.update {
            it.copy(
                activeFillTemplate = null,
                templateFieldValues = emptyMap(),
            )
        }
    }

    fun updateTemplateField(fieldKey: String, value: String) {
        _uiState.update { state ->
            state.copy(
                templateFieldValues = state.templateFieldValues + (fieldKey to value),
            )
        }
    }

    fun clearTemplateFields() {
        _uiState.update { it.copy(templateFieldValues = emptyMap()) }
    }

    // Live 6-Minute Page Acknowledgment Countdown Timer
    fun startOrResumeTimer() {
        val current = _uiState.value.ackTimer
        val startFrom = when (current.status) {
            AckTimerStatus.IDLE, AckTimerStatus.ACKNOWLEDGED, AckTimerStatus.EXPIRED -> current.totalSeconds
            AckTimerStatus.PAUSED -> current.remainingSeconds
            AckTimerStatus.RUNNING -> return
        }

        _uiState.update {
            it.copy(
                ackTimer = current.copy(
                    remainingSeconds = startFrom,
                    status = AckTimerStatus.RUNNING,
                ),
            )
        }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var finished = false
                _uiState.update { state ->
                    val timer = state.ackTimer
                    if (timer.status != AckTimerStatus.RUNNING) {
                        finished = true
                        state
                    } else if (timer.remainingSeconds <= 1) {
                        finished = true
                        state.copy(
                            ackTimer = timer.copy(
                                remainingSeconds = 0,
                                status = AckTimerStatus.EXPIRED,
                            ),
                        )
                    } else {
                        state.copy(
                            ackTimer = timer.copy(
                                remainingSeconds = timer.remainingSeconds - 1,
                            ),
                        )
                    }
                }
                if (finished) break
            }
        }
    }

    fun pauseTimer() {
        timerJob?.cancel()
        _uiState.update { state ->
            if (state.ackTimer.status == AckTimerStatus.RUNNING) {
                state.copy(ackTimer = state.ackTimer.copy(status = AckTimerStatus.PAUSED))
            } else {
                state
            }
        }
    }

    fun acknowledgeTimer() {
        timerJob?.cancel()
        _uiState.update { state ->
            state.copy(ackTimer = state.ackTimer.copy(status = AckTimerStatus.ACKNOWLEDGED))
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(ackTimer = AckTimerState()) }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    class Factory(private val preferences: HandbookPreferences) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HandbookViewModel(preferences) as T
        }
    }
}
