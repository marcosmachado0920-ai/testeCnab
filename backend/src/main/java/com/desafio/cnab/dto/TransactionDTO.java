package com.desafio.cnab.dto;

import com.desafio.cnab.entity.Transaction;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Builder
public class TransactionDTO {

    private Long id;
    private Integer type;
    private String description;
    private String nature;
    private String sign;
    private LocalDate occurrenceDate;
    private LocalTime occurrenceTime;
    private BigDecimal amount;
    private BigDecimal signedAmount;
    private String cpf;
    private String card;
    private String storeOwner;
    private String storeName;

    public static TransactionDTO from(Transaction t) {
        return TransactionDTO.builder()
                .id(t.getId())
                .type(t.getType())
                .description(t.getDescription())
                .nature(t.getNature())
                .sign(t.getSign())
                .occurrenceDate(t.getOccurrenceDate())
                .occurrenceTime(t.getOccurrenceTime())
                .amount(t.getAmount())
                .signedAmount(t.getSignedAmount())
                .cpf(maskCpf(t.getCpf()))
                .card(t.getCard())
                .storeOwner(t.getStoreOwner().trim())
                .storeName(t.getStoreName().trim())
                .build();
    }

    private static String maskCpf(String cpf) {
        if (cpf == null || cpf.length() < 11) return cpf;
        return cpf.substring(0, 3) + ".***.***-" + cpf.substring(9);
    }
}
