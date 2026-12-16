package br.com.piggu.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import br.com.piggu.app.navegacao.Destino
import br.com.piggu.app.navegacao.Tela
import br.com.piggu.app.navegacao.lerLink
import br.com.piggu.core.data.Pendencia
import br.com.piggu.core.ui.CasoDeErro
import br.com.piggu.core.ui.TelaDeErro
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import br.com.piggu.feature.calendario.TelaDoCalendario
import br.com.piggu.feature.login.DialogoDeExclusao
import br.com.piggu.feature.login.ExclusaoViewModel
import br.com.piggu.feature.perfil.TelaDoPerfil
import br.com.piggu.feature.familia.TelaDaFamilia
import br.com.piggu.feature.girlsmath.TelaDoGirlsMath
import br.com.piggu.feature.metas.TelaDasMinhasMetas
import br.com.piggu.feature.planejar.TelaDoPlanejar
import br.com.piggu.feature.plano.TelaDoPlano
import br.com.piggu.feature.premios.TelaDosPremios
import br.com.piggu.feature.fotos.TelaDasFotos
import br.com.piggu.feature.listas.compras.TelaDeCompras
import br.com.piggu.feature.listas.filmes.TelaDeFilmes
import br.com.piggu.feature.listas.lugares.TelaDeLugares
import br.com.piggu.feature.contas.TelaDasContasECartoes
import br.com.piggu.feature.contasfixas.TelaDasContasDoMes
import br.com.piggu.feature.orcamentos.TelaDoOrcamento
import br.com.piggu.core.ui.formatos.lerValor
import br.com.piggu.feature.legal.DocumentoLegal
import br.com.piggu.feature.legal.TelaDeTextoLegal
import br.com.piggu.feature.login.TelaDeConfirmarEmail
import br.com.piggu.feature.login.TelaDeEsqueciASenha
import br.com.piggu.feature.login.TelaDeLogin
import br.com.piggu.feature.login.TelaDeSenhaNova
import br.com.piggu.feature.login.TelaDoAceite
import br.com.piggu.feature.login.cadastro.FormularioDeCadastro
import br.com.piggu.feature.login.cpf.TelaDoCpf
import br.com.piggu.feature.login.sobrevoce.TelaSobreVoce
import kotlinx.coroutines.flow.Flow

/** Volta a pilha só para [base], como depois de entrar ou de trocar a senha. */
private fun MutableList<NavKey>.recomecar(base: Tela) {
    clear()
    add(base)
}

private fun MutableList<NavKey>.voltar(base: Tela) {
    if (size > 1) removeAt(lastIndex) else recomecar(base)
}

/**
 * As telas cheias, fora da moldura: a entrada (A3), os textos legais e as de erro. Usada sem
 * sessão, com uma pendência e por cima das abas.
 *
 * @param base a tela de baixo da pilha, para onde "voltar" e "entrar" levam.
 */
@Composable
fun TelaCheia(
    tela: Tela,
    pilha: MutableList<NavKey>,
    base: Tela,
    sair: () -> Unit,
    organizarPainel: () -> Unit = {},
    abrirTour: () -> Unit = {},
    avisoDoEmail: @Composable () -> Unit = {},
) {
    fun abrir(destino: Tela) { pilha.abrirSemRepetir(destino) }
    val voltar = { pilha.voltar(base) }
    when (tela) {
        Tela.Entrar -> TelaDeLogin(
            esqueciASenha = { abrir(Tela.EsqueciSenha) },
            abrirTermos = { abrir(Tela.Termos) },
            abrirPrivacidade = { abrir(Tela.Privacidade) },
            cadastro = { aoCriar ->
                FormularioDeCadastro(aoCriar = aoCriar, abrirTermos = { abrir(Tela.Termos) }, abrirPrivacidade = { abrir(Tela.Privacidade) })
            },
        )
        Tela.EsqueciSenha -> TelaDeEsqueciASenha(voltarParaEntrar = voltar)
        is Tela.RedefinirSenha -> TelaDeSenhaNova(
            tela.token,
            entrar = { pilha.recomecar(base) },
            pedirOutroLink = { pilha.recomecar(base); abrir(Tela.EsqueciSenha) },
        )
        is Tela.ConfirmarEmail -> TelaDeConfirmarEmail(tela.token, abrirOPiggu = { pilha.recomecar(base) })
        Tela.Termos, Tela.Privacidade -> TelaDeTextoLegal(
            if (tela == Tela.Termos) DocumentoLegal.Termos else DocumentoLegal.Privacidade,
            voltar = voltar,
            abrirLinkInterno = { caminho ->
                // Um texto aponta para o outro (/privacidade nos Termos); o resto é do site.
                val destino = (lerLink(caminho, ::lerValor) as? Destino.Abrir)?.tela
                if (destino == Tela.Termos || destino == Tela.Privacidade) abrir(destino)
            },
        )
        Tela.Aceite -> TelaDoAceite(abrirTermos = { abrir(Tela.Termos) }, abrirPrivacidade = { abrir(Tela.Privacidade) })
        Tela.SobreVoce -> TelaSobreVoce(sair = sair)
        Tela.Cpf -> TelaDoCpf(voltar = voltar)
        // Organização (A5), abertas pelo Mais e pela gaveta.
        Tela.ContasFixas -> TelaDasContasDoMes(voltar = voltar)
        Tela.Orcamentos -> TelaDoOrcamento(voltar = voltar, abrirPremium = { abrir(Tela.Plano) })
        Tela.Calendario -> TelaDoCalendario(voltar = voltar)
        Tela.ContasECartoes -> TelaDasContasECartoes(voltar = voltar, abrirPremium = { abrir(Tela.Plano) })
        // Metas e conta (A6).
        Tela.Metas -> TelaDasMinhasMetas(voltar = voltar)
        Tela.GirlsMath -> TelaDoGirlsMath(voltar = voltar)
        Tela.Planejar -> TelaDoPlanejar(voltar = voltar, abrirTela = { caminho -> (lerLink(caminho, ::lerValor) as? Destino.Abrir)?.tela?.let(::abrir) })
        Tela.Premios -> TelaDosPremios(voltar = voltar)
        Tela.Familia -> TelaDaFamilia(voltar = voltar, abrirPremium = { abrir(Tela.Plano) })
        Tela.Plano -> TelaDoPlano(voltar = voltar)
        // Estilo de vida (A7).
        Tela.Compras -> TelaDeCompras(voltar = voltar)
        Tela.Lugares -> TelaDeLugares(voltar = voltar)
        Tela.Filmes -> TelaDeFilmes(voltar = voltar)
        Tela.Feed -> TelaDasFotos(voltar = voltar, abrirPremium = { abrir(Tela.Plano) })
        Tela.Perfil -> {
            val exclusao: ExclusaoViewModel = hiltViewModel()
            TelaDoPerfil(
                voltar = voltar,
                organizarPainel = organizarPainel,
                excluirConta = exclusao::abrir,
                avisoDoEmail = avisoDoEmail,
                abrirPremium = { abrir(Tela.Plano) },
                abrirTour = abrirTour,
            )
            DialogoDeExclusao(exclusao)
        }
        Tela.Erro -> TelaDeErro(CasoDeErro.Servidor, irParaOInicio = { pilha.recomecar(base) }, voltarOuTentar = voltar)
        else -> TelaDeErro(CasoDeErro.NaoEncontrada, irParaOInicio = { pilha.recomecar(base) }, voltarOuTentar = voltar)
    }
}

/** Uma pilha só de telas cheias, com a navegação de voltar do sistema. */
@Composable
private fun PilhaDeTelasCheias(base: Tela, links: Flow<Destino>, aceita: (Tela) -> Boolean, sair: () -> Unit, guardar: (Destino) -> Unit) {
    val pilha = rememberNavBackStack(base)
    LaunchedEffect(links) {
        links.collect { destino ->
            val tela = (destino as? Destino.Abrir)?.tela
            // O que só abre com sessão (lançar gasto, uma tela do app) espera o login.
            if (tela != null && aceita(tela)) pilha.abrirSemRepetir(tela) else guardar(destino)
        }
    }
    NavDisplay(
        backStack = pilha,
        onBack = { pilha.voltar(base) },
        entryProvider = { chave -> NavEntry(chave) { TelaCheia(chave as Tela, pilha, base, sair) } },
    )
}

/** Sem sessão: o login e as telas abertas (os links do e-mail e os textos legais). */
@Composable
fun EntradaSemSessao(links: Flow<Destino>, guardarLink: (Destino) -> Unit = {}) {
    PilhaDeTelasCheias(Tela.Entrar, links, aceita = Tela::aberta, sair = {}, guardar = guardarLink)
}

/** O que falta antes do resto (termosGuard): o aceite, ou o "Sobre você"; os textos legais abrem por cima. */
@Composable
fun PendenciaDaConta(pendencia: Pendencia, links: Flow<Destino>, sair: () -> Unit, guardarLink: (Destino) -> Unit = {}) {
    val base = if (pendencia == Pendencia.Termos) Tela.Aceite else Tela.SobreVoce
    PilhaDeTelasCheias(base, links, aceita = { it == Tela.Termos || it == Tela.Privacidade }, sair = sair, guardar = guardarLink)
}
