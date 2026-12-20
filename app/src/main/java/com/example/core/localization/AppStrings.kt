package com.example.core.localization

import com.example.core.model.*

data class GameStrings(
    val appTitle: String,
    val appSubtitle: String,
    val play: String,
    val continueAdventure: String,
    val customize: String,
    val worlds: String,
    val achievements: String,
    val save: String,
    val back: String,
    val paused: String,
    val resume: String,
    val restart: String,
    val mainMenu: String,
    val home: String,
    val jump: String,
    val run: String,
    val boost: String,
    val sail: String,
    val interact: String,
    val moveHint: String,
    val missionCollectStars: String,
    val missionActivateShrine: String,
    val missionBoardSpaceship: String,
    val spaceshipArriving: String,
    val levelComplete: String,
    val newLevelBadge: String,
    val starsLabel: String,
    val nextWorld: String,
    val replayLevel: String,
    val savedLocally: String,
    val resetLook: String,
    val comingSoon: String,
    val playableNow: String,
    val locked: String,
    val completed: String,
    val boatModeTag: String,
    val landModeTag: String,
    val playWorld: String,
    val unlockedCount: String,
    val totalStars: String,
    val worldsCleared: String,
    val jumpsDone: String,
    val haptics: String,
    val tabHair: String,
    val tabEyes: String,
    val tabFace: String,
    val tabOutfit: String,
    val tabGear: String,
    val hairColorLabel: String,
    val hairStyleLabel: String,
    val eyeColorLabel: String,
    val eyeShapeLabel: String,
    val noseStyleLabel: String,
    val mouthStyleLabel: String,
    val outfitColorLabel: String,
    val outfitStyleLabel: String,
    val shoeColorLabel: String,
    val accessoryLabel: String,
    val livePreviewTitle: String,
    val liaCompanionNote: String,
    val worldName: (WorldId) -> String,
    val worldDesc: (WorldId) -> String,
    val achievementTitle: (String) -> String,
    val achievementDesc: (String) -> String,
    val hairColorName: (HairColorOption) -> String,
    val hairStyleName: (HairStyleOption) -> String,
    val eyeColorName: (EyeColorOption) -> String,
    val eyeShapeName: (EyeShapeOption) -> String,
    val noseStyleName: (NoseStyleOption) -> String,
    val mouthStyleName: (MouthStyleOption) -> String,
    val outfitColorName: (OutfitColorOption) -> String,
    val outfitStyleName: (OutfitStyleOption) -> String,
    val shoeColorName: (ShoeColorOption) -> String,
    val accessoryName: (AccessoryOption) -> String,
    val formatMissionProgress: (Int, Int) -> String,
    val toggleLangLabel: String
)

fun stringsFor(language: AppLanguage): GameStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.PERSIAN -> PersianStrings
}

private val EnglishStrings = GameStrings(
    appTitle = "Magic Adventure",
    appSubtitle = "Lia's Magical World",
    play = "Play",
    continueAdventure = "Continue",
    customize = "Style Lia",
    worlds = "Worlds",
    achievements = "Achievements",
    save = "Save",
    back = "Back",
    paused = "Paused",
    resume = "Resume",
    restart = "Restart",
    mainMenu = "Main Menu",
    home = "Home",
    jump = "Jump",
    run = "Run",
    boost = "Boost",
    sail = "Sail",
    interact = "Portal",
    moveHint = "Drag joystick to move • Collect stars to open the Star Portal!",
    missionCollectStars = "Collect magic stars",
    missionActivateShrine = "Enter the Star Portal!",
    missionBoardSpaceship = "Board the spaceship!",
    spaceshipArriving = "Spaceship arriving!",
    levelComplete = "Level Complete!",
    newLevelBadge = "New Level!",
    starsLabel = "Stars",
    nextWorld = "Next Level",
    replayLevel = "Replay",
    savedLocally = "Saved!",
    resetLook = "Default",
    comingSoon = "Coming Soon",
    playableNow = "Playable",
    locked = "Locked",
    completed = "Cleared",
    boatModeTag = "Boat Mission",
    landModeTag = "Adventure",
    playWorld = "Play Now",
    unlockedCount = "Unlocked",
    totalStars = "Total Stars",
    worldsCleared = "Levels Cleared",
    jumpsDone = "Total Jumps",
    haptics = "Vibration",
    tabHair = "Hair",
    tabEyes = "Eyes",
    tabFace = "Face",
    tabOutfit = "Outfit",
    tabGear = "Gear",
    hairColorLabel = "Hair Color",
    hairStyleLabel = "Hair Style",
    eyeColorLabel = "Eye Color",
    eyeShapeLabel = "Eye Style",
    noseStyleLabel = "Nose Style",
    mouthStyleLabel = "Mouth Style",
    outfitColorLabel = "Outfit Color",
    outfitStyleLabel = "Outfit Style",
    shoeColorLabel = "Sneaker Color",
    accessoryLabel = "Magic Gear",
    livePreviewTitle = "Live Preview",
    liaCompanionNote = "Lia, Pip & Milo",
    worldName = {
        when (it) {
            WorldId.ENCHANTED_FOREST -> "Castle Garden"
            WorldId.STARLIGHT_LAKE -> "Waterfall Lake"
            WorldId.CANDY_LAND -> "Candy Land"
            WorldId.CLOUD_CITADEL -> "Cloud Citadel"
            WorldId.CRYSTAL_MOON -> "Crystal Moon"
        }
    },
    worldDesc = {
        when (it) {
            WorldId.ENCHANTED_FOREST -> "Sunny waterfalls, garden path, and the purple castle star gate."
            WorldId.STARLIGHT_LAKE -> "Sail your pink star boat with Milo across lotus waters!"
            WorldId.CANDY_LAND -> "Frosted candy castle, lollipops, and peppermint bridges!"
            WorldId.CLOUD_CITADEL -> "Future sky kingdom floating above the clouds."
            WorldId.CRYSTAL_MOON -> "Future finale among glowing crystal moons."
        }
    },
    achievementTitle = {
        when (it) {
            "first_star" -> "First Spark"
            "forest_hero" -> "Castle Explorer"
            "lake_captain" -> "Star Sailor"
            "candy_star" -> "Candy Champion"
            "fashion_star" -> "Style Star"
            "sky_jumper" -> "Cloud Hopper"
            else -> it
        }
    },
    achievementDesc = {
        when (it) {
            "first_star" -> "Collect your first golden star."
            "forest_hero" -> "Clear Castle Garden and launch the spaceship."
            "lake_captain" -> "Complete the Waterfall Lake boat adventure."
            "candy_star" -> "Clear the sweet Candy Land castle level."
            "fashion_star" -> "Customize Lia's style and save it."
            "sky_jumper" -> "Jump 10 times during exploration."
            else -> ""
        }
    },
    hairColorName = {
        when (it) {
            HairColorOption.CHESTNUT -> "Brown"
            HairColorOption.BERRY_PINK -> "Pink"
            HairColorOption.FAIRY_LAVENDER -> "Purple"
            HairColorOption.SKY_SAPPHIRE -> "Blue"
            HairColorOption.SUNLIT_BLONDE -> "Gold"
            HairColorOption.MINT_AURORA -> "Mint"
        }
    },
    hairStyleName = {
        when (it) {
            HairStyleOption.EXPLORER_BRAIDS -> "Original"
            HairStyleOption.STAR_PONYTAIL -> "Ribbon"
            HairStyleOption.FAIRY_WAVES -> "Sparkle"
            HairStyleOption.CROWN_BUN -> "Halo Bow"
        }
    },
    eyeColorName = {
        when (it) {
            EyeColorOption.WARM_BROWN -> "Brown"
            EyeColorOption.SKY_SAPPHIRE -> "Blue"
            EyeColorOption.EMERALD -> "Green"
            EyeColorOption.AMETHYST -> "Purple"
            EyeColorOption.AMBER_GOLD -> "Amber"
        }
    },
    eyeShapeName = {
        when (it) {
            EyeShapeOption.SPARKLE -> "Warm"
            EyeShapeOption.STARLIGHT -> "Starry"
            EyeShapeOption.GENTLE -> "Gentle"
            EyeShapeOption.BRIGHT -> "Bright"
        }
    },
    noseStyleName = {
        when (it) {
            NoseStyleOption.BUTTON -> "Cute"
            NoseStyleOption.FRECKLED -> "Freckles"
            NoseStyleOption.CLASSIC -> "Soft"
        }
    },
    mouthStyleName = {
        when (it) {
            MouthStyleOption.BRIGHT_SMILE -> "Smile"
            MouthStyleOption.WONDER -> "Sparkle"
            MouthStyleOption.GENTLE_GRIN -> "Sweet"
        }
    },
    outfitColorName = {
        when (it) {
            OutfitColorOption.CANDY_PINK -> "Pink"
            OutfitColorOption.ROYAL_PURPLE -> "Purple"
            OutfitColorOption.SKY_BLUE -> "Blue"
            OutfitColorOption.SUNNY_GOLD -> "Gold"
            OutfitColorOption.MINT_MAGIC -> "Mint"
            OutfitColorOption.CORAL_GLOW -> "Coral"
        }
    },
    outfitStyleName = {
        when (it) {
            OutfitStyleOption.EXPLORER_TUNIC -> "Hoodie"
            OutfitStyleOption.STAR_CAPE -> "Star Cape"
            OutfitStyleOption.FAIRY_SASH -> "Fairy Sash"
        }
    },
    shoeColorName = {
        when (it) {
            ShoeColorOption.STAR_PINK -> "Pink"
            ShoeColorOption.ROYAL_PURPLE -> "Purple"
            ShoeColorOption.SKY_BLUE -> "Blue"
            ShoeColorOption.STAR_GOLD -> "Gold"
            ShoeColorOption.MINT_FRESH -> "Mint"
        }
    },
    accessoryName = {
        when (it) {
            AccessoryOption.NONE -> "None"
            AccessoryOption.STAR_TIARA -> "Tiara"
            AccessoryOption.FAIRY_WINGS -> "Wings"
            AccessoryOption.HALO_SPARK -> "Halo"
            AccessoryOption.FOREST_FLOWER -> "Blossom"
            AccessoryOption.MAGIC_AURA -> "Aura"
        }
    },
    formatMissionProgress = { current, target -> "$current / $target" },
    toggleLangLabel = "فارسی"
)

private val PersianStrings = GameStrings(
    appTitle = "ماجراجویی جادویی",
    appSubtitle = "دنیای جادویی لیا",
    play = "شروع بازی",
    continueAdventure = "ادامه",
    customize = "استایل لیا",
    worlds = "دنیاها",
    achievements = "دستاوردها",
    save = "ذخیره",
    back = "بازگشت",
    paused = "توقف بازی",
    resume = "ادامه",
    restart = "شروع دوباره",
    mainMenu = "منوی اصلی",
    home = "خانه",
    jump = "پرش",
    run = "دویدن",
    boost = "سرعت",
    sail = "قایق",
    interact = "دروازه",
    moveHint = "جوی‌استیک را بکشید • ستاره‌ها را جمع کنید تا دروازه باز شود!",
    missionCollectStars = "جمع‌آوری ستاره‌های جادویی",
    missionActivateShrine = "وارد دروازه ستاره شوید!",
    missionBoardSpaceship = "سوار سفینه فضایی شوید!",
    spaceshipArriving = "سفینه در حال فرود است!",
    levelComplete = "مرحله کامل شد!",
    newLevelBadge = "مرحله جدید!",
    starsLabel = "ستاره‌ها",
    nextWorld = "مرحله بعدی",
    replayLevel = "تکرار",
    savedLocally = "ذخیره شد!",
    resetLook = "پیش‌فرض",
    comingSoon = "به زودی",
    playableNow = "قابل بازی",
    locked = "قفل",
    completed = "کامل شد",
    boatModeTag = "ماموریت قایق",
    landModeTag = "ماجراجویی",
    playWorld = "شروع مرحله",
    unlockedCount = "باز شده",
    totalStars = "کل ستاره‌ها",
    worldsCleared = "مراحل کامل‌شده",
    jumpsDone = "تعداد پرش‌ها",
    haptics = "لرزش لمسی",
    tabHair = "مو",
    tabEyes = "چشم",
    tabFace = "چهره",
    tabOutfit = "لباس",
    tabGear = "لوازم",
    hairColorLabel = "رنگ مو",
    hairStyleLabel = "مدل مو",
    eyeColorLabel = "رنگ چشم",
    eyeShapeLabel = "حالت چشم",
    noseStyleLabel = "مدل بینی",
    mouthStyleLabel = "حالت لبخند",
    outfitColorLabel = "رنگ لباس",
    outfitStyleLabel = "مدل لباس",
    shoeColorLabel = "رنگ کفش",
    accessoryLabel = "اکسسوری جادویی",
    livePreviewTitle = "پیش‌نمایش زنده",
    liaCompanionNote = "لیا، پیپ و میلو",
    worldName = {
        when (it) {
            WorldId.ENCHANTED_FOREST -> "باغ قلعه"
            WorldId.STARLIGHT_LAKE -> "دریاچه آبشار"
            WorldId.CANDY_LAND -> "سرزمین آب‌نبات"
            WorldId.CLOUD_CITADEL -> "دژ ابرها"
            WorldId.CRYSTAL_MOON -> "ماه کریستالی"
        }
    },
    worldDesc = {
        when (it) {
            WorldId.ENCHANTED_FOREST -> "آبشار آفتابی، مسیر سنگ‌فرش و قلعه بنفش با دروازه ستاره."
            WorldId.STARLIGHT_LAKE -> "با قایق صورتی و میلو روی آب‌های آبی و نیلوفرها برانید!"
            WorldId.CANDY_LAND -> "قلعه آب‌نباتی، آب‌نبات چوبی و پل‌های رنگین‌کمانی!"
            WorldId.CLOUD_CITADEL -> "دنیای آینده در فراسوی ابرها."
            WorldId.CRYSTAL_MOON -> "فصل پایانی آینده در میان ماه‌های کریستالی."
        }
    },
    achievementTitle = {
        when (it) {
            "first_star" -> "اولین جرقه"
            "forest_hero" -> "کاشف قلعه"
            "lake_captain" -> "ملوان ستاره"
            "candy_star" -> "قهرمان آب‌نباتی"
            "fashion_star" -> "ستاره استایل"
            "sky_jumper" -> "پرنده ابرها"
            else -> it
        }
    },
    achievementDesc = {
        when (it) {
            "first_star" -> "اولین ستاره طلایی را جمع کنید."
            "forest_hero" -> "باغ قلعه را کامل کنید و سوار سفینه شوید."
            "lake_captain" -> "ماجراجویی قایقی دریاچه آبشار را کامل کنید."
            "candy_star" -> "مرحله شیرین سرزمین آب‌نبات را کامل کنید."
            "fashion_star" -> "استایل لیا را شخصی‌سازی و ذخیره کنید."
            "sky_jumper" -> "۱۰ بار در طول بازی بپرید."
            else -> ""
        }
    },
    hairColorName = {
        when (it) {
            HairColorOption.CHESTNUT -> "قهوه‌ای"
            HairColorOption.BERRY_PINK -> "صورتی"
            HairColorOption.FAIRY_LAVENDER -> "بنفش"
            HairColorOption.SKY_SAPPHIRE -> "آبی"
            HairColorOption.SUNLIT_BLONDE -> "طلایی"
            HairColorOption.MINT_AURORA -> "نعنایی"
        }
    },
    hairStyleName = {
        when (it) {
            HairStyleOption.EXPLORER_BRAIDS -> "اصلی"
            HairStyleOption.STAR_PONYTAIL -> "روبان"
            HairStyleOption.FAIRY_WAVES -> "درخشان"
            HairStyleOption.CROWN_BUN -> "تاج‌مو"
        }
    },
    eyeColorName = {
        when (it) {
            EyeColorOption.WARM_BROWN -> "قهوه‌ای"
            EyeColorOption.SKY_SAPPHIRE -> "آبی"
            EyeColorOption.EMERALD -> "سبز"
            EyeColorOption.AMETHYST -> "بنفش"
            EyeColorOption.AMBER_GOLD -> "کهربایی"
        }
    },
    eyeShapeName = {
        when (it) {
            EyeShapeOption.SPARKLE -> "گرم"
            EyeShapeOption.STARLIGHT -> "ستاره‌ای"
            EyeShapeOption.GENTLE -> "مهربان"
            EyeShapeOption.BRIGHT -> "شاداب"
        }
    },
    noseStyleName = {
        when (it) {
            NoseStyleOption.BUTTON -> "ظریف"
            NoseStyleOption.FRECKLED -> "کک‌مکی"
            NoseStyleOption.CLASSIC -> "ملایم"
        }
    },
    mouthStyleName = {
        when (it) {
            MouthStyleOption.BRIGHT_SMILE -> "لبخند"
            MouthStyleOption.WONDER -> "درخشان"
            MouthStyleOption.GENTLE_GRIN -> "شیرین"
        }
    },
    outfitColorName = {
        when (it) {
            OutfitColorOption.CANDY_PINK -> "صورتی"
            OutfitColorOption.ROYAL_PURPLE -> "بنفش"
            OutfitColorOption.SKY_BLUE -> "آبی"
            OutfitColorOption.SUNNY_GOLD -> "طلایی"
            OutfitColorOption.MINT_MAGIC -> "نعنایی"
            OutfitColorOption.CORAL_GLOW -> "مرجانی"
        }
    },
    outfitStyleName = {
        when (it) {
            OutfitStyleOption.EXPLORER_TUNIC -> "هودی"
            OutfitStyleOption.STAR_CAPE -> "شنل ستاره"
            OutfitStyleOption.FAIRY_SASH -> "شال پری"
        }
    },
    shoeColorName = {
        when (it) {
            ShoeColorOption.STAR_PINK -> "صورتی"
            ShoeColorOption.ROYAL_PURPLE -> "بنفش"
            ShoeColorOption.SKY_BLUE -> "آبی"
            ShoeColorOption.STAR_GOLD -> "طلایی"
            ShoeColorOption.MINT_FRESH -> "نعنایی"
        }
    },
    accessoryName = {
        when (it) {
            AccessoryOption.NONE -> "هیچ‌کدام"
            AccessoryOption.STAR_TIARA -> "تاج ستاره"
            AccessoryOption.FAIRY_WINGS -> "بال پری"
            AccessoryOption.HALO_SPARK -> "هاله نور"
            AccessoryOption.FOREST_FLOWER -> "گل بهاری"
            AccessoryOption.MAGIC_AURA -> "انرژی جادو"
        }
    },
    formatMissionProgress = { current, target -> "$current از $target" },
    toggleLangLabel = "EN"
)
