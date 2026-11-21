// Pacote repository: camada que conversa com o banco de dados.
package br.com.biblioteca.repository;

import br.com.biblioteca.model.Genero;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository do Genero (gêneros e subgêneros).
 *
 * Não precisa de método extra: save(), findById() e findAll() herdados do
 * JpaRepository bastam.
 *
 * Ligação: usado pelo GeneroService para cadastrar, buscar o gênero pai
 * e carregar todos os gêneros de uma vez para montar a árvore (Composite).
 */
public interface GeneroRepository
        extends JpaRepository<Genero, Long> {
}
