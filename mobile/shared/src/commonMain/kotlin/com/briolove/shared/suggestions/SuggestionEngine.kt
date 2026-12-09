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

            // Prioridade 1 (Máxima): Vontades explícitas do dia
            if ("espaco" in normalizedWishes || "espaço" in normalizedWishes) {
                candidates += SuggestionItem(
                    ruleId = "wish_space",
                    priority = 1,
                    titularText = "Respeite seu ritmo hoje. Tudo bem diminuir o contato.",
                    partnerText = "Hoje ela sinalizou que precisa de espaço. Dê tranquilidade e evite insistir.",
                )
            }
            if ("carinho" in normalizedWishes || "conversa" in normalizedWishes) {
                candidates += SuggestionItem(
                    ruleId = "wish_affection",
                    priority = 1,
                    titularText = "Que tal reservar um momento leve a dois?",
                    partnerText = "Ela sinalizou vontade de carinho/conversa hoje. Um abraço ou escuta ativa pode fazer diferença.",
                )
            }

            // Prioridade 2 (Alta): Dores intensas >= 6 ou humor sobrecarregada/ansiosa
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
                    titularText = "Priorize conforto: bolsa térmica, hidratação e pausa nas tarefas pesadas.$doctorSuffix",
                    partnerText = "Ela está com dor forte hoje. Ofereça conforto térmico, chá ou assuma tarefas da casa.$doctorSuffix",
                    requiresMedicalAdvice = adviseDoctor,
                )
            }

            if ("sobrecarregada" in normalizedMoods || "ansiosa" in normalizedMoods) {
                candidates += SuggestionItem(
                    ruleId = "mood_overwhelmed",
                    priority = 2,
                    titularText = "Tente reduzir a lista de pendências e fazer pausas curtas.",
                    partnerText = "Dia de sobrecarga para ela. Pergunte de forma prática o que você pode tirar da frente hoje.",
                )
            }

            // Prioridade 3 (Média): Desejo alto + vontade sexo
            if (dailyLog.desire == DesireLevel.ALTO && "sexo" in normalizedWishes) {
                candidates += SuggestionItem(
                    ruleId = "desire_high_intimacy",
                    priority = 3,
                    titularText = "Energia e desejo em alta hoje.",
                    partnerText = "Sinal verde no clima de hoje — aproveitem o momento sem pressa.",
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
            titularText = "Fase menstrual: priorize descanso, hidratação e conforto.",
            partnerText = "Ela está na fase menstrual. Pequenos cuidados práticos e menos exigência ajudam muito.",
        )
        CyclePhase.FOLLICULAR -> SuggestionItem(
            ruleId = "phase_follicular",
            priority = 4,
            titularText = "Fase folicular: boa janela para retomar projetos e atividades leves.",
            partnerText = "Fase folicular em andamento: bom momento para planejar algo leve juntos.",
        )
        CyclePhase.OVULATORY -> SuggestionItem(
            ruleId = "phase_ovulatory",
            priority = 4,
            titularText = "Fase ovulatória: tendência natural de mais disposição e sociabilidade.",
            partnerText = "Fase ovulatória: bom clima para um programa a dois, sempre respeitando o ritmo dela.",
        )
        CyclePhase.LUTEAL -> SuggestionItem(
            ruleId = "phase_luteal",
            priority = 4,
            titularText = "Fase pré-menstrual: cuide do sono e evite sobrecarga.",
            partnerText = "A TPM pode estar começando. Atenção extra e paciência ajudam muito nesta fase.",
        )
    }
}
