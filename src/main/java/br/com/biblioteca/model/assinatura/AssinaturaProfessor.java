package br.com.biblioteca.model.assinatura;

import br.com.biblioteca.model.TipoUsuario;

/**
 * PRODUTO CONCRETO 2: assinatura de PROFESSOR.
 *
 * Regra: professor usa livros para preparar aulas e pesquisas, então tem
 * benefícios em relação ao padrão do Singleton:
 *  - prazo em DOBRO   → 14 x 2 = 28 dias
 *  - limite +2 livros → 3 + 2  = 5 empréstimos ativos
 *
 * Quem cria: somente a AssinaturaFactory (que lê os valores-base do Singleton).
 */
public class AssinaturaProfessor extends Assinatura {

    private static final int MULTIPLICADOR_PRAZO = 2;   // prazo em dobro
    private static final int LIVROS_EXTRAS = 2;         // 2 livros a mais que o padrão

    private final int prazoDias;
    private final int limiteEmprestimosAtivos;

    public AssinaturaProfessor(int prazoPadraoDias, int limitePadrao) {
        super(TipoUsuario.PROFESSOR, "Assinatura Professor: prazo em dobro e +2 livros");
        this.prazoDias = prazoPadraoDias * MULTIPLICADOR_PRAZO;    // 28 dias
        this.limiteEmprestimosAtivos = limitePadrao + LIVROS_EXTRAS; // 5 livros
    }

    @Override
    public int getPrazoDias() { return prazoDias; }

    @Override
    public int getLimiteEmprestimosAtivos() { return limiteEmprestimosAtivos; }
}
