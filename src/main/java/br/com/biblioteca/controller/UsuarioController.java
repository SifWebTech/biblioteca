// Pacote controller: a "porta de entrada" HTTP da API.
package br.com.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import br.com.biblioteca.dto.UsuarioDTO;
import br.com.biblioteca.dto.UsuarioResponseDTO;
import br.com.biblioteca.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller de usuários (estudantes e professores).
 *
 * Só recebe a requisição, valida o formato e repassa ao UsuarioService.
 *
 * Rotas:
 *  POST /usuarios       → cadastrar (201; 400 se dados inválidos; 409 se e-mail repetido)
 *  GET  /usuarios       → listar (200)
 *  GET  /usuarios/{id}  → buscar por id (200; 404 se não existir)
 */
@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuarios")          // grupo no Swagger UI (Aula 12)
public class UsuarioController {

    private final UsuarioService usuarioService;

    // Injeção de dependência: o Spring entrega o UsuarioService pronto
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping                          // POST http://localhost:8081/usuarios
    @ResponseStatus(HttpStatus.CREATED)   // Sucesso = 201 Created
    @Operation(summary = "Cadastrar usuario",
               description = "Cadastra estudante ou professor. O tipo define a assinatura (Factory) e a multa (Strategy).")
    @ApiResponse(responseCode = "201", description = "Usuario criado")
    @ApiResponse(responseCode = "400", description = "Dados invalidos ou tipo inexistente")
    @ApiResponse(responseCode = "409", description = "E-mail ja cadastrado")
    public UsuarioResponseDTO criar(
            @Valid @RequestBody UsuarioDTO dto) {   // JSON → UsuarioDTO, validado pelo @Valid

        return usuarioService.criar(dto);
    }

    @GetMapping                           // GET http://localhost:8081/usuarios
    @Operation(summary = "Listar usuarios",
               description = "Lista todos os usuarios cadastrados.")
    @ApiResponse(responseCode = "200", description = "Lista retornada")
    public List<UsuarioResponseDTO> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")                  // GET http://localhost:8081/usuarios/1
    @Operation(summary = "Buscar usuario por id",
               description = "Retorna um usuario.")
    @ApiResponse(responseCode = "200", description = "Usuario encontrado")
    @ApiResponse(responseCode = "404", description = "Usuario nao encontrado")
    public UsuarioResponseDTO buscarPorId(
            @Parameter(description = "ID do usuario", example = "1") @PathVariable Long id) {      // @PathVariable: pega o {id} da própria URL

        return usuarioService.buscarPorId(id);
    }
}
