package br.com.biblioteca.exception;

/**
 * Exceção para "regra de negócio violada" → vira HTTP 409 Conflict no ApiErrorHandler.
 *
 * Quando usar: a requisição é válida, mas conflita com o estado atual do sistema
 * (e-mail ou ISBN duplicado, livro sem estoque, limite de empréstimos atingido,
 * empréstimo já devolvido).
 */
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
