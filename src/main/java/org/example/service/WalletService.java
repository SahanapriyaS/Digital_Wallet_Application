package org.example.service;

import org.example.dto.TransferRequest;
import org.example.entity.*;
import org.example.repository.TransactionRepository;
import org.example.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WalletService {

    @Autowired
    private  WalletRepository walletRepository;

    @Autowired
    private  TransactionRepository transactionRepository;

    private final ConcurrentHashMap<Long, BigDecimal> walletCache = new ConcurrentHashMap<>();

    private static final BigDecimal DAILY_LIMIT = new BigDecimal("10000");



    public Wallet createWallet(String ownerName) {
        Wallet wallet = new Wallet();
        wallet.setOwnerName(ownerName);
        wallet.setBalance(BigDecimal.ZERO);

        Wallet saved = walletRepository.save(wallet);
        walletCache.put(saved.getId(), saved.getBalance());

        return saved;
    }

    public Wallet getWallet(Long id) {
        if (walletCache.containsKey(id)) {
            Wallet w = walletRepository.findById(id).get();
            w.setBalance(walletCache.get(id));
            return w;
        }
        return walletRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
    }

    @Transactional
    public Wallet topUp(Long walletId, BigDecimal amount) {

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        walletCache.put(walletId, wallet.getBalance());

        Transaction tx = new Transaction();
        tx.setToWalletId(walletId);
        tx.setAmount(amount);
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setTransactionId("TOPUP-" + System.currentTimeMillis());

        transactionRepository.save(tx);

        return wallet;
    }

    @Transactional
    public Wallet spend(Long walletId, BigDecimal amount) {

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);

        Transaction tx = new Transaction();
        tx.setFromWalletId(walletId);
        tx.setAmount(amount);
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setTransactionId("SPEND-" + System.currentTimeMillis());

        transactionRepository.save(tx);

        walletCache.put(walletId, wallet.getBalance());

        return wallet;
    }


    @Transactional
    public String transfer(TransferRequest request) {

        if (transactionRepository.findByTransactionId(request.getTransactionId()).isPresent()) {
            return "Transaction already processed";
        }

        Wallet from = getWallet(request.getFromWalletId());
        Wallet to = getWallet(request.getToWalletId());

        if (request.getAmount().compareTo(DAILY_LIMIT) > 0) {
            throw new RuntimeException("Daily limit exceeded");
        }

        Transaction tx = new Transaction();
        tx.setTransactionId(request.getTransactionId());
        tx.setFromWalletId(from.getId());
        tx.setToWalletId(to.getId());
        tx.setAmount(request.getAmount());

        transactionRepository.save(tx);

        try {
            if (from.getBalance().compareTo(request.getAmount()) < 0) {
                throw new RuntimeException("Insufficient balance");
            }

            from.setBalance(from.getBalance().subtract(request.getAmount()));
            walletRepository.save(from);

            to.setBalance(to.getBalance().add(request.getAmount()));
            walletRepository.save(to);

            walletCache.put(from.getId(), from.getBalance());
            walletCache.put(to.getId(), to.getBalance());

            tx.setStatus(TransactionStatus.SUCCESS);

        } catch (Exception e) {
            tx.setStatus(TransactionStatus.FAILED);
            throw e; // ✅ triggers rollback
        }

        return "Transfer successful";
    }
}
