package com.example.expenseapp.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.expenseapp.model.Expense;
import com.example.expenseapp.repository.ExpenseRepository;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ExpenseRepository expenses;

    public ReportController(ExpenseRepository expenses) {
        this.expenses = expenses;
    }

    @GetMapping("/monthly")
    public ResponseEntity<?> monthlyReport(@RequestParam int year, @RequestParam int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();
        List<Expense> list = expenses.findByDateBetween(start, end);
        BigDecimal total = list.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return ResponseEntity.ok(new Object() {
            public final BigDecimal totalSpent = total;
            public final int count = list.size();
            public final List<Expense> expenses = list;
        });
    }
}
