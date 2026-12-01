package CJ_DEV.Sistema.de.Gestao.de.Produtos.exception;

public class UsernameJaExisteException extends RuntimeException {
    public UsernameJaExisteException() {
        super("O nome de utilizador já existe");
    }
}
