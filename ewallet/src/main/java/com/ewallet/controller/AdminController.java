package com.ewallet.controller;

import com.ewallet.model.User;
import com.ewallet.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private UserService userService;
    @Autowired private WalletService walletService;
    @Autowired private NotificationService notificationService;

    private User getCurrentUser(Authentication auth) {
        return userService.findByEmail(auth.getName()).orElseThrow();
    }

    private void addCommonModel(Model model, User user) {
        long unread = notificationService.countUnread(user.getId());
        model.addAttribute("currentUser", user);
        model.addAttribute("unreadCount", unread);
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        addCommonModel(model, admin);

        long totalUsers = userService.countUsers();
        long totalTx = walletService.getAllTransactions().size();
        double totalBalance = walletService.getTotalWalletBalance();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalTx", totalTx);
        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("recentTx", walletService.getAllTransactions().stream().limit(10).toList());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        addCommonModel(model, admin);
        model.addAttribute("users", userService.findAllUsers());
        return "admin/users";
    }

    @GetMapping("/transactions")
    public String transactions(Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        addCommonModel(model, admin);
        model.addAttribute("transactions", walletService.getAllTransactions());
        return "admin/transactions";
    }
}
