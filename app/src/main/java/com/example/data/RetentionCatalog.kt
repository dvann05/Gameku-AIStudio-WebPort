package com.example.data

import java.util.Calendar

data class DailyLoginRewardDef(
    val day: Int,
    val title: String,
    val goldReward: Long,
    val xpReward: Long,
    val itemId: String,
    val itemQty: Int
)

data class AchievementTitleDef(
    val index: Int,
    val title: String,
    val requirementText: String,
    val colorHex: Long,
    val isUnlocked: (PlayerSave) -> Boolean
)

data class QuickEmoteDef(
    val id: String,
    val badge: String,
    val text: String
)

object RetentionCatalog {
    const val KEY_DQ_DAY = "dq_day"
    const val KEY_LOGIN_STREAK = "login_streak"
    const val KEY_LOGIN_CLAIMED_DAY = "login_claimed_day"
    const val KEY_EQUIPPED_TITLE_IDX = "equipped_title_idx"

    fun todayKey(): Long {
        val cal = Calendar.getInstance()
        val y = cal.get(Calendar.YEAR).toLong()
        val m = (cal.get(Calendar.MONTH) + 1).toLong()
        val d = cal.get(Calendar.DAY_OF_MONTH).toLong()
        return y * 10000L + m * 100L + d
    }

    val loginRewards: List<DailyLoginRewardDef> = listOf(
        DailyLoginRewardDef(1, "Hari 1", 150L, 60L, "wheat_seed", 4),
        DailyLoginRewardDef(2, "Hari 2", 250L, 90L, "health_potion", 3),
        DailyLoginRewardDef(3, "Hari 3", 400L, 130L, "bread", 4),
        DailyLoginRewardDef(4, "Hari 4", 600L, 180L, "corn_seed", 5),
        DailyLoginRewardDef(5, "Hari 5", 900L, 240L, "health_potion", 5),
        DailyLoginRewardDef(6, "Hari 6", 1250L, 320L, "iron_ore", 4),
        DailyLoginRewardDef(7, "Hari 7", 2200L, 520L, "crystal", 3)
    )

    val achievementTitles: List<AchievementTitleDef> = listOf(
        AchievementTitleDef(
            index = 0,
            title = "Otomatis (Kekuasaan)",
            requirementText = "Mengikuti tingkat Kekuasaan saat ini",
            colorHex = 0xFFF2C14E,
            isUnlocked = { true }
        ),
        AchievementTitleDef(
            index = 1,
            title = "Penebang Andal",
            requirementText = "Tebang 15 pohon di Lembah",
            colorHex = 0xFF81C784,
            isUnlocked = { (it.questProgress["trees_chopped"] ?: 0L) >= 15L }
        ),
        AchievementTitleDef(
            index = 2,
            title = "Penambang Kristal",
            requirementText = "Tambang 15 batu atau bijih",
            colorHex = 0xFF4FC3F7,
            isUnlocked = { (it.questProgress["ores_mined"] ?: 0L) >= 15L }
        ),
        AchievementTitleDef(
            index = 3,
            title = "Pemancing Ulung",
            requirementText = "Tangkap 10 ikan di perairan",
            colorHex = 0xFF26C6DA,
            isUnlocked = { (it.questProgress["fish_caught"] ?: 0L) >= 10L }
        ),
        AchievementTitleDef(
            index = 4,
            title = "Petani Kaya",
            requirementText = "Panen 15 tanaman atau miliki 1.500 Emas",
            colorHex = 0xFFAED581,
            isUnlocked = { (it.questProgress["crops_harvested"] ?: 0L) >= 15L || it.gold >= 1500L }
        ),
        AchievementTitleDef(
            index = 5,
            title = "Pemburu Monster",
            requirementText = "Kalahkan 25 monster perbatasan",
            colorHex = 0xFFFF8A65,
            isUnlocked = { (it.questProgress["monsters_slain"] ?: 0L) >= 25L }
        ),
        AchievementTitleDef(
            index = 6,
            title = "Penakluk Boss",
            requirementText = "Kalahkan 1 World Boss Raid",
            colorHex = 0xFFFFD54F,
            isUnlocked = { (it.questProgress["bosses_raided"] ?: 0L) >= 1L }
        ),
        AchievementTitleDef(
            index = 7,
            title = "Ksatria Lembah",
            requirementText = "Capai Level 10",
            colorHex = 0xFF90CAF9,
            isUnlocked = { it.level >= 10L }
        ),
        AchievementTitleDef(
            index = 8,
            title = "Penguasa Lembah",
            requirementText = "Capai Level 20 atau Kekuasaan 2.500+",
            colorHex = 0xFFCE93D8,
            isUnlocked = { it.level >= 20L || it.powerScore >= 2500L }
        )
    )

    fun resolveDisplayTitle(save: PlayerSave): String {
        val idx = (save.questProgress[KEY_EQUIPPED_TITLE_IDX] ?: 0L).toInt()
        if (idx <= 0) return save.sovereignTitle
        val def = achievementTitles.firstOrNull { it.index == idx }
        return if (def != null && def.isUnlocked(save)) def.title else save.sovereignTitle
    }

    fun resolveTitleColor(save: PlayerSave): Long {
        val idx = (save.questProgress[KEY_EQUIPPED_TITLE_IDX] ?: 0L).toInt()
        val def = achievementTitles.firstOrNull { it.index == idx }
        return if (def != null && idx > 0 && def.isUnlocked(save)) def.colorHex else 0xFFF2C14E
    }

    fun canClaimDailyLogin(save: PlayerSave): Boolean {
        val claimedDay = save.questProgress[KEY_LOGIN_CLAIMED_DAY] ?: 0L
        return claimedDay != todayKey()
    }

    fun nextLoginDay(save: PlayerSave): Int {
        val streak = (save.questProgress[KEY_LOGIN_STREAK] ?: 0L).toInt()
        return if (canClaimDailyLogin(save)) {
            (streak % 7) + 1
        } else {
            streak.coerceIn(1, 7)
        }
    }

    val quickEmotes: List<QuickEmoteDef> = listOf(
        QuickEmoteDef("halo", "👋", "Halo!"),
        QuickEmoteDef("boss", "🔥", "Bantu Boss!"),
        QuickEmoteDef("mantap", "👍", "Mantap!"),
        QuickEmoteDef("haha", "😄", "Haha!"),
        QuickEmoteDef("mancing", "🎣", "Mancing yuk!"),
        QuickEmoteDef("party", "⚔️", "Party yuk!"),
        QuickEmoteDef("makasih", "🙏", "Makasih!"),
        QuickEmoteDef("gg", "🏆", "GG!")
    )
}
