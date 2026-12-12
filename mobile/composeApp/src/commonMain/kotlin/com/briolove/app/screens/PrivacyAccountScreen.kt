package com.briolove.app.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.briolove.app.state.AppOverlay
import com.briolove.app.state.AppPrimaryTab
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.theme.LocalBrioSerif
import com.briolove.app.theme.LocalBrioUi
import com.briolove.app.ui.AuraChevronRight
import com.briolove.app.ui.AuraCloseIcon
import com.briolove.app.ui.AuraEditorialCard
import com.briolove.app.ui.AuraGoalPill
import com.briolove.app.ui.AuraKicker
import com.briolove.app.ui.AuraPersonIcon
import com.briolove.app.ui.AuraRoundIconButton
import com.briolove.app.ui.AuraSettingsRow
import com.briolove.app.ui.AuraSoftToggle
import com.briolove.app.ui.AuraTopBar
import com.briolove.app.ui.AvatarCustomizerSheet
import com.briolove.app.ui.BrioAbstractCoverCanvas
import com.briolove.app.ui.BrioAvatarCanvas
import com.briolove.app.ui.auraAmbientBackground
import com.briolove.app.ui.iosSpringPress
import com.briolove.app.ui.rememberImagePicker
import com.briolove.shared.importer.ImportMergePolicy
import kotlinx.coroutines.launch

/**
 * Artboard 06 — Perfil, gestação & configurações.
 * Mantém todos os controles reais (modo discreto, contraceptivo, PIN, LGPD)
 * numa seção secundária abaixo das seis linhas editoriais do artboard.
 */
@Composable
fun PrivacyAccountScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    var confirmDeletionStep by remember { mutableStateOf(false) }
    var editingAvatarRole by remember { mutableStateOf<String?>(null) }
    val goal = controller.goalMode
    val pickCoverPhoto = rememberImagePicker { bmp -> if (bmp != null) controller.updateCoupleCoverPhoto(bmp) }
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
        AuraTopBar(
            left = {
                AuraRoundIconButton(desc = "Fechar", onClick = { controller.activeTab = AppPrimaryTab.TODAY }) {
                    AuraCloseIcon(size = 17.dp)
                }
            },
            center = {
                Text(
                    text = "Configurações",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth(),
        ) {
            PremiumCard(
                controller = controller,
                onAvatarClick = {
                    editingAvatarRole = if (controller.activeRole == "parceiro") "parceiro" else "titular"
                },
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
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (on) Color(0xFF18181B) else Color(0xFFF3ECE2))
                            .clickable { controller.updateCoupleCoverPreset(key) }
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = label,
                            fontFamily = LocalBrioUi.current,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (on) Color.White else BrioPalette.InkDark,
                        )
                    }
                }
            }

            Text(
                text = "Minha meta:",
                fontFamily = LocalBrioUi.current,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = BrioPalette.InkDark,
                modifier = Modifier.padding(start = 18.dp, end = 18.dp, bottom = 10.dp),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
            ) {
                AuraGoalPill("Acompanhar meu ciclo", goal == "cycle", { controller.goalMode = "cycle" })
                AuraGoalPill("Engravidar", goal == "conceive", { controller.goalMode = "conceive" })
                AuraGoalPill("Acompanhar gravidez", goal == "pregnancy", { controller.goalMode = "pregnancy" })
            }

            if (goal == "pregnancy") {
                AuraEditorialCard(
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFFFFF5EC), Color(0xFFFBE2D2))),
                            RoundedCornerShape(22.dp),
                        ),
                ) {
                    Text(
                        text = "MODO GESTAÇÃO ATIVO",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = Color(0xFF9A5D44),
                    )
                    Text(
                        text = "11 semanas · 1 dia",
                        fontFamily = LocalBrioSerif.current,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF5A3121),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    Text(
                        text = "O painel Hoje agora exibe o acompanhamento semanal da gestação.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = Color(0xFF7E4F3B),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            // Linhas exatas do artboard 06 — border-top + hairline por linha
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0x148A663A)),
                )
                AuraSettingsRow("Gráficos e relatórios", onClick = {
                    controller.activeOverlay = AppOverlay.HORMONES_REPORT
                })
                AuraSettingsRow("Ciclo e ovulação", onClick = {
                    controller.activeTab = AppPrimaryTab.CALENDAR
                })
                AuraSettingsRow(
                    label = "Preferências de tema",
                    onClick = { controller.darkThemeEnabled = !controller.darkThemeEnabled },
                    trailing = {
                        Text(
                            text = if (controller.darkThemeEnabled) "Escuro" else "Creme",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrioPalette.InkMuted,
                        )
                    },
                )
                AuraSettingsRow(
                    label = "Código de acesso",
                    onClick = { controller.setPinLock(!controller.pinLockEnabled) },
                    trailing = { AuraSoftToggle(controller.pinLockEnabled, { controller.setPinLock(it) }) },
                )
                AuraSettingsRow(
                    label = "Lembretes",
                    onClick = { controller.setDiscreetMode(!controller.discreetNotificationsEnabled) },
                    trailing = {
                        AuraSoftToggle(controller.discreetNotificationsEnabled, { controller.setDiscreetMode(it) })
                    },
                )
                AuraSettingsRow("Ajuda", onClick = {
                    controller.activeOverlay = AppOverlay.COUPLE_PERMISSIONS
                })
            }

            // Seção funcional extra (privacidade, casal, LGPD)
            Box(modifier = Modifier.height(18.dp))
            AuraKicker("Privacidade & dados", modifier = Modifier.padding(start = 18.dp, bottom = 6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(1.dp, BrioPalette.CardHairline, RoundedCornerShape(18.dp)),
            ) {
                AuraSettingsRow("Privacidade do casal", onClick = {
                    controller.activeOverlay = AppOverlay.COUPLE_PERMISSIONS
                })
                AuraSettingsRow("Relações e intimidade", onClick = {
                    controller.activeOverlay = AppOverlay.INTIMACY
                })
                AuraSettingsRow("Diário completo", onClick = {
                    controller.activeOverlay = AppOverlay.DAILY_LOG
                })
                AuraSettingsRow(
                    label = "Contraceptivo hormonal",
                    onClick = { controller.setHormonalContraceptive(!controller.hormonalSuppressed) },
                    trailing = {
                        AuraSoftToggle(controller.hormonalSuppressed, { controller.setHormonalContraceptive(it) })
                    },
                )
                AuraSettingsRow(
                    label = "Exportar resumo do ciclo",
                    onClick = { scope.launch { controller.exportClinicalReport("json") } },
                    divider = false,
                )
            }

            controller.lastExportSummary?.let { summary ->
                Text(
                    text = summary,
                    fontFamily = LocalBrioUi.current,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                )
            }

            AuraEditorialCard(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(15.dp),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            ) {
                Text(
                    text = "Avatares do Casal",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.InkDark,
                )
                Text(
                    text = "Toque em um avatar para personalizar cabelo, expressão e estilo.",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 11.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 2.dp, bottom = 10.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF9F4EE))
                            .clickable { editingAvatarRole = "titular" }
                            .padding(vertical = 10.dp),
                    ) {
                        BrioAvatarCanvas(config = controller.titularAvatar, size = 60.dp, customPhoto = controller.titularPhoto)
                        Text(
                            text = "Ela (Titular)",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrioPalette.InkDark,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF9F4EE))
                            .clickable { editingAvatarRole = "parceiro" }
                            .padding(vertical = 10.dp),
                    ) {
                        BrioAvatarCanvas(config = controller.partnerAvatar, size = 60.dp, customPhoto = controller.partnerPhoto)
                        Text(
                            text = "Ele (Parceiro)",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrioPalette.InkDark,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }

            if (editingAvatarRole != null) {
                val isTitular = editingAvatarRole == "titular"
                AvatarCustomizerSheet(
                    title = if (isTitular) "Personalizar seu avatar" else "Personalizar avatar do parceiro",
                    initialConfig = if (isTitular) controller.titularAvatar else controller.partnerAvatar,
                    customPhoto = if (isTitular) controller.titularPhoto else controller.partnerPhoto,
                    onPickPhoto = pickAvatarPhoto,
                    onClearPhoto = {
                        if (isTitular) controller.updateTitularPhoto(null)
                        else controller.updatePartnerPhoto(null)
                    },
                    onSave = { updated ->
                        if (isTitular) controller.updateTitularAvatar(updated)
                        else controller.updatePartnerAvatar(updated)
                    },
                    onDismiss = { editingAvatarRole = null },
                )
            }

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

            AuraEditorialCard(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(15.dp),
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
                        modifier = Modifier.padding(bottom = 8.dp),
                    ) {
                        val skipOn = mergePolicy == ImportMergePolicy.SKIP_EXISTING
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (skipOn) BrioPalette.AccentCoral else Color(0xFFF3ECE2))
                                .clickable { mergePolicy = ImportMergePolicy.SKIP_EXISTING }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "Manter existentes",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (skipOn) Color.White else BrioPalette.InkDark,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (!skipOn) BrioPalette.AccentCoral else Color(0xFFF3ECE2))
                                .clickable { mergePolicy = ImportMergePolicy.OVERWRITE_EXISTING }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "Substituir",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (!skipOn) Color.White else BrioPalette.InkDark,
                            )
                        }
                    }
                    FilledPill(
                        label = "Confirmar importação",
                        background = BrioPalette.AccentCoral,
                        onClick = { controller.confirmHistoryImport(mergePolicy) },
                    )
                }
                if (importErr != null) {
                    Text(
                        text = importErr,
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        color = BrioPalette.AccentCoralInk,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                if (lastRes != null) {
                    Text(
                        text = "Concluído: ${lastRes.importedCycles} ciclos, ${lastRes.importedLogs} diários e ${lastRes.importedIntimacy} relações.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrioPalette.AccentAmberInk,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }

            // Exclusão definitiva em duas etapas (CA10 / LGPD)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 22.dp),
            ) {
                Text(
                    text = "Apagar dados da conta",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrioPalette.AccentCoralInk,
                )
                Text(
                    text = "Remove irreversivelmente sua conta, todos os registros locais e remotos e encerra o vínculo do casal (CA10).",
                    fontFamily = LocalBrioUi.current,
                    fontSize = 10.5.sp,
                    lineHeight = 15.sp,
                    color = BrioPalette.InkMuted,
                    modifier = Modifier.padding(top = 3.dp, bottom = 10.dp),
                )
                if (!confirmDeletionStep) {
                    OutlinedPill(
                        label = "Solicitar exclusão total da conta",
                        onClick = { confirmDeletionStep = true },
                    )
                } else {
                    Text(
                        text = "Esta ação não pode ser desfeita. Confirme somente se deseja apagar todos os dados.",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp,
                        color = BrioPalette.AccentCoralInk,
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
                        onClick = { confirmDeletionStep = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumCard(
    controller: BrioAppController,
    onAvatarClick: () -> Unit,
    onPickCover: () -> Unit,
    onClearCover: () -> Unit,
) {
    val coverBmp = controller.coupleCoverPhoto
    val coverPreset = controller.coupleCoverPreset
    val hasLightCover = coverBmp == null && coverPreset != "none" && coverPreset != "custom"
    val isPartner = controller.activeRole == "parceiro"
    val activeAvatar = if (isPartner) controller.partnerAvatar else controller.titularAvatar
    val activePhoto = if (isPartner) controller.partnerPhoto else controller.titularPhoto

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 10.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF262820), Color(0xFF171814))))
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
                    drawPath(leaf, color = Color(0x1AFFFFFF))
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
                    .background(Brush.verticalGradient(listOf(Color(0x66161412), Color(0xCC161412)))),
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(modifier = Modifier.clickable(onClick = onAvatarClick)) {
                    BrioAvatarCanvas(
                        config = activeAvatar,
                        size = 48.dp,
                        customPhoto = activePhoto,
                    )
                }
                Column {
                    Text(
                        text = controller.userEmail.ifEmpty { "Ana · Titular" },
                        fontFamily = LocalBrioUi.current,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (hasLightCover) Color(0xFF18181B) else Color(0xFFF4F1EA),
                        maxLines = 1,
                    )
                    Text(
                        text = "Toque no avatar para editar",
                        fontFamily = LocalBrioUi.current,
                        fontSize = 11.sp,
                        color = if (hasLightCover) Color(0xFF4B4540) else Color(0xFFD0CCC2),
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clickable(onClick = onAvatarClick),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xB32B2D24))
                            .border(1.dp, Color(0x804A4D40), RoundedCornerShape(999.dp))
                            .clickable(onClick = onPickCover)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = if (coverBmp == null) "Foto de capa" else "Trocar capa",
                            fontFamily = LocalBrioUi.current,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF4F1EA),
                        )
                    }
                    if (coverBmp != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color(0x99161412))
                                .clickable(onClick = onClearCover)
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = "Remover",
                                fontFamily = LocalBrioUi.current,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFD0CCC2),
                            )
                        }
                    }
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
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF161412),
                    )
                }
            }
        }
    }
}

@Composable
private fun OutlinedPill(label: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, Color(0x40E86480), RoundedCornerShape(999.dp))
            .iosSpringPress()
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = BrioPalette.AccentCoralInk,
        )
    }
}

@Composable
private fun FilledPill(label: String, background: Color, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(background)
            .iosSpringPress()
            .clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            fontFamily = LocalBrioUi.current,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}
