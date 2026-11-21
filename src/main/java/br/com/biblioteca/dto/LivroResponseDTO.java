// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de SAÍDA do livro: o que a API devolve no cadastro e nas consultas.
 *
 * Em vez de devolver o objeto Genero inteiro (entidade JPA com relacionamentos LAZY),
 * devolve só generoId e generoNome: JSON simples e sem risco de ciclo.
 *
 * Ligação: montado pelo LivroService.paraResponse().
 */
@Schema(description = "Livro do catalogo com estoque total e disponivel")
public record LivroResponseDTO(
        Long id,
        String titulo,
        String autor,
        String isbn,
        Integer anoPublicacao,
        Integer quantidadeTotal,        // exemplares que a biblioteca possui
        Integer quantidadeDisponivel,   // exemplares livres para empréstimo
        Long generoId,
        String generoNome               // ex.: "Tecnologia"
) {
}
