// Subpacote model.assinatura: hierarquia de assinaturas (o "produto" da Factory, Aula 10 Passo 3).
package br.com.biblioteca.model.assinatura;

import br.com.biblioteca.model.TipoUsuario;

/**
 * PRODUTO ABSTRATO da Factory: o que toda assinatura da biblioteca tem em comum.
 *
 * O que é: o "plano" do usuário, que define as regras de empréstimo dele
 * (quantos dias pode ficar com o livro e quantos livros pode ter ao mesmo tempo).
 *
 * Por que abstrata: ninguém cria uma "Assinatura" genérica; só existem as
 * concretas (AssinaturaEstudante, AssinaturaProfessor). Cada uma responde
 * do seu jeito aos métodos abstratos → POLIMORFISMO.
 *
 * Value object: não vira tabela no banco. O banco guarda só o tipo do usuário
 * (ESTUDANTE/PROFESSOR) e a AssinaturaFactory recria a assinatura quando precisa
 * (mesma ideia do Cupom na Aula 10: "persistimos o código, não uma tabela").
 *
 * Ligação:
 *  - AssinaturaFactory decide QUAL subclasse criar.
 *  - EmprestimoService usa getPrazoDias() e getLimiteEmprestimosAtivos().
 *  - AssinaturaController mostra as assinaturas (GET /assinaturas).
 */
public abstract class Assinatura {

    private final TipoUsuario tipo;      // a qual tipo de usuário esta assinatura pertence
    private final String descricao;      // texto amigável para a resposta da API

    // protected: só as subclasses chamam (via super(...))
    protected Assinatura(TipoUsuario tipo, String descricao) {
        this.tipo = tipo;
        this.descricao = descricao;
    }

    public TipoUsuario getTipo() { return tipo; }
    public String getDescricao() { return descricao; }

    /** Quantos dias o usuário tem para devolver o livro. Cada subclasse define o seu. */
    public abstract int getPrazoDias();

    /** Quantos empréstimos ATIVOS o usuário pode ter ao mesmo tempo. Cada subclasse define o seu. */
    public abstract int getLimiteEmprestimosAtivos();
}
