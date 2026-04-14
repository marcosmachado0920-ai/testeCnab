package com.desafio.cnab.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type", nullable = false)
    private Integer type;

    @Column(name = "description", nullable = false, length = 50)
    private String description;

    @Column(name = "nature", nullable = false, length = 10)
    private String nature;

    @Column(name = "sign", nullable = false, length = 1)
    private String sign;

    @Column(name = "occurrence_date", nullable = false)
    private LocalDate occurrenceDate;

    @Column(name = "occurrence_time", nullable = false)
    private LocalTime occurrenceTime;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "cpf", nullable = false, length = 11)
    private String cpf;

    @Column(name = "card", nullable = false, length = 12)
    private String card;

    @Column(name = "store_owner", nullable = false, length = 14)
    private String storeOwner;

    @Column(name = "store_name", nullable = false, length = 19)
    private String storeName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Retorna o valor com sinal aplicado:
     * positivo para entradas, negativo para saídas.
     */
    public BigDecimal getSignedAmount() {
        return "+".equals(this.sign) ? this.amount : this.amount.negate();
    }
}
