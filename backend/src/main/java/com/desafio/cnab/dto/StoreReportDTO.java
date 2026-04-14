package com.desafio.cnab.dto;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Builder
public class StoreReportDTO {

    private String storeName;
    private String storeOwner;
    private BigDecimal balance;
    private List<TransactionDTO> transactions;

    public static StoreReportDTO of(String storeName, String storeOwner,
                                    List<TransactionDTO> transactions) {
        BigDecimal balance = transactions.stream()
                .map(TransactionDTO::getSignedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return StoreReportDTO.builder()
                .storeName(storeName.trim())
                .storeOwner(storeOwner != null ? storeOwner.trim() : "")
                .balance(balance)
                .transactions(transactions)
                .build();
    }
}
