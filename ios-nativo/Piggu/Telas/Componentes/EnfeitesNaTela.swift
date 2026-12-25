import SwiftUI

/// Neve no Natal e confete no primeiro dia do ano que o app abre (D-208), por cima das abas,
/// sem receber toque e fora do VoiceOver. Com movimento reduzido, nada aparece.
struct EnfeitesNaTela: View {
    @AppStorage(Enfeites.chave) private var ligados = true
    @Environment(\.accessibilityReduceMotion) private var reduzirMovimento
    /// Lida a cada volta ao app: o app aberto no dia 31 continua vivo no dia 1.
    @Environment(\.scenePhase) private var fase
    @Environment(TravaDoApp.self) private var trava: TravaDoApp?
    @State private var confete = false

    /// À vista e destravado: atrás da trava o confete passaria sem ninguém ver.
    private var podeFestejar: Bool { fase == .active && trava?.travado != true }

    var body: some View {
        Group {
            if ligados && !reduzirMovimento {
                if Enfeites.de(.now).neve { NeveNaTela() }
                if confete { ConfeteNaTela() }
            }
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
        .ignoresSafeArea()
        .task(id: podeFestejar) {
            guard podeFestejar, ligados, !reduzirMovimento, Enfeites.usarConfete() else { return }
            confete = true
            try? await Task.sleep(for: .seconds(4))
            confete = false
        }
    }
}

private struct Pedaco {
    let x: Double, atraso: Double, duracao: Double, tamanho: Double, cor: Color, giro: Double

    static func varios(_ quantos: Int, cores: [Color], duracao: ClosedRange<Double>,
                       tamanho: ClosedRange<Double>, atraso: ClosedRange<Double>) -> [Pedaco] {
        (0..<quantos).map { i in
            Pedaco(x: .random(in: 0...1), atraso: .random(in: atraso), duracao: .random(in: duracao),
                   tamanho: .random(in: tamanho), cor: cores[i % cores.count], giro: .random(in: 1...3))
        }
    }
}

/// Uns 30 flocos brancos com contorno na cor do tema, para aparecerem no fundo claro.
private struct NeveNaTela: View {
    @Environment(\.paleta) private var paleta
    @State private var flocos = Pedaco.varios(30, cores: [.white], duracao: 8...16, tamanho: 3...7, atraso: 0...16)
    private let inicio = Date.now

    var body: some View {
        TimelineView(.animation(minimumInterval: 1 / 30)) { quadro in
            Canvas { contexto, tamanho in
                let t = quadro.date.timeIntervalSince(inicio)
                for floco in flocos {
                    let fase = ((t + floco.atraso) / floco.duracao).truncatingRemainder(dividingBy: 1)
                    let y = -10 + fase * (tamanho.height + 20)
                    let x = floco.x * tamanho.width + sin(fase * .pi * 2) * 12 + fase * 24
                    let caminho = Path(ellipseIn: CGRect(x: x, y: y, width: floco.tamanho, height: floco.tamanho))
                    contexto.fill(caminho, with: .color(.white.opacity(0.9)))
                    contexto.stroke(caminho, with: .color(paleta.primaria.opacity(0.35)), lineWidth: 1)
                }
            }
        }
    }
}

/// Uns 80 papeizinhos coloridos que caem girando uma vez, em 4 segundos.
private struct ConfeteNaTela: View {
    @State private var pedacos = Pedaco.varios(
        80, cores: [Color(red: 1, green: 0.31, blue: 0.6), Color(red: 1, green: 0.82, blue: 0.25),
                    Color(red: 0.25, green: 0.76, blue: 1), Color(red: 0.49, green: 0.88, blue: 0.51),
                    Color(red: 0.7, green: 0.53, blue: 1)],
        duracao: 2.2...3.4, tamanho: 6...12, atraso: 0...0.8)
    private let inicio = Date.now

    var body: some View {
        TimelineView(.animation) { quadro in
            Canvas { contexto, tamanho in
                let t = quadro.date.timeIntervalSince(inicio)
                for p in pedacos {
                    let fase = min(max((t - p.atraso) / p.duracao, 0), 1)
                    guard fase > 0, fase < 1 else { continue }
                    var c = contexto
                    c.opacity = fase > 0.85 ? (1 - fase) / 0.15 : 1
                    c.translateBy(x: p.x * tamanho.width - fase * 30, y: -16 + fase * fase * (tamanho.height + 32))
                    c.rotate(by: .degrees(fase * 360 * p.giro))
                    c.fill(Path(CGRect(x: -p.tamanho / 2, y: -p.tamanho * 0.22, width: p.tamanho, height: p.tamanho * 0.45)),
                           with: .color(p.cor))
                }
            }
        }
    }
}

/// Gorro de Papai Noel (1/12 a 26/12) ou chapéu de festa (27/12 a 6/1) no canto do porquinho do topo.
struct ChapeuDaMarca: View {
    @AppStorage(Enfeites.chave) private var ligados = true
    /// Lido para redesenhar ao voltar ao app, com a data do dia.
    @Environment(\.scenePhase) private var fase

    var body: some View {
        let _ = fase
        let hoje = Enfeites.de(.now)
        Group {
            if ligados && hoje.gorro {
                Canvas { c, _ in
                    var gorro = Path()
                    gorro.move(to: CGPoint(x: 4, y: 17))
                    gorro.addCurve(to: CGPoint(x: 19, y: 6), control1: CGPoint(x: 6, y: 8), control2: CGPoint(x: 12, y: 3))
                    gorro.addLine(to: CGPoint(x: 16, y: 9))
                    gorro.addCurve(to: CGPoint(x: 11, y: 17), control1: CGPoint(x: 13, y: 9), control2: CGPoint(x: 11, y: 12))
                    gorro.closeSubpath()
                    c.fill(gorro, with: .color(Color(red: 0.9, green: 0.22, blue: 0.21)))
                    c.fill(Path(roundedRect: CGRect(x: 3, y: 15.5, width: 11, height: 4), cornerRadius: 2), with: .color(.white))
                    c.fill(Path(ellipseIn: CGRect(x: 17.1, y: 4.1, width: 4.8, height: 4.8)), with: .color(.white))
                }
            } else if ligados && hoje.chapeu {
                Canvas { c, _ in
                    var cone = Path()
                    cone.addLines([CGPoint(x: 5, y: 20), CGPoint(x: 12, y: 2), CGPoint(x: 19, y: 20)])
                    c.fill(cone, with: .color(Color(red: 1, green: 0.82, blue: 0.25)))
                    var faixa = Path()
                    faixa.addLines([CGPoint(x: 7.5, y: 14), CGPoint(x: 16.5, y: 14), CGPoint(x: 17.6, y: 17), CGPoint(x: 6.4, y: 17)])
                    c.fill(faixa, with: .color(Color(red: 1, green: 0.31, blue: 0.6)))
                    var outra = Path()
                    outra.addLines([CGPoint(x: 9.6, y: 8.5), CGPoint(x: 14.4, y: 8.5), CGPoint(x: 15.2, y: 10.8), CGPoint(x: 8.8, y: 10.8)])
                    c.fill(outra, with: .color(Color(red: 0.25, green: 0.76, blue: 1)))
                    c.fill(Path(ellipseIn: CGRect(x: 10, y: 0.5, width: 4, height: 4)), with: .color(Color(red: 1, green: 0.31, blue: 0.6)))
                }
            }
        }
        .frame(width: 24, height: 24)
        .rotationEffect(.degrees(18))
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }
}
