package com.briolove.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.briolove.app.state.BrioAppController
import com.briolove.app.ui.HormoneCurveCanvas
import kotlinx.coroutines.launch

/**
 * Tela 6 (Seção 9): Análises, hormônios e relatório — curva típica não medida (RF21),
 * exames reais separados (RF22) e exportação JSON / PDF clínico (US09).
 */
@Composable
fun HormonesAndReportScreen(controller: BrioAppController) {
    val scope = rememberCoroutineScope()
    val curve = controller.hormoneCurve
    var hormoneName by remember { mutableStateOf("Progesterona") }
    var examValue by remember { mutableStateOf("11.8") }
    var examUnit by remember { mutableStateOf("ng/mL") }
    var examRef by remember { mutableStateOf("Fase lútea: 1.8 - 23.9") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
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
                    text = "Traço contínuo: Estrogênio (rosa) e LH (verde). Traço tracejado: Progesterona (âmbar) e FSH (azul-petróleo).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HormoneCurveCanvas(
                    points = curve.points,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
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
                    label = { Text("Hormônio") },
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
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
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
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                    ) {
                        Text("Gerar PDF clínico")
                    }
                    OutlinedButton(
                        onClick = { scope.launch { controller.exportClinicalReport("json") } },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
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
