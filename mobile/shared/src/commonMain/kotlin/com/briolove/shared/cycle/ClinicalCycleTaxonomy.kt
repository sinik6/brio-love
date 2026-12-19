package com.briolove.shared.cycle

import com.briolove.shared.prediction.CyclePhase
import kotlinx.serialization.Serializable

/**
 * Chaves de glifos vetoriais autorais (1.5dp stroke, zero emojis — INV-UI-02).
 */
@Serializable
enum class BrioGlyphKey {
    DROPLET,
    SPARKLE,
    LOTUS,
    SUN,
    FEATHER,
    MOON,
    WAVE,
    BOLT,
    CLOUD,
    HEART_PULSE,
    FLAME,
    SHIELD_SPACE,
    TEACUP,
    COCOA,
    LEAF,
    THERMO,
    CHAT_HEART,
    HOME_CARE,
}

@Serializable
enum class MoodGroup(val titlePtBr: String) {
    EXPANSAO_EQUILIBRIO("Equilíbrio e expansão"),
    SENSIBILIDADE_AFETO("Sensibilidade e introspecção"),
    TENSAO_SOBRECARGA("Tensão e sobrecarga"),
}

@Serializable
enum class SymptomGroup(val titlePtBr: String) {
    CORPO_ENERGIA("Energia e sensações físicas"),
    PELE_DIGESTAO("Pele, apetite e digestão"),
    SONO_MENTE("Sono e clareza mental"),
    MUCO_SINAIS("Muco cervical e sinais férteis"),
    CLIMA_DESEJO("Clima e desejo a dois"),
}

@Serializable
enum class WishGroup(val titlePtBr: String) {
    DINAMICA_LIBIDO("Dinâmica da libido e toque"),
    VONTADES_RELACIONAIS("Vontades do dia e cuidado a dois"),
    DESEJOS_ALIMENTARES("Desejos alimentares e conforto"),
}

@Serializable
data class MoodOptionSpec(
    val key: String,
    val labelPtBr: String,
    val group: MoodGroup,
    val glyph: BrioGlyphKey,
    val commonPhases: Set<CyclePhase>,
    val emoji: String = "😌",
)

@Serializable
data class SymptomOptionSpec(
    val key: String,
    val labelPtBr: String,
    val group: SymptomGroup,
    val glyph: BrioGlyphKey,
    val commonPhases: Set<CyclePhase>,
    val clinicalReportLabelPtBr: String = labelPtBr,
)

@Serializable
data class PainScaleSpec(
    val key: String,
    val labelPtBr: String,
    val glyph: BrioGlyphKey,
)

@Serializable
data class WishOptionSpec(
    val key: String,
    val labelPtBr: String,
    val group: WishGroup,
    val glyph: BrioGlyphKey,
    val partnerHintPtBr: String,
    val clinicalReportLabelPtBr: String = labelPtBr,
)

@Serializable
data class PhasePhysiologyProfile(
    val phase: CyclePhase,
    val titlePtBr: String,
    val seasonArchetypePtBr: String,
    val typicalDaysLabel: String,
    val hormoneHeadlinePtBr: String,
    val neuroAndMoodPtBr: String,
    val bodyAndCervicalSignalsPtBr: String,
    val libidoDynamicsPtBr: String,
    val nutritionAndMovementPtBr: String,
    val partnerActionGuidePtBr: String,
    val referenceVisualUrl: String,
    val referenceSourceLabel: String,
)

/**
 * Taxonomia clínica e emocional das 4 fases do ciclo menstrual.
 * Baseada na fisiologia neuroendócrina (estradiol, progesterona, LH, FSH, testosterona,
 * serotonina, dopamina e GABA), sem prescrição medicamentosa (RF28).
 */
object ClinicalCycleTaxonomy {

    val phaseProfiles: Map<CyclePhase, PhasePhysiologyProfile> = mapOf(
        CyclePhase.MENSTRUAL to PhasePhysiologyProfile(
            phase = CyclePhase.MENSTRUAL,
            titlePtBr = "Fase Menstrual",
            seasonArchetypePtBr = "Inverno interno · Renovação",
            typicalDaysLabel = "Dias 1 a 5",
            hormoneHeadlinePtBr = "Estrogênio e progesterona na linha de base mínima; FSH inicia subida suave para recrutar novos folículos.",
            neuroAndMoodPtBr = "Menor estímulo de serotonina e dopamina convida à introspecção, desaceleração, escuta interna e menor tolerância a excesso de demandas sociais.",
            bodyAndCervicalSignalsPtBr = "Prostaglandinas estimulam contrações uterinas para descamação endometrial, podendo gerar cólica, peso lombar, fadiga e trânsito intestinal mais rápido.",
            libidoDynamicsPtBr = "Libido variável: pode ficar recolhida pelo desconforto físico ou surgir pelo alívio da tensão pré-menstrual e maior vascularização pélvica.",
            nutritionAndMovementPtBr = "Priorize hidratação morna, alimentos ricos em ferro e magnésio (folhas verde-escuras, leguminosas, cacau) e movimentos restaurativos ou alongamentos leves.",
            partnerActionGuidePtBr = "Ofereça bolsa térmica, chá quente, redução de ruído/cobranças e assuma tarefas práticas da rotina sem esperar que ela peça.",
            referenceVisualUrl = "https://flo.health/cdn-cgi/image/quality=85,format=auto/uploads/media/sulu-475x-inset/00/10730-track%20cycle%20and%20symptoms.png?v=1-0",
            referenceSourceLabel = "Flo Health · Ciclo e Sintomas",
        ),
        CyclePhase.FOLLICULAR to PhasePhysiologyProfile(
            phase = CyclePhase.FOLLICULAR,
            titlePtBr = "Fase Folicular",
            seasonArchetypePtBr = "Primavera · Clareza e impulso",
            typicalDaysLabel = "Dias 6 a 12",
            hormoneHeadlinePtBr = "O FSH amadurece o folículo dominante enquanto o estradiol sobe progressivamente; progesterona segue baixa.",
            neuroAndMoodPtBr = "A subida do estrogênio estimula serotonina e dopamina, favorecendo clareza verbal, criatividade, otimismo, foco em novos projetos e sono mais reparador.",
            bodyAndCervicalSignalsPtBr = "Energia física ascendente, maior síntese de colágeno na pele e muco cervical evoluindo de seco/pegajoso para hidratado e cremoso.",
            libidoDynamicsPtBr = "Desejo e curiosidade sensorial retornam de forma progressiva, acompanhados de leveza, bom humor e abertura para encontros.",
            nutritionAndMovementPtBr = "Boa resposta a treinos de força ou cardio moderado, proteínas leves, sementes, vegetais frescos e alimentos fermentados.",
            partnerActionGuidePtBr = "Excelente janela para planejar passeios novos, conversas criativas, projetos do casal e encontros leves fora da rotina.",
            referenceVisualUrl = "https://livelycycle.com/_astro/pt-insights.myJzKv5o.jpg",
            referenceSourceLabel = "Lively · Sincronia Folicular",
        ),
        CyclePhase.OVULATORY to PhasePhysiologyProfile(
            phase = CyclePhase.OVULATORY,
            titlePtBr = "Fase Ovulatória",
            seasonArchetypePtBr = "Verão · Vitalidade e conexão",
            typicalDaysLabel = "Dias 13 a 15",
            hormoneHeadlinePtBr = "Ápice de estradiol dispara o pico agudo de LH (liberação do óvulo em 24–36h), acompanhado de pulso de FSH e pico de testosterona.",
            neuroAndMoodPtBr = "Pico de dopamina e receptividade social: comunicação fluida, autoconfiança elevada, empatia e presença magnética (algumas mulheres sentem leve agitação).",
            bodyAndCervicalSignalsPtBr = "Muco cervical transparente e elástico ('clara de ovo'), pele radiante (glow), olfato aguçado e possível fisgada pélvica unilateral (Mittelschmerz).",
            libidoDynamicsPtBr = "Pico fisiológico de desejo espontâneo, lubrificação natural e sensibilidade tátil impulsionados pela sinergia entre estradiol e testosterona.",
            nutritionAndMovementPtBr = "Alta capacidade energética para exercícios intensos; capriche em hidratação, fibras, frutas vermelhas e antioxidantes para apoiar a metabolização hormonal.",
            partnerActionGuidePtBr = "Clima favorável para romance, elogios genuínos, presença inteira e intimidade sem pressa — sempre respeitando o consentimento e o sinal do dia.",
            referenceVisualUrl = "https://flo.health/cdn-cgi/image/quality=85,format=auto/uploads/media/sulu-475x-inset/03/10733-day%20of%20ovulation.png?v=1-0",
            referenceSourceLabel = "Flo Health · Janela Ovulatória",
        ),
        CyclePhase.LUTEAL to PhasePhysiologyProfile(
            phase = CyclePhase.LUTEAL,
            titlePtBr = "Fase Lútea e TPM",
            seasonArchetypePtBr = "Outono · Acolhimento e ninho",
            typicalDaysLabel = "Dias 16 a 28",
            hormoneHeadlinePtBr = "O corpo lúteo eleva a progesterona (pico ~dia 21) com segunda onda de estrogênio; ambos caem nos dias finais antes da menstruação.",
            neuroAndMoodPtBr = "No início, a progesterona (via receptores GABA) acalma e organiza; na queda pré-menstrual (TPM), a baixa de serotonina favorece sensibilidade, irritabilidade, ansiedade e névoa mental.",
            bodyAndCervicalSignalsPtBr = "Temperatura basal sobe ~0,3–0,5 °C e o metabolismo basal aumenta ~5–10% (gerando vontade de doce/carboidrato), além de possível retenção hídrica, mamas sensíveis e intestino mais lento.",
            libidoDynamicsPtBr = "Desejo tende a ser mais responsivo e seletivo: desperta muito melhor após descanso, segurança emocional, zero pressão e carinho prolongado.",
            nutritionAndMovementPtBr = "Apoie a serotonina e a glicemia com carboidratos complexos (batata-doce, aveia), chocolate amargo, castanhas, redução de cafeína tardia e higiene do sono.",
            partnerActionGuidePtBr = "Valide os sentimentos sem minimizar ('é só TPM' nunca!), ofereça acolhimento silencioso, comida reconfortante, abraço longo e tire pendências da frente.",
            referenceVisualUrl = "https://livelycycle.com/_astro/pt-symptom-patterns.DeDdhaPx.jpg",
            referenceSourceLabel = "Lively · Padrões da Fase Lútea",
        ),
    )

    val painScales: List<PainScaleSpec> = listOf(
        PainScaleSpec("colica", "Cólica leve", BrioGlyphKey.BOLT),
        PainScaleSpec("cabeca", "Cabeça pesada", BrioGlyphKey.CLOUD),
        PainScaleSpec("lombar", "Lombar manhosa", BrioGlyphKey.WAVE),
        PainScaleSpec("mamas", "Sensibilidade mamária", BrioGlyphKey.FEATHER),
    )

    val moodOptions: List<MoodOptionSpec> = listOf(
        // Equilíbrio e expansão
        MoodOptionSpec("calma", "Calma", MoodGroup.EXPANSAO_EQUILIBRIO, BrioGlyphKey.LOTUS, setOf(CyclePhase.FOLLICULAR, CyclePhase.LUTEAL), "😌"),
        MoodOptionSpec("feliz", "Feliz", MoodGroup.EXPANSAO_EQUILIBRIO, BrioGlyphKey.SUN, setOf(CyclePhase.FOLLICULAR, CyclePhase.OVULATORY), "😊"),
        MoodOptionSpec("grata", "Grata", MoodGroup.EXPANSAO_EQUILIBRIO, BrioGlyphKey.LOTUS, setOf(CyclePhase.MENSTRUAL, CyclePhase.FOLLICULAR), "🥰"),
        MoodOptionSpec("confiante", "Confiante", MoodGroup.EXPANSAO_EQUILIBRIO, BrioGlyphKey.SUN, setOf(CyclePhase.FOLLICULAR, CyclePhase.OVULATORY), "😎"),
        MoodOptionSpec("energizada", "Energizada", MoodGroup.EXPANSAO_EQUILIBRIO, BrioGlyphKey.SPARKLE, setOf(CyclePhase.FOLLICULAR, CyclePhase.OVULATORY), "🤩"),
        MoodOptionSpec("criativa", "Criativa", MoodGroup.EXPANSAO_EQUILIBRIO, BrioGlyphKey.SPARKLE, setOf(CyclePhase.FOLLICULAR), "✨"),
        MoodOptionSpec("sociavel", "Sociável", MoodGroup.EXPANSAO_EQUILIBRIO, BrioGlyphKey.CHAT_HEART, setOf(CyclePhase.OVULATORY), "😄"),
        MoodOptionSpec("focada", "Focada", MoodGroup.EXPANSAO_EQUILIBRIO, BrioGlyphKey.LEAF, setOf(CyclePhase.FOLLICULAR, CyclePhase.LUTEAL), "🧐"),
        MoodOptionSpec("empolgada", "Empolgada", MoodGroup.EXPANSAO_EQUILIBRIO, BrioGlyphKey.FLAME, setOf(CyclePhase.OVULATORY), "🥳"),

        // Sensibilidade e introspecção
        MoodOptionSpec("sensivel", "Sensível", MoodGroup.SENSIBILIDADE_AFETO, BrioGlyphKey.FEATHER, setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL), "🥺"),
        MoodOptionSpec("emotiva", "Emotiva", MoodGroup.SENSIBILIDADE_AFETO, BrioGlyphKey.WAVE, setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL), "🥹"),
        MoodOptionSpec("introspectiva", "Introspectiva", MoodGroup.SENSIBILIDADE_AFETO, BrioGlyphKey.MOON, setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL), "🤔"),
        MoodOptionSpec("nostalgica", "Nostálgica", MoodGroup.SENSIBILIDADE_AFETO, BrioGlyphKey.MOON, setOf(CyclePhase.LUTEAL), "🥲"),
        MoodOptionSpec("carente", "Carente de afeto", MoodGroup.SENSIBILIDADE_AFETO, BrioGlyphKey.HEART_PULSE, setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL), "🤗"),
        MoodOptionSpec("vulneravel", "Vulnerável", MoodGroup.SENSIBILIDADE_AFETO, BrioGlyphKey.FEATHER, setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL), "😔"),

        // Tensão e sobrecarga
        MoodOptionSpec("irritada", "Irritada", MoodGroup.TENSAO_SOBRECARGA, BrioGlyphKey.BOLT, setOf(CyclePhase.LUTEAL), "😠"),
        MoodOptionSpec("impaciente", "Impaciente", MoodGroup.TENSAO_SOBRECARGA, BrioGlyphKey.BOLT, setOf(CyclePhase.LUTEAL), "😤"),
        MoodOptionSpec("ansiosa", "Ansiosa", MoodGroup.TENSAO_SOBRECARGA, BrioGlyphKey.CLOUD, setOf(CyclePhase.LUTEAL, CyclePhase.OVULATORY), "😰"),
        MoodOptionSpec("sobrecarregada", "Sobrecarregada", MoodGroup.TENSAO_SOBRECARGA, BrioGlyphKey.CLOUD, setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL), "😵"),
        MoodOptionSpec("triste", "Triste", MoodGroup.TENSAO_SOBRECARGA, BrioGlyphKey.CLOUD, setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL), "😢"),
        MoodOptionSpec("desmotivada", "Desmotivada", MoodGroup.TENSAO_SOBRECARGA, BrioGlyphKey.MOON, setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL), "😞"),
    )

    val symptomOptions: List<SymptomOptionSpec> = listOf(
        // Clima e desejo a dois (mantém key "safada" para compatibilidade com histórico/importador)
        SymptomOptionSpec(
            key = "safada",
            labelPtBr = "Fogosinha / No clima",
            group = SymptomGroup.CLIMA_DESEJO,
            glyph = BrioGlyphKey.FLAME,
            commonPhases = setOf(CyclePhase.FOLLICULAR, CyclePhase.OVULATORY),
            clinicalReportLabelPtBr = "Libido elevada",
        ),

        // Corpo e energia
        SymptomOptionSpec(
            key = "energia_alta",
            labelPtBr = "Energia em alta",
            group = SymptomGroup.CORPO_ENERGIA,
            glyph = BrioGlyphKey.SPARKLE,
            commonPhases = setOf(CyclePhase.FOLLICULAR, CyclePhase.OVULATORY),
            clinicalReportLabelPtBr = "Disposição física elevada",
        ),
        SymptomOptionSpec(
            key = "cansaco",
            labelPtBr = "Preguicinha e cansaço",
            group = SymptomGroup.CORPO_ENERGIA,
            glyph = BrioGlyphKey.MOON,
            commonPhases = setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL),
            clinicalReportLabelPtBr = "Fadiga / Cansaço",
        ),
        SymptomOptionSpec(
            key = "inchaco",
            labelPtBr = "Corpo inchadinho",
            group = SymptomGroup.CORPO_ENERGIA,
            glyph = BrioGlyphKey.WAVE,
            commonPhases = setOf(CyclePhase.LUTEAL, CyclePhase.MENSTRUAL),
            clinicalReportLabelPtBr = "Inchaço / Retenção hídrica",
        ),
        SymptomOptionSpec(
            key = "dor_ovulatoria",
            labelPtBr = "Fisgada ovulatória",
            group = SymptomGroup.CORPO_ENERGIA,
            glyph = BrioGlyphKey.SPARKLE,
            commonPhases = setOf(CyclePhase.OVULATORY),
            clinicalReportLabelPtBr = "Dor ovulatória (Mittelschmerz)",
        ),
        SymptomOptionSpec(
            key = "tensao_muscular",
            labelPtBr = "Tensão muscular",
            group = SymptomGroup.CORPO_ENERGIA,
            glyph = BrioGlyphKey.BOLT,
            commonPhases = setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL),
        ),
        SymptomOptionSpec(
            key = "tontura",
            labelPtBr = "Tontura leve",
            group = SymptomGroup.CORPO_ENERGIA,
            glyph = BrioGlyphKey.CLOUD,
            commonPhases = setOf(CyclePhase.MENSTRUAL),
        ),
        SymptomOptionSpec(
            key = "ondas_calor",
            labelPtBr = "Ondas de calor",
            group = SymptomGroup.CORPO_ENERGIA,
            glyph = BrioGlyphKey.FLAME,
            commonPhases = setOf(CyclePhase.LUTEAL, CyclePhase.MENSTRUAL),
        ),

        // Pele e digestão
        SymptomOptionSpec(
            key = "pele_radiante",
            labelPtBr = "Pele viçosa (glow)",
            group = SymptomGroup.PELE_DIGESTAO,
            glyph = BrioGlyphKey.SUN,
            commonPhases = setOf(CyclePhase.FOLLICULAR, CyclePhase.OVULATORY),
            clinicalReportLabelPtBr = "Pele hidratada / viçosa",
        ),
        SymptomOptionSpec(
            key = "acne",
            labelPtBr = "Pele sensível (acne)",
            group = SymptomGroup.PELE_DIGESTAO,
            glyph = BrioGlyphKey.DROPLET,
            commonPhases = setOf(CyclePhase.LUTEAL),
            clinicalReportLabelPtBr = "Acne / Oleosidade",
        ),
        SymptomOptionSpec(
            key = "nausea",
            labelPtBr = "Enjoadinha / Estômago sensível",
            group = SymptomGroup.PELE_DIGESTAO,
            glyph = BrioGlyphKey.WAVE,
            commonPhases = setOf(CyclePhase.MENSTRUAL, CyclePhase.OVULATORY),
            clinicalReportLabelPtBr = "Náusea / Enjoo",
        ),
        SymptomOptionSpec(
            key = "constipacao",
            labelPtBr = "Intestino preguiçoso",
            group = SymptomGroup.PELE_DIGESTAO,
            glyph = BrioGlyphKey.LEAF,
            commonPhases = setOf(CyclePhase.LUTEAL),
            clinicalReportLabelPtBr = "Constipação intestinal",
        ),
        SymptomOptionSpec(
            key = "intestino_solto",
            labelPtBr = "Barriga sensível (solta)",
            group = SymptomGroup.PELE_DIGESTAO,
            glyph = BrioGlyphKey.WAVE,
            commonPhases = setOf(CyclePhase.MENSTRUAL),
            clinicalReportLabelPtBr = "Trânsito intestinal acelerado",
        ),
        SymptomOptionSpec(
            key = "apetite_elevado",
            labelPtBr = "Fominha a mais",
            group = SymptomGroup.PELE_DIGESTAO,
            glyph = BrioGlyphKey.COCOA,
            commonPhases = setOf(CyclePhase.LUTEAL),
            clinicalReportLabelPtBr = "Apetite aumentado",
        ),

        // Sono e mente
        SymptomOptionSpec(
            key = "sono_reparador",
            labelPtBr = "Sono gostoso",
            group = SymptomGroup.SONO_MENTE,
            glyph = BrioGlyphKey.MOON,
            commonPhases = setOf(CyclePhase.FOLLICULAR),
            clinicalReportLabelPtBr = "Sono reparador",
        ),
        SymptomOptionSpec(
            key = "insonia",
            labelPtBr = "Sono picado ou leve",
            group = SymptomGroup.SONO_MENTE,
            glyph = BrioGlyphKey.CLOUD,
            commonPhases = setOf(CyclePhase.LUTEAL, CyclePhase.MENSTRUAL),
            clinicalReportLabelPtBr = "Insônia / Sono fragmentado",
        ),
        SymptomOptionSpec(
            key = "sonolencia",
            labelPtBr = "Sonolência diurna",
            group = SymptomGroup.SONO_MENTE,
            glyph = BrioGlyphKey.MOON,
            commonPhases = setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL),
        ),
        SymptomOptionSpec(
            key = "nevoa_mental",
            labelPtBr = "Névoa mental",
            group = SymptomGroup.SONO_MENTE,
            glyph = BrioGlyphKey.CLOUD,
            commonPhases = setOf(CyclePhase.LUTEAL, CyclePhase.MENSTRUAL),
        ),

        // Muco cervical e sinais
        SymptomOptionSpec("muco_seco", "Muco seco", SymptomGroup.MUCO_SINAIS, BrioGlyphKey.FEATHER, setOf(CyclePhase.MENSTRUAL, CyclePhase.LUTEAL)),
        SymptomOptionSpec("muco_pegajoso", "Muco pegajoso", SymptomGroup.MUCO_SINAIS, BrioGlyphKey.DROPLET, setOf(CyclePhase.FOLLICULAR, CyclePhase.LUTEAL)),
        SymptomOptionSpec("muco_cremoso", "Muco cremoso", SymptomGroup.MUCO_SINAIS, BrioGlyphKey.DROPLET, setOf(CyclePhase.FOLLICULAR)),
        SymptomOptionSpec("muco_clara_ovo", "Muco clara de ovo (fértil)", SymptomGroup.MUCO_SINAIS, BrioGlyphKey.WAVE, setOf(CyclePhase.OVULATORY)),
        SymptomOptionSpec("lubrificacao_alta", "Lubrificação natural alta", SymptomGroup.MUCO_SINAIS, BrioGlyphKey.HEART_PULSE, setOf(CyclePhase.OVULATORY)),
    )

    val wishOptions: List<WishOptionSpec> = listOf(
        // Dinâmica da libido e toque
        WishOptionSpec(
            key = "desejo_espontaneo",
            labelPtBr = "Desejo espontâneo",
            group = WishGroup.DINAMICA_LIBIDO,
            glyph = BrioGlyphKey.FLAME,
            partnerHintPtBr = "Energia e iniciativa íntima fluindo com naturalidade hoje.",
        ),
        WishOptionSpec(
            key = "desejo_receptivo",
            labelPtBr = "Libido responsiva (precisa de clima)",
            group = WishGroup.DINAMICA_LIBIDO,
            glyph = BrioGlyphKey.FEATHER,
            partnerHintPtBr = "O desejo desperta com calma, segurança, conversa leve e toque sem pressa.",
        ),
        WishOptionSpec(
            key = "pico_ovulatorio",
            labelPtBr = "Sensibilidade e libido em pico",
            group = WishGroup.DINAMICA_LIBIDO,
            glyph = BrioGlyphKey.SPARKLE,
            partnerHintPtBr = "Momento de alta conexão sensorial; valorize presença e sintonia.",
        ),
        WishOptionSpec(
            key = "toque_sensivel",
            labelPtBr = "Toque suave e pele sensível",
            group = WishGroup.DINAMICA_LIBIDO,
            glyph = BrioGlyphKey.HEART_PULSE,
            partnerHintPtBr = "Prefira carícias delicadas e pergunte o que está confortável hoje.",
        ),
        WishOptionSpec(
            key = "afeto_sem_sexo",
            labelPtBr = "Chamego sem expectativa sexual",
            group = WishGroup.DINAMICA_LIBIDO,
            glyph = BrioGlyphKey.LOTUS,
            partnerHintPtBr = "Ela quer proximidade e afeto físico sem pressão para evoluir para sexo.",
        ),
        WishOptionSpec(
            key = "libido_baixa_cansaco",
            labelPtBr = "Cansaço reduzindo a libido",
            group = WishGroup.DINAMICA_LIBIDO,
            glyph = BrioGlyphKey.MOON,
            partnerHintPtBr = "O melhor cuidado hoje é proporcionar descanso real e aliviar tarefas.",
        ),

        // Vontades relacionais e cuidado prático
        WishOptionSpec(
            key = "carinho",
            labelPtBr = "Carinho sem pressa",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.FEATHER,
            partnerHintPtBr = "Reserve tempo de presença afetuosa e toque acolhedor.",
        ),
        WishOptionSpec(
            key = "espaco",
            labelPtBr = "Espaço e silêncio",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.SHIELD_SPACE,
            partnerHintPtBr = "Respeite o tempo silencioso dela hoje sem levar para o lado pessoal.",
        ),
        WishOptionSpec(
            key = "conversa",
            labelPtBr = "Escuta sem julgamento",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.CHAT_HEART,
            partnerHintPtBr = "Ouça com empatia antes de tentar resolver ou dar soluções rápidas.",
        ),
        WishOptionSpec(
            key = "abraco_longo",
            labelPtBr = "Abraço longo e seguro",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.HEART_PULSE,
            partnerHintPtBr = "Um abraço demorado ajuda a regular a tensão do dia (libera ocitocina).",
        ),
        WishOptionSpec(
            key = "massagem_bolsa",
            labelPtBr = "Massagem ou bolsa térmica",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.TEACUP,
            partnerHintPtBr = "Prepare uma bolsa morna ou ofereça massagem nas costas/ombros.",
        ),
        WishOptionSpec(
            key = "dividir_tarefas",
            labelPtBr = "Ajuda prática nas tarefas",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.HOME_CARE,
            partnerHintPtBr = "Assuma jantar, louça ou pendências da casa para aliviar a carga mental.",
        ),
        WishOptionSpec(
            key = "descanso",
            labelPtBr = "Dormir cedo e descansar",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.MOON,
            partnerHintPtBr = "Ajude a encerrar a noite mais cedo em ambiente calmo.",
        ),
        WishOptionSpec(
            key = "passeio",
            labelPtBr = "Encontro ou passeio leve",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.SUN,
            partnerHintPtBr = "Convide para tomar ar fresco, caminhar ou sair sem roteiro pesado.",
        ),
        WishOptionSpec(
            key = "filme_ninho",
            labelPtBr = "Filminho e ninho em casa",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.HOME_CARE,
            partnerHintPtBr = "Programa aconchegante no sofá com manta e zero exigência social.",
            clinicalReportLabelPtBr = "Repouso domiciliar",
        ),
        WishOptionSpec(
            key = "sexo",
            labelPtBr = "Intimidade a dois",
            group = WishGroup.VONTADES_RELACIONAIS,
            glyph = BrioGlyphKey.FLAME,
            partnerHintPtBr = "Sinal aberto para conexão íntima com sintonia e carinho.",
        ),

        // Desejos alimentares e conforto metabólico
        WishOptionSpec(
            key = "doce",
            labelPtBr = "Chocolatinho",
            group = WishGroup.DESEJOS_ALIMENTARES,
            glyph = BrioGlyphKey.COCOA,
            partnerHintPtBr = "Um chocolate (especialmente meio amargo, rico em magnésio) será muito bem-vindo.",
        ),
        WishOptionSpec(
            key = "carboidrato",
            labelPtBr = "Carboidrato reconfortante",
            group = WishGroup.DESEJOS_ALIMENTARES,
            glyph = BrioGlyphKey.COCOA,
            partnerHintPtBr = "O metabolismo lúteo pede energia estável; uma refeição quentinha acolhe.",
        ),
        WishOptionSpec(
            key = "salgado",
            labelPtBr = "Salgadinho crocante",
            group = WishGroup.DESEJOS_ALIMENTARES,
            glyph = BrioGlyphKey.LEAF,
            partnerHintPtBr = "Lanche salgado nutritivo (castanhas, pipoca, homus) combina com o dia.",
        ),
        WishOptionSpec(
            key = "cha_quente",
            labelPtBr = "Chá morno e hidratação",
            group = WishGroup.DESEJOS_ALIMENTARES,
            glyph = BrioGlyphKey.TEACUP,
            partnerHintPtBr = "Prepare uma infusão morna sem cafeína para relaxar a musculatura.",
        ),
        WishOptionSpec(
            key = "comida_fresca",
            labelPtBr = "Refeição leve e fresca",
            group = WishGroup.DESEJOS_ALIMENTARES,
            glyph = BrioGlyphKey.LEAF,
            partnerHintPtBr = "Prefira pratos leves, frutas frescas e boa hidratação.",
        ),
    )

    fun profileFor(phase: CyclePhase): PhasePhysiologyProfile =
        phaseProfiles.getValue(phase)

    fun moodLabel(key: String): String =
        moodOptions.firstOrNull { it.key == key }?.labelPtBr ?: key

    fun symptomLabel(key: String): String =
        symptomOptions.firstOrNull { it.key == key }?.labelPtBr ?: key

    fun clinicalSymptomLabel(key: String): String =
        symptomOptions.firstOrNull { it.key == key }?.clinicalReportLabelPtBr ?: key

    fun wishLabel(key: String): String =
        wishOptions.firstOrNull { it.key == key }?.labelPtBr ?: key

    fun clinicalWishLabel(key: String): String =
        wishOptions.firstOrNull { it.key == key }?.clinicalReportLabelPtBr ?: key
}
