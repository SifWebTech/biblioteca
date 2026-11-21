// Pacote controller: a "porta de entrada" HTTP da API.
package br.com.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import br.com.biblioteca.dto.DevolucaoDTO;
import br.com.biblioteca.dto.EmprestimoDTO;
import br.com.biblioteca.dto.EmprestimoResponseDTO;
import br.com.biblioteca.service.EmprestimoService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de empréstimos e devoluções.
 *
 * Rotas:
 *  POST  /emprestimos                → realizar empréstimo (201; 400; 404; 409)
 *  GET   /emprestimos                → listar todos ou filtrar por ?usuarioId= (200; 404)
 *  GET   /emprestimos/{id}           → buscar por id (200; 404)
 *  PATCH /emprestimos/{id}/devolucao → devolver livro e calcular multa (200; 400; 404; 409)
 */
@RestController
@RequestMapping("/emprestimos")
@Tag(name = "Emprestimos")          // grupo no Swagger UI (Aula 12)
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    // Injeção de dependência pelo construtor
    public EmprestimoController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @PostMapping                          // POST http://localhost:8081/emprestimos
    @ResponseStatus(HttpStatus.CREATED)   // Sucesso = 201
    @Operation(summary = "Realizar emprestimo",
               description = "Baixa 1 exemplar do estoque. Prazo e limite vem da assinatura do usuario (Factory): estudante 14 dias/3 livros, professor 28 dias/5 livros.")
    @ApiResponse(responseCode = "201", description = "Emprestimo criado (ATIVO)")
    @ApiResponse(responseCode = "400", description = "usuarioId ou livroId ausente")
    @ApiResponse(responseCode = "404", description = "Usuario ou livro nao encontrado")
    @ApiResponse(responseCode = "409", description = "Livro sem exemplares ou limite de emprestimos atingido")
    public EmprestimoResponseDTO criar(@Valid @RequestBody EmprestimoDTO dto) {
        return emprestimoService.criar(dto);
    }

    @GetMapping                           // GET /emprestimos ou /emprestimos?usuarioId=1
    @Operation(summary = "Listar emprestimos",
               description = "Lista todos ou apenas os de um usuario (?usuarioId=).")
    @ApiResponse(responseCode = "200", description = "Lista retornada")
    @ApiResponse(responseCode = "404", description = "Usuario do filtro nao encontrado")
    public List<EmprestimoResponseDTO> listar(
            @Parameter(description = "Filtra pelo usuario (opcional)", example = "1")
            @RequestParam(required = false) Long usuarioId) {
        return emprestimoService.listar(usuarioId);
    }

    @GetMapping("/{id}")                  // GET http://localhost:8081/emprestimos/1
    @Operation(summary = "Buscar emprestimo por id",
               description = "Retorna um emprestimo com dias de atraso e multa.")
    @ApiResponse(responseCode = "200", description = "Emprestimo encontrado")
    @ApiResponse(responseCode = "404", description = "Emprestimo nao encontrado")
    public EmprestimoResponseDTO buscarPorId(
            @Parameter(description = "ID do emprestimo", example = "1") @PathVariable Long id) {
        return emprestimoService.buscarPorId(id);
    }

    @PatchMapping("/{id}/devolucao")      // PATCH http://localhost:8081/emprestimos/1/devolucao
    @Operation(summary = "Devolver livro",
               description = "Repoe o estoque e calcula a multa pela estrategia do tipo de usuario (Strategy): estudante R$ 2,00/dia, professor R$ 1,00/dia. Corpo opcional (sem data = hoje).")
    @ApiResponse(responseCode = "200", description = "Devolucao registrada (DEVOLVIDO)")
    @ApiResponse(responseCode = "400", description = "Data de devolucao anterior ao emprestimo")
    @ApiResponse(responseCode = "404", description = "Emprestimo nao encontrado")
    @ApiResponse(responseCode = "409", description = "Emprestimo ja foi devolvido")
    public EmprestimoResponseDTO devolver(
            @Parameter(description = "ID do emprestimo", example = "1") @PathVariable Long id,
            @RequestBody(required = false) DevolucaoDTO dto) {
        return emprestimoService.devolver(id, dto);
    }
}
