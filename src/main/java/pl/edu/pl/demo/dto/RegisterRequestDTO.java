package pl.edu.pl.demo.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequestDTO(
        @NotBlank(message = "Username jest wymagany")
        String username,
        @NotBlank(message = "Password jest wymagane")
        String password
) {}
