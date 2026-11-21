// Pacote service: camada das regras de negócio.
package br.com.biblioteca.service;

import br.com.biblioteca.exception.RegraDeNegocioException;
import br.com.biblioteca.exception.ResourceNotFoundException;
import br.com.biblioteca.dto.UsuarioDTO;
import br.com.biblioteca.dto.UsuarioResponseDTO;
import br.com.biblioteca.model.Usuario;
import br.com.biblioteca.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Service de usuários: regras de cadastro e consulta de estudantes e professores.
 *
 * Fluxo: UsuarioController → UsuarioService → UsuarioRepository → tabela usuarios (H2).
 *
 * Regras:
 *  - E-mail é guardado sem espaços e em minúsculas (Ana@X.com e ana@x.com são o mesmo).
 *  - E-mail duplicado → 409 Conflict.
 *  - Usuário inexistente na busca por id → 404 Not Found.
 *
 * Ligação futura: o EmprestimoService vai usar o usuário (e o tipo dele) para a
 * Factory de assinatura e a Strategy de multa.
 */
@Service   // Bean do Spring: injetado no UsuarioController
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    // Injeção de dependência pelo construtor
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /** Cadastra um usuário. Usado pelo POST /usuarios. */
    @Transactional
    public UsuarioResponseDTO criar(UsuarioDTO dto) {

        // Normaliza o e-mail: tira espaços das pontas e deixa minúsculo.
        // Locale.ROOT evita surpresas de idioma na conversão de letras.
        String email = dto.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // Regra de negócio: e-mail único → 409 Conflict se já existir
        // (a coluna também é unique no banco, mas checar antes dá uma resposta clara)
        if (usuarioRepository.existsByEmail(email)) {
            throw new RegraDeNegocioException("Email ja cadastrado");
        }

        // DTO → entidade
        Usuario usuario = new Usuario();

        usuario.setNome(dto.nome().trim());
        usuario.setEmail(email);
        usuario.setTipo(dto.tipo());

        Usuario salvo = usuarioRepository.save(usuario);   // INSERT; o banco gera o id

        return paraResponse(salvo);   // entidade → DTO de saída
    }

    /** Lista todos os usuários. Usado pelo GET /usuarios. */
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listar() {

        return usuarioRepository.findAll()
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    /** Busca um usuário pelo id. Usado pelo GET /usuarios/{id}. */
    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() ->                       // Optional vazio → 404
                        new ResourceNotFoundException("Usuario nao encontrado")
                );

        return paraResponse(usuario);
    }

    // Converte a entidade em DTO de resposta
    private UsuarioResponseDTO paraResponse(Usuario usuario) {

        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipo()
        );
    }
}
