package io.sortmyplate.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.sortmyplate.model.AuthResponse
import io.sortmyplate.model.GroupResponse
import io.sortmyplate.model.SUPPORTED_CUISINE_OPTIONS
import io.sortmyplate.network.isDebugBuild
import io.sortmyplate.theme.*

@Composable
fun HouseholdView(
    user: AuthResponse,
    groups: List<GroupResponse>,
    selectedCircleGroupId: String?,
    groupActiveMemberIds: Map<String, Set<String>>,
    onSelectCircleGroup: (String) -> Unit,
    onToggleGroupMember: (groupId: String, memberId: String) -> Unit,
    onCreateGroup: (String) -> Unit,
    onJoinGroup: (String) -> Unit,
    onLeaveGroup: (String) -> Unit,
    isManagingGroup: Boolean,
    isUpdatingProfile: Boolean,
    isResettingAccount: Boolean,
    discoveredBaseUrl: String,
    discoveredEndpointCount: Int,
    networkTxCount: Int,
    hasNetworkErrors: Boolean,
    onUpdateProfile: (allergiesRaw: String, dietPreference: String, preferredCuisine: String) -> Unit,
    onOpenGuide: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenNetworkInspector: () -> Unit,
    onResetAccount: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    CircleCard(
                        groups = groups,
                        selectedCircleGroupId = selectedCircleGroupId,
                        groupActiveMemberIds = groupActiveMemberIds,
                        currentUserId = user.userId,
                        isManagingGroup = isManagingGroup,
                        onSelectCircleGroup = onSelectCircleGroup,
                        onToggleGroupMember = onToggleGroupMember,
                        onCreateGroup = onCreateGroup,
                        onJoinGroup = onJoinGroup,
                        onLeaveGroup = onLeaveGroup,
                        modifier = Modifier.weight(1.1f)
                    )
                    Column(
                        modifier = Modifier.weight(0.95f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ProfileSafeguardsCard(
                            user = user,
                            isUpdatingProfile = isUpdatingProfile,
                            onUpdateProfile = onUpdateProfile
                        )
                        VaultSessionCard(
                            user = user,
                            isResettingAccount = isResettingAccount,
                            discoveredBaseUrl = discoveredBaseUrl,
                            discoveredEndpointCount = discoveredEndpointCount,
                            networkTxCount = networkTxCount,
                            hasNetworkErrors = hasNetworkErrors,
                            onOpenGuide = onOpenGuide,
                            onReplayOnboarding = onReplayOnboarding,
                            onOpenNetworkInspector = onOpenNetworkInspector,
                            onResetAccount = onResetAccount,
                            onSignOut = onSignOut
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircleCard(
                        groups = groups,
                        selectedCircleGroupId = selectedCircleGroupId,
                        groupActiveMemberIds = groupActiveMemberIds,
                        currentUserId = user.userId,
                        isManagingGroup = isManagingGroup,
                        onSelectCircleGroup = onSelectCircleGroup,
                        onToggleGroupMember = onToggleGroupMember,
                        onCreateGroup = onCreateGroup,
                        onJoinGroup = onJoinGroup,
                        onLeaveGroup = onLeaveGroup
                    )
                    ProfileSafeguardsCard(
                        user = user,
                        isUpdatingProfile = isUpdatingProfile,
                        onUpdateProfile = onUpdateProfile
                    )
                    VaultSessionCard(
                        user = user,
                        isResettingAccount = isResettingAccount,
                        discoveredBaseUrl = discoveredBaseUrl,
                        discoveredEndpointCount = discoveredEndpointCount,
                        networkTxCount = networkTxCount,
                        hasNetworkErrors = hasNetworkErrors,
                        onOpenGuide = onOpenGuide,
                        onReplayOnboarding = onReplayOnboarding,
                        onOpenNetworkInspector = onOpenNetworkInspector,
                        onResetAccount = onResetAccount,
                        onSignOut = onSignOut
                    )
                }
            }
        }
    }
}

@Composable
private fun CircleCard(
    groups: List<GroupResponse>,
    selectedCircleGroupId: String?,
    groupActiveMemberIds: Map<String, Set<String>>,
    currentUserId: String,
    isManagingGroup: Boolean,
    onSelectCircleGroup: (String) -> Unit,
    onToggleGroupMember: (groupId: String, memberId: String) -> Unit,
    onCreateGroup: (String) -> Unit,
    onJoinGroup: (String) -> Unit,
    onLeaveGroup: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newGroupName by remember { mutableStateOf("") }
    var joinInviteCode by remember { mutableStateOf("") }
    val activeCircle = groups.firstOrNull { it.id == selectedCircleGroupId } ?: groups.firstOrNull()
    val activeMemberIds = activeCircle?.let { grp ->
        groupActiveMemberIds[grp.id] ?: grp.members.map { it.id }.toSet()
    } ?: emptySet()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardWhite,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(CardBorder)
        )
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (groups.isNotEmpty()) {
                            "SHARED DINING • ${groups.size} CIRCLE${if (groups.size == 1) "" else "S"}"
                        } else {
                            "SHARED DINING"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = activeCircle?.name ?: "Household / Flat Circles",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                }

                if (activeCircle != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SageSurface
                        ) {
                            Text(
                                text = "Code: ${activeCircle.inviteCode}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ForestHeroMid,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        TextButton(
                            onClick = { onLeaveGroup(activeCircle.id) },
                            enabled = !isManagingGroup,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Leave", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RoseRed)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newGroupName,
                    onValueChange = { newGroupName = it },
                    placeholder = { Text("New circle (e.g. Flat 4B)", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = sortMyPlateInputColors()
                )
                Button(
                    onClick = {
                        onCreateGroup(newGroupName)
                        newGroupName = ""
                    },
                    enabled = !isManagingGroup && newGroupName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestHeroDeep,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Create", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = joinInviteCode,
                    onValueChange = { joinInviteCode = it },
                    placeholder = { Text("Invite code", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = sortMyPlateInputColors()
                )
                OutlinedButton(
                    onClick = {
                        onJoinGroup(joinInviteCode)
                        joinInviteCode = ""
                    },
                    enabled = !isManagingGroup && joinInviteCode.isNotBlank(),
                    shape = RoundedCornerShape(50),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(ForestHeroMid)
                    )
                ) {
                    Text("Join", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestHeroDeep)
                }
            }

            if (groups.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    groups.forEach { grp ->
                        val selected = grp.id == activeCircle?.id
                        val playable = grp.isPlayable
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) ForestHeroDeep else CreamSurface,
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = androidx.compose.ui.graphics.SolidColor(
                                    if (selected) ForestHeroDeep else CardBorder
                                )
                            ),
                            modifier = Modifier.clickable { onSelectCircleGroup(grp.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = grp.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else TextSecondary
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = when {
                                        playable && selected -> Color.White.copy(alpha = 0.18f)
                                        playable -> EmeraldPrimary.copy(alpha = 0.14f)
                                        selected -> Color(0x59E2911D)
                                        else -> Color(0x2EE2911D)
                                    }
                                ) {
                                    Text(
                                        text = if (playable) "${grp.members.size} Active" else "1/2+ Pending",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            playable && selected -> Color(0xFFE9FAEF)
                                            playable -> Color(0xFF166037)
                                            selected -> Color(0xFFFFE3B8)
                                            else -> Color(0xFF8F5305)
                                        },
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (activeCircle != null && !activeCircle.isPlayable) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0x1AE2911D),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color(0x52E2911D))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "⏳ Pending circle (1 member): A person cannot be alone in a group. Share invite code ${activeCircle.inviteCode} so a 2nd person can join before planning group meals.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF7C4704),
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Text(
                text = "Check who is eating together (at least 2 members per active circle) — pick Solo Mode or any active circle upfront on Today:",
                fontSize = 12.sp,
                color = TextSecondary,
                lineHeight = 17.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (activeCircle == null || activeCircle.members.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CreamSurface,
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(CardBorder)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No circle joined yet — currently planning meals in Solo Mode.",
                        fontSize = 12.5.sp,
                        color = TextMuted,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                val circlePlayable = activeCircle.isPlayable
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeCircle.members.forEach { member ->
                        val isChecked = activeMemberIds.contains(member.id)
                        val isYou = member.id == currentUserId

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isChecked) SageSurface else CreamSurface,
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = androidx.compose.ui.graphics.SolidColor(
                                    if (isChecked) EmeraldPrimary.copy(alpha = 0.55f) else CardBorder
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = circlePlayable) {
                                    onToggleGroupMember(activeCircle.id, member.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(ForestHeroDeep)
                                            .border(1.5.dp, EmeraldPrimary, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = member.fullName.take(1).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 13.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = member.fullName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            if (isYou) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "(You)",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = EmeraldPrimary
                                                )
                                            }
                                        }
                                        if (member.allergies.isNotEmpty()) {
                                            Text(
                                                text = "Allergy: ${member.allergies.joinToString(", ")}",
                                                fontSize = 11.sp,
                                                color = RoseRed
                                            )
                                        } else {
                                            Text(
                                                text = member.email,
                                                fontSize = 11.sp,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                }

                                Checkbox(
                                    checked = isChecked,
                                    enabled = circlePlayable,
                                    onCheckedChange = {
                                        onToggleGroupMember(activeCircle.id, member.id)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = ForestHeroDeep,
                                        checkmarkColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileSafeguardsCard(
    user: AuthResponse,
    isUpdatingProfile: Boolean,
    onUpdateProfile: (allergiesRaw: String, dietPreference: String, preferredCuisine: String) -> Unit
) {
    var dietPreference by remember(user.subjectToken, user.dietPreference) {
        mutableStateOf(user.dietPreference.ifBlank { "omnivore" })
    }
    var preferredCuisine by remember(user.subjectToken, user.preferredCuisine) {
        mutableStateOf(user.preferredCuisine.ifBlank { "any" }.lowercase())
    }
    var allergiesText by remember(user.subjectToken, user.allergies) {
        mutableStateOf(user.allergies.joinToString(", "))
    }
    val dietOptions = listOf(
        "omnivore" to "Omnivore",
        "pescatarian" to "Pescatarian",
        "vegetarian" to "Vegetarian",
        "vegan" to "Vegan"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardWhite,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(CardBorder)
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(ForestHeroDeep)
                        .border(2.dp, EmeraldPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = user.fullName.take(1).uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.fullName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = user.email,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Text(
                text = "DIETARY PREFERENCE",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 0.8.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                dietOptions.forEach { (key, label) ->
                    val selected = dietPreference.equals(key, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { dietPreference = key },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestHeroDeep,
                            selectedLabelColor = Color.White,
                            containerColor = CreamSurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = if (selected) ForestHeroDeep else CardBorder
                        )
                    )
                }
            }

            Text(
                text = "PREFERRED CUISINE",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 0.8.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SUPPORTED_CUISINE_OPTIONS.forEach { (cuisineKey, label) ->
                    val selected = preferredCuisine.equals(cuisineKey, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { preferredCuisine = cuisineKey },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ForestHeroDeep,
                            selectedLabelColor = Color.White,
                            containerColor = CreamSurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = if (selected) ForestHeroDeep else CardBorder
                        )
                    )
                }
            }

            OutlinedTextField(
                value = allergiesText,
                onValueChange = { allergiesText = it },
                label = { Text("Strict Allergen Guardrails (comma-separated)") },
                placeholder = { Text("peanuts, shellfish, dairy") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = sortMyPlateInputColors()
            )

            Button(
                onClick = { onUpdateProfile(allergiesText, dietPreference, preferredCuisine) },
                enabled = !isUpdatingProfile,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SageSurface,
                    contentColor = ForestHeroDeep
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isUpdatingProfile) "Saving Safeguards..." else "Save Dietary Safeguards",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun VaultSessionCard(
    user: AuthResponse,
    isResettingAccount: Boolean,
    discoveredBaseUrl: String,
    discoveredEndpointCount: Int,
    networkTxCount: Int,
    hasNetworkErrors: Boolean,
    onOpenGuide: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onOpenNetworkInspector: () -> Unit,
    onResetAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val showDebugNetwork = isDebugBuild()
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    if (showResetConfirmDialog) {
        ResetAccountConfirmationDialog(
            onConfirm = {
                showResetConfirmDialog = false
                onResetAccount()
            },
            onDismiss = { showResetConfirmDialog = false }
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardWhite,
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(CardBorder)
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "ZERO-TRUST PHI VAULT",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary,
                letterSpacing = 0.8.sp
            )
            Text(
                text = "Your Google identity stays in Zone A while blood markers remain encrypted in Zone B via AES-256-GCM.",
                fontSize = 12.5.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CreamSurface,
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(CardBorder)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VaultStatRow(label = "Decoupled Subject Token", value = user.subjectToken)
                    VaultStatRow(label = "Discovered Backend", value = discoveredBaseUrl)
                    VaultStatRow(label = "Session Endpoints", value = "$discoveredEndpointCount verified")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenGuide,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Safety Guide", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestHeroDeep)
                }
                OutlinedButton(
                    onClick = onReplayOnboarding,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Welcome Tour", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestHeroDeep)
                }
            }

            if (showDebugNetwork) {
                val netAccent = if (hasNetworkErrors) RoseRed else EmeraldPrimary
                OutlinedButton(
                    onClick = onOpenNetworkInspector,
                    shape = RoundedCornerShape(50),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(netAccent.copy(alpha = 0.45f))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Network Inspector ($networkTxCount)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = netAccent
                    )
                }
            }

            OutlinedButton(
                onClick = { showResetConfirmDialog = true },
                enabled = !isResettingAccount,
                shape = RoundedCornerShape(50),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(RoseRed.copy(alpha = 0.4f))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isResettingAccount) "Resetting Account..." else "Reset Account (Fresh Start)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoseRed
                )
            }

            TextButton(
                onClick = onSignOut,
                enabled = !isResettingAccount,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Sign Out", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = RoseRed)
            }
        }
    }
}

@Composable
private fun ResetAccountConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp),
            shape = RoundedCornerShape(28.dp),
            color = CardWhite,
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(CardBorder)
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = RoundedCornerShape(50), color = RoseRed.copy(alpha = 0.12f)) {
                    Text(
                        text = "FRESH START • ACCOUNT RESET",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoseRed,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Reset account for a fresh start?",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )

                Text(
                    text = "Your Google account stays connected while SortMyPlate clears saved data so you can begin clean:",
                    fontSize = 12.5.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CreamSurface,
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(CardBorder)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🩸 Deletes all Zone B encrypted blood panels & rotates a fresh subject token.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )
                        Text(
                            text = "👥 Leaves joined household circles & deletes empty owned circles.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )
                        Text(
                            text = "🍽️ Restores diet to Omnivore, cuisine to Any, clears allergies & daily meal quotas, and restarts welcome tour.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onConfirm,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoseRed,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Confirm Fresh Start", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 11.5.sp, color = TextMuted)
        Text(text = value, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}
