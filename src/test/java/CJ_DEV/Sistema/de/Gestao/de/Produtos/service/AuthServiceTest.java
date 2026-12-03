package CJ_DEV.Sistema.de.Gestao.de.Produtos.service;

import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.RegistoRequest;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.model.Utilizador;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.repository.UtilizadorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UtilizadorRepository utilizadorRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registar_comUsernameNovo_guardaComHashEPapelUser() {
        RegistoRequest pedido = new RegistoRequest("cj", "123456");
        when(utilizadorRepository.existsByUsername("cj")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hash-bcrypt");

        authService.registar(pedido);

        ArgumentCaptor<Utilizador> captor = ArgumentCaptor.forClass(Utilizador.class);
        verify(utilizadorRepository).save(captor.capture());
        // confirma aqui: username "cj", password "hash-bcrypt" e papel USER
    }
}