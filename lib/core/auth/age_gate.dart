/// Verificação de maioridade (18+) — Constituição Regra 6 e RF01.
class AgeGate {
  static const int minimumAgeYears = 18;

  /// Calcula idade completa em anos civis, tratando anos bissextos.
  static int calculateAgeYears(DateTime birthDate, {DateTime? now}) {
    final reference = now ?? DateTime.now();
    final normalizedBirth =
        DateTime(birthDate.year, birthDate.month, birthDate.day);
    final normalizedRef =
        DateTime(reference.year, reference.month, reference.day);

    if (normalizedBirth.isAfter(normalizedRef)) {
      return -1;
    }

    var age = normalizedRef.year - normalizedBirth.year;
    final hasHadBirthdayThisYear =
        normalizedRef.month > normalizedBirth.month ||
            (normalizedRef.month == normalizedBirth.month &&
                normalizedRef.day >= normalizedBirth.day);

    if (!hasHadBirthdayThisYear) {
      age -= 1;
    }
    return age;
  }

  static bool isAdult(DateTime birthDate, {DateTime? now}) {
    return calculateAgeYears(birthDate, now: now) >= minimumAgeYears;
  }
}
