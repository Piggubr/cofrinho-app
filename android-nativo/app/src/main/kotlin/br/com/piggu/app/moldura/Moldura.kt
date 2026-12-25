package br.com.piggu.app.moldura

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import br.com.piggu.app.R
import br.com.piggu.app.navegacao.Tela
import br.com.piggu.core.designsystem.Icone
import br.com.piggu.core.designsystem.R as Icones
import br.com.piggu.core.ui.Chapeu
import br.com.piggu.core.ui.ChapeuDoPiggu

/** O que a moldura mostra da pessoa e da conta. */
data class PerfilDaMoldura(
    val nome: String,
    val email: String,
    val ehTitular: Boolean,
    val premium: Boolean,
    /** Módulos de estilo de vida ligados; nulo liga todos. */
    val modulos: List<String>?,
    /** "1 BRL = US$ 0,1786", quando a cotação está ligada no Perfil. */
    val cotacao: String? = null,
    val cotacaoDesatualizada: Boolean = false,
    /** Falso: o Mais mostra o aviso de confirmar, com o reenviar. Ausente conta como confirmado. */
    val emailConfirmado: Boolean = true,
    /** Falso: o Mais oferece informar o documento (opcional), como o Perfil do site. */
    val cpfInformado: Boolean = true,
    /** A arte do ícone escolhido no Perfil, para a marca do topo; nulo é o padrão. */
    @param:DrawableRes val marca: Int? = null,
    /** O banner do plano gratuito no Painel e nos Lançamentos (D-180, `deveMostrarAnuncios`). */
    val mostraAnuncios: Boolean = false,
    /** Gorro ou chapéu de festa no porquinho do topo (D-208); nulo é sem enfeite. */
    val chapeu: Chapeu? = null,
)

/** Como o menu aparece pela largura da janela (WindowSizeClass). */
enum class FormaDoMenu { Barra, Trilho, Gaveta }

@Composable
fun formaDoMenu(): FormaDoMenu {
    val classe = currentWindowAdaptiveInfo().windowSizeClass
    return when {
        classe.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> FormaDoMenu.Gaveta
        classe.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> FormaDoMenu.Trilho
        else -> FormaDoMenu.Barra
    }
}

/**
 * A moldura do app logado (layout/shell): o topo, o menu e o + de lançar.
 *
 * <p>No celular, a barra de abas embaixo (Painel, Gastos, Receitas, Relatórios e Mais). No
 * tablet ou no dobrável aberto, o trilho com as mesmas abas; na tela larga, a gaveta fixa com
 * os grupos do menu, como a coluna do site no computador.</p>
 *
 * @param abaAtual a aba marcada (a tela de cima da pilha, se for uma aba).
 * @param abrir troca de aba (nativa) ou abre a tela no site.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Moldura(
    perfil: PerfilDaMoldura,
    abaAtual: Tela?,
    demo: Boolean,
    abrir: (Tela) -> Unit,
    lancarGasto: () -> Unit,
    lancarReceita: () -> Unit,
    sair: () -> Unit,
    avisos: SnackbarHostState,
    buscar: () -> Unit,
    perguntar: () -> Unit,
    /** O tour aberto: o balão sai do alvo do passo, ou um diálogo no centro quando não há alvo. */
    tour: TourAberto? = null,
    conteudo: @Composable () -> Unit,
) {
    val forma = formaDoMenu()
    val tourNaTela = tour?.naMoldura(forma)
    var opcoesAbertas by remember { mutableStateOf(false) }

    val principal: @Composable () -> Unit = {
        Scaffold(
            topBar = {
                Column {
                    if (demo) FaixaDaDemo()
                    Topo(
                        perfil = perfil,
                        demo = demo,
                        irAoPainel = { abrir(Tela.Painel) },
                        buscar = buscar,
                        perguntar = perguntar,
                        tour = tourNaTela,
                    )
                }
            },
            bottomBar = {
                // O banner do plano gratuito (D-180): acima da barra de abas ou, com o trilho e a
                // gaveta, no pé do conteúdo. Só no Painel e nos Lançamentos.
                val anuncio = perfil.mostraAnuncios && abaAtual in ABAS_COM_ANUNCIO
                if (forma == FormaDoMenu.Barra) {
                    Column {
                        if (anuncio) BannerDeAnuncio()
                        BarraDeAbas(abaAtual, abrir, tourNaTela)
                    }
                } else if (anuncio) {
                    BannerDeAnuncio(Modifier.navigationBarsPadding())
                }
            },
            floatingActionButton = {
                AncoraDoTour(AlvoDoTour.Lancar, tourNaTela, TooltipAnchorPosition.Above) {
                    FloatingActionButton(onClick = { opcoesAbertas = true }) {
                        Icon(painterResource(Icone.Mais.desenho), stringResource(R.string.lancar))
                    }
                }
            },
            snackbarHost = { SnackbarHost(avisos) },
            // As barras do sistema ficam com a moldura; o conteúdo recebe só a folga dela.
            contentWindowInsets = WindowInsets(0),
        ) { folga ->
            Box(Modifier.padding(folga).fillMaxSize()) { conteudo() }
        }
    }

    when (forma) {
        FormaDoMenu.Barra -> principal()
        FormaDoMenu.Trilho -> Row(Modifier.fillMaxSize()) {
            TrilhoDeAbas(abaAtual, abrir, tourNaTela)
            Box(Modifier.weight(1f)) { principal() }
        }
        FormaDoMenu.Gaveta -> PermanentNavigationDrawer(
            drawerContent = { GavetaDoMenu(perfil, abaAtual, abrir, sair, tourNaTela) },
            content = principal,
        )
    }

    if (tourNaTela != null && tourNaTela.alvo == null) DialogoDoTour(tourNaTela)

    if (opcoesAbertas) {
        // As opções do + (D-098 do iOS): gasto e receita, de qualquer aba.
        ModalBottomSheet(onDismissRequest = { opcoesAbertas = false }) {
            Text(
                stringResource(R.string.lancar_titulo),
                Modifier.padding(horizontal = 24.dp, vertical = 8.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            OpcaoDoLancar(R.string.lancar_gasto, Icone.Lapis.desenho) { opcoesAbertas = false; lancarGasto() }
            OpcaoDoLancar(R.string.lancar_receita, Icone.Entrada.desenho) { opcoesAbertas = false; lancarReceita() }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun OpcaoDoLancar(rotulo: Int, icone: Int, aoTocar: () -> Unit) {
    ListItem(
        headlineContent = { Text(stringResource(rotulo)) },
        leadingContent = { Icon(painterResource(icone), null) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickableComPapel(Role.Button, aoTocar),
    )
}

@Composable
private fun FaixaDaDemo() {
    Surface(color = MaterialTheme.colorScheme.tertiaryContainer) {
        Text(
            stringResource(R.string.faixa_demo),
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }
}

/** Topo das abas (D-097 do iOS): a marca volta ao Painel, a cotação e, à direita, a busca e o assistente. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Topo(perfil: PerfilDaMoldura, demo: Boolean, irAoPainel: () -> Unit, buscar: () -> Unit, perguntar: () -> Unit, tour: TourAberto?) {
    TopAppBar(
        // A faixa da demonstração já desce da barra de status: o topo não soma a folga de novo.
        windowInsets = if (demo) TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Horizontal) else TopAppBarDefaults.windowInsets,
        navigationIcon = {
            // O chapéu de fim de ano fica fora do botão, que recorta o que passa do círculo (D-208).
            Box {
                IconButton(irAoPainel) { MarcaDoApp(Modifier.size(36.dp), stringResource(R.string.voltar_ao_painel), perfil.marca) }
                perfil.chapeu?.let { ChapeuDoPiggu(it, Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = 1.dp)) }
            }
        },
        title = {
            perfil.cotacao?.let { cotacao ->
                val dica = stringResource(if (perfil.cotacaoDesatualizada) R.string.cotacao_desatualizada else R.string.cotacao_referencia)
                Column {
                    Text(cotacao, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(dica, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        },
        actions = {
            AncoraDoTour(AlvoDoTour.Busca, tour, TooltipAnchorPosition.Below) {
                IconButton(buscar) { Icon(painterResource(Icone.Busca.desenho), stringResource(R.string.busca)) }
            }
            AncoraDoTour(AlvoDoTour.Assistente, tour, TooltipAnchorPosition.Below) {
                IconButton(perguntar) { Icon(painterResource(Icone.Brilho.desenho), stringResource(R.string.assistente)) }
            }
        },
    )
}

/** O ícone do app (as camadas do ícone adaptativo), recortado em círculo. */
@Composable
fun MarcaDoApp(modifier: Modifier = Modifier, descricao: String? = null, @DrawableRes marca: Int? = null) {
    if (marca != null) {
        Image(painterResource(marca), descricao, modifier.clip(CircleShape))
        return
    }
    // Sem mergeDescendants: a descrição sobe para o botão em volta, que o TalkBack lê.
    Box(modifier.clip(CircleShape)) {
        Image(painterResource(R.mipmap.ic_launcher_background), descricao, Modifier.fillMaxSize().scale(1.5f))
        Image(painterResource(R.mipmap.ic_launcher_foreground), null, Modifier.fillMaxSize().scale(1.5f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraDeAbas(abaAtual: Tela?, abrir: (Tela) -> Unit, tour: TourAberto?) {
    NavigationBar {
        Abas.forEach { (tela, rotulo, icone, marcadaEm) ->
            NavigationBarItem(
                selected = abaAtual in marcadaEm,
                onClick = { abrir(tela) },
                // O rótulo ao lado já é lido pelo TalkBack; descrever o ícone repetiria.
                icon = { AncoraDoTour(AlvoDoTour.da(tela), tour, TooltipAnchorPosition.Above) { Icon(painterResource(icone), null) } },
                // Na tela estreita ou com a fonte grande, o rótulo diminui até caber, em vez de virar "Relató…".
                label = {
                    Text(
                        stringResource(rotulo),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = MaterialTheme.typography.labelMedium.fontSize),
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrilhoDeAbas(abaAtual: Tela?, abrir: (Tela) -> Unit, tour: TourAberto?) {
    NavigationRail(Modifier.statusBarsPadding()) {
        Spacer(Modifier.height(8.dp))
        Abas.forEach { (tela, rotulo, icone, marcadaEm) ->
            NavigationRailItem(
                selected = abaAtual in marcadaEm,
                onClick = { abrir(tela) },
                icon = { AncoraDoTour(AlvoDoTour.da(tela), tour, TooltipAnchorPosition.Right) { Icon(painterResource(icone), null) } },
                label = { Text(stringResource(rotulo)) },
            )
        }
    }
}

/** As abas do celular, com os desenhos da barra (SIMBOLOS de shell.ts) e o Mais no fim. */
/** Uma aba da barra; fica marcada também nas telas de [marcadaEm] (Receitas marca Lançamentos). */
private data class Aba(val tela: Tela, val rotulo: Int, val icone: Int, val marcadaEm: Set<Tela> = setOf(tela))

/** Painel, Lançamentos (gastos e receitas), Planejar (com os relatórios) e Mais: a opção A do redesenho (D-164). */
/** As abas onde o banner do plano gratuito pode aparecer (D-180). */
internal val ABAS_COM_ANUNCIO: Set<Tela> = setOf(Tela.Painel, Tela.Gastos, Tela.Receitas)

private val Abas: List<Aba> = listOf(
    Aba(Tela.Painel, R.string.tela_painel, Icones.drawable.ic_painel),
    Aba(Tela.Gastos, R.string.tela_lancamentos, Icones.drawable.ic_gastos, setOf(Tela.Gastos, Tela.Receitas)),
    Aba(Tela.Planejar, R.string.tela_planejar, Icones.drawable.ic_alvo, setOf(Tela.Planejar, Tela.Relatorios)),
    Aba(Tela.Mais, R.string.tela_mais, Icones.drawable.ic_mais),
)

/** Gaveta fixa da tela larga: o Perfil, os grupos do menu inteiros e o Sair, como a coluna do site. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GavetaDoMenu(perfil: PerfilDaMoldura, abaAtual: Tela?, abrir: (Tela) -> Unit, sair: () -> Unit, tour: TourAberto?) {
    val grupos = gruposVisiveis(perfil.ehTitular, perfil.modulos)
    val lista = rememberLazyListState()
    // O item que o tour aponta pode estar fora da tela: a gaveta rola até ele (o cartão e os títulos contam).
    LaunchedEffect(tour?.alvo) {
        val tela = tour?.alvo?.tela ?: return@LaunchedEffect
        var indice = 1
        for ((_, itens) in grupos) {
            val i = itens.indexOfFirst { it.tela == tela }
            if (i >= 0) return@LaunchedEffect lista.animateScrollToItem(indice + 1 + i)
            indice += 1 + itens.size
        }
    }
    PermanentDrawerSheet(Modifier.width(300.dp)) {
        LazyColumn(Modifier.statusBarsPadding().padding(horizontal = 12.dp), lista) {
            item { CartaoDoPerfil(perfil) { abrir(Tela.Perfil) } }
            grupos.forEach { (grupo, itens) ->
                item {
                    Text(
                        stringResource(grupo.titulo),
                        Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp).semantics { heading() },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                itens.forEach { item ->
                    item {
                        NavigationDrawerItem(
                            label = { Text(stringResource(item.rotulo)) },
                            icon = {
                                AncoraDoTour(AlvoDoTour.da(item.tela), tour, TooltipAnchorPosition.Right) {
                                    Icon(painterResource(item.icone.desenho), null)
                                }
                            },
                            badge = { if (!item.tela.nativa) IconeAbreFora() },
                            selected = abaAtual == item.tela,
                            onClick = { abrir(item.tela) },
                        )
                    }
                }
            }
            item {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    label = { Text(stringResource(R.string.sair)) },
                    icon = { Icon(painterResource(Icone.Sair.desenho), null) },
                    selected = false,
                    onClick = sair,
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

