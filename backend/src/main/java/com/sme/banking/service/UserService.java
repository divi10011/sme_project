package com.sme.banking.service;

import com.sme.banking.entity.Account;
import com.sme.banking.entity.User;
import com.sme.banking.repository.AccountRepository;
import com.sme.banking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Random;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Transactional
    public User registerUser(User user) {
        try {
            // Simple check if user exists
            if (userRepository.findByUsername(user.getUsername()).isPresent()) {
                throw new RuntimeException("Username already exists");
            }
            User savedUser = userRepository.save(user);

            // Create a default account for the user
            Account account = new Account();
            account.setUser(savedUser);
            account.setBalance(new BigDecimal("10000")); // Initial balance as requested
            account.setCurrency("INR");
            account.setAccountNumber(generateAccountNumber());
            accountRepository.save(account);

            return savedUser;
        } catch (Exception e) {
            e.printStackTrace(); // Print to console for user to see
            throw e;
        }
    }

    public User login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            return userOpt.get();
        }
        throw new RuntimeException("Invalid credentials");
    }

    private String generateAccountNumber() {
        Random rand = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(rand.nextInt(10));
        }
        return sb.toString();
    }
}
