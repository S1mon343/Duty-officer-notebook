package com.example.model

enum class ReadingTheme(val key: String) {
    LIGHT("light"),
    SEPIA("sepia"),
    DARK("dark");

    fun next(): ReadingTheme = when (this) {
        LIGHT -> SEPIA
        SEPIA -> DARK
        DARK -> LIGHT
    }

    companion object {
        fun fromKey(key: String?): ReadingTheme =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class HandbookTab {
    HANDBOOK,
    TEMPLATES,
    QUICK_REF,
}

enum class ChapterId(val key: String, val badge: String, val shortTitle: String) {
    COVER("cover", "★", "Cover & Overview"),
    CH1("ch1", "1", "Availability & Swaps"),
    CH2("ch2", "2", "Incident Response"),
    CH3("ch3", "3", "TFB & Strike Teams"),
    CH4("ch4", "4", "Air Base & Appliances"),
    CH5("ch5", "5", "Equipment & Logistics"),
    CH6("ch6", "6", "Admin & Enquiries");

    companion object {
        fun fromKey(key: String?): ChapterId =
            entries.firstOrNull { it.key == key } ?: COVER
    }
}

enum class CalloutTone {
    ALERT,
    WARNING,
    INFO,
    SUCCESS,
}

enum class StatAccent {
    NONE,
    LEFT_CRIMSON,
    TOP_CRIMSON,
    TOP_BLUE,
}

data class TextSpan(
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
)

data class RichParagraph(
    val spans: List<TextSpan>,
) {
    constructor(plain: String) : this(listOf(TextSpan(plain)))
}

data class StatCardData(
    val label: String,
    val value: String,
    val description: String,
    val accent: StatAccent = StatAccent.NONE,
    val highlightValueCrimson: Boolean = false,
)

data class WorkflowStep(
    val id: String,
    val number: Int,
    val title: String,
    val description: RichParagraph,
    val isCritical: Boolean = false,
)

data class DetailCardData(
    val eyebrow: String,
    val title: String,
    val body: RichParagraph,
    val criticalNote: String? = null,
)

data class ChannelInfo(
    val name: String,
    val description: String,
)

sealed interface ContentBlock {
    data class StatGrid(val cards: List<StatCardData>) : ContentBlock

    data class Callout(
        val tone: CalloutTone,
        val title: String,
        val paragraphs: List<RichParagraph> = emptyList(),
        val bullets: List<RichParagraph> = emptyList(),
        val showAckTimer: Boolean = false,
    ) : ContentBlock

    data class SectionHeading(val text: String) : ContentBlock

    data class BodyText(val paragraph: RichParagraph) : ContentBlock

    data class WorkflowChecklist(
        val checklistId: String,
        val intro: String? = null,
        val steps: List<WorkflowStep>,
    ) : ContentBlock

    data class DetailCardGrid(val cards: List<DetailCardData>) : ContentBlock

    data class ChannelDirectory(
        val title: String,
        val channels: List<ChannelInfo>,
    ) : ContentBlock

    data class EmbeddedTemplate(val templateId: String) : ContentBlock
}

data class Chapter(
    val id: ChapterId,
    val eyebrow: String,
    val title: String,
    val leadText: String? = null,
    val blocks: List<ContentBlock>,
)

data class TemplateField(
    val key: String,
    val label: String,
    val placeholder: String,
)

data class MessageTemplate(
    val id: String,
    val headerTitle: String,
    val shortTitle: String,
    val channelName: String,
    val chapterId: ChapterId,
    val rawText: String,
    val fields: List<TemplateField>,
) {
    fun render(values: Map<String, String>): String {
        var result = rawText
        fields.forEach { field ->
            val userValue = values[field.key]?.trim().orEmpty()
            if (userValue.isNotEmpty()) {
                result = result.replace(field.placeholder, userValue)
            }
        }
        return result
    }
}

data class SearchEntry(
    val chapterId: ChapterId,
    val title: String,
    val description: String,
)
