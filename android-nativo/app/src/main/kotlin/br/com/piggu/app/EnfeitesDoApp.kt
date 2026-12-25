package br.com.piggu.app

import br.com.piggu.core.datastore.PreferenciasDoAparelho
import br.com.piggu.core.ui.Enfeites
import br.com.piggu.core.ui.enfeitesDe
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Os enfeites de fim de ano do dia (D-208). A data é relida quando a pessoa volta ao app, porque
 * o app aberto no dia 31 continua vivo no dia 1.
 */
class EnfeitesDoApp @Inject constructor(private val preferencias: PreferenciasDoAparelho, private val relogio: Clock) {
    private val dia = MutableStateFlow(enfeitesDe(LocalDate.now(relogio)))
    val hoje: StateFlow<Enfeites> = dia

    /** Dois pedidos juntos (abrir e voltar) não podem ler o ano antes de o outro gravar. */
    private val umDeCada = Mutex()

    fun voltou() {
        dia.value = enfeitesDe(LocalDate.now(relogio))
    }

    /** Verdadeiro na primeira vez do ano em que o confete pode sair; marca o ano. */
    suspend fun pedirConfete(): Boolean = umDeCada.withLock {
        voltou()
        val ano = LocalDate.now(relogio).year
        if (!dia.value.confete || !preferencias.enfeites.first() || preferencias.confeteAno.first() == ano) return false
        preferencias.marcarConfete(ano)
        true
    }
}
