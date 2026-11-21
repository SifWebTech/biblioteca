// Pacote dto: objetos que entram e saem da API (o "retrato público" dos dados).
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de ENTRADA do gênero: o JSON que o Insomnia envia no POST /generos.
 *
 * Record (Java 16+): classe imutável e curta; o Java gera construtor,
 * getters (nome(), descricao()...), equals e toString sozinho.
 *
 * Por que não receber a entidade Genero direto? A entidade tem id, lista de
 * subgêneros e relacionamentos; o DTO expõe só o que o cliente pode mandar.
 *
 * Ligação: chega pelo GeneroController (validado pelo @Valid) e é
 * convertido em entidade dentro do GeneroService.criar().
 *
 * Exemplo de JSON:
 * { "nome": "Fantasia", "descricao": "Livros de fantasia", "generoPaiId": 1 }
 */
@Schema(description = "Dados para cadastrar um genero ou subgenero")
public record GeneroDTO(

        @Schema(description = "Nome do genero", example = "Fantasia", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Nome obrigatorio")   // Não aceita nulo, vazio ou só espaços → 400
        @Size(max = 100)                          // Mesmo limite da coluna nome (100)
        String nome,

        @Schema(description = "Descricao opcional", example = "Livros de fantasia")
        String descricao,                         // Opcional

        @Schema(description = "Id do genero pai; null para genero raiz (Composite)", example = "1")
        Long generoPaiId                          // Id do gênero "de cima"; null = gênero raiz
) {
}
