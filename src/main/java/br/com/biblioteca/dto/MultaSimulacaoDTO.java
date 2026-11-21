// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * DTO de SAÍDA da simulação de multa (GET /multas/simular).
 *
 * Pra que serve: mostrar na demonstração qual estratégia foi escolhida
 * e quanto ela calculou, sem precisar fazer um empréstimo de verdade.
 */
@Schema(description = "Resultado da simulacao de multa (Strategy)")
public record MultaSimulacaoDTO(
        String tipo,                 // tipo de usuário informado (ESTUDANTE / PROFESSOR)
        String estrategiaUsada,      // classe concreta que calculou (prova do Strategy)
        long diasAtraso,             // dias de atraso informados
        BigDecimal valorMulta        // resultado do cálculo
) {
}
