package br.com.piggu.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Enfeites de fim de ano (D-208): a data do aparelho diz o que vale, todo ano. Quem desenha aplica
 * a chave do Perfil e o movimento reduzido. As mesmas datas do site e do iOS.
 */
data class Enfeites(
    /** Neve e gorro: 1/12 a 26/12. */
    val neve: Boolean,
    val gorro: Boolean,
    /** Chapéu de festa: 27/12 a 6/1. */
    val chapeu: Boolean,
    /** Confete na primeira abertura entre 1/1 e 6/1. */
    val confete: Boolean,
    /** Cartão "Meta para AAAA": 27/12 a 31/1, com o ano que começa. */
    val anoDaMeta: Int?,
)

fun enfeitesDe(hoje: LocalDate): Enfeites {
    val natal = hoje.monthValue == 12 && hoje.dayOfMonth <= 26
    val fimDeDezembro = hoje.monthValue == 12 && hoje.dayOfMonth >= 27
    val comecoDeJaneiro = hoje.monthValue == 1 && hoje.dayOfMonth <= 6
    return Enfeites(
        neve = natal,
        gorro = natal,
        chapeu = fimDeDezembro || comecoDeJaneiro,
        confete = comecoDeJaneiro,
        anoDaMeta = when {
            fimDeDezembro -> hoje.year + 1
            hoje.monthValue == 1 -> hoje.year
            else -> null
        },
    )
}

/** O que vai no porquinho do topo. */
enum class Chapeu { Gorro, Festa }

val Enfeites.chapeuDoDia: Chapeu? get() = when {
    gorro -> Chapeu.Gorro
    chapeu -> Chapeu.Festa
    else -> null
}

private class Pedaco(val x: Float, val atraso: Float, val duracao: Float, val tamanho: Float, val cor: Color, val giro: Float)

private fun pedacos(quantos: Int, cores: List<Color>, duracao: ClosedFloatingPointRange<Float>, tamanho: ClosedFloatingPointRange<Float>, atraso: ClosedFloatingPointRange<Float>) =
    List(quantos) { i ->
        fun sorteio(faixa: ClosedFloatingPointRange<Float>) = faixa.start + Random.nextFloat() * (faixa.endInclusive - faixa.start)
        Pedaco(Random.nextFloat(), sorteio(atraso), sorteio(duracao), sorteio(tamanho), cores[i % cores.size], 1f + Random.nextFloat() * 2f)
    }

/** O relógio da animação, em segundos desde que o enfeite entrou na tela. */
@Composable
private fun segundos(): State<Float> {
    val tempo = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val inicio = withFrameNanos { it }
        while (true) withFrameNanos { tempo.floatValue = (it - inicio) / 1e9f }
    }
    return tempo
}

/** Uns 30 flocos brancos com contorno na cor do tema (no fundo claro o branco sumiria). Sem toque e sem TalkBack. */
@Composable
fun NeveNaTela(modifier: Modifier = Modifier) {
    val flocos = remember { pedacos(30, listOf(Color.White), 8f..16f, 3f..7f, 0f..16f) }
    val contorno = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    val tempo = segundos()
    Canvas(modifier.fillMaxSize().clearAndSetSemantics {}) {
        val t = tempo.value
        for (floco in flocos) {
            val fase = ((t + floco.atraso) / floco.duracao) % 1f
            val raio = floco.tamanho.dp.toPx() / 2
            val centro = Offset(
                floco.x * size.width + sin(fase * 2 * PI.toFloat()) * 12.dp.toPx() + fase * 24.dp.toPx(),
                -10.dp.toPx() + fase * (size.height + 20.dp.toPx()),
            )
            drawCircle(Color.White.copy(alpha = 0.9f), raio, centro)
            drawCircle(contorno, raio, centro, style = Stroke(1.dp.toPx()))
        }
    }
}

/** Uns 80 papeizinhos coloridos que caem girando uma vez, em uns 4 segundos. */
@Composable
fun ConfeteNaTela(modifier: Modifier = Modifier) {
    val cores = listOf(Color(0xFFFF4F9A), Color(0xFFFFD23F), Color(0xFF3FC1FF), Color(0xFF7EE081), Color(0xFFB388FF))
    val confetes = remember { pedacos(80, cores, 2.2f..3.4f, 6f..12f, 0f..0.8f) }
    val tempo = segundos()
    Canvas(modifier.fillMaxSize().clearAndSetSemantics {}) {
        val t = tempo.value
        for (p in confetes) {
            val fase = ((t - p.atraso) / p.duracao).coerceIn(0f, 1f)
            if (fase <= 0f || fase >= 1f) continue
            val largura = p.tamanho.dp.toPx()
            translate(p.x * size.width - fase * 30.dp.toPx(), -16.dp.toPx() + fase * fase * (size.height + 32.dp.toPx())) {
                rotate(fase * 360f * p.giro, Offset.Zero) {
                    drawRect(p.cor.copy(alpha = if (fase > 0.85f) (1 - fase) / 0.15f else 1f), Offset(-largura / 2, -largura * 0.22f), Size(largura, largura * 0.45f))
                }
            }
        }
    }
}

/** Gorro de Papai Noel ou chapéu de festa, desenhado num quadro 24 × 24 como os do site e do iOS. */
@Composable
fun ChapeuDoPiggu(chapeu: Chapeu, modifier: Modifier = Modifier) {
    Canvas(modifier.size(22.dp).rotate(18f).clearAndSetSemantics {}) {
        scale(size.width / 24f, Offset.Zero) {
            when (chapeu) {
                Chapeu.Gorro -> {
                    val gorro = Path().apply {
                        moveTo(4f, 17f)
                        cubicTo(6f, 8f, 12f, 3f, 19f, 6f)
                        lineTo(16f, 9f)
                        cubicTo(13f, 9f, 11f, 12f, 11f, 17f)
                        close()
                    }
                    drawPath(gorro, Color(0xFFE53935))
                    drawRoundRect(Color.White, Offset(3f, 15.5f), Size(11f, 4f), CornerRadius(2f))
                    drawCircle(Color.White, 2.4f, Offset(19.5f, 6.5f))
                }
                Chapeu.Festa -> {
                    drawPath(Path().apply { moveTo(5f, 20f); lineTo(12f, 2f); lineTo(19f, 20f); close() }, Color(0xFFFFD23F))
                    drawPath(Path().apply { moveTo(7.5f, 14f); lineTo(16.5f, 14f); lineTo(17.6f, 17f); lineTo(6.4f, 17f); close() }, Color(0xFFFF4F9A))
                    drawPath(Path().apply { moveTo(9.6f, 8.5f); lineTo(14.4f, 8.5f); lineTo(15.2f, 10.8f); lineTo(8.8f, 10.8f); close() }, Color(0xFF3FC1FF))
                    drawCircle(Color(0xFFFF4F9A), 2f, Offset(12f, 2.5f))
                }
            }
        }
    }
}
