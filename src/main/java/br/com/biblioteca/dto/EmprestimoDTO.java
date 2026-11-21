// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * DTO de ENTRADA do empréstimo: o JSON enviado no POST /emprestimos.
 *
 * O campo dataEmprestimo é opcional: se não for informado (null), o
 * EmprestimoService usa a data atual (LocalDate.now()). Permitir informar
 * uma data facilita simular empréstimos antigos e testar atrasos/multas.
 *
 * Ligação: EmprestimoController (@Valid) → EmprestimoService.criar().
 */
@Schema(description = "Dados para realizar um emprestimo")
public record EmprestimoDTO(

        @Schema(description = "Id do usuario", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Usuario obrigatorio")
        Long usuarioId,          // id de um usuário já cadastrado em /usuarios

        @Schema(description = "Id do livro", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Livro obrigatorio")
        Long livroId,            // id de um livro já cadastrado em /livros

        @Schema(description = "Data da retirada (opcional; sem data = hoje)", example = "2026-11-01")
        LocalDate dataEmprestimo // opcional: se null, o service usa hoje
) {
}
