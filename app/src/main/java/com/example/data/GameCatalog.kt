package com.example.data

import androidx.compose.ui.graphics.Color

enum class ItemCategory(val label: String) {
    RESOURCE("Bahan"),
    ESTATE("Wilayah"),
    FURNITURE("Furnitur"),
    SEED("Benih"),
    CROP("Panen"),
    WEAPON("Senjata"),
    LIVESTOCK("Ternak"),
    FISH("Ikan"),
    CONSUMABLE("Makanan")
}

data class GameItemDef(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val sellPrice: Int,
    val buyPrice: Int? = null,
    val energyRestore: Int = 0,
    val powerValue: Int = 1,
    val accentHex: Long,
    val description: String
) {
    val color: Color get() = Color(accentHex)
}

data class CropDef(
    val seedId: String,
    val harvestItemId: String,
    val name: String,
    val growthSeconds: Long,
    val yieldMin: Int,
    val yieldMax: Int,
    val xpReward: Int,
    val colorHex: Long
)

data class AnimalDef(
    val type: String,
    val name: String,
    val buyPrice: Int,
    val productItemId: String,
    val produceSeconds: Long,
    val powerBonus: Int,
    val xpReward: Int,
    val colorHex: Long
)

data class HouseTierDef(
    val level: Int,
    val name: String,
    val subtitle: String,
    val requiredPlayerLevel: Int,
    val goldCost: Int,
    val resourceCosts: Map<String, Int>,
    val powerBonus: Int,
    val maxEnergyBonus: Int
)

data class StructureDef(
    val id: String,
    val name: String,
    val description: String,
    val goldCost: Int,
    val resourceCosts: Map<String, Int>,
    val powerBonus: Int,
    val worldX: Float,
    val worldY: Float,
    val colorHex: Long
)

data class CraftRecipe(
    val id: String,
    val outputItemId: String,
    val outputQty: Int,
    val ingredients: Map<String, Int>,
    val xpReward: Int,
    val cookSeconds: Int = 120
)

data class WeaponForgeRecipe(
    val weaponId: String,
    val goldCost: Long,
    val ingredients: Map<String, Int>,
    val xpReward: Long
)

data class FoodBuffDef(
    val label: String,
    val atkBonusPercent: Int = 0,
    val speedBonusPercent: Int = 0,
    val defBonusPercent: Int = 0,
    val durationSec: Int = 180
)

enum class WeaponQuality(val label: String, val colorHex: Long) {
    BIASA("Biasa", 0xFF8E9AA3),
    LANGKA("Langka", 0xFF3BB8D8),
    EPIK("Epik", 0xFFA77BFF),
    LEGENDARIS("Legendaris", 0xFFF2C14E),
    MITOLOGI("Mitologi", 0xFFFF5252)
}

enum class WeaponEffectType(val label: String, val procText: String, val fxColorHex: Long) {
    CRIT_EDGE("Tebasan Kritis", "KRIT TAJAM!", 0xFFFFE082),
    WIND_SWIFT("Angin Cepat", "ANGIN!", 0xFFB2EBF2),
    FIRE_BURN("Api Membara", "BAKAR!", 0xFFFF7043),
    FROST_CHILL("Beku Abadi", "BEKU!", 0xFF4FC3F7),
    LIGHTNING_STRIKE("Sambar Petir", "PETIR!", 0xFFFFD740),
    VENOM_BITE("Bisa Racun", "RACUN!", 0xFF76FF03),
    AETHER_SLAYER("Penghancur Bos", "AETHER!", 0xFFE040FB)
}

data class WeaponEffectDef(
    val quality: WeaponQuality,
    val effectType: WeaponEffectType,
    val critBonus: Float = 0f,
    val bonusDamagePercent: Int = 0,
    val bossBonusPercent: Int = 0,
    val summary: String
)

enum class QuestPeriod(val label: String) {
    DAILY("Harian"),
    WEEKLY("Mingguan")
}

data class QuestDef(
    val id: String,
    val title: String,
    val description: String,
    val statKey: String,
    val target: Int,
    val goldReward: Int,
    val xpReward: Int,
    val powerBonus: Int,
    val itemReward: Pair<String, Int>? = null,
    val period: QuestPeriod = QuestPeriod.DAILY
)

data class NpcDef(
    val id: String,
    val name: String,
    val role: String,
    val worldX: Float,
    val worldY: Float,
    val cloakHex: Long,
    val greeting: String,
    val favoriteItemId: String,
    val tip: String
)

object GameCatalog {

    const val ESTATE_UNLOCK_LEVEL = 10
    const val ESTATE_UNLOCK_GOLD = 10_000L
    const val MAX_FARM_PLOTS = 30
    const val MAX_PASTURE_PENS = 10
    const val ANIMALS_PER_PEN = 10

    val items: List<GameItemDef> = listOf(
        // Placeable Estate Items (Free Drop anywhere inside Wilayahku!)
        GameItemDef("farm_plot_item", "Tanah Pertanian", ItemCategory.ESTATE, 100, 250, 0, 5, 0xFF8D6E48, "Bawa & tekan A di mana saja di Wilayahku untuk menaruh 1 petak tanah pertanian!"),
        GameItemDef("pasture_pen_item", "Kandang Ayam", ItemCategory.ESTATE, 240, 600, 0, 12, 0xFF9C5D32, "Kandang berpagar kayu untuk Ayam Kampung (maks 10 ekor)."),
        GameItemDef("pen_sheep_item", "Kandang Domba", ItemCategory.ESTATE, 320, 820, 0, 16, 0xFFD9C7A3, "Kandang berpagar luas untuk Domba Putih (maks 4) & Domba Hitam (maks 4) — total 8 ekor!"),
        GameItemDef("pen_rabbit_item", "Kandang Kelinci", ItemCategory.ESTATE, 280, 720, 0, 14, 0xFFD9A066, "Kandang berpagar kayu untuk Kelinci Lembah (maks 8 ekor)."),
        GameItemDef("pen_cow_item", "Kandang Sapi", ItemCategory.ESTATE, 420, 1050, 0, 22, 0xFFB8734A, "Kandang berpagar lebar untuk Sapi Perah (maks 6 ekor)."),
        GameItemDef("pen_pigeon_item", "Kandang Merpati", ItemCategory.ESTATE, 300, 780, 0, 16, 0xFF9FB4C7, "Menara kandang TANPA PAGAR! Maks 10 Merpati bebas terbang di seluruh Wilayahku."),
        GameItemDef("struct_windmill", "Kincir Angin", ItemCategory.ESTATE, 0, null, 0, 1, 0xFFE8C85A, "Bawa & tekan A di mana saja di Wilayahku untuk menaruh Kincir Angin (+25% panen & +260 Kekuasaan)!"),
        GameItemDef("struct_forge", "Tungku Pandai Besi", ItemCategory.ESTATE, 0, null, 0, 1, 0xFFE07A52, "Bawa & tekan A di mana saja di Wilayahku untuk menaruh Tungku Pandai Besi (+1 tambang & +420 Kekuasaan)!"),
        GameItemDef("struct_wood_workshop", "Pondok Tukang Kayu", ItemCategory.ESTATE, 0, null, 0, 1, 0xFFC48A47, "Bawa & tekan A di Wilayahku untuk menaruh Pondok Tukang Kayu (Olah berbagai kayu bioma & +350 Kekuasaan)!"),
        GameItemDef("struct_stone_workshop", "Pondok Tukang Batu", ItemCategory.ESTATE, 0, null, 0, 1, 0xFF8C9BA5, "Bawa & tekan A di Wilayahku untuk menaruh Pondok Tukang Batu (Olah Batu Granit, Besi, Emas & Bijih Kristal +480 Kekuasaan)!"),
        GameItemDef("struct_watchtower", "Menara Pengawas", ItemCategory.ESTATE, 0, null, 0, 1, 0xFF7FA6C9, "Bawa & tekan A di mana saja di Wilayahku untuk menaruh Menara Pengawas (+680 Kekuasaan)!"),
        GameItemDef("struct_monument", "Tugu Penguasa", ItemCategory.ESTATE, 0, null, 0, 1, 0xFFA77BFF, "Bawa & tekan A di mana saja di Wilayahku untuk menaruh Tugu Penguasa (+1400 Kekuasaan)!"),

        // House Interior Furniture (16 pieces — buy from Pengurus Nara in Wilayahku, drop on grid inside House!)
        GameItemDef("furn_chair", "Kursi Kayu", ItemCategory.FURNITURE, 140, 350, 0, 15, 0xFFB07846, "Kursi kayu ukir untuk ruang tamu atau meja makan di dalam rumah."),
        GameItemDef("furn_nightstand", "Meja Lentera", ItemCategory.FURNITURE, 160, 420, 0, 18, 0xFFE8B84A, "Meja samping tempat tidur lengkap dengan lentera hangat menyala."),
        GameItemDef("furn_chest", "Peti Harta Kayu", ItemCategory.FURNITURE, 220, 580, 0, 24, 0xFF8E7B64, "Peti kayu berlapis besi kokoh untuk menghias kamar atau gudang."),
        GameItemDef("furn_dining_table", "Meja Makan Kayu", ItemCategory.FURNITURE, 280, 720, 0, 30, 0xFFAD7442, "Meja kayu lebar yang cocok dipadukan dengan kursi di ruang makan."),
        GameItemDef("furn_kitchen_table", "Meja Roti & Keju", ItemCategory.FURNITURE, 340, 880, 0, 36, 0xFFD99A4E, "Meja dapur kayu lengkap dengan roti panggang hangat & keju segar."),
        GameItemDef("furn_bookshelf", "Rak Buku Kuno", ItemCategory.FURNITURE, 380, 960, 0, 42, 0xFF7D5333, "Rak penuh gulungan kuno, buku petualangan & botol ramuan."),
        GameItemDef("furn_wardrobe", "Lemari Pakaian", ItemCategory.FURNITURE, 420, 1080, 0, 46, 0xFF8C5B38, "Lemari kayu dua pintu dengan engsel besi tempa."),
        GameItemDef("furn_rug", "Karpet Kerajaan", ItemCategory.FURNITURE, 480, 1250, 0, 55, 0xFFB83232, "Karpet merah tenunan emas — bisa diinjak & ditindih furnitur lain!"),
        GameItemDef("furn_sofa", "Sofa Beludru Hijau", ItemCategory.FURNITURE, 540, 1400, 0, 62, 0xFF4D8A54, "Sofa empuk berbalut beludru hijau zamrud untuk bersantai."),
        GameItemDef("furn_bed_single", "Kasur Kayu Nyaman", ItemCategory.FURNITURE, 580, 1500, 0, 68, 0xFFC85A42, "Tempat tidur kayu nyaman berselimut hangat."),
        GameItemDef("furn_stove", "Kompor Tungku Besi", ItemCategory.FURNITURE, 660, 1700, 0, 78, 0xFF5A5E66, "Tungku besi cor dengan panci sup panas mengepul."),
        GameItemDef("furn_clock", "Jam Pendulum Kuno", ItemCategory.FURNITURE, 720, 1850, 0, 85, 0xFF9C693C, "Jam berdiri klasik berpendulum kuningan untuk sudut ruangan."),
        GameItemDef("furn_weapon_rack", "Rak Pedang & Perisai", ItemCategory.FURNITURE, 820, 2100, 0, 98, 0xFF7D8E9E, "Pajangan pedang baja & perisai kebanggaan ksatria Lembah Agung."),
        GameItemDef("furn_alchemy", "Meja Alkimia Ramuan", ItemCategory.FURNITURE, 920, 2400, 0, 115, 0xFF9B72FF, "Meja riset penuh botol ramuan warna-warni, lumpang & gulungan sihir."),
        GameItemDef("furn_fireplace", "Perapian Batu Hangat", ItemCategory.FURNITURE, 1020, 2650, 0, 130, 0xFFFF7043, "Perapian batu alam dengan api menyala hangat & lilin di atasnya."),
        GameItemDef("furn_bed_royal", "Ranjang Raja Agung", ItemCategory.FURNITURE, 1150, 2950, 0, 150, 0xFFA62B43, "Ranjang kerajaan ukiran mewah berlapis emas & selimut beludru merah."),

        // Resources (Chopping 12 Biome Trees & Mining)
        GameItemDef("wood", "Kayu Pinus", ItemCategory.RESOURCE, 6, null, 0, 1, 0xFFB07846, "Bahan utama membangun rumah, kandang, upgrade alat, & olah Kayu Lumut."),
        GameItemDef("wood_oak", "Kayu Ek", ItemCategory.RESOURCE, 8, null, 0, 1, 0xFF9C6B3B, "Kayu kuat dari Pohon Ek. Dapat diolah menjadi Kayu Lumut Rawa & bahan bangunan."),
        GameItemDef("wood_apple", "Kayu Apel", ItemCategory.RESOURCE, 12, null, 0, 2, 0xFFC85A3A, "Kayu harum berbuah apel. Dapat diolah di Dapur menjadi Apel Merah segar!"),
        GameItemDef("wood_sakura", "Kayu Sakura", ItemCategory.RESOURCE, 16, null, 0, 3, 0xFFE88FB0, "Kayu berbunga merah muda. Bahan utama meracik Eliksir Pahlawan."),
        GameItemDef("wood_maple", "Kayu Maple", ItemCategory.RESOURCE, 15, null, 0, 3, 0xFFD96B27, "Kayu musim gugur harum manis. Bahan memasak Jamuan Raja."),
        GameItemDef("hardwood", "Kayu Lumut Rawa", ItemCategory.RESOURCE, 18, null, 0, 3, 0xFF6B7F46, "Kayu kuat berlumut untuk rumah tingkat tinggi, menara, & upgrade alat."),
        GameItemDef("wood_snow", "Kayu Pinus Salju", ItemCategory.RESOURCE, 20, null, 0, 4, 0xFF9CC2D9, "Kayu beku dataran tinggi. Dapat diolah cepat menjadi 2x Kayu Lumut Rawa."),
        GameItemDef("wood_ice", "Kayu Kristal Es", ItemCategory.RESOURCE, 34, null, 0, 6, 0xFF5EC2F0, "Kayu sebening es abadi. Dapat dimurnikan menjadi Bijih Kristal!"),
        GameItemDef("wood_palm", "Kayu Palem", ItemCategory.RESOURCE, 14, null, 0, 2, 0xFFC49A5A, "Kayu tropis pesisir selatan. Bahan meracik Smoothie Tropis Emas."),
        GameItemDef("wood_dead", "Kayu Kering", ItemCategory.RESOURCE, 10, null, 0, 2, 0xFF8C735B, "Ranting kering gurun & reruntuhan. Bahan bakar peleburan Bijih Emas."),
        GameItemDef("wood_mushroom", "Jamur Raksasa Ungu", ItemCategory.RESOURCE, 26, null, 0, 5, 0xFF9B59B6, "Jamur raksasa bercahaya. Bahan utama memasak 2x Semur Jamur Rimba (+25% DEF)."),
        GameItemDef("wood_ember", "Kayu Bara Vulkanik", ItemCategory.RESOURCE, 42, null, 0, 8, 0xFFE85D2A, "Kayu membara dari kawah vulkanik. Dimurnikan menjadi 2x Bijih Kristal!"),
        GameItemDef("stone", "Batu Granit", ItemCategory.RESOURCE, 8, null, 0, 1, 0xFF8E9AA3, "Batu mentah dari tambang. Olah 5 Batu Granit di Pondok Tukang Batu menjadi Balok Batu Halus."),
        GameItemDef("iron_ore", "Bijih Besi", ItemCategory.RESOURCE, 22, null, 0, 4, 0xFF7FA6C9, "Bijih besi mentah. Olah 6 Bijih Besi di Pondok Tukang Batu menjadi Besi Batangan."),
        GameItemDef("gold_ore", "Bijih Emas", ItemCategory.RESOURCE, 48, null, 0, 8, 0xFFF2C14E, "Bijih emas mentah. Olah 7 Bijih Emas di Pondok Tukang Batu menjadi Emas Batangan."),
        GameItemDef("crystal", "Bijih Kristal", ItemCategory.RESOURCE, 95, null, 0, 16, 0xFFA77BFF, "Bijih kristal mentah. Olah 8 Bijih Kristal di Pondok Tukang Batu menjadi Permata Kristal!"),
        GameItemDef("stone_block", "Balok Batu Halus", ItemCategory.RESOURCE, 60, null, 0, 6, 0xFFA6B0B8, "Batu granit pahatan halus hasil olahan 5 Batu Granit di Pondok Tukang Batu."),
        GameItemDef("iron_ingot", "Besi Batangan", ItemCategory.RESOURCE, 165, null, 0, 18, 0xFFB0C4D4, "Batangan besi murni hasil peleburan 6 Bijih Besi di Pondok Tukang Batu."),
        GameItemDef("gold_ingot", "Emas Batangan", ItemCategory.RESOURCE, 480, null, 0, 42, 0xFFFFD54F, "Batangan emas berkilau hasil peleburan 7 Bijih Emas di Pondok Tukang Batu."),
        GameItemDef("refined_crystal", "Permata Kristal", ItemCategory.RESOURCE, 1150, null, 0, 90, 0xFF80E8FF, "Permata kristal murni bernilai tinggi hasil pemurnian 8 Bijih Kristal di Pondok Tukang Batu."),
        // 12 Processed Biome Woods (Pondok Tukang Kayu -> Bahan Tempa 29 Pedang!)
        GameItemDef("plank_pine", "Balok Kayu Pinus", ItemCategory.RESOURCE, 45, null, 0, 5, 0xFFB57C47, "Balok olahan 5 Kayu Pinus dari Pondok Tukang Kayu untuk tempa senjata."),
        GameItemDef("plank_oak", "Papan Kayu Ek", ItemCategory.RESOURCE, 58, null, 0, 6, 0xFFA3703D, "Papan olahan 5 Kayu Ek dari Pondok Tukang Kayu untuk tempa senjata."),
        GameItemDef("plank_apple", "Papan Kayu Apel", ItemCategory.RESOURCE, 85, null, 0, 9, 0xFFC85A3A, "Papan olahan 5 Kayu Apel harum dari Pondok Tukang Kayu untuk tempa senjata."),
        GameItemDef("plank_sakura", "Papan Kayu Sakura", ItemCategory.RESOURCE, 118, null, 0, 12, 0xFFE88FB0, "Papan olahan 5 Kayu Sakura merah muda dari Pondok Tukang Kayu untuk tempa senjata."),
        GameItemDef("plank_maple", "Papan Kayu Maple", ItemCategory.RESOURCE, 110, null, 0, 12, 0xFFD96B27, "Papan olahan 5 Kayu Maple emas dari Pondok Tukang Kayu untuk tempa senjata."),
        GameItemDef("plank_swamp", "Papan Kayu Lumut", ItemCategory.RESOURCE, 132, null, 0, 14, 0xFF6B7F46, "Papan kokoh olahan 5 Kayu Lumut Rawa dari Pondok Tukang Kayu untuk tempa senjata."),
        GameItemDef("plank_snow", "Papan Pinus Salju", ItemCategory.RESOURCE, 148, null, 0, 16, 0xFF9CC2D9, "Papan beku olahan 5 Kayu Pinus Salju dari Pondok Tukang Kayu untuk tempa senjata."),
        GameItemDef("plank_ice", "Balok Kristal Es", ItemCategory.RESOURCE, 300, null, 0, 32, 0xFF5EC2F0, "Balok es abadi olahan 6 Kayu Kristal Es dari Pondok Tukang Kayu untuk pedang tingkat tinggi."),
        GameItemDef("plank_palm", "Anyaman Kayu Palem", ItemCategory.RESOURCE, 100, null, 0, 11, 0xFFC49A5A, "Gulungan anyaman olahan 5 Kayu Palem dari Pondok Tukang Kayu untuk tempa senjata."),
        GameItemDef("plank_dead", "Pasak Kayu Kering", ItemCategory.RESOURCE, 72, null, 0, 8, 0xFF8C735B, "Pasak keras olahan 5 Kayu Kering dari Pondok Tukang Kayu untuk tempa senjata."),
        GameItemDef("plank_mushroom", "Lembar Jamur Ungu", ItemCategory.RESOURCE, 230, null, 0, 24, 0xFF9B59B6, "Lembar serat magis olahan 6 Jamur Raksasa Ungu dari Pondok Tukang Kayu untuk pedang legendaris."),
        GameItemDef("plank_ember", "Balok Bara Vulkanik", ItemCategory.RESOURCE, 370, null, 0, 40, 0xFFE85D2A, "Balok bara menyala olahan 6 Kayu Bara Vulkanik dari Pondok Tukang Kayu untuk pedang mitologi."),

        // Seeds (32 Unlimited Varieties — Gandum 1 mnt tercepat, x2.5 per tingkat kualitas!)
        GameItemDef("wheat_seed", "Benih Gandum", ItemCategory.SEED, 4, 10, 0, 0, 0xFFE5C463, "Stok ∞ • Biasa • Tumbuh 1 mnt."),
        GameItemDef("lettuce_seed", "Benih Selada", ItemCategory.SEED, 7, 16, 0, 0, 0xFF81C784, "Stok ∞ • Biasa • Tumbuh 1 mnt 15 dtk."),
        GameItemDef("potato_seed", "Benih Kentang", ItemCategory.SEED, 7, 18, 0, 0, 0xFFC99D66, "Stok ∞ • Biasa • Tumbuh 1 mnt 30 dtk."),
        GameItemDef("radish_seed", "Benih Lobak", ItemCategory.SEED, 8, 20, 0, 0, 0xFFEC407A, "Stok ∞ • Biasa • Tumbuh 1 mnt 40 dtk."),
        GameItemDef("carrot_seed", "Benih Wortel", ItemCategory.SEED, 8, 20, 0, 0, 0xFFF08B3E, "Stok ∞ • Biasa • Tumbuh 1 mnt 50 dtk."),
        GameItemDef("onion_seed", "Benih Bawang Merah", ItemCategory.SEED, 9, 22, 0, 0, 0xFFAB47BC, "Stok ∞ • Biasa • Tumbuh 2 mnt."),
        GameItemDef("cucumber_seed", "Benih Timun", ItemCategory.SEED, 9, 22, 0, 0, 0xFF43A047, "Stok ∞ • Biasa • Tumbuh 2 mnt 10 dtk."),
        GameItemDef("cabbage_seed", "Benih Kubis", ItemCategory.SEED, 9, 24, 0, 0, 0xFF66BB6A, "Stok ∞ • Segar (2.5x) • Tumbuh 2 mnt 30 dtk."),
        GameItemDef("garlic_seed", "Benih Bawang Putih", ItemCategory.SEED, 10, 25, 0, 0, 0xFFE0D7C6, "Stok ∞ • Segar • Tumbuh 2 mnt 45 dtk."),
        GameItemDef("tomato_seed", "Benih Tomat", ItemCategory.SEED, 10, 26, 0, 0, 0xFFE53935, "Stok ∞ • Segar • Tumbuh 3 mnt."),
        GameItemDef("corn_seed", "Benih Jagung", ItemCategory.SEED, 11, 28, 0, 0, 0xFFFDD835, "Stok ∞ • Segar • Tumbuh 3 mnt 20 dtk."),
        GameItemDef("chili_seed", "Benih Cabai Merah", ItemCategory.SEED, 12, 30, 0, 0, 0xFFD84315, "Stok ∞ • Segar • Tumbuh 3 mnt 45 dtk."),
        GameItemDef("eggplant_seed", "Benih Terong Ungu", ItemCategory.SEED, 13, 32, 0, 0, 0xFF8E24AA, "Stok ∞ • Segar • Tumbuh 4 mnt 10 dtk."),
        GameItemDef("broccoli_seed", "Benih Brokoli", ItemCategory.SEED, 14, 34, 0, 0, 0xFF2E7D32, "Stok ∞ • Segar • Tumbuh 4 mnt 35 dtk."),
        GameItemDef("mushroom_seed", "Bibit Jamur Hutan", ItemCategory.SEED, 16, 40, 0, 0, 0xFFA1887F, "Stok ∞ • Segar • Tumbuh 5 mnt."),
        GameItemDef("strawberry_seed", "Benih Stroberi", ItemCategory.SEED, 15, 38, 0, 0, 0xFFE91E63, "Stok ∞ • Pilihan (2.5x) • Tumbuh 6 mnt 15 dtk."),
        GameItemDef("lemon_seed", "Bibit Lemon Segar", ItemCategory.SEED, 16, 40, 0, 0, 0xFFFFEE58, "Stok ∞ • Pilihan • Tumbuh 6 mnt 40 dtk."),
        GameItemDef("banana_seed", "Bibit Pisang Emas", ItemCategory.SEED, 16, 42, 0, 0, 0xFFFBC02D, "Stok ∞ • Pilihan • Tumbuh 7 mnt."),
        GameItemDef("orange_seed", "Bibit Jeruk Manis", ItemCategory.SEED, 17, 44, 0, 0, 0xFFFB8C00, "Stok ∞ • Pilihan • Tumbuh 7 mnt 30 dtk."),
        GameItemDef("pumpkin_seed", "Benih Labu Emas", ItemCategory.SEED, 18, 45, 0, 0, 0xFFE8A52C, "Stok ∞ • Pilihan • Tumbuh 8 mnt."),
        GameItemDef("apple_seed", "Bibit Apel Merah", ItemCategory.SEED, 18, 46, 0, 0, 0xFFD32F2F, "Stok ∞ • Pilihan • Tumbuh 8 mnt 30 dtk."),
        GameItemDef("pear_seed", "Bibit Pir Hijau", ItemCategory.SEED, 19, 48, 0, 0, 0xFFAED581, "Stok ∞ • Pilihan • Tumbuh 9 mnt."),
        GameItemDef("melon_seed", "Benih Melon", ItemCategory.SEED, 20, 50, 0, 0, 0xFF9CCC65, "Stok ∞ • Pilihan • Tumbuh 10 mnt."),
        GameItemDef("cherry_seed", "Bibit Ceri", ItemCategory.SEED, 21, 52, 0, 0, 0xFFC2185B, "Stok ∞ • Pilihan • Tumbuh 11 mnt."),
        GameItemDef("watermelon_seed", "Benih Semangka", ItemCategory.SEED, 22, 55, 0, 0, 0xFF388E3C, "Stok ∞ • Premium (2.5x) • Tumbuh 15 mnt 38 dtk."),
        GameItemDef("mango_seed", "Bibit Mangga Harum", ItemCategory.SEED, 22, 56, 0, 0, 0xFFFF7043, "Stok ∞ • Premium • Tumbuh 17 mnt."),
        GameItemDef("peach_seed", "Bibit Persik", ItemCategory.SEED, 23, 58, 0, 0, 0xFFFF8A80, "Stok ∞ • Premium • Tumbuh 18 mnt 30 dtk."),
        GameItemDef("pineapple_seed", "Benih Nanas", ItemCategory.SEED, 24, 60, 0, 0, 0xFFFFB300, "Stok ∞ • Premium • Tumbuh 20 mnt."),
        GameItemDef("blueberry_seed", "Bibit Bluberi", ItemCategory.SEED, 25, 62, 0, 0, 0xFF3949AB, "Stok ∞ • Premium • Tumbuh 22 mnt."),
        GameItemDef("grape_seed", "Bibit Anggur Ungu", ItemCategory.SEED, 26, 65, 0, 0, 0xFF7B1FA2, "Stok ∞ • Premium • Tumbuh 23 mnt 30 dtk."),
        GameItemDef("coconut_seed", "Bibit Kelapa Tropis", ItemCategory.SEED, 28, 70, 0, 0, 0xFF8D6E63, "Stok ∞ • Premium • Tumbuh 25 mnt."),
        GameItemDef("starfruit_seed", "Benih Buah Bintang Emas", ItemCategory.SEED, 65, 160, 0, 0, 0xFFFFD54F, "Stok ∞ • Legendaris (2.5x) • Tumbuh 39 mnt 5 dtk."),

        // Crops (32 Matching Harvests)
        GameItemDef("wheat", "Gandum Emas", ItemCategory.CROP, 20, null, 12, 1, 0xFFE8C85A, "Dapat dijual atau dimasak menjadi Roti."),
        GameItemDef("carrot", "Wortel Segar", ItemCategory.CROP, 42, null, 20, 2, 0xFFF27D32, "Renyah dan memulihkan energi."),
        GameItemDef("potato", "Kentang Lembah", ItemCategory.CROP, 38, null, 18, 2, 0xFFC99D66, "Umbi bergizi hasil panen ladang."),
        GameItemDef("cabbage", "Kubis Hijau", ItemCategory.CROP, 48, null, 22, 2, 0xFF66BB6A, "Sayuran segar bernilai stabil."),
        GameItemDef("tomato", "Tomat Merah", ItemCategory.CROP, 54, null, 24, 3, 0xFFE53935, "Tomat ranum kesukaan warga desa."),
        GameItemDef("pumpkin", "Labu Emas", ItemCategory.CROP, 92, null, 35, 5, 0xFFF4A825, "Hasil panen premium bernilai besar."),
        GameItemDef("corn", "Jagung Manis", ItemCategory.CROP, 58, null, 25, 3, 0xFFFDD835, "Jagung keemasan manis dan renyah."),
        GameItemDef("chili", "Cabai Pedas", ItemCategory.CROP, 64, null, 20, 3, 0xFFD84315, "Rempah pedas mahal di Pasar Trade."),
        GameItemDef("eggplant", "Terong Ungu", ItemCategory.CROP, 68, null, 26, 3, 0xFF8E24AA, "Terong mengilap berkualitas tinggi."),
        GameItemDef("onion", "Bawang Merah", ItemCategory.CROP, 46, null, 16, 2, 0xFFAB47BC, "Bumbu dapur utama Lembah Agung."),
        GameItemDef("garlic", "Bawang Putih", ItemCategory.CROP, 52, null, 18, 2, 0xFFE0D7C6, "Aroma kuat penambah stamina."),
        GameItemDef("radish", "Lobak Merah", ItemCategory.CROP, 44, null, 18, 2, 0xFFEC407A, "Segar dan cepat dipanen."),
        GameItemDef("lettuce", "Selada Keriting", ItemCategory.CROP, 36, null, 16, 1, 0xFF81C784, "Daun salad renyah penambah energi."),
        GameItemDef("cucumber", "Timun Segar", ItemCategory.CROP, 46, null, 20, 2, 0xFF43A047, "Menyegarkan di siang hari."),
        GameItemDef("broccoli", "Brokoli Hijau", ItemCategory.CROP, 72, null, 28, 4, 0xFF2E7D32, "Sayuran padat nutrisi."),
        GameItemDef("mushroom", "Jamur Hutan", ItemCategory.CROP, 84, null, 32, 4, 0xFFA1887F, "Jamur lezat bernilai tinggi."),
        GameItemDef("strawberry", "Stroberi Manis", ItemCategory.CROP, 80, null, 30, 4, 0xFFE91E63, "Buah merah harum favorit bangsawan."),
        GameItemDef("watermelon", "Semangka Raksasa", ItemCategory.CROP, 118, null, 45, 6, 0xFF388E3C, "Buah besar menyegarkan dan mahal."),
        GameItemDef("melon", "Melon Madu", ItemCategory.CROP, 108, null, 42, 6, 0xFF9CCC65, "Manis lembut berharga tinggi."),
        GameItemDef("pineapple", "Nanas Emas", ItemCategory.CROP, 128, null, 48, 7, 0xFFFFB300, "Buah tropis eksotis bernilai tinggi."),
        GameItemDef("apple", "Apel Merah", ItemCategory.CROP, 96, null, 36, 5, 0xFFD32F2F, "Apel renyah pemulih energi."),
        GameItemDef("orange", "Jeruk Manis", ItemCategory.CROP, 92, null, 34, 5, 0xFFFB8C00, "Kaya vitamin pemulih stamina."),
        GameItemDef("grape", "Anggur Ungu", ItemCategory.CROP, 140, null, 50, 8, 0xFF7B1FA2, "Komoditas mewah kerajaan."),
        GameItemDef("cherry", "Ceri Delima", ItemCategory.CROP, 112, null, 38, 6, 0xFFC2185B, "Buah manis incaran pedagang."),
        GameItemDef("banana", "Pisang Emas", ItemCategory.CROP, 88, null, 36, 4, 0xFFFBC02D, "Sumber energi cepat saat bertualang."),
        GameItemDef("mango", "Mangga Harum", ItemCategory.CROP, 120, null, 44, 6, 0xFFFF7043, "Mangga manis kebanggaan nusantara."),
        GameItemDef("peach", "Persik Lembut", ItemCategory.CROP, 124, null, 46, 7, 0xFFFF8A80, "Buah lembut harum bernilai besar."),
        GameItemDef("pear", "Pir Hijau", ItemCategory.CROP, 102, null, 38, 5, 0xFFAED581, "Pir segar renyah."),
        GameItemDef("blueberry", "Bluberi Mistis", ItemCategory.CROP, 134, null, 48, 8, 0xFF3949AB, "Buah biru penambah daya fokus."),
        GameItemDef("lemon", "Lemon Segar", ItemCategory.CROP, 86, null, 30, 4, 0xFFFFEE58, "Asam segar untuk ramuan."),
        GameItemDef("coconut", "Kelapa Tropis", ItemCategory.CROP, 150, null, 55, 9, 0xFF8D6E63, "Air kelapa memulihkan stamina besar."),
        GameItemDef("starfruit", "Buah Bintang Emas", ItemCategory.CROP, 380, null, 100, 28, 0xFFFFD54F, "Buah legendaris berkilau! Memulihkan 100% Energi & bernilai sangat tinggi."),

        // Weapons / Swords (30 Named Legendary & Elemental Swords — Crafted at Weapon Forge; sword_01 is FREE starter!)
        GameItemDef("sword_01", "Pedang Kayu Latihan", ItemCategory.WEAPON, 18, null, 0, 12, 0xFFB07846, "Biasa • +3 ATK • Tebasan Kritis (+4% Crit) • Gratis untuk pemula."),
        GameItemDef("sword_02", "Belati Besi Tua", ItemCategory.WEAPON, 30, null, 0, 18, 0xFF8E9AA3, "Biasa • +4 ATK • Tebasan Kritis (+6% Crit)."),
        GameItemDef("sword_03", "Pedang Tembaga", ItemCategory.WEAPON, 45, null, 0, 26, 0xFFD97A42, "Biasa • +6 ATK • Api Membara (+5% DMG Api)."),
        GameItemDef("sword_04", "Pedang Perunggu", ItemCategory.WEAPON, 65, null, 0, 36, 0xFFD49E48, "Biasa • +9 ATK • Tebasan Kritis (+8% Crit)."),
        GameItemDef("sword_05", "Pedang Baja Desa", ItemCategory.WEAPON, 90, null, 0, 48, 0xFF9EB0BF, "Biasa • +12 ATK • Angin Cepat (+6% DMG, +6% Crit)."),
        GameItemDef("sword_06", "Pedang Ksatria Perak", ItemCategory.WEAPON, 120, null, 0, 62, 0xFFC8D6E5, "Langka • +15 ATK • Tebasan Kritis (+10% Crit, +6% DMG)."),
        GameItemDef("sword_07", "Golok Lengkung Angin", ItemCategory.WEAPON, 150, null, 0, 78, 0xFFB8C9D9, "Langka • +19 ATK • Angin Cepat (+10% DMG, +10% Crit)."),
        GameItemDef("sword_08", "Pedang Safir Biru", ItemCategory.WEAPON, 190, null, 0, 96, 0xFF4FC3F7, "Langka • +24 ATK • Beku Abadi (+12% DMG Es)."),
        GameItemDef("sword_09", "Pedang Daun Rimba", ItemCategory.WEAPON, 230, null, 0, 115, 0xFF66BB6A, "Langka • +28 ATK • Bisa Racun (+12% DMG Racun)."),
        GameItemDef("sword_10", "Pedang Bangsawan Emas", ItemCategory.WEAPON, 280, null, 0, 138, 0xFFF2C14E, "Langka • +34 ATK • Penghancur Bos (+15% DMG Bos)."),
        GameItemDef("sword_11", "Pedang Rune Zamrud", ItemCategory.WEAPON, 340, null, 0, 165, 0xFF3CCB7F, "Epik • +41 ATK • Bisa Racun (+16% DMG Racun, +6% Crit)."),
        GameItemDef("sword_12", "Pedang Kristal Aether", ItemCategory.WEAPON, 410, null, 0, 195, 0xFF40C4FF, "Epik • +48 ATK • Beku Abadi (+18% DMG Es, +8% Crit)."),
        GameItemDef("sword_13", "Pedang Magma Kawah", ItemCategory.WEAPON, 490, null, 0, 230, 0xFFFF5722, "Epik • +57 ATK • Api Membara (+20% DMG Api)."),
        GameItemDef("sword_14", "Pedang Es Abadi", ItemCategory.WEAPON, 570, null, 0, 265, 0xFF80DEEA, "Epik • +66 ATK • Beku Abadi (+22% DMG Es, +8% Crit)."),
        GameItemDef("sword_15", "Pedang Halilintar", ItemCategory.WEAPON, 660, null, 0, 305, 0xFF448AFF, "Epik • +76 ATK • Sambar Petir (+22% DMG Petir, +10% Crit)."),
        GameItemDef("sword_16", "Pedang Batu Golem", ItemCategory.WEAPON, 760, null, 0, 350, 0xFFB388FF, "Epik • +87 ATK • Penghancur Bos (+16% DMG, +22% Bos)."),
        GameItemDef("sword_17", "Pedang Bayangan Kelam", ItemCategory.WEAPON, 860, null, 0, 400, 0xFF7C4DFF, "Epik • +100 ATK • Tebasan Kritis (+18% Crit, +15% DMG)."),
        GameItemDef("sword_18", "Bilah Racun Naga", ItemCategory.WEAPON, 960, null, 0, 455, 0xFF76FF03, "Legendaris • +113 ATK • Bisa Racun (+26% DMG Racun, +10% Crit)."),
        GameItemDef("sword_19", "Pedang Bulan Sabit", ItemCategory.WEAPON, 1080, null, 0, 515, 0xFF90CAF9, "Legendaris • +128 ATK • Angin Cepat (+22% DMG, +18% Crit)."),
        GameItemDef("sword_20", "Pedang Rubi Darah", ItemCategory.WEAPON, 1200, null, 0, 580, 0xFFE53935, "Legendaris • +145 ATK • Api Membara (+28% DMG, +12% Crit)."),
        GameItemDef("sword_21", "Pedang Raja Emas", ItemCategory.WEAPON, 1360, null, 0, 660, 0xFFFFD54F, "Legendaris • +165 ATK • Penghancur Bos (+24% DMG, +30% Bos)."),
        GameItemDef("sword_22", "Pedang Sayap Naga Api", ItemCategory.WEAPON, 1520, null, 0, 750, 0xFFFF6E40, "Legendaris • +187 ATK • Api Membara (+32% DMG Api, +14% Crit)."),
        GameItemDef("sword_23", "Pedang Cahaya Malaikat", ItemCategory.WEAPON, 1700, null, 0, 850, 0xFFFFF59D, "Legendaris • +212 ATK • Penghancur Bos (+28% DMG, +35% Bos)."),
        GameItemDef("sword_24", "Pedang Prisma Pelangi", ItemCategory.WEAPON, 1880, null, 0, 960, 0xFF80D8FF, "Legendaris • +240 ATK • Sambar Petir (+32% DMG, +18% Crit)."),
        GameItemDef("sword_25", "Pedang Petir Surgawi", ItemCategory.WEAPON, 2080, null, 0, 1080, 0xFFFFD740, "Mitologi • +270 ATK • Sambar Petir (+38% DMG Petir, +20% Crit)."),
        GameItemDef("sword_26", "Pedang Gerhana Surya", ItemCategory.WEAPON, 2300, null, 0, 1220, 0xFFFFAB40, "Mitologi • +305 ATK • Api Membara (+40% DMG Surya, +20% Crit)."),
        GameItemDef("sword_27", "Pedang Galaksi Bintang", ItemCategory.WEAPON, 2550, null, 0, 1380, 0xFF7C4DFF, "Mitologi • +345 ATK • Penghancur Bos (+40% DMG, +45% Bos)."),
        GameItemDef("sword_28", "Pedang Phoenix Abadi", ItemCategory.WEAPON, 2850, null, 0, 1560, 0xFFFF5252, "Mitologi • +390 ATK • Api Membara (+45% DMG Api, +24% Crit)."),
        GameItemDef("sword_29", "Pedang Penguasa Abyss", ItemCategory.WEAPON, 3200, null, 0, 1780, 0xFFE040FB, "Mitologi • +445 ATK • Penghancur Bos (+48% DMG, +55% Bos)."),
        GameItemDef("sword_30", "Pedang Agung Lembah", ItemCategory.WEAPON, 3800, null, 0, 2200, 0xFFFFF176, "Mitologi Tertinggi • +550 ATK • Aether (+55% DMG, +30% Crit, +65% Bos!)."),
        GameItemDef(ChristmasEvent.REWARD_SWORD_ID, "Pedang Kristal Natal", ItemCategory.WEAPON, 650, null, 0, 480, 0xFFFF5252, "Event Natal Eksklusif (Permanen) • +120 ATK • Es Natal (+20% DMG, +12% Crit, +15% Bos)."),

        // Mage Staves (30 Named Arcane & Elemental Staves — Crafted in separate Tongkat Mage tab; staff_01 is FREE starter for Mage!)
        GameItemDef("staff_01", "Tongkat Ranting Kunang", ItemCategory.WEAPON, 18, null, 0, 12, 0xFFB08A5A, "Biasa • +3 MATK • Sihir Dasar (+4% Crit) • Gratis untuk Mage baru."),
        GameItemDef("staff_02", "Tongkat Cincin Kayu", ItemCategory.WEAPON, 32, null, 0, 22, 0xFF9E7044, "Biasa • +5 MATK • Fokus Aether (+6% Crit)."),
        GameItemDef("staff_03", "Tongkat Akar Lilit", ItemCategory.WEAPON, 48, null, 0, 34, 0xFF8C5A34, "Biasa • +8 MATK • Bara Rimba (+5% DMG Api)."),
        GameItemDef("staff_04", "Tongkat Batu Ambar", ItemCategory.WEAPON, 68, null, 0, 48, 0xFFF2A83B, "Biasa • +12 MATK • Sinar Ambar (+8% Crit)."),
        GameItemDef("staff_05", "Tongkat Sabit Bulan", ItemCategory.WEAPON, 90, null, 0, 64, 0xFFE8C872, "Biasa • +16 MATK • Angin Malam (+6% DMG, +6% Crit)."),
        GameItemDef("staff_06", "Tongkat Pengelana", ItemCategory.WEAPON, 118, null, 0, 84, 0xFFA67B52, "Langka • +21 MATK • Fokus Cepat (+6% DMG, +10% Crit)."),
        GameItemDef("staff_07", "Tongkat Lentera Malam", ItemCategory.WEAPON, 150, null, 0, 108, 0xFFFFC95C, "Langka • +27 MATK • Cahaya Lentera (+10% DMG, +10% Crit)."),
        GameItemDef("staff_08", "Tongkat Kompas Waktu", ItemCategory.WEAPON, 185, null, 0, 134, 0xFF5EC2B7, "Langka • +33 MATK • Beku Waktu (+12% DMG Es)."),
        GameItemDef("staff_09", "Tongkat Kunci Sihir", ItemCategory.WEAPON, 225, null, 0, 162, 0xFF82B8E8, "Langka • +40 MATK • Segel Racun (+12% DMG Racun)."),
        GameItemDef("staff_10", "Tongkat Harpa Melodi", ItemCategory.WEAPON, 270, null, 0, 196, 0xFFD99455, "Langka • +49 MATK • Harmoni Bos (+15% DMG Bos)."),
        GameItemDef("staff_11", "Tongkat Kristal Ametis", ItemCategory.WEAPON, 330, null, 0, 240, 0xFFB46CFF, "Epik • +60 MATK • Bisa Ametis (+16% DMG, +6% Crit)."),
        GameItemDef("staff_12", "Tongkat Pena Aether", ItemCategory.WEAPON, 395, null, 0, 286, 0xFF6CE8D6, "Epik • +71 MATK • Embun Aether (+18% Es, +8% Crit)."),
        GameItemDef("staff_13", "Tombak Api Crimson", ItemCategory.WEAPON, 470, null, 0, 340, 0xFFFF5A36, "Epik • +85 MATK • Kobaran Api (+20% DMG Api)."),
        GameItemDef("staff_14", "Tongkat Sayap Peri", ItemCategory.WEAPON, 550, null, 0, 396, 0xFF6FE89A, "Epik • +99 MATK • Embun Peri (+22% Es, +8% Crit)."),
        GameItemDef("staff_15", "Trisula Petir Langit", ItemCategory.WEAPON, 640, null, 0, 460, 0xFF5CE1FF, "Epik • +115 MATK • Kilat Langit (+22% Petir, +10% Crit)."),
        GameItemDef("staff_16", "Tongkat Lonceng Roh", ItemCategory.WEAPON, 740, null, 0, 530, 0xFF7B9BC4, "Epik • +132 MATK • Pemanggil Roh (+16% DMG, +22% Bos)."),
        GameItemDef("staff_17", "Tongkat Sarang Madu", ItemCategory.WEAPON, 850, null, 0, 608, 0xFFFFB830, "Epik • +152 MATK • Nektar Kritis (+15% DMG, +18% Crit)."),
        GameItemDef("staff_18", "Tongkat Gerbang Kuil", ItemCategory.WEAPON, 980, null, 0, 700, 0xFFE53935, "Legendaris • +175 MATK • Mantra Kuil (+26% DMG, +10% Crit)."),
        GameItemDef("staff_19", "Tongkat Kaca Patri", ItemCategory.WEAPON, 1120, null, 0, 796, 0xFFF2C14E, "Legendaris • +199 MATK • Prisma Cahaya (+22% DMG, +18% Crit)."),
        GameItemDef("staff_20", "Sabit Darah Bulan", ItemCategory.WEAPON, 1280, null, 0, 900, 0xFFD92B3A, "Legendaris • +225 MATK • Darah Crimson (+28% Api, +12% Crit)."),
        GameItemDef("staff_21", "Tongkat Ombak Samudra", ItemCategory.WEAPON, 1460, null, 0, 1020, 0xFF3FA9F5, "Legendaris • +255 MATK • Badai Samudra (+24% DMG, +30% Bos)."),
        GameItemDef("staff_22", "Tongkat Singa Surya", ItemCategory.WEAPON, 1660, null, 0, 1150, 0xFFFFB300, "Legendaris • +287 MATK • Raungan Surya (+32% Api, +14% Crit)."),
        GameItemDef("staff_23", "Tongkat Roh Serigala", ItemCategory.WEAPON, 1880, null, 0, 1290, 0xFF80D8FF, "Legendaris • +322 MATK • Roh Beku (+28% DMG, +35% Bos)."),
        GameItemDef("staff_24", "Tongkat Astrolab Bintang", ItemCategory.WEAPON, 2120, null, 0, 1440, 0xFFB388FF, "Legendaris • +360 MATK • Orbit Petir (+32% Petir, +18% Crit)."),
        GameItemDef("staff_25", "Tongkat Sayap Serafim", ItemCategory.WEAPON, 2400, null, 0, 1600, 0xFFFFE57F, "Mitologi • +400 MATK • Cahaya Serafim (+38% Petir, +20% Crit)."),
        GameItemDef("staff_26", "Tongkat Mahkota Es Abadi", ItemCategory.WEAPON, 2680, null, 0, 1740, 0xFF7FD3FF, "Mitologi • +435 MATK • Badai Es Abadi (+40% DMG, +20% Crit)."),
        GameItemDef("staff_27", "Tongkat Naga Zamrud", ItemCategory.WEAPON, 2960, null, 0, 1880, 0xFF4CE896, "Mitologi • +470 MATK • Nafas Naga (+40% DMG, +45% Bos)."),
        GameItemDef("staff_28", "Tongkat Sayap Feniks", ItemCategory.WEAPON, 3240, null, 0, 2000, 0xFFFF6B4A, "Mitologi • +500 MATK • Api Feniks (+45% Api, +24% Crit)."),
        GameItemDef("staff_29", "Tongkat Bulan Kosmik", ItemCategory.WEAPON, 3520, null, 0, 2100, 0xFFC58BFF, "Mitologi • +525 MATK • Gerhana Kosmik (+48% DMG, +55% Bos)."),
        GameItemDef("staff_30", "Tongkat Mahkota Abyssal", ItemCategory.WEAPON, 3800, null, 0, 2200, 0xFFFF4D8D, "Mitologi Tertinggi • +550 MATK • Aether Abyssal (+55% DMG, +30% Crit, +65% Bos!)."),
        GameItemDef(ChristmasEvent.REWARD_STAFF_ID, "Tongkat Bintang Natal", ItemCategory.WEAPON, 650, null, 0, 480, 0xFF80D8FF, "Event Natal Eksklusif (Permanen) • +120 MATK • Es Natal (+20% DMG, +12% Crit, +15% Bos)."),
        GameItemDef(ChristmasEvent.GIFT_ITEM_ID, "Kado Natal", ItemCategory.RESOURCE, 0, null, 0, 0, 0xFFFFD54F, "Drop Event Natal dari Goblin Pencuri Kado. Tukar 500 Kado di NPC Sinterklas Alun-Alun sebelum 3 Jan 2027!"),

        // Livestock Products
        GameItemDef("egg", "Telur Kampung", ItemCategory.LIVESTOCK, 26, null, 18, 2, 0xFFF7EED2, "Dihasilkan Ayam Kampung. Bahan kue, sate & Keju Lembah."),
        GameItemDef("wool", "Wol Putih", ItemCategory.LIVESTOCK, 48, null, 0, 4, 0xFFE6ECF2, "Bulu Domba Putih. Bahan utama menenun Kain Wol Putih & Boneka Kelinci."),
        GameItemDef("wool_black", "Wol Hitam", ItemCategory.LIVESTOCK, 62, null, 0, 6, 0xFF424852, "Bulu Domba Hitam langka. Bahan menenun Kain Wol Hitam berkualitas tinggi."),
        GameItemDef("rabbit_fur", "Bulu Kelinci Lembut", ItemCategory.LIVESTOCK, 56, null, 0, 5, 0xFFD9B38C, "Bulu halus Kelinci Lembah. Bahan Kain Wol Hitam, Boneka Kelinci & Zirah Kelam."),
        GameItemDef("milk", "Susu Sapi Murni", ItemCategory.LIVESTOCK, 64, null, 30, 5, 0xFFD9F1FA, "Susu segar Sapi Perah. Pemulih stamina & bahan utama Keju Lembah."),
        GameItemDef("pigeon_egg", "Telur Merpati", ItemCategory.LIVESTOCK, 52, null, 24, 5, 0xFFF4EFE6, "Telur bergizi dari Merpati Pos. Dapat dimakan atau diolah menjadi Jamuan."),
        GameItemDef("pigeon_feather", "Bulu Merpati", ItemCategory.LIVESTOCK, 68, null, 0, 6, 0xFFB8C7D9, "Bulu ringan berkilau dari Merpati Pos. Bahan Kain Sutra Aether & Zirah Agung."),
        GameItemDef("golden_horn", "Tanduk Emas", ItemCategory.LIVESTOCK, 150, null, 0, 18, 0xFFF7C948, "Relik langka dari Rusa Emas."),

        // Processed Livestock, Cloth & Armor Craft Chain (Kualitas: Biasa -> Langka -> Epik)
        GameItemDef("cheese", "Keju Lembah", ItemCategory.CONSUMABLE, 165, null, 65, 9, 0xFFF5C842, "+65 STA • Buff +18% DEF (3 mnt). Diolah dari Susu Sapi Murni & Telur."),
        GameItemDef("rabbit_charm", "Boneka Kelinci", ItemCategory.CONSUMABLE, 190, null, 40, 12, 0xFFF2D6C9, "Jimat lucu dari Bulu Kelinci & Wol Putih! +40 STA • Buff +25% Speed (3,5 mnt)."),
        GameItemDef("cloth_linen", "Kain Wol Putih", ItemCategory.RESOURCE, 145, null, 0, 10, 0xFFECEFF1, "Biasa • Tenunan dari 3 Wol Putih. Syarat membuat Baju Zirah Wol."),
        GameItemDef("cloth_velvet", "Kain Wol Hitam", ItemCategory.RESOURCE, 245, null, 0, 18, 0xFF455A64, "Langka • Tenunan Wol Hitam & Bulu Kelinci. Syarat Baju Zirah Wol Kelam & Kain Aether."),
        GameItemDef("cloth_aether", "Kain Sutra Aether", ItemCategory.RESOURCE, 460, null, 0, 32, 0xFF7E57C2, "Epik • Kain mistis dari Kain Wol Hitam, Bulu Merpati & Kristal. Syarat Zirah Agung Aether."),
        GameItemDef("armor_wool", "Baju Zirah Wol", ItemCategory.CONSUMABLE, 340, null, 50, 24, 0xFFB0BEC5, "Biasa • Zirah hangat berlapis Kain Wol Putih & Besi. +50 STA • Buff +20% DEF (4 mnt)."),
        GameItemDef("armor_shadow", "Baju Zirah Wol Kelam", ItemCategory.CONSUMABLE, 620, null, 70, 44, 0xFF5C6BC0, "Langka • Zirah ringan Kain Wol Hitam & Emas. +70 STA • Buff +30% DEF & +15% Speed (5 mnt)."),
        GameItemDef("armor_aether", "Baju Zirah Agung Aether", ItemCategory.CONSUMABLE, 1180, null, 100, 82, 0xFFAB47BC, "Epik • Zirah tertinggi Kain Sutra Aether & Sisik Naga! Full STA • Buff +40% DEF & +20% ATK (6 mnt)."),

        // Fish
        GameItemDef("tilapia", "Ikan Nila", ItemCategory.FISH, 28, null, 22, 2, 0xFF4FB3D9, "Ikan segar dari Danau Lembah."),
        GameItemDef("golden_koi", "Koi Emas", ItemCategory.FISH, 65, null, 35, 6, 0xFFF49C36, "Ikan keberuntungan bernilai tinggi."),
        GameItemDef("spark_eel", "Belut Kilat", ItemCategory.FISH, 95, null, 45, 9, 0xFF69D4F5, "Ikan eksotis pemulih energi besar."),
        GameItemDef("aether_carp", "Karper Aether", ItemCategory.FISH, 180, null, 60, 20, 0xFFB888FF, "Ikan legendaris yang sangat dicari."),

        // Consumables / Crafted (Makanan isi STA/Tenaga, Potion HP isi HP, Potion MP isi MP!)
        GameItemDef("health_potion", "Potion HP Dasar", ItemCategory.CONSUMABLE, 50, 75, 1, 3, 0xFFE85D5D, "Stok ∞ • Ramuan merah dasar pemulih +120 HP."),
        GameItemDef("health_potion_mid", "Potion HP Menengah", ItemCategory.CONSUMABLE, 120, 180, 1, 5, 0xFFE53935, "Stok ∞ • Ramuan merah menengah pemulih +300 HP."),
        GameItemDef("health_potion_high", "Potion HP Tinggi", ItemCategory.CONSUMABLE, 280, 420, 1, 10, 0xFFFF2E63, "Stok ∞ • Ramuan merah agung pemulih +750 HP."),
        GameItemDef("mana_potion", "Potion MP Dasar", ItemCategory.CONSUMABLE, 45, 70, 1, 3, 0xFF4FC3F7, "Stok ∞ • Ramuan biru dasar pemulih +35 MP."),
        GameItemDef("mana_potion_mid", "Potion MP Menengah", ItemCategory.CONSUMABLE, 110, 165, 1, 5, 0xFF29B6F6, "Stok ∞ • Ramuan biru menengah pemulih +80 MP."),
        GameItemDef("mana_potion_high", "Potion MP Tinggi", ItemCategory.CONSUMABLE, 250, 380, 1, 10, 0xFF3D5AFE, "Stok ∞ • Ramuan biru agung pemulih +180 MP."),
        GameItemDef("bread", "Roti Hangat", ItemCategory.CONSUMABLE, 45, 55, 55, 1, 0xFFD99448, "Stok ∞ • Memulihkan +55 STA (Tenaga)."),
        GameItemDef("royal_feast", "Jamuan Raja", ItemCategory.CONSUMABLE, 160, 220, 100, 10, 0xFFE86C52, "Stok ∞ • Memulihkan 100% STA & +40 MP."),
        GameItemDef("hero_elixir", "Eliksir Pahlawan", ItemCategory.CONSUMABLE, 140, 195, 60, 12, 0xFFA77BFF, "Stok ∞ • Memulihkan 100% HP, 100% MP & +60 STA."),

        // Royal Kitchen Buff Dishes (Isi STA + Buff Tempur!)
        GameItemDef("pumpkin_soup", "Sup Labu Hangat", ItemCategory.CONSUMABLE, 185, null, 70, 8, 0xFFF4A825, "+70 STA • Buff +15% ATK (3 mnt)."),
        GameItemDef("chili_skewer", "Sate Cabai Pedas", ItemCategory.CONSUMABLE, 195, null, 55, 9, 0xFFD84315, "+55 STA • Buff +22% ATK (3 mnt)."),
        GameItemDef("watermelon_juice", "Jus Semangka Segar", ItemCategory.CONSUMABLE, 210, null, 65, 9, 0xFF388E3C, "+65 STA • Buff +22% Speed (3 mnt)."),
        GameItemDef("salad_bowl", "Salad Sayur Segar", ItemCategory.CONSUMABLE, 175, null, 60, 7, 0xFF66BB6A, "+60 STA • Buff +20% Speed (2,5 mnt)."),
        GameItemDef("strawberry_cake", "Kue Stroberi Istana", ItemCategory.CONSUMABLE, 240, null, 85, 12, 0xFFE91E63, "+85 STA, +25 MP • Buff +18% ATK & +15% Speed (3 mnt)."),
        GameItemDef("mushroom_stew", "Semur Jamur Rimba", ItemCategory.CONSUMABLE, 255, null, 80, 13, 0xFFA1887F, "+80 STA, +20 MP • Buff +25% DEF (3 mnt)."),
        GameItemDef("tropical_smoothie", "Smoothie Tropis Emas", ItemCategory.CONSUMABLE, 360, null, 95, 16, 0xFFFFB300, "+95 STA, +35 MP • Buff +20% ATK & +20% Speed (3,5 mnt)."),
        GameItemDef("grape_wine", "Sari Anggur Bangsawan", ItemCategory.CONSUMABLE, 390, null, 75, 18, 0xFF7B1FA2, "+75 STA, +50 MP • Buff +25% ATK & +20% DEF (3,5 mnt)."),
        GameItemDef("starfruit_elixir", "Eliksir Buah Bintang", ItemCategory.CONSUMABLE, 680, null, 100, 35, 0xFFFFD54F, "Full STA & MP • ULTIMATE +35% ATK, +25% Speed, +30% DEF (5 mnt)!"),

        // Monster & Raid Boss Loot
        GameItemDef("slime_gel", "Gel Slime", ItemCategory.RESOURCE, 24, null, 0, 3, 0xFF4BE08A, "Tetesan kenyal Slime Rimba untuk bahan ramuan."),
        GameItemDef("goblin_fang", "Taring Goblin", ItemCategory.RESOURCE, 42, null, 0, 5, 0xFFE86A42, "Trofi buruan dari Goblin Penjarah."),
        GameItemDef("shadow_pelt", "Bulu Serigala Bayangan", ItemCategory.RESOURCE, 70, null, 0, 9, 0xFF7B6CE6, "Bulu mistis bernilai tinggi di Pasar Trade."),
        GameItemDef("ancient_bone", "Tulang Kuno", ItemCategory.RESOURCE, 82, null, 0, 11, 0xFFE5DFD0, "Peninggalan Reruntuhan Golem Kuno."),
        GameItemDef("golem_core", "Inti Golem", ItemCategory.RESOURCE, 135, null, 0, 18, 0xFFF2C14E, "Inti energi kuno dari Golem Batu & Titan."),
        GameItemDef("dragon_scale", "Sisik Naga Api", ItemCategory.RESOURCE, 210, null, 0, 28, 0xFFE85D5D, "Sisik legendaris dari Wyvern & Raja Naga Ignis."),
        GameItemDef("boss_relic", "Relik Raid Agung", ItemCategory.RESOURCE, 420, null, 0, 65, 0xFFFF5CA8, "Relik kebanggaan penakluk Bos Raid Kawah Naga!"),

        // Signature Monster Loot (20% drop chance per kill)
        GameItemDef("loot_slime_glob", "Gumpalan Slime", ItemCategory.RESOURCE, 30, null, 0, 3, 0xFF4BE08A, "Gumpalan lendir khas Slime Rimba."),
        GameItemDef("loot_venom_vial", "Botol Lendir Hijau", ItemCategory.RESOURCE, 55, null, 0, 5, 0xFF6BE36B, "Lendir slime langka yang tersegel dalam botol."),
        GameItemDef("loot_spore_cap", "Topi Jamur Spora", ItemCategory.RESOURCE, 38, null, 0, 4, 0xFFB565E8, "Tudung jamur bercahaya ungu dari Jamur Liar."),
        GameItemDef("loot_fairy_dust", "Kantong Serbuk Spora", ItemCategory.RESOURCE, 70, null, 0, 6, 0xFFC59BFF, "Serbuk spora berkilau, langka."),
        GameItemDef("loot_thief_dagger", "Belati Pencuri", ItemCategory.RESOURCE, 58, null, 0, 6, 0xFFB0B7C3, "Belati curian milik Tikus Bandit."),
        GameItemDef("loot_coin_pouch", "Kantong Koin Curian", ItemCategory.RESOURCE, 90, null, 0, 7, 0xFFF2C14E, "Kantong koin hasil jarahan tikus. Laku mahal!"),
        GameItemDef("loot_bat_wing", "Sayap Kelelawar", ItemCategory.RESOURCE, 52, null, 0, 5, 0xFF8E6BC9, "Sayap tipis Kelelawar Gua."),
        GameItemDef("loot_phantom_fang", "Taring Bayang Ungu", ItemCategory.RESOURCE, 95, null, 0, 8, 0xFFA77BFF, "Taring kelelawar berselimut aura ungu."),
        GameItemDef("loot_spiked_club", "Gada Berduri Goblin", ItemCategory.RESOURCE, 70, null, 0, 7, 0xFFB07A48, "Senjata kasar Goblin Penjarah."),
        GameItemDef("loot_patched_hide", "Kulit Tambalan Goblin", ItemCategory.RESOURCE, 60, null, 0, 6, 0xFF9B6B43, "Jubah kulit tambal sulam milik goblin."),
        GameItemDef("loot_hornet_stinger", "Sengat Tawon Raksasa", ItemCategory.RESOURCE, 75, null, 0, 7, 0xFFF2B53A, "Sengat beracun berlumur madu."),
        GameItemDef("loot_honey_drop", "Tetes Madu Emas", ItemCategory.RESOURCE, 120, null, 0, 9, 0xFFFFC233, "Madu ratu tawon yang sangat langka."),
        GameItemDef("loot_frog_spear", "Tombak Prajurit Katak", ItemCategory.RESOURCE, 82, null, 0, 8, 0xFF7BA05B, "Tombak batu milik Prajurit Katak."),
        GameItemDef("loot_toxic_emerald", "Zamrud Rawa", ItemCategory.RESOURCE, 140, null, 0, 10, 0xFF3CCB7F, "Permata hijau dari rawa katak."),
        GameItemDef("loot_boar_tusk", "Gading Babi Hutan", ItemCategory.RESOURCE, 95, null, 0, 9, 0xFFE8DCC0, "Gading besar Babi Lumut."),
        GameItemDef("loot_moss_rune", "Batu Rune Berlumut", ItemCategory.RESOURCE, 150, null, 0, 11, 0xFF7FA36A, "Batu rune kuno yang tertelan lumut."),
        GameItemDef("loot_wolf_pelt", "Kulit Serigala Bayangan", ItemCategory.RESOURCE, 120, null, 0, 11, 0xFF5A4C7A, "Kulit utuh Serigala Bayangan."),
        GameItemDef("loot_shadow_claw", "Cakar Bayangan", ItemCategory.RESOURCE, 180, null, 0, 13, 0xFF7B6CE6, "Cakar hitam berasap ungu."),
        GameItemDef("loot_cobra_fang", "Taring Kobra Zamrud", ItemCategory.RESOURCE, 130, null, 0, 12, 0xFF56D364, "Taring berbisa yang masih meneteskan racun."),
        GameItemDef("loot_cracked_bone", "Tulang Retak Kuno", ItemCategory.RESOURCE, 110, null, 0, 10, 0xFFE5DFD0, "Tulang kerangka prajurit kuno."),
        GameItemDef("loot_skull_helm", "Tengkorak Berhelm", ItemCategory.RESOURCE, 200, null, 0, 15, 0xFFB9A57E, "Tengkorak lengkap dengan helm besi berkarat."),
        GameItemDef("loot_spider_silk", "Kepompong Sutra Laba", ItemCategory.RESOURCE, 140, null, 0, 12, 0xFFDDE8D0, "Gulungan sutra lengket Laba-Laba Bisa."),
        GameItemDef("loot_tide_orb", "Bola Arus Air", ItemCategory.RESOURCE, 170, null, 0, 14, 0xFF4FC3F7, "Bola air berputar dari Elemen Air."),
        GameItemDef("loot_spirit_flame", "Api Roh Biru", ItemCategory.RESOURCE, 240, null, 0, 17, 0xFF7FE3F0, "Nyala roh dingin yang tak pernah padam."),
        GameItemDef("loot_golem_heart", "Jantung Golem Batu", ItemCategory.RESOURCE, 210, null, 0, 16, 0xFFB8B8B8, "Jantung batu berukir rune."),
        GameItemDef("loot_rusted_shield", "Perisai Retak", ItemCategory.RESOURCE, 160, null, 0, 13, 0xFF9DA3A8, "Perisai besi tua yang masih kokoh."),
        GameItemDef("loot_treant_heartwood", "Inti Kayu Treant", ItemCategory.RESOURCE, 220, null, 0, 16, 0xFF6DBE45, "Kayu hidup bermata hijau dari Treant Purba."),
        GameItemDef("loot_wyvern_wing", "Sayap Wyvern Api", ItemCategory.RESOURCE, 280, null, 0, 20, 0xFFE07A3E, "Sayap kulit wyvern yang masih hangat."),
        GameItemDef("loot_wyvern_scale", "Sisik Wyvern Merah", ItemCategory.RESOURCE, 360, null, 0, 24, 0xFFE85D5D, "Sisik wyvern tahan api, sangat langka."),
        GameItemDef("loot_orc_war_totem", "Kalung Taring Panglima", ItemCategory.RESOURCE, 260, null, 0, 19, 0xFFC9A26B, "Kalung trofi Panglima Orc."),
        GameItemDef("loot_fang_necklace", "Kalung Taring Buas", ItemCategory.RESOURCE, 330, null, 0, 22, 0xFFE8D9B5, "Kalung taring langka milik panglima."),
        GameItemDef("loot_scorpion_tail", "Ekor Kalajengking Gurun", ItemCategory.RESOURCE, 250, null, 0, 18, 0xFFD99A3A, "Ekor beruas dengan sengat tajam."),
        GameItemDef("loot_scorpion_pincer", "Capit Kalajengking", ItemCategory.RESOURCE, 300, null, 0, 21, 0xFFD8584A, "Capit besar berduri, langka."),
        GameItemDef("loot_cursed_scarab", "Kumbang Scarab Terkutuk", ItemCategory.RESOURCE, 290, null, 0, 21, 0xFF3FB6A8, "Scarab emas berbalut perban mumi."),
        GameItemDef("loot_tomb_key", "Kunci Makam Emas", ItemCategory.RESOURCE, 420, null, 0, 27, 0xFFF2C14E, "Kunci makam firaun. Sangat langka!"),
        GameItemDef("loot_griffin_feather", "Bulu Griffin Langit", ItemCategory.RESOURCE, 300, null, 0, 22, 0xFF5C9BE8, "Bulu biru keemasan Griffin Langit."),
        GameItemDef("loot_arcane_tablet", "Prasasti Rune Ungu", ItemCategory.RESOURCE, 320, null, 0, 23, 0xFFA77BFF, "Prasasti batu bercahaya milik Gargoyle."),
        GameItemDef("loot_minotaur_horn", "Tanduk Minotaur", ItemCategory.RESOURCE, 340, null, 0, 24, 0xFF8B6A4A, "Tanduk besar bercincin emas."),
        GameItemDef("loot_yeti_horn", "Tanduk Es Yeti", ItemCategory.RESOURCE, 350, null, 0, 25, 0xFFA8D8F0, "Tanduk beku berbalut bulu Yeti."),
        GameItemDef("loot_frost_crystal", "Kristal Es Abadi", ItemCategory.RESOURCE, 380, null, 0, 26, 0xFF7FD3FF, "Kristal es dari jantung Elemen Es."),
        GameItemDef("loot_amethyst_cluster", "Gugus Ametis", ItemCategory.RESOURCE, 460, null, 0, 30, 0xFFB47CFF, "Gugus kristal ungu yang langka."),
        GameItemDef("loot_polar_plate", "Zirah Beruang Kutub", ItemCategory.RESOURCE, 400, null, 0, 27, 0xFFC8D6E0, "Pelat zirah beku berduri."),
        GameItemDef("loot_void_orb", "Bola Kehampaan", ItemCategory.RESOURCE, 480, null, 0, 31, 0xFF8A4DFF, "Bola energi gelap Ahli Nujum Bayangan."),
        GameItemDef("loot_dusk_orb", "Orb Senja Kelam", ItemCategory.RESOURCE, 560, null, 0, 35, 0xFF6A3FB0, "Orb kegelapan yang sangat langka."),
        GameItemDef("loot_dark_ingot", "Batangan Besi Kelam", ItemCategory.RESOURCE, 500, null, 0, 32, 0xFF8A2E2E, "Logam terkutuk dari zirah Ksatria Kelam."),
        GameItemDef("loot_demon_horn", "Tanduk Iblis Neraka", ItemCategory.RESOURCE, 560, null, 0, 35, 0xFFE04A2A, "Tanduk membara Iblis Neraka."),
        GameItemDef("loot_ember_heart", "Jantung Bara Iblis", ItemCategory.RESOURCE, 720, null, 0, 42, 0xFFFF7043, "Jantung api iblis. Super langka!"),
        GameItemDef("loot_magma_claw", "Cakar Magma", ItemCategory.RESOURCE, 640, null, 0, 38, 0xFFFF5A2A, "Cakar lava retak milik Iblis Neraka.")
    )

    val itemById: Map<String, GameItemDef> = items.associateBy { it.id }

    val crops: List<CropDef> = listOf(
        // Tier 1 Biasa (Gandum 1 mnt = 60 dtk tercepat!)
        CropDef("wheat_seed", "wheat", "Gandum Emas", 60L, 2, 3, 14, 0xFFE8C85A),
        CropDef("lettuce_seed", "lettuce", "Selada Keriting", 75L, 2, 3, 18, 0xFF81C784),
        CropDef("potato_seed", "potato", "Kentang Lembah", 90L, 2, 3, 20, 0xFFC99D66),
        CropDef("radish_seed", "radish", "Lobak Merah", 100L, 2, 3, 20, 0xFFEC407A),
        CropDef("carrot_seed", "carrot", "Wortel Segar", 110L, 2, 3, 22, 0xFFF27D32),
        CropDef("onion_seed", "onion", "Bawang Merah", 120L, 2, 4, 22, 0xFFAB47BC),
        CropDef("cucumber_seed", "cucumber", "Timun Segar", 130L, 2, 3, 24, 0xFF43A047),
        // Tier 2 Segar (~2.5x dari Gandum = 150-300 dtk)
        CropDef("cabbage_seed", "cabbage", "Kubis Hijau", 150L, 2, 3, 24, 0xFF66BB6A),
        CropDef("garlic_seed", "garlic", "Bawang Putih", 165L, 2, 4, 26, 0xFFE0D7C6),
        CropDef("tomato_seed", "tomato", "Tomat Merah", 180L, 2, 4, 28, 0xFFE53935),
        CropDef("corn_seed", "corn", "Jagung Manis", 200L, 2, 3, 30, 0xFFFDD835),
        CropDef("chili_seed", "chili", "Cabai Pedas", 225L, 2, 4, 34, 0xFFD84315),
        CropDef("eggplant_seed", "eggplant", "Terong Ungu", 250L, 2, 3, 36, 0xFF8E24AA),
        CropDef("broccoli_seed", "broccoli", "Brokoli Hijau", 275L, 2, 3, 38, 0xFF2E7D32),
        CropDef("mushroom_seed", "mushroom", "Jamur Hutan", 300L, 2, 3, 44, 0xFFA1887F),
        // Tier 3 Pilihan (~2.5x dari Tier 2 = 375-660 dtk)
        CropDef("strawberry_seed", "strawberry", "Stroberi Manis", 375L, 2, 4, 42, 0xFFE91E63),
        CropDef("lemon_seed", "lemon", "Lemon Segar", 400L, 2, 3, 44, 0xFFFFEE58),
        CropDef("banana_seed", "banana", "Pisang Emas", 420L, 2, 3, 44, 0xFFFBC02D),
        CropDef("orange_seed", "orange", "Jeruk Manis", 450L, 2, 3, 46, 0xFFFB8C00),
        CropDef("pumpkin_seed", "pumpkin", "Labu Emas", 480L, 1, 2, 45, 0xFFF4A825),
        CropDef("apple_seed", "apple", "Apel Merah", 510L, 2, 3, 48, 0xFFD32F2F),
        CropDef("pear_seed", "pear", "Pir Hijau", 540L, 2, 3, 50, 0xFFAED581),
        CropDef("melon_seed", "melon", "Melon Madu", 600L, 1, 2, 54, 0xFF9CCC65),
        CropDef("cherry_seed", "cherry", "Ceri Delima", 660L, 2, 4, 56, 0xFFC2185B),
        // Tier 4 Premium (~2.5x dari Tier 3 = 938-1500 dtk)
        CropDef("watermelon_seed", "watermelon", "Semangka Raksasa", 938L, 1, 2, 58, 0xFF388E3C),
        CropDef("mango_seed", "mango", "Mangga Harum", 1020L, 2, 3, 60, 0xFFFF7043),
        CropDef("peach_seed", "peach", "Persik Lembut", 1110L, 2, 3, 62, 0xFFFF8A80),
        CropDef("pineapple_seed", "pineapple", "Nanas Emas", 1200L, 1, 2, 64, 0xFFFFB300),
        CropDef("blueberry_seed", "blueberry", "Bluberi Mistis", 1320L, 2, 4, 68, 0xFF3949AB),
        CropDef("grape_seed", "grape", "Anggur Ungu", 1410L, 2, 3, 72, 0xFF7B1FA2),
        CropDef("coconut_seed", "coconut", "Kelapa Tropis", 1500L, 1, 2, 78, 0xFF8D6E63),
        // Tier 5 Legendaris (~2.5x dari Tier 4 = 2345 dtk / ~39 mnt)
        CropDef("starfruit_seed", "starfruit", "Buah Bintang Emas", 2345L, 1, 2, 180, 0xFFFFD54F)
    )

    val cropBySeedId: Map<String, CropDef> = crops.associateBy { it.seedId }

    val animals: List<AnimalDef> = listOf(
        AnimalDef("chicken", "Ayam Kampung", 120, "egg", 300L, 45, 18, 0xFFF7E5C8),
        AnimalDef("rabbit", "Kelinci Lembah", 210, "rabbit_fur", 480L, 85, 28, 0xFFD9A679),
        AnimalDef("pigeon", "Merpati Pos", 220, "pigeon_egg", 600L, 90, 30, 0xFFB8C7D9),
        AnimalDef("sheep", "Domba Putih", 240, "wool", 720L, 95, 32, 0xFFE8EEF2),
        AnimalDef("sheep_black", "Domba Hitam", 290, "wool_black", 720L, 115, 38, 0xFF4B525C),
        AnimalDef("cow", "Sapi Perah", 360, "milk", 900L, 140, 46, 0xFFD9F1FA),
        AnimalDef("golden_stag", "Rusa Emas", 880, "golden_horn", 900L, 380, 95, 0xFFF5C842)
    )

    val animalByType: Map<String, AnimalDef> = animals.associateBy { it.type }

    // 12 Isometric House Levels — Player Level Req: 10 + 2.5 * lv * (lv - 1) -> Lv.1=10, Lv.2=15, Lv.3=25, Lv.4=40, ...
    val houseTiers: List<HouseTierDef> = listOf(
        HouseTierDef(1, "Gubuk Perintis", "Rumah awal saat membeli Wilayahku", 10, 0, emptyMap(), 150, 0),
        HouseTierDef(2, "Pondok Kayu Tua", "Pondok kayu kokoh dengan cerobong asap", 15, 1500, mapOf("wood" to 20, "stone" to 12, "slime_gel" to 6), 400, 0),
        HouseTierDef(3, "Pondok Jerami Rapi", "Rumah kayu rapi dengan tumpukan kayu bakar", 25, 3200, mapOf("wood" to 35, "stone" to 22, "iron_ore" to 8, "goblin_fang" to 6), 850, 0),
        HouseTierDef(4, "Rumah Kayu Batu", "Pondasi batu kuat dengan perapian hangat", 40, 6000, mapOf("hardwood" to 16, "stone" to 32, "iron_ore" to 16, "shadow_pelt" to 8), 1500, 0),
        HouseTierDef(5, "Rumah Genteng Hangat", "Berjendela bunga & beratap genteng merah", 60, 10500, mapOf("hardwood" to 24, "iron_ore" to 24, "gold_ore" to 8, "ancient_bone" to 10), 2400, 0),
        HouseTierDef(6, "Rumah Balkon Dua Lantai", "Balkon kayu luas dengan lantai dasar batu", 85, 16500, mapOf("hardwood" to 32, "stone" to 45, "gold_ore" to 14, "golem_core" to 8), 3600, 0),
        HouseTierDef(7, "Vila Atap Biru", "Vila bangsawan megah beratap biru laut", 115, 24000, mapOf("hardwood" to 42, "iron_ore" to 35, "gold_ore" to 22, "crystal" to 6, "golem_core" to 12), 5200, 0),
        HouseTierDef(8, "Manor Kaca Patri", "Manor batu putih elegan dengan kaca patri", 150, 34000, mapOf("hardwood" to 54, "stone" to 65, "gold_ore" to 30, "crystal" to 12, "dragon_scale" to 8), 7200, 0),
        HouseTierDef(9, "Puri Teras Megah", "Puri luas beranda kayu khas Tuan Tanah", 190, 48000, mapOf("hardwood" to 68, "iron_ore" to 50, "gold_ore" to 40, "crystal" to 18, "dragon_scale" to 14), 9800, 0),
        HouseTierDef(10, "Istana Bangsawan Biru", "Istana megah beratap biru berlapis emas", 235, 66000, mapOf("hardwood" to 82, "stone" to 85, "gold_ore" to 52, "crystal" to 26, "dragon_scale" to 20, "boss_relic" to 3), 13200, 0),
        HouseTierDef(11, "Istana Zamrud Adipati", "Istana zamrud dengan taman bunga kerajaan", 285, 88000, mapOf("hardwood" to 100, "gold_ore" to 68, "crystal" to 36, "golem_core" to 24, "dragon_scale" to 28, "boss_relic" to 6), 17500, 0),
        HouseTierDef(12, "Istana Maharaja Agung", "Takhta tertinggi dengan kubah kaca emas!", 340, 120000, mapOf("hardwood" to 125, "stone" to 120, "gold_ore" to 90, "crystal" to 50, "dragon_scale" to 40, "boss_relic" to 12), 25000, 0)
    )

    val estateNpc: NpcDef = NpcDef(
        id = "estate_steward",
        name = "Pengurus Nara",
        role = "Pengurus Wilayahku",
        worldX = 1290f,
        worldY = 510f,
        cloakHex = 0xFFE6A13C,
        greeting = "Selamat datang di Wilayahku! Di sini kamu bisa membeli Tanah Pertanian, Kandang Peternakan, Hewan Ternak, dan Bibit — lalu bebas menaruhnya di mana saja!",
        favoriteItemId = "wheat",
        tip = "Beli Tanah Pertanian atau Kandang, pilih di Tas, lalu tekan A di area rumput kosong Wilayahku!"
    )

    val structures: List<StructureDef> = listOf(
        StructureDef("windmill", "Kincir Angin", "Mempercepat tumbuh panen +25% & +260 Kekuasaan", 220, mapOf("wood" to 16, "stone" to 10), 260, 560f, 360f, 0xFFE8C85A),
        StructureDef("forge", "Tungku Pandai Besi", "Bonus hasil tambang +1 & +420 Kekuasaan", 380, mapOf("stone" to 22, "iron_ore" to 10), 420, 1640f, 360f, 0xFFE07A52),
        StructureDef("wood_workshop", "Pondok Tukang Kayu", "Bengkel olah kayu bioma dengan tukang aktif & +350 Kekuasaan", 450, mapOf("wood" to 20, "stone" to 12), 350, 740f, 520f, 0xFFC48A47),
        StructureDef("stone_workshop", "Pondok Tukang Batu", "Bengkel olah Batu Granit, Bijih Besi, Emas & Kristal +480 Kekuasaan", 650, mapOf("stone" to 24, "iron_ore" to 12), 480, 1460f, 520f, 0xFF8C9BA5),
        StructureDef("watchtower", "Menara Pengawas", "Simbol wibawa wilayah & +680 Kekuasaan", 620, mapOf("hardwood" to 14, "stone" to 24, "iron_ore" to 10), 680, 360f, 680f, 0xFF7FA6C9),
        StructureDef("monument", "Tugu Penguasa", "Monumen kristal abadi +1400 Kekuasaan", 1200, mapOf("stone" to 30, "gold_ore" to 12, "crystal" to 6), 1400, 1840f, 680f, 0xFFA77BFF)
    )

    val stoneWorkshopRecipes: List<CraftRecipe> = listOf(
        CraftRecipe("ws_stone_block", "stone_block", 1, mapOf("stone" to 5), 18, cookSeconds = 30),
        CraftRecipe("ws_iron_ingot", "iron_ingot", 1, mapOf("iron_ore" to 6), 34, cookSeconds = 45),
        CraftRecipe("ws_gold_ingot", "gold_ingot", 1, mapOf("gold_ore" to 7), 62, cookSeconds = 60),
        CraftRecipe("ws_refined_crystal", "refined_crystal", 1, mapOf("crystal" to 8), 115, cookSeconds = 90)
    )

    val woodWorkshopRecipes: List<CraftRecipe> = listOf(
        CraftRecipe("ws_plank_pine", "plank_pine", 1, mapOf("wood" to 5), 16, cookSeconds = 30),
        CraftRecipe("ws_plank_oak", "plank_oak", 1, mapOf("wood_oak" to 5), 18, cookSeconds = 30),
        CraftRecipe("ws_plank_apple", "plank_apple", 1, mapOf("wood_apple" to 5), 22, cookSeconds = 35),
        CraftRecipe("ws_plank_dead", "plank_dead", 1, mapOf("wood_dead" to 5), 22, cookSeconds = 35),
        CraftRecipe("ws_plank_palm", "plank_palm", 1, mapOf("wood_palm" to 5), 26, cookSeconds = 40),
        CraftRecipe("ws_plank_maple", "plank_maple", 1, mapOf("wood_maple" to 5), 30, cookSeconds = 45),
        CraftRecipe("ws_plank_sakura", "plank_sakura", 1, mapOf("wood_sakura" to 5), 32, cookSeconds = 45),
        CraftRecipe("ws_plank_swamp", "plank_swamp", 1, mapOf("hardwood" to 5), 36, cookSeconds = 50),
        CraftRecipe("ws_plank_snow", "plank_snow", 1, mapOf("wood_snow" to 5), 42, cookSeconds = 55),
        CraftRecipe("ws_plank_mushroom", "plank_mushroom", 1, mapOf("wood_mushroom" to 6), 54, cookSeconds = 60),
        CraftRecipe("ws_plank_ice", "plank_ice", 1, mapOf("wood_ice" to 6), 70, cookSeconds = 75),
        CraftRecipe("ws_plank_ember", "plank_ember", 1, mapOf("wood_ember" to 6), 90, cookSeconds = 90)
    )

    fun isWorkshopStructure(structureId: String): Boolean =
        structureId == "wood_workshop" || structureId == "stone_workshop"

    fun structureItemId(structureId: String): String = "struct_$structureId"

    fun structureIdFromItemId(itemId: String?): String? =
        if (itemId != null && itemId.startsWith("struct_")) itemId.removePrefix("struct_") else null

    fun penTypeFromItemId(itemId: String?): String? = when (itemId) {
        "pasture_pen_item" -> "chicken"
        "pen_sheep_item" -> "sheep"
        "pen_rabbit_item" -> "rabbit"
        "pen_cow_item" -> "cow"
        "pen_pigeon_item" -> "pigeon"
        else -> null
    }

    fun penItemIdFromType(penType: String): String = when (penType) {
        "sheep" -> "pen_sheep_item"
        "rabbit" -> "pen_rabbit_item"
        "cow" -> "pen_cow_item"
        "pigeon" -> "pen_pigeon_item"
        else -> "pasture_pen_item"
    }

    fun isPenItem(itemId: String?): Boolean = penTypeFromItemId(itemId) != null

    fun requiredPenTypeForAnimal(animalType: String): String = when (animalType) {
        "chicken" -> "chicken"
        "sheep", "sheep_black" -> "sheep"
        "rabbit" -> "rabbit"
        "cow" -> "cow"
        "pigeon" -> "pigeon"
        else -> "chicken"
    }

    fun penCapacity(penType: String): Int = when (penType) {
        "chicken" -> 10
        "sheep" -> 8 // maks 4 domba putih + 4 domba hitam
        "rabbit" -> 8
        "cow" -> 6
        "pigeon" -> 10
        else -> 10
    }

    fun penLabel(penType: String): String = when (penType) {
        "sheep" -> "Kandang Domba"
        "rabbit" -> "Kandang Kelinci"
        "cow" -> "Kandang Sapi"
        "pigeon" -> "Kandang Merpati"
        else -> "Kandang Ayam"
    }

    fun isPlaceableEstateItem(itemId: String?): Boolean =
        itemId == "farm_plot_item" || isPenItem(itemId) || structureIdFromItemId(itemId) != null

    fun isFurnitureItem(itemId: String?): Boolean =
        itemId != null && itemId.startsWith("furn_")

    val craftRecipes: List<CraftRecipe> = listOf(
        CraftRecipe("craft_bread", "bread", 2, mapOf("wheat" to 2), 14, cookSeconds = 120),
        CraftRecipe("craft_potion", "health_potion", 2, mapOf("slime_gel" to 2, "carrot" to 1), 22, cookSeconds = 120),
        CraftRecipe("craft_salad_bowl", "salad_bowl", 1, mapOf("lettuce" to 2, "tomato" to 2, "cucumber" to 1), 34, cookSeconds = 120),
        CraftRecipe("craft_pumpkin_soup", "pumpkin_soup", 1, mapOf("pumpkin" to 2, "milk" to 1), 36, cookSeconds = 150),
        CraftRecipe("craft_chili_skewer", "chili_skewer", 1, mapOf("chili" to 2, "onion" to 1, "egg" to 1), 38, cookSeconds = 150),
        CraftRecipe("craft_watermelon_juice", "watermelon_juice", 1, mapOf("watermelon" to 1, "lemon" to 1), 40, cookSeconds = 180),
        CraftRecipe("craft_strawberry_cake", "strawberry_cake", 1, mapOf("strawberry" to 2, "wheat" to 2, "egg" to 1), 48, cookSeconds = 210),
        CraftRecipe("craft_mushroom_stew", "mushroom_stew", 1, mapOf("mushroom" to 2, "potato" to 2, "garlic" to 1), 50, cookSeconds = 240),
        CraftRecipe("craft_feast", "royal_feast", 1, mapOf("pumpkin" to 1, "milk" to 1, "tilapia" to 1), 35, cookSeconds = 240),
        CraftRecipe("craft_elixir", "hero_elixir", 1, mapOf("golem_core" to 1, "milk" to 1, "slime_gel" to 2), 45, cookSeconds = 270),
        CraftRecipe("craft_tropical_smoothie", "tropical_smoothie", 1, mapOf("mango" to 1, "pineapple" to 1, "coconut" to 1), 65, cookSeconds = 300),
        CraftRecipe("craft_grape_wine", "grape_wine", 1, mapOf("grape" to 2, "cherry" to 1), 70, cookSeconds = 330),
        CraftRecipe("craft_starfruit_elixir", "starfruit_elixir", 1, mapOf("starfruit" to 1, "blueberry" to 1, "crystal" to 1), 120, cookSeconds = 480),
        CraftRecipe("craft_hardwood", "hardwood", 1, mapOf("wood" to 5), 10, cookSeconds = 120),
        // Pengolahan 12 Kayu Bioma & Material Agar Semua Item Berfungsi!
        CraftRecipe("craft_oak_hardwood", "hardwood", 1, mapOf("wood_oak" to 3), 14, cookSeconds = 90),
        CraftRecipe("craft_apple_harvest", "apple", 2, mapOf("wood_apple" to 2), 16, cookSeconds = 60),
        CraftRecipe("craft_sakura_elixir", "hero_elixir", 1, mapOf("wood_sakura" to 2, "milk" to 1), 42, cookSeconds = 180),
        CraftRecipe("craft_maple_feast", "royal_feast", 1, mapOf("wood_maple" to 2, "pumpkin" to 1), 38, cookSeconds = 180),
        CraftRecipe("craft_snow_hardwood", "hardwood", 2, mapOf("wood_snow" to 2), 22, cookSeconds = 90),
        CraftRecipe("craft_ice_crystal", "crystal", 1, mapOf("wood_ice" to 2), 45, cookSeconds = 150),
        CraftRecipe("craft_palm_smoothie", "tropical_smoothie", 1, mapOf("wood_palm" to 2, "coconut" to 1), 58, cookSeconds = 210),
        CraftRecipe("craft_deadwood_smelt", "gold_ore", 1, mapOf("wood_dead" to 2, "iron_ore" to 1), 28, cookSeconds = 120),
        CraftRecipe("craft_giant_mushroom_stew", "mushroom_stew", 2, mapOf("wood_mushroom" to 2, "garlic" to 1), 54, cookSeconds = 180),
        CraftRecipe("craft_ember_crystal", "crystal", 2, mapOf("wood_ember" to 2, "gold_ore" to 1), 65, cookSeconds = 180),
        // Pengolahan Ternak, Kain, Baju Zirah, Ikan & Loot Monster Langka
        CraftRecipe("craft_cheese", "cheese", 1, mapOf("milk" to 2, "egg" to 1), 36, cookSeconds = 120),
        CraftRecipe("craft_rabbit_charm", "rabbit_charm", 1, mapOf("rabbit_fur" to 2, "wool" to 1), 42, cookSeconds = 120),
        CraftRecipe("craft_cloth_linen", "cloth_linen", 1, mapOf("wool" to 3), 30, cookSeconds = 90),
        CraftRecipe("craft_cloth_velvet", "cloth_velvet", 1, mapOf("wool_black" to 3, "rabbit_fur" to 1), 48, cookSeconds = 120),
        CraftRecipe("craft_cloth_aether", "cloth_aether", 1, mapOf("cloth_velvet" to 1, "pigeon_feather" to 3, "crystal" to 1), 75, cookSeconds = 180),
        CraftRecipe("craft_armor_wool", "armor_wool", 1, mapOf("cloth_linen" to 2, "iron_ore" to 2), 60, cookSeconds = 150),
        CraftRecipe("craft_armor_shadow", "armor_shadow", 1, mapOf("cloth_velvet" to 2, "gold_ore" to 2, "rabbit_fur" to 2), 95, cookSeconds = 210),
        CraftRecipe("craft_armor_aether", "armor_aether", 1, mapOf("cloth_aether" to 2, "dragon_scale" to 2, "pigeon_feather" to 2), 160, cookSeconds = 300),
        CraftRecipe("craft_wool_potion", "health_potion", 2, mapOf("wool" to 2, "slime_gel" to 1), 24, cookSeconds = 90),
        CraftRecipe("craft_horn_elixir", "hero_elixir", 2, mapOf("golden_horn" to 1, "milk" to 1), 60, cookSeconds = 210),
        CraftRecipe("craft_koi_feast", "royal_feast", 1, mapOf("golden_koi" to 1, "wheat" to 2), 40, cookSeconds = 150),
        CraftRecipe("craft_eel_elixir", "hero_elixir", 1, mapOf("spark_eel" to 1, "lemon" to 1), 50, cookSeconds = 180),
        CraftRecipe("craft_aether_carp_elixir", "starfruit_elixir", 1, mapOf("aether_carp" to 1, "crystal" to 1), 110, cookSeconds = 360),
        CraftRecipe("craft_treant_hardwood", "hardwood", 3, mapOf("loot_treant_heartwood" to 1), 32, cookSeconds = 90),
        CraftRecipe("craft_frost_crystal", "crystal", 2, mapOf("loot_frost_crystal" to 1), 48, cookSeconds = 120),
        CraftRecipe("craft_golem_heart_core", "golem_core", 2, mapOf("loot_golem_heart" to 1), 44, cookSeconds = 120),
        CraftRecipe("craft_wyvern_scale_forge", "dragon_scale", 2, mapOf("loot_wyvern_scale" to 1), 56, cookSeconds = 150),
        CraftRecipe("craft_ember_relic", "boss_relic", 1, mapOf("loot_ember_heart" to 1, "wood_ember" to 2), 95, cookSeconds = 240)
    )

    val weaponForgeRecipes: List<WeaponForgeRecipe> = listOf(
        // Tier BIASA (10.000 Emas + bahan olahan Pondok Kayu & Pondok Batu; sword_01 gratis untuk player baru!)
        WeaponForgeRecipe("sword_02", 10_000L, mapOf("plank_pine" to 2, "stone_block" to 2, "iron_ingot" to 1, "slime_gel" to 3), 80L),
        WeaponForgeRecipe("sword_03", 10_000L, mapOf("plank_oak" to 2, "iron_ingot" to 1, "slime_gel" to 4, "goblin_fang" to 3), 110L),
        WeaponForgeRecipe("sword_04", 10_000L, mapOf("plank_apple" to 2, "stone_block" to 2, "iron_ingot" to 2, "goblin_fang" to 5), 140L),
        WeaponForgeRecipe("sword_05", 10_000L, mapOf("plank_swamp" to 2, "iron_ingot" to 2, "goblin_fang" to 6, "shadow_pelt" to 4), 180L),

        // Tier LANGKA (20.000 Emas — kelipatan 2!)
        WeaponForgeRecipe("sword_06", 20_000L, mapOf("plank_swamp" to 2, "iron_ingot" to 2, "gold_ingot" to 1, "shadow_pelt" to 5), 240L),
        WeaponForgeRecipe("sword_07", 20_000L, mapOf("plank_sakura" to 2, "iron_ingot" to 2, "gold_ingot" to 1, "shadow_pelt" to 6), 280L),
        WeaponForgeRecipe("sword_08", 20_000L, mapOf("plank_maple" to 2, "gold_ingot" to 1, "refined_crystal" to 1, "ancient_bone" to 5), 320L),
        WeaponForgeRecipe("sword_09", 20_000L, mapOf("plank_swamp" to 2, "plank_sakura" to 2, "gold_ingot" to 2, "ancient_bone" to 6), 360L),
        WeaponForgeRecipe("sword_10", 20_000L, mapOf("plank_swamp" to 3, "gold_ingot" to 2, "refined_crystal" to 1, "ancient_bone" to 8), 420L),

        // Tier EPIK (40.000 Emas — kelipatan 2!)
        WeaponForgeRecipe("sword_11", 40_000L, mapOf("plank_maple" to 2, "gold_ingot" to 2, "refined_crystal" to 1, "golem_core" to 2), 520L),
        WeaponForgeRecipe("sword_12", 40_000L, mapOf("plank_snow" to 2, "gold_ingot" to 2, "refined_crystal" to 1, "golem_core" to 3), 580L),
        WeaponForgeRecipe("sword_13", 40_000L, mapOf("plank_dead" to 2, "gold_ingot" to 2, "refined_crystal" to 2, "golem_core" to 4), 640L),
        WeaponForgeRecipe("sword_14", 40_000L, mapOf("plank_ice" to 2, "plank_snow" to 2, "refined_crystal" to 2, "golem_core" to 4), 700L),
        WeaponForgeRecipe("sword_15", 40_000L, mapOf("plank_palm" to 3, "gold_ingot" to 3, "refined_crystal" to 2, "golem_core" to 5), 760L),
        WeaponForgeRecipe("sword_16", 40_000L, mapOf("stone_block" to 5, "gold_ingot" to 3, "refined_crystal" to 2, "golem_core" to 7), 840L),
        WeaponForgeRecipe("sword_17", 40_000L, mapOf("plank_dead" to 3, "ancient_bone" to 14, "refined_crystal" to 2, "golem_core" to 7), 920L),

        // Tier LEGENDARIS (80.000 Emas — kelipatan 2!)
        WeaponForgeRecipe("sword_18", 80_000L, mapOf("plank_mushroom" to 2, "refined_crystal" to 2, "golem_core" to 8, "dragon_scale" to 3), 1150L),
        WeaponForgeRecipe("sword_19", 80_000L, mapOf("plank_ice" to 3, "refined_crystal" to 3, "golem_core" to 8, "dragon_scale" to 4), 1280L),
        WeaponForgeRecipe("sword_20", 80_000L, mapOf("plank_ember" to 2, "gold_ingot" to 3, "refined_crystal" to 3, "dragon_scale" to 5), 1400L),
        WeaponForgeRecipe("sword_21", 80_000L, mapOf("plank_swamp" to 4, "gold_ingot" to 4, "refined_crystal" to 3, "dragon_scale" to 6, "boss_relic" to 1), 1550L),
        WeaponForgeRecipe("sword_22", 80_000L, mapOf("plank_ember" to 3, "refined_crystal" to 3, "golem_core" to 10, "dragon_scale" to 8, "boss_relic" to 1), 1700L),
        WeaponForgeRecipe("sword_23", 80_000L, mapOf("plank_sakura" to 4, "refined_crystal" to 4, "golem_core" to 10, "dragon_scale" to 9, "boss_relic" to 2), 1850L),
        WeaponForgeRecipe("sword_24", 80_000L, mapOf("plank_ice" to 3, "plank_mushroom" to 3, "refined_crystal" to 4, "dragon_scale" to 10, "boss_relic" to 2), 2050L),

        // Tier MITOLOGI (160.000 Emas — kelipatan 2! Bahan paling langka & Relik Raid)
        WeaponForgeRecipe("sword_25", 160_000L, mapOf("plank_ice" to 4, "refined_crystal" to 4, "golem_core" to 12, "dragon_scale" to 12, "boss_relic" to 3), 2500L),
        WeaponForgeRecipe("sword_26", 160_000L, mapOf("plank_ember" to 4, "gold_ingot" to 5, "refined_crystal" to 4, "dragon_scale" to 14, "boss_relic" to 3), 2800L),
        WeaponForgeRecipe("sword_27", 160_000L, mapOf("plank_mushroom" to 4, "refined_crystal" to 5, "golem_core" to 14, "dragon_scale" to 15, "boss_relic" to 4), 3100L),
        WeaponForgeRecipe("sword_28", 160_000L, mapOf("plank_ember" to 5, "refined_crystal" to 5, "golem_core" to 16, "dragon_scale" to 16, "boss_relic" to 4), 3500L),
        WeaponForgeRecipe("sword_29", 160_000L, mapOf("plank_dead" to 5, "plank_ember" to 5, "refined_crystal" to 6, "dragon_scale" to 18, "boss_relic" to 5), 4000L),
        WeaponForgeRecipe("sword_30", 160_000L, mapOf("plank_ember" to 6, "plank_ice" to 5, "refined_crystal" to 7, "golem_core" to 20, "dragon_scale" to 22, "boss_relic" to 6), 5000L)
    )

    val staffForgeRecipes: List<WeaponForgeRecipe> = weaponForgeRecipes.map { rec ->
        rec.copy(weaponId = rec.weaponId.replace("sword_", "staff_"))
    }

    val weaponForgeById: Map<String, WeaponForgeRecipe> =
        (weaponForgeRecipes + staffForgeRecipes).associateBy { it.weaponId }

    private val swordEffectById: Map<String, WeaponEffectDef> = mapOf(
        "sword_01" to WeaponEffectDef(WeaponQuality.BIASA, WeaponEffectType.CRIT_EDGE, critBonus = 0.04f, summary = "+4% Crit"),
        "sword_02" to WeaponEffectDef(WeaponQuality.BIASA, WeaponEffectType.CRIT_EDGE, critBonus = 0.06f, summary = "+6% Crit"),
        "sword_03" to WeaponEffectDef(WeaponQuality.BIASA, WeaponEffectType.FIRE_BURN, bonusDamagePercent = 5, summary = "+5% DMG Api"),
        "sword_04" to WeaponEffectDef(WeaponQuality.BIASA, WeaponEffectType.CRIT_EDGE, critBonus = 0.08f, summary = "+8% Crit"),
        "sword_05" to WeaponEffectDef(WeaponQuality.BIASA, WeaponEffectType.WIND_SWIFT, critBonus = 0.06f, bonusDamagePercent = 6, summary = "+6% DMG • +6% Crit"),
        "sword_06" to WeaponEffectDef(WeaponQuality.LANGKA, WeaponEffectType.CRIT_EDGE, critBonus = 0.10f, bonusDamagePercent = 6, summary = "+6% DMG • +10% Crit"),
        "sword_07" to WeaponEffectDef(WeaponQuality.LANGKA, WeaponEffectType.WIND_SWIFT, critBonus = 0.10f, bonusDamagePercent = 10, summary = "+10% DMG • +10% Crit"),
        "sword_08" to WeaponEffectDef(WeaponQuality.LANGKA, WeaponEffectType.FROST_CHILL, bonusDamagePercent = 12, summary = "+12% DMG Es"),
        "sword_09" to WeaponEffectDef(WeaponQuality.LANGKA, WeaponEffectType.VENOM_BITE, bonusDamagePercent = 12, summary = "+12% DMG Racun"),
        "sword_10" to WeaponEffectDef(WeaponQuality.LANGKA, WeaponEffectType.AETHER_SLAYER, bossBonusPercent = 15, summary = "+15% DMG Bos"),
        "sword_11" to WeaponEffectDef(WeaponQuality.EPIK, WeaponEffectType.VENOM_BITE, critBonus = 0.06f, bonusDamagePercent = 16, summary = "+16% Racun • +6% Crit"),
        "sword_12" to WeaponEffectDef(WeaponQuality.EPIK, WeaponEffectType.FROST_CHILL, critBonus = 0.08f, bonusDamagePercent = 18, summary = "+18% Es • +8% Crit"),
        "sword_13" to WeaponEffectDef(WeaponQuality.EPIK, WeaponEffectType.FIRE_BURN, bonusDamagePercent = 20, summary = "+20% DMG Api"),
        "sword_14" to WeaponEffectDef(WeaponQuality.EPIK, WeaponEffectType.FROST_CHILL, critBonus = 0.08f, bonusDamagePercent = 22, summary = "+22% Es • +8% Crit"),
        "sword_15" to WeaponEffectDef(WeaponQuality.EPIK, WeaponEffectType.LIGHTNING_STRIKE, critBonus = 0.10f, bonusDamagePercent = 22, summary = "+22% Petir • +10% Crit"),
        "sword_16" to WeaponEffectDef(WeaponQuality.EPIK, WeaponEffectType.AETHER_SLAYER, bonusDamagePercent = 16, bossBonusPercent = 22, summary = "+16% DMG • +22% Bos"),
        "sword_17" to WeaponEffectDef(WeaponQuality.EPIK, WeaponEffectType.CRIT_EDGE, critBonus = 0.18f, bonusDamagePercent = 15, summary = "+15% DMG • +18% Crit"),
        "sword_18" to WeaponEffectDef(WeaponQuality.LEGENDARIS, WeaponEffectType.VENOM_BITE, critBonus = 0.10f, bonusDamagePercent = 26, summary = "+26% Racun • +10% Crit"),
        "sword_19" to WeaponEffectDef(WeaponQuality.LEGENDARIS, WeaponEffectType.WIND_SWIFT, critBonus = 0.18f, bonusDamagePercent = 22, summary = "+22% DMG • +18% Crit"),
        "sword_20" to WeaponEffectDef(WeaponQuality.LEGENDARIS, WeaponEffectType.FIRE_BURN, critBonus = 0.12f, bonusDamagePercent = 28, summary = "+28% Api • +12% Crit"),
        "sword_21" to WeaponEffectDef(WeaponQuality.LEGENDARIS, WeaponEffectType.AETHER_SLAYER, bonusDamagePercent = 24, bossBonusPercent = 30, summary = "+24% DMG • +30% Bos"),
        "sword_22" to WeaponEffectDef(WeaponQuality.LEGENDARIS, WeaponEffectType.FIRE_BURN, critBonus = 0.14f, bonusDamagePercent = 32, summary = "+32% Api • +14% Crit"),
        "sword_23" to WeaponEffectDef(WeaponQuality.LEGENDARIS, WeaponEffectType.AETHER_SLAYER, bonusDamagePercent = 28, bossBonusPercent = 35, summary = "+28% DMG • +35% Bos"),
        "sword_24" to WeaponEffectDef(WeaponQuality.LEGENDARIS, WeaponEffectType.LIGHTNING_STRIKE, critBonus = 0.18f, bonusDamagePercent = 32, summary = "+32% Petir • +18% Crit"),
        "sword_25" to WeaponEffectDef(WeaponQuality.MITOLOGI, WeaponEffectType.LIGHTNING_STRIKE, critBonus = 0.20f, bonusDamagePercent = 38, summary = "+38% Petir • +20% Crit"),
        "sword_26" to WeaponEffectDef(WeaponQuality.MITOLOGI, WeaponEffectType.FIRE_BURN, critBonus = 0.20f, bonusDamagePercent = 40, summary = "+40% Surya • +20% Crit"),
        "sword_27" to WeaponEffectDef(WeaponQuality.MITOLOGI, WeaponEffectType.AETHER_SLAYER, bonusDamagePercent = 40, bossBonusPercent = 45, summary = "+40% DMG • +45% Bos"),
        "sword_28" to WeaponEffectDef(WeaponQuality.MITOLOGI, WeaponEffectType.FIRE_BURN, critBonus = 0.24f, bonusDamagePercent = 45, summary = "+45% Api • +24% Crit"),
        "sword_29" to WeaponEffectDef(WeaponQuality.MITOLOGI, WeaponEffectType.AETHER_SLAYER, bonusDamagePercent = 48, bossBonusPercent = 55, summary = "+48% DMG • +55% Bos"),
        "sword_30" to WeaponEffectDef(WeaponQuality.MITOLOGI, WeaponEffectType.AETHER_SLAYER, critBonus = 0.30f, bonusDamagePercent = 55, bossBonusPercent = 65, summary = "+55% DMG • +30% Crit • +65% Bos"),
        ChristmasEvent.REWARD_SWORD_ID to WeaponEffectDef(WeaponQuality.EPIK, WeaponEffectType.FROST_CHILL, critBonus = 0.12f, bonusDamagePercent = 20, bossBonusPercent = 15, summary = "+20% Es Natal • +12% Crit • +15% Bos")
    )

    val weaponEffectById: Map<String, WeaponEffectDef> =
        swordEffectById + swordEffectById.entries.associate { (k, v) -> k.replace("sword_", "staff_") to v }

    val foodBuffById: Map<String, FoodBuffDef> = mapOf(
        "pumpkin_soup" to FoodBuffDef("+15% ATK", atkBonusPercent = 15, durationSec = 180),
        "chili_skewer" to FoodBuffDef("+22% ATK", atkBonusPercent = 22, durationSec = 180),
        "watermelon_juice" to FoodBuffDef("+22% Speed", speedBonusPercent = 22, durationSec = 180),
        "salad_bowl" to FoodBuffDef("+20% Speed", speedBonusPercent = 20, durationSec = 150),
        "strawberry_cake" to FoodBuffDef("+18% ATK • +15% Speed", atkBonusPercent = 18, speedBonusPercent = 15, durationSec = 180),
        "mushroom_stew" to FoodBuffDef("+25% DEF", defBonusPercent = 25, durationSec = 180),
        "tropical_smoothie" to FoodBuffDef("+20% ATK • +20% Speed", atkBonusPercent = 20, speedBonusPercent = 20, durationSec = 210),
        "grape_wine" to FoodBuffDef("+25% ATK • +20% DEF", atkBonusPercent = 25, defBonusPercent = 20, durationSec = 210),
        "starfruit_elixir" to FoodBuffDef("+35% ATK • +25% Spd • +30% DEF", atkBonusPercent = 35, speedBonusPercent = 25, defBonusPercent = 30, durationSec = 300),
        "cheese" to FoodBuffDef("+18% DEF", defBonusPercent = 18, durationSec = 180),
        "rabbit_charm" to FoodBuffDef("+25% Speed", speedBonusPercent = 25, durationSec = 210),
        "armor_wool" to FoodBuffDef("Zirah Wol: +20% DEF", defBonusPercent = 20, durationSec = 240),
        "armor_shadow" to FoodBuffDef("Zirah Kelam: +30% DEF • +15% Spd", defBonusPercent = 30, speedBonusPercent = 15, durationSec = 300),
        "armor_aether" to FoodBuffDef("Zirah Aether: +40% DEF • +20% ATK", defBonusPercent = 40, atkBonusPercent = 20, durationSec = 360)
    )

    val quests: List<QuestDef> = listOf(
        // === MISI HARIAN (15 Misi — Reset Setiap Hari) ===
        QuestDef("qd_chop_1", "Sumpah Penebang Fajar", "Tebang 5 pohon (Pinus, Ek, Apel, dll.) di hutan & pinggiran desa.", "d_trees_chopped", 5, 105, 55, 45, "wood_oak" to 5, QuestPeriod.DAILY),
        QuestDef("qd_chop_rare_1", "Pemburu Kayu Bioma", "Tebang 4 pohon bioma langka (Sakura, Maple, Salju, Es, Palem, Jamur, Bara).", "d_rare_trees_chopped", 4, 195, 110, 95, "wood_sakura" to 3, QuestPeriod.DAILY),
        QuestDef("qd_mine_1", "Gema Beliung Pertama", "Tambang 5 batu atau urat mineral hari ini.", "d_ores_mined", 5, 115, 60, 50, "wood" to 8, QuestPeriod.DAILY),
        QuestDef("qd_hunt_1", "Jejak Darah Rimba", "Kalahkan 5 monster pengganggu di perbatasan.", "d_monsters_slain", 5, 180, 100, 90, "health_potion" to 3, QuestPeriod.DAILY),
        QuestDef("qd_farm_1", "Tunas Harapan Lembah", "Panen 3 hasil pertanian di Lahan Barat.", "d_crops_harvested", 3, 125, 65, 55, "carrot_seed" to 3, QuestPeriod.DAILY),
        QuestDef("qd_animal_1", "Kasih Penggembala Padang", "Kumpulkan 3 hasil ternak di Padang Peternakan.", "d_animals_collected", 3, 130, 70, 60, "bread" to 3, QuestPeriod.DAILY),
        QuestDef("qd_fish_1", "Kail Sunyi Danau Kristal", "Tangkap 3 ikan segar dari Dermaga Danau.", "d_fish_caught", 3, 150, 80, 70, "pumpkin_seed" to 2, QuestPeriod.DAILY),
        QuestDef("qd_cook_1", "Aroma Dapur & Olah Kayu", "Selesaikan memasak atau mengolah 2 resep di Dapur Kerajaan.", "d_dishes_cooked", 2, 175, 95, 80, "wood_maple" to 3, QuestPeriod.DAILY),
        QuestDef("qd_social_1", "Sapaan Hangat Alun-Alun", "Berbincang atau beri hadiah ke warga desa 3 kali.", "d_npc_chats", 3, 105, 55, 50, "bread" to 2, QuestPeriod.DAILY),
        QuestDef("qd_trade_1", "Langkah Pedagang Fajar", "Lakukan 1 transaksi di Pasar Trade Pemain.", "d_trades_done", 1, 190, 105, 100, "gold_ore" to 2, QuestPeriod.DAILY),
        QuestDef("qd_hunt_2", "Tebasan Penjaga Perbatasan", "Tumbangkan 12 monster buas dalam sehari.", "d_monsters_slain", 12, 340, 190, 160, "health_potion" to 5, QuestPeriod.DAILY),
        QuestDef("qd_chop_2", "Penjaga 12 Rimba Lembah", "Tebang 12 pohon di seluruh bioma Lembah Agung.", "d_trees_chopped", 12, 240, 130, 115, "wood_snow" to 4, QuestPeriod.DAILY),
        QuestDef("qd_mine_2", "Pemecah Batu Tebing", "Tambang 12 mineral berharga hari ini.", "d_ores_mined", 12, 250, 140, 125, "iron_ore" to 5, QuestPeriod.DAILY),
        QuestDef("qd_farm_2", "Panen Emas Tengah Hari", "Panen 8 tanaman segar dari ladangmu.", "d_crops_harvested", 8, 240, 135, 115, "strawberry_seed" to 3, QuestPeriod.DAILY),
        QuestDef("qd_fish_2", "Pemburu Kilat Danau", "Tangkap 6 ekor ikan dari Danau Lembah.", "d_fish_caught", 6, 260, 145, 130, "hero_elixir" to 1, QuestPeriod.DAILY),

        // === MISI MINGGUAN (15 Misi — Reset Setiap Pekan / Pencapaian Besar) ===
        QuestDef("qw_chop_1", "Legenda Penebang Rimba", "Tebang total 40 pohon dari berbagai bioma sepanjang pekan ini.", "w_trees_chopped", 40, 650, 360, 300, "hardwood" to 12, QuestPeriod.WEEKLY),
        QuestDef("qw_chop_rare_1", "Kolektor Kayu Langka", "Tebang 18 pohon bioma langka (Sakura, Es, Jamur Raksasa, Bara Vulkanik).", "w_rare_trees_chopped", 18, 920, 520, 440, "wood_ember" to 6, QuestPeriod.WEEKLY),
        QuestDef("qw_mine_1", "Penguasa Tambang Aether", "Tambang total 40 batu & bijih pekan ini.", "w_ores_mined", 40, 740, 410, 340, "crystal" to 5, QuestPeriod.WEEKLY),
        QuestDef("qw_hunt_1", "Pembantai Pasukan Kegelapan", "Kalahkan 35 monster di seluruh zona buruan.", "w_monsters_slain", 35, 880, 520, 420, "hero_elixir" to 3, QuestPeriod.WEEKLY),
        QuestDef("qw_raid_1", "Sumpah Penakluk Bos Raid", "Ikut kalahkan & klaim 1 Bos Raid Kawah Naga.", "w_bosses_raided", 1, 950, 600, 550, "crystal" to 6, QuestPeriod.WEEKLY),
        QuestDef("qw_raid_2", "Maharaja Kawah Naga", "Kalahkan 3 Bos Raid legendaris pekan ini!", "w_bosses_raided", 3, 2200, 1400, 1100, "boss_relic" to 2, QuestPeriod.WEEKLY),
        QuestDef("qw_farm_1", "Tuan Tanah Panen Raya", "Panen 25 hasil pertanian pekan ini.", "w_crops_harvested", 25, 680, 380, 310, "starfruit_seed" to 2, QuestPeriod.WEEKLY),
        QuestDef("qw_animal_1", "Juragan Padang Ternak", "Kumpulkan 18 hasil ternak pekan ini.", "w_animals_collected", 18, 640, 350, 290, "royal_feast" to 2, QuestPeriod.WEEKLY),
        QuestDef("qw_fish_1", "Master Nelayan Nusantara", "Tangkap 20 ekor ikan pekan ini.", "w_fish_caught", 20, 720, 400, 330, "aether_carp" to 2, QuestPeriod.WEEKLY),
        QuestDef("qw_cook_1", "Koki & Perajin Agung", "Selesaikan 10 resep masakan atau olahan kayu/loot di Dapur.", "w_dishes_cooked", 10, 820, 460, 380, "wood_ice" to 6, QuestPeriod.WEEKLY),
        QuestDef("qw_trade_1", "Saudagar Lintas Kerajaan", "Selesaikan 5 transaksi di Pasar Trade Pemain.", "w_trades_done", 5, 820, 460, 380, "gold_ore" to 8, QuestPeriod.WEEKLY),
        QuestDef("qw_social_1", "Sahabat Sejati Lembah", "Sapa atau beri hadiah warga desa 15 kali.", "w_npc_chats", 15, 540, 300, 260, "strawberry_cake" to 2, QuestPeriod.WEEKLY),
        QuestDef("qw_house_2", "Arsitek Pondok & Vila", "Tingkatkan rumahmu minimal ke Level 2.", "house_level", 2, 320, 180, 200, "iron_ore" to 6, QuestPeriod.WEEKLY),
        QuestDef("qw_house_4", "Benteng Kemegahan Adipati", "Bangun rumah megah hingga Level 4.", "house_level", 4, 850, 480, 560, "crystal" to 5, QuestPeriod.WEEKLY),
        QuestDef("qw_house_6", "Takhta Istana Agung", "Selesaikan pembangunan Istana Agung Level 6!", "house_level", 6, 2000, 1200, 1500, "starfruit_elixir" to 2, QuestPeriod.WEEKLY)
    )

    val npcs: List<NpcDef> = listOf(
        NpcDef("elder_arya", "Tetua Arya", "Tetua Desa", 4210f, 3320f, 0xFF7B57B8, "Selamat datang di Lembah Agung! Alun-alun kini makin luas dengan Bengkel Senjata, Kios Benih, dan Kios Ramuan!", "pumpkin", "Tap Minimap untuk membuka Peta Besar, pasang penanda arah, atau teleport cepat!"),
        NpcDef("smith_raka", "Raka", "Pandai Besi", 4415f, 3045f, 0xFFD96B43, "Cek Bengkel Senjata di sebelahku! Kumpulkan bahan buruan & kayu bioma untuk menempa 29 Pedang Legendaris!", "iron_ore", "Pilih pedang di Tas agar langsung muncul di tangan karaktermu dan menambah serangan!"),
        NpcDef("merchant_sari", "Sari", "Pedagang Pasar", 4545f, 3050f, 0xFF3CCB7F, "32 jenis benih sayur & buah segar tersedia unlimited di Kios Benih sebelahku!", "wool", "Pilih benih di Tas agar karaktermu langsung membawanya dan tinggal tekan A di ladang!"),
        NpcDef("angler_laras", "Laras", "Master Nelayan", 4765f, 3245f, 0xFF3BB8D8, "Danau sedang tenang hari ini. Cobalah memancing di ujung dermaga kayu!", "bread", "Saat ikan menyambar, TAHAN & LEPAS tombol TARIK agar garis tetap di zona hijau sampai penuh!"),
        NpcDef("commander_bima", "Komandan Bima", "Kapten Perbatasan", 5330f, 3165f, 0xFFD84339, "Di timur terbentang Rimba Goblin, di selatan ada Reruntuhan Golem, di barat dan utara membentang lembah baru yang luas!", "golem_core", "Bentuk Party bersama pemain lain agar serangan & hadiah berburu meningkat hingga +45%!")
    )

    fun toolUpgradeCost(currentLevel: Int): Pair<Int, Map<String, Int>>? {
        return when (currentLevel) {
            1 -> 90 to mapOf("wood" to 8, "stone" to 6)
            2 -> 210 to mapOf("wood" to 12, "iron_ore" to 6)
            3 -> 450 to mapOf("hardwood" to 8, "iron_ore" to 10, "gold_ore" to 4)
            4 -> 900 to mapOf("hardwood" to 14, "gold_ore" to 10, "crystal" to 4)
            else -> null
        }
    }

    fun sovereignTitle(powerScore: Long): String = when {
        powerScore >= 7500 -> "Maharaja Lembah Agung"
        powerScore >= 4500 -> "Penguasa Agung"
        powerScore >= 2400 -> "Adipati Utama"
        powerScore >= 1200 -> "Tuan Tanah"
        powerScore >= 500 -> "Pembangun Andal"
        else -> "Perintis Lembah"
    }

    // Steeper RPG XP curve so leveling up feels meaningful & rewarding!
    fun xpForNextLevel(level: Long): Long = 180L + (level * 120L) + (level * level * 45L)
}
