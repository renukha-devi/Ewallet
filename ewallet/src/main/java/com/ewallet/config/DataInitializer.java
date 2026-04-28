package com.ewallet.config;

import com.ewallet.model.User;
import com.ewallet.model.WalletAccount;
import com.ewallet.repository.UserRepository;
import com.ewallet.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private WalletRepository walletRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create default admin if not exists
        if (!userRepository.existsByEmail("admin@ewallet.com")) {
            User admin = User.builder()
                    .name("System Admin")
                    .email("admin@ewallet.com")
                    .password(passwordEncoder.encode("admin123"))
                    .pin("0000")
                    .role("ADMIN")
                    .status("ACTIVE")
                    .build();
            userRepository.save(admin);

            WalletAccount adminWallet = WalletAccount.builder()
                    .userId(admin.getId())
                    .balance(0.0)
                    .currency("INR")
                    .status("ACTIVE")
                    .build();
            walletRepository.save(adminWallet);

            System.out.println("✅ Admin seeded: admin@ewallet.com / admin123");
        }
    }
}
