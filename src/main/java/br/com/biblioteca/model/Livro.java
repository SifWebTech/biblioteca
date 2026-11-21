// Pacote model: classes que viram tabelas no banco.
package br.com.biblioteca.model;

import jakarta.persistence.*;   // Anotações da JPA

/**
 * Entidade Livro: o catálogo da biblioteca.
 *
 * O que faz: guarda os dados de cada título (título, autor, ISBN, ano) e quantos
 * exemplares a biblioteca tem. O Hibernate cria a tabela "livros" a partir desta classe.
 *
 * Ligação / pra onde vai:
 *  - Cada livro pertence a UM Genero (FK genero_id). Um gênero pode ter vários livros.
 *  - O Emprestimo (próxima etapa) vai apontar para o Livro emprestado.
 *  - LivroRepository / LivroService / LivroController virão depois. É no Service que
 *    ficam as regras de estoque (não deixar ficar negativo, baixar ao emprestar,
 *    devolver ao receber o livro de volta).
 */
@Entity                    // Vira tabela no banco
@Table(name = "livros")    // Nome da tabela
public class Livro {

    @Id                                                   // Chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // Id gerado pelo banco
    private Long id;

    @Column(nullable = false, length = 150)   // Título obrigatório
    private String titulo;

    @Column(nullable = false, length = 120)   // Autor obrigatório
    private String autor;

    @Column(nullable = false, unique = true, length = 20)   // ISBN obrigatório e único: não cadastra o mesmo livro duas vezes
    private String isbn;

    private Integer anoPublicacao;            // Opcional (sem @Column = coluna padrão, aceita nulo)

    @Column(nullable = false)
    private Integer quantidadeTotal = 0;      // Quantos exemplares a biblioteca POSSUI

    @Column(nullable = false)
    private Integer quantidadeDisponivel = 0; // Quantos estão na prateleira, livres para emprestar
                                              // Ex.: possui 10, emprestou 3 → total 10, disponível 7

    // Muitos livros → um gênero. LAZY: só carrega o gênero quando for usado.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genero_id", nullable = false)   // FK obrigatória: todo livro precisa de gênero
    private Genero genero;

    // Construtor vazio exigido pela JPA
    public Livro() {
    }

    // Getters e setters (usados pela JPA, pelo Jackson e pelos services). Sem setId: o banco gera.

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public Integer getAnoPublicacao() {
        return anoPublicacao;
    }

    public void setAnoPublicacao(Integer anoPublicacao) {
        this.anoPublicacao = anoPublicacao;
    }

    public Integer getQuantidadeTotal() {
        return quantidadeTotal;
    }

    public void setQuantidadeTotal(Integer quantidadeTotal) {
        this.quantidadeTotal = quantidadeTotal;
    }

    public Integer getQuantidadeDisponivel() {
        return quantidadeDisponivel;
    }

    public void setQuantidadeDisponivel(Integer quantidadeDisponivel) {
        this.quantidadeDisponivel = quantidadeDisponivel;
    }

    public Genero getGenero() {
        return genero;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }
}
