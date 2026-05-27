package pl.edu.pl.demo.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import pl.edu.pl.demo.dto.AuthResponseDTO;
import pl.edu.pl.demo.dto.LoginRequestDTO;
import pl.edu.pl.demo.dto.RegisterRequestDTO;
import pl.edu.pl.demo.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponseDTO register(@Valid @RequestBody RegisterRequestDTO request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
        return authService.login(request);
    }
}