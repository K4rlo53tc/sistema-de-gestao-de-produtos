package CJ_DEV.Sistema.de.Gestao.de.Produtos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistoRequest(
        @NotBlank(message = "O username é obrigatório.")
        @Size(min = 3, max = 50, message = "O username deve ter entre 3 e 50 caracteres.")
        String username,

        @NotBlank(message = "A password é obrigatória.")
        @Size(min = 6, max = 72, message = "A password deve ter entre 6 e 72 caracteres.")
        String password
) {
}