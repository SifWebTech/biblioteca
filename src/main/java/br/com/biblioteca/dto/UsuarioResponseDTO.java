// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import br.com.biblioteca.model.TipoUsuario;

/**
 * DTO de SAÍDA do usuário: o JSON devolvido no cadastro e nas consultas.
 *
 * Define exatamente o que o Insomnia (ou o front-end) recebe. Se um dia a entidade
 * Usuario ganhar um campo sensível (ex.: senha), ele não vaza, porque não está aqui.
 *
 * Ligação: montado pelo UsuarioService.paraResponse().
 */
@Schema(description = "Usuario cadastrado")
public record UsuarioResponseDTO(
        Long id,            // id gerado pelo H2
        String nome,
        String email,
        TipoUsuario tipo    // ESTUDANTE ou PROFESSOR
) {
}
