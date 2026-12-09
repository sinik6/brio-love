import 'package:brio_love/core/auth/age_gate.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('AgeGate (Constituição Regra 6 / RF01 — 18+)', () {
    final referenceDate = DateTime(2026, 12, 8);

    test('aceita pessoa que completa exatamente 18 anos hoje', () {
      expect(
        AgeGate.isAdult(DateTime(2008, 12, 8), now: referenceDate),
        isTrue,
      );
    });

    test('bloqueia pessoa a 1 dia de completar 18 anos', () {
      expect(
        AgeGate.isAdult(DateTime(2008, 12, 9), now: referenceDate),
        isFalse,
      );
    });

    test('bloqueia data de nascimento futura', () {
      expect(
        AgeGate.isAdult(DateTime(2027, 1, 1), now: referenceDate),
        isFalse,
      );
      expect(
        AgeGate.calculateAgeYears(DateTime(2027, 1, 1), now: referenceDate),
        equals(-1),
      );
    });

    test('trata corretamente nascimento em 29 de fevereiro (ano bissexto)', () {
      expect(
        AgeGate.isAdult(DateTime(2008, 2, 29), now: DateTime(2026, 2, 28)),
        isFalse,
      );
      expect(
        AgeGate.isAdult(DateTime(2008, 2, 29), now: DateTime(2026, 3, 1)),
        isTrue,
      );
    });
  });
}
