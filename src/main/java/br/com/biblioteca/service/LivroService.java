// Pacote service: camada das regras de negócio.
package br.com.biblioteca.service;

import br.com.biblioteca.exception.RegraDeNegocioException;
import br.com.biblioteca.exception.ResourceNotFoundException;
import br.com.biblioteca.dto.LivroDTO;
import br.com.biblioteca.dto.LivroResponseDTO;
import br.com.biblioteca.model.Genero;
import br.com.biblioteca.model.Livro;
import br.com.biblioteca.repository.GeneroRepository;
import br.com.biblioteca.repository.LivroRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de livros: cadastro do catálogo e controle inicial do estoque.
 *
 * Usa DOIS repositories: LivroRepository (gravar/buscar livros) e
 * GeneroRepository (conferir se o gênero informado existe).
 *
 * Regras:
 *  - ISBN repetido → 409 Conflict.
 *  - Gênero inexistente → 404 Not Found.
 *  - Ao cadastrar, quantidadeDisponivel = quantidadeTotal (todos na prateleira).
 *
 * Ligação futura: o EmprestimoService vai baixar e devolver a quantidadeDisponivel.
 */
@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final GeneroRepository generoRepository;

    // Injeção de dependência dos dois repositories pelo construtor
    public LivroService(
            LivroRepository livroRepository,
            GeneroRepository generoRepository) {

        this.livroRepository = livroRepository;
        this.generoRepository = generoRepository;
    }

    /** Cadastra um livro. Usado pelo POST /livros. */
    @Transactional
    public LivroResponseDTO criar(LivroDTO dto) {

        String isbn = dto.isbn().trim();   // tira espaços das pontas

        // Regra 1: ISBN único → 409 Conflict
        if (livroRepository.existsByIsbn(isbn)) {
            throw new RegraDeNegocioException("ISBN ja cadastrado");
        }

        // Regra 2: o gênero precisa existir → senão 404 Not Found
        Genero genero = generoRepository
                .findById(dto.generoId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Genero nao encontrado")
                );

        // DTO → entidade
        Livro livro = new Livro();

        livro.setTitulo(dto.titulo().trim());
        livro.setAutor(dto.autor().trim());
        livro.setIsbn(isbn);
        livro.setAnoPublicacao(dto.anoPublicacao());

        livro.setQuantidadeTotal(dto.quantidadeTotal());

        // Regra 3: no cadastro, todos os exemplares começam disponíveis
        livro.setQuantidadeDisponivel(
                dto.quantidadeTotal()
        );

        livro.setGenero(genero);   // grava genero_id (FK)

        Livro salvo = livroRepository.save(livro);   // INSERT

        return paraResponse(salvo);
    }

    /** Lista o catálogo inteiro. Usado pelo GET /livros. */
    @Transactional(readOnly = true)
    public List<LivroResponseDTO> listar() {

        return livroRepository.findAll()
                .stream()
                .map(this::paraResponse)
                .toList();
    }

    /** Busca um livro pelo id. Usado pelo GET /livros/{id}. */
    @Transactional(readOnly = true)
    public LivroResponseDTO buscarPorId(Long id) {

        Livro livro = livroRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Livro nao encontrado")
                );

        return paraResponse(livro);
    }

    // Entidade → DTO. O getGenero() é LAZY: funciona porque estamos dentro do @Transactional
    private LivroResponseDTO paraResponse(Livro livro) {

        return new LivroResponseDTO(
                livro.getId(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getIsbn(),
                livro.getAnoPublicacao(),
                livro.getQuantidadeTotal(),
                livro.getQuantidadeDisponivel(),
                livro.getGenero().getId(),
                livro.getGenero().getNome()
        );
    }
}
