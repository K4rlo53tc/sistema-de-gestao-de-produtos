package CJ_DEV.Sistema.de.Gestao.de.Produtos.exception;

public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException() {
        super("Utilizador ou password inválidos.");
    }
}
