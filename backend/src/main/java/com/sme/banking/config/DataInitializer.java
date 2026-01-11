package com.sme.banking.config;

import com.sme.banking.entity.Account;
import com.sme.banking.entity.User;
import com.sme.banking.repository.AccountRepository;
import com.sme.banking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, AccountRepository accountRepository) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setPassword("admin123"); // Pre-configured password
                admin.setFullName("Super Admin");
                admin.setEmail("admin@bank.com");
                admin.setPhoneNumber("0000000000");
                admin.setAddress("Bank HQ");

                User savedAdmin = userRepository.save(admin);

                Account account = new Account();
                account.setUser(savedAdmin);
                account.setAccountNumber("ADMIN001");
                account.setBalance(new BigDecimal("10000000")); // Rich Admin
                account.setCurrency("INR");
                accountRepository.save(account);

                System.out.println("Admin User Created: admin / admin123");
            }
        };
    }
}
