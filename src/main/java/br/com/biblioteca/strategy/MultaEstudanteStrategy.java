package br.com.biblioteca.strategy;

import br.com.biblioteca.config.ConfiguracoesBiblioteca;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * ESTRATÉGIA 1: multa do ESTUDANTE → diária cheia.
 *
 * Fórmula: diasAtraso x multa diária padrão do Singleton (R$ 2,00).
 * Ex.: 5 dias de atraso → 5 x 2,00 = R$ 10,00.
 *
 * O nome do bean ("ESTUDANTE") é igual ao valor do enum TipoUsuario: é por ele
 * que a CalculadoraMulta encontra esta estratégia no Map.
 */
@Component("ESTUDANTE")
public class MultaEstudanteStrategy implements MultaStrategy {

    private final ConfiguracoesBiblioteca configuracoes;   // Singleton da Aula 10 (valor da diária)

    public MultaEstudanteStrategy(ConfiguracoesBiblioteca configuracoes) {
        this.configuracoes = configuracoes;
    }

    @Override
    public BigDecimal calcular(long diasAtraso) {
        return configuracoes.getMultaDiariaPadrao()
                .multiply(BigDecimal.valueOf(diasAtraso))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
