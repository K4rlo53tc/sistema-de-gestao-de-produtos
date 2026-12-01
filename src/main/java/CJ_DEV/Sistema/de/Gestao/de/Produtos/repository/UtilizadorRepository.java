package CJ_DEV.Sistema.de.Gestao.de.Produtos.repository;

import CJ_DEV.Sistema.de.Gestao.de.Produtos.model.Utilizador;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilizadorRepository extends JpaRepository<Utilizador, Long> {

    Optional<Utilizador> findByUsername(String username);
    boolean existsByUsername(String username);
}
