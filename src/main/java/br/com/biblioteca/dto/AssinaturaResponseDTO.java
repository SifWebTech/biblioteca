// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import br.com.biblioteca.model.TipoUsuario;
import br.com.biblioteca.model.assinatura.Assinatura;

/**
 * DTO de SAÍDA de uma assinatura (resposta do GET /assinaturas).
 *
 * Pra que serve: mostrar no JSON as regras que a Factory montou para cada tipo,
 * sem expor a classe interna Assinatura.
 */
@Schema(description = "Assinatura criada pela AssinaturaFactory")
public record AssinaturaResponseDTO(
        TipoUsuario tipo,                // ESTUDANTE ou PROFESSOR
        String descricao,                // texto explicando o plano
        String classeCriada,             // nome da classe concreta que a Factory instanciou
        int prazoDias,                   // dias para devolver
        int limiteEmprestimosAtivos      // máximo de livros ao mesmo tempo
) {
    /** Converte a Assinatura (criada pela Factory) neste DTO. */
    public static AssinaturaResponseDTO de(Assinatura assinatura) {
        return new AssinaturaResponseDTO(
                assinatura.getTipo(),
                assinatura.getDescricao(),
                assinatura.getClass().getSimpleName(),   // prova do polimorfismo na demonstração
                assinatura.getPrazoDias(),
                assinatura.getLimiteEmprestimosAtivos());
    }
}
