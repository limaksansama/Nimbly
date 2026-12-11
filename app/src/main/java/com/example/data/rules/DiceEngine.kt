package com.example.data.rules

import com.example.data.compendium.CompendiumRegistry
import com.example.model.*
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

object DiceEngine {

    private val TERM_REGEX = Regex("""[+-]?[^+-]+""")
    private val DIE_REGEX = Regex("""^(\d*)d(\d+)$""", RegexOption.IGNORE_CASE)
    private val SUPPORTED_3D_SIDES = setOf(4, 6, 8, 10, 12, 20, 100)

    data class ParsedTerm(val count: Int, val sides: Int, val sign: Int)
    data class ParsedExpression(
        val dice: List<ParsedTerm>,
        val flat: Int,
        val mods: List<RollMod>
    )

    private fun nextDieValue(
        sides: Int,
        preRolled: Map<Int, MutableList<Int>>?,
        random: Random
    ): Int {
        val bucket = preRolled?.get(sides)
        if (!bucket.isNullOrEmpty()) {
            val v = bucket.removeAt(0)
            if (v in 1..sides) return v
        }
        return random.nextInt(1, sides + 1)
    }

    private fun toNotationList(counts: Map<Int, Int>): List<String> =
        counts.entries
            .filter { it.key in SUPPORTED_3D_SIDES && it.value > 0 }
            .map { (sides, count) -> "${count}d$sides" }

    /**
     * Applies the printed "High Levels" scaling of a cantrip (levels 5, 10, 15, 20).
     * Only the first damage die changes for die-step upgrades.
     */
    fun scaledCantripDamage(damage: String, text: String, level: Int): String {
        val steps = level.coerceIn(1, 20) / 5
        if (steps <= 0 || damage.isBlank() || damage == "\u2014") return damage
        Regex("""\+\s*(\d+)d(\d+)\s+damage every 5 levels""").find(text)?.let { m ->
            val count = m.groupValues[1].toInt() * steps
            return "$damage+${count}d${m.groupValues[2]}"
        }
        Regex("""\+\s*(\d+)d(\d+)\s+every 5 levels""").find(text)?.let { m ->
            val count = m.groupValues[1].toInt() * steps
            return "$damage+${count}d${m.groupValues[2]}"
        }
        Regex("""\+\s*(\d+)\s+damage every 5 levels""").find(text)?.let { m ->
            return "$damage+${m.groupValues[1].toInt() * steps}"
        }
        if (text.contains("die step every 5 levels", ignoreCase = true) ||
            text.contains("die size 1 step every 5 levels", ignoreCase = true)
        ) {
            val die = Regex("""d(\d+)""").find(damage)
            if (die != null) {
                val newSides = minOf(12, die.groupValues[1].toInt() + 2 * steps)
                return damage.replaceFirst(die.value, "d$newSides")
            }
        }
        return damage
    }

    fun planDamageNotations(expr: String, hero: Hero? = null, netAdvantage: Int = 0): List<String> {
        val normalized = expr.trim()
        if (normalized.startsWith("d44", ignoreCase = true) ||
            normalized.startsWith("d66", ignoreCase = true) ||
            normalized.startsWith("d88", ignoreCase = true)
        ) {
            val sides = when {
                normalized.contains("44") -> 4
                normalized.contains("88") -> 8
                else -> 6
            }
            return listOf("${2 + abs(netAdvantage)}d$sides")
        }
        val parsed = parseExpression(normalized, hero)
        if (parsed.dice.isEmpty()) return emptyList()
        val counts = linkedMapOf<Int, Int>()
        val first = parsed.dice.first()
        counts[first.sides] = (counts[first.sides] ?: 0) + first.count + abs(netAdvantage)
        parsed.dice.drop(1).forEach { t ->
            counts[t.sides] = (counts[t.sides] ?: 0) + t.count
        }
        return toNotationList(counts)
    }

    fun planPlainNotations(expr: String, hero: Hero? = null, netAdvantage: Int = 0): List<String> {
        val normalized = expr.trim()
        if (normalized.matches(Regex("""^d(44|66|88)$""", RegexOption.IGNORE_CASE))) {
            return planDamageNotations(normalized, hero, netAdvantage)
        }
        val parsed = parseExpression(normalized, hero)
        if (parsed.dice.isEmpty()) return emptyList()
        val counts = linkedMapOf<Int, Int>()
        parsed.dice.forEachIndexed { idx, t ->
            val extra = if (idx == 0) abs(netAdvantage) else 0
            counts[t.sides] = (counts[t.sides] ?: 0) + t.count + extra
        }
        return toNotationList(counts)
    }

    fun planD20Notations(netAdvantage: Int = 0): List<String> =
        listOf("${1 + abs(netAdvantage)}d20")

    fun planChaosNotations(advantage: Boolean = false): List<String> =
        listOf(if (advantage) "2d20" else "1d20")

    fun planLodgingNotations(): List<String> = listOf("1d8")

    fun planHitDieNotations(sides: Int, hardyBoon: Boolean = false): List<String> =
        if (sides in SUPPORTED_3D_SIDES) listOf("${if (hardyBoon) 3 else 2}d$sides") else emptyList()

    fun parseExpression(expr: String, hero: Hero?): ParsedExpression {
        val clean = expr.replace('\u2212', '-').replace(" ", "")
        val derived = hero?.let { HeroCalculator.computeDerivedStats(it) }
        val dice = mutableListOf<ParsedTerm>()
        var flat = 0
        val mods = mutableListOf<RollMod>()

        TERM_REGEX.findAll(clean).forEach { match ->
            val token = match.value
            if (token.isEmpty()) return@forEach
            val sign = if (token.startsWith('-')) -1 else 1
            val body = token.removePrefix("+").removePrefix("-")
            val dieMatch = DIE_REGEX.matchEntire(body)
            if (dieMatch != null) {
                val n = dieMatch.groupValues[1].toIntOrNull() ?: 1
                val sides = dieMatch.groupValues[2].toIntOrNull() ?: 6
                dice += ParsedTerm(count = max(1, n), sides = max(2, sides), sign = sign)
            } else when (body.uppercase()) {
                "STR" -> {
                    val v = sign * (hero?.stats?.str ?: 0)
                    flat += v
                    mods += RollMod("STR", v)
                }
                "DEX" -> {
                    val v = sign * (hero?.stats?.dex ?: 0)
                    flat += v
                    mods += RollMod("DEX", v)
                }
                "INT" -> {
                    val v = sign * (hero?.stats?.intel ?: 0)
                    flat += v
                    mods += RollMod("INT", v)
                }
                "WIL" -> {
                    val v = sign * (hero?.stats?.wil ?: 0)
                    flat += v
                    mods += RollMod("WIL", v)
                }
                "KEY" -> {
                    val v = sign * (derived?.keyBonus ?: 0)
                    flat += v
                    mods += RollMod("KEY", v)
                }
                "LVL" -> {
                    val v = sign * (derived?.level ?: hero?.level ?: 1)
                    flat += v
                    mods += RollMod("LVL", v)
                }
                else -> {
                    val num = body.toIntOrNull()
                    if (num != null) {
                        val v = sign * num
                        flat += v
                        mods += RollMod("", v)
                    }
                }
            }
        }
        return ParsedExpression(dice, flat, mods)
    }

    /**
     * Nimble damage/attack roll:
     * Leftmost die is the Primary Die: 1 = Miss (unless immune), max face = Exploding Crit.
     * Net advantage/disadvantage adds |net| extra Primary Dice, keeping highest/lowest.
     */
    fun rollDamage(
        label: String,
        expr: String,
        hero: Hero? = null,
        netAdvantage: Int = 0,
        vicious: Boolean = false,
        canMiss: Boolean = true,
        canCrit: Boolean = true,
        random: Random = Random.Default,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): RollResult {
        val normalized = expr.trim()
        if (normalized.equals("d44", ignoreCase = true) ||
            normalized.equals("d66", ignoreCase = true) ||
            normalized.equals("d88", ignoreCase = true) ||
            normalized.startsWith("d44", ignoreCase = true) ||
            normalized.startsWith("d66", ignoreCase = true) ||
            normalized.startsWith("d88", ignoreCase = true)
        ) {
            return rollDoubleDigitDie(label, normalized, netAdvantage, hero, random, preRolled)
        }

        val parsed = parseExpression(normalized, hero)
        if (parsed.dice.isEmpty()) {
            return RollResult(
                id = UUID.randomUUID().toString(),
                label = label,
                kind = "damage",
                expression = expr,
                total = max(0, parsed.flat),
                flat = parsed.flat,
                mods = parsed.mods,
                netAdvantage = netAdvantage,
                detail = "Flat value ${max(0, parsed.flat)}",
                heroName = hero?.name.orEmpty()
            )
        }

        val first = parsed.dice.first()
        val sides = first.sides
        val primaryPoolCount = 1 + abs(netAdvantage)
        val primaryRolls = List(primaryPoolCount) { nextDieValue(sides, preRolled, random) }
        val keptValue = when {
            netAdvantage > 0 -> primaryRolls.max()
            netAdvantage < 0 -> primaryRolls.min()
            else -> primaryRolls.first()
        }
        val keptIdx = primaryRolls.indexOf(keptValue)

        val diceOut = mutableListOf<RollDie>()
        primaryRolls.forEachIndexed { idx, value ->
            diceOut += RollDie(
                value = value,
                sides = sides,
                isPrimary = idx == keptIdx,
                isDropped = idx != keptIdx
            )
        }

        val isMiss = canMiss && keptValue == 1
        // Core Rules: AoE and multi-target spells never miss or crit.
        val isCrit = canCrit && !isMiss && keptValue == sides
        var total = keptValue

        if (isCrit) {
            var next = sides
            while (next == sides) {
                next = random.nextInt(1, sides + 1)
                diceOut += RollDie(value = next, sides = sides, isCritExplosion = true)
                total += next
            }
        }

        // Remaining dice of first term
        repeat(max(0, first.count - 1)) {
            val v = nextDieValue(sides, preRolled, random)
            diceOut += RollDie(value = v, sides = sides)
            total += first.sign * v
        }

        // Subsequent dice terms
        parsed.dice.drop(1).forEach { term ->
            repeat(term.count) {
                val v = nextDieValue(term.sides, preRolled, random)
                diceOut += RollDie(value = v, sides = term.sides)
                total += term.sign * v
            }
        }

        // Vicious: on crit, roll 1 additional die of primary die size
        if (isCrit && vicious) {
            val v = random.nextInt(1, sides + 1)
            diceOut += RollDie(value = v, sides = sides, isVicious = true)
            total += v
        }

        total += parsed.flat
        if (isMiss) total = 0

        val status = when {
            isCrit -> "CRIT!"
            isMiss -> "MISS (Natural 1)"
            else -> "Hit"
        }

        return RollResult(
            id = UUID.randomUUID().toString(),
            label = label,
            kind = "damage",
            expression = expr,
            total = max(0, total),
            dice = diceOut,
            mods = parsed.mods,
            flat = parsed.flat,
            isCrit = isCrit,
            isMiss = isMiss,
            netAdvantage = netAdvantage,
            detail = "$status \u2022 ${diceOut.filter { !it.isDropped }.joinToString("+") { it.value.toString() }}" +
                if (parsed.flat != 0) " ${if (parsed.flat > 0) "+${parsed.flat}" else parsed.flat}" else "",
            heroName = hero?.name.orEmpty()
        )
    }

    /**
     * Rolls d44, d66, d88 (e.g. Thousand Cuts, Glacier Strike, Ride the Lightning).
     * Roll 2dN (plus |adv| if advantaged); leftmost kept die is tens digit, next is ones digit.
     */
    fun rollDoubleDigitDie(
        label: String,
        expr: String,
        netAdvantage: Int = 0,
        hero: Hero? = null,
        random: Random = Random.Default,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): RollResult {
        val sides = when {
            expr.contains("44") -> 4
            expr.contains("88") -> 8
            else -> 6
        }
        val poolSize = 2 + abs(netAdvantage)
        val raw = List(poolSize) { nextDieValue(sides, preRolled, random) }
        val sorted = raw.sorted()
        val dropped = if (netAdvantage > 0) {
            sorted.take(abs(netAdvantage))
        } else if (netAdvantage < 0) {
            sorted.takeLast(abs(netAdvantage))
        } else emptyList()

        val remainingDrops = dropped.toMutableList()
        val diceOut = mutableListOf<RollDie>()
        val kept = mutableListOf<Int>()
        raw.forEach { v ->
            if (remainingDrops.remove(v)) {
                diceOut += RollDie(value = v, sides = sides, isDropped = true)
            } else {
                diceOut += RollDie(value = v, sides = sides, isPrimary = kept.isEmpty())
                kept += v
            }
        }
        val tens = kept.getOrElse(0) { 1 }
        val ones = kept.getOrElse(1) { 1 }
        val total = tens * 10 + ones
        return RollResult(
            id = UUID.randomUUID().toString(),
            label = label,
            kind = "damage",
            expression = expr,
            total = total,
            dice = diceOut,
            netAdvantage = netAdvantage,
            detail = "d${sides}${sides}: tens $tens, ones $ones \u2192 $total",
            heroName = hero?.name.orEmpty()
        )
    }

    fun rollD20Check(
        label: String,
        bonus: Int,
        netAdvantage: Int = 0,
        dc: Int? = null,
        minRollFloor: Int? = null,
        hero: Hero? = null,
        random: Random = Random.Default,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): RollResult {
        val count = 1 + abs(netAdvantage)
        val raw = List(count) { nextDieValue(20, preRolled, random) }
        val kept = when {
            netAdvantage > 0 -> raw.max()
            netAdvantage < 0 -> raw.min()
            else -> raw.first()
        }
        val keptIdx = raw.indexOf(kept)
        val diceOut = raw.mapIndexed { idx, v ->
            RollDie(value = v, sides = 20, isPrimary = idx == keptIdx, isDropped = idx != keptIdx)
        }
        val rawTotal = kept + bonus
        val finalTotal = if (minRollFloor != null) max(minRollFloor, rawTotal) else rawTotal
        val isNat20 = kept == 20
        val isNat1 = kept == 1
        val success = dc?.let {
            when {
                isNat20 -> true
                isNat1 -> false
                else -> finalTotal >= it
            }
        }
        val floorNote = if (minRollFloor != null && rawTotal < minRollFloor) " (Cheat floor $minRollFloor)" else ""
        return RollResult(
            id = UUID.randomUUID().toString(),
            label = label,
            kind = "check",
            expression = "1d20" + if (bonus >= 0) "+$bonus" else "$bonus",
            total = finalTotal,
            dice = diceOut,
            mods = if (bonus != 0) listOf(RollMod("Bonus", bonus)) else emptyList(),
            flat = bonus,
            isNat20 = isNat20,
            isNat1 = isNat1,
            dc = dc,
            isSuccess = success,
            netAdvantage = netAdvantage,
            detail = "d20($kept) ${if (bonus >= 0) "+$bonus" else "$bonus"} = $finalTotal$floorNote" +
                if (dc != null) " vs DC $dc (${if (success == true) "Success" else "Fail"})" else "",
            heroName = hero?.name.orEmpty()
        )
    }

    fun rollInitiative(
        hero: Hero,
        overrideNetAdv: Int = 0,
        random: Random = Random.Default,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): RollResult {
        val derived = HeroCalculator.computeDerivedStats(hero)
        val effectiveAdv = overrideNetAdv + if (derived.initiative.advantage) 1 else 0
        val floor = if (derived.initiative.cheatMinTen) 10 else null
        val check = rollD20Check(
            label = "Initiative",
            bonus = derived.initiative.bonus,
            netAdvantage = effectiveAdv,
            minRollFloor = floor,
            hero = hero,
            random = random,
            preRolled = preRolled
        )
        val actions = HeroCalculator.actionsForInitiative(
            rollTotal = check.total,
            windborneBonus = derived.initiative.windborneBonusAction,
            isDying = derived.isDying,
            dyingActionCap = HeroCalculator.dyingActionCapFor(hero)
        )
        return check.copy(
            detail = "${check.detail} \u2022 $actions Actions on Turn 1"
        )
    }

    fun rollPlainDice(
        label: String,
        expr: String,
        hero: Hero? = null,
        netAdvantage: Int = 0,
        random: Random = Random.Default,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): RollResult {
        if (expr.trim().matches(Regex("""^d(44|66|88)$""", RegexOption.IGNORE_CASE))) {
            return rollDoubleDigitDie(label, expr.trim(), netAdvantage, hero, random, preRolled)
        }
        val parsed = parseExpression(expr, hero)
        if (parsed.dice.isEmpty()) {
            return RollResult(
                id = UUID.randomUUID().toString(),
                label = label,
                kind = "plain",
                expression = expr,
                total = parsed.flat,
                flat = parsed.flat,
                mods = parsed.mods,
                detail = "${parsed.flat}",
                heroName = hero?.name.orEmpty()
            )
        }
        val firstSides = parsed.dice.first().sides
        val diceOut = mutableListOf<RollDie>()
        var total = 0
        parsed.dice.forEachIndexed { idx, term ->
            val pool = MutableList(term.count + if (idx == 0) abs(netAdvantage) else 0) {
                nextDieValue(term.sides, preRolled, random)
            }
            if (idx == 0 && netAdvantage != 0) {
                val droppedVals = if (netAdvantage > 0) pool.sorted().take(abs(netAdvantage)) else pool.sorted().takeLast(abs(netAdvantage))
                val remDrops = droppedVals.toMutableList()
                pool.forEach { v ->
                    if (remDrops.remove(v)) {
                        diceOut += RollDie(value = v, sides = term.sides, isDropped = true)
                    } else {
                        diceOut += RollDie(value = v, sides = term.sides)
                        total += term.sign * v
                    }
                }
            } else {
                pool.forEach { v ->
                    diceOut += RollDie(value = v, sides = term.sides)
                    total += term.sign * v
                }
            }
        }
        total += parsed.flat
        return RollResult(
            id = UUID.randomUUID().toString(),
            label = label,
            kind = "plain",
            expression = expr,
            total = total,
            dice = diceOut,
            mods = parsed.mods,
            flat = parsed.flat,
            netAdvantage = netAdvantage,
            detail = diceOut.filter { !it.isDropped }.joinToString("+") { "${it.value}" } +
                if (parsed.flat != 0) (if (parsed.flat > 0) "+${parsed.flat}" else "${parsed.flat}") else "",
            heroName = hero?.name.orEmpty()
        )
    }

    fun rollHitDieForLevelUp(
        sides: Int,
        hardyBoon: Boolean = false,
        random: Random = Random.Default,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): Pair<Int, List<Int>> {
        val count = if (hardyBoon) 3 else 2 // advantage vs advantage 2
        val rolls = List(count) { nextDieValue(sides, preRolled, random) }
        return rolls.max() to rolls
    }

    fun rollChaosTable(
        advantage: Boolean = false,
        hero: Hero? = null,
        random: Random = Random.Default,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): RollResult {
        val r1 = nextDieValue(20, preRolled, random)
        val r2 = if (advantage) nextDieValue(20, preRolled, random) else null
        val entry = CompendiumRegistry.chaosTable.firstOrNull { it.roll == r1 }
        val entry2 = r2?.let { rr -> CompendiumRegistry.chaosTable.firstOrNull { it.roll == rr } }
        val detail = if (entry2 != null) {
            "Rolled $r1 (${entry?.name}) OR $r2 (${entry2.name}) \u2014 pick one:\n\u2022 [$r1] ${entry?.text}\n\u2022 [$r2] ${entry2.text}"
        } else {
            "[$r1] ${entry?.name}: ${entry?.text}"
        }
        return RollResult(
            id = UUID.randomUUID().toString(),
            label = "Chaos Table",
            kind = "chaos",
            expression = if (advantage) "2d20 adv" else "1d20",
            total = r1,
            dice = listOfNotNull(
                RollDie(r1, 20, isPrimary = true),
                r2?.let { RollDie(it, 20) }
            ),
            detail = detail,
            heroName = hero?.name.orEmpty()
        )
    }

    fun rollLodgingBoon(
        hero: Hero? = null,
        random: Random = Random.Default,
        preRolled: Map<Int, MutableList<Int>>? = null
    ): RollResult {
        val r = nextDieValue(8, preRolled, random)
        val boon = CompendiumRegistry.lodgingBoons.firstOrNull { it.roll == r }
        return RollResult(
            id = UUID.randomUUID().toString(),
            label = "Lavish Lodging Boon",
            kind = "lodging",
            expression = "1d8",
            total = r,
            dice = listOf(RollDie(r, 8, isPrimary = true)),
            detail = boon?.effect ?: "Boon #$r",
            heroName = hero?.name.orEmpty()
        )
    }
}
