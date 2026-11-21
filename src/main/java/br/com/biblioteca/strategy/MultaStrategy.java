// Pacote strategy: algoritmos intercambiáveis (padrão GoF Strategy, Aula 11).
package br.com.biblioteca.strategy;

import java.math.BigDecimal;

/**
 * PADRÃO GoF STRATEGY — a "família" de algoritmos de cálculo de multa.
 *
 * O que é: um contrato único (calcular a multa a partir dos dias de atraso).
 * Cada tipo de usuário tem a SUA implementação, e o sistema escolhe qual usar
 * em tempo de execução, sem if/switch no service.
 *
 * Implementações (cada uma é um bean cujo NOME é o tipo de usuário):
 *  - @Component("ESTUDANTE") MultaEstudanteStrategy → diária cheia (R$ 2,00/dia)
 *  - @Component("PROFESSOR") MultaProfessorStrategy → metade da diária (R$ 1,00/dia)
 *
 * Open-Closed: um novo tipo de usuário = uma nova classe com @Component("NOVO_TIPO"),
 * sem alterar CalculadoraMulta, EmprestimoService ou controllers.
 */
public interface MultaStrategy {

    /** Calcula o valor da multa (R$) para a quantidade de dias de atraso informada. */
    BigDecimal calcular(long diasAtraso);
}
