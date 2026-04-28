package com.ewallet.service;

import com.ewallet.model.*;
import com.ewallet.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class WalletService {

    @Autowired private WalletRepository walletRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private BankAccountRepository bankAccountRepository;
    @Autowired private NotificationRepository notificationRepository;

    public Optional<WalletAccount> getWalletByUserId(Long userId) {
        return walletRepository.findByUserId(userId);
    }

    @Transactional
    public void topUpFromBank(Long userId, Long bankAccountId, double amount) throws Exception {
        BankAccount bank = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new Exception("Bank account not found."));

        if (!bank.getUserId().equals(userId)) throw new Exception("Unauthorized.");
        if (bank.getBalance() < amount) throw new Exception("Insufficient bank balance.");

        WalletAccount wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new Exception("Wallet not found."));

        bank.setBalance(bank.getBalance() - amount);
        bankAccountRepository.save(bank);

        wallet.setBalance(wallet.getBalance() + amount);
        walletRepository.save(wallet);

        Transaction tx = Transaction.builder()
                .walletId(wallet.getId())
                .userId(userId)
                .type("TOPUP")
                .amount(amount)
                .status("SUCCESS")
                .reference("TXN" + System.currentTimeMillis())
                .description("Top-up from " + bank.getBankName())
                .build();
        transactionRepository.save(tx);

        saveNotification(userId, "Amount Credited", "₹" + amount + " credited to your wallet from " + bank.getBankName());
    }

    @Transactional
    public void sendMoney(Long senderId, String recipientEmail, double amount, String pin,
                          com.ewallet.repository.UserRepository userRepo) throws Exception {
        User sender = userRepo.findById(senderId).orElseThrow(() -> new Exception("Sender not found."));

        if (!sender.getPin().equals(pin)) throw new Exception("Incorrect PIN.");

        User recipient = userRepo.findByEmail(recipientEmail)
                .orElseThrow(() -> new Exception("Recipient not found."));

        if (sender.getId().equals(recipient.getId())) throw new Exception("Cannot send money to yourself.");

        WalletAccount senderWallet = walletRepository.findByUserId(senderId)
                .orElseThrow(() -> new Exception("Sender wallet not found."));
        WalletAccount recipientWallet = walletRepository.findByUserId(recipient.getId())
                .orElseThrow(() -> new Exception("Recipient wallet not found."));

        if (senderWallet.getBalance() < amount) throw new Exception("Insufficient wallet balance.");

        senderWallet.setBalance(senderWallet.getBalance() - amount);
        recipientWallet.setBalance(recipientWallet.getBalance() + amount);
        walletRepository.save(senderWallet);
        walletRepository.save(recipientWallet);

        // Sender transaction
        Transaction txSend = Transaction.builder()
                .walletId(senderWallet.getId())
                .userId(senderId)
                .type("SEND")
                .amount(amount)
                .status("SUCCESS")
                .reference("TXN" + System.currentTimeMillis())
                .description("Sent to " + recipient.getName())
                .counterpartUserId(recipient.getId())
                .counterpartName(recipient.getName())
                .build();
        transactionRepository.save(txSend);

        // Recipient transaction
        Transaction txReceive = Transaction.builder()
                .walletId(recipientWallet.getId())
                .userId(recipient.getId())
                .type("RECEIVE")
                .amount(amount)
                .status("SUCCESS")
                .reference("TXN" + System.currentTimeMillis() + "R")
                .description("Received from " + sender.getName())
                .counterpartUserId(senderId)
                .counterpartName(sender.getName())
                .build();
        transactionRepository.save(txReceive);

        saveNotification(senderId, "Money Sent", "₹" + amount + " sent to " + recipient.getName());
        saveNotification(recipient.getId(), "Money Received", "₹" + amount + " received from " + sender.getName());
    }

    @Transactional
    public void rechargeOrPay(Long userId, String serviceType, String provider,
                               String accountNumber, double amount,
                               com.ewallet.repository.RechargeRepository rechargeRepo) throws Exception {
        WalletAccount wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new Exception("Wallet not found."));

        if (wallet.getBalance() < amount) throw new Exception("Insufficient wallet balance.");

        wallet.setBalance(wallet.getBalance() - amount);
        walletRepository.save(wallet);

        RechargeAndBill recharge = RechargeAndBill.builder()
                .userId(userId)
                .serviceType(serviceType)
                .provider(provider)
                .accountNumber(accountNumber)
                .amount(amount)
                .status("SUCCESS")
                .reference("RCHG" + System.currentTimeMillis())
                .build();
        rechargeRepo.save(recharge);

        Transaction tx = Transaction.builder()
                .walletId(wallet.getId())
                .userId(userId)
                .type("RECHARGE")
                .amount(amount)
                .status("SUCCESS")
                .reference("TXN" + System.currentTimeMillis())
                .description(serviceType + " - " + provider)
                .build();
        transactionRepository.save(tx);

        saveNotification(userId, "Recharge Successful", serviceType + " of ₹" + amount + " via " + provider + " done.");
    }

    public List<Transaction> getTransactions(Long userId) {
        return transactionRepository.findByUserIdOrderByDateDescTimeDesc(userId);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAllByOrderByDateDescTimeDesc();
    }

    private void saveNotification(Long userId, String title, String message) {
        Notification n = Notification.builder()
                .userId(userId)
                .title(title)
                .message(message)
                .isRead(false)
                .build();
        notificationRepository.save(n);
    }

    public double getTotalWalletBalance() {
        return walletRepository.findAll().stream()
                .mapToDouble(WalletAccount::getBalance).sum();
    }
}
