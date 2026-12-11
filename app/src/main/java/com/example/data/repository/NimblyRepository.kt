package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.db.HeroEntity
import com.example.data.db.NimblyDao
import com.example.data.db.RollLogEntity
import com.example.data.rules.DiceEngine
import com.example.data.rules.HeroCalculator
import com.example.model.Hero
import com.example.model.HeroRosterBundle
import com.example.model.RollResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class NimblyRepository(
    private val dao: NimblyDao,
    private val appContext: Context
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val prefs by lazy {
        appContext.getSharedPreferences("nimbly_prefs", Context.MODE_PRIVATE)
    }

    fun isDice3dEnabled(): Boolean = prefs.getBoolean("dice3d_enabled", true)

    fun setDice3dEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("dice3d_enabled", enabled).apply()
    }

    fun isDarkThemeEnabled(): Boolean = prefs.getBoolean("dark_theme_enabled", false)

    fun setDarkThemeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("dark_theme_enabled", enabled).apply()
    }

    val heroesFlow: Flow<List<Hero>> = dao.observeHeroes().map { entities ->
        entities.mapNotNull { entity ->
            runCatching { json.decodeFromString<Hero>(entity.heroJson) }.getOrNull()
        }
    }

    val rollLogsFlow: Flow<List<RollResult>> = dao.observeRollLogs().map { entities ->
        entities.mapNotNull { entity ->
            runCatching { json.decodeFromString<RollResult>(entity.rollJson) }.getOrNull()
        }
    }

    suspend fun saveHero(hero: Hero) {
        val now = System.currentTimeMillis()
        val stamped = hero.copy(updatedAt = now)
        val encoded = json.encodeToString(stamped)
        dao.upsertHero(
            HeroEntity(
                id = stamped.id,
                name = stamped.name.ifBlank { "Unnamed Hero" },
                classId = stamped.classId,
                level = stamped.level,
                updatedAt = now,
                heroJson = encoded
            )
        )
    }

    suspend fun deleteHero(heroId: String) {
        val existing = dao.getHeroById(heroId)?.let {
            runCatching { json.decodeFromString<Hero>(it.heroJson) }.getOrNull()
        }
        existing?.portraitPath?.let { path ->
            runCatching { File(path).delete() }
        }
        dao.deleteHero(heroId)
    }

    suspend fun duplicateHero(hero: Hero): Hero {
        val newId = UUID.randomUUID().toString()
        val copiedPortrait = hero.portraitPath?.let { oldPath ->
            withContext(Dispatchers.IO) {
                val src = File(oldPath)
                if (src.exists()) {
                    val dir = File(appContext.filesDir, "portraits").apply { mkdirs() }
                    val dst = File(dir, "hero_${newId}.jpg")
                    src.copyTo(dst, overwrite = true)
                    dst.absolutePath
                } else null
            }
        }
        val copy = hero.copy(
            id = newId,
            name = "${hero.name.ifBlank { "Hero" }} (Copy)",
            portraitPath = copiedPortrait,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        saveHero(copy)
        return copy
    }

    suspend fun logRoll(result: RollResult) {
        dao.insertRollLog(
            RollLogEntity(
                id = result.id,
                timestamp = result.timestamp,
                rollJson = json.encodeToString(result)
            )
        )
        dao.trimOldRollLogs()
    }

    suspend fun clearRollLogs() {
        dao.clearRollLogs()
    }

    fun exportHeroJson(hero: Hero): String = json.encodeToString(hero)

    fun exportRosterJson(heroes: List<Hero>): String =
        json.encodeToString(HeroRosterBundle(heroes = heroes))

    suspend fun importHeroesFromJson(rawJson: String, existingIds: Set<String>): Result<List<Hero>> =
        runCatching {
            val trimmed = rawJson.trim()
            val decodedList = if (trimmed.contains("\"heroes\"") && trimmed.contains("\"formatVersion\"")) {
                json.decodeFromString<HeroRosterBundle>(trimmed).heroes
            } else if (trimmed.startsWith("[")) {
                json.decodeFromString<List<Hero>>(trimmed)
            } else {
                listOf(json.decodeFromString<Hero>(trimmed))
            }
            val imported = decodedList.map { h ->
                val freshId = if (h.id.isBlank() || h.id in existingIds) UUID.randomUUID().toString() else h.id
                val sanitizedSkills = h.skills.mapValues { (_, v) -> v.coerceIn(0, 12) }
                h.copy(
                    id = freshId,
                    level = h.level.coerceIn(1, 20),
                    hpCur = h.hpCur.coerceAtLeast(0),
                    hpTemp = h.hpTemp.coerceAtLeast(0),
                    woundsCur = h.woundsCur.coerceAtLeast(0),
                    hitDiceUsed = h.hitDiceUsed.coerceAtLeast(0),
                    manaCur = h.manaCur.coerceAtLeast(0),
                    classResourceCur = h.classResourceCur.coerceAtLeast(0),
                    gold = h.gold.coerceAtLeast(0),
                    silver = h.silver.coerceAtLeast(0),
                    skills = sanitizedSkills,
                    portraitPath = null, // Do not reference invalid external paths across devices
                    updatedAt = System.currentTimeMillis()
                )
            }
            imported.forEach { saveHero(it) }
            imported
        }

    suspend fun importHeroesFromUri(uri: Uri, existingIds: Set<String>): Result<List<Hero>> {
        val raw = withContext(Dispatchers.IO) {
            runCatching {
                val maxBytes = 2 * 1024 * 1024
                appContext.contentResolver.openInputStream(uri)?.use { stream ->
                    val buffer = ByteArray(8192)
                    val out = java.io.ByteArrayOutputStream()
                    var total = 0
                    while (true) {
                        val read = stream.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > maxBytes) {
                            throw IllegalArgumentException("Import file exceeds 2 MB limit")
                        }
                        out.write(buffer, 0, read)
                    }
                    out.toString(Charsets.UTF_8.name())
                } ?: throw IllegalStateException("Unable to open file")
            }
        }
        return raw.fold(
            onSuccess = { importHeroesFromJson(it, existingIds) },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun exportJsonToUri(uri: Uri, payload: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            appContext.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
                it.write(payload)
            } ?: throw IllegalStateException("Unable to write export file")
        }
    }

    suspend fun savePortraitFromUri(hero: Hero, uri: Uri): Hero? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(appContext.filesDir, "portraits").apply { mkdirs() }
            hero.portraitPath?.let { old -> runCatching { File(old).delete() } }
            val dst = File(dir, "hero_${hero.id}_${System.currentTimeMillis()}.jpg")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                dst.outputStream().use { output -> input.copyTo(output) }
            } ?: return@withContext null
            val updated = hero.copy(portraitPath = dst.absolutePath)
            saveHero(updated)
            updated
        }.getOrNull()
    }

    // --- Game Action Mutations ---

    suspend fun applyDamage(hero: Hero, amount: Int, defended: Boolean = false, isCrit: Boolean = false): Pair<Hero, String> {
        val derived = HeroCalculator.computeDerivedStats(hero)
        val reducedByArmor = if (defended) max(0, amount - derived.armor.total) else max(0, amount)
        val wasDying = derived.isDying
        var left = reducedByArmor
        var temp = hero.hpTemp
        if (temp > 0 && left > 0) {
            val absorbed = min(temp, left)
            temp -= absorbed
            left -= absorbed
        }
        val newHp = max(0, hero.hpCur - left)
        var woundsGained = 0
        if (left > 0 && newHp == 0) {
            woundsGained = when {
                hero.woundsCur >= derived.woundsMax -> 0
                wasDying && isCrit -> 3
                wasDying -> 2
                else -> 1
            }
        }
        val newWounds = (hero.woundsCur + woundsGained).coerceIn(0, derived.woundsMax)
        val newConditions = hero.conditions.toMutableList()
        if (newHp == 0 && "Dying" !in newConditions) newConditions += "Dying"
        if (newHp in 1..(derived.hpMax / 2) && "Bloodied" !in newConditions) newConditions += "Bloodied"
        if (newHp > derived.hpMax / 2) newConditions.remove("Bloodied")
        if (newWounds > 0 && "Wounded" !in newConditions) newConditions += "Wounded"
        if (newWounds == 0) newConditions.remove("Wounded")

        val updated = hero.copy(
            hpCur = newHp,
            hpTemp = temp,
            woundsCur = newWounds,
            conditions = newConditions
        )
        saveHero(updated)
        val msg = buildString {
            if (defended) append("Defended (${derived.armor.total} Armor): ")
            append("Took $reducedByArmor damage")
            if (woundsGained > 0) append(" \u2022 +$woundsGained Wound(s)")
            if (newHp == 0) append(" \u2022 DYING!")
        }
        return updated to msg
    }

    suspend fun applyHealing(hero: Hero, amount: Int): Hero {
        val derived = HeroCalculator.computeDerivedStats(hero)
        val actualHeal = if (hero.ancestryId == "oozeling") max(1, amount) else max(0, amount)
        val newHp = (hero.hpCur + actualHeal).coerceIn(0, derived.hpMax)
        val newConditions = hero.conditions.toMutableList()
        if (newHp > 0) newConditions.remove("Dying")
        if (newHp > derived.hpMax / 2) newConditions.remove("Bloodied")
        if (hero.woundsCur > 0 && "Wounded" !in newConditions) newConditions += "Wounded"
        if (hero.woundsCur == 0) newConditions.remove("Wounded")
        val updated = hero.copy(hpCur = newHp, conditions = newConditions)
        saveHero(updated)
        return updated
    }

    suspend fun spendHitDieForRest(
        hero: Hero,
        isMakeCamp: Boolean,
        inWaterForHomeAtSea: Boolean = false,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): Pair<Hero, RollResult?> {
        val derived = HeroCalculator.computeDerivedStats(hero)
        if (derived.hitDiceLeft <= 0) {
            return hero to null
        }
        val size = derived.hitDieSize
        val useMax = isMakeCamp || hero.ancestryId == "oozeling"
        val advWildOne = !useMax && hero.backgroundId == "wildone"
        val rolled = if (useMax) {
            size
        } else if (advWildOne) {
            val r1 = preRolled?.get(size)?.removeFirstOrNull()?.takeIf { it in 1..size } ?: Random.nextInt(1, size + 1)
            val r2 = preRolled?.get(size)?.removeFirstOrNull()?.takeIf { it in 1..size } ?: Random.nextInt(1, size + 1)
            max(r1, r2)
        } else {
            preRolled?.get(size)?.removeFirstOrNull()?.takeIf { it in 1..size } ?: Random.nextInt(1, size + 1)
        }
        var heal = max(0, rolled + hero.stats.str)
        if (hero.backgroundId == "seat" && inWaterForHomeAtSea) heal *= 2
        var woundsHealed = 0
        if (hero.chosenBoons.any { it.equals("Epic Stamina", ignoreCase = true) } && rolled >= 4 && hero.woundsCur > 0) {
            woundsHealed += 1
        }
        if (hero.classId == "berserker" && hero.subclassName == "Path of the Mountainheart" && hero.level >= 3 && heal >= 10 && hero.woundsCur - woundsHealed > 0) {
            // Mountainous Tenacity: for every 10 HP you would recover, heal 1 Wound instead.
            val converted = min(heal / 10, hero.woundsCur - woundsHealed)
            woundsHealed += converted
            heal -= converted * 10
        }
        val newHp = (hero.hpCur + heal).coerceIn(0, derived.hpMax)
        val newWounds = max(0, hero.woundsCur - woundsHealed)
        val newConditions = hero.conditions.toMutableList()
        if (newHp > 0) newConditions.remove("Dying")
        if (newHp > derived.hpMax / 2) newConditions.remove("Bloodied")
        if (newWounds == 0) newConditions.remove("Wounded")

        val updated = hero.copy(
            hpCur = newHp,
            hitDiceUsed = hero.hitDiceUsed + 1,
            woundsCur = newWounds,
            conditions = newConditions
        )
        saveHero(updated)
        val restLabel = if (isMakeCamp) "Make Camp \u2014 Hit Die" else "Catch Breath \u2014 Hit Die"
        val result = RollResult(
            id = UUID.randomUUID().toString(),
            label = restLabel,
            kind = "plain",
            expression = "1d$size+${hero.stats.str}",
            total = heal,
            detail = "Die=$rolled${if (useMax) " (Max)" else if (advWildOne) " (Wild One Adv)" else ""} + STR(${hero.stats.str}) = +$heal HP" +
                if (woundsHealed > 0) " \u2022 Healed $woundsHealed Wound(s)" else "",
            heroName = hero.name
        )
        logRoll(result)
        return updated to result
    }

    suspend fun performSafeRest(hero: Hero, onWater: Boolean = false): Hero {
        val nextLevel = hero.level
        // Compute with current hero before clearing resources
        val derived = HeroCalculator.computeDerivedStats(hero.copy(level = nextLevel))
        val woundsHealed = if (hero.backgroundId == "seat" && onWater) 2 else 1
        val updated = hero.copy(
            hpCur = derived.hpMax,
            hpTemp = 0,
            hitDiceUsed = 0,
            manaCur = derived.manaMax,
            woundsCur = max(0, hero.woundsCur - woundsHealed),
            conditions = emptyList(),
            classResourceCur = if (hero.classId in setOf("oathsworn", "shepherd", "songweaver", "stormshifter", "shadowmancer", "commander")) derived.classResourceMax else 0,
            tracking = hero.tracking.copy(
                secondaryResourceUsed = 0,
                layOnHandsPoolSpent = 0,
                actionsUsedThisTurn = 0,
                fiendkinSaveUsed = false
            )
        )
        saveHero(updated)
        logRoll(
            RollResult(
                id = UUID.randomUUID().toString(),
                label = "Safe Rest",
                kind = "plain",
                expression = "Full Recovery",
                total = derived.hpMax,
                detail = "HP (${derived.hpMax}), Hit Dice (${derived.hitDiceMax}), Mana (${derived.manaMax}) restored \u2022 $woundsHealed Wound(s) healed",
                heroName = hero.name
            )
        )
        return updated
    }

    suspend fun levelUpHero(
        hero: Hero,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): Pair<Hero, RollResult?> {
        if (hero.level >= 20) return hero to null
        val derivedBefore = HeroCalculator.computeDerivedStats(hero)
        val hasHardy = hero.chosenBoons.any { it.equals("Hardy", ignoreCase = true) }
        val (gainedHp, rolls) = DiceEngine.rollHitDieForLevelUp(
            sides = derivedBefore.hitDieSize,
            hardyBoon = hasHardy,
            preRolled = preRolled
        )
        val newLevel = hero.level + 1
        val updatedRolls = hero.levelHpRolls + gainedHp
        val leveled = hero.copy(
            level = newLevel,
            levelHpRolls = updatedRolls
        )
        val derivedAfter = HeroCalculator.computeDerivedStats(leveled)
        val finalHero = leveled.copy(
            hpCur = min(derivedAfter.hpMax, hero.hpCur + gainedHp),
            // Level up never refills mana; only the new maximum applies.
            manaCur = min(hero.manaCur, derivedAfter.manaMax)
        )
        saveHero(finalHero)
        val result = RollResult(
            id = UUID.randomUUID().toString(),
            label = "Level Up \u2192 Level $newLevel",
            kind = "plain",
            expression = "${if (hasHardy) "3" else "2"}d${derivedBefore.hitDieSize} keep highest",
            total = gainedHp,
            detail = "Rolled ${rolls.joinToString(", ")} \u2192 +$gainedHp Max HP (now ${derivedAfter.hpMax})",
            heroName = hero.name
        )
        logRoll(result)
        return finalHero to result
    }
}
