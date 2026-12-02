// Pacote model: classes que viram tabelas no banco.
package br.com.biblioteca.model;

import jakarta.persistence.*;   // Anotações da JPA (@Entity, @ManyToOne, @OneToMany...)
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade Genero: gêneros e subgêneros literários.
 *
 * Padrão GoF COMPOSITE (variante uniforme, igual à Categoria do Feira Viva na Aula 11):
 * a MESMA classe faz os dois papéis.
 *  - Gênero composto: tem subgêneros dentro (ex.: "Ficção" contém "Fantasia" e "Ficção Científica").
 *  - Gênero folha: não tem filhos (ex.: "Fantasia"). O método ehFolha() diferencia os dois.
 *
 * Como fica no banco: uma tabela só ("generos") com a coluna genero_pai_id apontando
 * para a própria tabela (auto-relacionamento). Gêneros raiz têm genero_pai_id = NULL.
 *
 * Ligação / pra onde vai:
 *  - O Livro vai apontar para um Genero (normalmente uma folha).
 *  - GeneroRepository, GeneroService e GeneroController virão depois; o service vai
 *    montar a árvore recursiva exposta em GET /generos/arvore.
 */
@Entity                     // Vira tabela no banco
@Table(name = "generos")    // Nome da tabela
public class Genero {

    @Id                                                   // Chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // Id gerado pelo banco
    private Long id;

    @Column(nullable = false, length = 100)   // Nome obrigatório, até 100 caracteres
    private String nome;

    @Column(length = 255)                     // Descrição opcional
    private String descricao;

    // Lado "filho → pai": muitos gêneros podem ter o mesmo pai.
    // LAZY = só busca o pai no banco quando alguém realmente pedir (economiza consultas).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genero_pai_id")       // Coluna FK que aponta para generos.id
    private Genero generoPai;

    // Lado "pai → filhos": um gênero pode ter vários subgêneros.
    // mappedBy = "generoPai": quem manda na FK é o campo generoPai (não cria coluna nova).
    @OneToMany(mappedBy = "generoPai")
    private List<Genero> subgeneros = new ArrayList<>();   // Começa vazia para evitar NullPointerException

    // Construtor vazio exigido pela JPA
    public Genero() {
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Genero getGeneroPai() {
        return generoPai;
    }

    public void setGeneroPai(Genero generoPai) {
        this.generoPai = generoPai;
    }

    public List<Genero> getSubgeneros() {
        return subgeneros;
    }

    /**
     * Operação do Composite: pendura um subgênero dentro deste gênero.
     * Liga os DOIS lados da relação (filho conhece o pai e o pai guarda o filho),
     * para a árvore em memória ficar coerente com o banco.
     */
    public void adicionarSubgenero(Genero filho) {
        // Proteção: não aceita nulo nem o próprio gênero como filho dele mesmo (evita ciclo)
        if (filho == null || filho == this) {
            throw new IllegalArgumentException(
                "Subgenero invalido"
            );
        }

        filho.setGeneroPai(this);   // filho → pai (é isso que grava o genero_pai_id)
        subgeneros.add(filho);      // pai → filho (lista em memória)
    }

    // Composite uniforme: se não tem subgêneros, é folha; senão, é composto
    public boolean ehFolha() {
        return subgeneros.isEmpty();
    }
}
