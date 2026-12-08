# Spec SDD — App de ciclo menstrual para casais

Versão 0.2 · Expandida · 08/12/2026 · Nome provisório: **Ciclo a Dois**

## 1. Visão e escopo

App mobile em que a mulher registra ciclo, sintomas, humor, desejo e relações, e o parceiro acompanha **somente o que ela liberar**. O app prevê menstruação e ovulação, envia avisos e sugere o que pode melhorar o dia dela.

**Inspirações e diferenciais (referências: Lively e Flo)**

* **Do Flo:** clareza visual no calendário cíclico, registro rápido de sintomas, previsão estatística adaptativa e relatórios exportáveis para consultas médicas.

* **Do Lively:** foco na conexão emocional e educativa sobre as fases do ciclo, explicando o impacto hormonal no humor, energia e disposição.

* **Diferencial do Ciclo a Dois:** experiência nativa e respeitosa para o casal, com compartilhamento granular (opt-in), tradução prática do estado atual em sugestões acionáveis para o parceiro e registro de intimidade bilateral sem gamificação tóxica.

**Perfis**

* **Titular:** dona dos dados do ciclo. Registra, edita, compartilha e revoga.

* **Parceiro(a):** vê o que foi liberado, recebe avisos e pode registrar os próprios dados nos eventos do casal.

**Fora do escopo:** método contraceptivo, diagnóstico médico, telemedicina, rede social, modo gestação (fase futura).

## 2. Constituição (regras inegociáveis)

1. Os dados do ciclo e do corpo são da titular. Todo compartilhamento é opt-in, por categoria e revogável sem aviso ao parceiro.

2. Previsão é estimativa. A tela de fertilidade informa que o app não serve para evitar gravidez.

3. Dados de saúde e vida sexual são sensíveis (LGPD, art. 5º, II e art. 11): consentimento específico e destacado.

4. Sem anúncios, venda de dados ou SDK de rastreamento.

5. O app funciona offline.

6. Uso restrito a maiores de 18 anos.

7. Nenhum registro é obrigatório, principalmente os sexuais.

8. **Privacidade visual (Modo Discreto):** notificações e ícone/tela inicial não expõem termos íntimos ou de saúde sem consentimento explícito.

9. **Linguagem não culpabilizadora:** mensagens e alertas adotam tom acolhedor, informativo e neutro, nunca gerando pressão emocional ou cobrança entre o casal.

## 3. Histórias de usuário

| ID | História | Prioridade | 
| ----- | ----- | ----- | 
| US01 | Como titular, quero registrar o início e o fim da menstruação para receber previsões | P0 | 
| US02 | Como titular, quero ver no calendário menstruação, janela fértil, ovulação e TPM | P0 | 
| US03 | Como titular, quero registrar dores, humor, sensações e queixas em poucos toques | P0 | 
| US04 | Como titular, quero convidar meu parceiro e escolher o que ele vê | P0 | 
| US05 | Como casal, queremos ser avisados antes da menstruação e da ovulação | P0 | 
| US06 | Como casal, queremos registrar relações, proteção e orgasmos | P1 | 
| US07 | Como titular, quero informar meu desejo e minhas vontades do dia | P1 | 
| US08 | Como parceiro, quero sugestões do que pode melhorar o dia dela | P1 | 
| US09 | Como titular, quero ver padrões e levar um relatório ao ginecologista | P2 | 
| US10 | Como titular, quero registrar exames hormonais | P2 | 
| US11 | Como titular, quero entender em qual fase hormonal estou e como isso afeta minha energia e humor | P1 | 
| US12 | Como casal, queremos receber avisos preventivos personalizados (TPM, janela fértil, atraso) de forma discreta | P1 | 

## 4. Requisitos funcionais

### 4.1 Conta e vínculo

* **RF01** Cadastro por e-mail, Google ou Apple, com data de nascimento e consentimento.

* **RF02** Convite por código de uso único, válido por 24 h. Um vínculo ativo por conta.

* **RF03** Permissões por categoria: fases, sintomas, humor, desejo, relações, exames. Padrão: tudo desligado.

* **RF04** Qualquer lado pode desfazer o vínculo. O parceiro perde o acesso e o cache local é apagado na próxima sincronização.

* **RF04.1** A titular pode pausar temporariamente o compartilhamento ("Modo Pausa") sem desfazer o vínculo, ocultando atualizações em tempo real até reativar.

### 4.2 Ciclo e calendário

* **RF05** Registrar início, fim, fluxo (escape, leve, médio, intenso), cor e coágulos.

* **RF06** Calendário mensal com marcações: menstruação registrada, menstruação prevista, janela fértil, ovulação estimada, TPM e relação. Cada marcação usa cor **e** ícone.

* **RF07** Editar datas passadas recalcula as previsões.

* **RF08** Informar contraceptivo. Com método hormonal que suprime a ovulação, ocultar ovulação e janela fértil.

* **RF08.1** Visão em anel/círculo do ciclo na tela inicial (estilo Lively/Flo), exibindo o dia atual do ciclo, fase ativa (Menstrual, Folicular, Ovulatória, Lútea) e contagem regressiva para o próximo marco.

### 4.3 Diário

* **RF09** Humor (múltipla escolha) e intensidade de 1 a 5. Exemplos: calma, feliz, sensível, irritada, ansiosa, triste, energizada, sobrecarregada, carente.

* **RF10** Dores: cólica, cabeça, lombar, mamas, pélvica, com intensidade de 0 a 10.

* **RF11** Sensações: inchaço, cansaço, náusea, acne, sono, apetite, libido, muco cervical.

* **RF12** Queixas e observações em texto livre, privadas por padrão (com opção por nota de marcar como visível ao parceiro).

* **RF13** Vontades do dia: carinho, espaço, conversa, doce, descanso, passeio, sexo e itens personalizados.

* **RF14** Desejo sexual: sem desejo, baixo, médio, alto ou não informar.

* **RF15** Opcionais: temperatura basal, teste de ovulação (LH), medicamentos, peso.

### 4.4 Relações

* **RF16** Registrar data, hora opcional, preservativo (sim, não, não informar) e outros métodos (coito interrompido, DIU, pílula, anticoncepcional injetável, anel, etc.).

* **RF17** Orgasmo por pessoa: sim, não ou não informar, com quantidade opcional. Cada um edita apenas o seu.

* **RF18** Relação sem preservativo na janela fértil mostra um alerta informativo sobre possibilidade de gravidez e procura por orientação sobre contracepção de emergência. Visível conforme as permissões.

* **RF19** Sem rankings, metas ou comparações de desempenho.

* **RF20** Registro de relação não representa consentimento nem gera cobrança ao outro.

* **RF20.1** No calendário, dias com relação exibem um ícone discreto (ex.: coração ou marcador neutro), com detalhe de proteção visível apenas ao tocar no dia e respeitando as permissões.

### 4.5 Hormônios

* **RF21** Gráfico educativo de estrogênio, progesterona, LH e FSH por fase, rotulado como **curva típica, não medida**.

* **RF22** Exames reais digitados pela titular (valor, unidade, data, referência do laboratório), exibidos separados da curva típica.

* **RF22.1** Cartões educativos por fase explicando a tendência hormonal esperada:

  * **Menstrual:** estrogênio e progesterona baixos → foco em descanso, conforto térmico e menor exigência física.

  * **Folicular:** estrogênio em ascensão → tendência a mais energia, clareza mental e disposição.

  * **Ovulatória:** pico de estrogênio e LH → possível aumento de libido, sociabilidade e energia.

  * **Lútea (e TPM):** progesterona alta e depois queda de ambos → possível sensibilidade emocional, inchaço e necessidade de acolhimento.

### 4.6 Avisos

| Aviso | Quando (configurável) | Exemplo de texto discreto | 
| ----- | ----- | ----- | 
| Menstruação prevista | 3 dias e 1 dia antes | "Novo ciclo previsto em breve. Confira o app." | 
| Início da TPM | 5 dias antes da menstruação | "Fase de maior sensibilidade chegando." | 
| Janela fértil | No primeiro dia | "Nova fase do ciclo iniciada hoje." | 
| Ovulação estimada | 1 dia antes | "Marco importante do ciclo previsto para amanhã." | 
| Atraso | 2 dias após o fim da faixa prevista | "Seu ciclo passou da data prevista. Quer atualizar?" | 
| Lembrete de registro | Horário escolhido | "Como você está se sentindo hoje?" | 

* **RF23** Texto da notificação discreto na tela bloqueada, por padrão.

* **RF24** Titular e parceiro configuram os próprios avisos, dentro das permissões.

* **RF24.1** Avisos para o parceiro só são disparados se a categoria correspondente estiver liberada pela titular naquele momento.

### 4.7 Sugestões do dia

* **RF25** Motor de regras local: fase + registros de hoje + preferências dela. O que ela pediu hoje vale mais que a fase.

* **RF26** Exemplos: cólica ≥ 6, sugerir bolsa térmica e dividir tarefas; vontade de espaço, sugerir não insistir.

* **RF27** Feedback ajudou / não ajudou ajusta a ordem das sugestões.

* **RF28** Não sugerir medicamentos nem doses. Dor intensa recorrente gera recomendação de consulta.

#### Matriz inicial de regras de sugestão (prioridade decrescente)

| Prioridade | Gatilho (Registro / Fase) | Sugestão para a Titular | Sugestão para o Parceiro (se liberado) | 
| ----- | ----- | ----- | ----- | 
| 1 (Máxima) | Vontade do dia: **Espaço** | "Respeite seu ritmo hoje. Tudo bem diminuir o contato." | "Hoje ela sinalizou que precisa de espaço. Dê tranquilidade e evite insistir." | 
| 1 (Máxima) | Vontade do dia: **Carinho / Conversa** | "Que tal reservar um momento leve a dois?" | "Ela sinalizou vontade de carinho/conversa hoje. Um abraço ou escuta ativa pode fazer diferença." | 
| 2 (Alta) | Dor (cólica/lombar) ≥ 6 | "Priorize conforto: bolsa térmica, água e pausa nas tarefas pesadas." | "Ela está com dor forte hoje. Ofereça uma bolsa térmica, chá ou assuma tarefas da casa." | 
| 2 (Alta) | Humor: **Sobrecarregada / Ansiosa** | "Tente reduzir a lista de pendências e fazer pausas curtas." | "Dia de sobrecarga para ela. Pergunte de forma prática o que você pode tirar da frente hoje." | 
| 3 (Média) | Desejo: **Alto** + Vontade: **Sexo** | "Energia e desejo em alta hoje." | "Sinal verde no clima de hoje — aproveitem o momento sem pressa." | 
| 4 (Base) | Fase **Lútea / TPM** (sem registros hoje) | "Fase pré-menstrual: cuide do sono e evite sobrecarga." | "A TPM pode estar começando. Atenção extra e paciência ajudam muito nesta fase." | 

## 5. Regras de previsão

* **RN01** Duração do ciclo: do 1º dia de uma menstruação até a véspera da próxima.

* **RN02** Ciclo médio: mediana dos últimos 6 ciclos válidos. Sem histórico, usar o valor informado ou 28 dias.

* **RN03** Próxima menstruação = último início + mediana. Exibir faixa conforme a variação do histórico.

* **RN04** Ovulação estimada = próxima menstruação − 14 dias.

* **RN05** Janela fértil = ovulação − 5 dias até ovulação + 1 dia.

* **RN06** Teste de LH ou temperatura basal refinam a estimativa e indicam a fonte usada.

* **RN07** Menos de 3 ciclos: confiança baixa. Variação maior que 7 dias: marcar como irregular e ampliar as faixas.

* **RN08** Ciclos fora de 21 a 35 dias são sinalizados para conversa com médico. Não são descartados sem confirmação.

* **RN09** **Cálculo de variação (faixa):** utilizar o intervalo interquartil (IQR) ou desvio absoluto mediano (MAD) dos últimos 6 ciclos válidos para definir a margem de $\pm N$ dias exibida no calendário.

## 6. Critérios de aceite

**CA01 — Previsão** Dado ciclo mediano de 28 dias e último início em 01/12, quando o calendário abrir, então a menstruação prevista é 29/12, a ovulação 15/12 e a janela fértil de 10/12 a 16/12.

**CA02 — Privacidade padrão** Dado um parceiro recém-vinculado, quando abrir o app, então não vê nenhum dado até a titular liberar.

**CA03 — Revogação** Dado que a categoria humor foi desligada, quando o parceiro sincronizar, então o histórico de humor some do aparelho dele e da API.

**CA04 — Offline** Dado o aparelho sem internet, quando um registro for salvo, então ele aparece na hora e sincroniza depois, sem duplicar.

**CA05 — Contraceptivo hormonal** Dado um método que suprime a ovulação, então não há marcação nem aviso de fertilidade.

**CA06 — Orgasmo** Dado um evento do casal, quando um tentar editar o campo do outro, então a API recusa.

**CA07 — Precedência de sugestão** Dado que a titular está na fase ovulatória (tendência de alta energia), mas registrou hoje "vontade de espaço" e "dor de cabeça 7", quando a tela do parceiro carregar, então as sugestões exibem acolhimento para dor e respeito ao espaço, sobrescrevendo sugestões padrão da fase.

**CA08 — Alerta de relação sem proteção na janela fértil** Dado que a titular está na janela fértil sem contraceptivo hormonal, quando registrar uma relação com `preservativo = não`, então o app exibe o alerta informativo neutro sobre possibilidade de gravidez e orientação médica.

**CA09 — Notificação discreta** Dado que o modo discreto está ativo (padrão), quando um aviso de menstruação ou ovulação for disparado, então o texto na tela bloqueada não contém palavras como "menstruação", "ovulação", "sexo" ou "TPM".

**CA10 — Exclusão total (LGPD)** Dado que a titular solicita exclusão de conta, quando confirmar a ação, então todos os registros locais, remotos e o vínculo do parceiro são removidos definitivamente.

## 7. Requisitos não funcionais

* **Segurança:** TLS 1.2+, criptografia em repouso, bloqueio por PIN ou biometria, regras de acesso por linha no banco.

* **Privacidade:** exportar e excluir conta e dados pelo próprio app; logs sem dados de saúde.

* **Desempenho:** abrir o calendário em menos de 1 s; registro diário em até 3 toques para os itens mais usados.

* **Acessibilidade:** contraste WCAG AA, leitor de tela, informação nunca só por cor.

* **Plataformas:** Android e iOS, português do Brasil no MVP.

* **Resiliência offline:** fila de sincronização persistente com idempotência por UUID gerado no cliente e resolução de conflitos via *Last-Write-Wins* (LWW) por campo/entidade, mantendo a titular como autoridade em dados do ciclo.

## 8. Plano técnico (proposta)

| Camada | Escolha (Base inicial) | 
| ----- | ----- | 
| App | Flutter | 
| Estado | Riverpod | 
| Banco local | Drift com SQLCipher | 
| Backend | Supabase (Auth, Postgres, RLS, Edge Functions) | 
| Push | FCM e APNs, sem dados sensíveis no conteúdo | 
| Avisos de ciclo | Notificações locais | 

Arquitetura por feature (auth, ciclo, diario, relacoes, casal, avisos, sugestoes), com o motor de previsão em código puro e testável.

### Opções de linguagens e stacks avaliadas

Além da proposta inicial em Flutter + Supabase, foram avaliadas rotas alternativas voltadas a maior profundidade em engenharia mobile, segurança de memória e arquitetura *local-first*:

| Rota Arquitetural | Linguagens | Banco local / Core | Pontos fortes para a spec | Trade-offs |
| --- | --- | --- | --- | --- |
| **KMP + Compose Multiplatform** | Kotlin | SQLDelight + SQLCipher | Compilação nativa real (Android/iOS) sem ponte FFI; `sealed interfaces` garantem exaustividade nas regras `RN01–RN09` e permissões `RF03`; acesso direto a biometria e notificações locais. | Curva inicial em configuração Gradle/iOS. |
| **Arquitetura Split (Recomendada para aprendizado)** | Kotlin (KMP no app) + Rust (Axum + SQLx no backend) | SQLDelight + SQLCipher no cliente; Postgres no servidor | Une o melhor de cada ecossistema: UX e integração nativa sem atrito no mobile com segurança de memória, concorrência (`Tokio`) e auditoria LGPD estrita no backend (`/sync/push`, `/partner/summary`, `DELETE /me`). | Mantém duas linguagens no repositório. |
| **Rust Core (UniFFI) + UI Nativa** | Rust + Kotlin (Android) / Swift (iOS) | `rusqlite` + SQLCipher em crate Rust | Motor de previsão, sugestões, criptografia e sync 100% isolados em biblioteca *memory-safe* (padrão Signal/1Password). | Exige manter fronteira FFI e duas camadas de UI (ou começar Android-first). |
| **Tauri 2.0 Mobile** | Rust + TypeScript (Svelte 5 ou SolidJS) | `rusqlite` + SQLCipher | Reaproveita o mesmo core em Rust com UI única em WebView reativa sem Virtual DOM. | Maior dependência de plugins para notificações agendadas offline e física mobile. |
| **Backend Custom Alternativo** | Elixir (Phoenix/BEAM) ou Go | Postgres | **Elixir:** processos isolados e propagação rápida de revogação (`CA03`) via Channels. **Go:** binário único, simples e altamente auditável para delta sync. | Substitui o Supabase, exigindo gestão própria de Auth e infraestrutura. |

### Modelo de dados

| Entidade | Campos principais | 
| ----- | ----- | 
| user | id, nome, nascimento, perfil | 
| couple_link | id, owner_id, partner_id, status, paused_at | 
| share_permission | link_id, categoria, liberado | 
| cycle | id, owner_id, inicio, fim, fluxo_medio | 
| daily_log | id, owner_id, data, humor, humor_intensidade, dores, sensacoes, desejo, vontades | 
| private_note | id, owner_id, data, texto, compartilhada | 
| intimacy_event | id, owner_id, data, hora_opcional, preservativo, metodos | 
| intimacy_participant | event_id, user_id, orgasmo, quantidade | 
| lab_result | id, owner_id, hormonio, valor, unidade, referencia, data | 
| contraceptive | owner_id, tipo, suprime_ovulacao, inicio, fim | 
| suggestion_feedback | id, user_id, rule_id, ajudou, data | 
| consent | user_id, versao, aceito_em | 

Todas as entidades sincronizáveis têm `updated_at` e `deleted_at` (soft delete para propagação de exclusão na sincronização).

### Contratos principais

* `POST /invites` e `POST /invites/accept`

* `PUT /links/{id}/permissions`, `PATCH /links/{id}/pause` e `DELETE /links/{id}`

* `POST /sync/push` e `GET /sync/pull?since=`

* `GET /partner/summary` (filtrado no servidor via RLS + permissões)

* `GET /me/export` (JSON + PDF clínico) e `DELETE /me`

## 9. Telas

1. Onboarding e consentimento (com verificação de idade 18+ e escolha de perfil)

2. Hoje: anel do ciclo, fase, dia do ciclo, registro rápido, vontades do dia, sugestões

3. Calendário (mensal com legenda por cor + ícone e detalhe do dia selecionado)

4. Registro do dia (abas/seções rápidas: Fluxo, Humor, Dores, Sensações, Desejo e Vontades, Notas)

5. Relação (data, proteção, métodos, registro individual de orgasmo)

6. Análises, hormônios e relatório (curva típica vs. exames, gráficos de padrões, exportação PDF)

7. Casal e permissões (convite, chaves por categoria, Modo Pausa, desvincular)

8. Avisos, privacidade e conta (notificações discretas, PIN/biometria, exportar/excluir conta)

## 10. Tarefas

| Fase | Entregas | Pronto quando | 
| ----- | ----- | ----- | 
| T1 Base | Projeto, banco local, auth, consentimento | Login e dados locais cifrados | 
| T2 Previsão | Motor RN01–RN09 com testes | CA01 e CA05 passam | 
| T3 Ciclo | Calendário e diário | US01–US03 completas | 
| T4 Casal | Convite, permissões, sync, RLS | CA02–CA04 passam | 
| T5 Avisos | Notificações locais e modo discreto | US05 e CA09 completas | 
| T6 Intimidade | Relações, desejo, vontades, alerta fértil | CA06 e CA08 passam | 
| T7 Extras | Sugestões, hormônios, relatório PDF | US08–US12 e CA07 completas | 
| T8 Lançamento | Revisão de segurança, política de privacidade, lojas | Beta publicado e CA10 validado | 

**MVP:** T1 a T5.

## 11. Riscos e pontos em aberto

* **Controle abusivo pelo parceiro:** mitigado por opt-in, revogação silenciosa, Modo Pausa e bloqueio do app.

* **Confiança indevida na previsão:** faixas, nível de confiança e avisos claros.

* **Conteúdo de saúde:** curvas, alertas e sugestões precisam de revisão por ginecologista.

* **Regulatório:** validar LGPD, regras das lojas (Google Play Health / Apple HealthKit guidelines) e eventual enquadramento na Anvisa antes de lançar.

* **Em aberto:** nome final, modelo de receita, suporte a quem usa sem parceiro, modo gestação, integração com relógios (Apple Watch / Wear OS).