// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

/**
 * DTO de ENTRADA opcional da devolução: JSON do PATCH /emprestimos/{id}/devolucao.
 *
 * Se o cliente enviar sem corpo JSON ou com dataDevolucao = null,
 * o EmprestimoService considera a data atual (LocalDate.now()).
 * Informar a data permite simular devoluções com atraso nos testes.
 */
@Schema(description = "Dados opcionais da devolucao")
public record DevolucaoDTO(

        @Schema(description = "Data da devolucao (opcional; sem data = hoje)", example = "2026-11-19")
        LocalDate dataDevolucao   // opcional: se null, o service usa hoje
) {
}
