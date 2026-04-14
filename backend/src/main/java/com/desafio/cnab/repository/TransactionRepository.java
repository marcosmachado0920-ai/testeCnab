package com.desafio.cnab.repository;

import com.desafio.cnab.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByStoreNameOrderByOccurrenceDateDescOccurrenceTimeDesc(String storeName);

    @Query("SELECT DISTINCT t.storeName FROM Transaction t ORDER BY t.storeName")
    List<String> findDistinctStoreNames();

    @Query("SELECT t FROM Transaction t ORDER BY t.storeName ASC, t.occurrenceDate DESC, t.occurrenceTime DESC")
    List<Transaction> findAllOrderedByStore();
}
