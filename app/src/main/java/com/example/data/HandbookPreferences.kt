package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ChapterId
import com.example.model.ReadingTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.handbookDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "duty_officer_handbook_prefs",
)

data class StoredHandbookPrefs(
    val readingTheme: ReadingTheme = ReadingTheme.LIGHT,
    val lastChapterId: ChapterId = ChapterId.COVER,
    val completedStepIds: Set<String> = emptySet(),
)

class HandbookPreferences(private val context: Context) {

    private object Keys {
        val READING_THEME = stringPreferencesKey("reading_theme")
        val LAST_CHAPTER = stringPreferencesKey("last_chapter")
        val COMPLETED_STEPS = stringSetPreferencesKey("completed_steps")
    }

    val preferencesFlow: Flow<StoredHandbookPrefs> = context.handbookDataStore.data.map { prefs ->
        StoredHandbookPrefs(
            readingTheme = ReadingTheme.fromKey(prefs[Keys.READING_THEME]),
            lastChapterId = ChapterId.fromKey(prefs[Keys.LAST_CHAPTER]),
            completedStepIds = prefs[Keys.COMPLETED_STEPS] ?: emptySet(),
        )
    }

    suspend fun saveTheme(theme: ReadingTheme) {
        context.handbookDataStore.edit { prefs ->
            prefs[Keys.READING_THEME] = theme.key
        }
    }

    suspend fun saveLastChapter(chapterId: ChapterId) {
        context.handbookDataStore.edit { prefs ->
            prefs[Keys.LAST_CHAPTER] = chapterId.key
        }
    }

    suspend fun saveCompletedSteps(stepIds: Set<String>) {
        context.handbookDataStore.edit { prefs ->
            prefs[Keys.COMPLETED_STEPS] = stepIds
        }
    }
}
