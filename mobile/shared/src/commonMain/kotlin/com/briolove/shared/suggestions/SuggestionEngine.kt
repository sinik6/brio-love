package com.briolove.shared.suggestions

import com.briolove.shared.cycle.DailyLogEntry
import com.briolove.shared.cycle.DesireLevel
import com.briolove.shared.prediction.CyclePhase

data class SuggestionItem(
    val ruleId: String,
    val priority: Int, // 1 = máxima, 4 = base da fase
    val titularText: String,
    val partnerText: String,
    val requiresMedicalAdvice: Boolean = false,
)

/**
 * Motor local determinístico de sugestões do dia (RF25-RF28, CA07).
 * - O que a titular registrou hoje vale mais do que a fase hormonal (CA07).
 * - Feedback ajudou/não ajudou reordena desempates dentro da mesma prioridade (RF27).
 * - Nunca sugere medicamentos nem doses (RF28).
 */
object SuggestionEngine {
    const val SEVERE_PAIN_THRESHOLD: Int = 6
    const val MEDICAL_ADVICE_PAIN_THRESHOLD: Int = 8
    const val RECURRENT_PAIN_DAYS_THRESHOLD: Int = 3

    fun evaluate(
        phase: CyclePhase,
        dailyLog: DailyLogEntry?,
        feedbackScores: Map<String, Int> = emptyMap(),
        recurrentSeverePainDays: Int = 0,
    ): List<SuggestionItem> {
        val candidates = mutableListOf<SuggestionItem>()

        if (dailyLog != null) {
            val normalizedWishes = dailyLog.wishes.map { it.trim().lowercase() }.toSet()
            val normalizedMoods = dailyLog.moods.map { it.trim().lowercase() }.toSet()
            val normalizedSensations = dailyLog.sensations.map { it.trim().lowercase() }.toSet()

            // Prioridade 1 (Máxima): Vontades explícitas do dia e limites relacionais
            if ("espaco" in normalizedWishes || "espaço" in normalizedWishes) {
                candidates += SuggestionItem(
                    ruleId = "wish_space",
                    priority = 1,
                    titularText = "Respeite seu ritmo hoje. Tudo bem diminuir o contato e preservar seu silêncio.",
                    partnerText = "Hoje ela sinalizou que precisa de espaço. Dê tranquilidade e evite insistir.",
                )
            }
            if (
                "carinho" in normalizedWishes ||
                "conversa" in normalizedWishes ||
                "abraco_longo" in normalizedWishes ||
                "afeto_sem_sexo" in normalizedWishes
            ) {
                val noSexPressure = "afeto_sem_sexo" in normalizedWishes
                candidates += SuggestionItem(
                    ruleId = "wish_affection",
                    priority = 1,
                    titularText = if (noSexPressure) {
                        "Seu corpo pede proximidade tranquila hoje, sem expectativa sexual."
                    } else {
                        "Que tal reservar um momento leve de afeto ou escuta a dois?"
                    },
                    partnerText = if (noSexPressure) {
                        "Ela pediu chamego sem expectativa sexual hoje. Ofereça colo, abraço longo e zero pressão."
                    } else {
                        "Ela sinalizou vontade de carinho ou escuta hoje. Um abraço longo e atenção inteira fazem diferença."
                    },
                )
            }
            if ("dividir_tarefas" in normalizedWishes || "massagem_bolsa" in normalizedWishes) {
                candidates += SuggestionItem(
                    ruleId = "wish_practical_care",
                    priority = 1,
                    titularText = "Delegue tarefas práticas hoje e priorize alívio físico com calor local e descanso.",
                    partnerText = "Cuidado prático pedido hoje: prepare uma bolsa morna/massagem e assuma tarefas da casa.",
                )
            }

            // Prioridade 2 (Alta): Dores intensas >= 6 ou tensão/sobrecarga emocional
            val maxPain = dailyLog.pains.values.maxOrNull() ?: 0
            if (maxPain >= SEVERE_PAIN_THRESHOLD) {
                val adviseDoctor = maxPain >= MEDICAL_ADVICE_PAIN_THRESHOLD ||
                    recurrentSeverePainDays >= RECURRENT_PAIN_DAYS_THRESHOLD
                val doctorSuffix = if (adviseDoctor) {
                    " Dores intensas recorrentes merecem avaliação com ginecologista."
                } else {
                    ""
                }
                candidates += SuggestionItem(
                    ruleId = "pain_high",
                    priority = 2,
                    titularText = "Priorize conforto: bolsa térmica, hidratação morna e pausa nas tarefas pesadas.$doctorSuffix",
                    partnerText = "Ela está com dor forte hoje. Ofereça conforto térmico, chá ou assuma tarefas da casa.$doctorSuffix",
                    requiresMedicalAdvice = adviseDoctor,
                )
            }

            if (
                "sobrecarregada" in normalizedMoods ||
                "ansiosa" in normalizedMoods ||
                "irritada" in normalizedMoods ||
                "impaciente" in normalizedMoods ||
                "nevoa_mental" in normalizedSensations
            ) {
                candidates += SuggestionItem(
                    ruleId = "mood_overwhelmed",
                    priority = 2,
                    titularText = "Reduza a lista de pendências, faça pausas de respiração e evite decisões pesadas hoje.",
                    partnerText = "Dia de sobrecarga ou sensibilidade maior. Valide sem julgar e tire tarefas práticas da frente.",
                )
            }

            if ("vulneravel" in normalizedMoods || "carente" in normalizedMoods || "triste" in normalizedMoods) {
                candidates += SuggestionItem(
                    ruleId = "mood_vulnerable",
                    priority = 2,
                    titularText = "Acolha suas emoções com gentileza; oscilações neuroendócrinas são reais e passageiras.",
                    partnerText = "Hoje ela está mais sensível ou vulnerável. Presença gentil e escuta sem minimizar acolhem muito.",
                )
            }

            // Prioridade 3 (Média): Dinâmica de desejo, sono e desejos alimentares metabólicos
            if (
                (dailyLog.desire == DesireLevel.ALTO || "desejo_espontaneo" in normalizedWishes || "pico_ovulatorio" in normalizedWishes) &&
                ("sexo" in normalizedWishes || dailyLog.desire == DesireLevel.ALTO)
            ) {
                candidates += SuggestionItem(
                    ruleId = "desire_high_intimacy",
                    priority = 3,
                    titularText = "Energia sensorial e desejo em alta hoje.",
                    partnerText = "Sinal verde no clima de hoje — aproveitem a conexão sem pressa.",
                )
            } else if (dailyLog.desire == DesireLevel.BAIXO || "desejo_receptivo" in normalizedWishes) {
                candidates += SuggestionItem(
                    ruleId = "desire_responsive",
                    priority = 3,
                    titularText = "Sua libido está mais responsiva: segurança, descanso e preliminar suave vêm primeiro.",
                    partnerText = "Libido mais receptiva hoje: invista em romance leve, descanso e toque sem pressa.",
                )
            }

            if ("doce" in normalizedWishes || "carboidrato" in normalizedWishes || "apetite_elevado" in normalizedSensations) {
                candidates += SuggestionItem(
                    ruleId = "craving_metabolic",
                    priority = 3,
                    titularText = "Desejo por doce ou carboidrato reflete aumento metabólico e busca de serotonina; cacau e carboidratos complexos nutrem bem.",
                    partnerText = "Um mimo reconfortante (chocolate meio amargo ou refeição quentinha) vai cair super bem hoje.",
                )
            }
        }

        // Prioridade 4 (Base): Fase hormonal ativa
        candidates += basePhaseSuggestion(phase)

        // Ordena por prioridade crescente (1 -> 4) e, no desempate, maior score de feedback (RF27)
        return candidates.sortedWith(
            compareBy<SuggestionItem> { it.priority }
                .thenByDescending { feedbackScores[it.ruleId] ?: 0 }
                .thenBy { it.ruleId },
        )
    }

    private fun basePhaseSuggestion(phase: CyclePhase): SuggestionItem = when (phase) {
        CyclePhase.MENSTRUAL -> SuggestionItem(
            ruleId = "phase_menstrual",
            priority = 4,
            titularText = "Fase menstrual: hormônios na base convidam a descanso, hidratação morna e conforto térmico.",
            partnerText = "Ela está na fase menstrual. Pequenos cuidados práticos, chá quente e menos exigência ajudam muito.",
        )
        CyclePhase.FOLLICULAR -> SuggestionItem(
            ruleId = "phase_follicular",
            priority = 4,
            titularText = "Fase folicular: estradiol em ascensão eleva serotonina, foco criativo e disposição gradual.",
            partnerText = "Fase folicular em andamento: ótima janela para planejar um passeio ou projeto leve juntos.",
        )
        CyclePhase.OVULATORY -> SuggestionItem(
            ruleId = "phase_ovulatory",
            priority = 4,
            titularText = "Fase ovulatória: pico de estradiol, LH e testosterona favorece vitalidade, comunicação e libido.",
            partnerText = "Fase ovulatória: ótimo clima para um encontro especial a dois, sempre em sintonia com o ritmo dela.",
        )
        CyclePhase.LUTEAL -> SuggestionItem(
            ruleId = "phase_luteal",
            priority = 4,
            titularText = "Fase lútea/TPM: progesterona alta seguida de queda pede higiene do sono, nutrição estável e zero sobrecarga.",
            partnerText = "Fase lútea/TPM: valide sentimentos com paciência, alivie tarefas e ofereça acolhimento tranquilo.",
        )
    }
}
