// Pacote repository: camada que conversa com o banco de dados.
package br.com.biblioteca.repository;

import br.com.biblioteca.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository do Livro.
 *
 * Ligação: usado pelo LivroService (cadastro do catálogo) e pelo
 * EmprestimoService (buscar o livro e atualizar o estoque disponível).
 */
public interface LivroRepository
        extends JpaRepository<Livro, Long> {

    // select count(*) > 0 from livros where isbn = ?
    // Prepara a regra que impede cadastrar dois livros com o mesmo ISBN.
    boolean existsByIsbn(String isbn);

    // select * from livros where isbn = ?
    Optional<Livro> findByIsbn(String isbn);
}
