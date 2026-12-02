package br.com.biblioteca.strategy;

import br.com.biblioteca.config.ConfiguracoesBiblioteca;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * ESTRATÉGIA 2: multa do PROFESSOR → metade da diária.
 *
 * Fórmula: diasAtraso x (multa diária padrão do Singleton / 2) = R$ 1,00 por dia.
 * Ex.: 5 dias de atraso → 5 x 1,00 = R$ 5,00 (a estudante pagaria R$ 10,00).
 *
 * O nome do bean ("PROFESSOR") é igual ao valor do enum TipoUsuario.
 */
@Component("PROFESSOR")
public class MultaProfessorStrategy implements MultaStrategy {

    private static final BigDecimal FATOR_DESCONTO = new BigDecimal("0.5");   // paga 50% da diária

    private final ConfiguracoesBiblioteca configuracoes;   // Singleton da Aula 10 (valor da diária)

    public MultaProfessorStrategy(ConfiguracoesBiblioteca configuracoes) {
        this.configuracoes = configuracoes;
    }

    @Override
    public BigDecimal calcular(long diasAtraso) {
        BigDecimal diariaProfessor = configuracoes.getMultaDiariaPadrao().multiply(FATOR_DESCONTO);
        return diariaProfessor
                .multiply(BigDecimal.valueOf(diasAtraso))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
