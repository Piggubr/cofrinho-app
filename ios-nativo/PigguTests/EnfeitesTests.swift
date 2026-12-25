import Foundation
import Testing
@testable import Piggu

/// Enfeites de fim de ano (D-208): a data do aparelho diz o que vale, todo ano.
struct EnfeitesTests {
    private func dia(_ ano: Int, _ mes: Int, _ dia: Int) -> Date {
        Calendar.current.date(from: DateComponents(year: ano, month: mes, day: dia, hour: 10))!
    }

    @Test(arguments: [
        // ano, mes, dia, neve e gorro, chapeu, confete, ano da meta
        (2026, 11, 30, false, false, false, nil as Int?),
        (2026, 12, 1, true, false, false, nil),
        (2026, 12, 26, true, false, false, nil),
        (2026, 12, 27, false, true, false, 2027),
        (2026, 12, 31, false, true, false, 2027),
        (2027, 1, 1, false, true, true, 2027),
        (2027, 1, 6, false, true, true, 2027),
        (2027, 1, 7, false, false, false, 2027),
        (2027, 1, 31, false, false, false, 2027),
        (2027, 2, 1, false, false, false, nil),
    ])
    func bordas(_ caso: (Int, Int, Int, Bool, Bool, Bool, Int?)) {
        let enfeites = Enfeites.de(dia(caso.0, caso.1, caso.2))
        #expect(enfeites == Enfeites(neve: caso.3, gorro: caso.3, chapeu: caso.4, confete: caso.5, anoDaMeta: caso.6))
    }

    @Test func confeteSaiUmaVezPorAno() {
        let defaults = UserDefaults(suiteName: "EnfeitesTests.confete")!
        defaults.removePersistentDomain(forName: "EnfeitesTests.confete")
        #expect(Enfeites.usarConfete(em: dia(2027, 1, 1), defaults: defaults))
        #expect(!Enfeites.usarConfete(em: dia(2027, 1, 2), defaults: defaults))
        #expect(defaults.integer(forKey: Enfeites.chaveDoConfete) == 2027)
        #expect(!Enfeites.usarConfete(em: dia(2027, 1, 10), defaults: UserDefaults(suiteName: "EnfeitesTests.vazio")!))
    }

    @Test func confeteVoltaNoAnoSeguinte() {
        let defaults = UserDefaults(suiteName: "EnfeitesTests.ano")!
        defaults.removePersistentDomain(forName: "EnfeitesTests.ano")
        #expect(Enfeites.usarConfete(em: dia(2027, 1, 1), defaults: defaults))
        #expect(Enfeites.usarConfete(em: dia(2028, 1, 2), defaults: defaults))
    }
}
