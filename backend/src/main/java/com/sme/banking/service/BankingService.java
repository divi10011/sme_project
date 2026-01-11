package com.sme.banking.service;

import com.sme.banking.entity.Account;
import com.sme.banking.entity.Transaction;
import com.sme.banking.entity.TransactionStatus;
import com.sme.banking.exception.AccountNotFoundException;
import com.sme.banking.exception.InsufficientBalanceException;
import com.sme.banking.repository.AccountRepository;
import com.sme.banking.repository.TransactionRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class BankingService {

    private static final Logger logger = LogManager.getLogger(BankingService.class);
    private static final BigDecimal FRAUD_LIMIT = new BigDecimal("10000");

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    // Concurrency Control: Lock cache based on Account ID
    private final ConcurrentHashMap<Long, Lock> accountLocks = new ConcurrentHashMap<>();

    private Lock getLock(Long accountId) {
        return accountLocks.computeIfAbsent(accountId, k -> new ReentrantLock());
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Transaction transferFunds(String sourceAccountNumber, String targetAccountNumber, BigDecimal amount) {
        logger.info("Initiating transfer of {} from {} to {}", amount, sourceAccountNumber, targetAccountNumber);

        Account sourceAccount = accountRepository.findByAccountNumber(sourceAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Source account not found"));
        Account targetAccount = accountRepository.findByAccountNumber(targetAccountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Target account not found"));

        // Fraud Detection Rule
        if (amount.compareTo(FRAUD_LIMIT) > 0) {
            String fraudMsg = "Fraud Alert: High value transaction attempt: " + amount + " from " + sourceAccountNumber;
            logger.warn(fraudMsg);
            kafkaProducerService.publishFraudAlert(fraudMsg);
            // We could block it here, but typically we flag it. For this demo, we'll allow
            // but alert.
        }

        // Ordering locks to prevent deadlocks
        Account first = sourceAccount.getId() < targetAccount.getId() ? sourceAccount : targetAccount;
        Account second = sourceAccount.getId() < targetAccount.getId() ? targetAccount : sourceAccount;

        Lock lock1 = getLock(first.getId());
        Lock lock2 = getLock(second.getId());

        lock1.lock();
        lock2.lock();

        try {
            if (sourceAccount.getBalance().compareTo(amount) < 0) {
                String error = "Insufficient balance in account " + sourceAccountNumber;
                logger.error(error);
                kafkaProducerService.publishTransactionFailure(error);
                throw new InsufficientBalanceException(error);
            }

            sourceAccount.setBalance(sourceAccount.getBalance().subtract(amount));
            targetAccount.setBalance(targetAccount.getBalance().add(amount));

            accountRepository.save(sourceAccount);
            accountRepository.save(targetAccount);

            Transaction transaction = new Transaction();
            transaction.setSourceAccountNumber(sourceAccountNumber);
            transaction.setTargetAccountNumber(targetAccountNumber);
            transaction.setAmount(amount);
            transaction.setType("TRANSFER");
            transaction.setStatus(TransactionStatus.SUCCESS);
            transaction.setTimestamp(LocalDateTime.now());

            Transaction savedTx = transactionRepository.save(transaction);

            String successMsg = "Transaction Successful: ID " + savedTx.getId();
            logger.info(successMsg);
            kafkaProducerService.publishTransactionSuccess(successMsg);

            return savedTx;

        } catch (Exception e) {
            String failMsg = "Transaction Failed: " + e.getMessage();
            logger.error(failMsg);
            kafkaProducerService.publishTransactionFailure(failMsg);
            throw e;
        } finally {
            lock2.unlock();
            lock1.unlock();
        }
    }

    public BigDecimal getBalance(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .map(Account::getBalance)
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));
    }

    public Account getAccountByUserId(Long userId) {
        return accountRepository.findByUserId(userId).stream().findFirst()
                .orElseThrow(() -> new AccountNotFoundException("No account found for user"));
    }

    public List<Transaction> getHistory(String accountNumber) {
        return transactionRepository.findBySourceAccountNumberOrTargetAccountNumber(accountNumber, accountNumber);
    }

    public List<java.util.Map<String, Object>> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(acc -> {
                    java.util.Map<String, Object> map = new java.util.HashMap<>();
                    map.put("username", acc.getUser().getUsername());
                    map.put("accountNumber", acc.getAccountNumber());
                    return map;
                })
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll(org.springframework.data.domain.Sort
                .by(org.springframework.data.domain.Sort.Direction.DESC, "timestamp"));
    }
}
