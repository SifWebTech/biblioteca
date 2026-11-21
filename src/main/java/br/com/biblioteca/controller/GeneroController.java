// Pacote controller: a "porta de entrada" HTTP da API.
package br.com.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import br.com.biblioteca.dto.GeneroDTO;
import br.com.biblioteca.dto.GeneroResponseDTO;
import br.com.biblioteca.dto.GeneroArvoreDTO;
import br.com.biblioteca.service.GeneroService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de gêneros: recebe as requisições do Insomnia e repassa ao GeneroService.
 *
 * Não tem regra de negócio aqui: só recebe, valida o formato (@Valid) e devolve a resposta.
 *
 * Rotas:
 *  POST /generos         → cadastra gênero (201 Created)
 *  GET  /generos         → lista todos (200 OK)
 *  GET  /generos/arvore  → árvore Composite (200 OK)
 */
@RestController             // Responde HTTP com JSON
@RequestMapping("/generos") // Prefixo de todas as rotas desta classe
@Tag(name = "Generos")          // grupo no Swagger UI (Aula 12)
public class GeneroController {

    private final GeneroService generoService;

    // Injeção de dependência: o Spring entrega o GeneroService pronto
    public GeneroController(GeneroService generoService) {
        this.generoService = generoService;
    }

    @PostMapping                          // POST http://localhost:8081/generos
    @ResponseStatus(HttpStatus.CREATED)   // Sucesso responde 201 (e não 200)
    @Operation(summary = "Cadastrar genero",
               description = "Cria um genero raiz (generoPaiId null) ou um subgenero (Composite).")
    @ApiResponse(responseCode = "201", description = "Genero criado")
    @ApiResponse(responseCode = "400", description = "Nome vazio (validacao)")
    @ApiResponse(responseCode = "404", description = "Genero pai nao encontrado")
    public GeneroResponseDTO criar(
            @Valid @RequestBody GeneroDTO dto) {
        // @RequestBody: converte o JSON do corpo em GeneroDTO
        // @Valid: dispara as validações do DTO (@NotBlank...). Se falhar → 400 Bad Request

        return generoService.criar(dto);
    }

    @GetMapping                           // GET http://localhost:8081/generos
    @Operation(summary = "Listar generos",
               description = "Lista simples de todos os generos, com o id do pai.")
    @ApiResponse(responseCode = "200", description = "Lista retornada")
    public List<GeneroResponseDTO> listar() {
        return generoService.listar();
    }

    @GetMapping("/arvore")                // GET http://localhost:8081/generos/arvore
    @Operation(summary = "Arvore de generos (Composite)",
               description = "Generos raiz com seus subgeneros aninhados; folha=true quando nao tem filhos.")
    @ApiResponse(responseCode = "200", description = "Arvore retornada")
    public List<GeneroArvoreDTO> arvore() {
        return generoService.arvore();
    }
}
