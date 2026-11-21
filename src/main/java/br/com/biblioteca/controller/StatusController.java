// Pacote controller: camada que recebe as requisições HTTP (a "porta de entrada" da API).
package br.com.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Controller de status (Etapa 1).
 *
 * Pra que serve: é um "teste de vida" da API. Se ele responde, sabemos que
 * o projeto subiu, o servidor está na porta certa e o mapeamento de rotas funciona.
 *
 * Pra onde vai: a resposta volta para quem chamou (navegador, Postman, Insomnia)
 * em formato JSON.
 *
 * Ligação: é encontrado automaticamente pela BibliotecaApplication (@SpringBootApplication),
 * porque está dentro do pacote br.com.biblioteca. Ainda não usa service nem banco.
 */
@RestController            // Diz ao Spring que esta classe responde HTTP e devolve JSON (não uma página HTML).
@RequestMapping("/api")    // Prefixo comum: toda rota desta classe começa com /api.
@Tag(name = "Status")          // grupo no Swagger UI (Aula 12)
public class StatusController {

    // Responde a GET http://localhost:8081/api/status
    @GetMapping("/status")
    @Operation(summary = "Teste de vida da API",
               description = "Responde se o servidor esta no ar.")
    @ApiResponse(responseCode = "200", description = "API no ar")
    public Map<String, String> status() {
        // O Map vira JSON automaticamente (biblioteca Jackson, que vem com o starter web):
        // {"sistema":"BiblioTech","status":"ATIVO","etapa":"1"}
        return Map.of(
                "sistema", "BiblioTech", // nome do sistema
                "status", "ATIVO",       // indica que a API está no ar
                "etapa", "1"             // etapa do roteiro em que estamos
        );
    }
}
