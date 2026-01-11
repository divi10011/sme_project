package com.sme.banking.controller;

import com.sme.banking.dto.TransferRequest;
import com.sme.banking.entity.Transaction;
import com.sme.banking.service.BankingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/banking")
public class BankingController {

    @Autowired
    private BankingService bankingService;

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(@RequestBody TransferRequest request) {
        return ResponseEntity.ok(bankingService.transferFunds(
                request.getSourceAccountNumber(),
                request.getTargetAccountNumber(),
                request.getAmount()));
    }

    @GetMapping("/balance/{accountNumber}")
    public ResponseEntity<Map<String, Object>> getBalance(@PathVariable String accountNumber) {
        BigDecimal balance = bankingService.getBalance(accountNumber);
        return ResponseEntity.ok(Map.of("accountNumber", accountNumber, "balance", balance, "currency", "INR"));
    }

    @GetMapping("/user/{userId}/account")
    public ResponseEntity<Object> getUserAccount(@PathVariable Long userId) {
        return ResponseEntity.ok(bankingService.getAccountByUserId(userId));
    }

    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<List<Transaction>> getHistory(@PathVariable String accountNumber) {
        return ResponseEntity.ok(bankingService.getHistory(accountNumber));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Map<String, Object>>> getAllAccounts() {
        return ResponseEntity.ok(bankingService.getAllAccounts());
    }

    @GetMapping("/transactions/all")
    public ResponseEntity<List<Transaction>> getAllTransactions() {
        return ResponseEntity.ok(bankingService.getAllTransactions());
    }
}
