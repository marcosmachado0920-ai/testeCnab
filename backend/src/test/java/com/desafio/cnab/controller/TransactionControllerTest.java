package com.desafio.cnab.controller;

import com.desafio.cnab.dto.ImportResultDTO;
import com.desafio.cnab.dto.StoreReportDTO;
import com.desafio.cnab.dto.TransactionDTO;
import com.desafio.cnab.service.TransactionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Test
    @DisplayName("POST /api/transactions/upload deve retornar 200 e resultado de importação")
    void shouldReturn200WhenUploadingValidFile() throws Exception {
        String cnabContent = "3201903010000014200096206760174753****3153153453JOÃO MACEDO   BAR DO JOÃO       ";
        MockMultipartFile file = new MockMultipartFile(
                "file", "CNAB.txt", "text/plain", cnabContent.getBytes());

        ImportResultDTO result = ImportResultDTO.builder()
                .totalLines(1)
                .importedCount(1)
                .errorCount(0)
                .message("Importação concluída: 1 registros importados, 0 erros.")
                .build();

        when(transactionService.importCnabFile(any())).thenReturn(result);

        mockMvc.perform(multipart("/api/transactions/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importedCount").value(1))
                .andExpect(jsonPath("$.errorCount").value(0))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("GET /api/transactions/stores deve retornar lista de lojas com saldo")
    void shouldReturnStoreReport() throws Exception {
        TransactionDTO txDto = TransactionDTO.builder()
                .id(1L)
                .type(3)
                .description("Financiamento")
                .nature("Saída")
                .sign("-")
                .occurrenceDate(LocalDate.of(2019, 3, 1))
                .occurrenceTime(LocalTime.of(15, 34, 53))
                .amount(new BigDecimal("142.00"))
                .signedAmount(new BigDecimal("-142.00"))
                .cpf("096.***.***-17")
                .card("4753****3153")
                .storeOwner("JOÃO MACEDO")
                .storeName("BAR DO JOÃO")
                .build();

        StoreReportDTO storeReport = StoreReportDTO.builder()
                .storeName("BAR DO JOÃO")
                .storeOwner("JOÃO MACEDO")
                .balance(new BigDecimal("-142.00"))
                .transactions(List.of(txDto))
                .build();

        when(transactionService.getStoreReport()).thenReturn(List.of(storeReport));

        mockMvc.perform(get("/api/transactions/stores")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].storeName").value("BAR DO JOÃO"))
                .andExpect(jsonPath("$[0].balance").value(-142.00))
                .andExpect(jsonPath("$[0].transactions").isArray())
                .andExpect(jsonPath("$[0].transactions[0].description").value("Financiamento"));
    }

    @Test
    @DisplayName("POST /api/transactions/upload com arquivo vazio deve retornar 400")
    void shouldReturn400ForEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]);

        when(transactionService.importCnabFile(any()))
                .thenThrow(new IllegalArgumentException("Arquivo CNAB não pode ser vazio."));

        mockMvc.perform(multipart("/api/transactions/upload").file(emptyFile))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/transactions/stores retorna lista vazia quando sem dados")
    void shouldReturnEmptyListWhenNoData() throws Exception {
        when(transactionService.getStoreReport()).thenReturn(List.of());

        mockMvc.perform(get("/api/transactions/stores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
