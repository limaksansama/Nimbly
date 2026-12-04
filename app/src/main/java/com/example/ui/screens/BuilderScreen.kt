package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.compendium.CompendiumRegistry
import com.example.ui.BuilderDraft
import com.example.ui.components.*
import com.example.ui.theme.LocalFolioPalette

@Composable
fun BuilderScreen(
    draft: BuilderDraft,
    isWideLayout: Boolean,
    onSelectClass: (String) -> Unit,
    onApplyStatArray: (String) -> Unit,
    onSwapStats: (com.example.model.StatKey, com.example.model.StatKey) -> Unit,
    onAdjustSkill: (String, Int) -> Unit,
    onUpdateDraft: ((BuilderDraft) -> BuilderDraft) -> Unit,
    onFinalize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalFolioPalette.current
    val stepTitles = listOf(
        "1. Class",
        "2. Ancestry",
        "3. Background",
        "4. Stats",
        "5. Skills",
        "6. Gear",
        "7. Identity",
        "8. Review"
    )
    val cls = CompendiumRegistry.classById(draft.classId) ?: CompendiumRegistry.classes.first()
    val anc = CompendiumRegistry.ancestryByKey(draft.ancestryId)
    val bg = CompendiumRegistry.backgroundByKey(draft.backgroundId)

    BackHandler(enabled = draft.step > 0) {
        onUpdateDraft { it.copy(step = (it.step - 1).coerceAtLeast(0)) }
    }

    val mainContent: @Composable (Modifier) -> Unit = { colMod ->
        Column(modifier = colMod) {
            // Stepper Bar
            FolioCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (draft.editingHeroId != null) "EDIT HERO FOLIO" else "FORGE NEW HERO",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.wax
                    )
                    Text(
                        text = "Step ${draft.step + 1} / ${stepTitles.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = p.ink
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (draft.step + 1).toFloat() / stepTitles.size.toFloat() },
                    color = p.wax,
                    trackColor = p.paperInset,
                    modifier = Modifier.fillMaxWidth().height(6.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(stepTitles[draft.step], style = MaterialTheme.typography.headlineMedium, color = p.ink)
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    when (draft.step) {
                        0 -> BuilderClassStep(draft, onSelectClass, onUpdateDraft)
                        1 -> BuilderAncestryStep(draft, onUpdateDraft)
                        2 -> BuilderBackgroundStep(draft, onUpdateDraft)
                        3 -> BuilderStatsStep(draft, cls, onApplyStatArray, onSwapStats)
                        4 -> BuilderSkillsStep(draft, onAdjustSkill)
                        5 -> BuilderGearStep(draft, cls, onUpdateDraft)
                        6 -> BuilderIdentityStep(draft, onUpdateDraft)
                        else -> BuilderReviewStep(draft, cls, anc, bg)
                    }
                }
            }

            // Bottom Navigation Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FolioOutlinedButton(
                    onClick = { onUpdateDraft { it.copy(step = (it.step - 1).coerceAtLeast(0)) } },
                    enabled = draft.step > 0,
                    modifier = Modifier.testTag("builder_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Previous")
                }

                if (draft.step < stepTitles.lastIndex) {
                    FolioButton(
                        onClick = { onUpdateDraft { it.copy(step = (it.step + 1).coerceAtMost(stepTitles.lastIndex)) } },
                        modifier = Modifier.testTag("builder_next_button")
                    ) {
                        Text("Next")
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    FolioButton(
                        onClick = onFinalize,
                        containerColor = p.wax,
                        contentColor = p.onWax,
                        modifier = Modifier.testTag("builder_finish_button")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (draft.editingHeroId != null) "Save Changes" else "Save Hero")
                    }
                }
            }
        }
    }

    if (isWideLayout) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            mainContent(Modifier.weight(1.6f).fillMaxHeight())
            FolioCard(
                elevated = true,
                accentColor = p.gold,
                modifier = Modifier.weight(1f)
            ) {
                Text("HERO DRAFT SUMMARY", style = MaterialTheme.typography.titleSmall, color = p.wax)
                Spacer(Modifier.height(8.dp))
                BuilderReviewStep(draft, cls, anc, bg)
            }
        }
    } else {
        mainContent(
            modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}
