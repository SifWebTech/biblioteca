// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO de ENTRADA do livro: o JSON enviado no POST /livros.
 *
 * Não pede quantidadeDisponivel: ao cadastrar, todos os exemplares estão na
 * prateleira, então o LivroService copia quantidadeTotal para disponível.
 * Assim o cliente da API não consegue mandar um estoque incoerente (ex.: disponível > total).
 *
 * Ligação: LivroController (@Valid) → LivroService.criar().
 */
@Schema(description = "Dados para cadastrar um livro no catalogo")
public record LivroDTO(

        @Schema(description = "Titulo do livro", example = "Clean Code", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Titulo obrigatorio")
        @Size(max = 150)                                   // Mesmo limite da coluna titulo
        String titulo,

        @Schema(description = "Autor", example = "Robert C. Martin", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Autor obrigatorio")
        @Size(max = 120)
        String autor,

        @Schema(description = "ISBN unico", example = "9780132350884", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "ISBN obrigatorio")
        @Size(max = 20)
        String isbn,

        @Schema(description = "Ano de publicacao (opcional)", example = "2008")
        @Positive(message = "Ano deve ser positivo")       // Opcional, mas se vier tem que ser > 0
        Integer anoPublicacao,

        @Schema(description = "Total de exemplares (maior que zero)", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Quantidade obrigatoria")
        @Positive(message = "Quantidade deve ser maior que zero")   // 0 ou negativo → 400
        Integer quantidadeTotal,

        @Schema(description = "Id de um genero ja cadastrado", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Genero obrigatorio")           // Todo livro precisa de um gênero
        Long generoId                                      // id de um gênero já cadastrado em /generos

) {
}
