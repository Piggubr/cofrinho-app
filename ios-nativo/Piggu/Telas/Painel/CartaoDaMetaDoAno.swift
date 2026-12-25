import SwiftUI

/// Cartão "Meta para AAAA" do Ano Novo (D-208), de 27/12 a 31/1. Abre o mesmo formulário de
/// objetivo do cartão dos objetivos; no gratuito que já tem um, mostra o convite do Premium.
/// O X fecha até o próximo fim de ano, neste aparelho.
struct CartaoDaMetaDoAno: View {
    let modelo: ModeloDoPainel

    @AppStorage(Enfeites.chave) private var ligados = true
    @AppStorage(Enfeites.chaveDaMetaFechada) private var fechadoEm = 0
    @State private var criando = false
    @Environment(\.paleta) private var paleta

    var body: some View {
        if ligados, let ano = Enfeites.de(.now).anoDaMeta, fechadoEm != ano {
            Cartao("Meta para \(String(ano))") {
                Button { fechadoEm = ano } label: {
                    Image(systemName: "xmark").font(.footnote.weight(.semibold))
                        .frame(width: 44, height: 44)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .foregroundStyle(paleta.textoSuave)
                .accessibilityLabel("Fechar")
                .padding(-12)
            } conteudo: {
                Text("Ano novo, cofrinho novo. Que tal um objetivo para guardar dinheiro este ano?")
                    .font(.sora(.subheadline))
                    .foregroundStyle(paleta.textoSuave)
                if modelo.podeCriarObjetivo {
                    Button("Criar objetivo") { criando = true }
                        .buttonStyle(.pilula)
                } else {
                    Text("No gratuito, um objetivo por vez. Com o Piggu Premium, quantos quiser.")
                        .font(.sora(.footnote))
                        .foregroundStyle(paleta.textoSuave)
                    LinkDoPremium(titulo: "Piggu Premium").font(.sora(.footnote))
                }
            }
            .sheet(isPresented: $criando) { ObjetivoView(modelo: modelo, objetivo: nil) }
        }
    }
}
