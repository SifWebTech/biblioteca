// Pacote model: classes que viram tabelas no banco.
package br.com.biblioteca.model;

import jakarta.persistence.*;     // Anotações da JPA
import java.math.BigDecimal;      // Tipo certo para dinheiro (sem erro de arredondamento do double)
import java.time.LocalDate;       // Data sem hora (dia/mês/ano)

/**
 * Entidade Emprestimo: registra que um Usuario retirou um Livro.
 *
 * O que faz: guarda quem pegou, qual livro, quando pegou, até quando deve devolver,
 * quando devolveu de fato, a situação (status) e o valor da multa.
 *
 * Ligação / pra onde vai:
 *  - Aponta para Usuario (FK usuario_id) e para Livro (FK livro_id).
 *    Um usuário pode ter vários empréstimos; um livro pode ser emprestado várias vezes.
 *  - Usa o enum StatusEmprestimo.
 *  - O EmprestimoService vai: baixar o estoque do Livro ao emprestar, calcular a
 *    dataPrevista (prazo do Singleton de configuração), e na devolução calcular a
 *    multa usando a Strategy de multa (por tipo de usuário).
 */
@Entity                         // Vira tabela no banco
@Table(name = "emprestimos")    // Nome da tabela
public class Emprestimo {

    @Id                                                   // Chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // Id gerado pelo banco
    private Long id;

    // Muitos empréstimos → um usuário. FK obrigatória.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Muitos empréstimos → um livro. FK obrigatória.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @Column(nullable = false)
    private LocalDate dataEmprestimo;   // Dia da retirada

    @Column(nullable = false)
    private LocalDate dataPrevista;     // Prazo final para devolver

    private LocalDate dataDevolucao;    // Dia em que devolveu (fica nulo enquanto não devolver)

    @Enumerated(EnumType.STRING)        // Grava "ATIVO", "DEVOLVIDO"... e não 0, 1, 2
    @Column(nullable = false, length = 20)
    private StatusEmprestimo status = StatusEmprestimo.ATIVO;   // Todo empréstimo nasce ATIVO

    // precision = 10 dígitos no total, scale = 2 casas decimais → até 99.999.999,99
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMulta = BigDecimal.ZERO;            // Começa sem multa

    // Construtor vazio exigido pela JPA
    public Emprestimo() {
    }

    // Getters e setters (sem setId: o banco gera o id)

    public Long getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Livro getLivro() {
        return livro;
    }

    public void setLivro(Livro livro) {
        this.livro = livro;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public void setDataEmprestimo(LocalDate dataEmprestimo) {
        this.dataEmprestimo = dataEmprestimo;
    }

    public LocalDate getDataPrevista() {
        return dataPrevista;
    }

    public void setDataPrevista(LocalDate dataPrevista) {
        this.dataPrevista = dataPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public void setStatus(StatusEmprestimo status) {
        this.status = status;
    }

    public BigDecimal getValorMulta() {
        return valorMulta;
    }

    public void setValorMulta(BigDecimal valorMulta) {
        this.valorMulta = valorMulta;
    }
}
