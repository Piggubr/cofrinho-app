package br.com.piggu.core.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PreferenciasDoAparelhoTest {
    @get:Rule val pasta = TemporaryFolder()

    @Test
    fun `trava e esconder nos recentes comecam desligados e guardam a escolha`() = runTest {
        val preferencias = PreferenciasDoAparelho(PreferenceDataStoreFactory.create(scope = backgroundScope, produceFile = { pasta.root.resolve("a.preferences_pb") }))
        assertFalse(preferencias.travar.first())
        assertFalse(preferencias.esconderNosRecentes.first())
        preferencias.mudarTravar(true)
        preferencias.mudarEsconderNosRecentes(true)
        assertTrue(preferencias.travar.first())
        assertTrue(preferencias.esconderNosRecentes.first())
    }

    @Test
    fun `enfeites comecam ligados e lembram o confete e o cartao fechado`() = runTest {
        val preferencias = PreferenciasDoAparelho(PreferenceDataStoreFactory.create(scope = backgroundScope, produceFile = { pasta.root.resolve("b.preferences_pb") }))
        assertTrue(preferencias.enfeites.first())
        assertEquals(0, preferencias.confeteAno.first())
        assertEquals(0, preferencias.metaAnoFechado.first())
        preferencias.mudarEnfeites(false)
        preferencias.marcarConfete(2027)
        preferencias.fecharMeta(2027)
        assertFalse(preferencias.enfeites.first())
        assertEquals(2027, preferencias.confeteAno.first())
        assertEquals(2027, preferencias.metaAnoFechado.first())
    }
}
