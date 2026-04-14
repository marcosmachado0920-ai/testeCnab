package com.desafio.cnab.controller;

import com.desafio.cnab.dto.ImportResultDTO;
import com.desafio.cnab.dto.StoreReportDTO;
import com.desafio.cnab.dto.TransactionDTO;
import com.desafio.cnab.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Endpoint para upload e importação do arquivo CNAB.
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImportResultDTO> uploadCnabFile(
            @RequestParam("file") MultipartFile file) {

        log.info("Recebido arquivo para upload: {}, tamanho: {} bytes",
                file.getOriginalFilename(), file.getSize());

        ImportResultDTO result = transactionService.importCnabFile(file);
        return ResponseEntity.ok(result);
    }

    /**
     * Endpoint para obter relatório agrupado por loja com saldo.
     */
    @GetMapping("/stores")
    public ResponseEntity<List<StoreReportDTO>> getStoreReport() {
        List<StoreReportDTO> report = transactionService.getStoreReport();
        return ResponseEntity.ok(report);
    }

    /**
     * Endpoint para obter transações de uma loja específica.
     */
    @GetMapping("/stores/{storeName}")
    public ResponseEntity<List<TransactionDTO>> getTransactionsByStore(
            @PathVariable String storeName) {
        List<TransactionDTO> transactions = transactionService.getTransactionsByStore(storeName);
        return ResponseEntity.ok(transactions);
    }

    /**
     * Handler global para erros de importação.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        log.error("Erro interno: {}", ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body("Erro interno: " + ex.getMessage());
    }
}
