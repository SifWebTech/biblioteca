// Pacote controller: a "porta de entrada" HTTP da API.
package br.com.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import br.com.biblioteca.dto.LivroDTO;
import br.com.biblioteca.dto.LivroResponseDTO;
import br.com.biblioteca.service.LivroService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de livros (catálogo).
 *
 * Rotas:
 *  POST /livros       → cadastrar (201; 400 dados inválidos; 404 gênero inexistente; 409 ISBN repetido)
 *  GET  /livros       → listar catálogo (200)
 *  GET  /livros/{id}  → buscar por id (200; 404 se não existir)
 */
@RestController
@RequestMapping("/livros")
@Tag(name = "Livros")          // grupo no Swagger UI (Aula 12)
public class LivroController {

    private final LivroService livroService;

    // Injeção de dependência: o Spring entrega o LivroService pronto
    public LivroController(LivroService livroService) {
        this.livroService = livroService;
    }

    @PostMapping                          // POST http://localhost:8081/livros
    @ResponseStatus(HttpStatus.CREATED)   // Sucesso = 201
    @Operation(summary = "Cadastrar livro",
               description = "Cadastra um livro no catalogo; quantidadeDisponivel comeca igual a quantidadeTotal.")
    @ApiResponse(responseCode = "201", description = "Livro criado")
    @ApiResponse(responseCode = "400", description = "Dados invalidos")
    @ApiResponse(responseCode = "404", description = "Genero nao encontrado")
    @ApiResponse(responseCode = "409", description = "ISBN ja cadastrado")
    public LivroResponseDTO criar(
            @Valid @RequestBody LivroDTO dto) {   // JSON → LivroDTO, validado pelo @Valid

        return livroService.criar(dto);
    }

    @GetMapping                           // GET http://localhost:8081/livros
    @Operation(summary = "Listar catalogo",
               description = "Lista todos os livros com estoque total e disponivel.")
    @ApiResponse(responseCode = "200", description = "Lista retornada")
    public List<LivroResponseDTO> listar() {

        return livroService.listar();
    }

    @GetMapping("/{id}")                  // GET http://localhost:8081/livros/1
    @Operation(summary = "Buscar livro por id",
               description = "Retorna um livro com o estoque atual.")
    @ApiResponse(responseCode = "200", description = "Livro encontrado")
    @ApiResponse(responseCode = "404", description = "Livro nao encontrado")
    public LivroResponseDTO buscarPorId(
            @Parameter(description = "ID do livro", example = "1") @PathVariable Long id) {      // {id} vem da URL

        return livroService.buscarPorId(id);
    }
}
