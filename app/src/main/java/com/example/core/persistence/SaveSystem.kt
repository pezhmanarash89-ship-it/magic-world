package com.example.core.persistence

import android.content.Context
import com.example.core.model.*
import org.json.JSONArray
import org.json.JSONObject

class SaveSystem(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): SavedProgress {
        val raw = prefs.getString(KEY_PROGRESS_JSON, null) ?: return SavedProgress()
        return runCatching {
            val json = JSONObject(raw)
            val customJson = json.optJSONObject("customization") ?: JSONObject()
            val customization = CharacterCustomization(
                hairColor = enumById(HairColorOption.entries, customJson.optString("hairColor"), HairColorOption.CHESTNUT) { it.id },
                hairStyle = enumById(HairStyleOption.entries, customJson.optString("hairStyle"), HairStyleOption.EXPLORER_BRAIDS) { it.id },
                eyeColor = enumById(EyeColorOption.entries, customJson.optString("eyeColor"), EyeColorOption.WARM_BROWN) { it.id },
                eyeShape = enumById(EyeShapeOption.entries, customJson.optString("eyeShape"), EyeShapeOption.SPARKLE) { it.id },
                noseStyle = enumById(NoseStyleOption.entries, customJson.optString("noseStyle"), NoseStyleOption.BUTTON) { it.id },
                mouthStyle = enumById(MouthStyleOption.entries, customJson.optString("mouthStyle"), MouthStyleOption.BRIGHT_SMILE) { it.id },
                outfitColor = enumById(OutfitColorOption.entries, customJson.optString("outfitColor"), OutfitColorOption.CANDY_PINK) { it.id },
                outfitStyle = enumById(OutfitStyleOption.entries, customJson.optString("outfitStyle"), OutfitStyleOption.EXPLORER_TUNIC) { it.id },
                shoeColor = enumById(ShoeColorOption.entries, customJson.optString("shoeColor"), ShoeColorOption.STAR_PINK) { it.id },
                accessory = enumById(AccessoryOption.entries, customJson.optString("accessory"), AccessoryOption.NONE) { it.id }
            )

            val completedWorlds = buildSet {
                val arr = json.optJSONArray("completedWorlds") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    WorldId.entries.firstOrNull { it.name == arr.optString(i) }?.let(::add)
                }
            }

            val achievements = buildSet {
                val arr = json.optJSONArray("unlockedAchievements") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }

            val langCode = json.optString("language", AppLanguage.ENGLISH.code)
            val language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.ENGLISH

            SavedProgress(
                language = language,
                customization = customization,
                unlockedWorldIndex = json.optInt("unlockedWorldIndex", 0),
                totalStarsCollected = json.optInt("totalStarsCollected", 0),
                bestForestStars = json.optInt("bestForestStars", 0),
                bestLakeStars = json.optInt("bestLakeStars", 0),
                bestCandyStars = json.optInt("bestCandyStars", 0),
                completedWorlds = completedWorlds,
                unlockedAchievements = achievements,
                soundEnabled = json.optBoolean("soundEnabled", true),
                hapticsEnabled = json.optBoolean("hapticsEnabled", true),
                levelsCompletedCount = json.optInt("levelsCompletedCount", 0),
                totalJumps = json.optInt("totalJumps", 0),
                customizedOnce = json.optBoolean("customizedOnce", false)
            )
        }.getOrElse { SavedProgress() }
    }

    fun save(progress: SavedProgress) {
        val json = JSONObject().apply {
            put("language", progress.language.code)
            put("unlockedWorldIndex", progress.unlockedWorldIndex)
            put("totalStarsCollected", progress.totalStarsCollected)
            put("bestForestStars", progress.bestForestStars)
            put("bestLakeStars", progress.bestLakeStars)
            put("bestCandyStars", progress.bestCandyStars)
            put("soundEnabled", progress.soundEnabled)
            put("hapticsEnabled", progress.hapticsEnabled)
            put("levelsCompletedCount", progress.levelsCompletedCount)
            put("totalJumps", progress.totalJumps)
            put("customizedOnce", progress.customizedOnce)
            put("customization", JSONObject().apply {
                val c = progress.customization
                put("hairColor", c.hairColor.id)
                put("hairStyle", c.hairStyle.id)
                put("eyeColor", c.eyeColor.id)
                put("eyeShape", c.eyeShape.id)
                put("noseStyle", c.noseStyle.id)
                put("mouthStyle", c.mouthStyle.id)
                put("outfitColor", c.outfitColor.id)
                put("outfitStyle", c.outfitStyle.id)
                put("shoeColor", c.shoeColor.id)
                put("accessory", c.accessory.id)
            })
            put("completedWorlds", JSONArray(progress.completedWorlds.map { it.name }))
            put("unlockedAchievements", JSONArray(progress.unlockedAchievements.toList()))
        }
        prefs.edit().putString(KEY_PROGRESS_JSON, json.toString()).apply()
    }

    private fun <T> enumById(values: List<T>, id: String, fallback: T, selector: (T) -> String): T {
        return values.firstOrNull { selector(it) == id } ?: fallback
    }

    companion object {
        private const val PREFS_NAME = "magic_world_save_v1"
        private const val KEY_PROGRESS_JSON = "progress_json"
    }
}
