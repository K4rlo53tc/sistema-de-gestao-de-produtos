package CJ_DEV.Sistema.de.Gestao.de.Produtos.service;

import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.LoginRequest;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.RegistoRequest;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.dto.TokenResponse;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.exception.CredenciaisInvalidasException;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.exception.UsernameJaExisteException;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.model.Utilizador;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.model.enums.Papel;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.repository.UtilizadorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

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
        Utilizador guardado = captor.getValue();
        assertEquals("cj", guardado.getUsername());
        assertEquals("hash-bcrypt", guardado.getPassword());
        assertEquals(Papel.USER, guardado.getPapel());
    }

    @Test
    void registar_comUsernameRepetido_lancaExcecaoENaoGuarda() {
        RegistoRequest pedido = new RegistoRequest("cj", "123456");
        when(utilizadorRepository.existsByUsername("cj")).thenReturn(true);

        assertThrows(UsernameJaExisteException.class, () -> authService.registar(pedido));

        verify(utilizadorRepository, never()).save(any());
    }

    @Test
    void login_comCredenciaisCorretas_devolveToken() {
        Utilizador utilizador = Utilizador.builder().username("cj").password("hash-bcrypt").build();
        when(utilizadorRepository.findByUsername("cj")).thenReturn(Optional.of(utilizador));
        when(passwordEncoder.matches("123456", "hash-bcrypt")).thenReturn(true);
        when(tokenService.gerar(utilizador)).thenReturn("token-falso");

        TokenResponse resposta = authService.login(new LoginRequest("cj", "123456"));

        assertEquals("token-falso", resposta.token());
    }

    @Test
    void login_comPasswordErrada_lancaCredenciaisInvalidas() {

        Utilizador utilizador = Utilizador.builder().username("cj").password("hash-bcrypt").build();
        when(utilizadorRepository.findByUsername("cj")).thenReturn(Optional.of(utilizador));
        when(passwordEncoder.matches("123456", "hash-bcrypt")).thenReturn(false);
        assertThrows(CredenciaisInvalidasException.class,
                () -> authService.login(new LoginRequest("cj", "123456")));

        verifyNoInteractions(tokenService);

    }

    @Test
    void login_comUtilizadorInexistente_lancaCredenciaisInvalidas() {

        when(utilizadorRepository.findByUsername("cj")).thenReturn(Optional.empty());

        assertThrows(CredenciaisInvalidasException.class,
                () -> authService.login(new LoginRequest("cj", "123456")));

        verifyNoInteractions(passwordEncoder, tokenService);
    }
}