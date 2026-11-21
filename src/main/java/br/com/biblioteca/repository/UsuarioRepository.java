// Pacote repository: camada que conversa com o banco de dados.
package br.com.biblioteca.repository;

import br.com.biblioteca.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository do Usuario.
 *
 * É uma INTERFACE: não escrevemos a implementação nem SQL. O Spring Data JPA cria
 * a classe sozinho ao iniciar a aplicação.
 *
 * Herda de JpaRepository<Usuario, Long> (entidade, tipo do id) e ganha de graça:
 * save(), findById(), findAll(), deleteById(), count()...
 *
 * Ligação: usado pelo UsuarioService (próxima etapa); trabalha com a entidade Usuario.
 */
public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    // "Query method": o Spring lê o NOME do método e gera o SQL.
    // existsByEmail → select count(*) > 0 from usuarios where email = ?
    // Vai servir para a regra "e-mail único" (responder 409 se já existir).
    boolean existsByEmail(String email);

    // findByEmail → select * from usuarios where email = ?
    // Optional = pode vir vazio (usuário não encontrado), evitando NullPointerException.
    Optional<Usuario> findByEmail(String email);
}
