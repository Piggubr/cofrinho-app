package br.com.piggu.app

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import br.com.piggu.core.datastore.PreferenciasDoAparelho
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Um relógio que a gente adianta, como o app que fica aberto de um dia para o outro. */
private class RelogioDeTeste(var agora: Instant) : Clock() {
    override fun getZone(): ZoneId = FUSO
    override fun withZone(zone: ZoneId): Clock = this
    override fun instant(): Instant = agora
    fun irPara(ano: Int, mes: Int, dia: Int) {
        agora = ZonedDateTime.of(ano, mes, dia, 10, 0, 0, 0, FUSO).toInstant()
    }

    companion object {
        val FUSO: ZoneId = ZoneId.of("America/Sao_Paulo")
    }
}

// D-208: a data é relida ao voltar ao app; o confete sai uma vez por ano neste aparelho.
class EnfeitesDoAppTest {
    @get:Rule val pasta = TemporaryFolder()

    private fun kotlinx.coroutines.test.TestScope.abrir(relogio: Clock) = EnfeitesDoApp(
        PreferenciasDoAparelho(PreferenceDataStoreFactory.create(scope = backgroundScope, produceFile = { pasta.root.resolve("a.preferences_pb") })),
        relogio,
    )

    @Test
    fun `voltar ao app no dia 1 troca o gorro pelo chapeu e solta o confete uma vez`() = runTest {
        val relogio = RelogioDeTeste(Instant.EPOCH).apply { irPara(2026, 12, 26) }
        val enfeites = abrir(relogio)
        assertTrue(enfeites.hoje.value.neve)
        assertFalse(enfeites.pedirConfete())

        relogio.irPara(2027, 1, 1)
        enfeites.voltou()

        assertFalse(enfeites.hoje.value.neve)
        assertTrue(enfeites.hoje.value.chapeu)
        assertTrue(enfeites.pedirConfete())
        assertFalse(enfeites.pedirConfete())

        relogio.irPara(2028, 1, 2)
        assertTrue(enfeites.pedirConfete())
        assertEquals(2028, enfeites.hoje.value.anoDaMeta)
    }
}
