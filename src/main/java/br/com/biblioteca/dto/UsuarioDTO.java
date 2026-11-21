// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import br.com.biblioteca.model.TipoUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de ENTRADA do usuário: o JSON enviado no POST /usuarios.
 *
 * As anotações de validação são verificadas pelo @Valid do UsuarioController.
 * Se alguma falhar, a API responde 400 Bad Request antes de chegar no service.
 *
 * Ligação: UsuarioController (recebe) → UsuarioService.criar() (converte em entidade Usuario).
 *
 * Exemplo:
 * { "nome": "Ana Silva", "email": "ana@bibliotech.com", "tipo": "ESTUDANTE" }
 */
@Schema(description = "Dados para cadastrar um usuario")
public record UsuarioDTO(

        @Schema(description = "Nome completo", example = "Ana Silva", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Nome obrigatorio")   // Não pode ser nulo, vazio ou só espaços
        @Size(max = 120)                          // Mesmo limite da coluna nome
        String nome,

        @Schema(description = "E-mail unico (nao diferencia maiusculas)", example = "ana@bibliotech.com", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Email obrigatorio")
        @Email(message = "Email invalido")        // Precisa ter formato de e-mail (algo@algo)
        @Size(max = 150)                          // Mesmo limite da coluna email
        String email,

        @Schema(description = "ESTUDANTE ou PROFESSOR: define assinatura (Factory) e multa (Strategy)", example = "ESTUDANTE", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Tipo obrigatorio")    // Enum: só aceita "ESTUDANTE" ou "PROFESSOR"
        TipoUsuario tipo                          // Será usado pela Factory (assinatura) e pela Strategy (multa)

) {
}
