package pl.edu.pl.demo.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequestDTO(
        @NotBlank(message = "Nazwa nie może być pusta")
        String name,

        @DecimalMin(value = "0.00", message = "Cena musi być większa lub równa 0")
        BigDecimal price,

        String description
) {}

