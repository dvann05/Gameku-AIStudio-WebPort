package com.example.data

import androidx.compose.ui.graphics.Color

enum class CosmeticSlot(val label: String) {
    OUTFIT("Kostum"),
    HAT("Kepala"),
    CAPE("Jubah"),
    AURA("Aura"),
    TELEPORT("Teleportasi")
}

data class SkinToneDef(
    val id: String,
    val name: String,
    val hex: Long
) {
    val color: Color get() = Color(hex)
}

data class HairStyleDef(
    val id: String,
    val name: String
)

data class HairColorDef(
    val id: String,
    val name: String,
    val hex: Long
) {
    val color: Color get() = Color(hex)
}

data class CosmeticItemDef(
    val id: String,
    val slot: CosmeticSlot,
    val name: String,
    val rarity: String,
    val description: String,
    val goldPrice: Int,
    val powerBonus: Int,
    val primaryHex: Long,
    val accentHex: Long
) {
    val primaryColor: Color get() = Color(primaryHex)
    val accentColor: Color get() = Color(accentHex)
}

data class CharacterTierDef(
    val tier: Int,
    val name: String,
    val levelRangeLabel: String,
    val minLevel: Int,
    val bonusAtk: Int,
    val bonusHp: Int,
    val bonusDef: Int,
    val accentHex: Long,
    val description: String
) {
    val accentColor: Color get() = Color(accentHex)
}

object CharacterTiers {
    val all: List<CharacterTierDef> = listOf(
        CharacterTierDef(
            tier = 1,
            name = "Tier 1 • Pemula Lembah",
            levelRangeLabel = "Lv. 1–5",
            minLevel = 1,
            bonusAtk = 0,
            bonusHp = 0,
            bonusDef = 0,
            accentHex = 0xFF8FB996,
            description = "Rompi kulit petualang ringan untuk memulai perjalanan di Lembah Agung."
        ),
        CharacterTierDef(
            tier = 2,
            name = "Tier 2 • Penjelajah Perak",
            levelRangeLabel = "Lv. 5–10",
            minLevel = 5,
            bonusAtk = 2,
            bonusHp = 15,
            bonusDef = 1,
            accentHex = 0xFF4CC9F0,
            description = "Zirah besi perak tangguh untuk berburu dan menjelajah lebih jauh."
        ),
        CharacterTierDef(
            tier = 3,
            name = "Tier 3 • Ksatria Fajar",
            levelRangeLabel = "Lv. 10–20",
            minLevel = 10,
            bonusAtk = 5,
            bonusHp = 35,
            bonusDef = 2,
            accentHex = 0xFF9B72FF,
            description = "Baju baja tempaan fajar berjubah merah yang seimbang antara kecepatan dan pertahanan."
        ),
        CharacterTierDef(
            tier = 4,
            name = "Tier 4 • Panglima Aether",
            levelRangeLabel = "Lv. 20–35",
            minLevel = 20,
            bonusAtk = 9,
            bonusHp = 65,
            bonusDef = 4,
            accentHex = 0xFFF2C14E,
            description = "Zirah kristal putih-emas berjubah biru Aether pilihan para penakluk monster elit."
        ),
        CharacterTierDef(
            tier = 5,
            name = "Tier 5 • Penguasa Lembah",
            levelRangeLabel = "Lv. 35–50",
            minLevel = 35,
            bonusAtk = 14,
            bonusHp = 100,
            bonusDef = 6,
            accentHex = 0xFFFF5A5F,
            description = "Armor legendaris hitam-api abadi, puncak kejayaan sang penguasa Lembah Agung."
        )
    )

    fun byTier(tier: Int): CharacterTierDef = all.firstOrNull { it.tier == tier } ?: all.first()

    fun isUnlocked(tier: Int, playerLevel: Long): Boolean = playerLevel >= byTier(tier).minLevel
}

data class CharacterAppearance(
    val skinId: String = "skin_warm",
    val hairStyle: String = "pendek",
    val hairColor: String = "hair_ebony",
    val outfitId: String = "tunic_emerald",
    val hatId: String = "hat_explorer",
    val capeId: String = "cape_none",
    val auraId: String = "aura_none",
    val teleportEffectId: String = "tp_none",
    val equippedTier: Int = 1,
    val characterCreated: Boolean = false,
    val gender: String = GENDER_MALE
) {
    val isFemaleSword: Boolean
        get() = gender == GENDER_FEMALE_SWORD

    val isMage: Boolean
        get() = gender == GENDER_MAGE

    fun toMap(): Map<String, Any> {
        val out = LinkedHashMap<String, Any>(10)
        out["gender"] = gender
        out["equippedTier"] = equippedTier.coerceIn(1, 5).toLong()
        out["characterCreated"] = characterCreated
        out["outfitId"] = outfitId
        if (teleportEffectId != "tp_none") out["teleportEffectId"] = teleportEffectId
        if (auraId != "aura_none") out["auraId"] = auraId
        if (capeId != "cape_none") out["capeId"] = capeId
        if (out.size < 10) out["hatId"] = hatId
        if (out.size < 10) out["hairColor"] = hairColor
        if (out.size < 10) out["hairStyle"] = hairStyle
        if (out.size < 10) out["skinId"] = skinId
        return out
    }

    companion object {
        const val GENDER_MALE = "male"
        const val GENDER_FEMALE_SWORD = "female_sword"
        const val GENDER_MAGE = "mage"

        fun fromMap(map: Map<*, *>?): CharacterAppearance {
            if (map == null) return CharacterAppearance()
            val rawGender = (map["gender"] as? String)?.takeIf { it.isNotBlank() } ?: GENDER_MALE
            val validGender = when (rawGender) {
                GENDER_FEMALE_SWORD -> GENDER_FEMALE_SWORD
                GENDER_MAGE -> GENDER_MAGE
                else -> GENDER_MALE
            }
            return CharacterAppearance(
                skinId = (map["skinId"] as? String)?.takeIf { it.isNotBlank() } ?: "skin_warm",
                hairStyle = (map["hairStyle"] as? String)?.takeIf { it.isNotBlank() } ?: "pendek",
                hairColor = (map["hairColor"] as? String)?.takeIf { it.isNotBlank() } ?: "hair_ebony",
                outfitId = (map["outfitId"] as? String)?.takeIf { it.isNotBlank() } ?: "tunic_emerald",
                hatId = (map["hatId"] as? String)?.takeIf { it.isNotBlank() } ?: "hat_explorer",
                capeId = (map["capeId"] as? String)?.takeIf { it.isNotBlank() } ?: "cape_none",
                auraId = (map["auraId"] as? String)?.takeIf { it.isNotBlank() } ?: "aura_none",
                teleportEffectId = (map["teleportEffectId"] as? String)?.takeIf { it.isNotBlank() } ?: "tp_none",
                equippedTier = ((map["equippedTier"] as? Number)?.toInt() ?: 1).coerceIn(1, 5),
                characterCreated = map["characterCreated"] as? Boolean ?: false,
                gender = validGender
            )
        }
    }
}

object CosmeticCatalog {

    val defaultOwnedIds: List<String> = listOf(
        "tunic_emerald",
        "hat_explorer",
        "hat_none",
        "cape_none",
        "aura_none",
        "tp_none"
    )

    val skinTones: List<SkinToneDef> = listOf(
        SkinToneDef("skin_porcelain", "Cerah", 0xFFFCE0C5),
        SkinToneDef("skin_warm", "Hangat", 0xFFF6D4AE),
        SkinToneDef("skin_honey", "Madu", 0xFFE3B182),
        SkinToneDef("skin_bronze", "Sawo", 0xFFC58C5E),
        SkinToneDef("skin_espresso", "Gelap", 0xFF8C5A3C)
    )

    val hairStyles: List<HairStyleDef> = listOf(
        HairStyleDef("pendek", "Klasik"),
        HairStyleDef("panjang", "Panjang"),
        HairStyleDef("kuncir", "Kuncir"),
        HairStyleDef("gelombang", "Bangsawan")
    )

    val hairColors: List<HairColorDef> = listOf(
        HairColorDef("hair_ebony", "Hitam", 0xFF231D1A),
        HairColorDef("hair_chestnut", "Cokelat", 0xFF6B3E26),
        HairColorDef("hair_gold", "Emas", 0xFFE6BA5C),
        HairColorDef("hair_auburn", "Tembaga", 0xFFB5492B),
        HairColorDef("hair_silver", "Perak", 0xFFD2DCE6),
        HairColorDef("hair_mystic", "Zamrud", 0xFF2FA878)
    )

    val cosmetics: List<CosmeticItemDef> = listOf(
        // OUTFITS
        CosmeticItemDef("tunic_emerald", CosmeticSlot.OUTFIT, "Tunik Perintis", "Umum", "Busana penjelajah khas Lembah Agung.", 0, 0, 0xFF216E49, 0xFFF2C14E),
        CosmeticItemDef("farmer_linen", CosmeticSlot.OUTFIT, "Baju Linen Ladang", "Langka", "Kemeja krem dengan suspender kulit elegan.", 120, 45, 0xFF4C77B2, 0xFFE8D7B4),
        CosmeticItemDef("merchant_silk", CosmeticSlot.OUTFIT, "Jubah Sutra Pedagang", "Langka", "Sutra zamrud-emas pilihan para saudagar.", 260, 110, 0xFF1E7E6C, 0xFFF5C84B),
        CosmeticItemDef("knight_plate", CosmeticSlot.OUTFIT, "Zirah Ksatria Baja", "Epik", "Baju besi berlapis perak berukir lambang lembah.", 520, 240, 0xFF7D8E9E, 0xFF3BB8D8),
        CosmeticItemDef("duke_velvet", CosmeticSlot.OUTFIT, "Mantel Beludru Adipati", "Epik", "Beludru merah anggur berkerah bulu putih.", 950, 440, 0xFF8F2438, 0xFFF2C14E),
        CosmeticItemDef("sovereign_gold", CosmeticSlot.OUTFIT, "Jubah Maharaja Emas", "Legendaris", "Busana kerajaan berlapis emas murni & kristal.", 1800, 880, 0xFF252A38, 0xFFFFD65C),

        // HEADGEAR
        CosmeticItemDef("hat_none", CosmeticSlot.HAT, "Tanpa Topi", "Umum", "Tampilkan gaya rambut aslimu dengan bebas.", 0, 0, 0xFF3A5C49, 0xFFB5C7BA),
        CosmeticItemDef("hat_explorer", CosmeticSlot.HAT, "Topi Petualang", "Umum", "Topi kulit klasik penjelajah lembah.", 0, 0, 0xFF7D4B28, 0xFF5D3418),
        CosmeticItemDef("hat_straw", CosmeticSlot.HAT, "Topi Jerami Emas", "Langka", "Topi panen berhias pita merah cerah.", 90, 35, 0xFFE7C568, 0xFFD94E4E),
        CosmeticItemDef("hood_ranger", CosmeticSlot.HAT, "Tudung Penjaga Rimba", "Langka", "Tudung hijau berpinggiran emas misterius.", 220, 95, 0xFF1B5E3F, 0xFFF2C14E),
        CosmeticItemDef("helm_steel", CosmeticSlot.HAT, "Ketopong Ksatria", "Epik", "Helm baja berkilau dengan jambul biru.", 460, 210, 0xFF9AA8B6, 0xFF3BB8D8),
        CosmeticItemDef("tiara_crystal", CosmeticSlot.HAT, "Diadem Kristal Aether", "Epik", "Mahkota ramping bertahta permata ungu menyala.", 880, 400, 0xFFD9E3ED, 0xFFB888FF),
        CosmeticItemDef("crown_sovereign", CosmeticSlot.HAT, "Mahkota Penguasa Agung", "Legendaris", "Mahkota emas bertatahkan rubi simbol kekuasaan tertinggi.", 1500, 750, 0xFFFFD65C, 0xFFE84855),

        // CAPES
        CosmeticItemDef("cape_none", CosmeticSlot.CAPE, "Tanpa Jubah", "Umum", "Tampilan ringan tanpa jubah belakang.", 0, 0, 0xFF3A5C49, 0xFF839B8B),
        CosmeticItemDef("cape_forest", CosmeticSlot.CAPE, "Jubah Rimba", "Langka", "Jubah hijau berkibar lembut tertiup angin.", 160, 65, 0xFF1F6E47, 0xFF3CCB7F),
        CosmeticItemDef("cape_crimson", CosmeticSlot.CAPE, "Jubah Merah Bangsawan", "Epik", "Jubah merah menyala bertepi benang emas.", 380, 170, 0xFFB02535, 0xFFF2C14E),
        CosmeticItemDef("cape_royal_blue", CosmeticSlot.CAPE, "Jubah Safir Kerajaan", "Epik", "Jubah biru safir elegan milik bangsawan tinggi.", 680, 310, 0xFF20549E, 0xFF7FD4FF),
        CosmeticItemDef("cape_aether", CosmeticSlot.CAPE, "Jubah Bintang Aether", "Legendaris", "Jubah ungu kosmik yang memancarkan kilau bintang.", 1250, 600, 0xFF5D34A8, 0xFFE3C2FF),

        // AURAS
        CosmeticItemDef("aura_none", CosmeticSlot.AURA, "Tanpa Aura", "Umum", "Tanpa efek aura di sekitar karakter.", 0, 0, 0xFF3A5C49, 0xFF839B8B),
        CosmeticItemDef("aura_leaf", CosmeticSlot.AURA, "Aura Daun Lembah", "Langka", "Kelopak cahaya zamrud berputar halus mengelilingimu.", 280, 120, 0xFF3CCB7F, 0xFFB8FFD8),
        CosmeticItemDef("aura_gold", CosmeticSlot.AURA, "Aura Sinar Maharaja", "Epik", "Cincin emas berkilau menandakan kekayaan & wibawa.", 750, 340, 0xFFF2C14E, 0xFFFFF4B8),
        CosmeticItemDef("aura_aether", CosmeticSlot.AURA, "Aura Kristal Legendaris", "Legendaris", "Orbit kristal Aether menyala bagi sang penguasa sejati.", 1450, 680, 0xFFA77BFF, 0xFF69D4F5),

        // TELEPORT EFFECTS (Shop-exclusive, kelipatan 2 mulai 10.000 Emas)
        CosmeticItemDef("tp_none", CosmeticSlot.TELEPORT, "Tanpa Efek", "Umum", "Teleportasi standar tanpa lingkaran sihir.", 0, 0, 0xFF3A5C49, 0xFF839B8B),
        CosmeticItemDef("tp_dasar", CosmeticSlot.TELEPORT, "Teleport Dasar", "Langka", "Lingkaran sihir Aether biru bercahaya saat karakter berteleportasi.", 10000, 300, 0xFF28A4C4, 0xFF64E3FF),
        CosmeticItemDef("tp_elit", CosmeticSlot.TELEPORT, "Teleport Elit", "Epik", "Pusaran sihir Arcane ungu dengan sambaran petir emas.", 20000, 650, 0xFF7B3FF2, 0xFFCE7BFF),
        CosmeticItemDef("tp_master", CosmeticSlot.TELEPORT, "Teleport Master", "Legendaris", "Pilar cahaya suci & Sayap Emas Maharaja saat karakter berteleportasi!", 40000, 1400, 0xFFD4921A, 0xFFFFD54F)
    )

    val byId: Map<String, CosmeticItemDef> = cosmetics.associateBy { it.id }
    val skinById: Map<String, SkinToneDef> = skinTones.associateBy { it.id }
    val hairColorById: Map<String, HairColorDef> = hairColors.associateBy { it.id }

    fun cosmeticsForSlot(slot: CosmeticSlot): List<CosmeticItemDef> =
        cosmetics.filter { it.slot == slot }
}
