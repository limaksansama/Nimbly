package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object RosterRoute

@Serializable
data class SheetRoute(val heroId: String? = null)

@Serializable
object BuilderRoute

@Serializable
object CodexRoute

@Serializable
object DiceRoute

@Serializable
object RulesRoute
