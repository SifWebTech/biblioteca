// Pacote model: classes que representam os dados do sistema e viram tabelas no banco.
package br.com.biblioteca.model;

// jakarta.persistence = anotações da JPA (vem da dependência spring-boot-starter-data-jpa)
import jakarta.persistence.*;

/**
 * Entidade Usuario: representa um estudante ou professor cadastrado na biblioteca.
 *
 * O que faz: o Hibernate lê esta classe e cria sozinho a tabela "usuarios" no H2
 * (por causa do spring.jpa.hibernate.ddl-auto=update do application.properties).
 *
 * Pra onde vai / ligação:
 *  - Usa o enum TipoUsuario no campo "tipo".
 *  - Será usada pelo UsuarioRepository (salvar/buscar no banco),
 *    pelo UsuarioService (regras) e pelo UsuarioController (rotas HTTP).
 *  - Depois o Emprestimo vai apontar para um Usuario (quem pegou o livro).
 */
@Entity                      // Marca a classe como entidade JPA: vira uma tabela
@Table(name = "usuarios")    // Nome da tabela no banco
public class Usuario {

    @Id                                                   // Chave primária (PK)
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // O banco gera o id sozinho (1, 2, 3...)
    private Long id;

    @Column(nullable = false, length = 120)   // Obrigatório (NOT NULL), até 120 caracteres
    private String nome;

    @Column(nullable = false, unique = true, length = 150)   // Obrigatório e único: não pode repetir e-mail
    private String email;

    @Enumerated(EnumType.STRING)              // Grava o nome do enum ("ESTUDANTE"), não o número (0, 1)
    @Column(nullable = false, length = 20)
    private TipoUsuario tipo;

    // Construtor vazio: obrigatório para a JPA conseguir criar o objeto ao ler do banco
    public Usuario() {
    }

    // Getters e setters: a JPA e o Jackson (JSON) usam para ler e preencher os campos.
    // O id não tem setter porque quem gera é o banco.

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public TipoUsuario getTipo() {
        return tipo;
    }

    public void setTipo(TipoUsuario tipo) {
        this.tipo = tipo;
    }
}
