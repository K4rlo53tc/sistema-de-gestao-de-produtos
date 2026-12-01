package CJ_DEV.Sistema.de.Gestao.de.Produtos.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "O username é obrigatório.")
        String username,

        @NotBlank(message = "A password é obrigatória.")
        String password
) {
}