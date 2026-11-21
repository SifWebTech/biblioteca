package br.com.biblioteca.model.assinatura;

import br.com.biblioteca.model.TipoUsuario;

/**
 * PRODUTO CONCRETO 1: assinatura de ESTUDANTE.
 *
 * Regra: usa exatamente os valores-padrão do Singleton ConfiguracoesBiblioteca
 * (14 dias de prazo e até 3 empréstimos ativos).
 *
 * Quem cria: somente a AssinaturaFactory (que lê os valores-base do Singleton).
 */
public class AssinaturaEstudante extends Assinatura {

    private final int prazoDias;
    private final int limiteEmprestimosAtivos;

    public AssinaturaEstudante(int prazoPadraoDias, int limitePadrao) {
        super(TipoUsuario.ESTUDANTE, "Assinatura Estudante: prazo e limite padrao");
        this.prazoDias = prazoPadraoDias;            // 14 dias
        this.limiteEmprestimosAtivos = limitePadrao; // 3 livros
    }

    @Override
    public int getPrazoDias() { return prazoDias; }

    @Override
    public int getLimiteEmprestimosAtivos() { return limiteEmprestimosAtivos; }
}
