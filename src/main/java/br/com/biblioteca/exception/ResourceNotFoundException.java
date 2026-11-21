// Pacote exception: exceções do domínio e o tratamento central de erros (Aula 08, Passo 7).
package br.com.biblioteca.exception;

/**
 * Exceção para "recurso não encontrado" → vira HTTP 404 no ApiErrorHandler.
 *
 * Quando usar: o id/tipo pedido não existe (usuário, livro, gênero, empréstimo,
 * assinatura ou estratégia de multa inválida).
 *
 * É RuntimeException (não precisa de "throws" na assinatura dos métodos).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String mensagem) {
        super(mensagem);
    }
}
