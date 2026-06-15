package com.example.expenseapp.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.expenseapp.model.AppUser;
import com.example.expenseapp.model.ApprovalStage;
import com.example.expenseapp.model.Expense;
import com.example.expenseapp.model.ExpenseStatus;
import com.example.expenseapp.repository.ExpenseRepository;
import com.example.expenseapp.repository.UserRepository;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseRepository expenses;
    private final UserRepository users;

    public ExpenseController(ExpenseRepository expenses, UserRepository users) {
        this.expenses = expenses;
        this.users = users;
    }

    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<?> submitExpense(@RequestParam BigDecimal amount,
                                           @RequestParam String date,
                                           @RequestParam String category,
                                           @RequestParam String description,
                                           @RequestParam(required = false) MultipartFile receipt,
                                           Principal principal) throws IOException {
        AppUser user = users.findByUsername(principal.getName()).orElseThrow();
        Expense e = new Expense();
        e.setAmount(amount);
        e.setDate(LocalDate.parse(date));
        e.setCategory(category);
        e.setDescription(description);
        if (receipt != null) e.setReceipt(receipt.getBytes());
        e.setEmployee(user);
        e.setStatus(ExpenseStatus.PENDING);
        e.setStage(ApprovalStage.MANAGER);
        expenses.save(e);
        return ResponseEntity.ok(e);
    }

    @GetMapping
    public List<Expense> listExpenses(Principal principal) {
        AppUser user = users.findByUsername(principal.getName()).orElseThrow();
        if (user.getRole().name().equals("EMPLOYEE")) {
            return expenses.findByEmployeeId(user.getId());
        }
        return expenses.findAll();
    }

    @PostMapping("/{id}/manager-approve")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<?> managerApprove(@PathVariable Long id, @RequestParam boolean approve) {
        Expense e = expenses.findById(id).orElseThrow();
        if (!approve) {
            e.setStatus(ExpenseStatus.REJECTED);
            e.setStage(ApprovalStage.NONE);
            expenses.save(e);
            return ResponseEntity.ok(e);
        }
        e.setStage(ApprovalStage.FINANCE);
        expenses.save(e);
        return ResponseEntity.ok(e);
    }

    @PostMapping("/{id}/finance-approve")
    @PreAuthorize("hasRole('FINANCE')")
    public ResponseEntity<?> financeApprove(@PathVariable Long id, @RequestParam boolean approve) {
        Expense e = expenses.findById(id).orElseThrow();
        if (!approve) {
            e.setStatus(ExpenseStatus.REJECTED);
            e.setStage(ApprovalStage.NONE);
            expenses.save(e);
            return ResponseEntity.ok(e);
        }
        e.setStatus(ExpenseStatus.APPROVED);
        e.setStage(ApprovalStage.NONE);
        expenses.save(e);
        return ResponseEntity.ok(e);
    }

    @PostMapping("/{id}/mark-paid")
    @PreAuthorize("hasRole('FINANCE')")
    public ResponseEntity<?> markPaid(@PathVariable Long id) {
        Expense e = expenses.findById(id).orElseThrow();
        e.setStatus(ExpenseStatus.PAID);
        e.setStage(ApprovalStage.NONE);
        expenses.save(e);
        return ResponseEntity.ok(e);
    }
}
