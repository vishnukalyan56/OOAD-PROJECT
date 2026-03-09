package com.wallet.controller;

import com.wallet.model.Transaction;
import com.wallet.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * GET / → Display home page with transaction form and list.
     */
    @GetMapping("/")
    public String homePage(Model model) {
        model.addAttribute("transaction", new Transaction());
        model.addAttribute("transactions", transactionService.getAllTransactions());
        return "index";
    }

    /**
     * POST /save → Validate and save a new transaction.
     */
    @PostMapping("/save")
    public String saveTransaction(@Valid @ModelAttribute("transaction") Transaction transaction,
                                  BindingResult bindingResult,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {

        // Check for validation errors from annotations
        if (bindingResult.hasErrors()) {
            model.addAttribute("transactions", transactionService.getAllTransactions());
            return "index";
        }

        try {
            transactionService.saveTransaction(transaction);
            redirectAttributes.addFlashAttribute("successMessage", "Transaction saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/";
    }
}
