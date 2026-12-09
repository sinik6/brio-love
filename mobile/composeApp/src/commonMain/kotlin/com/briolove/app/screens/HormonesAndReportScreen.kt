package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.briolove.app.state.BrioAppController
import com.briolove.app.theme.BrioPalette
import com.briolove.app.ui.BrioSelectablePill
import com.briolove.app.ui.HormoneCurveCanvas
import com.briolove.app.ui.HormoneSeriesFilter
import com.briolove.app.ui.iosSpringPress
import com.briolove.shared.cycle.BrioGlyphKey
import com.briolove.shared.hormones.HormoneReferenceCurve
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Tela 6 (Seção 9): Análises, hormônios e relatório — spline fisiológica interativa de 5 hormônios
 * explicitamente rotulada como curva típica não medida (RF21), exames reais separados (RF22)
 * e exportação JSON / PDF clínico (US09).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HormonesAndReportScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    val curve = controller.hormoneCurve
    var activeFilter by remember { mutableStateOf(HormoneSeriesFilter.ALL) }
    var inspectedDay by remember(controller.ringState.cycleDay) {
        mutableStateOf(controller.ringState.cycleDay.coerceIn(1, 28).toFloat())
    }

    var hormoneName by remember { mutableStateOf("Progesterona") }
    var examValue by remember { mutableStateOf("11.8") }
    var examUnit by remember { mutableStateOf("ng/mL") }
    var examRef by remember { mutableStateOf("Fase lútea: 1.8 - 23.9") }

    val dayInt = inspectedDay.roundToInt().coerceIn(1, 28)
    val daySnapshot = HormoneReferenceCurve.interpolateDay(cycleDay = dayInt)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Hormônios e relatório clínico", style = MaterialTheme.typography.headlineSmall)

        // RF21: Curva típica educativa explicitamente rotulada como não medida
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(curve.disclaimerLabel, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Toque em um hormônio para isolar sua curva ou arraste o dia para comparar a dinâmica neuroendócrina ao longo de 28 dias.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HormoneSeriesFilter.entries.forEach { series ->
                        val accent = when (series) {
                            HormoneSeriesFilter.ALL -> BrioPalette.AccentAmberInk
                            HormoneSeriesFilter.ESTROGEN -> BrioPalette.HormoneEstrogen
                            HormoneSeriesFilter.PROGESTERONE -> BrioPalette.HormoneProgesterone
                            HormoneSeriesFilter.TESTOSTERONE -> BrioPalette.HormoneTestosterone
                            HormoneSeriesFilter.LH -> BrioPalette.AccentCoralInk
                            HormoneSeriesFilter.FSH -> BrioPalette.AccentTealInk
                        }
                        BrioSelectablePill(
                            label = series.labelPtBr,
                            selected = activeFilter == series,
                            onClick = { activeFilter = series },
                            glyph = BrioGlyphKey.WAVE,
                            selectedAccent = accent,
                        )
                    }
                }

                HormoneCurveCanvas(
                    points = curve.points,
                    activeDay = dayInt,
                    filter = activeFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                )

                Text(
                    text = "Dia simulado na curva educativa: Dia $dayInt / 28",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Slider(
                    value = inspectedDay,
                    onValueChange = { inspectedDay = it },
                    valueRange = 1f..28f,
                    steps = 26,
                )

                Text(
                    text = "Níveis relativos (0–100, não laboratoriais) no Dia $dayInt: Estrogênio ${daySnapshot.estrogen} · Progesterona ${daySnapshot.progesterone} · Testosterona ${daySnapshot.testosterone} · LH ${daySnapshot.lh} · FSH ${daySnapshot.fsh}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // RF22: Exames laboratoriais reais separados da curva típica
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Exames laboratoriais reais (separados da curva típica)", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = hormoneName,
                    onValueChange = { hormoneName = it },
                    label = { Text("Hormônio (ex: Estradiol, Progesterona, FSH, TSH)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = examValue,
                        onValueChange = { examValue = it },
                        label = { Text("Valor") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = examUnit,
                        onValueChange = { examUnit = it },
                        label = { Text("Unidade") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = examRef,
                    onValueChange = { examRef = it },
                    label = { Text("Referência do laboratório") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = { controller.addLabResult(hormoneName, examValue, examUnit, examRef) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .iosSpringPress(),
                ) {
                    Text("Registrar exame laboratorial")
                }

                controller.labResults.forEach { lab ->
                    Text(
                        text = "${lab.date} · ${lab.hormone}: ${lab.value} ${lab.unit} (${lab.labReference ?: "sem ref."})",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        // US09 / LGPD Portabilidade: Exportar PDF clínico e JSON
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Relatório para consulta ginecológica e LGPD", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { scope.launch { controller.exportClinicalReport("pdf") } },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .iosSpringPress(),
                    ) {
                        Text("Gerar PDF clínico")
                    }
                    OutlinedButton(
                        onClick = { scope.launch { controller.exportClinicalReport("json") } },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .iosSpringPress(),
                    ) {
                        Text("Exportar JSON (LGPD)")
                    }
                }
                controller.lastExportSummary?.let { summary ->
                    Text(summary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
