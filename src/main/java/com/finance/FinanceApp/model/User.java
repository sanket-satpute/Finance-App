package com.finance.FinanceApp.model;

import com.finance.FinanceApp.enums.Role;
import com.finance.FinanceApp.enums.Status;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Please provide a valid email address")
    @NotBlank(message = "Email is required")
    private String email;

    @Size(min = 8, message = "Password must be at least 8 characters long")
    private String password;
    @Enumerated(EnumType.STRING)
    private Role role; //(ENUM: ADMIN, ANALYST, VIEWER)
    @Enumerated(EnumType.STRING)
    private Status status; //(ENUM: ACTIVE, INACTIVE)
    private Date createdAt;
}
