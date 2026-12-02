// Pacote service: camada das regras de negócio.
package br.com.biblioteca.service;

import br.com.biblioteca.exception.ResourceNotFoundException;
import br.com.biblioteca.dto.GeneroDTO;
import br.com.biblioteca.dto.GeneroResponseDTO;
import br.com.biblioteca.dto.GeneroArvoreDTO;
import br.com.biblioteca.model.Genero;
import br.com.biblioteca.repository.GeneroRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service de gêneros: regras de cadastro, listagem e montagem da árvore.
 *
 * Fluxo: GeneroController → GeneroService → GeneroRepository → banco H2.
 * O service recebe DTOs do controller, trabalha com a entidade Genero e devolve DTOs.
 * O controller nunca fala direto com o repository.
 */
@Service   // Registra a classe como bean do Spring (pode ser injetada no controller)
public class GeneroService {

    // final: definido uma vez no construtor e nunca mais trocado
    private final GeneroRepository generoRepository;

    // Injeção de dependência pelo construtor: o Spring entrega o GeneroRepository pronto
    public GeneroService(GeneroRepository generoRepository) {
        this.generoRepository = generoRepository;
    }

    /**
     * Cadastra um gênero. Se vier generoPaiId, pendura o novo gênero dentro do pai.
     * Usado pelo POST /generos.
     */
    @Transactional   // Tudo dentro do método vira uma transação: ou grava tudo, ou nada
    public GeneroResponseDTO criar(GeneroDTO dto) {

        // DTO → entidade
        Genero genero = new Genero();

        genero.setNome(dto.nome());
        genero.setDescricao(dto.descricao());

        if (dto.generoPaiId() != null) {

            // Regra: o pai informado precisa existir; senão responde 404 Not Found
            Genero pai = generoRepository
                    .findById(dto.generoPaiId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Genero pai nao encontrado")
                    );

            genero.setGeneroPai(pai);   // grava genero_pai_id no banco
        }

        Genero salvo = generoRepository.save(genero);   // INSERT; o banco devolve o id

        return paraResponse(salvo);   // entidade → DTO de resposta
    }

    /**
     * Lista todos os gêneros (raízes e subgêneros) numa lista simples.
     * Usado pelo GET /generos.
     */
    @Transactional(readOnly = true)   // Só leitura: o Hibernate otimiza e não grava nada
    public List<GeneroResponseDTO> listar() {

        return generoRepository.findAll()   // SELECT * FROM generos
                .stream()
                .map(this::paraResponse)    // cada entidade vira um GeneroResponseDTO
                .toList();
    }

    /**
     * Monta a árvore de gêneros (padrão Composite). Usado pelo GET /generos/arvore.
     *
     * Busca TODOS os gêneros com um único SELECT e monta a árvore em memória.
     * Assim evitamos o problema "N+1" (um SELECT para cada nó da árvore), como na Aula 11.
     */
    @Transactional(readOnly = true)
    public List<GeneroArvoreDTO> arvore() {

        List<Genero> todos = generoRepository.findAll();   // 1 select só

        return todos.stream()
                .filter(g -> g.getGeneroPai() == null)   // começa pelas raízes (sem pai)
                .map(g -> montarArvore(g, todos))        // e desce recursivamente
                .toList();
    }

    // Método RECURSIVO: monta o nó atual e chama a si mesmo para cada filho.
    // Para quando o gênero não tem filhos (folha).
    private GeneroArvoreDTO montarArvore(
            Genero genero,
            List<Genero> todos) {

        // Filhos = gêneros cujo pai é o gênero atual
        List<GeneroArvoreDTO> filhos = todos.stream()
                .filter(g ->
                        g.getGeneroPai() != null
                        && g.getGeneroPai().getId()
                                .equals(genero.getId()))
                .map(g -> montarArvore(g, todos))   // recursão: monta a subárvore do filho
                .toList();

        return new GeneroArvoreDTO(
                genero.getId(),
                genero.getNome(),
                genero.getDescricao(),
                filhos.isEmpty(),   // folha = sem filhos
                filhos
        );
    }

    // Converte entidade → DTO de resposta (só o id do pai, sem o objeto inteiro)
    private GeneroResponseDTO paraResponse(Genero genero) {

        Long paiId = genero.getGeneroPai() == null
                ? null
                : genero.getGeneroPai().getId();

        return new GeneroResponseDTO(
                genero.getId(),
                genero.getNome(),
                genero.getDescricao(),
                paiId
        );
    }
}
