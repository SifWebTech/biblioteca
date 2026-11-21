package br.com.biblioteca.exception;

/**
 * Exceção para "dado inválido verificado no service" → vira HTTP 400 no ApiErrorHandler.
 *
 * Quando usar: erros de entrada que a anotação do DTO não consegue checar sozinha
 * (ex.: data de devolução anterior ao empréstimo, dias de atraso negativos).
 * Erros de @NotBlank/@Email/@Positive continuam vindo do @Valid (MethodArgumentNotValidException).
 */
public class RequisicaoInvalidaException extends RuntimeException {

    public RequisicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
