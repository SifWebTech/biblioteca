package br.com.biblioteca.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * "BALCÃO CENTRAL DE ERROS" da API (Aula 08, Passo 7).
 *
 * O que faz: intercepta as exceções lançadas por QUALQUER controller/service
 * e traduz cada uma em um JSON limpo com o status HTTP correto:
 *     { "erro": "nao_encontrado", "mensagem": "Livro nao encontrado" }
 *
 * Sem ele: o cliente recebia só {"status":404,"error":"Not Found"}, sem dizer O QUE
 * deu errado (ou um 500 com stack trace).
 *
 * Tabela (quem trata o quê):
 *  - ResourceNotFoundException        → 404 "nao_encontrado"
 *  - RegraDeNegocioException          → 409 "regra_de_negocio"
 *  - RequisicaoInvalidaException      → 400 "requisicao_invalida"
 *  - MethodArgumentNotValidException  → 400 "validacao" (falha do @Valid no DTO, lista os campos)
 *  - HttpMessageNotReadableException  → 400 "json_invalido" (JSON quebrado ou enum inexistente, ex.: tipo "ALUNO")
 *  - Parâmetro de URL faltando/errado → 400 "parametro_invalido" (ex.: ?diasAtraso=abc)
 */
@RestControllerAdvice   // vale para todos os @RestController do projeto
public class ApiErrorHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)                       // 404
    public Map<String, String> naoEncontrado(ResourceNotFoundException ex) {
        return corpo("nao_encontrado", ex.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)                        // 409
    public Map<String, String> regraDeNegocio(RegraDeNegocioException ex) {
        return corpo("regra_de_negocio", ex.getMessage());
    }

    @ExceptionHandler(RequisicaoInvalidaException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)                     // 400
    public Map<String, String> requisicaoInvalida(RequisicaoInvalidaException ex) {
        return corpo("requisicao_invalida", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)                     // 400
    public Map<String, String> validacao(MethodArgumentNotValidException ex) {
        // Junta todos os campos com erro: "generoId: Genero obrigatorio | titulo: Titulo obrigatorio"
        String campos = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .sorted()                                       // ordem estável na resposta
                .collect(Collectors.joining(" | "));
        return corpo("validacao", campos);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)                     // 400
    public Map<String, String> jsonInvalido(HttpMessageNotReadableException ex) {
        return corpo("json_invalido",
                "Corpo da requisicao invalido (verifique o JSON e os valores permitidos, ex.: tipo ESTUDANTE ou PROFESSOR)");
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)                     // 400
    public Map<String, String> parametroInvalido(Exception ex) {
        String nome = ex instanceof MissingServletRequestParameterException m
                ? m.getParameterName()
                : ((MethodArgumentTypeMismatchException) ex).getName();
        return corpo("parametro_invalido", "Parametro ausente ou invalido: " + nome);
    }

    // Monta o JSON padrão { "erro": ..., "mensagem": ... } mantendo a ordem dos campos
    private Map<String, String> corpo(String erro, String mensagem) {
        Map<String, String> resposta = new LinkedHashMap<>();
        resposta.put("erro", erro);
        resposta.put("mensagem", mensagem);
        return resposta;
    }
}
