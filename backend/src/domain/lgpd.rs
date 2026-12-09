use serde::{Deserialize, Serialize};
use std::collections::BTreeMap;

/// Versão e escopo do consentimento destacado LGPD (Lei 13.709/2018 Art. 5º, II e Art. 11).
pub const CURRENT_CONSENT_VERSION: &str = "1.0.0";
pub const CONSENT_SCOPE_HEALTH_SEXUAL: &str = "saude_vida_sexual_art11";

/// Categorias granulares de compartilhamento opt-in (RF03 / CA02).
#[derive(Debug, Clone, Copy, PartialEq, Eq, PartialOrd, Ord, Hash, Serialize, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum ShareCategory {
    Fases,
    Sintomas,
    Humor,
    Desejo,
    Relacoes,
    Exames,
}

impl ShareCategory {
    pub const ALL: [ShareCategory; 6] = [
        ShareCategory::Fases,
        ShareCategory::Sintomas,
        ShareCategory::Humor,
        ShareCategory::Desejo,
        ShareCategory::Relacoes,
        ShareCategory::Exames,
    ];
}

/// RF03 / CA02: Padrão de privacidade ao criar vínculo — tudo desligado (`false`).
pub fn default_share_permissions() -> BTreeMap<ShareCategory, bool> {
    ShareCategory::ALL
        .into_iter()
        .map(|category| (category, false))
        .collect()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn default_permissions_are_all_disabled() {
        let perms = default_share_permissions();
        assert_eq!(perms.len(), 6);
        assert!(perms.values().all(|&allowed| !allowed));
    }
}
