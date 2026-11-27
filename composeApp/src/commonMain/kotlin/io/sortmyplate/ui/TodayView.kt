package io.sortmyplate.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.sortmyplate.model.*
import io.sortmyplate.theme.*
import io.sortmyplate.viewmodel.AppSection
import kotlin.math.roundToInt

@Composable
fun TodayView(
    user: AuthResponse,
    panel: BiomarkerPanelRecord?,
    groups: List<GroupResponse>,
    selectedTodayGroupId: String?,
    groupActiveMemberIds: Map<String, Set<String>>,
    mealSlotQuotas: Map<String, SlotQuotaStatus>,
    selectedMealSlot: String,
    selectedCuisine: String,
    isLoadingMeal: Boolean,
    currentMeal: NextMealResponse?,
    onSelectTodayDiningGroup: (String?) -> Unit,
    onToggleTodayGroupMember: (groupId: String, memberId: String) -> Unit,
    onSelectMealSlot: (String) -> Unit,
    onSelectCuisine: (String) -> Unit,
    onGetNextMeal: () -> Unit,
    onNavigateSection: (AppSection) -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val obsList = panel?.observations?.values?.toList().orEmpty()
    val attentionCount = obsList.count { it.status != "OPTIMAL" && it.status != "NORMAL" }
    val readinessScore = if (obsList.isEmpty()) {
        86
    } else {
        val total = obsList.fold(0) { acc, obs ->
            acc + when (obs.status) {
                "OPTIMAL" -> 98
                "NORMAL" -> 88
                else -> 64
            }
        }
        (total.toDouble() / obsList.size).roundToInt()
    }
    val deltaLabel = when {
        obsList.isEmpty() -> "Ready • Add Blood Lab to personalize"
        attentionCount == 0 -> "${obsList.size} Biomarkers Optimal"
        else -> "$attentionCount Marker${if (attentionCount > 1) "s" else ""} Prioritized Today"
    }

    val activeTodayGroup = groups.firstOrNull { it.id == selectedTodayGroupId && it.isPlayable }
    val activeMemberIds = activeTodayGroup?.let { grp ->
        groupActiveMemberIds[grp.id] ?: grp.members.map { it.id }.toSet()
    } ?: emptySet()

    val dinersChipLabel = if (activeTodayGroup != null) {
        "${activeTodayGroup.name} • ${activeMemberIds.size} eating"
    } else {
        "Solo Mode"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 820.dp
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    HeroBioCard(
                        user = user,
                        score = readinessScore,
                        deltaLabel = deltaLabel,
                        dinersChipLabel = dinersChipLabel,
                        groups = groups,
                        activeTodayGroup = activeTodayGroup,
                        groupActiveMemberIds = groupActiveMemberIds,
                        mealSlotQuotas = mealSlotQuotas,
                        selectedMealSlot = selectedMealSlot,
                        selectedCuisine = selectedCuisine,
                        isLoadingMeal = isLoadingMeal,
                        onSelectTodayDiningGroup = onSelectTodayDiningGroup,
                        onToggleTodayGroupMember = onToggleTodayGroupMember,
                        onSelectMealSlot = onSelectMealSlot,
                        onSelectCuisine = onSelectCuisine,
                        onGetNextMeal = onGetNextMeal,
                        onOpenGuide = onOpenGuide,
                        modifier = Modifier.weight(1.15f)
                    )
                    TodayBentoSideColumn(
                        obsCount = obsList.size,
                        attentionCount = attentionCount,
                        groups = groups,
                        activeTodayGroup = activeTodayGroup,
                        activeMemberCount = activeMemberIds.size,
                        subjectToken = user.subjectToken,
                        onNavigateSection = onNavigateSection,
                        modifier = Modifier.weight(0.85f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeroBioCard(
                        user = user,
                        score = readinessScore,
                        deltaLabel = deltaLabel,
                        dinersChipLabel = dinersChipLabel,
                        groups = groups,
                        activeTodayGroup = activeTodayGroup,
                        groupActiveMemberIds = groupActiveMemberIds,
                        mealSlotQuotas = mealSlotQuotas,
                        selectedMealSlot = selectedMealSlot,
                        selectedCuisine = selectedCuisine,
                        isLoadingMeal = isLoadingMeal,
                        onSelectTodayDiningGroup = onSelectTodayDiningGroup,
                        onToggleTodayGroupMember = onToggleTodayGroupMember,
                        onSelectMealSlot = onSelectMealSlot,
                        onSelectCuisine = onSelectCuisine,
                        onGetNextMeal = onGetNextMeal,
                        onOpenGuide = onOpenGuide
                    )
                    TodayBentoSideColumn(
                        obsCount = obsList.size,
                        attentionCount = attentionCount,
                        groups = groups,
                        activeTodayGroup = activeTodayGroup,
                        activeMemberCount = activeMemberIds.size,
                        subjectToken = user.subjectToken,
                        onNavigateSection = onNavigateSection
                    )
                }
            }
        }

        currentMeal?.let { meal ->
            MealResultView(meal = meal)
        }
    }
}

@Composable
private fun HeroBioCard(
    user: AuthResponse,
    score: Int,
    deltaLabel: String,
    dinersChipLabel: String,
    groups: List<GroupResponse>,
    activeTodayGroup: GroupResponse?,
    groupActiveMemberIds: Map<String, Set<String>>,
    mealSlotQuotas: Map<String, SlotQuotaStatus>,
    selectedMealSlot: String,
    selectedCuisine: String,
    isLoadingMeal: Boolean,
    onSelectTodayDiningGroup: (String?) -> Unit,
    onToggleTodayGroupMember: (groupId: String, memberId: String) -> Unit,
    onSelectMealSlot: (String) -> Unit,
    onSelectCuisine: (String) -> Unit,
    onGetNextMeal: () -> Unit,
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstName = user.fullName.trim().split(" ").firstOrNull().orEmpty().ifBlank { "Friend" }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = ForestHeroDeep
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(ForestHeroDeep, Color(0xFF17201B)))
                )
        ) {
            // Bioluminescent radial aura behind biological/plate readiness score
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            EmeraldGlow.copy(alpha = 0.42f),
                            EmeraldPrimary.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.30f),
                        radius = size.maxDimension * 0.48f
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Row: Avatar + Greeting + ? Help trigger
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(ForestHeroMid)
                                .border(1.5.dp, EmeraldGlow, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = firstName.take(1).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Hello, $firstName",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = user.email,
                                color = Color(0xFFD2E8D8),
                                fontSize = 11.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                            .clickable(onClick = onOpenGuide),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "?",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Plate & Metabolic Readiness",
                    fontSize = 13.sp,
                    color = Color(0xFFE3F5E8),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$score",
                    fontSize = 60.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.09f),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF84BE8D).copy(alpha = 0.5f))
                    )
                ) {
                    Text(
                        text = deltaLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFDDF7E7),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Signature Nixtio White Tick Ruler
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .height(16.dp)
                ) {
                    val count = 28
                    val step = size.width / count
                    for (i in 0..count) {
                        val x = i * step
                        val edgeFade = 1f - kotlin.math.abs((i - count / 2f) / (count / 2f)) * 0.72f
                        val isCenterTick = i % 5 == 0
                        val tickH = if (isCenterTick) size.height * 0.85f else size.height * 0.48f
                        drawLine(
                            color = Color.White.copy(alpha = (0.5f * edgeFade).coerceIn(0.1f, 0.7f)),
                            start = Offset(x, size.height),
                            end = Offset(x, size.height - tickH),
                            strokeWidth = if (isCenterTick) 2f else 1.2f
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Glass Next Meal Action Dock
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color.White.copy(alpha = 0.14f))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "What should I eat next?",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Matched to labs & active diners",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFFD2E8D8)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = dinersChipLabel,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFE6F4EA),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Upfront Dining Group Selector (Solo vs Any Active Group)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "WHO'S EATING?",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp,
                                color = Color(0xFFBBDAC4)
                            )
                            Text(
                                text = when {
                                    activeTodayGroup != null -> "Tap members (min 2)"
                                    groups.isEmpty() -> "Solo ready"
                                    groups.any { it.isPlayable } -> "Solo or pick circle"
                                    else -> "Pending circle needs 2+"
                                },
                                fontSize = 10.5.sp,
                                color = Color(0xFFD2E8D8).copy(alpha = 0.82f)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val soloActive = activeTodayGroup == null
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (soloActive) Color.White else Color(0x660F1B14),
                                border = CardDefaults.outlinedCardBorder().copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(
                                        if (soloActive) Color.White else Color.White.copy(alpha = 0.2f)
                                    )
                                ),
                                modifier = Modifier.clickable { onSelectTodayDiningGroup(null) }
                            ) {
                                Text(
                                    text = "👤 Solo Mode",
                                    fontSize = 11.sp,
                                    fontWeight = if (soloActive) FontWeight.Bold else FontWeight.Medium,
                                    color = if (soloActive) ForestHeroDeep else Color(0xFFE8F5EB),
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }

                            groups.forEach { grp ->
                                val playable = grp.isPlayable
                                val selected = playable && activeTodayGroup?.id == grp.id
                                val selCount = (groupActiveMemberIds[grp.id] ?: grp.members.map { it.id }.toSet())
                                    .count { id -> grp.members.any { it.id == id } }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) Color.White else Color(0x660F1B14),
                                    border = CardDefaults.outlinedCardBorder().copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(
                                            when {
                                                selected -> Color.White
                                                playable -> Color.White.copy(alpha = 0.24f)
                                                else -> Color(0xFFF3B462).copy(alpha = 0.45f)
                                            }
                                        )
                                    ),
                                    modifier = Modifier.clickable { onSelectTodayDiningGroup(grp.id) }
                                ) {
                                    Text(
                                        text = if (playable) {
                                            "👥 ${grp.name} ($selCount/${grp.members.size})"
                                        } else {
                                            "⏳ ${grp.name} (${grp.members.size}/2+)"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            selected -> ForestHeroDeep
                                            playable -> Color(0xFFE8F5EB)
                                            else -> Color(0xFFE8F5EB).copy(alpha = 0.72f)
                                        },
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        if (activeTodayGroup != null) {
                            val selectedIds = groupActiveMemberIds[activeTodayGroup.id]
                                ?: activeTodayGroup.members.map { it.id }.toSet()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                activeTodayGroup.members.forEach { member ->
                                    val isYou = member.id == user.userId
                                    val firstWord = if (isYou) {
                                        "You"
                                    } else {
                                        member.fullName.trim().split(" ").firstOrNull().orEmpty().ifBlank { "Member" }
                                    }
                                    val included = selectedIds.contains(member.id)
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (included) Color(0x3D49C983) else Color(0x610F1B14),
                                        border = CardDefaults.outlinedCardBorder().copy(
                                            brush = androidx.compose.ui.graphics.SolidColor(
                                                if (included) Color(0xAD49C983) else Color.White.copy(alpha = 0.22f)
                                            )
                                        ),
                                        modifier = Modifier.clickable {
                                            onToggleTodayGroupMember(activeTodayGroup.id, member.id)
                                        }
                                    ) {
                                        Text(
                                            text = if (included) "✓ $firstWord" else firstWord,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFE9FAEF),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val slots = listOf(
                                "BREAKFAST" to "🌅 Breakfast",
                                "LUNCH" to "☀️ Lunch",
                                "DINNER" to "🌙 Dinner",
                                "SNACK" to "🍎 Snack"
                            )
                            slots.forEach { (slotKey, label) ->
                                val active = selectedMealSlot == slotKey
                                val quota = mealSlotQuotas[slotKey]
                                    ?: SlotQuotaStatus(slotKey, MAX_DAILY_MEALS_PER_SLOT, 0, MAX_DAILY_MEALS_PER_SLOT, false)
                                val exhausted = quota.remaining <= 0
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (active) Color.White else Color(0x660F1B14),
                                    border = CardDefaults.outlinedCardBorder().copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(
                                            if (active) Color.White else Color.White.copy(alpha = 0.2f)
                                        )
                                    ),
                                    modifier = Modifier.clickable { onSelectMealSlot(slotKey) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                            color = if (active) ForestHeroDeep else Color(0xFFE8F5EB)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = when {
                                                exhausted && active -> Color(0x24E14E3A)
                                                exhausted -> Color(0x38E14E3A)
                                                active -> SageSurface
                                                else -> Color.White.copy(alpha = 0.16f)
                                            }
                                        ) {
                                            Text(
                                                text = "${quota.remaining}/${quota.limit}",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    exhausted && active -> Color(0xFFAA2514)
                                                    exhausted -> Color(0xFFFFB8AE)
                                                    active -> ForestHeroDeep
                                                    else -> Color(0xFFF0FAF3)
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "PREFERRED CUISINE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = Color(0xFFBBDAC4)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SUPPORTED_CUISINE_OPTIONS.forEach { (cuisineKey, label) ->
                                val active = selectedCuisine.equals(cuisineKey, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (active) Color.White else Color(0x660F1B14),
                                    border = CardDefaults.outlinedCardBorder().copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(
                                            if (active) Color.White else Color.White.copy(alpha = 0.2f)
                                        )
                                    ),
                                    modifier = Modifier.clickable { onSelectCuisine(cuisineKey) }
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        color = if (active) ForestHeroDeep else Color(0xFFE8F5EB),
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        val activeSlotQuota = mealSlotQuotas[selectedMealSlot]
                            ?: SlotQuotaStatus(selectedMealSlot, MAX_DAILY_MEALS_PER_SLOT, 0, MAX_DAILY_MEALS_PER_SLOT, false)
                        val slotTitle = selectedMealSlot.lowercase().replaceFirstChar { it.uppercase() }
                        val slotExhausted = activeSlotQuota.remaining <= 0

                        Text(
                            text = if (slotExhausted) {
                                "Daily limit reached (3/3 used) for $slotTitle today — choose another meal slot or return tomorrow."
                            } else {
                                "${activeSlotQuota.remaining} of ${activeSlotQuota.limit} $slotTitle recommendations left today"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (slotExhausted) Color(0xFFFFB8AE) else Color(0xFFD2E8D8)
                        )

                        Button(
                            onClick = onGetNextMeal,
                            enabled = !isLoadingMeal && !slotExhausted,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD6F0DC),
                                contentColor = ForestHeroDeep,
                                disabledContainerColor = Color(0xFFD6F0DC).copy(alpha = 0.55f),
                                disabledContentColor = ForestHeroDeep.copy(alpha = 0.65f)
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isLoadingMeal) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = ForestHeroDeep,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Balancing Biomarkers...", fontWeight = FontWeight.ExtraBold)
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Get Next Meal",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(ForestHeroDeep),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("→", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodayBentoSideColumn(
    obsCount: Int,
    attentionCount: Int,
    groups: List<GroupResponse>,
    activeTodayGroup: GroupResponse?,
    activeMemberCount: Int,
    subjectToken: String,
    onNavigateSection: (AppSection) -> Unit,
    modifier: Modifier = Modifier
) {
    val circleTitle = when {
        activeTodayGroup != null -> activeTodayGroup.name
        groups.isEmpty() -> "Solo Mode"
        else -> "${groups.size} Circle${if (groups.size > 1) "s" else ""}"
    }
    val circleSubtitle = when {
        activeTodayGroup != null -> "$activeMemberCount/${activeTodayGroup.members.size} dining"
        groups.isEmpty() -> "Create or join 2+ circle"
        groups.any { it.isPlayable } -> "${groups.count { it.isPlayable }} ready • Solo active"
        else -> "Pending circle needs 2+"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShortcutBentoTile(
                kicker = "PHI Lab Vault",
                title = if (attentionCount > 0) "$attentionCount Attention" else "Blood Lab",
                subtitle = if (obsCount > 0) "$obsCount markers encrypted" else "Add ApoB / HbA1c",
                pillLabel = if (obsCount > 0) "$obsCount Markers →" else "Add Panel →",
                topColor = SageBentoTop,
                bottomColor = SageBentoBottom,
                onClick = { onNavigateSection(AppSection.BLOOD) },
                modifier = Modifier.weight(1f)
            )
            ShortcutBentoTile(
                kicker = "Shared Cooking",
                title = circleTitle,
                subtitle = circleSubtitle,
                pillLabel = "Manage →",
                topColor = AmberBentoTop,
                bottomColor = AmberBentoBottom,
                onClick = { onNavigateSection(AppSection.CIRCLE) },
                modifier = Modifier.weight(1f)
            )
        }

        // Wide Olive Bento for Insights
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(listOf(OliveBentoTop, OliveBentoBottom)))
                .clickable { onNavigateSection(AppSection.INSIGHTS) }
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = "Preventive Trajectory",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "Your Daily Insights",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "See how soluble fiber & glycemic pacing improve ApoB, HbA1c, and hs-CRP.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 16.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.94f)
                ) {
                    Text(
                        text = "Explore →",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Calm Encryption Note
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CardWhite.copy(alpha = 0.9f),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(CardBorder)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🔒 Encrypted PHI Session",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = subjectToken,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldPrimary
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Blood panels remain detached from your Google identity in Zone B.",
                    fontSize = 11.5.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun ShortcutBentoTile(
    kicker: String,
    title: String,
    subtitle: String,
    pillLabel: String,
    topColor: Color,
    bottomColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .heightIn(min = 152.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.linearGradient(listOf(topColor, bottomColor)))
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = kicker,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.94f)
            ) {
                Text(
                    text = pillLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                )
            }
        }
    }
}
