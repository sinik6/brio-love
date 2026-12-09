# Brio Love — Ciclo a Dois

Aplicativo mobile *local-first* de acompanhamento de ciclo menstrual e bem-estar para casais, construído sob **Spec-Driven Development (SDD)** e conformidade estrita com a **LGPD (Lei 13.709/2018, Art. 5º, II e Art. 11)**.

A **Titular** mantém soberania absoluta sobre os dados do próprio corpo e ciclo, enquanto o **Parceiro(a)** acompanha **somente as categorias liberadas via opt-in**, recebendo avisos discretos e sugestões práticas e acolhedoras para o dia a dia.

---

## Constituição do Produto (Invariantes Inegociáveis)

1. **Soberania & Opt-in Silencioso:** Todo compartilhamento nasce desligado (`false`), é granular por categoria (`fases`, `sintomas`, `humor`, `desejo`, `relacoes`, `exames`), conta com **Modo Pausa** temporário e pode ser revogado a qualquer momento sem notificar o parceiro.
2. **Transparência Clínica:** Previsões são estimativas estatísticas; o app **não** funciona como método contraceptivo.
3. **LGPD & Dados Sensíveis:** Consentimento específico e destacado para dados de saúde e vida sexual, com portabilidade (`JSON` + `PDF` clínico) e exclusão definitiva (`DELETE /me`).
4. **Zero Rastreamento:** Sem anúncios, sem comercialização de dados e sem SDKs de analytics/tracking de terceiros.
5. **Offline-First & Criptografia Local:** Operação completa sem internet com banco local cifrado em repouso via **SQLCipher** e fila de sincronização idempotente.
6. **Restrição Etária:** Uso exclusivo para maiores de 18 anos.
7. **Liberdade de Registro:** Nenhum campo é obrigatório — especialmente registros íntimos/sexuais.
8. **Privacidade Visual (Modo Discreto):** Notificações na tela bloqueada não exibem termos íntimos ou clínicos (`menstruação`, `ovulação`, `sexo`, `TPM`) por padrão.
9. **Linguagem Não Culpabilizadora:** Zero rankings, metas ou cobranças; comunicação neutra, educativa e respeitosa.

---

## Estrutura do Repositório (SDD Gate 0)

```text
brio-love/
├── .specs/
│   └── mvp-ciclo-a-dois/
│       ├── SPEC.md          # Fonte única de verdade (contratos, domínio, LGPD e Gherkin AC-01..AC-10)
│       └── dag.json         # Decomposição acíclica de tarefas (T1 a T8) com propriedade disjunta de arquivos
├── spec_sdd_app_de_ciclo_menstrual_para_casais_1.md  # Especificação funcional e de produto original (v0.2)
├── .env.example             # Template de variáveis locais sem segredos
├── .editorconfig            # Padronização de encoding UTF-8 e quebras LF
├── .gitattributes           # Normalização de fim de linha multi-SO (WSL2/Linux/macOS)
└── .gitignore               # Proteção contra vazamento de segredos, bancos SQLCipher e artefatos de build
```

> **Regra SDD (Gate 0):** Nenhum código de produção é criado antes da validação determinística de `.specs/mvp-ciclo-a-dois/SPEC.md` e `.specs/mvp-ciclo-a-dois/dag.json` e da definição final da stack técnica instalada no ambiente.

---

## Arquitetura Adotada (Arquitetura Split — Seção 8.1)

- **Mobile (`mobile/`):** **Kotlin Multiplatform (KMP) + Compose Multiplatform + SQLDelight com SQLCipher** (compilação nativa Android/iOS, `sealed interfaces` exaustivas para `RN01–RN09` e `RF03`, acesso direto a biometria e notificações locais discretas).
- **Backend (`backend/`):** **Rust (`Axum` + `SQLx` + `Tokio`) + PostgreSQL 17 com Row-Level Security (RLS)** (segurança de memória, concorrência assíncrona, auditoria LGPD estrita em `/sync/push`, `/partner/summary` e `DELETE /me`).
- **Infra Local:** `docker-compose.yml` com PostgreSQL 17 isolado para desenvolvimento e testes de RLS.

---

## Roadmap de Entregas

| Fase | Escopo | Critérios de Aceite |
| :--- | :--- | :--- |
| **T1 Base** *(MVP)* | Setup de projeto, banco cifrado SQLCipher, Auth 18+ e consentimento LGPD | Login e dados locais cifrados |
| **T2 Previsão** *(MVP)* | Motor estatístico puro (`RN01–RN09`: mediana, MAD/IQR, supressão hormonal) | `AC-01`, `AC-05` |
| **T3 Ciclo** *(MVP)* | Tela Hoje (anel do ciclo), Calendário (cor + ícone) e Diário em até 3 toques | `US01–US03` |
| **T4 Casal** *(MVP)* | Convite 24h, permissões opt-in, Modo Pausa, sync delta idempotente e RLS | `AC-02`, `AC-03`, `AC-04` |
| **T5 Avisos** *(MVP)* | Agendamento de notificações locais e Modo Discreto na tela bloqueada | `US05`, `AC-09` |
| **T6 Intimidade** | Registro bilateral de relações, isolamento por pessoa, desejos e alerta fértil | `AC-06`, `AC-08` |
| **T7 Extras** | Motor local de sugestões do dia, curvas hormonais vs. exames e relatório PDF | `US08–US12`, `AC-07` |
| **T8 Lançamento** | Auditoria Zero-Trust/LGPD, exclusão total de conta e publicação beta | `AC-10` |
