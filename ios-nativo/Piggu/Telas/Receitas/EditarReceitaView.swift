import SwiftUI

/// Editar uma receita do mes (D-206): descricao, categoria, valor, data e, para quem lancou, se e
/// compartilhada. A que entra todo mes nao muda aqui: so esta, deste mes.
struct EditarReceitaView: View {
    let receita: Receita
    /// So quem lancou decide o compartilhado, e so faz sentido com mais gente na casa.
    let podeCompartilhar: Bool
    let aoSalvar: () -> Void

    @Environment(Sessao.self) private var sessao
    @Environment(\.dismiss) private var fechar
    @Environment(\.paleta) private var paleta
    @State private var descricao = ""
    @State private var categoria = ""
    @State private var categorias: [String] = []
    @State private var valor = ""
    @State private var compartilhada = false
    @State private var data = Date()
    @State private var salvando = false
    @State private var erro: String?
    @State private var confirmandoData = false

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    LabeledContent("Valor (\(Formatos.simboloDaMoeda))") {
                        CampoDeValor(rotulo: "Valor", texto: $valor).multilineTextAlignment(.trailing)
                    }
                    TextField("Descrição", text: $descricao)
                        .onChange(of: descricao) { _, novo in if novo.count > 200 { descricao = String(novo.prefix(200)) } }
                    Picker("Categoria", selection: $categoria) {
                        // A escolhida entra na lista enquanto as categorias nao chegam.
                        ForEach(categorias.contains(categoria) ? categorias : [categoria] + categorias, id: \.self) {
                            Text($0)
                        }
                    }
                    DatePicker("Data", selection: $data, in: Limites.datas(), displayedComponents: .date)
                    if podeCompartilhar {
                        Toggle("Compartilhada", isOn: $compartilhada)
                    }
                }
                .listRowBackground(paleta.superficie)
                if let erro {
                    Section { Text(erro).foregroundStyle(paleta.perigo) }
                        .listRowBackground(paleta.perigoSuave)
                }
            }
            .scrollContentBackground(.hidden)
            .background(paleta.fundo)
            .navigationTitle("Editar receita")
            .tituloDaFolha()
            .toolbar {
                ToolbarItem(placement: .cancellationAction) { Button("Cancelar") { fechar() } }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Salvar") { Task { await salvar() } }.disabled(salvando)
                }
            }
            .confirmacaoDeData(data, mostrando: $confirmandoData) { Task { await salvar(dataConfirmada: true) } }
            .onAppear {
                descricao = receita.descricao
                categoria = receita.categoria
                valor = Formatos.valorParaDigitar(receita.valor)
                compartilhada = receita.compartilhado ?? false
                data = Formatos.data(deDia: receita.data) ?? Date()
            }
            .task { categorias = (try? await sessao.cliente.categoriasDeReceita()) ?? [] }
        }
    }

    private func salvar(dataConfirmada: Bool = false) async {
        let descricao = descricao.trimmingCharacters(in: .whitespaces)
        let dia = Formatos.dia(data)
        guard !descricao.isEmpty else {
            erro = String(localized: "Digite a descrição.")
            return
        }
        let valor = Formatos.lerValor(valor)
        if let problema = Limites.problema(valor, maximo: Limites.receita) {
            erro = problema
            return
        }
        guard let valor else { return }
        // So pergunta se a data mudou: a receita antiga que a pessoa so corrige o valor passa direto.
        if !dataConfirmada, dia != receita.data, Limites.pedeConfirmacao(data) {
            confirmandoData = true
            return
        }
        salvando = true
        defer { salvando = false }
        do {
            try await sessao.cliente.editarReceita(receita.id, EdicaoDeReceita(
                data: dia, descricao: descricao, categoria: categoria, valor: valor,
                compartilhado: podeCompartilhar ? compartilhada : nil))
            aoSalvar()
            fechar()
        } catch {
            self.erro = error.localizedDescription
        }
    }
}
