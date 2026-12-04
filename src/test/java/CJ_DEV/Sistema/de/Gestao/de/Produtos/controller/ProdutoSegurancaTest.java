package CJ_DEV.Sistema.de.Gestao.de.Produtos.controller;

import CJ_DEV.Sistema.de.Gestao.de.Produtos.config.SecurityConfig;
import CJ_DEV.Sistema.de.Gestao.de.Produtos.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProdutoController.class)
@Import(SecurityConfig.class)
class ProdutoSegurancaTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService produtoService;

    @Test
    void excluir_semToken_devolve401() throws Exception {
        mockMvc.perform(delete("/api/produtos/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void excluir_comoUser_devolve403ENaoExclui() throws Exception {
        mockMvc.perform(delete("/api/produtos/1")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.erro").value("Não tens permissão para esta operação."));

        verify(produtoService, never()).excluirProduto(any());
    }

    @Test
    void excluir_comoAdmin_devolve204() throws Exception {
        mockMvc.perform(delete("/api/produtos/1")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isNoContent());
        verify(produtoService).excluirProduto(1L);

    }
}
