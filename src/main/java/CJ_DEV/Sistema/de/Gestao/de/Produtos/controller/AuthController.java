package CJ_DEV.Sistema.de.Gestao.de.Produtos.controller;

import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.LoginRequest;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.RegistoRequest;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.TokenResponse;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registar")
    public ResponseEntity<Void> registar(@Valid @RequestBody RegistoRequest registoRequest) {
        authService.registar(registoRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(authService.login(loginRequest));
    }
}