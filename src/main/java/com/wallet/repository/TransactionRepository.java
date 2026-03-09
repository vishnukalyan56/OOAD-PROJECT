package com.wallet.repository;

import com.wallet.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Find all transactions for a specific wallet
    List<Transaction> findByWalletId(String walletId);

    // Find all transactions ordered by time (newest first)
    List<Transaction> findAllByOrderByTransactionTimeDesc();
}
