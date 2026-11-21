// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * DTO de SAÍDA do gênero: o JSON devolvido no POST /generos e no GET /generos.
 *
 * Devolve só o id do pai (generoPaiId), e não o objeto pai inteiro: isso evita
 * o ciclo pai → filhos → pai... que travaria a conversão para JSON (Jackson).
 *
 * Ligação: montado pelo GeneroService.paraResponse() a partir da entidade Genero.
 */
@Schema(description = "Genero cadastrado")
public record GeneroResponseDTO(
        Long id,           // id gerado pelo banco
        String nome,
        String descricao,
        Long generoPaiId   // null quando é gênero raiz
) {
}
