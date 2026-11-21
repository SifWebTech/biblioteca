// Pacote model: classes que representam os dados do sistema.
package br.com.biblioteca.model;

/**
 * Enum com as situações possíveis de um empréstimo.
 *
 * Pra que serve: o status só pode ser um destes três valores (nada de texto livre).
 *
 * Ligação:
 *  - Usado no campo "status" do Emprestimo (gravado como texto no banco).
 *  - O EmprestimoService (próxima etapa) é quem muda o status:
 *    ATIVO ao emprestar, DEVOLVIDO ao receber o livro, ATRASADO se passar do prazo.
 */
public enum StatusEmprestimo {
    ATIVO,      // livro emprestado e ainda dentro do prazo
    DEVOLVIDO,  // livro devolvido à biblioteca
    ATRASADO    // passou da data prevista e não foi devolvido
}
