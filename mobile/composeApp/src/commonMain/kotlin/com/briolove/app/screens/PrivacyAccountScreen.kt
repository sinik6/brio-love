package com.briolove.app.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioPhaseColors
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioSurfaces
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.theme.ThemeMode
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.AuraKicker
import com.briolove.app.ui.AuraScreenTopBar
import com.briolove.app.ui.AuraSettingsRow
import com.briolove.app.ui.AuraSoftToggle
import com.briolove.app.ui.AvatarCustomizerSheet
import com.briolove.app.ui.BrioAbstractCoverCanvas
import com.briolove.app.ui.BrioAvatarCanvas
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.app.ui.rememberImagePicker
import com.briolove.shared.importer.ImportMergePolicy
import com.briolove.shared.prediction.CyclePredictor
import kotlinx.coroutines.launch

/**
 * Aba primária "Casal" — Nosso Espaço & Conta.
 * Reúne capa e avatares do casal, acesso direto ao Nosso cantinho,
 * permissões, avisos discretos, preferências clínicas da titular e conta.
 */
@Composable
fun PrivacyAccountScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    var confirmDeletionStep by remember { mutableStateOf(false) }
    var editingAvatarRole by remember { mutableStateOf<String?>(null) }
    val isPartner = controller.activeRole == "parceiro"
    val coralText = if (controller.darkThemeEnabled) BrioPalette.NightCoral else BrioPalette.AccentCoralInk
    val amberText = if (controller.darkThemeEnabled) BrioPalette.NightAmber else BrioPalette.AccentAmberInk

    val pickCoverPhoto = rememberImagePicker { bmp ->
        if (bmp != null) controller.updateCoupleCoverPhoto(bmp)
    }
    val pickAvatarPhoto = rememberImagePicker { bmp ->
        if (bmp != null) {
            if (editingAvatarRole == "parceiro") controller.updatePartnerPhoto(bmp)
            else controller.updateTitularPhoto(bmp)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .auraAmbientBackground(),
    ) {
        AuraScreenTopBar(
            title = "Nosso Espaço & Conta",
            onBack = null,
            titleSizeSp = 20f,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth(),
        ) {
            PremiumCard(
                controller = controller,
                onEditAvatar = { role -> editingAvatarRole = role },
                onPickCover = pickCoverPhoto,
                onClearCover = { controller.updateCoupleCoverPhoto(null) },
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
            ) {
                listOf(
                    "none" to "Capa escura",
                    "ondas" to "Ondas",
                    "coracoes" to "Corações",
                    "botanico" to "Folhas",
                    "formas" to "Formas",
                ).forEach { (key, label) ->
                    val on = controller.coupleCoverPhoto == null && controller.coupleCoverPreset == key
                    val activeBg = LocalBrioPhaseColors.current.primary
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (on) activeBg else LocalBrioSurfaces.current.surfaceChip)
                            .clickable(role = Role.Button) { controller.updateCoupleCoverPreset(key) }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = label,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (on) LocalBrioPhaseColors.current.onPrimary else LocalBrioSurfaces.current.inkPrimary,
                        )
                    }
                }
            }

            // Entrada direta para CoupleConnectionScreen (AC-05)
            AuraEditorialCard(
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            ) {
                Text(
                    text = "Nosso cantinho & carinhos",
                    fontFamily = LocalBrioSerif.current,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = "Mande uma cutucada carinhosa ou compartilhe uma foto só entre vocês",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 3.dp, bottom = 12.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    FilledPill(
                        label = "Mandar um carinho",
                        background = BrioPalette.AccentCoral,
                        onClick = { controller.activeOverlay = AppOverlay.PARTNER_NUDGES },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedPill(
                        label = "Abrir nosso chat",
                        textColor = coralText,
                        onClick = { controller.activeOverlay = AppOverlay.COUPLE_CHAT },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            AuraKicker(
                text = "Casal, privacidade & conta",
                modifier = Modifier.padding(start = 18.dp, bottom = 6.dp),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(BrioPalette.SurfaceCard)
                    .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(18.dp)),
            ) {
                AuraSettingsRow(
                    label = "Conexão e permissões do casal",
                    onClick = { controller.activeOverlay = AppOverlay.COUPLE_PERMISSIONS },
                )

                DiscreetAlertsRow(
                    checked = controller.discreetNotificationsEnabled,
                    onToggle = { controller.setDiscreetMode(it) },
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Aparência do app",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LocalBrioSurfaces.current.inkPrimary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val options = listOf(
                            ThemeMode.SYSTEM to "Sistema",
                            ThemeMode.LIGHT to "Claro",
                            ThemeMode.DARK to "Escuro",
                        )
                        options.forEach { (mode, label) ->
                            val isSelected = controller.themeMode == mode
                            val phase = LocalBrioPhaseColors.current
                            val surfaces = LocalBrioSurfaces.current
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) phase.primary else surfaces.surfaceChip)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) phase.primary else surfaces.borderHairline,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .semantics {
                                        role = Role.RadioButton
                                        selected = isSelected
                                        contentDescription = "Tema $label"
                                    }
                                    .clickable { controller.setThemeMode(mode) },
                            ) {
                                Text(
                                    text = label,
                                    fontFamily = LocalBrioUi.current,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) phase.onPrimary else surfaces.inkPrimary,
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(LocalBrioSurfaces.current.divider),
                    )
                }

                AuraSettingsRow(
                    label = "Diagnóstico visual (WCAG)",
                    onClick = { controller.themeInspectorOpen = true },
                    trailing = {
                        Text(
                            text = "Inspetor",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LocalBrioSurfaces.current.inkMuted,
                        )
                    },
                )

                if (!isPartner) {
                    AuraSettingsRow(
                        label = "Contraceptivo hormonal",
                        onClick = { controller.setHormonalContraceptive(!controller.hormonalSuppressed) },
                        trailing = {
                            AuraSoftToggle(
                                checked = controller.hormonalSuppressed,
                                onCheckedChange = { controller.setHormonalContraceptive(it) },
                            )
                        },
                    )
                    AuraSettingsRow(
                        label = "Exportar resumo do ciclo",
                        onClick = { scope.launch { controller.exportClinicalReport("json") } },
                    )
                }

                AuraSettingsRow(
                    label = "Cuidado clínico, privacidade e ajuda",
                    onClick = { controller.activeOverlay = AppOverlay.CLINICAL_HELP },
                    divider = false,
                )
            }

            if (!isPartner) {
                controller.lastExportSummary?.let { summary ->
                    Text(
                        text = summary,
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = BrioPalette.InkMuted,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    )
                }
            }

            if (editingAvatarRole != null) {
                val isTitularAvatar = editingAvatarRole == "titular"
                val titularLabel = controller.userName.ifBlank { "Meu ciclo" }
                AvatarCustomizerSheet(
                    title = if (isTitularAvatar) "Personalizar avatar · $titularLabel" else "Personalizar avatar · Meu par",
                    initialConfig = if (isTitularAvatar) controller.titularAvatar else controller.partnerAvatar,
                    customPhoto = if (isTitularAvatar) controller.titularPhoto else controller.partnerPhoto,
                    onPickPhoto = pickAvatarPhoto,
                    onClearPhoto = {
                        if (isTitularAvatar) controller.updateTitularPhoto(null)
                        else controller.updatePartnerPhoto(null)
                    },
                    onSave = { updated ->
                        if (isTitularAvatar) controller.updateTitularAvatar(updated)
                        else controller.updatePartnerAvatar(updated)
                    },
                    onDismiss = { editingAvatarRole = null },
                )
            }

            if (!isPartner) {
                val sampleFloJson = """
                    {
                      "cycles": [
                        {"start_date": "2026-09-01", "end_date": "2026-09-05", "flow": "medium"},
                        {"start_date": "2026-10-02", "end_date": "2026-10-06", "flow": "heavy"},
                        {"start_date": "2026-11-02", "end_date": "2026-11-06", "flow": "medium"}
                      ],
                      "point_events": [
                        {"date": "2026-11-02", "moods": ["sensitive"], "symptoms": ["cramps"]},
                        {"date": "2026-11-16", "symptoms": ["horny"], "sex": true, "orgasms": 3}
                      ]
                    }
                """.trimIndent()
                var mergePolicy by remember { mutableStateOf(ImportMergePolicy.SKIP_EXISTING) }
                val pending = controller.pendingImportBundle
                val importErr = controller.importError
                val lastRes = controller.lastImportResult

                Spacer(modifier = Modifier.height(14.dp))

                AuraEditorialCard(
                    contentPadding = PaddingValues(15.dp),
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                ) {
                    Text(
                        text = "Importar histórico (Flo)",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrioPalette.InkDark,
                    )
                    Text(
                        text = "No Flo: Configurações → Privacidade → Baixar dados (JSON).",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        color = BrioPalette.InkMuted,
                        modifier = Modifier.padding(top = 3.dp, bottom = 10.dp),
                    )
                    if (pending == null) {
                        OutlinedPill(
                            label = "Importar exemplo do Flo (JSON)",
                            textColor = coralText,
                            onClick = { controller.previewHistoryImport("flo_export.json", sampleFloJson) },
                        )
                    } else {
                        Text(
                            text = "Encontrados: ${pending.preview.cyclesFound} ciclos · ${pending.preview.dailyLogsFound} diários · ${pending.preview.intimacyEventsFound} relações",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrioPalette.InkDark,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 10.dp),
                        ) {
                            val skipOn = mergePolicy == ImportMergePolicy.SKIP_EXISTING
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (skipOn) BrioPalette.AccentCoral else BrioPalette.ChipWarmBg)
                                    .clickable(role = Role.Button) { mergePolicy = ImportMergePolicy.SKIP_EXISTING }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = "Manter existentes",
                                    fontFamily = LocalBrioUi.current,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (skipOn) LocalBrioPhaseColors.current.onPrimary else LocalBrioSurfaces.current.inkPrimary,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (!skipOn) BrioPalette.AccentCoral else BrioPalette.ChipWarmBg)
                                    .clickable(role = Role.Button) { mergePolicy = ImportMergePolicy.OVERWRITE_EXISTING }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = "Substituir",
                                    fontFamily = LocalBrioUi.current,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (!skipOn) LocalBrioPhaseColors.current.onPrimary else LocalBrioSurfaces.current.inkPrimary,
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            FilledPill(
                                label = "Confirmar importação",
                                background = BrioPalette.AccentCoral,
                                onClick = { controller.confirmHistoryImport(mergePolicy) },
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedPill(
                                label = "Cancelar",
                                textColor = coralText,
                                onClick = { controller.clearPendingImport() },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    if (importErr != null) {
                        Text(
                            text = importErr,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            color = coralText,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    if (lastRes != null) {
                        Text(
                            text = "Concluído: ${lastRes.importedCycles} ciclos, ${lastRes.importedLogs} diários e ${lastRes.importedIntimacy} relações.",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = amberText,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }

            // Exclusão definitiva em duas etapas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 24.dp),
            ) {
                Text(
                    text = "Apagar dados da conta",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = coralText,
                )
                Text(
                    text = "Remove irreversivelmente sua conta, todos os registros locais e remotos e encerra a conexão do casal.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 3.dp, bottom = 10.dp),
                )
                if (!confirmDeletionStep) {
                    OutlinedPill(
                        label = "Solicitar exclusão total da conta",
                        textColor = coralText,
                        onClick = { confirmDeletionStep = true },
                    )
                } else {
                    Text(
                        text = "Esta ação não pode ser desfeita. Confirme somente se deseja apagar todos os dados.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = coralText,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                    FilledPill(
                        label = "Confirmar exclusão permanente",
                        background = BrioPalette.AccentCoral,
                        onClick = {
                            confirmDeletionStep = false
                            scope.launch { controller.deleteAccountPermanently() }
                        },
                    )
                    Box(modifier = Modifier.height(8.dp))
                    OutlinedPill(
                        label = "Cancelar",
                        textColor = coralText,
                        onClick = { confirmDeletionStep = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscreetAlertsRow(
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button) { onToggle(!checked) },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 13.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
            ) {
                Text(
                    text = "Avisos discretos na tela",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = "Protege a intimidade de vocês ocultando palavras íntimas nos alertas.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    lineHeight = 14.5.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            AuraSoftToggle(
                checked = checked,
                onCheckedChange = onToggle,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(LocalBrioSurfaces.current.divider),
        )
    }
}

@Composable
private fun PremiumCard(
    controller: BrioAppController,
    onEditAvatar: (String) -> Unit,
    onPickCover: () -> Unit,
    onClearCover: () -> Unit,
) {
    val coverBmp = controller.coupleCoverPhoto
    val coverPreset = controller.coupleCoverPreset
    val hasLightCover = coverBmp == null && coverPreset != "none" && coverPreset != "custom"
    val titularLabel = controller.userName.ifBlank { "Meu ciclo" }
    val primaryTextColor = if (hasLightCover) Color(0xFF18181B) else Color(0xFFF4F1EA) // color-allow: overlay capa do casal
    val secondaryTextColor = if (hasLightCover) Color(0xFF4B4540) else Color(0xFFD0CCC2) // color-allow: overlay capa do casal
    val avatarTileBg = if (hasLightCover) Color(0xCCFFFFFF) else Color(0x66161412) // color-allow: overlay capa do casal
    val avatarTileBorder = if (hasLightCover) Color(0x2418181B) else Color(0x38FFFFFF) // color-allow: overlay capa do casal

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF262820), Color(0xFF171814)))) // color-allow: capa escura do casal
            .drawBehind {
                if (coverBmp == null && !hasLightCover) {
                    val box = 140.dp.toPx()
                    val s = box / 120f
                    val ox = size.width - box - 8.dp.toPx()
                    val oy = (-14).dp.toPx()
                    fun x(v: Float) = ox + v * s
                    fun y(v: Float) = oy + v * s
                    val leaf = Path().apply {
                        moveTo(x(98f), y(14f))
                        cubicTo(x(74f), y(14f), x(44f), y(30f), x(26f), y(54f))
                        cubicTo(x(14f), y(70f), x(10f), y(90f), x(10f), y(106f))
                        lineTo(x(24f), y(96f))
                        cubicTo(x(44f), y(94f), x(66f), y(86f), x(82f), y(70f))
                        cubicTo(x(98f), y(54f), x(104f), y(30f), x(98f), y(14f))
                        close()
                    }
                    drawPath(leaf, color = Color(0x1AFFFFFF)) // color-allow: textura capa do casal
                }
            },
    ) {
        if (coverBmp != null) {
            Image(
                bitmap = coverBmp,
                contentDescription = "Foto de capa",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(listOf(Color(0x66161412), Color(0xCC161412)))), // color-allow: scrim foto capa do casal
            )
        } else if (hasLightCover) {
            BrioAbstractCoverCanvas(
                presetKey = coverPreset,
                modifier = Modifier.matchParentSize(),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = controller.userEmail.ifBlank { "Ciclo a Dois · Perfil do casal" },
                        fontFamily = LocalBrioUi.current,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Toque em qualquer avatar para personalizar",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        color = secondaryTextColor,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.linearGradient(listOf(BrioPalette.AccentCoral, BrioPalette.AccentAmber)))
                        .padding(horizontal = 11.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "Nosso Espaço",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF161412), // color-allow: badge sobre capa do casal
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(avatarTileBg)
                        .border(1.dp, avatarTileBorder, RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) { onEditAvatar("titular") }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    BrioAvatarCanvas(
                        config = controller.titularAvatar,
                        size = 44.dp,
                        customPhoto = controller.titularPhoto,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titularLabel,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Personalizar",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 10.5.sp,
                            color = secondaryTextColor,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(avatarTileBg)
                        .border(1.dp, avatarTileBorder, RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) { onEditAvatar("parceiro") }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    BrioAvatarCanvas(
                        config = controller.partnerAvatar,
                        size = 44.dp,
                        customPhoto = controller.partnerPhoto,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Meu par",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Personalizar",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 10.5.sp,
                            color = secondaryTextColor,
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color(0xB32B2D24)) // color-allow: pill sobre foto capa do casal
                        .border(1.dp, Color(0x804A4D40), RoundedCornerShape(999.dp)) // color-allow: pill sobre foto capa do casal
                        .clickable(role = Role.Button, onClick = onPickCover)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = if (coverBmp == null) "Foto de capa" else "Trocar capa",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFF4F1EA), // color-allow: pill sobre foto capa do casal
                    )
                }
                if (coverBmp != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0x99161412)) // color-allow: pill sobre foto capa do casal
                            .clickable(role = Role.Button, onClick = onClearCover)
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "Remover",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFD0CCC2), // color-allow: pill sobre foto capa do casal
                        )
                    }
                }
            }
        }
    }
}

/**
 * Overlay dedicado de Cuidado Clínico, Privacidade e Ajuda (`AppOverlay.CLINICAL_HELP`).
 */
@Composable
fun ClinicalHelpScreen(controller: BrioAppController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .auraAmbientBackground(),
    ) {
        AuraScreenTopBar(
            title = "Cuidado & Ajuda",
            onBack = { controller.handleBackPress() },
            titleSizeSp = 19f,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        ) {
            AuraEditorialCard {
                Text(
                    text = "Saúde e aviso importante",
                    fontFamily = LocalBrioSerif.current,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = CyclePredictor.FERTILITY_DISCLAIMER,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Text(
                    text = "Em caso de dores intensas que atrapalhem a rotina, sangramentos fora do esperado ou ciclos persistentemente irregulares, procure sempre orientação de sua ginecologista.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            AuraEditorialCard {
                Text(
                    text = "Privacidade no Nosso Espaço",
                    fontFamily = LocalBrioSerif.current,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = "Tudo começa privado por padrão. Você escolhe com calma cada categoria que deseja dividir com seu par, e qualquer mudança ou revogação acontece de forma silenciosa, sem avisos constrangedores.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Text(
                    text = "Precisa de um respiro? O Modo Pausa congela o compartilhamento em tempo real sem apagar a conexão de vocês. Além disso, todos os dados da conta podem ser apagados definitivamente a qualquer momento.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            AuraEditorialCard {
                Text(
                    text = "Como funcionam os mimos e sinais",
                    fontFamily = LocalBrioSerif.current,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = "Na tela Hoje, os rituais a dois ajudam vocês a combinar pequenos gestos de cuidado conforme a energia de cada fase — como um chá quentinho, um abraço sem pressa ou um momento de descanso.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Text(
                    text = "No Nosso cantinho, vocês podem trocar cutucadas carinhosas e guardar fotos especiais só entre os dois, com avisos discretos na tela para proteger a intimidade do casal.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.5.sp,
                    lineHeight = 16.5.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun OutlinedPill(
    label: String,
    textColor: Color = BrioPalette.AccentCoralInk,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, LocalBrioSurfaces.current.alertError.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
            .iosSpringPress()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FilledPill(
    label: String,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .iosSpringPress()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = LocalBrioPhaseColors.current.onPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
