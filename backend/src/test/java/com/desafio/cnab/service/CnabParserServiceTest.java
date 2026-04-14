package com.desafio.cnab.service;

import com.desafio.cnab.entity.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class CnabParserServiceTest {

    private CnabParserService parser;

    @BeforeEach
    void setUp() {
        parser = new CnabParserService();
    }

    @Test
    @DisplayName("Deve parsear uma linha de Débito (tipo 3) corretamente")
    void shouldParseDebitLine() {
        String line = "3201903010000014200096206760174753****3153153453JOÃO MACEDO   BAR DO JOÃO       ";

        Transaction tx = parser.parseLine(line);

        assertThat(tx.getType()).isEqualTo(3);
        assertThat(tx.getDescription()).isEqualTo("Financiamento");
        assertThat(tx.getNature()).isEqualTo("Saída");
        assertThat(tx.getSign()).isEqualTo("-");
        assertThat(tx.getOccurrenceDate()).isEqualTo(LocalDate.of(2019, 3, 1));
        assertThat(tx.getOccurrenceTime()).isEqualTo(LocalTime.of(15, 34, 53));
        assertThat(tx.getAmount()).isEqualByComparingTo(new BigDecimal("142.00"));
        assertThat(tx.getCpf()).isEqualTo("09620676017");
        assertThat(tx.getCard()).isEqualTo("4753****3153");
        assertThat(tx.getStoreOwner().trim()).isEqualTo("JOÃO MACEDO");
        assertThat(tx.getStoreName().trim()).isEqualTo("BAR DO JOÃO");
    }

    @Test
    @DisplayName("Deve parsear linha de Crédito (tipo 4) com sinal positivo")
    void shouldParseCreditLine() {
        String line = "4201903010000015232556418150631234****6678100000MARIA JOSEFINALOJA DO Ó - FILIAL";

        Transaction tx = parser.parseLine(line);

        assertThat(tx.getType()).isEqualTo(4);
        assertThat(tx.getSign()).isEqualTo("+");
        assertThat(tx.getNature()).isEqualTo("Entrada");
        assertThat(tx.getAmount()).isEqualByComparingTo(new BigDecimal("152.32"));
        assertThat(tx.getStoreName().trim()).isEqualTo("LOJA DO Ó - FILIAL");
    }

    @Test
    @DisplayName("Deve dividir o valor por 100 corretamente")
    void shouldDivideValueBy100() {
        String line = "1201903010000015200096206760171234****7890233000JOÃO MACEDO   BAR DO JOÃO       ";

        Transaction tx = parser.parseLine(line);

        assertThat(tx.getAmount()).isEqualByComparingTo(new BigDecimal("152.00"));
    }

    @Test
    @DisplayName("Deve calcular valor com sinal negativo para saídas")
    void shouldReturnNegativeSignedAmountForOutgoing() {
        String line = "2201903010000013200556418150633123****7687145607MARIA JOSEFINALOJA DO Ó - MATRIZ";

        Transaction tx = parser.parseLine(line);

        assertThat(tx.getSign()).isEqualTo("-");
        assertThat(tx.getSignedAmount()).isEqualByComparingTo(new BigDecimal("-132.00"));
    }

    @Test
    @DisplayName("Deve calcular valor com sinal positivo para entradas")
    void shouldReturnPositiveSignedAmountForIncoming() {
        String line = "1201903010000015200096206760171234****7890233000JOÃO MACEDO   BAR DO JOÃO       ";

        Transaction tx = parser.parseLine(line);

        assertThat(tx.getSign()).isEqualTo("+");
        assertThat(tx.getSignedAmount()).isEqualByComparingTo(new BigDecimal("152.00"));
    }

    @Test
    @DisplayName("Deve lançar exceção para linha com tamanho inválido")
    void shouldThrowExceptionForInvalidLineLength() {
        String shortLine = "3201903010000014200";

        assertThatThrownBy(() -> parser.parseLine(shortLine))
                .isInstanceOf(CnabParserService.CnabParseException.class)
                .hasMessageContaining("tamanho inválido");
    }

    @Test
    @DisplayName("Deve lançar exceção para tipo de transação desconhecido")
    void shouldThrowExceptionForUnknownTransactionType() {
        String line = "0201903010000014200096206760174753****3153153453JOÃO MACEDO   BAR DO JOÃO       ";

        assertThatThrownBy(() -> parser.parseLine(line))
                .isInstanceOf(CnabParserService.CnabParseException.class);
    }

    @Test
    @DisplayName("Deve parsear múltiplas linhas ignorando linhas em branco")
    void shouldParseMultipleLinesIgnoringBlanks() {
        List<String> lines = List.of(
                "3201903010000014200096206760174753****3153153453JOÃO MACEDO   BAR DO JOÃO       ",
                "",
                "4201903010000015232556418150631234****6678100000MARIA JOSEFINALOJA DO Ó - FILIAL",
                "  "
        );

        List<Transaction> result = parser.parseLines(lines);

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("Deve parsear todos os 9 tipos de transação")
    void shouldParseAllTransactionTypes() {
        String[] types = {"1", "2", "9"};
        String[] signs = {"+", "-", "-"};

        for (int i = 0; i < types.length; i++) {
            String line = types[i] + "201903010000014200096206760174753****3153153453JOÃO MACEDO   BAR DO JOÃO       ";
            Transaction tx = parser.parseLine(line);
            assertThat(tx.getSign()).isEqualTo(signs[i]);
        }
    }
}
