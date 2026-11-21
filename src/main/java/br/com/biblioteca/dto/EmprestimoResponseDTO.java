// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import br.com.biblioteca.model.StatusEmprestimo;
import br.com.biblioteca.model.TipoUsuario;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de SAÍDA do empréstimo: o que a API devolve ao criar, consultar e devolver.
 *
 * Em vez de expor as entidades Usuario e Livro inteiras (relacionamentos LAZY),
 * traz apenas os dados resumidos necessários para o cliente da API.
 *
 * Ligação: montado pelo EmprestimoService.paraResponse().
 */
@Schema(description = "Emprestimo com prazo (Factory), dias de atraso e multa (Strategy)")
public record EmprestimoResponseDTO(
        Long id,
        Long usuarioId,
        String usuarioNome,
        TipoUsuario usuarioTipo,
        Long livroId,
        String livroTitulo,
        LocalDate dataEmprestimo,
        LocalDate dataPrevista,
        LocalDate dataDevolucao,
        StatusEmprestimo status,
        long diasAtraso,
        BigDecimal valorMulta
) {
}
