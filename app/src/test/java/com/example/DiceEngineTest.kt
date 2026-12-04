package com.example

import com.example.data.rules.DiceEngine
import com.example.model.Hero
import com.example.model.HeroStats
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class DiceEngineTest {

    @Test
    fun explodingCritChainsOnMaxPrimaryDie() {
        // Seed or deterministic mock Random returning max(8), max(8), then 3 -> 8+8+3 + STR(3) = 22
        val fakeRandom = object : Random() {
            private val seq = ArrayDeque(listOf(8, 8, 3))
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextInt(from: Int, until: Int): Int {
                return if (seq.isNotEmpty()) seq.removeFirst() else 4
            }
        }
        val hero = Hero(id = "h1", stats = HeroStats(str = 3))
        val res = DiceEngine.rollDamage("Test Axe", "1d8+STR", hero = hero, random = fakeRandom)
        assertTrue(res.isCrit)
        assertFalse(res.isMiss)
        assertEquals(22, res.total)
        assertEquals(3, res.dice.size)
    }

    @Test
    fun naturalOneOnPrimaryDieMissesWithZeroDamage() {
        val fakeRandom = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextInt(from: Int, until: Int): Int = 1
        }
        val hero = Hero(id = "h1", stats = HeroStats(str = 4))
        val res = DiceEngine.rollDamage("Swing", "1d10+STR", hero = hero, random = fakeRandom)
        assertTrue(res.isMiss)
        assertFalse(res.isCrit)
        assertEquals(0, res.total)
    }

    @Test
    fun cheatInitiativeFloorAtTenWorks() {
        val fakeRandom = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextInt(from: Int, until: Int): Int = 2
        }
        val cheat = Hero(id = "c1", classId = "cheat", level = 2, stats = HeroStats(dex = 1))
        val initRoll = DiceEngine.rollInitiative(cheat, random = fakeRandom)
        assertEquals(10, initRoll.total)
    }

    @Test
    fun doubleDigitD66CalculatesTensAndOnesCorrectly() {
        val fakeRandom = object : Random() {
            private val seq = ArrayDeque(listOf(4, 2))
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextInt(from: Int, until: Int): Int = seq.removeFirst()
        }
        val res = DiceEngine.rollDoubleDigitDie("Glacier Strike", "d66", random = fakeRandom)
        assertEquals(42, res.total)
    }

    @Test
    fun preRolledThreeDimensionalValuesDriveResultAndCritExplosions() {
        val hero = Hero(id = "h1", stats = HeroStats(str = 2))
        val notations = DiceEngine.planDamageNotations("1d8+STR", hero, netAdvantage = 1)
        assertEquals(listOf("2d8"), notations)

        val fakeRandom = object : Random() {
            override fun nextBits(bitCount: Int): Int = 0
            override fun nextInt(from: Int, until: Int): Int = 5
        }
        val preRolled = mutableMapOf(8 to mutableListOf(3, 8))
        val res = DiceEngine.rollDamage(
            label = "Longsword",
            expr = "1d8+STR",
            hero = hero,
            netAdvantage = 1,
            random = fakeRandom,
            preRolled = preRolled
        )
        assertTrue(res.isCrit)
        // Kept 8 (from 3D), dropped 3 (from 3D), exploded +5 (fallback), +STR(2) = 15
        assertEquals(15, res.total)
        assertEquals(listOf(3, 8, 5), res.dice.map { it.value })
    }
}
