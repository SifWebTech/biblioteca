package br.com.biblioteca.strategy;

import br.com.biblioteca.exception.RequisicaoInvalidaException;
import br.com.biblioteca.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;

/**
 * CONTEXTO do Strategy: escolhe e executa a estratégia de multa certa.
 *
 * O truque do Spring (Aula 11): ao injetar Map<String, MultaStrategy>, o Spring
 * entrega TODAS as implementações, com a chave = nome do bean:
 *     { "ESTUDANTE" → MultaEstudanteStrategy, "PROFESSOR" → MultaProfessorStrategy }
 * Então escolher a estratégia é só um "get" no mapa — sem if/switch — e a lista
 * cresce sozinha quando alguém cria um novo bean MultaStrategy.
 *
 * Ligação:
 *  - EmprestimoService.devolver() chama calcular(tipoDoUsuario, diasAtraso).
 *  - MultaController (GET /multas/simular) usa para a demonstração.
 *
 * Strategy x Factory (não confundir): a Factory decide QUAL OBJETO criar
 * (assinatura); a Strategy decide QUAL COMPORTAMENTO executar (cálculo da multa).
 */
@Component
public class CalculadoraMulta {

    private final Map<String, MultaStrategy> estrategias;   // preenchido pelo Spring

    public CalculadoraMulta(Map<String, MultaStrategy> estrategias) {
        this.estrategias = estrategias;
    }

    /** Devolve a estratégia do tipo informado; tipo sem estratégia → 404. */
    public MultaStrategy estrategiaPara(String tipo) {
        String normalizado = tipo == null ? "" : tipo.trim().toUpperCase(Locale.ROOT);   // aceita "professor"
        MultaStrategy estrategia = estrategias.get(normalizado);
        if (estrategia == null) {
            throw new ResourceNotFoundException("Estrategia de multa invalida: " + tipo);
        }
        return estrategia;
    }

    /** Calcula a multa usando a estratégia do tipo de usuário. Dias negativos → 400. */
    public BigDecimal calcular(String tipo, long diasAtraso) {
        if (diasAtraso < 0) {
            throw new RequisicaoInvalidaException("Dias de atraso nao pode ser negativo");
        }
        return estrategiaPara(tipo).calcular(diasAtraso);   // Strategy em ação (polimorfismo)
    }
}
