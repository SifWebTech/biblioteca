// Pacote controller: camada que recebe as requisições HTTP.
package br.com.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import br.com.biblioteca.dto.AssinaturaResponseDTO;
import br.com.biblioteca.factory.AssinaturaFactory;
import br.com.biblioteca.model.TipoUsuario;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/**
 * Controller das assinaturas: mostra o que a AssinaturaFactory cria.
 *
 * Rotas:
 *  - GET /assinaturas         → as assinaturas de todos os tipos (estudante e professor)
 *  - GET /assinaturas/{tipo}  → só uma (ex.: /assinaturas/professor); tipo inválido → 404
 *
 * Repare: o controller NUNCA faz "new AssinaturaEstudante(...)"; ele só pede à fábrica.
 */
@RestController
@RequestMapping("/assinaturas")
@Tag(name = "Assinaturas")          // grupo no Swagger UI (Aula 12)
public class AssinaturaController {

    private final AssinaturaFactory assinaturaFactory;

    public AssinaturaController(AssinaturaFactory assinaturaFactory) {
        this.assinaturaFactory = assinaturaFactory;
    }

    @GetMapping
    @Operation(summary = "Listar assinaturas (Factory)",
               description = "Pede a AssinaturaFactory uma assinatura de cada tipo e mostra a classe criada, o prazo e o limite.")
    @ApiResponse(responseCode = "200", description = "Assinaturas criadas pela fabrica")
    public List<AssinaturaResponseDTO> listar() {
        // Para cada tipo do enum, pede a assinatura à fábrica e converte em DTO
        return Arrays.stream(TipoUsuario.values())
                .map(assinaturaFactory::criar)
                .map(AssinaturaResponseDTO::de)
                .toList();
    }

    @GetMapping("/{tipo}")
    @Operation(summary = "Assinatura de um tipo (Factory)",
               description = "Aceita maiusculas ou minusculas (ex.: professor).")
    @ApiResponse(responseCode = "200", description = "Assinatura criada")
    @ApiResponse(responseCode = "404", description = "Assinatura invalida")
    public AssinaturaResponseDTO buscar(
            @Parameter(description = "ESTUDANTE ou PROFESSOR", example = "PROFESSOR") @PathVariable String tipo) {
        return AssinaturaResponseDTO.de(assinaturaFactory.criar(tipo));
    }
}
