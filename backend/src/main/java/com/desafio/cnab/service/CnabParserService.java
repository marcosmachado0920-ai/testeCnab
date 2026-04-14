package com.desafio.cnab.service;

import com.desafio.cnab.entity.Transaction;
import com.desafio.cnab.entity.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviço responsável por interpretar (parsear) o arquivo CNAB.
 *
 * Formato CNAB (posições 1-based):
 *  - Tipo:        posição 1,     tamanho 1
 *  - Data:        posição 2-9,   tamanho 8  (YYYYMMDD)
 *  - Valor:       posição 10-19, tamanho 10 (dividir por 100)
 *  - CPF:         posição 20-30, tamanho 11
 *  - Cartão:      posição 31-42, tamanho 12
 *  - Hora:        posição 43-48, tamanho 6  (HHmmss)
 *  - Dono loja:   posição 49-62, tamanho 14
 *  - Nome loja:   posição 63-81, tamanho 19
 */
@Service
public class CnabParserService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HHmmss");

    /**
     * Tamanho mínimo aceito: até o final do campo "Dono da loja" (62 chars).
     * O campo "Nome loja" ocupa a posição 63-81 (spec), mas o tamanho real pode
     * variar entre 80 e 81 caracteres dependendo do encoding e gerador do arquivo.
     */
    private static final int MIN_LINE_LENGTH = 63;

    /**
     * Faz o parse de uma lista de linhas do arquivo CNAB.
     *
     * @param lines linhas brutas do arquivo
     * @return lista de transações parseadas
     */
    public List<Transaction> parseLines(List<String> lines) {
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.isBlank()) {
                continue;
            }
            try {
                Transaction tx = parseLine(line);
                transactions.add(tx);
            } catch (Exception e) {
                throw new CnabParseException(
                        String.format("Erro ao parsear linha %d: %s", i + 1, e.getMessage()), e);
            }
        }
        return transactions;
    }

    /**
     * Faz o parse de uma única linha CNAB.
     *
     * @param line linha bruta
     * @return transação parseada
     */
    public Transaction parseLine(String line) {
        if (line.length() < MIN_LINE_LENGTH) {
            throw new CnabParseException(
                    String.format("Linha com tamanho inválido: mínimo esperado %d, encontrado %d. Linha: '%s'",
                            MIN_LINE_LENGTH, line.length(), line));
        }

        int typeCode         = Integer.parseInt(line.substring(0, 1).trim());
        String dateStr       = line.substring(1, 9).trim();
        String valueStr      = line.substring(9, 19).trim();
        String cpf           = line.substring(19, 30).trim();
        String card          = line.substring(30, 42).trim();
        String timeStr       = line.substring(42, 48).trim();
        String storeOwner    = line.substring(48, 62);
        String storeName     = line.length() >= 81
                ? line.substring(62, 81)
                : line.substring(62);

        TransactionType txType;
        try {
            txType = TransactionType.fromCode(typeCode);
        } catch (IllegalArgumentException e) {
            throw new CnabParseException(e.getMessage(), e);
        }
        LocalDate occurrenceDate = LocalDate.parse(dateStr, DATE_FORMATTER);
        LocalTime occurrenceTime = LocalTime.parse(timeStr, TIME_FORMATTER);

        BigDecimal rawValue = new BigDecimal(valueStr);
        BigDecimal amount = rawValue.divide(BigDecimal.valueOf(100), 2, RoundingMode.UNNECESSARY);

        return Transaction.builder()
                .type(txType.getCode())
                .description(txType.getDescription())
                .nature(txType.getNature())
                .sign(txType.getSign())
                .occurrenceDate(occurrenceDate)
                .occurrenceTime(occurrenceTime)
                .amount(amount)
                .cpf(cpf)
                .card(card)
                .storeOwner(storeOwner)
                .storeName(storeName)
                .build();
    }

    public static class CnabParseException extends RuntimeException {
        public CnabParseException(String message) {
            super(message);
        }
        public CnabParseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
