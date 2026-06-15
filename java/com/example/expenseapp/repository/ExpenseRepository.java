package com.example.expenseapp.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.expenseapp.model.Expense;
import com.example.expenseapp.model.ExpenseStatus;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByEmployeeId(Long employeeId);
    List<Expense> findByStatus(ExpenseStatus status);
    List<Expense> findByDateBetween(LocalDate start, LocalDate end);
}
