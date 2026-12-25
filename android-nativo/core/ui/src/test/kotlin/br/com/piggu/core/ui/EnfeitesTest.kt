package br.com.piggu.core.ui

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

// enfeites.spec.ts e EnfeitesTests.swift: a data do aparelho diz o que vale (D-208).
class EnfeitesTest {

    @Test
    fun `as bordas das datas`() {
        // data, neve e gorro, chapeu, confete, ano da meta
        val casos = listOf(
            listOf(LocalDate.of(2026, 11, 30), false, false, false, null),
            listOf(LocalDate.of(2026, 12, 1), true, false, false, null),
            listOf(LocalDate.of(2026, 12, 26), true, false, false, null),
            listOf(LocalDate.of(2026, 12, 27), false, true, false, 2027),
            listOf(LocalDate.of(2026, 12, 31), false, true, false, 2027),
            listOf(LocalDate.of(2027, 1, 1), false, true, true, 2027),
            listOf(LocalDate.of(2027, 1, 6), false, true, true, 2027),
            listOf(LocalDate.of(2027, 1, 7), false, false, false, 2027),
            listOf(LocalDate.of(2027, 1, 31), false, false, false, 2027),
            listOf(LocalDate.of(2027, 2, 1), false, false, false, null),
        )
        for (caso in casos) {
            val natal = caso[1] as Boolean
            assertEquals(
                caso[0].toString(),
                Enfeites(natal, natal, caso[2] as Boolean, caso[3] as Boolean, caso[4] as Int?),
                enfeitesDe(caso[0] as LocalDate),
            )
        }
    }
}
