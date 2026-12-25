package com.piggu.identity.whatsapp;

import com.piggu.identity.whatsapp.LeitorDeMensagem.Lancamento;
import com.piggu.identity.whatsapp.LeitorDeMensagem.Tipo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class LeitorDeMensagemTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            gastei 35,90 no uber             | GASTO   | 35.90   | Uber
            mercado 120                      | GASTO   | 120     | Mercado
            R$ 1.234,56 aluguel              | GASTO   | 1234.56 | Aluguel
            paguei 15.50 de padaria          | GASTO   | 15.50   | Padaria
            farmácia 1.500                   | GASTO   | 1500    | Farmácia
            recebi 2.500 de salário          | RECEITA | 2500    | Salário
            Salario 3000                     | RECEITA | 3000    | Salario
            ganhei 50 reais da vó            | RECEITA | 50      | Vó
            gastei 20                        | GASTO   | 20      | Gasto pelo WhatsApp
            """)
    void le_valor_tipo_e_descricao(String texto, Tipo tipo, BigDecimal valor, String descricao) {
        Lancamento lido = LeitorDeMensagem.ler(texto).orElseThrow();
        assertThat(lido.tipo()).isEqualTo(tipo);
        assertThat(lido.valor()).isEqualByComparingTo(valor);
        assertThat(lido.descricao()).isEqualTo(descricao);
    }

    @ParameterizedTest
    @ValueSource(strings = {"oi", "quanto gastei esse mês?", "0", "uber 0,00", ""})
    void sem_valor_nao_lanca(String texto) {
        assertThat(LeitorDeMensagem.ler(texto)).isEmpty();
    }
}
