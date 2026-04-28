package com.ewallet.controller;

import com.ewallet.model.*;
import com.ewallet.repository.RechargeRepository;
import com.ewallet.repository.UserRepository;
import com.ewallet.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired private UserService userService;
    @Autowired private WalletService walletService;
    @Autowired private BankAccountService bankAccountService;
    @Autowired private NotificationService notificationService;
    @Autowired private UserRepository userRepository;
    @Autowired private RechargeRepository rechargeRepository;

    private User getCurrentUser(Authentication auth) {
        return userService.findByEmail(auth.getName()).orElseThrow();
    }

    private void addCommonModel(Model model, User user) {
        WalletAccount wallet = walletService.getWalletByUserId(user.getId()).orElse(null);
        long unread = notificationService.countUnread(user.getId());
        model.addAttribute("currentUser", user);
        model.addAttribute("wallet", wallet);
        model.addAttribute("unreadCount", unread);
    }

    // ─── Dashboard ───────────────────────────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        addCommonModel(model, user);
        List<Transaction> recent = walletService.getTransactions(user.getId());
        model.addAttribute("recentTx", recent.stream().limit(5).toList());
        return "user/dashboard";
    }

    // ─── Top Up ──────────────────────────────────────────────────
    @GetMapping("/topup")
    public String topupPage(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        addCommonModel(model, user);
        model.addAttribute("bankAccounts", bankAccountService.getByUserId(user.getId()));
        return "user/topup";
    }

    @PostMapping("/topup")
    public String doTopup(Authentication auth,
                          @RequestParam Long bankAccountId,
                          @RequestParam double amount,
                          RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        try {
            walletService.topUpFromBank(user.getId(), bankAccountId, amount);
            ra.addFlashAttribute("success", "₹" + amount + " added to your wallet!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/user/topup";
    }

    // ─── Add Bank Account ─────────────────────────────────────────
    @PostMapping("/bank/add")
    public String addBank(Authentication auth,
                          @RequestParam String bankName,
                          @RequestParam String accountNumber,
                          @RequestParam double balance,
                          RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        bankAccountService.addBankAccount(user.getId(), bankName, accountNumber, balance);
        ra.addFlashAttribute("success", "Bank account linked successfully!");
        return "redirect:/user/topup";
    }

    // ─── Send Money ───────────────────────────────────────────────
    @GetMapping("/send")
    public String sendPage(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        addCommonModel(model, user);
        return "user/send";
    }

    @PostMapping("/send")
    public String doSend(Authentication auth,
                         @RequestParam String recipientEmail,
                         @RequestParam double amount,
                         @RequestParam String pin,
                         RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        try {
            walletService.sendMoney(user.getId(), recipientEmail, amount, pin, userRepository);
            ra.addFlashAttribute("success", "₹" + amount + " sent successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/user/send";
    }

    // ─── Recharge & Bill ──────────────────────────────────────────
    @GetMapping("/recharge")
    public String rechargePage(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        addCommonModel(model, user);
        model.addAttribute("rechargeHistory", rechargeRepository.findByUserIdOrderByDateDesc(user.getId()));
        return "user/recharge";
    }

    @PostMapping("/recharge")
    public String doRecharge(Authentication auth,
                             @RequestParam String serviceType,
                             @RequestParam String provider,
                             @RequestParam String accountNumber,
                             @RequestParam double amount,
                             RedirectAttributes ra) {
        User user = getCurrentUser(auth);
        try {
            walletService.rechargeOrPay(user.getId(), serviceType, provider, accountNumber, amount, rechargeRepository);
            ra.addFlashAttribute("success", serviceType + " recharge of ₹" + amount + " successful!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/user/recharge";
    }

    // ─── Transactions ─────────────────────────────────────────────
    @GetMapping("/transactions")
    public String transactionsPage(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        addCommonModel(model, user);
        model.addAttribute("transactions", walletService.getTransactions(user.getId()));
        return "user/transactions";
    }

    // ─── Notifications ────────────────────────────────────────────
    @GetMapping("/notifications")
    public String notificationsPage(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        addCommonModel(model, user);
        model.addAttribute("notifications", notificationService.getByUserId(user.getId()));
        notificationService.markAllRead(user.getId());
        return "user/notifications";
    }

    // ─── Profile ──────────────────────────────────────────────────
    @GetMapping("/profile")
    public String profilePage(Authentication auth, Model model) {
        User user = getCurrentUser(auth);
        addCommonModel(model, user);
        model.addAttribute("bankAccounts", bankAccountService.getByUserId(user.getId()));
        return "user/profile";
    }
}
