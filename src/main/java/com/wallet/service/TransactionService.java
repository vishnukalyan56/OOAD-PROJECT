package com.wallet.service;

import com.wallet.model.Transaction;
import com.wallet.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    /**
     * Save a new transaction after validating business rules.
     * - Amount must be positive
     * - Debit cannot exceed available wallet balance
     */
    public Transaction saveTransaction(Transaction transaction) throws Exception {
        // Validate positive amount
        if (transaction.getAmount() == null || transaction.getAmount() <= 0) {
            throw new Exception("Transaction amount must be positive.");
        }

        // For Debit transactions, check sufficient balance
        if ("Debit".equalsIgnoreCase(transaction.getTransactionType())) {
            double currentBalance = getBalance(transaction.getWalletId());
            if (transaction.getAmount() > currentBalance) {
                throw new Exception("Insufficient balance. Current balance for wallet '"
                        + transaction.getWalletId() + "' is ₹" + String.format("%.2f", currentBalance)
                        + ". Cannot debit ₹" + String.format("%.2f", transaction.getAmount()) + ".");
            }
        }

        return transactionRepository.save(transaction);
    }

    /**
     * Retrieve all transactions ordered by time (newest first).
     */
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionTimeDesc();
    }

    /**
     * Retrieve transactions filtered by wallet ID.
     */
    public List<Transaction> getTransactionsByWalletId(String walletId) {
        return transactionRepository.findByWalletId(walletId);
    }

    /**
     * Calculate current balance for a given wallet ID.
     * Balance = sum of Credits - sum of Debits.
     */
    public double getBalance(String walletId) {
        List<Transaction> transactions = transactionRepository.findByWalletId(walletId);
        double balance = 0.0;
        for (Transaction t : transactions) {
            if ("Credit".equalsIgnoreCase(t.getTransactionType())) {
                balance += t.getAmount();
            } else if ("Debit".equalsIgnoreCase(t.getTransactionType())) {
                balance -= t.getAmount();
            }
        }
        return balance;
    }
}
