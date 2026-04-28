package com.ewallet.service;

import com.ewallet.model.*;
import com.ewallet.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired private UserRepository userRepository;
    @Autowired private WalletRepository walletRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    public User register(String name, String email, String rawPassword, String pin) throws Exception {
        if (userRepository.existsByEmail(email)) {
            throw new Exception("Email already registered.");
        }
        User user = User.builder()
                .name(name)
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .pin(pin)
                .role("USER")
                .status("ACTIVE")
                .build();
        userRepository.save(user);

        // Auto-create wallet for new user
        WalletAccount wallet = WalletAccount.builder()
                .userId(user.getId())
                .balance(0.0)
                .currency("INR")
                .status("ACTIVE")
                .build();
        walletRepository.save(wallet);

        return user;
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public long countUsers() {
        return userRepository.count();
    }
}
