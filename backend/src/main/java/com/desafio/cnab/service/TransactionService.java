package com.desafio.cnab.service;

import com.desafio.cnab.dto.ImportResultDTO;
import com.desafio.cnab.dto.StoreReportDTO;
import com.desafio.cnab.dto.TransactionDTO;
import com.desafio.cnab.entity.Transaction;
import com.desafio.cnab.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CnabParserService cnabParserService;

    /**
     * Processa o arquivo CNAB enviado, parseia, normaliza e persiste no banco.
     *
     * @param file arquivo CNAB enviado via multipart
     * @return resultado da importação com contagens
     */
    @Transactional
    public ImportResultDTO importCnabFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Arquivo CNAB não pode ser vazio.");
        }

        String filename = file.getOriginalFilename();
        log.info("Iniciando importação do arquivo CNAB: {}", filename);

        List<String> lines = readLines(file);
        log.info("Total de linhas lidas: {}", lines.size());

        int errorCount = 0;
        List<Transaction> toSave = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.isBlank()) continue;
            try {
                Transaction tx = cnabParserService.parseLine(line);
                toSave.add(tx);
            } catch (Exception e) {
                errorCount++;
                log.warn("Erro ao parsear linha {}: {}", i + 1, e.getMessage());
            }
        }

        transactionRepository.saveAll(toSave);
        log.info("Importação concluída. Salvas: {}, Erros: {}", toSave.size(), errorCount);

        return ImportResultDTO.builder()
                .totalLines(lines.size())
                .importedCount(toSave.size())
                .errorCount(errorCount)
                .message(String.format("Importação concluída: %d registros importados, %d erros.",
                        toSave.size(), errorCount))
                .build();
    }

    /**
     * Retorna um relatório de operações agrupadas por loja,
     * com o saldo (totalizador) de cada loja.
     */
    @Transactional(readOnly = true)
    public List<StoreReportDTO> getStoreReport() {
        List<Transaction> all = transactionRepository.findAllOrderedByStore();

        Map<String, List<Transaction>> byStore = all.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getStoreName().trim(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        List<StoreReportDTO> report = new ArrayList<>();
        for (Map.Entry<String, List<Transaction>> entry : byStore.entrySet()) {
            List<TransactionDTO> txDtos = entry.getValue().stream()
                    .map(TransactionDTO::from)
                    .collect(Collectors.toList());

            String storeOwner = entry.getValue().get(0).getStoreOwner();
            report.add(StoreReportDTO.of(entry.getKey(), storeOwner, txDtos));
        }

        return report;
    }

    /**
     * Retorna todas as transações de uma loja específica.
     */
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsByStore(String storeName) {
        return transactionRepository
                .findByStoreNameOrderByOccurrenceDateDescOccurrenceTimeDesc(storeName)
                .stream()
                .map(TransactionDTO::from)
                .collect(Collectors.toList());
    }

    private List<String> readLines(MultipartFile file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.toList());
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler arquivo CNAB: " + e.getMessage(), e);
        }
    }
}
