import Foundation

/// Enfeites de fim de ano (D-208): a data do aparelho diz o que vale, todo ano. Quem desenha
/// aplica a chave do Perfil (`chave`) e o movimento reduzido. As mesmas datas do site e do Android.
struct Enfeites: Equatable {
    /// Neve e gorro: 1/12 a 26/12.
    var neve: Bool
    var gorro: Bool
    /// Chapéu de festa: 27/12 a 6/1.
    var chapeu: Bool
    /// Confete na primeira abertura entre 1/1 e 6/1.
    var confete: Bool
    /// Cartão "Meta para AAAA": 27/12 a 31/1, com o ano que começa.
    var anoDaMeta: Int?

    /// Perfil > Aparência; ligado quando ausente. As mesmas chaves do site e do Android.
    static let chave = "piggu_enfeites"
    static let chaveDoConfete = "piggu_confete_ano"
    static let chaveDaMetaFechada = "piggu_meta_ano_fechado"

    static func de(_ data: Date, calendario: Calendar = .current) -> Enfeites {
        let partes = calendario.dateComponents([.year, .month, .day], from: data)
        let (ano, mes, dia) = (partes.year ?? 0, partes.month ?? 0, partes.day ?? 0)
        let natal = mes == 12 && dia <= 26
        let fimDeDezembro = mes == 12 && dia >= 27
        let comecoDeJaneiro = mes == 1 && dia <= 6
        return Enfeites(neve: natal, gorro: natal, chapeu: fimDeDezembro || comecoDeJaneiro,
                        confete: comecoDeJaneiro,
                        anoDaMeta: fimDeDezembro ? ano + 1 : mes == 1 ? ano : nil)
    }

    /// Verdadeiro só na primeira vez do ano em que o confete pode sair; marca o ano.
    static func usarConfete(em data: Date = .now, defaults: UserDefaults = .standard) -> Bool {
        let ano = Calendar.current.component(.year, from: data)
        guard de(data).confete, defaults.integer(forKey: chaveDoConfete) != ano else { return false }
        defaults.set(ano, forKey: chaveDoConfete)
        return true
    }
}
