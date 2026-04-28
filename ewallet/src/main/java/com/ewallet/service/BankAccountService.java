package com.ewallet.service;

import com.ewallet.model.BankAccount;
import com.ewallet.repository.BankAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BankAccountService {

    @Autowired private BankAccountRepository bankAccountRepository;

    public List<BankAccount> getByUserId(Long userId) {
        return bankAccountRepository.findByUserId(userId);
    }

    public BankAccount addBankAccount(Long userId, String bankName, String accountNumber, double balance) {
        BankAccount bank = BankAccount.builder()
                .userId(userId)
                .bankName(bankName)
                .accountNumber(accountNumber)
                .balance(balance)
                .status("ACTIVE")
                .build();
        return bankAccountRepository.save(bank);
    }

    public BankAccount findById(Long id) {
        return bankAccountRepository.findById(id).orElse(null);
    }
}
