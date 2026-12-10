package dev.horizonhome.data.model

/** Kind of launchable entry. Each type gets its own launcher in later phases. */
enum class EntryType { ANDROID, SWITCH, EMULATOR }

/**
 * One tile in the HOME library. Matches the JSON schema from the plan
 * (id, packageName, title, icon, type, category); persistence arrives in Phase 4.
 */
data class LibraryEntry(
    val id: String,
    val title: String,
    val type: EntryType = EntryType.ANDROID,
    val packageName: String? = null,
    val iconPath: String? = null,
    val category: String = "Games",
    val sortOrder: Int = 0,
)
