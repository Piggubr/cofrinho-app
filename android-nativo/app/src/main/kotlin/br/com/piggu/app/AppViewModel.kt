package br.com.piggu.app

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.piggu.app.moldura.PerfilDaMoldura
import br.com.piggu.core.data.EstadoDaSessao
import br.com.piggu.core.data.Pendencia
import br.com.piggu.core.data.Sessao
import br.com.piggu.core.data.deveMostrarAnuncios
import br.com.piggu.core.data.ehPremium
import br.com.piggu.core.data.ehTitular
import br.com.piggu.core.data.modulosLigados
import br.com.piggu.core.data.pendencia
import br.com.piggu.core.datastore.ConversaGuardada
import br.com.piggu.core.datastore.PreferenciasDoAparelho
import br.com.piggu.core.designsystem.ModoDeCor
import br.com.piggu.core.designsystem.VarianteDeCor
import br.com.piggu.core.model.Cotacao
import br.com.piggu.core.model.Usuario
import br.com.piggu.core.network.AvisoDeVersao
import br.com.piggu.core.network.ServicoDeFinancas
import br.com.piggu.core.ui.chapeuDoDia
import br.com.piggu.core.ui.enfeitesDe
import br.com.piggu.core.ui.formatos.formatarCotacao
import br.com.piggu.feature.login.esquecerAContaDoGoogle
import br.com.piggu.feature.perfil.IconeDoApp
import br.com.piggu.feature.perfil.IconesDoApp
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** O que a raiz do app mostra: login, pendência, a moldura ou o "atualize". */
sealed interface Raiz {
    data object Abrindo : Raiz
    data object Login : Raiz
    data class Pendente(val pendencia: Pendencia) : Raiz
    data class Logado(val perfil: PerfilDaMoldura) : Raiz
    data object Atualizar : Raiz
}

data class EstadoDoApp(
    val raiz: Raiz = Raiz.Abrindo,
    val cor: VarianteDeCor = VarianteDeCor.Chiclete,
    val modo: ModoDeCor = ModoDeCor.Automatico,
    val coresDoCelular: Boolean = false,
    val fundoPreto: Boolean = false,
    /** O Premium acabou e a cor voltou ao padrão: a moldura avisa uma vez. */
    val avisarCorPadrao: Boolean = false,
    /** Neve do Natal (D-208), com os enfeites ligados; o movimento reduzido a tela confere. */
    val neve: Boolean = false,
)

@HiltViewModel
class AppViewModel @Inject constructor(
    @ApplicationContext private val contexto: Context,
    private val sessao: Sessao,
    private val preferencias: PreferenciasDoAparelho,
    private val financas: ServicoDeFinancas,
    private val conversa: ConversaGuardada,
    private val iconesDoApp: IconesDoApp,
    aviso: AvisoDeVersao,
) : ViewModel() {

    private val cotacao = MutableStateFlow<Cotacao?>(null)

    /** Os enfeites do dia em que o app abriu (D-208). */
    private val hoje = enfeitesDe(LocalDate.now())

    private val confeteNaTela = MutableStateFlow(false)

    /** Confete do Ano Novo: uns 4 segundos, uma vez por ano neste aparelho. */
    val confete: StateFlow<Boolean> = confeteNaTela

    /** A tela pede ao abrir, só sem o movimento reduzido: com ele, o ano não é marcado. */
    fun pedirConfete() {
        if (!hoje.confete) return
        viewModelScope.launch {
            val ano = LocalDate.now().year
            if (!preferencias.enfeites.first() || preferencias.confeteAno.first() == ano) return@launch
            preferencias.marcarConfete(ano)
            confeteNaTela.value = true
            delay(4_000)
            confeteNaTela.value = false
        }
    }

    val estado: StateFlow<EstadoDoApp> = combine(
        sessao.estado,
        aviso.precisaAtualizar,
        combine(preferencias.cor, preferencias.modo, preferencias.coresDoCelular, preferencias.fundoPreto, preferencias.voltouAoPadrao, ::Aparencia),
        cotacao,
        combine(iconesDoApp.escolhido, preferencias.enfeites, ::Pair),
    ) { sessao, atualizar, aparencia, cotacao, (icone, enfeitesLigados) ->
        val enfeites = hoje.takeIf { enfeitesLigados }
        val usuario = (sessao as? EstadoDaSessao.Logado)?.usuario
        EstadoDoApp(
            raiz = when {
                atualizar -> Raiz.Atualizar
                sessao is EstadoDaSessao.Verificando -> Raiz.Abrindo
                usuario == null -> Raiz.Login
                usuario.pendencia != null -> Raiz.Pendente(usuario.pendencia!!)
                else -> Raiz.Logado(usuario.paraAMoldura(cotacao).copy(marca = icone.previa.takeIf { icone != IconeDoApp.Padrao }, chapeu = enfeites?.chapeuDoDia))
            },
            // Antes do login o plano não se sabe: a cor escolhida vale (tema.ts).
            cor = VarianteDeCor.deId(aparencia.cor).efetiva(usuario?.ehPremium),
            modo = ModoDeCor.deId(aparencia.modo),
            coresDoCelular = aparencia.coresDoCelular,
            fundoPreto = aparencia.fundoPreto,
            avisarCorPadrao = aparencia.voltou,
            neve = enfeites?.neve == true,
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, EstadoDoApp())

    init {
        viewModelScope.launch { sessao.restaurar() }
        // Premium que acabou: a cor Premium volta ao Chiclete e a moldura avisa (marcarQueVoltouAoPadrao).
        viewModelScope.launch {
            sessao.estado.map { (it as? EstadoDaSessao.Logado)?.usuario?.ehPremium }.distinctUntilChanged().collect { premium ->
                if (premium == false && VarianteDeCor.deId(preferencias.cor.first()).premium) {
                    preferencias.voltarAoPadrao(VarianteDeCor.Chiclete.id)
                }
                // O ícone Premium também volta ao padrão (o Clássico, grátis, fica).
                if (premium != null) iconesDoApp.voltarAoPadraoSemPremium(premium)
            }
        }
        // Saiu, apagou a conta ou a sessão caiu: o próximo "Entrar com o Google" pergunta a conta de novo.
        viewModelScope.launch {
            sessao.estado.map { it is EstadoDaSessao.Deslogado }.distinctUntilChanged().collect { deslogado ->
                if (deslogado) {
                    esquecerAContaDoGoogle(contexto)
                    // A conversa com o assistente traz números da família: sai junto com a conta.
                    conversa.esquecerConversa()
                }
            }
        }
        // A cotação do topo, refeita quando a pessoa troca as moedas ou liga a cotação no Perfil.
        viewModelScope.launch {
            sessao.estado.map { (it as? EstadoDaSessao.Logado)?.usuario?.preferencias }.distinctUntilChanged().collect { prefs ->
                val de = prefs?.moedaCotacao ?: prefs?.moeda
                val para = prefs?.moedaConversao
                cotacao.value = if (prefs?.mostrarCotacao != true || de == null || para == null || de == para) {
                    null
                } else {
                    // A cotação é informativa: sem ela o app segue normalmente.
                    runCatching { financas.consultarCotacao(de, para) }.getOrNull()
                }
            }
        }
    }

    fun avisouCorPadrao() {
        viewModelScope.launch { preferencias.esquecerQueVoltouAoPadrao() }
    }

    /** Os gastos guardados sem internet ficam e vão quando a pessoa entrar de novo, como no iOS (D-123). */
    fun sair() {
        viewModelScope.launch { sessao.sair() }
    }

    private data class Aparencia(val cor: String?, val modo: String?, val coresDoCelular: Boolean, val fundoPreto: Boolean, val voltou: Boolean)
}

/** A moldura da conta. O banner (D-180) é refeito a cada mudança da sessão: assinou, some na hora. */
internal fun Usuario.paraAMoldura(cotacao: Cotacao?, demo: Boolean = BuildConfig.FLAVOR == "demo") = PerfilDaMoldura(
    nome = nome,
    email = email,
    ehTitular = ehTitular,
    premium = ehPremium,
    modulos = modulosLigados,
    cotacao = cotacao?.let { formatarCotacao(it.de, it.para, it.taxa) },
    cotacaoDesatualizada = cotacao?.desatualizada == true,
    emailConfirmado = emailConfirmado != false,
    cpfInformado = cpfInformado != false,
    mostraAnuncios = deveMostrarAnuncios(demo),
)
