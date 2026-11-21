// Pacote controller: camada que recebe as requisições HTTP.
package br.com.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import br.com.biblioteca.dto.MultaSimulacaoDTO;
import br.com.biblioteca.strategy.CalculadoraMulta;
import br.com.biblioteca.strategy.MultaStrategy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Controller de simulação de multa (demonstração do Strategy).
 *
 * Rota: GET /multas/simular?tipo=PROFESSOR&diasAtraso=5
 *  - mesma entrada (dias de atraso), comportamento diferente por tipo
 *  - tipo sem estratégia → 404; dias negativos → 400; parâmetro faltando → 400
 */
@RestController
@RequestMapping("/multas")
@Tag(name = "Multas")          // grupo no Swagger UI (Aula 12)
public class MultaController {

    private final CalculadoraMulta calculadoraMulta;

    public MultaController(CalculadoraMulta calculadoraMulta) {
        this.calculadoraMulta = calculadoraMulta;
    }

    @GetMapping("/simular")
    @Operation(summary = "Simular multa (Strategy)",
               description = "Mesma quantidade de dias, calculo diferente por tipo: estudante R$ 2,00/dia, professor R$ 1,00/dia.")
    @ApiResponse(responseCode = "200", description = "Multa calculada")
    @ApiResponse(responseCode = "400", description = "Dias negativos ou parametro ausente/invalido")
    @ApiResponse(responseCode = "404", description = "Tipo sem estrategia de multa")
    public MultaSimulacaoDTO simular(
            @Parameter(description = "ESTUDANTE ou PROFESSOR", example = "PROFESSOR") @RequestParam String tipo,
            @Parameter(description = "Dias de atraso (0 ou mais)", example = "5") @RequestParam long diasAtraso) {
        BigDecimal valor = calculadoraMulta.calcular(tipo, diasAtraso);        // valida e calcula
        MultaStrategy estrategia = calculadoraMulta.estrategiaPara(tipo);       // só para mostrar qual foi
        return new MultaSimulacaoDTO(
                tipo.trim().toUpperCase(Locale.ROOT),
                estrategia.getClass().getSimpleName(),
                diasAtraso,
                valor);
    }
}
