package com.desafio.cnab.service;

import com.desafio.cnab.dto.ImportResultDTO;
import com.desafio.cnab.dto.StoreReportDTO;
import com.desafio.cnab.entity.Transaction;
import com.desafio.cnab.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CnabParserService cnabParserService;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction buildTransaction(String storeName, String storeOwner,
                                         String sign, BigDecimal amount) {
        return Transaction.builder()
                .id(1L)
                .type(3)
                .description("Financiamento")
                .nature("+".equals(sign) ? "Entrada" : "Saída")
                .sign(sign)
                .occurrenceDate(LocalDate.of(2019, 3, 1))
                .occurrenceTime(LocalTime.of(15, 34, 53))
                .amount(amount)
                .cpf("09620676017")
                .card("4753****3153")
                .storeOwner(storeOwner)
                .storeName(storeName)
                .build();
    }

    @Test
    @DisplayName("Deve importar arquivo CNAB e retornar resultado correto")
    void shouldImportCnabFileSuccessfully() {
        String content = "3201903010000014200096206760174753****3153153453JOÃO MACEDO   BAR DO JOÃO       \n"
                       + "4201903010000015232556418150631234****6678100000MARIA JOSEFINALOJA DO Ó - FILIAL";

        MockMultipartFile file = new MockMultipartFile(
                "file", "CNAB.txt", "text/plain", content.getBytes());

        Transaction tx1 = buildTransaction("BAR DO JOÃO       ", "JOÃO MACEDO   ", "-", new BigDecimal("142.00"));
        Transaction tx2 = buildTransaction("LOJA DO Ó - FILIAL", "MARIA JOSEFINA", "+", new BigDecimal("152.32"));

        when(cnabParserService.parseLine(anyString()))
                .thenReturn(tx1)
                .thenReturn(tx2);
        when(transactionRepository.saveAll(anyList())).thenReturn(List.of(tx1, tx2));

        ImportResultDTO result = transactionService.importCnabFile(file);

        assertThat(result.getImportedCount()).isEqualTo(2);
        assertThat(result.getErrorCount()).isEqualTo(0);
        assertThat(result.getTotalLines()).isEqualTo(2);
        verify(transactionRepository, times(1)).saveAll(anyList());
    }

    @Test
    @DisplayName("Deve lançar exceção para arquivo vazio")
    void shouldThrowExceptionForEmptyFile() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]);

        assertThatThrownBy(() -> transactionService.importCnabFile(emptyFile))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("vazio");
    }

    @Test
    @DisplayName("Deve retornar relatório por loja com saldo calculado corretamente")
    void shouldReturnStoreReportWithCorrectBalance() {
        Transaction incoming = buildTransaction("BAR DO JOÃO       ", "JOÃO MACEDO   ", "+", new BigDecimal("200.00"));
        Transaction outgoing = buildTransaction("BAR DO JOÃO       ", "JOÃO MACEDO   ", "-", new BigDecimal("50.00"));

        when(transactionRepository.findAllOrderedByStore()).thenReturn(List.of(incoming, outgoing));

        List<StoreReportDTO> report = transactionService.getStoreReport();

        assertThat(report).hasSize(1);
        StoreReportDTO storeReport = report.get(0);
        assertThat(storeReport.getStoreName()).isEqualTo("BAR DO JOÃO");
        assertThat(storeReport.getBalance()).isEqualByComparingTo(new BigDecimal("150.00"));
        assertThat(storeReport.getTransactions()).hasSize(2);
    }

    @Test
    @DisplayName("Deve retornar relatório com múltiplas lojas")
    void shouldReturnMultipleStores() {
        Transaction tx1 = buildTransaction("BAR DO JOÃO       ", "JOÃO MACEDO   ", "+", new BigDecimal("100.00"));
        Transaction tx2 = buildTransaction("MERCADO AVENIDA   ", "MARCOS PEREIRA", "-", new BigDecimal("80.00"));

        when(transactionRepository.findAllOrderedByStore()).thenReturn(List.of(tx1, tx2));

        List<StoreReportDTO> report = transactionService.getStoreReport();

        assertThat(report).hasSize(2);
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não há transações")
    void shouldReturnEmptyListWhenNoTransactions() {
        when(transactionRepository.findAllOrderedByStore()).thenReturn(List.of());

        List<StoreReportDTO> report = transactionService.getStoreReport();

        assertThat(report).isEmpty();
    }

    @Test
    @DisplayName("Deve contabilizar erros de parse sem falhar o processo todo")
    void shouldCountParseErrorsWithoutFailingWholeImport() {
        String content = "LINHA_INVALIDA\n"
                       + "3201903010000014200096206760174753****3153153453JOÃO MACEDO   BAR DO JOÃO       ";

        MockMultipartFile file = new MockMultipartFile(
                "file", "CNAB.txt", "text/plain", content.getBytes());

        Transaction validTx = buildTransaction("BAR DO JOÃO       ", "JOÃO MACEDO   ", "-", new BigDecimal("142.00"));

        when(cnabParserService.parseLine("LINHA_INVALIDA"))
                .thenThrow(new CnabParserService.CnabParseException("Linha inválida"));
        when(cnabParserService.parseLine(contains("BAR DO JOÃO")))
                .thenReturn(validTx);
        when(transactionRepository.saveAll(anyList())).thenReturn(List.of(validTx));

        ImportResultDTO result = transactionService.importCnabFile(file);

        assertThat(result.getImportedCount()).isEqualTo(1);
        assertThat(result.getErrorCount()).isEqualTo(1);
    }
}
