package com.example.expenseapp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.expenseapp.model.AppUser;
import com.example.expenseapp.model.UserRole;
import com.example.expenseapp.repository.UserRepository;

@SpringBootApplication
public class ExpenseAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExpenseAppApplication.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    CommandLineRunner seed(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (users.count() == 0) {
                users.save(new AppUser(null, "alice", encoder.encode("password"), "Alice Employee", UserRole.EMPLOYEE));
                users.save(new AppUser(null, "bob", encoder.encode("password"), "Bob Manager", UserRole.MANAGER));
                users.save(new AppUser(null, "carol", encoder.encode("password"), "Carol Finance", UserRole.FINANCE));
            }
        };
    }
}
