use chrono::{Datelike, NaiveDate};

/// Verificação de maioridade (18+) — Constituição Regra 6 e RF01.
pub const MINIMUM_AGE_YEARS: i32 = 18;

pub fn calculate_age_years(birth_date: NaiveDate, reference_date: NaiveDate) -> Option<i32> {
    if birth_date > reference_date {
        return None;
    }

    let mut age = reference_date.year() - birth_date.year();
    let had_birthday = (reference_date.month(), reference_date.day())
        >= (birth_date.month(), birth_date.day());

    if !had_birthday {
        age -= 1;
    }

    Some(age)
}

pub fn is_adult(birth_date: NaiveDate, reference_date: NaiveDate) -> bool {
    calculate_age_years(birth_date, reference_date)
        .map(|age| age >= MINIMUM_AGE_YEARS)
        .unwrap_or(false)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn accepts_exact_18th_birthday() {
        let today = NaiveDate::from_ymd_opt(2026, 12, 8).unwrap();
        let birth = NaiveDate::from_ymd_opt(2008, 12, 8).unwrap();
        assert!(is_adult(birth, today));
    }

    #[test]
    fn rejects_one_day_before_18th_birthday() {
        let today = NaiveDate::from_ymd_opt(2026, 12, 8).unwrap();
        let birth = NaiveDate::from_ymd_opt(2008, 12, 9).unwrap();
        assert!(!is_adult(birth, today));
    }

    #[test]
    fn rejects_future_birth_date() {
        let today = NaiveDate::from_ymd_opt(2026, 12, 8).unwrap();
        let future = NaiveDate::from_ymd_opt(2027, 1, 1).unwrap();
        assert_eq!(calculate_age_years(future, today), None);
        assert!(!is_adult(future, today));
    }

    #[test]
    fn handles_leap_day_feb_29() {
        let birth = NaiveDate::from_ymd_opt(2008, 2, 29).unwrap();
        let feb_28 = NaiveDate::from_ymd_opt(2026, 2, 28).unwrap();
        let mar_01 = NaiveDate::from_ymd_opt(2026, 3, 1).unwrap();
        assert!(!is_adult(birth, feb_28));
        assert!(is_adult(birth, mar_01));
    }
}
