// Pacote service: camada das regras de negócio.
package br.com.biblioteca.service;

import br.com.biblioteca.exception.RegraDeNegocioException;
import br.com.biblioteca.exception.RequisicaoInvalidaException;
import br.com.biblioteca.exception.ResourceNotFoundException;
import br.com.biblioteca.config.ConfiguracoesBiblioteca;
import br.com.biblioteca.dto.DevolucaoDTO;
import br.com.biblioteca.dto.EmprestimoDTO;
import br.com.biblioteca.dto.EmprestimoResponseDTO;
import br.com.biblioteca.factory.AssinaturaFactory;
import br.com.biblioteca.model.Emprestimo;
import br.com.biblioteca.model.Livro;
import br.com.biblioteca.model.StatusEmprestimo;
import br.com.biblioteca.model.Usuario;
import br.com.biblioteca.model.assinatura.Assinatura;
import br.com.biblioteca.repository.EmprestimoRepository;
import br.com.biblioteca.repository.LivroRepository;
import br.com.biblioteca.repository.UsuarioRepository;
import br.com.biblioteca.strategy.CalculadoraMulta;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service de empréstimos e devoluções: regras do fluxo principal da biblioteca.
 *
 * Usa TRÊS repositories: EmprestimoRepository, UsuarioRepository e LivroRepository.
 *
 * Regras implementadas nesta etapa (1.8):
 *  - Usuário e livro precisam existir → senão 404 Not Found.
 *  - Regra R1 (estoque): só empresta se quantidadeDisponivel > 0 → senão 409 Conflict;
 *    ao emprestar, baixa 1; ao devolver, soma 1 de volta.
 *  - Limite de empréstimos ativos por usuário → 409 Conflict ao atingir o teto.
 *  - Não permite devolver duas vezes (409) nem com data anterior ao empréstimo (400).
 *
 * Padrões GoF (Aulas 10 e 11):
 *  - Etapa 1.9 (Singleton): prazo, limite e multa diária deixaram de ser constantes
 *    locais e agora vêm do bean único ConfiguracoesBiblioteca (pacote config/).
 *  - Etapa 1.10 (Factory): prazo e limite passaram a depender da ASSINATURA do usuário,
 *    criada pela AssinaturaFactory (estudante: 14 dias / 3 livros; professor: 28 / 5).
 *  - Etapa 1.11 (Strategy): a multa da devolução é calculada pela CalculadoraMulta,
 *    que escolhe a estratégia pelo tipo do usuário (estudante R$ 2,00/dia; professor R$ 1,00/dia).
 */
@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LivroRepository livroRepository;

    // Singleton de configuração (Aula 10): substitui as antigas constantes
    // PRAZO_PADRAO_DIAS, LIMITE_EMPRESTIMOS_ATIVOS e MULTA_DIARIA_PADRAO
    private final ConfiguracoesBiblioteca configuracoes;

    // Factory (Aula 10): cria a assinatura certa (estudante/professor) com prazo e limite próprios
    private final AssinaturaFactory assinaturaFactory;

    // Strategy (Aula 11): contexto que escolhe a estratégia de multa pelo tipo do usuário
    private final CalculadoraMulta calculadoraMulta;

    // Injeção de dependência pelo construtor (repositories + Singleton + Factory + Strategy)
    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            UsuarioRepository usuarioRepository,
            LivroRepository livroRepository,
            ConfiguracoesBiblioteca configuracoes,
            AssinaturaFactory assinaturaFactory,
            CalculadoraMulta calculadoraMulta) {

        this.emprestimoRepository = emprestimoRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
        this.configuracoes = configuracoes;
        this.assinaturaFactory = assinaturaFactory;
        this.calculadoraMulta = calculadoraMulta;
    }

    /**
     * Diagnóstico didático do Singleton (Aula 10, Passo 2): devolve o "endereço"
     * do objeto de configuração que ESTE service recebeu. O DebugController compara
     * com o que ele próprio recebeu para provar que é a mesma instância.
     */
    public long identityHashCodeConfiguracoes() {
        return System.identityHashCode(configuracoes);
    }

    /** Registra um novo empréstimo e baixa o estoque do livro. Usado pelo POST /emprestimos. */
    @Transactional
    public EmprestimoResponseDTO criar(EmprestimoDTO dto) {

        // 1. Verifica se o usuário existe
        Usuario usuario = usuarioRepository.findById(dto.usuarioId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));

        // 2. Verifica se o livro existe
        Livro livro = livroRepository.findById(dto.livroId())
                .orElseThrow(() -> new ResourceNotFoundException("Livro nao encontrado"));

        // 3. Regra R1 de estoque: precisa haver exemplar livre na prateleira
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new RegraDeNegocioException("Livro sem exemplares disponiveis");
        }

        // 4. A Factory cria a assinatura do usuário conforme o tipo dele (ESTUDANTE/PROFESSOR)
        Assinatura assinatura = assinaturaFactory.criar(usuario.getTipo());

        // 5. Regra de limite: usuário não pode ultrapassar o máximo de empréstimos ativos DA ASSINATURA
        long ativos = emprestimoRepository.countByUsuarioIdAndStatus(
                usuario.getId(), StatusEmprestimo.ATIVO);
        if (ativos >= assinatura.getLimiteEmprestimosAtivos()) {   // 3 (estudante) ou 5 (professor)
            throw new RegraDeNegocioException("Usuario atingiu o limite de emprestimos ativos da assinatura");
        }

        // 6. Baixa 1 exemplar do estoque disponível
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);
        livroRepository.save(livro);

        // 7. Define a data de retirada e calcula a data prevista de devolução
        LocalDate dataEmprestimo = dto.dataEmprestimo() != null
                ? dto.dataEmprestimo()
                : LocalDate.now();
        LocalDate dataPrevista = dataEmprestimo.plusDays(assinatura.getPrazoDias());   // 14 (estudante) ou 28 (professor)

        // 8. Monta e grava o empréstimo
        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setUsuario(usuario);
        emprestimo.setLivro(livro);
        emprestimo.setDataEmprestimo(dataEmprestimo);
        emprestimo.setDataPrevista(dataPrevista);
        emprestimo.setStatus(StatusEmprestimo.ATIVO);
        emprestimo.setValorMulta(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));

        Emprestimo salvo = emprestimoRepository.save(emprestimo);
        return paraResponse(salvo);
    }

    /** Lista empréstimos (todos ou filtrados por usuarioId). Usado pelo GET /emprestimos. */
    @Transactional(readOnly = true)
    public List<EmprestimoResponseDTO> listar(Long usuarioId) {

        List<Emprestimo> emprestimos;
        if (usuarioId != null) {
            if (!usuarioRepository.existsById(usuarioId)) {
                throw new ResourceNotFoundException("Usuario nao encontrado");
            }
            emprestimos = emprestimoRepository.findByUsuarioId(usuarioId);
        } else {
            emprestimos = emprestimoRepository.findAll();
        }

        return emprestimos.stream()
                .map(this::paraResponse)
                .toList();
    }

    /** Busca um empréstimo específico pelo id. Usado pelo GET /emprestimos/{id}. */
    @Transactional(readOnly = true)
    public EmprestimoResponseDTO buscarPorId(Long id) {

        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emprestimo nao encontrado"));

        return paraResponse(emprestimo);
    }

    /** Registra a devolução, calcula multa por atraso e repõe o estoque. Usado pelo PATCH /emprestimos/{id}/devolucao. */
    @Transactional
    public EmprestimoResponseDTO devolver(Long id, DevolucaoDTO dto) {

        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Emprestimo nao encontrado"));

        // Não permite devolver um empréstimo que já foi encerrado
        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new RegraDeNegocioException("Emprestimo ja foi devolvido");
        }

        LocalDate dataDevolucao = (dto != null && dto.dataDevolucao() != null)
                ? dto.dataDevolucao()
                : LocalDate.now();

        // Data de devolução não pode ser anterior à data do empréstimo
        if (dataDevolucao.isBefore(emprestimo.getDataEmprestimo())) {
            throw new RequisicaoInvalidaException("Data de devolucao nao pode ser anterior a data do emprestimo");
        }

        // Calcula dias de atraso (0 se devolveu no prazo ou antes) e valor da multa
        long diasAtraso = Math.max(
                0, ChronoUnit.DAYS.between(emprestimo.getDataPrevista(), dataDevolucao));
        // Strategy em ação: a estratégia é escolhida pelo tipo do usuário (sem if/switch aqui)
        String tipoUsuario = emprestimo.getUsuario().getTipo().name();   // "ESTUDANTE" ou "PROFESSOR"
        BigDecimal valorMulta = calculadoraMulta.calcular(tipoUsuario, diasAtraso);

        emprestimo.setDataDevolucao(dataDevolucao);
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.setValorMulta(valorMulta);

        // Repõe 1 exemplar no estoque disponível do livro
        Livro livro = emprestimo.getLivro();
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + 1);
        livroRepository.save(livro);

        Emprestimo salvo = emprestimoRepository.save(emprestimo);
        return paraResponse(salvo);
    }

    // Converte a entidade em DTO dentro da transação (acessa Usuario e Livro LAZY com segurança)
    private EmprestimoResponseDTO paraResponse(Emprestimo emprestimo) {

        LocalDate referencia = emprestimo.getDataDevolucao() != null
                ? emprestimo.getDataDevolucao()
                : LocalDate.now();

        long diasAtraso = Math.max(
                0, ChronoUnit.DAYS.between(emprestimo.getDataPrevista(), referencia));

        BigDecimal multa = emprestimo.getValorMulta() != null
                ? emprestimo.getValorMulta().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new EmprestimoResponseDTO(
                emprestimo.getId(),
                emprestimo.getUsuario().getId(),
                emprestimo.getUsuario().getNome(),
                emprestimo.getUsuario().getTipo(),
                emprestimo.getLivro().getId(),
                emprestimo.getLivro().getTitulo(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevista(),
                emprestimo.getDataDevolucao(),
                emprestimo.getStatus(),
                diasAtraso,
                multa
        );
    }
}
