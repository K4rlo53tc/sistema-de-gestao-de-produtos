package CJ_DEV.Sistema.de.Gestao.de.Produtos.service;

import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.LoginRequest;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.RegistoRequest;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.TokenResponse;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.model.enums.Papel;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.exception.CredenciaisInvalidasException;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.exception.UsernameJaExisteException;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.model.Utilizador;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.repository.UtilizadorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service
public class AuthService {

    private final UtilizadorRepository utilizadorRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public void registar(RegistoRequest registoRequest) {
        if (utilizadorRepository.existsByUsername(registoRequest.username())) {
            throw new UsernameJaExisteException();
        }
        Utilizador utilizador = Utilizador.builder()
                .username(registoRequest.username())
                .password(passwordEncoder.encode(registoRequest.password()))
                .papel(Papel.USER)
                .build();
        utilizadorRepository.save(utilizador);
    }


    public TokenResponse login(LoginRequest loginRequest) {
        Utilizador utilizador = utilizadorRepository.findByUsername(loginRequest.username())
                .orElseThrow(CredenciaisInvalidasException::new);

        if (!passwordEncoder.matches(loginRequest.password(), utilizador.getPassword())) {
            throw new CredenciaisInvalidasException();
        }

        return new TokenResponse(tokenService.gerar(utilizador));
    }
}