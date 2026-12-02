# BiblioTech: Documentação do Trabalho

**Disciplina:** Desenvolvimento para Servidores II (FATEC), Prof. James Campos
**Avaliação:** AV2, Mini-Projeto (Opção B: BiblioTech) + Seminário GoF (Aula 16), peso 30% da média
**Entrega:** 30/11/2026
**Equipe:** Erickson, Felipe, Haru e Larissa
**Última atualização:** 20/11/2026

Este documento registra, passo a passo, tudo o que foi feito no projeto BiblioTech: uma API REST de biblioteca feita com Spring Boot. Ele serve para duas coisas: guardar o roteiro completo do trabalho e servir de base para a apresentação ao professor.

## 1. Divisão da apresentação

A divisão segue o formato da AV2 (Aula 16): **12 minutos de apresentação + 4 minutos de sabatina**, em 4 blocos. Para cada padrão GoF é preciso responder: qual problema resolve, como foi implementado (mostrar o código), qual seria a alternativa sem o padrão e onde está no código (pacote e classe).

| Aluno | Bloco da AV2 | Tempo | O que apresenta | Aulas de referência |
|---|---|---|---|---|
| Erickson | 1. Contexto | 2 min | Problema que o BiblioTech resolve, tecnologias, arquitetura MVC em camadas e modelagem das entidades (seções 2 a 4.11, exceto o Composite da 4.9) | Aulas 06 a 09 e 12 |
| Felipe | 2. Padrões: Singleton e Factory | 3,5 min | Singleton: configuração do sistema (prazos, limites). Factory: criação dos tipos de assinatura (estudante, professor) | Aula 10 |
| Haru | 2. Padrões: Composite e Strategy | 3,5 min | Composite: gêneros e subgêneros literários. Strategy: cálculo de multa por tipo de usuário | Aula 11 |
| Larissa | 3. Demonstração e 4. Fechamento | 3 min | Sistema rodando ao vivo com `./mvnw spring-boot:run`, rotas no Insomnia, fluxo de empréstimo de ponta a ponta, lições aprendidas | Aulas 08 e 09 (testes no Insomnia) |

> Na sabatina o professor pode perguntar a qualquer membro sobre qualquer padrão. Todos devem estudar o documento inteiro, não só o próprio bloco.

## 2. Sobre o projeto

O BiblioTech é uma API REST para gerenciar uma biblioteca: catálogo de livros, empréstimos e multas. A API recebe requisições HTTP (de um navegador, do Insomnia ou de um front-end), processa as regras de negócio e grava os dados num banco. As respostas são devolvidas em JSON.

É a **Opção B** do mini-projeto da AV2 (Aula 16, seção "As 10 aplicações sugeridas"). O professor sugere aplicar os 4 padrões GoF assim:

| Padrão GoF | Onde entra no BiblioTech | Aula |
|---|---|---|
| Singleton | Configuração do sistema (prazos, limites) | Aula 10 |
| Factory | Criação de tipos de assinatura (estudante, professor) | Aula 10 |
| Composite | Gêneros e subgêneros literários | Aula 11 |
| Strategy | Cálculo de multa por tipo de usuário | Aula 11 |

**Requisitos mínimos da AV2:** subir sem erros com `./mvnw spring-boot:run`; os 4 padrões identificáveis no código; ao menos um fluxo funcional de ponta a ponta; persistência com banco (H2) e camada MVC organizada.

### Aulas de referência

Cada etapa deste documento cita a aula do Prof. James em que o conteúdo foi ensinado (caso-base Feira Viva). As aulas ficam na pasta da disciplina, em `aula-XX.html` (Aula 08 em PDF).

| Aula | Tema | Onde usamos no BiblioTech |
|---|---|---|
| 06 | Início do Feira Viva: criação do projeto Spring Boot (tema deduzido, arquivo não está na pasta) | Etapa 1: projeto, pom.xml, application.properties, primeiro controller |
| 07 | Entidades com JPA: Produto e Categoria (arquivo não está na pasta) | Etapa 2: entidades do model (Usuario, Genero, Livro) |
| 08 | Controller, Service e Regras de Negócio: DTOs, validação, `@RestControllerAdvice` | Pacotes dto, exception, service e controller; e-mail único do Usuario |
| 09 | MVC aplicado ao Carrinho e Pedido: enum de status, repositórios, services | Enum TipoUsuario; Emprestimo com status; repository, service e controller |
| 10 | Padrões GoF: Singleton e Factory | Configuração da biblioteca e fábrica de assinaturas |
| 11 | Padrões GoF: Composite e Strategy | Árvore de gêneros e cálculo de multa |
| 12 | Documentação e Organização do Projeto MVC | Esta documentação, organização de pacotes, README |
| 16 | AV2: Seminário GoF + Mini-Projeto | Regras da entrega e da apresentação |

> As Aulas 06 e 07 não estão na pasta da disciplina. Os temas delas foram tirados das próprias aulas seguintes (a Aula 08 diz: "Na Aula 07 o Feira Viva ganhou memória: Produto e Categoria persistidos com JPA"; a Aula 16 diz que o Feira Viva foi construído nas Aulas 06 a 15).

## 3. Tecnologias usadas

| Tecnologia | Versão | Pra que serve |
|---|---|---|
| Java | 21 | Linguagem do projeto |
| Spring Boot | 4.1.2 | Framework que sobe o servidor e organiza a aplicação |
| Maven (mvnw) | Wrapper | Baixa as dependências e compila o projeto |
| Spring Web MVC | via starter | Cria os endpoints REST (rotas HTTP) |
| Spring Data JPA / Hibernate | via starter | Transforma classes Java em tabelas e faz o acesso ao banco |
| Bean Validation | via starter | Valida os dados que chegam (ex.: campo obrigatório) |
| H2 Database | runtime | Banco de dados em memória, ótimo para desenvolvimento |
| H2 Console | via starter | Tela web para olhar as tabelas do H2 (http://localhost:8081/h2-console) |
| springdoc-openapi | 3.0.1 | Gera a documentação OpenAPI e o Swagger UI a partir do código (http://localhost:8081/swagger-ui.html) |
| JUnit 5 + MockMvc | via starter de teste | Testes automatizados das rotas (11 testes) |
| Insomnia | 13 | Testes manuais das rotas (coleção `insomnia/BiblioTech-Insomnia.json`) |

## 4. Passo a passo

### 4.1 Criação do projeto (pom.xml)

**Aula de referência:** Aula 06 (criação do projeto Feira Viva com Spring Boot). As dependências de validação são explicadas na Aula 08 ("dependência starter-validation").

O projeto foi gerado pelo Spring Initializr com grupo `br.com`, artefato `biblioteca` e Java 21. O arquivo `pom.xml` é a "lista de compras" do Maven: diz qual versão do Spring usar e quais bibliotecas baixar.

**Onde fica:** `biblioteca/pom.xml`
**Ligação:** o Maven lê este arquivo para compilar o projeto. Cada dependência aqui libera um recurso usado nas próximas etapas.

```xml
<!-- Herda as configurações padrão do Spring Boot 4.1.2 (versões compatíveis de tudo) -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.1.2</version>
</parent>

<!-- Identificação do nosso projeto: br.com:biblioteca -->
<groupId>br.com</groupId>
<artifactId>biblioteca</artifactId>

<properties>
    <!-- Versão do Java usada para compilar -->
    <java.version>21</java.version>
</properties>

<dependencies>
    <!-- Tela web do H2 para consultar as tabelas pelo navegador -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-h2console</artifactId>
    </dependency>
    <!-- JPA + Hibernate: usado pelos pacotes model (@Entity) e repository -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <!-- Validações (@NotBlank, @NotNull...): usado nos DTOs -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <!-- Web MVC + Tomcat embutido + JSON: usado pelos controllers -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <!-- Driver do banco H2 (só precisa em tempo de execução) -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <scope>runtime</scope>
    </dependency>
    <!-- As três dependências "-test" servem só para os testes automatizados -->
</dependencies>
```

### 4.2 Configuração da aplicação (application.properties)

**Aula de referência:** Aulas 06 e 07 (H2 + JPA para persistir Produto e Categoria). A Aula 13 mostra depois por que trocar o `ddl-auto=update` pelo Flyway.

**Onde fica:** `src/main/resources/application.properties`
**O que faz:** define a porta do servidor, a conexão com o banco H2 e o comportamento do Hibernate.
**Ligação:** o Spring lê este arquivo sozinho quando a `BibliotecaApplication` inicia. Nenhuma classe precisa chamá-lo. As configurações de JPA afetam diretamente as futuras classes do pacote `model`.

```properties
# Nome da aplicação (aparece nos logs)
spring.application.name=bibliotech

# Porta HTTP da API. Todas as rotas ficam em http://localhost:8081/...
server.port=8081

# Banco em memória chamado "bibliotech": é criado ao iniciar e apagado ao parar.
# DB_CLOSE_DELAY=-1 mantém o banco vivo enquanto a aplicação estiver rodando.
spring.datasource.url=jdbc:h2:mem:bibliotech;DB_CLOSE_DELAY=-1
# Driver JDBC do H2 (vem da dependência com.h2database:h2 do pom.xml)
spring.datasource.driver-class-name=org.h2.Driver
# Usuário e senha padrão do H2
spring.datasource.username=sa
spring.datasource.password=

# update: o Hibernate cria/atualiza as tabelas a partir das classes @Entity
spring.jpa.hibernate.ddl-auto=update
# Mostra no console o SQL que o Hibernate executa
spring.jpa.show-sql=true
# Deixa esse SQL formatado, mais fácil de ler
spring.jpa.properties.hibernate.format_sql=true
```

> Como o banco é em memória, os dados somem toda vez que a aplicação é reiniciada. Isso é esperado nesta fase do trabalho.

### 4.3 Classe principal (BibliotecaApplication)

**Aula de referência:** Aula 06 (classe principal gerada pelo Spring Initializr). A Aula 16 exige que o sistema suba sem erros com `./mvnw spring-boot:run`.

**Onde fica:** `src/main/java/br/com/biblioteca/BibliotecaApplication.java`
**O que faz:** é o ponto de partida da API. Liga o servidor Tomcat na porta 8081, conecta no H2 e carrega todas as classes do projeto.
**Ligação:** a anotação `@SpringBootApplication` faz o Spring procurar classes dentro de `br.com.biblioteca` e de todos os subpacotes. É por isso que todos os pacotes precisam ficar dentro dele.

```java
// Pacote raiz do projeto. Todos os outros pacotes ficam DENTRO dele,
// e é por isso que o Spring consegue encontrá-los sozinho.
package br.com.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // = @Configuration + @EnableAutoConfiguration + @ComponentScan
public class BibliotecaApplication {

    // Método main: roda quando apertamos "Run" na IDE ou usamos ./mvnw spring-boot:run
    public static void main(String[] args) {
        // Inicia o Spring: lê o application.properties, cria os objetos (beans)
        // e deixa a API escutando requisições HTTP.
        SpringApplication.run(BibliotecaApplication.class, args);
    }
}
```

### 4.4 Etapa 1: primeiro endpoint (StatusController)

**Aula de referência:** Aula 06 (primeiro `@RestController`). O padrão Controller recebendo HTTP e devolvendo JSON é aprofundado na Aula 08.

**Onde fica:** `src/main/java/br/com/biblioteca/controller/StatusController.java`
**Pra que serve:** é um "teste de vida" da API. Se ele responde, sabemos que o projeto subiu, a porta está certa e as rotas funcionam.
**Pra onde vai:** a resposta volta em JSON para quem chamou (navegador, Postman, Insomnia).
**Ligação:** é encontrado automaticamente pela `BibliotecaApplication`. Ainda não usa service nem banco de dados.

```java
// Pacote controller: camada que recebe as requisições HTTP (a "porta de entrada" da API)
package br.com.biblioteca.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController            // Esta classe responde HTTP e devolve JSON (não uma página HTML)
@RequestMapping("/api")    // Prefixo comum: toda rota desta classe começa com /api
public class StatusController {

    // Responde a GET http://localhost:8081/api/status
    @GetMapping("/status")
    public Map<String, String> status() {
        // O Map vira JSON automaticamente (biblioteca Jackson, que vem com o starter web)
        return Map.of(
                "sistema", "BiblioTech", // nome do sistema
                "status", "ATIVO",       // indica que a API está no ar
                "etapa", "1"             // etapa do roteiro em que estamos
        );
    }
}
```

**Como testar:**

1. Rode a `BibliotecaApplication` na IDE (botão Run).
2. Espere aparecer no console a mensagem `Tomcat started on port 8081`.
3. Abra no navegador: `http://localhost:8081/api/status`

**Resposta esperada:**

```json
{
  "sistema": "BiblioTech",
  "status": "ATIVO",
  "etapa": "1"
}
```

### 4.5 Estrutura de pacotes (arquitetura em camadas)

**Aula de referência:** Aula 08 (camadas controller, service, dto e exception), Aulas 10 e 11 (pacotes factory e strategy dos padrões GoF) e Aula 12 (Documentação e Organização do Projeto MVC).

Dentro de `br.com.biblioteca` foram criados 9 pacotes. Cada pacote é uma camada com uma responsabilidade só. Isso deixa o código organizado e fácil de explicar.

```text
br.com.biblioteca
├── BibliotecaApplication.java   (classe principal)
├── config        configurações extras do Spring
├── controller    recebe as requisições HTTP   (já tem o StatusController)
├── dto           objetos que entram e saem da API
├── exception     erros personalizados e tratamento de erros
├── factory       padrão Factory: cria objetos
├── model         entidades que viram tabelas no banco
├── repository    acesso ao banco de dados
├── service       regras de negócio
└── strategy      padrão Strategy: regras que podem variar
```

| Pacote | Pra que serve | Liga com |
|---|---|---|
| config | Classes de configuração (ex.: CORS, beans extras, dados iniciais) | Spring, todas as camadas |
| controller | Recebe a requisição HTTP e devolve a resposta | dto (entrada/saída) e service |
| dto | Define o formato dos dados que entram e saem, com validações | controller e service |
| exception | Exceções próprias e o tratador global de erros | service (lança) e controller (responde) |
| factory | Centraliza a criação de objetos | service e model |
| model | Entidades `@Entity` que viram tabelas no H2 | repository e service |
| repository | Interfaces que salvam e buscam no banco (Spring Data JPA) | model e service |
| service | Regras de negócio da biblioteca | repository, strategy, factory e exception |
| strategy | Regras intercambiáveis (cada regra numa classe) | service |

**Caminho de uma requisição (como as camadas se ligam):**

```text
Cliente (navegador / Postman)
        │  requisição HTTP + JSON
        ▼
   controller  ──recebe e valida──►  dto
        │
        ▼
    service  ──usa──►  strategy / factory
        │      └──erro──►  exception  ──►  resposta de erro em JSON
        ▼
   repository
        │
        ▼
     model  ◄──►  banco H2 (tabelas)
        │
        ▼
 resposta JSON volta pelo mesmo caminho até o cliente
```

### 4.6 Teste automatizado (BibliotecaApplicationTests)

**Aula de referência:** Aula 06 (teste gerado com o projeto). A Aula 16 pede o fluxo principal testado de ponta a ponta.

**Onde fica:** `src/test/java/br/com/biblioteca/BibliotecaApplicationTests.java`
**O que faz:** sobe a aplicação inteira num teste e verifica se tudo carrega sem erro (configuração, banco, controllers).
**Resultado:** executado com sucesso: 1 teste, 0 falhas, 0 erros.

```java
@SpringBootTest   // Sobe o contexto completo do Spring, igual à aplicação real
class BibliotecaApplicationTests {

    @Test
    void contextLoads() {
        // Vazio de propósito: se o Spring subir sem erro, o teste passa
    }
}
```

### 4.7 Etapa 2: modelagem, enum TipoUsuario

**Aula de referência:** Aula 09, Passo 1 "Enum e entidades" (enum `PedidoStatus` com `@Enumerated(EnumType.STRING)`). O uso futuro do tipo na Factory vem da Aula 10 e na Strategy da Aula 11.

Com a Etapa 1 confirmada (o `GET /api/status` respondeu o JSON esperado, Maven com BUILD SUCCESS, H2 conectado e Tomcat na porta 8081), começamos a modelagem do sistema seguindo a arquitetura MVC. A ordem planejada é:

1. `Usuario.java`: cadastro de estudantes e professores.
2. `Genero.java`: gêneros e subgêneros literários (prepara o padrão Composite).
3. `Livro.java`: catálogo, autor, ISBN e quantidade disponível.
4. `Emprestimo.java`: empréstimos, prazos, devoluções e atrasos.
5. Repository, Service e Controller: persistência no H2, regras de negócio e rotas para testar no Insomnia.

**Onde fica:** `src/main/java/br/com/biblioteca/model/TipoUsuario.java`
**Como criar no IntelliJ:** botão direito no pacote `model` → New → Java Class → selecionar **Enum** → `TipoUsuario`.
**Pra que serve:** define os únicos tipos de usuário permitidos. Não dá para gravar um valor diferente de ESTUDANTE ou PROFESSOR.
**Ligação:** é usado pelo campo `tipo` do `Usuario`. Mais tarde a Factory vai usá-lo para criar a assinatura certa, e a Strategy para escolher o cálculo de multa.

```java
// Pacote model: classes que representam os dados do sistema
package br.com.biblioteca.model;

// Enum = lista fechada de valores permitidos
public enum TipoUsuario {
    ESTUDANTE,  // aluno da instituição
    PROFESSOR   // professor da instituição
}
```

### 4.8 Etapa 2: entidade Usuario

**Aula de referência:** Aula 07 (primeiras entidades JPA: Produto e Categoria) e Aula 08 (entidade Cliente com a regra de e-mail único, que aqui virou `unique = true`).

**Onde fica:** `src/main/java/br/com/biblioteca/model/Usuario.java`
**Como criar no IntelliJ:** botão direito no pacote `model` → New → Java Class → `Usuario`.
**O que faz:** representa um estudante ou professor. Por ser uma `@Entity`, o Hibernate cria sozinho a tabela `usuarios` no H2 (graças ao `ddl-auto=update` do application.properties).
**Pra onde vai / ligação:** usa o enum `TipoUsuario`. Nas próximas etapas será usada pelo `UsuarioRepository` (banco), `UsuarioService` (regras) e `UsuarioController` (rotas HTTP). O `Emprestimo` também vai apontar para um `Usuario`.

```java
// Pacote model: classes que viram tabelas no banco
package br.com.biblioteca.model;

// Anotações da JPA (vêm da dependência spring-boot-starter-data-jpa)
import jakarta.persistence.*;

@Entity                      // Marca a classe como entidade JPA: vira uma tabela
@Table(name = "usuarios")    // Nome da tabela no banco
public class Usuario {

    @Id                                                   // Chave primária (PK)
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // O banco gera o id sozinho (1, 2, 3...)
    private Long id;

    @Column(nullable = false, length = 120)   // Obrigatório (NOT NULL), até 120 caracteres
    private String nome;

    @Column(nullable = false, unique = true, length = 150)   // Obrigatório e único: não repete e-mail
    private String email;

    @Enumerated(EnumType.STRING)              // Grava o nome do enum ("ESTUDANTE"), não o número (0, 1)
    @Column(nullable = false, length = 20)
    private TipoUsuario tipo;

    // Construtor vazio: obrigatório para a JPA criar o objeto ao ler do banco
    public Usuario() {
    }

    // Getters e setters: a JPA e o Jackson (JSON) usam para ler e preencher os campos.
    // O id não tem setter porque quem gera é o banco.
    public Long getId() { return id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public TipoUsuario getTipo() { return tipo; }
    public void setTipo(TipoUsuario tipo) { this.tipo = tipo; }
}
```

**Resultado no IntelliJ:**

```text
br.com.biblioteca
└── model
    ├── Usuario.java
    └── TipoUsuario.java
```

**Tabela criada automaticamente pelo Hibernate** (aparece no console ao rodar a aplicação, por causa do `show-sql=true`):

```sql
-- Gerado a partir da classe Usuario
create table usuarios (
    id bigint generated by default as identity,   -- @Id + @GeneratedValue
    email varchar(150) not null,                  -- @Column(nullable=false, length=150)
    nome varchar(120) not null,                   -- @Column(nullable=false, length=120)
    tipo enum ('ESTUDANTE','PROFESSOR') not null, -- @Enumerated(EnumType.STRING)
    primary key (id)
)
-- unique = true no email vira esta restrição:
alter table if exists usuarios add constraint UK... unique (email)
```

> Ainda não existe rota para cadastrar usuários. Ela chega quando criarmos UsuarioRepository, UsuarioService e UsuarioController.

### 4.9 Etapa 2: entidade Genero (preparando o Composite)

**Aula de referência:** Aula 11, Passo 1 "Composite: a árvore de categorias". No Feira Viva a `Categoria` ganhou `categoriaPai` + `subcategorias` + `ehFolha()`; aqui fizemos o mesmo com `Genero`, `generoPai` e `subgeneros`. O relacionamento `@ManyToOne` / `@OneToMany` também aparece na Aula 08 (Cliente 1:N Endereco).
**Quem apresenta:** Haru, no bloco do padrão Composite.

**Onde fica:** `src/main/java/br/com/biblioteca/model/Genero.java`
**Como criar no IntelliJ:** botão direito no pacote `model` → New → Java Class → `Genero`.
**O que faz:** guarda gêneros e subgêneros literários numa estrutura de árvore. Um gênero pode ter um gênero pai e vários subgêneros.
**Pra que serve (padrão Composite):** tratar o "todo" (gênero com filhos) e a "parte" (gênero folha) do mesmo jeito. É a **variante uniforme** ensinada na Aula 11: a mesma classe faz os dois papéis, e o método `ehFolha()` diferencia.
**Ligação:** o `Livro` vai apontar para um `Genero`. Depois virão `GeneroRepository`, `GeneroService` e `GeneroController`, e o service vai montar a árvore recursiva na rota `GET /generos/arvore`.

```text
Exemplo de árvore:
Ficção                      ← composto (tem filhos)
├── Fantasia                ← folha
└── Ficção Científica       ← folha
Não Ficção                  ← composto
└── Biografia               ← folha
```

```java
// Pacote model: classes que viram tabelas no banco
package br.com.biblioteca.model;

import jakarta.persistence.*;   // Anotações da JPA
import java.util.ArrayList;
import java.util.List;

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
    // LAZY = só busca o pai no banco quando alguém pedir (economiza consultas)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genero_pai_id")       // Coluna FK que aponta para generos.id
    private Genero generoPai;

    // Lado "pai → filhos": um gênero pode ter vários subgêneros.
    // mappedBy = "generoPai": a FK é controlada pelo campo generoPai (não cria coluna nova)
    @OneToMany(mappedBy = "generoPai")
    private List<Genero> subgeneros = new ArrayList<>();   // Começa vazia: evita NullPointerException

    public Genero() { }   // Construtor vazio exigido pela JPA

    // Getters e setters de id, nome, descricao, generoPai e subgeneros (omitidos aqui)

    // Operação do Composite: pendura um subgênero dentro deste gênero.
    // Liga os DOIS lados da relação para a árvore em memória ficar igual ao banco.
    public void adicionarSubgenero(Genero filho) {
        // Não aceita nulo nem o próprio gênero como filho dele mesmo (evita ciclo)
        if (filho == null || filho == this) {
            throw new IllegalArgumentException("Subgenero invalido");
        }
        filho.setGeneroPai(this);   // filho → pai (é isso que grava o genero_pai_id)
        subgeneros.add(filho);      // pai → filho (lista em memória)
    }

    // Composite uniforme: sem subgêneros = folha; com subgêneros = composto
    public boolean ehFolha() {
        return subgeneros.isEmpty();
    }
}
```

**Tabela criada pelo Hibernate** (auto-relacionamento: a FK aponta para a própria tabela):

```sql
create table generos (
    id bigint generated by default as identity,
    descricao varchar(255),
    nome varchar(100) not null,
    genero_pai_id bigint,          -- NULL nos gêneros raiz
    primary key (id)
)
alter table if exists generos
   add constraint FK... foreign key (genero_pai_id) references generos
```

**Como verificar:** com o servidor ainda aberto, abra outro terminal no IntelliJ e rode:

```text
.\mvnw.cmd clean test
```

Resultado obtido: `BUILD SUCCESS`, 1 teste, 0 falhas.

**Para a sabatina (Composite):**

- **Problema que resolve:** gêneros têm níveis (gênero → subgênero → ...) e queremos percorrer tudo com o mesmo código, sem saber a profundidade.
- **Alternativa sem o padrão:** classes separadas (`Genero`, `Subgenero`, `SubSubgenero`) ou um `if` para cada nível. Fica rígido: um nível novo exige classe e código novos.
- **Onde está:** pacote `model`, classe `Genero` (`generoPai`, `subgeneros`, `adicionarSubgenero`, `ehFolha`). A navegação recursiva será demonstrada em `GET /generos/arvore`.

> O teste só confirma que compila e que a tabela é criada. A gravação de gêneros no H2 será comprovada quando criarmos o GeneroRepository e o GeneroService.

### 4.10 Etapa 2: entidade Livro (catálogo)

**Aula de referência:** Aula 07 (entidade `Produto` ligada à `Categoria` com JPA, no Feira Viva) e Aula 09 (regra R1 de estoque: verificar e baixar estoque no Service). Aqui o `Livro` faz o papel do `Produto`, e o `Genero` o da `Categoria`.
**Quem apresenta:** Erickson, no bloco de Contexto e modelagem.

**Onde fica:** `src/main/java/br/com/biblioteca/model/Livro.java`
**Como criar no IntelliJ:** botão direito no pacote `model` → New → Java Class → `Livro`.
**O que faz:** representa cada título do catálogo: título, autor, ISBN, ano de publicação, quantidade de exemplares e gênero.
**Ligação:** cada livro pertence a **um** `Genero` (FK `genero_id`), e um gênero pode ter vários livros. O `Emprestimo` (próxima etapa) vai apontar para o livro emprestado. As regras de estoque ficarão no `LivroService` / `EmprestimoService`.

| Elemento | Função |
|---|---|
| `@Entity` | Identifica a classe como entidade JPA |
| `@Table(name = "livros")` | Define o nome da tabela |
| `@Id` | Identifica a chave primária |
| `@GeneratedValue` | Gera o ID automaticamente |
| `@Column(unique = true)` | Impede ISBN duplicado no banco |
| `@ManyToOne` | Relaciona vários livros a um gênero |
| `@JoinColumn` | Cria a chave estrangeira `genero_id` |

**Quantidade total x disponível:**

- `quantidadeTotal`: exemplares que pertencem à biblioteca.
- `quantidadeDisponivel`: exemplares livres para empréstimo.
- Exemplo: a biblioteca tem 10 exemplares e emprestou 3. Total = 10, disponível = 7.

```java
// Pacote model: classes que viram tabelas no banco
package br.com.biblioteca.model;

import jakarta.persistence.*;   // Anotações da JPA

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

    @Column(nullable = false, unique = true, length = 20)   // ISBN obrigatório e único
    private String isbn;

    private Integer anoPublicacao;            // Opcional: sem @Column, a coluna aceita nulo

    @Column(nullable = false)
    private Integer quantidadeTotal = 0;      // Quantos exemplares a biblioteca POSSUI

    @Column(nullable = false)
    private Integer quantidadeDisponivel = 0; // Quantos estão livres para emprestar

    // Muitos livros → um gênero. LAZY: só carrega o gênero quando for usado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genero_id", nullable = false)   // FK obrigatória: todo livro tem gênero
    private Genero genero;

    public Livro() { }   // Construtor vazio exigido pela JPA

    // Getters e setters de todos os campos (sem setId: o banco gera o id)
}
```

**Tabela criada pelo Hibernate:**

```sql
create table livros (
    id bigint generated by default as identity,
    ano_publicacao integer,                  -- anoPublicacao vira ano_publicacao (camelCase → snake_case)
    autor varchar(120) not null,
    isbn varchar(20) not null,
    quantidade_disponivel integer not null,
    quantidade_total integer not null,
    titulo varchar(150) not null,
    genero_id bigint not null,               -- FK para generos
    primary key (id)
)
alter table if exists livros add constraint UK... unique (isbn)
alter table if exists livros add constraint FK... foreign key (genero_id) references generos
```

**Como verificar:** pare o servidor com `Ctrl + C` e rode `.\mvnw.cmd clean test`. Resultado obtido: `Tests run: 1, Failures: 0, Errors: 0` e `BUILD SUCCESS`.

> Nesta fase os campos só guardam valores. Impedir quantidade negativa, controlar o estoque e registrar empréstimos são regras da camada Service (como a regra R1 de estoque da Aula 09).

**Fluxo principal que estamos construindo:**

```text
Usuário cadastrado
       ↓
Livro disponível
       ↓
Realizar empréstimo
       ↓
Registrar data prevista
       ↓
Devolver livro
       ↓
Calcular dias de atraso
       ↓
Strategy de multa  (Aula 11)
```

### 4.11 Etapa 2: StatusEmprestimo e Emprestimo

**Aula de referência:** Aula 09, Passo 1 "Enum e entidades". No Feira Viva o `Pedido` tem o enum `PedidoStatus`, aponta para o `Cliente` com `@ManyToOne(fetch = FetchType.LAZY)` e usa `BigDecimal` para valores (`precoUnitario`). O `Emprestimo` segue o mesmo modelo, apontando para `Usuario` e `Livro`.
**Quem apresenta:** Erickson (modelagem). A simulação de multa serve de gancho para o Haru apresentar a Strategy.

**Como funciona:** cada empréstimo pertence a um usuário e a um livro. Um usuário pode ter vários empréstimos, e um livro pode ser emprestado várias vezes.

#### Enum StatusEmprestimo

**Onde fica:** `src/main/java/br/com/biblioteca/model/StatusEmprestimo.java`
**Como criar no IntelliJ:** botão direito em `model` → New → Java Class → **Enum** → `StatusEmprestimo`.
**Ligação:** usado no campo `status` do `Emprestimo`. Quem muda o status é o `EmprestimoService` (próxima etapa).

| Status | Significado |
|---|---|
| `ATIVO` | Livro emprestado e ainda dentro do prazo |
| `DEVOLVIDO` | Livro devolvido à biblioteca |
| `ATRASADO` | Empréstimo não devolvido após o vencimento |

```java
package br.com.biblioteca.model;

// Situações possíveis de um empréstimo (lista fechada)
public enum StatusEmprestimo {
    ATIVO,      // livro emprestado e ainda dentro do prazo
    DEVOLVIDO,  // livro devolvido à biblioteca
    ATRASADO    // passou da data prevista e não foi devolvido
}
```

#### Entidade Emprestimo

**Onde fica:** `src/main/java/br/com/biblioteca/model/Emprestimo.java`
**O que faz:** registra quem pegou qual livro, quando, até quando deve devolver, quando devolveu, a situação e a multa.
**Ligação / pra onde vai:** FKs para `Usuario` e `Livro`; usa `StatusEmprestimo`. O `EmprestimoService` vai baixar o estoque do livro ao emprestar, calcular a data prevista (prazo vindo do **Singleton** de configuração) e, na devolução, calcular a multa pela **Strategy** de multa por tipo de usuário.

| Campo | Função |
|---|---|
| `id` | Identificador único do empréstimo |
| `usuario` | Usuário que retirou o livro |
| `livro` | Livro emprestado |
| `dataEmprestimo` | Data da retirada |
| `dataPrevista` | Prazo para devolução |
| `dataDevolucao` | Data em que o livro foi devolvido (nula enquanto não devolver) |
| `status` | Situação atual (começa ATIVO) |
| `valorMulta` | Valor da multa por atraso (começa em zero) |

```java
package br.com.biblioteca.model;

import jakarta.persistence.*;     // Anotações da JPA
import java.math.BigDecimal;      // Tipo certo para dinheiro (sem erro de arredondamento do double)
import java.time.LocalDate;       // Data sem hora (dia/mês/ano)

@Entity                         // Vira tabela no banco
@Table(name = "emprestimos")    // Nome da tabela
public class Emprestimo {

    @Id                                                   // Chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // Id gerado pelo banco
    private Long id;

    // Muitos empréstimos → um usuário. FK obrigatória
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Muitos empréstimos → um livro. FK obrigatória
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_id", nullable = false)
    private Livro livro;

    @Column(nullable = false)
    private LocalDate dataEmprestimo;   // Dia da retirada

    @Column(nullable = false)
    private LocalDate dataPrevista;     // Prazo final para devolver

    private LocalDate dataDevolucao;    // Fica nulo enquanto não devolver

    @Enumerated(EnumType.STRING)        // Grava "ATIVO", "DEVOLVIDO"... e não 0, 1, 2
    @Column(nullable = false, length = 20)
    private StatusEmprestimo status = StatusEmprestimo.ATIVO;   // Todo empréstimo nasce ATIVO

    // precision = 10 dígitos no total, scale = 2 casas decimais
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMulta = BigDecimal.ZERO;            // Começa sem multa

    public Emprestimo() { }   // Construtor vazio exigido pela JPA

    // Getters e setters de todos os campos (sem setId: o banco gera o id)
}
```

**Por que BigDecimal?** O `double` guarda números em binário e erra centavos (0.1 + 0.2 dá 0.30000000000000004). Para dinheiro usamos `BigDecimal`, que é exato.

**Tabela criada pelo Hibernate:**

```sql
create table emprestimos (
    id bigint generated by default as identity,
    data_devolucao date,                                  -- pode ser nula
    data_emprestimo date not null,
    data_prevista date not null,
    status enum ('ATIVO','ATRASADO','DEVOLVIDO') not null,
    valor_multa numeric(10,2) not null,                   -- BigDecimal(10,2)
    livro_id bigint not null,                             -- FK para livros
    usuario_id bigint not null,                           -- FK para usuarios
    primary key (id)
)
alter table if exists emprestimos add constraint FK... foreign key (livro_id) references livros
alter table if exists emprestimos add constraint FK... foreign key (usuario_id) references usuarios
```

**Simulação (regras propostas, ainda não implementadas):**

| Item | Valor |
|---|---|
| Prazo do estudante | 14 dias |
| Atraso na devolução | 4 dias |
| Multa diária proposta | R$ 2,00 |
| Multa calculada | 4 × R$ 2,00 = R$ 8,00 |

> Esses valores são exemplos de regras de negócio. Na etapa Strategy (Aula 11) haverá um cálculo diferente para estudantes e para professores.

**Como verificar:** pare o servidor (`Ctrl + C`) e rode `.\mvnw.cmd clean test`. Resultado obtido: `BUILD SUCCESS`, 1 teste, 0 falhas. O teste sobe a aplicação completa, então a criação da tabela `emprestimos` já aparece no log. Depois, para usar a API, suba de novo com `.\mvnw.cmd spring-boot:run`.

#### Modelo completo das entidades

```text
br.com.biblioteca
├── controller
│   └── StatusController.java
└── model
    ├── Usuario.java
    ├── TipoUsuario.java
    ├── Genero.java
    ├── Livro.java
    ├── StatusEmprestimo.java
    └── Emprestimo.java
```

```text
                      ┌───────────────┐
                      │    generos    │──┐
                      └───────┬───────┘  │ genero_pai_id
                              │ 1        │ (Composite: gênero
                              │          │  dentro de gênero)
                              │ N  ──────┘
┌────────────┐          ┌─────┴──────┐
│  usuarios  │          │   livros   │
└─────┬──────┘          └─────┬──────┘
      │ 1                     │ 1
      │                       │
      │ N                     │ N
      └───────┌───────────────┐───────┘
              │  emprestimos  │
              └───────────────┘
```

Resumo dos relacionamentos:

- **Genero 1 : N Genero** (subgêneros, padrão Composite)
- **Genero 1 : N Livro** (cada livro tem um gênero)
- **Usuario 1 : N Emprestimo** (um usuário pode ter vários empréstimos)
- **Livro 1 : N Emprestimo** (um livro pode ser emprestado várias vezes)

**Próxima etapa (1.5):** repositories das 4 entidades, DTOs de entrada e saída, services com regras de cadastro, estoque, prazo e devolução, controllers com endpoints e testes no Insomnia. Meta: cadastrar um usuário, um gênero, um livro e criar o primeiro empréstimo pela API na porta 8081.

### 4.12 Etapa 1.5: Repository, DTO, Service e Controller (primeira API persistente)

**Aula de referência:**

- **Aula 08** (Controller, Service e Regras de Negócio): DTOs como `record`, validação com `@NotBlank` / `@Size` + `@Valid`, regras no Service e respostas 400 / 404.
- **Aula 09** (MVC aplicado ao Carrinho e ao Pedido), Passo 3 "Repositórios": interfaces que estendem `JpaRepository`.
- **Aula 11**, Passo 1 "Composite: a árvore de categorias": o `GeneroArvoreDTO` recursivo, o `GeneroService.arvore()` com **um único `findAll`** e o `GET /generos/arvore` são a mesma estrutura do `CategoriaArvoreDTO`, `CategoriaService.arvore()` e `GET /categorias/arvore` do Feira Viva.

**Quem apresenta:** Erickson explica o fluxo das camadas (Contexto). Haru usa o `GET /generos/arvore` para demonstrar o Composite. Larissa usa os testes T1 a T3 na demonstração ao vivo.

**Caminho de uma requisição nesta etapa:**

```text
Insomnia ──JSON──► GeneroController ──GeneroDTO──► GeneroService ──entidade──► GeneroRepository ──SQL──► H2
         ◄─JSON─── (GeneroResponseDTO / GeneroArvoreDTO) ◄────────────────────────────────────────────────┘
```

#### Passo 1: os quatro Repositories

**Onde ficam:** `src/main/java/br/com/biblioteca/repository/`
**Como criar no IntelliJ:** botão direito em `repository` → New → Java Class → **Interface**.
**O que fazem:** são a camada que conversa com o banco. São só **interfaces**: o Spring Data JPA cria a implementação sozinho. Estendendo `JpaRepository<Entidade, Long>` ganham `save()`, `findById()`, `findAll()`, `deleteById()` e `count()` sem escrever SQL.
**Query methods:** o Spring lê o **nome** do método e gera o SQL. `existsByEmail` vira `select ... where email = ?`.

| Repository | Métodos extras | Pra que vai servir |
|---|---|---|
| UsuarioRepository | `existsByEmail`, `findByEmail` | Regra de e-mail único no cadastro de usuários |
| GeneroRepository | nenhum (só os herdados) | Cadastrar gêneros, buscar o pai, montar a árvore |
| LivroRepository | `existsByIsbn`, `findByIsbn` | Regra de ISBN único no catálogo |
| EmprestimoRepository | `findByUsuarioId`, `countByUsuarioIdAndStatus` | Histórico do usuário e limite de empréstimos ativos |

```java
// Pacote repository: camada que conversa com o banco
package br.com.biblioteca.repository;

import br.com.biblioteca.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Interface: o Spring Data JPA gera a implementação ao iniciar a aplicação.
// JpaRepository<Usuario, Long> = <entidade, tipo do id>
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Query method: o Spring lê o nome e gera o SQL
    // select count(*) > 0 from usuarios where email = ?
    boolean existsByEmail(String email);

    // select * from usuarios where email = ?
    // Optional = pode vir vazio, evitando NullPointerException
    Optional<Usuario> findByEmail(String email);
}
```

```java
package br.com.biblioteca.repository;

import br.com.biblioteca.model.Genero;
import org.springframework.data.jpa.repository.JpaRepository;

// Só os métodos herdados (save, findById, findAll) já bastam para os gêneros
public interface GeneroRepository extends JpaRepository<Genero, Long> {
}
```

```java
package br.com.biblioteca.repository;

import br.com.biblioteca.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    // select count(*) > 0 from livros where isbn = ?  → impede ISBN duplicado
    boolean existsByIsbn(String isbn);

    // select * from livros where isbn = ?
    Optional<Livro> findByIsbn(String isbn);
}
```

```java
package br.com.biblioteca.repository;

import br.com.biblioteca.model.Emprestimo;
import br.com.biblioteca.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    // select * from emprestimos where usuario_id = ?   (histórico do usuário)
    List<Emprestimo> findByUsuarioId(Long usuarioId);

    // select count(*) from emprestimos where usuario_id = ? and status = ?
    // Ex.: quantos empréstimos ATIVOS o usuário tem? (limite virá do Singleton)
    long countByUsuarioIdAndStatus(Long usuarioId, StatusEmprestimo status);
}
```

#### Passo 2: os DTOs de gênero

**Onde ficam:** `src/main/java/br/com/biblioteca/dto/`
**Como criar no IntelliJ:** botão direito em `dto` → New → Java Class → **Record**.
**Pra que servem:** o DTO é o "retrato público" do dado (Aula 08). A entidade tem id, relacionamentos e lista de filhos; o DTO leva só o que entra ou sai da API. Também evita o ciclo pai → filhos → pai, que travaria a conversão para JSON.
**Por que record:** é imutável e curto; o Java gera construtor e getters (`dto.nome()`) sozinho. Record não pode ser `@Entity`, mas é perfeito como DTO.

| DTO | Direção | Usado em |
|---|---|---|
| GeneroDTO | Entrada (o que o Insomnia envia) | POST /generos |
| GeneroResponseDTO | Saída | POST /generos e GET /generos |
| GeneroArvoreDTO | Saída recursiva (Composite) | GET /generos/arvore |

```java
// Pacote dto: objetos que entram e saem da API
package br.com.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO de ENTRADA: o JSON do POST /generos
public record GeneroDTO(

        @NotBlank(message = "Nome obrigatorio")   // Não aceita nulo, vazio ou só espaços → 400
        @Size(max = 100)                          // Mesmo limite da coluna nome
        String nome,

        String descricao,                         // Opcional

        Long generoPaiId                          // Id do gênero de cima; null = gênero raiz
) { }
```

```java
package br.com.biblioteca.dto;

// DTO de SAÍDA: devolve só o id do pai, não o objeto pai inteiro (evita ciclo no JSON)
public record GeneroResponseDTO(
        Long id,           // id gerado pelo banco
        String nome,
        String descricao,
        Long generoPaiId   // null quando é raiz
) { }
```

```java
package br.com.biblioteca.dto;

import java.util.List;

// DTO RECURSIVO (Composite): a lista "subgeneros" é do PRÓPRIO tipo,
// então cada nó pode conter outros nós, em quantos níveis existirem
public record GeneroArvoreDTO(
        Long id,
        String nome,
        String descricao,
        boolean folha,                       // true = sem subgêneros
        List<GeneroArvoreDTO> subgeneros     // filhos com a mesma estrutura
) { }
```

#### Passo 3: GeneroService (regras de negócio)

**Onde fica:** `src/main/java/br/com/biblioteca/service/GeneroService.java`
**O que faz:** três operações. `criar()` cadastra e, se vier `generoPaiId`, pendura no pai (ou responde **404** se o pai não existir). `listar()` devolve todos numa lista simples. `arvore()` monta a hierarquia recursiva do Composite.
**Ligação:** recebe DTOs do `GeneroController`, usa o `GeneroRepository` e a entidade `Genero`, devolve DTOs. O controller nunca fala direto com o repository.

```java
// Pacote service: camada das regras de negócio
package br.com.biblioteca.service;

import br.com.biblioteca.dto.GeneroDTO;
import br.com.biblioteca.dto.GeneroResponseDTO;
import br.com.biblioteca.dto.GeneroArvoreDTO;
import br.com.biblioteca.model.Genero;
import br.com.biblioteca.repository.GeneroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service   // Bean do Spring: pode ser injetado no controller
public class GeneroService {

    private final GeneroRepository generoRepository;

    // Injeção de dependência pelo construtor: o Spring entrega o repository pronto
    public GeneroService(GeneroRepository generoRepository) {
        this.generoRepository = generoRepository;
    }

    @Transactional   // Transação: ou grava tudo, ou nada
    public GeneroResponseDTO criar(GeneroDTO dto) {
        Genero genero = new Genero();            // DTO → entidade
        genero.setNome(dto.nome());
        genero.setDescricao(dto.descricao());

        if (dto.generoPaiId() != null) {
            // Regra: o pai precisa existir; senão responde 404 Not Found
            Genero pai = generoRepository.findById(dto.generoPaiId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Genero pai nao encontrado"));
            genero.setGeneroPai(pai);            // grava genero_pai_id
        }

        Genero salvo = generoRepository.save(genero);   // INSERT; o banco gera o id
        return paraResponse(salvo);                      // entidade → DTO de resposta
    }

    @Transactional(readOnly = true)   // Só leitura: o Hibernate otimiza
    public List<GeneroResponseDTO> listar() {
        return generoRepository.findAll().stream()   // SELECT * FROM generos
                .map(this::paraResponse)             // cada entidade vira DTO
                .toList();
    }

    // Composite: UM select só e a árvore é montada em memória (evita o problema N+1)
    @Transactional(readOnly = true)
    public List<GeneroArvoreDTO> arvore() {
        List<Genero> todos = generoRepository.findAll();
        return todos.stream()
                .filter(g -> g.getGeneroPai() == null)   // começa pelas raízes
                .map(g -> montarArvore(g, todos))        // e desce recursivamente
                .toList();
    }

    // Método RECURSIVO: monta o nó e chama a si mesmo para cada filho; para nas folhas
    private GeneroArvoreDTO montarArvore(Genero genero, List<Genero> todos) {
        List<GeneroArvoreDTO> filhos = todos.stream()
                .filter(g -> g.getGeneroPai() != null
                        && g.getGeneroPai().getId().equals(genero.getId()))   // filhos deste nó
                .map(g -> montarArvore(g, todos))                             // recursão
                .toList();

        return new GeneroArvoreDTO(genero.getId(), genero.getNome(),
                genero.getDescricao(), filhos.isEmpty(), filhos);   // folha = sem filhos
    }

    // Entidade → DTO de resposta (só o id do pai)
    private GeneroResponseDTO paraResponse(Genero genero) {
        Long paiId = genero.getGeneroPai() == null ? null : genero.getGeneroPai().getId();
        return new GeneroResponseDTO(genero.getId(), genero.getNome(),
                genero.getDescricao(), paiId);
    }
}
```

#### Passo 4: GeneroController (rotas HTTP)

**Onde fica:** `src/main/java/br/com/biblioteca/controller/GeneroController.java`
**O que faz:** recebe as requisições, valida o formato com `@Valid` e repassa ao `GeneroService`. Não tem regra de negócio.

| Método | Rota | Função | Resposta |
|---|---|---|---|
| POST | `/generos` | Cadastrar gênero | 201 Created |
| GET | `/generos` | Listar gêneros | 200 OK |
| GET | `/generos/arvore` | Consultar árvore Composite | 200 OK |

```java
// Pacote controller: a porta de entrada HTTP
package br.com.biblioteca.controller;

import br.com.biblioteca.dto.GeneroDTO;
import br.com.biblioteca.dto.GeneroResponseDTO;
import br.com.biblioteca.dto.GeneroArvoreDTO;
import br.com.biblioteca.service.GeneroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController             // Responde HTTP com JSON
@RequestMapping("/generos") // Prefixo de todas as rotas
public class GeneroController {

    private final GeneroService generoService;

    public GeneroController(GeneroService generoService) {   // Injeção de dependência
        this.generoService = generoService;
    }

    @PostMapping                          // POST /generos
    @ResponseStatus(HttpStatus.CREATED)   // Sucesso = 201
    public GeneroResponseDTO criar(@Valid @RequestBody GeneroDTO dto) {
        // @RequestBody: JSON → GeneroDTO | @Valid: aplica @NotBlank etc. Falhou → 400
        return generoService.criar(dto);
    }

    @GetMapping                           // GET /generos
    public List<GeneroResponseDTO> listar() {
        return generoService.listar();
    }

    @GetMapping("/arvore")                // GET /generos/arvore
    public List<GeneroArvoreDTO> arvore() {
        return generoService.arvore();
    }
}
```

#### Passo 5: estrutura do projeto e execução

```text
br.com.biblioteca/
├── controller/
│   ├── StatusController.java
│   └── GeneroController.java
├── dto/
│   ├── GeneroDTO.java
│   ├── GeneroResponseDTO.java
│   └── GeneroArvoreDTO.java
├── model/
│   ├── Usuario.java, TipoUsuario.java, Genero.java
│   └── Livro.java, StatusEmprestimo.java, Emprestimo.java
├── repository/
│   ├── UsuarioRepository.java
│   ├── GeneroRepository.java
│   ├── LivroRepository.java
│   └── EmprestimoRepository.java
└── service/
    └── GeneroService.java
```

1. Pare o servidor, se estiver rodando (`Ctrl + C`).
2. Rode `.\mvnw.cmd clean test`. Resultado obtido: `BUILD SUCCESS`.
3. Suba a API com `.\mvnw.cmd spring-boot:run` e deixe rodando para os testes.

#### Passos 6 a 8: testes no Insomnia

**Aula de referência:** Aulas 08 e 11 (testes manuais com Insomnia/Postman; arquivos `testes-aula-08.html` e `testes-aula-11.html`).

**Coleção pronta do Insomnia:** `biblioteca/insomnia/BiblioTech-Insomnia.json`. Para usar: no Insomnia, **Import** → escolher o arquivo → abre a coleção **BiblioTech** com as pastas "Etapa 1 - Status" e "Etapa 1.5 - Generos (Composite)". A URL base fica na variável `base_url` (`http://localhost:8081`). Envie na ordem T0 → T6.

| Requisição na coleção | Resultado obtido |
|---|---|
| T0 - GET /api/status | 200, `{"sistema":"BiblioTech","etapa":"1","status":"ATIVO"}` |
| T1 - POST Literatura | 201, id 1 |
| T2 - POST Ficção (pai 1) | 201, id 2 |
| T3 - GET /generos/arvore | 200, árvore com Ficção dentro de Literatura |
| T4 - GET /generos | 200, lista com os 2 gêneros |
| T5 - POST nome vazio | 400 Bad Request |
| T6 - POST pai 999 | 404 Not Found |

| Teste | Requisição | Corpo (Body → JSON) | Esperado | Obtido |
|---|---|---|---|---|
| T1 | POST /generos | Literatura, sem pai | 201 Created | 201, id 1 |
| T2 | POST /generos | Ficção, `generoPaiId: 1` | 201 Created | 201, id 2 |
| T3 | GET /generos/arvore | sem corpo | 200 com árvore | 200, Ficção dentro de Literatura |
| Extra | GET /generos | sem corpo | 200 com lista | 200, 2 gêneros |
| Extra | POST /generos | `nome: ""` | 400 Bad Request | 400 |
| Extra | POST /generos | `generoPaiId: 999` | 404 Not Found | 404 |

**T1: cadastrar Literatura** (`POST http://localhost:8081/generos`)

```json
{
  "nome": "Literatura",
  "descricao": "Acervo literario geral",
  "generoPaiId": null
}
```

Resposta obtida (201 Created):

```json
{ "id": 1, "nome": "Literatura", "descricao": "Acervo literario geral", "generoPaiId": null }
```

**T2: cadastrar Ficção como subgênero** (`POST http://localhost:8081/generos`)

```json
{
  "nome": "Ficção",
  "descricao": "Obras de ficção",
  "generoPaiId": 1
}
```

Resposta obtida (201 Created):

```json
{ "id": 2, "nome": "Ficção", "descricao": "Obras de ficção", "generoPaiId": 1 }
```

**T3: consultar a árvore (Composite)** (`GET http://localhost:8081/generos/arvore`, sem Body)

Resposta obtida (200 OK):

```json
[
  {
    "id": 1,
    "nome": "Literatura",
    "descricao": "Acervo literario geral",
    "folha": false,
    "subgeneros": [
      {
        "id": 2,
        "nome": "Ficção",
        "descricao": "Obras de ficção",
        "folha": true,
        "subgeneros": []
      }
    ]
  }
]
```

> O banco H2 é em memória: reiniciar a aplicação apaga os cadastros e os ids voltam a começar em 1. Use sempre o id que a API devolver.

> Hoje os erros 400 e 404 voltam com o JSON padrão do Spring, sem a mensagem "Nome obrigatorio". Na Aula 08 o Feira Viva centraliza os erros com @RestControllerAdvice (pacote exception), que devolve mensagens claras. Isso pode entrar numa próxima etapa.

**Checklist da Etapa 1.5:**

| Item | Situação |
|---|---|
| Quatro Repositories criados | OK |
| Três DTOs de gênero criados | OK |
| GeneroService criado | OK |
| GeneroController criado | OK |
| Maven apresentou BUILD SUCCESS | OK |
| Insomnia T1 retornou 201 | OK |
| Insomnia T2 retornou 201 | OK |
| Insomnia T3 retornou 200 com árvore | OK |

**Próxima etapa:** cadastro de usuários (estudantes e professores), que será a base do padrão **Factory** (tipo de assinatura do usuário, Aula 10).

### 4.13 Etapa 1.6: cadastro de usuários

**Aula de referência:** **Aula 08** (Controller, Service e Regras de Negócio). O problema da Aula 08 pede exatamente estas regras para o `Cliente` do Feira Viva: "e-mail único; nenhum campo obrigatório vazio; cliente inexistente responde 404; e-mail duplicado responde 409", com `@NotBlank`, `@Email` e `@Size` no DTO e `@Valid` no controller. Aqui aplicamos o mesmo ao `Usuario`. O tipo do usuário prepara o padrão **Factory** da **Aula 10**.
**Quem apresenta:** Erickson (fluxo do cadastro). Felipe usa o campo `tipo` como gancho para explicar a Factory. Larissa usa os testes U1 a U4 na demonstração.

**O que a API faz no cadastro:** recebe os dados, valida o formato (DTO), verifica e-mail duplicado (Service) e grava o usuário no H2 (Repository).

```text
Insomnia ──JSON──► UsuarioController ──@Valid──► UsuarioDTO
                          │                        (400 se inválido)
                          ▼
                    UsuarioService ── e-mail já existe? ──► 409 Conflict
                          │
                          ▼
                  UsuarioRepository ──► tabela usuarios (H2) ──► 201 Created
```

#### UsuarioDTO (entrada)

**Onde fica:** `src/main/java/br/com/biblioteca/dto/UsuarioDTO.java` (Record)
**O que faz:** define e valida o JSON do `POST /usuarios`. O campo `tipo` só aceita os valores do enum: `ESTUDANTE` ou `PROFESSOR`.

```java
package br.com.biblioteca.dto;

import br.com.biblioteca.model.TipoUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// DTO de ENTRADA do POST /usuarios. Falhou alguma validação → 400 Bad Request
public record UsuarioDTO(

        @NotBlank(message = "Nome obrigatorio")   // Não pode ser nulo, vazio ou só espaços
        @Size(max = 120)                          // Mesmo limite da coluna nome
        String nome,

        @NotBlank(message = "Email obrigatorio")
        @Email(message = "Email invalido")        // Precisa ter formato de e-mail
        @Size(max = 150)
        String email,

        @NotNull(message = "Tipo obrigatorio")    // Só aceita "ESTUDANTE" ou "PROFESSOR"
        TipoUsuario tipo                          // Será usado pela Factory e pela Strategy
) { }
```

#### UsuarioResponseDTO (saída)

**Onde fica:** `src/main/java/br/com/biblioteca/dto/UsuarioResponseDTO.java` (Record)
**O que faz:** define o que volta para o Insomnia. Se a entidade ganhar um campo sensível no futuro (ex.: senha, Aulas 14 e 15), ele não vaza.

```java
package br.com.biblioteca.dto;

import br.com.biblioteca.model.TipoUsuario;

// DTO de SAÍDA: o que a API devolve no cadastro e nas consultas
public record UsuarioResponseDTO(
        Long id,            // gerado pelo H2
        String nome,
        String email,
        TipoUsuario tipo
) { }
```

#### UsuarioService (regras)

**Onde fica:** `src/main/java/br/com/biblioteca/service/UsuarioService.java`

| Método | Responsabilidade |
|---|---|
| `criar()` | Normaliza o e-mail, valida duplicidade (409) e grava o usuário |
| `listar()` | Retorna todos os usuários cadastrados |
| `buscarPorId()` | Busca um usuário específico (404 se não existir) |
| `paraResponse()` | Converte a entidade em DTO |

```java
package br.com.biblioteca.service;

import br.com.biblioteca.dto.UsuarioDTO;
import br.com.biblioteca.dto.UsuarioResponseDTO;
import br.com.biblioteca.model.Usuario;
import br.com.biblioteca.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {   // Injeção de dependência
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public UsuarioResponseDTO criar(UsuarioDTO dto) {
        // Normaliza: sem espaços nas pontas e minúsculo (ANA@X.COM = ana@x.com)
        String email = dto.email().trim().toLowerCase(Locale.ROOT);

        // Regra: e-mail único → 409 Conflict (existsByEmail veio da Etapa 1.5)
        if (usuarioRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email ja cadastrado");
        }

        Usuario usuario = new Usuario();          // DTO → entidade
        usuario.setNome(dto.nome().trim());
        usuario.setEmail(email);
        usuario.setTipo(dto.tipo());

        Usuario salvo = usuarioRepository.save(usuario);   // INSERT
        return paraResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> listar() {
        return usuarioRepository.findAll().stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(   // não achou → 404
                        HttpStatus.NOT_FOUND, "Usuario nao encontrado"));
        return paraResponse(usuario);
    }

    private UsuarioResponseDTO paraResponse(Usuario usuario) {   // entidade → DTO
        return new UsuarioResponseDTO(usuario.getId(), usuario.getNome(),
                usuario.getEmail(), usuario.getTipo());
    }
}
```

#### UsuarioController (rotas)

**Onde fica:** `src/main/java/br/com/biblioteca/controller/UsuarioController.java`

| Método | Endereço | Operação | Respostas |
|---|---|---|---|
| POST | `/usuarios` | Cadastrar usuário | 201; 400 dados inválidos; 409 e-mail repetido |
| GET | `/usuarios` | Listar usuários | 200 |
| GET | `/usuarios/{id}` | Consultar por id | 200; 404 se não existir |

```java
package br.com.biblioteca.controller;

import br.com.biblioteca.dto.UsuarioDTO;
import br.com.biblioteca.dto.UsuarioResponseDTO;
import br.com.biblioteca.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {   // Injeção de dependência
        this.usuarioService = usuarioService;
    }

    @PostMapping                          // POST /usuarios
    @ResponseStatus(HttpStatus.CREATED)   // Sucesso = 201
    public UsuarioResponseDTO criar(@Valid @RequestBody UsuarioDTO dto) {
        return usuarioService.criar(dto);
    }

    @GetMapping                           // GET /usuarios
    public List<UsuarioResponseDTO> listar() {
        return usuarioService.listar();
    }

    @GetMapping("/{id}")                  // GET /usuarios/1
    public UsuarioResponseDTO buscarPorId(@PathVariable Long id) {   // {id} vem da URL
        return usuarioService.buscarPorId(id);
    }
}
```

#### Estrutura e execução

```text
br.com.biblioteca/
├── controller/  StatusController, GeneroController, UsuarioController
├── dto/         GeneroDTO, GeneroResponseDTO, GeneroArvoreDTO, UsuarioDTO, UsuarioResponseDTO
├── model/       Usuario, TipoUsuario, Genero, Livro, Emprestimo, StatusEmprestimo
├── repository/  UsuarioRepository, GeneroRepository, LivroRepository, EmprestimoRepository
└── service/     GeneroService, UsuarioService
```

1. Pare o servidor (`Ctrl + C`), se estiver rodando.
2. `.\mvnw.cmd clean test` → resultado obtido: `BUILD SUCCESS`.
3. `.\mvnw.cmd spring-boot:run`.

#### Testes no Insomnia

Na coleção `insomnia/BiblioTech-Insomnia.json`, pasta **"Etapa 1.6 - Usuarios"**. U1 a U4 são os testes do roteiro; U5 a U9 são testes extras de regras e erros.

| Teste | Requisição | Esperado | Obtido |
|---|---|---|---|
| U1 | POST /usuarios, Ana (ESTUDANTE) | 201 | 201, id 1 |
| U2 | POST /usuarios, Carlos (PROFESSOR) | 201 | 201, id 2 |
| U3 | GET /usuarios | 200 com lista | 200, Ana e Carlos |
| U4 | POST /usuarios, Ana de novo | 409 | 409 Conflict |
| U5 | POST com `ANA@BIBLIOTECH.COM` | 409 | 409 (o e-mail é comparado em minúsculas) |
| U6 | GET /usuarios/1 | 200 | 200, Ana |
| U7 | GET /usuarios/999 | 404 | 404 Not Found |
| U8 | POST com e-mail sem @ | 400 | 400 Bad Request |
| U9 | POST com tipo `ALUNO` | 400 | 400 (não existe no enum) |

**U1: cadastrar estudante** (`POST http://localhost:8081/usuarios`)

```json
{
  "nome": "Ana Silva",
  "email": "ana@bibliotech.com",
  "tipo": "ESTUDANTE"
}
```

Resposta obtida (201): `{"id":1,"nome":"Ana Silva","email":"ana@bibliotech.com","tipo":"ESTUDANTE"}`

**U2: cadastrar professor**

```json
{
  "nome": "Carlos Oliveira",
  "email": "carlos@bibliotech.com",
  "tipo": "PROFESSOR"
}
```

Resposta obtida (201): `{"id":2,"nome":"Carlos Oliveira","email":"carlos@bibliotech.com","tipo":"PROFESSOR"}`

**U3: listar** (`GET http://localhost:8081/usuarios`), resposta obtida (200):

```json
[
  { "id": 1, "nome": "Ana Silva", "email": "ana@bibliotech.com", "tipo": "ESTUDANTE" },
  { "id": 2, "nome": "Carlos Oliveira", "email": "carlos@bibliotech.com", "tipo": "PROFESSOR" }
]
```

**U4: e-mail duplicado.** Enviar de novo o JSON do U1. Resposta obtida: **409 Conflict**.

> Observação de teste: um e-mail com espaços nas pontas ("  ana@bibliotech.com ") recebe 400, e não 409, porque o @Email do DTO recusa os espaços antes de o service fazer o trim(). Na prática, o que o service normaliza são as maiúsculas (teste U5).

#### Preparação do padrão Factory (Aula 10)

O `Usuario` já diferencia estudantes e professores. Na etapa da Factory, esse `tipo` vai decidir **qual assinatura criar**:

```text
UsuarioDTO.tipo ──► Usuario.tipo ──► AssinaturaFactory (Aula 10)
                                       ├── ESTUDANTE → assinatura de estudante
                                       └── PROFESSOR → assinatura de professor
```

> Arquitetura planejada: a Factory ainda será implementada; o cadastro de usuários é a preparação.

**Checklist da Etapa 1.6:**

| Item | Situação |
|---|---|
| UsuarioDTO.java criado | OK |
| UsuarioResponseDTO.java criado | OK |
| UsuarioService.java criado | OK |
| UsuarioController.java criado | OK |
| Compilação BUILD SUCCESS | OK |
| Cadastro de estudante aprovado | OK (201) |
| Cadastro de professor aprovado | OK (201) |
| Consulta GET aprovada | OK (200) |
| Validação de e-mail duplicado aprovada | OK (409) |

**Próxima etapa (1.7):** `LivroService` e `LivroController`, para cadastrar livros vinculados aos gêneros e consultar o catálogo. Depois vêm empréstimos, devoluções, Singleton, Factory e Strategy.

### 4.14 Etapa 1.7: catálogo de livros

**Aula de referência:** **Aula 07** (entidade `Produto` vinculada à `Categoria`), **Aula 08** (DTOs como `record`, validação com `@NotBlank`, `@Positive` e `@NotNull`, `@Valid` no controller e regras no Service com respostas 400, 404 e 409) e **Aula 09** (regra R1 de estoque: `quantidadeTotal` e `quantidadeDisponivel`, que serão atualizadas nos empréstimos e devoluções).
**Quem apresenta:** Erickson (catálogo, vínculo `Livro → Genero` e controle inicial de estoque). Larissa usa os testes L1 a L9 na demonstração ao vivo.

**O que a API faz no cadastro de livros:** recebe os dados, valida o formato e as quantidades (DTO), garante que o ISBN não está repetido (409), verifica se o gênero informado existe (404), copia `quantidadeTotal` para `quantidadeDisponivel` e grava o livro no H2.

```text
Insomnia ──JSON──► LivroController ──@Valid──► LivroDTO
                          │                    (400 se inválido)
                          ▼
                    LivroService ── ISBN já existe? ────► 409 Conflict
                          │      └── Gênero não existe? ─► 404 Not Found
                          │      └── quantidadeDisponivel = quantidadeTotal
                          ▼
               LivroRepository + GeneroRepository ──► tabela livros (H2) ──► 201 Created
```

#### LivroDTO (entrada)

**Onde fica:** `src/main/java/br/com/biblioteca/dto/LivroDTO.java` (Record)
**O que faz:** define e valida o JSON do `POST /livros`. Repare que o DTO **não pede `quantidadeDisponivel`**: ao cadastrar um título novo, todos os exemplares estão na prateleira, então o próprio `LivroService` copia `quantidadeTotal` para `quantidadeDisponivel`. Isso impede que o cliente envie um estoque inconsistente (por exemplo, disponível maior que o total).

```java
// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// DTO de ENTRADA do livro: o JSON enviado no POST /livros. Falhou alguma validação → 400
public record LivroDTO(

        @NotBlank(message = "Titulo obrigatorio")
        @Size(max = 150)                                   // Mesmo limite da coluna titulo
        String titulo,

        @NotBlank(message = "Autor obrigatorio")
        @Size(max = 120)
        String autor,

        @NotBlank(message = "ISBN obrigatorio")
        @Size(max = 20)
        String isbn,

        @Positive(message = "Ano deve ser positivo")       // Opcional, mas se vier tem que ser > 0
        Integer anoPublicacao,

        @NotNull(message = "Quantidade obrigatoria")
        @Positive(message = "Quantidade deve ser maior que zero")   // 0 ou negativo → 400
        Integer quantidadeTotal,

        @NotNull(message = "Genero obrigatorio")           // Todo livro precisa de um gênero
        Long generoId                                      // id de um gênero já cadastrado em /generos
) { }
```

#### LivroResponseDTO (saída)

**Onde fica:** `src/main/java/br/com/biblioteca/dto/LivroResponseDTO.java` (Record)
**O que faz:** define o JSON devolvido no cadastro e nas consultas. Em vez de retornar a entidade `Genero` inteira (que tem relacionamento `LAZY` e lista de subgêneros), devolve apenas `generoId` e `generoNome`, deixando o JSON limpo e sem risco de ciclo.

```java
package br.com.biblioteca.dto;

// DTO de SAÍDA do livro: devolve generoId e generoNome em vez da entidade Genero inteira
public record LivroResponseDTO(
        Long id,
        String titulo,
        String autor,
        String isbn,
        Integer anoPublicacao,
        Integer quantidadeTotal,        // exemplares que a biblioteca possui
        Integer quantidadeDisponivel,   // exemplares livres para empréstimo
        Long generoId,
        String generoNome               // ex.: "Tecnologia"
) { }
```

#### LivroService (regras)

**Onde fica:** `src/main/java/br/com/biblioteca/service/LivroService.java`
**Ligação:** usa **dois** repositories (`LivroRepository` e `GeneroRepository`). No `paraResponse()`, o acesso a `livro.getGenero()` funciona mesmo com `FetchType.LAZY` porque o método roda dentro da transação (`@Transactional`) do service.

| Método | Responsabilidade |
|---|---|
| `criar()` | Normaliza o ISBN, bloqueia ISBN duplicado (409), busca o gênero (404), define `quantidadeDisponivel = quantidadeTotal` e salva |
| `listar()` | Retorna todos os livros do catálogo |
| `buscarPorId()` | Busca um livro pelo id (404 se não existir) |
| `paraResponse()` | Converte `Livro` + dados do `Genero` em `LivroResponseDTO` |

```java
package br.com.biblioteca.service;

import br.com.biblioteca.dto.LivroDTO;
import br.com.biblioteca.dto.LivroResponseDTO;
import br.com.biblioteca.model.Genero;
import br.com.biblioteca.model.Livro;
import br.com.biblioteca.repository.GeneroRepository;
import br.com.biblioteca.repository.LivroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final GeneroRepository generoRepository;

    // Injeção de dependência dos dois repositories pelo construtor
    public LivroService(LivroRepository livroRepository, GeneroRepository generoRepository) {
        this.livroRepository = livroRepository;
        this.generoRepository = generoRepository;
    }

    @Transactional
    public LivroResponseDTO criar(LivroDTO dto) {
        String isbn = dto.isbn().trim();   // tira espaços das pontas

        // Regra 1: ISBN único → 409 Conflict
        if (livroRepository.existsByIsbn(isbn)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN ja cadastrado");
        }

        // Regra 2: o gênero precisa existir → senão 404 Not Found
        Genero genero = generoRepository.findById(dto.generoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Genero nao encontrado"));

        // DTO → entidade
        Livro livro = new Livro();
        livro.setTitulo(dto.titulo().trim());
        livro.setAutor(dto.autor().trim());
        livro.setIsbn(isbn);
        livro.setAnoPublicacao(dto.anoPublicacao());
        livro.setQuantidadeTotal(dto.quantidadeTotal());
        // Regra 3: no cadastro, todos os exemplares começam disponíveis
        livro.setQuantidadeDisponivel(dto.quantidadeTotal());
        livro.setGenero(genero);   // grava genero_id (FK)

        Livro salvo = livroRepository.save(livro);   // INSERT
        return paraResponse(salvo);
    }

    @Transactional(readOnly = true)
    public List<LivroResponseDTO> listar() {
        return livroRepository.findAll().stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public LivroResponseDTO buscarPorId(Long id) {
        Livro livro = livroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Livro nao encontrado"));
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
```

#### LivroController (rotas)

**Onde fica:** `src/main/java/br/com/biblioteca/controller/LivroController.java`

| Método | Endereço | Operação | Respostas |
|---|---|---|---|
| POST | `/livros` | Cadastrar livro | 201; 400 dados inválidos; 404 gênero inexistente; 409 ISBN repetido |
| GET | `/livros` | Listar catálogo | 200 |
| GET | `/livros/{id}` | Consultar por id | 200; 404 se não existir |

```java
package br.com.biblioteca.controller;

import br.com.biblioteca.dto.LivroDTO;
import br.com.biblioteca.dto.LivroResponseDTO;
import br.com.biblioteca.service.LivroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroService livroService;

    public LivroController(LivroService livroService) {   // Injeção de dependência
        this.livroService = livroService;
    }

    @PostMapping                          // POST http://localhost:8081/livros
    @ResponseStatus(HttpStatus.CREATED)   // Sucesso = 201
    public LivroResponseDTO criar(@Valid @RequestBody LivroDTO dto) {
        return livroService.criar(dto);
    }

    @GetMapping                           // GET http://localhost:8081/livros
    public List<LivroResponseDTO> listar() {
        return livroService.listar();
    }

    @GetMapping("/{id}")                  // GET http://localhost:8081/livros/1
    public LivroResponseDTO buscarPorId(@PathVariable Long id) {
        return livroService.buscarPorId(id);
    }
}
```

#### Estrutura e execução

```text
src/main/java/br/com/biblioteca/
├── controller/  StatusController, GeneroController, UsuarioController, LivroController
├── dto/         GeneroDTO, GeneroResponseDTO, GeneroArvoreDTO,
│                UsuarioDTO, UsuarioResponseDTO, LivroDTO, LivroResponseDTO
├── model/       Usuario, TipoUsuario, Genero, Livro, Emprestimo, StatusEmprestimo
├── repository/  UsuarioRepository, GeneroRepository, LivroRepository, EmprestimoRepository
└── service/     GeneroService, UsuarioService, LivroService

src/test/java/br/com/biblioteca/
├── BibliotecaApplicationTests.java
└── LivroFluxoTest.java
```

1. Pare o servidor (`Ctrl + C`), se estiver rodando.
2. `.\mvnw.cmd clean test` → resultado obtido: `BUILD SUCCESS`, `Tests run: 2, Failures: 0, Errors: 0` (`BibliotecaApplicationTests` + `LivroFluxoTest`).
3. Para testar manualmente no Insomnia, suba a API com `.\mvnw.cmd spring-boot:run`.

#### Testes (L1 a L9)

Na coleção `insomnia/BiblioTech-Insomnia.json`, pasta **"Etapa 1.7 - Livros"**, e também automatizados em `src/test/java/br/com/biblioteca/LivroFluxoTest.java` usando `MockMvc` com o H2 em memória.

| Teste | Requisição | Esperado | Obtido |
|---|---|---|---|
| L1 | POST /generos, Tecnologia (raiz) | 201 | 201, id 3 |
| L2 | POST /livros, Clean Code (`generoId: 3`) | 201 | 201, id 1, disponível 5 |
| L3 | GET /livros | 200 com catálogo | 200, 1 livro (Clean Code) |
| L4 | POST /livros, mesmo ISBN (`9780132350884`) | 409 | 409 Conflict |
| L5 | GET /livros/1 | 200 | 200, Clean Code (`generoNome: "Tecnologia"`) |
| L6 | GET /livros/999 | 404 | 404 Not Found |
| L7 | POST /livros, `generoId: 999` | 404 | 404 Not Found |
| L8 | POST /livros, `quantidadeTotal: 0` | 400 | 400 Bad Request |
| L9 | POST /livros, título vazio e sem `generoId` | 400 | 400 Bad Request |

> O `generoId: 3` no teste L2 considera que T1 (`Literatura`, id 1) e T2 (`Ficção`, id 2) foram executados antes. Se a aplicação acabou de subir com o banco H2 vazio e você rodar direto a pasta "Etapa 1.7 - Livros", `Tecnologia` receberá `id: 1` — ajuste o `generoId` no L2/L4/L8 para `1`.

**L1: cadastrar gênero Tecnologia** (`POST http://localhost:8081/generos`)

```json
{
  "nome": "Tecnologia",
  "descricao": "Livros de computacao e informatica",
  "generoPaiId": null
}
```

Resposta obtida (201 Created): `{"id":3,"nome":"Tecnologia","descricao":"Livros de computacao e informatica","generoPaiId":null}`

**L2: cadastrar Clean Code** (`POST http://localhost:8081/livros`)

```json
{
  "titulo": "Clean Code",
  "autor": "Robert C. Martin",
  "isbn": "9780132350884",
  "anoPublicacao": 2008,
  "quantidadeTotal": 5,
  "generoId": 3
}
```

Resposta obtida (201 Created):

```json
{
  "id": 1,
  "titulo": "Clean Code",
  "autor": "Robert C. Martin",
  "isbn": "9780132350884",
  "anoPublicacao": 2008,
  "quantidadeTotal": 5,
  "quantidadeDisponivel": 5,
  "generoId": 3,
  "generoNome": "Tecnologia"
}
```

**L3: listar catálogo** (`GET http://localhost:8081/livros`), resposta obtida (200 OK):

```json
[
  {
    "id": 1,
    "titulo": "Clean Code",
    "autor": "Robert C. Martin",
    "isbn": "9780132350884",
    "anoPublicacao": 2008,
    "quantidadeTotal": 5,
    "quantidadeDisponivel": 5,
    "generoId": 3,
    "generoNome": "Tecnologia"
  }
]
```

**L4: ISBN duplicado.** Enviar de novo o JSON do L2. Resposta obtida: **409 Conflict** (`ISBN ja cadastrado`).

**Checklist da Etapa 1.7:**

| Item | Situação |
|---|---|
| LivroDTO.java criado | OK |
| LivroResponseDTO.java criado | OK |
| LivroService.java criado | OK |
| LivroController.java criado | OK |
| LivroFluxoTest.java criado (cenários L1 a L9) | OK |
| Compilação e testes (`BUILD SUCCESS`, 2 testes) | OK |
| Cadastro e listagem de livros aprovados | OK (201, 200) |
| Regras de ISBN duplicado, gênero inexistente e validação | OK (409, 404, 400) |

**Próxima etapa (1.8):** empréstimos e devoluções (`EmprestimoDTO`, `EmprestimoResponseDTO`, `EmprestimoService`, `EmprestimoController`), preparando o terreno para os padrões **Singleton** (prazos e limites), **Factory** (tipos de assinatura) e **Strategy** (cálculo de multa).

### 4.15 Etapa 1.8: empréstimos e devoluções

**Aula de referência:** **Aula 09** (MVC aplicado ao Carrinho e ao Pedido: regra R1 de estoque — verificar, baixar ao criar e repor ao devolver — e controle de `status` com enum), **Aula 08** (DTOs, `@Valid`, respostas 400, 404 e 409). Prepara diretamente o terreno para as **Aulas 10 e 11** (Singleton, Factory e Strategy).
**Quem apresenta:** Erickson (arquitetura das camadas e regras de estoque/limite), Larissa (fluxo ponta a ponta E1 a E11 na demonstração ao vivo), Felipe e Haru (gancho das constantes provisórias para Singleton, Factory e Strategy).

**O que a API faz no fluxo principal:** no empréstimo (`POST /emprestimos`), valida o usuário (404), o livro (404), o estoque disponível (409) e o limite de empréstimos ativos (409), baixa 1 exemplar da prateleira, calcula a `dataPrevista` e grava o empréstimo como `ATIVO`. Na devolução (`PATCH /emprestimos/{id}/devolucao`), impede devolução duplicada (409) ou data anterior ao empréstimo (400), calcula os dias de atraso e a multa, marca como `DEVOLVIDO` e devolve o exemplar para o estoque do livro.

```text
Empréstimo (POST /emprestimos)
Insomnia ──JSON──► EmprestimoController ──@Valid──► EmprestimoDTO
                         │
                         ▼
                   EmprestimoService
                     ├── Usuário ou livro não existe? ──► 404 Not Found
                     ├── quantidadeDisponivel <= 0? ────► 409 Conflict (sem estoque)
                     ├── ativos >= limite? ─────────────► 409 Conflict (limite atingido)
                     └── Baixa estoque (-1), calcula dataPrevista (+14 dias),
                         grava ATIVO no H2 ─────────────► 201 Created

Devolução (PATCH /emprestimos/{id}/devolucao)
Insomnia ──JSON (opcional)──► EmprestimoController ──► EmprestimoService
                                                            ├── Não existe? ──────► 404
                                                            ├── Já DEVOLVIDO? ────► 409
                                                            ├── Data anterior? ───► 400
                                                            └── Calcula diasAtraso e multa,
                                                                marca DEVOLVIDO, repõe estoque (+1) ──► 200 OK
```

#### EmprestimoDTO e DevolucaoDTO (entrada)

**Onde ficam:** `src/main/java/br/com/biblioteca/dto/EmprestimoDTO.java` e `DevolucaoDTO.java` (Records)
**Por que `dataEmprestimo` e `dataDevolucao` são opcionais?** Em uso normal, a API usa `LocalDate.now()`. Permitir informar uma data explícita no JSON facilita simular empréstimos antigos e devoluções atrasadas na apresentação e nos testes automatizados, sem precisar esperar dias reais passarem.

```java
// EmprestimoDTO.java — entrada do POST /emprestimos
package br.com.biblioteca.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record EmprestimoDTO(

        @NotNull(message = "Usuario obrigatorio")
        Long usuarioId,          // id de um usuário já cadastrado em /usuarios

        @NotNull(message = "Livro obrigatorio")
        Long livroId,            // id de um livro já cadastrado em /livros

        LocalDate dataEmprestimo // opcional: se null, o service usa hoje
) { }
```

```java
// DevolucaoDTO.java — entrada opcional do PATCH /emprestimos/{id}/devolucao
package br.com.biblioteca.dto;

import java.time.LocalDate;

public record DevolucaoDTO(
        LocalDate dataDevolucao   // opcional: se null ou corpo ausente, o service usa hoje
) { }
```

#### EmprestimoResponseDTO (saída)

**Onde fica:** `src/main/java/br/com/biblioteca/dto/EmprestimoResponseDTO.java` (Record)
**O que faz:** devolve um resumo completo para o cliente (incluindo `usuarioNome`, `usuarioTipo`, `livroTitulo` e `diasAtraso`) sem expor os proxies `LAZY` de `Usuario` e `Livro`.

```java
package br.com.biblioteca.dto;

import br.com.biblioteca.model.StatusEmprestimo;
import br.com.biblioteca.model.TipoUsuario;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmprestimoResponseDTO(
        Long id,
        Long usuarioId,
        String usuarioNome,
        TipoUsuario usuarioTipo,
        Long livroId,
        String livroTitulo,
        LocalDate dataEmprestimo,
        LocalDate dataPrevista,
        LocalDate dataDevolucao,
        StatusEmprestimo status,
        long diasAtraso,
        BigDecimal valorMulta
) { }
```

#### EmprestimoService (regras)

**Onde fica:** `src/main/java/br/com/biblioteca/service/EmprestimoService.java`
**Ligação:** usa os três repositories (`EmprestimoRepository`, `UsuarioRepository` e `LivroRepository`). Nesta etapa usa três constantes provisórias (`PRAZO_PADRAO_DIAS = 14`, `LIMITE_EMPRESTIMOS_ATIVOS = 3` e `MULTA_DIARIA_PADRAO = 2.00`), que serão substituídas pelos padrões **Singleton**, **Factory** e **Strategy** nas próximas etapas.

| Método | Responsabilidade |
|---|---|
| `criar()` | Valida usuário e livro (404), checa estoque e limite ativo (409), baixa estoque, define prazo e salva como `ATIVO` |
| `listar()` | Lista todos os empréstimos ou filtra por `usuarioId` (404 se o usuário não existir) |
| `buscarPorId()` | Busca um empréstimo por id (404 se não existir) |
| `devolver()` | Impede devolução duplicada (409) ou data anterior (400), calcula `diasAtraso` e `valorMulta`, marca `DEVOLVIDO` e repõe estoque |
| `paraResponse()` | Calcula `diasAtraso` e converte `Emprestimo` em `EmprestimoResponseDTO` dentro da transação |

```java
package br.com.biblioteca.service;

import br.com.biblioteca.dto.DevolucaoDTO;
import br.com.biblioteca.dto.EmprestimoDTO;
import br.com.biblioteca.dto.EmprestimoResponseDTO;
import br.com.biblioteca.model.Emprestimo;
import br.com.biblioteca.model.Livro;
import br.com.biblioteca.model.StatusEmprestimo;
import br.com.biblioteca.model.Usuario;
import br.com.biblioteca.repository.EmprestimoRepository;
import br.com.biblioteca.repository.LivroRepository;
import br.com.biblioteca.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class EmprestimoService {

    // Constantes provisórias: nas próximas etapas virão do Singleton / Factory (Aula 10)
    private static final int PRAZO_PADRAO_DIAS = 14;
    private static final long LIMITE_EMPRESTIMOS_ATIVOS = 3;

    // Constante provisória: na etapa Strategy (Aula 11) variará conforme o tipo de usuário
    private static final BigDecimal MULTA_DIARIA_PADRAO = new BigDecimal("2.00");

    private final EmprestimoRepository emprestimoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LivroRepository livroRepository;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            UsuarioRepository usuarioRepository,
            LivroRepository livroRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
    }

    @Transactional
    public EmprestimoResponseDTO criar(EmprestimoDTO dto) {
        Usuario usuario = usuarioRepository.findById(dto.usuarioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario nao encontrado"));

        Livro livro = livroRepository.findById(dto.livroId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Livro nao encontrado"));

        // Regra R1 de estoque: precisa haver exemplar livre na prateleira
        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Livro sem exemplares disponiveis");
        }

        // Regra de limite: usuário não pode ultrapassar o máximo de empréstimos ativos
        long ativos = emprestimoRepository.countByUsuarioIdAndStatus(
                usuario.getId(), StatusEmprestimo.ATIVO);
        if (ativos >= LIMITE_EMPRESTIMOS_ATIVOS) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Usuario atingiu o limite de emprestimos ativos");
        }

        // Baixa 1 exemplar do estoque disponível
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - 1);
        livroRepository.save(livro);

        LocalDate dataEmprestimo = dto.dataEmprestimo() != null
                ? dto.dataEmprestimo()
                : LocalDate.now();
        LocalDate dataPrevista = dataEmprestimo.plusDays(PRAZO_PADRAO_DIAS);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setUsuario(usuario);
        emprestimo.setLivro(livro);
        emprestimo.setDataEmprestimo(dataEmprestimo);
        emprestimo.setDataPrevista(dataPrevista);
        emprestimo.setStatus(StatusEmprestimo.ATIVO);
        emprestimo.setValorMulta(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));

        return paraResponse(emprestimoRepository.save(emprestimo));
    }

    @Transactional(readOnly = true)
    public List<EmprestimoResponseDTO> listar(Long usuarioId) {
        List<Emprestimo> emprestimos;
        if (usuarioId != null) {
            if (!usuarioRepository.existsById(usuarioId)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario nao encontrado");
            }
            emprestimos = emprestimoRepository.findByUsuarioId(usuarioId);
        } else {
            emprestimos = emprestimoRepository.findAll();
        }
        return emprestimos.stream().map(this::paraResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmprestimoResponseDTO buscarPorId(Long id) {
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Emprestimo nao encontrado"));
        return paraResponse(emprestimo);
    }

    @Transactional
    public EmprestimoResponseDTO devolver(Long id, DevolucaoDTO dto) {
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Emprestimo nao encontrado"));

        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Emprestimo ja foi devolvido");
        }

        LocalDate dataDevolucao = (dto != null && dto.dataDevolucao() != null)
                ? dto.dataDevolucao()
                : LocalDate.now();

        if (dataDevolucao.isBefore(emprestimo.getDataEmprestimo())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Data de devolucao nao pode ser anterior a data do emprestimo");
        }

        long diasAtraso = Math.max(
                0, ChronoUnit.DAYS.between(emprestimo.getDataPrevista(), dataDevolucao));
        BigDecimal valorMulta = MULTA_DIARIA_PADRAO
                .multiply(BigDecimal.valueOf(diasAtraso))
                .setScale(2, RoundingMode.HALF_UP);

        emprestimo.setDataDevolucao(dataDevolucao);
        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.setValorMulta(valorMulta);

        // Repõe 1 exemplar no estoque disponível
        Livro livro = emprestimo.getLivro();
        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() + 1);
        livroRepository.save(livro);

        return paraResponse(emprestimoRepository.save(emprestimo));
    }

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
```

#### EmprestimoController (rotas)

**Onde fica:** `src/main/java/br/com/biblioteca/controller/EmprestimoController.java`

| Método | Endereço | Operação | Respostas |
|---|---|---|---|
| POST | `/emprestimos` | Registrar empréstimo | 201; 400 dados inválidos; 404 usuário/livro inexistente; 409 sem estoque ou limite |
| GET | `/emprestimos` | Listar todos ou filtrar (`?usuarioId=1`) | 200; 404 se `usuarioId` não existir |
| GET | `/emprestimos/{id}` | Buscar empréstimo por id | 200; 404 se não existir |
| PATCH | `/emprestimos/{id}/devolucao` | Devolver livro (corpo JSON opcional) | 200; 400 data inválida; 404 não existe; 409 já devolvido |

```java
package br.com.biblioteca.controller;

import br.com.biblioteca.dto.DevolucaoDTO;
import br.com.biblioteca.dto.EmprestimoDTO;
import br.com.biblioteca.dto.EmprestimoResponseDTO;
import br.com.biblioteca.service.EmprestimoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    public EmprestimoController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @PostMapping                          // POST /emprestimos
    @ResponseStatus(HttpStatus.CREATED)   // Sucesso = 201
    public EmprestimoResponseDTO criar(@Valid @RequestBody EmprestimoDTO dto) {
        return emprestimoService.criar(dto);
    }

    @GetMapping                           // GET /emprestimos ou /emprestimos?usuarioId=1
    public List<EmprestimoResponseDTO> listar(
            @RequestParam(required = false) Long usuarioId) {
        return emprestimoService.listar(usuarioId);
    }

    @GetMapping("/{id}")                  // GET /emprestimos/1
    public EmprestimoResponseDTO buscarPorId(@PathVariable Long id) {
        return emprestimoService.buscarPorId(id);
    }

    @PatchMapping("/{id}/devolucao")      // PATCH /emprestimos/1/devolucao
    public EmprestimoResponseDTO devolver(
            @PathVariable Long id,
            @RequestBody(required = false) DevolucaoDTO dto) {
        return emprestimoService.devolver(id, dto);
    }
}
```

#### Estrutura e execução

```text
src/main/java/br/com/biblioteca/
├── controller/  StatusController, GeneroController, UsuarioController, LivroController, EmprestimoController
├── dto/         GeneroDTO, GeneroResponseDTO, GeneroArvoreDTO,
│                UsuarioDTO, UsuarioResponseDTO, LivroDTO, LivroResponseDTO,
│                EmprestimoDTO, DevolucaoDTO, EmprestimoResponseDTO
├── model/       Usuario, TipoUsuario, Genero, Livro, Emprestimo, StatusEmprestimo
├── repository/  UsuarioRepository, GeneroRepository, LivroRepository, EmprestimoRepository
└── service/     GeneroService, UsuarioService, LivroService, EmprestimoService

src/test/java/br/com/biblioteca/
├── BibliotecaApplicationTests.java
├── LivroFluxoTest.java
└── EmprestimoFluxoTest.java
```

> Nos testes automatizados, `LivroFluxoTest` e `EmprestimoFluxoTest` usam bancos H2 em memória isolados via `@TestPropertySource` (`bibliotech_livros` e `bibliotech_emprestimos`, com `ddl-auto=create-drop`). Assim os dois fluxos podem rodar na mesma execução do Maven sem misturar IDs nem alterar o `application.properties` principal.

1. Pare o servidor (`Ctrl + C`), se estiver rodando.
2. `.\mvnw.cmd clean test` → resultado obtido: `BUILD SUCCESS`, `Tests run: 3, Failures: 0, Errors: 0` (`BibliotecaApplicationTests`, `LivroFluxoTest` e `EmprestimoFluxoTest`).
3. Para testar manualmente no Insomnia, suba a API com `.\mvnw.cmd spring-boot:run`.

#### Testes (E1 a E11 e regras extras)

Na coleção `insomnia/BiblioTech-Insomnia.json`, pasta **"Etapa 1.8 - Emprestimos"** (considere T1, T2, U1, U2, L1 e L2 executados antes para que existam usuário `1` e livro `1`), e também automatizados de ponta a ponta em `src/test/java/br/com/biblioteca/EmprestimoFluxoTest.java`.

| Teste | Requisição | Esperado | Obtido |
|---|---|---|---|
| E1 | POST /emprestimos, Ana + Clean Code (`2026-11-01`) | 201 | 201, id 1, prevista `2026-11-15`, `ATIVO` |
| E2 | GET /livros/1 | 200 | 200, `quantidadeDisponivel: 4` |
| E3 | GET /emprestimos | 200 | 200, 1 empréstimo |
| E4 | GET /emprestimos?usuarioId=1 | 200 | 200, histórico da Ana |
| E5 | PATCH /emprestimos/1/devolucao (`2026-11-19`, 4 dias atraso) | 200 | 200, `DEVOLVIDO`, `diasAtraso: 4`, `valorMulta: 8.00` |
| E6 | GET /livros/1 | 200 | 200, `quantidadeDisponivel: 5` |
| E7 | PATCH /emprestimos/1/devolucao (devolver de novo) | 409 | 409 Conflict |
| E8 | POST /emprestimos, `usuarioId: 999` | 404 | 404 Not Found |
| E9 | POST /emprestimos, `livroId: 999` | 404 | 404 Not Found |
| E10 | POST /emprestimos, `{}` | 400 | 400 Bad Request |
| E11 | PATCH /emprestimos/999/devolucao | 404 | 404 Not Found |

Além de E1 a E11, o `EmprestimoFluxoTest` valida quatro regras extras de negócio:
- **Devolução no prazo:** multa `0.00` e `diasAtraso: 0`.
- **Data de devolução anterior ao empréstimo:** `400 Bad Request`.
- **Estoque zerado:** tentar emprestar livro com `quantidadeDisponivel == 0` retorna `409 Conflict`.
- **Limite de 3 empréstimos ativos:** o 4º empréstimo ativo do mesmo usuário retorna `409 Conflict`; ao devolver 1 empréstimo (inclusive sem corpo JSON), o usuário volta a poder emprestar.

**E1: realizar empréstimo** (`POST http://localhost:8081/emprestimos`)

```json
{
  "usuarioId": 1,
  "livroId": 1,
  "dataEmprestimo": "2026-11-01"
}
```

Resposta obtida (201 Created):

```json
{
  "id": 1,
  "usuarioId": 1,
  "usuarioNome": "Ana Silva",
  "usuarioTipo": "ESTUDANTE",
  "livroId": 1,
  "livroTitulo": "Clean Code",
  "dataEmprestimo": "2026-11-01",
  "dataPrevista": "2026-11-15",
  "dataDevolucao": null,
  "status": "ATIVO",
  "diasAtraso": 0,
  "valorMulta": 0.00
}
```

**E2: conferir baixa de estoque** (`GET http://localhost:8081/livros/1`): `quantidadeTotal: 5` e `quantidadeDisponivel: 4`.

**E5: devolver com 4 dias de atraso** (`PATCH http://localhost:8081/emprestimos/1/devolucao`)

```json
{
  "dataDevolucao": "2026-11-19"
}
```

Resposta obtida (200 OK):

```json
{
  "id": 1,
  "usuarioId": 1,
  "usuarioNome": "Ana Silva",
  "usuarioTipo": "ESTUDANTE",
  "livroId": 1,
  "livroTitulo": "Clean Code",
  "dataEmprestimo": "2026-11-01",
  "dataPrevista": "2026-11-15",
  "dataDevolucao": "2026-11-19",
  "status": "DEVOLVIDO",
  "diasAtraso": 4,
  "valorMulta": 8.00
}
```

**E6: conferir reposição de estoque** (`GET http://localhost:8081/livros/1`): `quantidadeDisponivel` voltou para `5`.

#### Preparação para os padrões GoF (Aulas 10 e 11)

Hoje o `EmprestimoService` concentra três valores fixos que justificam exatamente os padrões pedidos na AV2:

| Constante provisória no Service | Limitação atual | Padrão GoF que substitui |
|---|---|---|
| `PRAZO_PADRAO_DIAS = 14` | Mesmo prazo fixo, espalhado em constante local | **Singleton** (`config/`) centraliza os parâmetros; **Factory** (`factory/`) define prazo por assinatura (`ESTUDANTE` vs `PROFESSOR`) |
| `LIMITE_EMPRESTIMOS_ATIVOS = 3` | Mesmo teto para estudante e professor | **Singleton** + **Factory** (assinatura de estudante vs professor) |
| `MULTA_DIARIA_PADRAO = 2.00` | Um único cálculo igual para todos os usuários | **Strategy** (`strategy/`) escolhe a estratégia de multa conforme `TipoUsuario` |

**Checklist da Etapa 1.8:**

| Item | Situação |
|---|---|
| EmprestimoDTO, DevolucaoDTO e EmprestimoResponseDTO criados | OK |
| EmprestimoService criado (regras de estoque, limite, prazo e multa) | OK |
| EmprestimoController criado (POST, GET, GET /{id}, PATCH devolucao) | OK |
| EmprestimoFluxoTest criado e testes isolados via `@TestPropertySource` | OK |
| Coleção Insomnia atualizada com pasta "Etapa 1.8 - Emprestimos" (E1 a E11) | OK |
| Compilação e testes (`BUILD SUCCESS`, 3 testes passando) | OK |

**Próxima etapa (1.9):** padrão GoF **Singleton** no pacote `config/` (centralizando prazos, limites e valores de multa da biblioteca), seguido por **Factory**, **Strategy** e `@RestControllerAdvice`.

### 4.16 Etapa 1.9: padrão GoF Singleton (configuração do sistema)

**Aula de referência:** **Aula 10** (Padrões GoF: Singleton e Factory — Passo 1 `ConfiguracoesFeiraViva` e Passo 2 "Prova da instância única" com `GET /debug/instancias`; testes em `testes-aula-10.html`, T1).
**Quem apresenta:** Felipe (Singleton + Factory).

**Requisito da AV2 (Opção B):** *Singleton — configuração do sistema (prazos, limites).*

**O problema que o Singleton resolve:** até a Etapa 1.8, o prazo de devolução (14 dias), o limite de empréstimos ativos (3) e a multa diária (R$ 2,00) eram constantes soltas dentro do `EmprestimoService`. Agora esses parâmetros ficam em **um único objeto de configuração**, criado uma vez só e compartilhado por toda a aplicação.

**Singleton GoF clássico x Singleton no Spring (ponto-chave da Aula 10):**

| | GoF clássico | No Spring (o que usamos) |
|---|---|---|
| Como garante 1 instância | Construtor `private` + `getInstance()` estático | O container cria o bean com escopo **singleton** (padrão de `@Component`) |
| Quem controla a vida do objeto | A própria classe | O container do Spring |
| Injeção de dependência / testes | Perde (acesso estático global) | Mantém (injeção pelo construtor) |
| Cuidado | Concorrência no `getInstance()` | Bean compartilhado deve ser **imutável** (só `final` e getters) |

```java
// Só para comparação (NÃO usamos no projeto): Singleton GoF "na mão"
public class ConfiguracaoManual {
    private static ConfiguracaoManual instancia;          // guarda a única instância
    private ConfiguracaoManual() { }                       // ninguém cria por fora
    public static synchronized ConfiguracaoManual getInstance() {
        if (instancia == null) instancia = new ConfiguracaoManual();   // cria só na 1ª vez
        return instancia;
    }
}
```

```text
                 Container do Spring (cria 1 vez só)
                 ┌───────────────────────────────┐
                 │  ConfiguracoesBiblioteca      │  prazo 14 · limite 3 · multa 2.00
                 │  identityHashCode = 1876130199│
                 └──────────────┬────────────────┘
                 mesma instância│injetada em
              ┌─────────────────┴──────────────────┐
              ▼                                    ▼
      EmprestimoService                     DebugController
  (usa prazo, limite e multa)     GET /debug/instancias  → compara os hashes
                                  GET /debug/configuracoes → mostra os valores
```

#### Passo 1: ConfiguracoesBiblioteca (o Singleton)

Arquivo `src/main/java/br/com/biblioteca/config/ConfiguracoesBiblioteca.java`:

```java
// Pacote config: configurações centrais do sistema (padrão GoF Singleton, Aula 10).
package br.com.biblioteca.config;

import jakarta.annotation.PostConstruct;      // Roda um método logo depois que o Spring cria o objeto
import org.slf4j.Logger;                      // Log no console
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;                  // Tipo certo para dinheiro

@Component   // Escopo padrão do Spring: SINGLETON (1 instância por container)
public class ConfiguracoesBiblioteca {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracoesBiblioteca.class);

    // Valores fixos e imutáveis (final): ninguém consegue alterar depois de criado
    private final String nomeBiblioteca = "BiblioTech";
    private final String moeda = "BRL";
    private final int prazoPadraoDias = 14;                              // dias para devolver
    private final int limiteEmprestimosAtivos = 3;                       // máximo de livros com o usuário
    private final BigDecimal multaDiariaPadrao = new BigDecimal("2.00"); // R$ por dia de atraso

    // Executa uma única vez, quando o Spring cria o bean: o log aparece UMA vez no console
    @PostConstruct
    void logInstancia() {
        log.info("ConfiguracoesBiblioteca criada: identityHashCode={}", System.identityHashCode(this));
    }

    // Apenas getters (sem setters = imutável)
    public String getNomeBiblioteca() { return nomeBiblioteca; }
    public String getMoeda() { return moeda; }
    public int getPrazoPadraoDias() { return prazoPadraoDias; }
    public int getLimiteEmprestimosAtivos() { return limiteEmprestimosAtivos; }
    public BigDecimal getMultaDiariaPadrao() { return multaDiariaPadrao; }
}
```

#### Passo 2: EmprestimoService passa a usar o Singleton

As três constantes (`PRAZO_PADRAO_DIAS`, `LIMITE_EMPRESTIMOS_ATIVOS`, `MULTA_DIARIA_PADRAO`) foram **removidas** e o service recebe a configuração por injeção. As regras continuam iguais; só a origem dos valores mudou.

```java
    // Singleton de configuração (Aula 10): substitui as antigas constantes
    private final ConfiguracoesBiblioteca configuracoes;

    // Injeção de dependência pelo construtor (repositories + configuração única)
    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            UsuarioRepository usuarioRepository,
            LivroRepository livroRepository,
            ConfiguracoesBiblioteca configuracoes) {
        this.emprestimoRepository = emprestimoRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroRepository = livroRepository;
        this.configuracoes = configuracoes;
    }

    // Diagnóstico didático (Aula 10, Passo 2): "endereço" do objeto que ESTE service recebeu
    public long identityHashCodeConfiguracoes() {
        return System.identityHashCode(configuracoes);
    }

    // Antes → depois, dentro das regras:
    // ativos >= LIMITE_EMPRESTIMOS_ATIVOS          → ativos >= configuracoes.getLimiteEmprestimosAtivos()
    // dataEmprestimo.plusDays(PRAZO_PADRAO_DIAS)   → dataEmprestimo.plusDays(configuracoes.getPrazoPadraoDias())
    // MULTA_DIARIA_PADRAO.multiply(diasAtraso)     → configuracoes.getMultaDiariaPadrao().multiply(diasAtraso)
```

#### Passo 3: DebugController (prova da instância única)

Arquivo `src/main/java/br/com/biblioteca/controller/DebugController.java`. O mesmo bean é injetado em **dois lugares** (no controller e no `EmprestimoService`); se o `identityHashCode` for igual, é o mesmo objeto na memória. Controller didático, seria removido em produção.

```java
@RestController
@RequestMapping("/debug")
public class DebugController {

    private final ConfiguracoesBiblioteca configuracoes;    // 1º ponto de injeção
    private final EmprestimoService emprestimoService;      // contém o 2º ponto de injeção

    // O Spring entrega o MESMO bean de configuração aos dois
    public DebugController(ConfiguracoesBiblioteca configuracoes,
                           EmprestimoService emprestimoService) {
        this.configuracoes = configuracoes;
        this.emprestimoService = emprestimoService;
    }

    /** Prova da instância única (teste S1). */
    @GetMapping("/instancias")
    public Map<String, Object> instancias() {
        long hashController = System.identityHashCode(configuracoes);
        long hashService = emprestimoService.identityHashCodeConfiguracoes();

        Map<String, Object> resposta = new LinkedHashMap<>();   // mantém a ordem no JSON
        resposta.put("hashNoController", hashController);
        resposta.put("hashNoEmprestimoService", hashService);
        resposta.put("mesmaInstancia", hashController == hashService);
        resposta.put("explicacao", "Escopo padrao do Spring e singleton: 1 instancia por container");
        return resposta;
    }

    /** Mostra os parâmetros centralizados no Singleton (teste S2). */
    @GetMapping("/configuracoes")
    public Map<String, Object> configuracoes() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("nomeBiblioteca", configuracoes.getNomeBiblioteca());
        resposta.put("moeda", configuracoes.getMoeda());
        resposta.put("prazoPadraoDias", configuracoes.getPrazoPadraoDias());
        resposta.put("limiteEmprestimosAtivos", configuracoes.getLimiteEmprestimosAtivos());
        resposta.put("multaDiariaPadrao", configuracoes.getMultaDiariaPadrao());
        return resposta;
    }
}
```

#### Passo 4: teste automatizado (SingletonConfiguracoesTest)

Arquivo `src/test/java/br/com/biblioteca/SingletonConfiguracoesTest.java` (banco H2 isolado `bibliotech_singleton`):

```java
@Test
void containerDeveEntregarSempreAMesmaInstancia() {
    // Pede o bean duas vezes ao container do Spring
    ConfiguracoesBiblioteca primeira = applicationContext.getBean(ConfiguracoesBiblioteca.class);
    ConfiguracoesBiblioteca segunda = applicationContext.getBean(ConfiguracoesBiblioteca.class);
    assertSame(primeira, segunda);   // mesmo objeto na memória, não apenas "iguais"
}

@Test
void rotasDeDebugDevemProvarSingletonEMostrarConfiguracoes() throws Exception {
    // S1: GET /debug/instancias → mesmaInstancia: true
    // S2: GET /debug/configuracoes → BiblioTech, 14 dias, limite 3, multa 2.00
}
```

#### Estrutura e execução

```text
src/main/java/br/com/biblioteca/
├── config/      ConfiguracoesBiblioteca          ← NOVO (Singleton)
├── controller/  StatusController, GeneroController, UsuarioController, LivroController,
│                EmprestimoController, DebugController   ← NOVO
└── service/     EmprestimoService                ← usa o Singleton (constantes removidas)

src/test/java/br/com/biblioteca/
└── SingletonConfiguracoesTest.java               ← NOVO
```

1. `.\mvnw.cmd clean test` → resultado obtido: `BUILD SUCCESS`, `Tests run: 5, Failures: 0, Errors: 0` (`BibliotecaApplicationTests`, `LivroFluxoTest`, `EmprestimoFluxoTest` e os 2 de `SingletonConfiguracoesTest`). O `EmprestimoFluxoTest` continuar passando prova que o refactor não mudou nenhuma regra.
2. `.\mvnw.cmd spring-boot:run` → no console aparece **uma única vez**: `ConfiguracoesBiblioteca criada: identityHashCode=1876130199`.

#### Testes (S1 e S2)

Pasta **"Etapa 1.9 - Singleton (Aula 10)"** na coleção `insomnia/BiblioTech-Insomnia.json`. A coleção inteira (T0 a S2) foi executada de novo contra o servidor, e todos os resultados bateram com o esperado (E5 continua com multa `8.00`, agora vinda do Singleton).

| Teste | Requisição | Esperado | Obtido |
|---|---|---|---|
| S1 | GET /debug/instancias | 200, `mesmaInstancia: true` | 200, hashes iguais (`1876130199`), `true` |
| S2 | GET /debug/configuracoes | 200 | 200, prazo 14, limite 3, multa 2.00 |

**S1: prova do Singleton** (`GET http://localhost:8081/debug/instancias`). Resposta obtida (200 OK):

```json
{
  "hashNoController": 1876130199,
  "hashNoEmprestimoService": 1876130199,
  "mesmaInstancia": true,
  "explicacao": "Escopo padrao do Spring e singleton: 1 instancia por container"
}
```

> O número do hash muda a cada vez que o servidor sobe; o que importa é que os dois sejam **iguais** entre si e iguais ao do log de inicialização.

**S2: configurações centralizadas** (`GET http://localhost:8081/debug/configuracoes`). Resposta obtida (200 OK):

```json
{
  "nomeBiblioteca": "BiblioTech",
  "moeda": "BRL",
  "prazoPadraoDias": 14,
  "limiteEmprestimosAtivos": 3,
  "multaDiariaPadrao": 2.00
}
```

**Erros comuns (da Aula 10):**

| Sintoma | Causa provável |
|---|---|
| S1 com `mesmaInstancia: false` | `@Scope("prototype")` colocado por engano no componente |
| Valores diferentes entre requisições | Bean com setters / estado mutável (quebra a regra de ouro) |
| Erro ao subir: bean não encontrado | Classe fora de `br.com.biblioteca` ou sem `@Component` |

**Roteiro de fala (Felipe, ~1 min):** "Antes, prazo, limite e multa eram constantes espalhadas no service. Aplicamos o Singleton: uma classe de configuração única. No Spring não escrevemos `getInstance()`: o próprio container cria um bean singleton e injeta a mesma instância em todo lugar. Provamos isso no `/debug/instancias`: o hash do controller e do service é o mesmo. E deixamos o objeto imutável, porque ele é compartilhado por todas as requisições."

**Checklist da Etapa 1.9:**

| Item | Situação |
|---|---|
| `ConfiguracoesBiblioteca` criado em `config/` (imutável, `@Component`) | OK |
| Constantes removidas do `EmprestimoService` (usa o Singleton) | OK |
| `DebugController` com `/debug/instancias` e `/debug/configuracoes` | OK |
| `SingletonConfiguracoesTest` (2 testes) | OK |
| Coleção Insomnia com pasta "Etapa 1.9 - Singleton (Aula 10)" | OK |
| Compilação e testes (`BUILD SUCCESS`, 5 testes passando) | OK |

**Próxima etapa (1.10):** padrão GoF **Factory** (Aula 10, Passos 3 a 5) — `AssinaturaFactory` criando a assinatura de **estudante** ou **professor**, cada uma com prazo e limite próprios, a partir dos valores-base deste Singleton.

### 4.17 Etapa 1.10: padrão GoF Factory (tipos de assinatura)

**Aula de referência:** **Aula 10** (Padrões GoF: Singleton e Factory — Passo 3 "Hierarquia Cupom (o produto da fábrica)", Passo 4 `CupomFactory` com `switch` do Java 21 e Passo 5 "Cupom no carrinho"; testes em `testes-aula-10.html`, T3 a T7, incluindo o 404 de "Cupom inválido").
**Quem apresenta:** Felipe (Singleton + Factory).

**Requisito da AV2 (Opção B):** *Factory — criação de tipos de assinatura (estudante, professor).*

**Correspondência com a aula (Feira Viva → BiblioTech):**

| Aula 10 (Feira Viva) | BiblioTech |
|---|---|
| `Cupom` (classe abstrata) | `Assinatura` (classe abstrata) |
| `CupomPercentual`, `CupomFixo` | `AssinaturaEstudante`, `AssinaturaProfessor` |
| `calcularDesconto(subtotal)` (polimórfico) | `getPrazoDias()` e `getLimiteEmprestimosAtivos()` (polimórficos) |
| `CupomFactory.criar(codigo)` | `AssinaturaFactory.criar(tipo)` |
| Cupom aplicado no `CarrinhoService` | Assinatura usada no `EmprestimoService` |
| Código inválido → 404 "Cupom inválido" | Tipo inválido → 404 "Assinatura invalida" |
| Persistimos só o código do cupom | Persistimos só o `tipo` do usuário (assinatura não vira tabela) |

**Regras de cada assinatura** (valores-base vêm do Singleton da Etapa 1.9):

| Assinatura | Prazo | Limite de empréstimos ativos | Como é calculado |
|---|---|---|---|
| `AssinaturaEstudante` | 14 dias | 3 livros | Valores-padrão do Singleton |
| `AssinaturaProfessor` | 28 dias | 5 livros | Prazo em dobro (14 × 2) e +2 livros (3 + 2) |

```text
EmprestimoService                       AssinaturaFactory  ◄── lê prazo 14 / limite 3 do
  │ "quero a assinatura do usuário"      (switch Java 21)        Singleton ConfiguracoesBiblioteca
  │ assinaturaFactory.criar(ESTUDANTE) ──┤
  │                                      ├─ ESTUDANTE → new AssinaturaEstudante(14, 3)
  │                                      └─ PROFESSOR → new AssinaturaProfessor(14, 3) → 28 / 5
  ▼
Assinatura (abstrata)  ◄── o service só conhece o tipo abstrato
  ├── getPrazoDias()               → dataPrevista = dataEmprestimo + prazo
  └── getLimiteEmprestimosAtivos() → ativos >= limite? 409
```

#### Passo 1: hierarquia Assinatura (o "produto" da fábrica)

Subpacote `src/main/java/br/com/biblioteca/model/assinatura/`.

```java
// Assinatura.java — PRODUTO ABSTRATO: o que toda assinatura tem em comum
public abstract class Assinatura {

    private final TipoUsuario tipo;      // a qual tipo de usuário pertence
    private final String descricao;      // texto amigável para a API

    // protected: só as subclasses chamam (via super(...))
    protected Assinatura(TipoUsuario tipo, String descricao) {
        this.tipo = tipo;
        this.descricao = descricao;
    }

    public TipoUsuario getTipo() { return tipo; }
    public String getDescricao() { return descricao; }

    /** Quantos dias o usuário tem para devolver. Cada subclasse define o seu. */
    public abstract int getPrazoDias();

    /** Quantos empréstimos ATIVOS pode ter ao mesmo tempo. Cada subclasse define o seu. */
    public abstract int getLimiteEmprestimosAtivos();
}
```

```java
// AssinaturaEstudante.java — PRODUTO CONCRETO 1: usa os valores-padrão do Singleton
public class AssinaturaEstudante extends Assinatura {

    private final int prazoDias;
    private final int limiteEmprestimosAtivos;

    public AssinaturaEstudante(int prazoPadraoDias, int limitePadrao) {
        super(TipoUsuario.ESTUDANTE, "Assinatura Estudante: prazo e limite padrao");
        this.prazoDias = prazoPadraoDias;            // 14 dias
        this.limiteEmprestimosAtivos = limitePadrao; // 3 livros
    }

    @Override public int getPrazoDias() { return prazoDias; }
    @Override public int getLimiteEmprestimosAtivos() { return limiteEmprestimosAtivos; }
}
```

```java
// AssinaturaProfessor.java — PRODUTO CONCRETO 2: prazo em dobro e +2 livros
public class AssinaturaProfessor extends Assinatura {

    private static final int MULTIPLICADOR_PRAZO = 2;   // prazo em dobro
    private static final int LIVROS_EXTRAS = 2;         // 2 livros a mais que o padrão

    private final int prazoDias;
    private final int limiteEmprestimosAtivos;

    public AssinaturaProfessor(int prazoPadraoDias, int limitePadrao) {
        super(TipoUsuario.PROFESSOR, "Assinatura Professor: prazo em dobro e +2 livros");
        this.prazoDias = prazoPadraoDias * MULTIPLICADOR_PRAZO;      // 28 dias
        this.limiteEmprestimosAtivos = limitePadrao + LIVROS_EXTRAS; // 5 livros
    }

    @Override public int getPrazoDias() { return prazoDias; }
    @Override public int getLimiteEmprestimosAtivos() { return limiteEmprestimosAtivos; }
}
```

#### Passo 2: AssinaturaFactory (a fábrica)

Arquivo `src/main/java/br/com/biblioteca/factory/AssinaturaFactory.java`. É o **único** lugar do sistema que faz `new AssinaturaEstudante(...)` / `new AssinaturaProfessor(...)`. Novo tipo de assinatura = mudança só aqui.

```java
@Component   // Também é um bean singleton do Spring (fábrica sem estado)
public class AssinaturaFactory {

    private final ConfiguracoesBiblioteca configuracoes;   // Singleton com os valores-base

    public AssinaturaFactory(ConfiguracoesBiblioteca configuracoes) {
        this.configuracoes = configuracoes;
    }

    /** Cria a assinatura a partir do tipo do usuário (usado no empréstimo). */
    public Assinatura criar(TipoUsuario tipo) {
        if (tipo == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo de usuario obrigatorio");
        }

        int prazoBase = configuracoes.getPrazoPadraoDias();          // 14
        int limiteBase = configuracoes.getLimiteEmprestimosAtivos(); // 3

        // Java 21: switch em expressão, sem fall-through e exaustivo (todos os valores do enum)
        return switch (tipo) {
            case ESTUDANTE -> new AssinaturaEstudante(prazoBase, limiteBase);
            case PROFESSOR -> new AssinaturaProfessor(prazoBase, limiteBase);
        };
    }

    /** Versão para texto vindo da URL (GET /assinaturas/{tipo}); tipo desconhecido → 404. */
    public Assinatura criar(String tipo) {
        String normalizado = tipo == null ? "" : tipo.trim().toUpperCase(Locale.ROOT);
        try {
            return criar(TipoUsuario.valueOf(normalizado));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assinatura invalida: " + tipo);
        }
    }
}
```

#### Passo 3: assinatura no empréstimo (EmprestimoService)

O service injeta a fábrica e passa a usar o **prazo** e o **limite da assinatura** do usuário. Ele só conhece o tipo abstrato `Assinatura`, sem saber qual classe concreta veio (polimorfismo). A multa diária continua vindo do Singleton (será trocada pela Strategy na próxima etapa).

```java
    // Factory (Aula 10): cria a assinatura certa (estudante/professor) com prazo e limite próprios
    private final AssinaturaFactory assinaturaFactory;

    // ... dentro de criar(EmprestimoDTO dto):

        // 4. A Factory cria a assinatura do usuário conforme o tipo dele (ESTUDANTE/PROFESSOR)
        Assinatura assinatura = assinaturaFactory.criar(usuario.getTipo());

        // 5. Regra de limite: máximo de empréstimos ativos DA ASSINATURA
        long ativos = emprestimoRepository.countByUsuarioIdAndStatus(
                usuario.getId(), StatusEmprestimo.ATIVO);
        if (ativos >= assinatura.getLimiteEmprestimosAtivos()) {   // 3 (estudante) ou 5 (professor)
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Usuario atingiu o limite de emprestimos ativos da assinatura");
        }

        // 7. Data prevista de devolução conforme a assinatura
        LocalDate dataPrevista = dataEmprestimo.plusDays(assinatura.getPrazoDias());   // 14 ou 28
```

#### Passo 4: AssinaturaResponseDTO e AssinaturaController

```java
// dto/AssinaturaResponseDTO.java — saída do GET /assinaturas
public record AssinaturaResponseDTO(
        TipoUsuario tipo,                // ESTUDANTE ou PROFESSOR
        String descricao,                // texto explicando o plano
        String classeCriada,             // classe concreta que a Factory instanciou
        int prazoDias,                   // dias para devolver
        int limiteEmprestimosAtivos      // máximo de livros ao mesmo tempo
) {
    /** Converte a Assinatura (criada pela Factory) neste DTO. */
    public static AssinaturaResponseDTO de(Assinatura assinatura) {
        return new AssinaturaResponseDTO(
                assinatura.getTipo(),
                assinatura.getDescricao(),
                assinatura.getClass().getSimpleName(),   // prova do polimorfismo na demonstração
                assinatura.getPrazoDias(),
                assinatura.getLimiteEmprestimosAtivos());
    }
}
```

```java
// controller/AssinaturaController.java — mostra o que a fábrica cria
@RestController
@RequestMapping("/assinaturas")
public class AssinaturaController {

    private final AssinaturaFactory assinaturaFactory;

    public AssinaturaController(AssinaturaFactory assinaturaFactory) {
        this.assinaturaFactory = assinaturaFactory;
    }

    // GET /assinaturas → para cada tipo do enum, pede a assinatura à fábrica
    @GetMapping
    public List<AssinaturaResponseDTO> listar() {
        return Arrays.stream(TipoUsuario.values())
                .map(assinaturaFactory::criar)
                .map(AssinaturaResponseDTO::de)
                .toList();
    }

    // GET /assinaturas/{tipo} → uma só (aceita maiúsculas/minúsculas); inválido → 404
    @GetMapping("/{tipo}")
    public AssinaturaResponseDTO buscar(@PathVariable String tipo) {
        return AssinaturaResponseDTO.de(assinaturaFactory.criar(tipo));
    }
}
```

#### Passo 5: teste automatizado (AssinaturaFactoryTest)

Arquivo `src/test/java/br/com/biblioteca/AssinaturaFactoryTest.java` (banco H2 isolado `bibliotech_factory`):
- **Unitário:** a fábrica devolve `AssinaturaEstudante` (14 / 3) e `AssinaturaProfessor` (28 / 5), conferido com `assertInstanceOf`.
- **Rotas:** F1 a F4 (lista, estudante, professor em minúsculas, `ALUNO` → 404).
- **Fluxo:** professor pega livro em `2026-11-01` → `dataPrevista: 2026-11-29`; consegue **5** empréstimos ativos e o **6º** recebe `409 Conflict`.

#### Estrutura e execução

```text
src/main/java/br/com/biblioteca/
├── config/      ConfiguracoesBiblioteca (Singleton, valores-base)
├── factory/     AssinaturaFactory                         ← NOVO
├── model/assinatura/
│                Assinatura (abstrata), AssinaturaEstudante, AssinaturaProfessor   ← NOVO
├── dto/         AssinaturaResponseDTO                     ← NOVO
├── controller/  AssinaturaController                      ← NOVO
└── service/     EmprestimoService                         ← usa a Factory (prazo e limite)

src/test/java/br/com/biblioteca/
└── AssinaturaFactoryTest.java                             ← NOVO
```

1. `.\mvnw.cmd clean test` → resultado obtido: `BUILD SUCCESS`, `Tests run: 7, Failures: 0, Errors: 0` (`AssinaturaFactoryTest` com 2, `SingletonConfiguracoesTest` com 2, `BibliotecaApplicationTests`, `LivroFluxoTest` e `EmprestimoFluxoTest`). O fluxo de empréstimos do estudante continua idêntico (14 dias, limite 3).
2. `.\mvnw.cmd spring-boot:run` e rodar a coleção no Insomnia.

#### Testes (F1 a F8)

Pasta **"Etapa 1.10 - Factory (Aula 10)"** na coleção `insomnia/BiblioTech-Insomnia.json`. Considere executadas antes as pastas anteriores (Ana = usuário `1` ESTUDANTE, Carlos = usuário `2` PROFESSOR, Clean Code = livro `1`, empréstimo `1` já devolvido no E5). A coleção inteira (T0 a F8, 48 requisições) foi executada contra o servidor e todos os status bateram.

| Teste | Requisição | Esperado | Obtido |
|---|---|---|---|
| F1 | GET /assinaturas | 200 | 200, `AssinaturaEstudante` (14/3) e `AssinaturaProfessor` (28/5) |
| F2 | GET /assinaturas/ESTUDANTE | 200 | 200, `prazoDias: 14`, `limiteEmprestimosAtivos: 3` |
| F3 | GET /assinaturas/professor | 200 | 200, `prazoDias: 28`, `limiteEmprestimosAtivos: 5` |
| F4 | GET /assinaturas/ALUNO | 404 | 404 Not Found |
| F5 | POST /emprestimos, Carlos (PROFESSOR), `2026-11-01` | 201 | 201, id 2, `dataPrevista: 2026-11-29` (28 dias) |
| F6 | POST /emprestimos, Ana (ESTUDANTE), `2026-11-01` | 201 | 201, id 3, `dataPrevista: 2026-11-15` (14 dias) |
| F7 | PATCH /emprestimos/2/devolucao, `2026-11-20` | 200 | 200, professor no prazo: `diasAtraso: 0`, `valorMulta: 0.00` |
| F8 | PATCH /emprestimos/3/devolucao, `2026-11-20` | 200 | 200, estudante atrasado: `diasAtraso: 5`, `valorMulta: 10.00` |

> F7 e F8 são a melhor cena para a demonstração: **mesmo livro, mesma data de retirada e mesma data de devolução**, mas o professor está dentro do prazo e o estudante paga multa, só porque a Factory criou assinaturas diferentes.

**F3: assinatura do professor** (`GET http://localhost:8081/assinaturas/professor`). Resposta obtida (200 OK):

```json
{
  "tipo": "PROFESSOR",
  "descricao": "Assinatura Professor: prazo em dobro e +2 livros",
  "classeCriada": "AssinaturaProfessor",
  "prazoDias": 28,
  "limiteEmprestimosAtivos": 5
}
```

**F5: empréstimo do professor** (`POST http://localhost:8081/emprestimos`)

```json
{
  "usuarioId": 2,
  "livroId": 1,
  "dataEmprestimo": "2026-11-01"
}
```

Resposta obtida (201 Created):

```json
{
  "id": 2,
  "usuarioId": 2,
  "usuarioNome": "Carlos Oliveira",
  "usuarioTipo": "PROFESSOR",
  "livroId": 1,
  "livroTitulo": "Clean Code",
  "dataEmprestimo": "2026-11-01",
  "dataPrevista": "2026-11-29",
  "dataDevolucao": null,
  "status": "ATIVO",
  "diasAtraso": 0,
  "valorMulta": 0.00
}
```

**F8: devolução da estudante com atraso** (`PATCH http://localhost:8081/emprestimos/3/devolucao`, corpo `{"dataDevolucao": "2026-11-20"}`). Resposta obtida (200 OK): `"dataPrevista": "2026-11-15"`, `"status": "DEVOLVIDO"`, `"diasAtraso": 5`, `"valorMulta": 10.00`.

**Erros comuns:**

| Sintoma | Causa provável |
|---|---|
| F4 retornando 400 ou 500 | `valueOf` sem `try/catch` → `IllegalArgumentException` não vira 404 |
| Professor com prazo de 14 dias | `EmprestimoService` ainda usando `configuracoes.getPrazoPadraoDias()` em vez da assinatura |
| Erro de compilação no `switch` | Faltou tratar algum valor do enum (o `switch` em expressão precisa ser exaustivo) |
| `new AssinaturaProfessor(...)` espalhado no código | Quebra o padrão: só a fábrica deve instanciar |

**Roteiro de fala (Felipe, ~1 min):** "O requisito pede tipos de assinatura de estudante e professor. Criamos uma classe abstrata `Assinatura` com duas filhas, e só a `AssinaturaFactory` decide qual instanciar, usando um `switch` do Java 21 sobre o tipo do usuário. O service de empréstimo pede a assinatura à fábrica e usa o prazo e o limite dela, sem saber qual classe veio. A fábrica lê os valores-base do Singleton: estudante fica com 14 dias e 3 livros, professor com o dobro do prazo e 2 livros a mais. Para criar uma nova assinatura, só mexemos na fábrica."

**Checklist da Etapa 1.10:**

| Item | Situação |
|---|---|
| Hierarquia `Assinatura` (abstrata) + `AssinaturaEstudante` + `AssinaturaProfessor` | OK |
| `AssinaturaFactory` em `factory/` (switch Java 21, 404 para tipo inválido) | OK |
| `EmprestimoService` usa prazo e limite da assinatura | OK |
| `AssinaturaResponseDTO` e `AssinaturaController` (`/assinaturas`) | OK |
| `AssinaturaFactoryTest` (2 testes) | OK |
| Coleção Insomnia com pasta "Etapa 1.10 - Factory (Aula 10)" (F1 a F8) | OK |
| Compilação e testes (`BUILD SUCCESS`, 7 testes passando) | OK |

**Próxima etapa (1.11):** padrão GoF **Strategy** (Aula 11) — cálculo de multa por tipo de usuário (`MultaStrategy` com uma estratégia para estudante e outra para professor), substituindo a multa diária fixa que ainda vem do Singleton.

### 4.18 Etapa 1.11: padrão GoF Strategy (multa por tipo de usuário)

**Aula de referência:** **Aula 11** (Padrões GoF: Composite e Strategy — Passo 3 "Strategy: a família de fretes" com interface `StrategyFrete`, beans `@Component("PADRAO")`/`("FIXO")`/`("RETIRADA")` e o contexto `CalculadoraFrete` com `Map<String, StrategyFrete>` injetado; Passo 4 "Ligar a estratégia ao carrinho e ao pedido"; testes em `testes-aula-11.html`, T3 a T7, incluindo o 404 de "Estratégia inválida").
**Quem apresenta:** Haru (Composite + Strategy).

**Requisito da AV2 (Opção B):** *Strategy — cálculo de multa por tipo de usuário.*

**O problema que o Strategy resolve:** até a Etapa 1.10, toda devolução atrasada usava a mesma conta (`dias × R$ 2,00`), não importando quem era o usuário. Agora existe uma **família de algoritmos de multa**, um para cada tipo de usuário, todos atrás da mesma interface. O sistema escolhe o algoritmo **em tempo de execução**, pelo tipo do usuário, sem nenhum `if`/`switch` no service.

**Correspondência com a aula (Feira Viva → BiblioTech):**

| Aula 11 (Feira Viva) | BiblioTech |
|---|---|
| `interface StrategyFrete { calcular(subtotal) }` | `interface MultaStrategy { calcular(diasAtraso) }` |
| `@Component("PADRAO")`, `("FIXO")`, `("RETIRADA")` | `@Component("ESTUDANTE")`, `@Component("PROFESSOR")` |
| `CalculadoraFrete` com `Map<String, StrategyFrete>` | `CalculadoraMulta` com `Map<String, MultaStrategy>` |
| Estratégias leem o Singleton `ConfiguracoesFeiraViva` | Estratégias leem a multa diária do Singleton `ConfiguracoesBiblioteca` |
| R6 (frete com `if` fixo) aposentada | Multa fixa única aposentada |
| Tipo inexistente → 404 "Estratégia de frete inválida" | Tipo inexistente → 404 "Estrategia de multa invalida" |
| Frete escolhido pela estratégia salva no carrinho | Multa escolhida pelo `tipo` do usuário do empréstimo |

**Regras de cada estratégia:**

| Estratégia (bean) | Fórmula | 5 dias de atraso |
|---|---|---|
| `MultaEstudanteStrategy` (`"ESTUDANTE"`) | dias × R$ 2,00 (diária cheia do Singleton) | R$ 10,00 |
| `MultaProfessorStrategy` (`"PROFESSOR"`) | dias × R$ 1,00 (metade da diária) | R$ 5,00 |

**Strategy x Factory (não confundir, Aula 11):** a **Factory** decide **qual objeto criar** (a assinatura, com prazo e limite); a **Strategy** decide **qual comportamento executar** (o cálculo da multa). Um cria, o outro se comporta, e os dois convivem no mesmo empréstimo.

```text
PATCH /emprestimos/{id}/devolucao
        │
        ▼
EmprestimoService.devolver()
  diasAtraso = devolução − dataPrevista
  tipo = usuario.getTipo().name()  ──► "ESTUDANTE" ou "PROFESSOR"
        │
        ▼
CalculadoraMulta (contexto)
  Map<String, MultaStrategy> injetado pelo Spring:
     "ESTUDANTE" → MultaEstudanteStrategy ─► dias × 2,00
     "PROFESSOR" → MultaProfessorStrategy ─► dias × 1,00
  estrategias.get(tipo).calcular(diasAtraso)   ← sem if/switch
        │
        ▼
valorMulta gravado no empréstimo
```

#### Passo 1: a interface (a família de algoritmos)

Pacote `src/main/java/br/com/biblioteca/strategy/`.

```java
// MultaStrategy.java — contrato único para todos os cálculos de multa
public interface MultaStrategy {

    /** Calcula o valor da multa (R$) para a quantidade de dias de atraso informada. */
    BigDecimal calcular(long diasAtraso);
}
```

#### Passo 2: as duas estratégias (o nome do bean é o tipo de usuário)

```java
// MultaEstudanteStrategy.java — diária cheia
@Component("ESTUDANTE")   // nome do bean = valor do enum TipoUsuario → chave no Map
public class MultaEstudanteStrategy implements MultaStrategy {

    private final ConfiguracoesBiblioteca configuracoes;   // Singleton da Aula 10 (valor da diária)

    public MultaEstudanteStrategy(ConfiguracoesBiblioteca configuracoes) {
        this.configuracoes = configuracoes;
    }

    @Override
    public BigDecimal calcular(long diasAtraso) {
        return configuracoes.getMultaDiariaPadrao()            // R$ 2,00
                .multiply(BigDecimal.valueOf(diasAtraso))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
```

```java
// MultaProfessorStrategy.java — metade da diária
@Component("PROFESSOR")
public class MultaProfessorStrategy implements MultaStrategy {

    private static final BigDecimal FATOR_DESCONTO = new BigDecimal("0.5");   // paga 50% da diária

    private final ConfiguracoesBiblioteca configuracoes;

    public MultaProfessorStrategy(ConfiguracoesBiblioteca configuracoes) {
        this.configuracoes = configuracoes;
    }

    @Override
    public BigDecimal calcular(long diasAtraso) {
        BigDecimal diariaProfessor = configuracoes.getMultaDiariaPadrao().multiply(FATOR_DESCONTO); // R$ 1,00
        return diariaProfessor
                .multiply(BigDecimal.valueOf(diasAtraso))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
```

#### Passo 3: o contexto CalculadoraMulta (Map injetado pelo Spring)

O truque de Spring da Aula 11: ao pedir um `Map<String, MultaStrategy>` no construtor, o Spring entrega **todas** as implementações, com a chave igual ao nome do bean. Escolher a estratégia vira um `get` no mapa.

```java
@Component
public class CalculadoraMulta {

    // { "ESTUDANTE" → MultaEstudanteStrategy, "PROFESSOR" → MultaProfessorStrategy }
    private final Map<String, MultaStrategy> estrategias;   // preenchido pelo Spring

    public CalculadoraMulta(Map<String, MultaStrategy> estrategias) {
        this.estrategias = estrategias;
    }

    /** Devolve a estratégia do tipo informado; tipo sem estratégia → 404. */
    public MultaStrategy estrategiaPara(String tipo) {
        String normalizado = tipo == null ? "" : tipo.trim().toUpperCase(Locale.ROOT);   // aceita "professor"
        MultaStrategy estrategia = estrategias.get(normalizado);
        if (estrategia == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Estrategia de multa invalida: " + tipo);
        }
        return estrategia;
    }

    /** Calcula a multa usando a estratégia do tipo de usuário. Dias negativos → 400. */
    public BigDecimal calcular(String tipo, long diasAtraso) {
        if (diasAtraso < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Dias de atraso nao pode ser negativo");
        }
        return estrategiaPara(tipo).calcular(diasAtraso);   // Strategy em ação (polimorfismo)
    }
}
```

> **Open-Closed na prática:** para criar uma multa de um novo tipo (ex.: `FUNCIONARIO`), basta uma classe nova com `@Component("FUNCIONARIO")`. A `CalculadoraMulta`, o `EmprestimoService` e os controllers **não mudam**.

#### Passo 4: ligar a estratégia à devolução (EmprestimoService)

A conta fixa `MULTA_DIARIA × dias` sai do service; ele só informa o tipo do usuário e os dias de atraso.

```java
    // Strategy (Aula 11): contexto que escolhe a estratégia de multa pelo tipo do usuário
    private final CalculadoraMulta calculadoraMulta;

    // ... dentro de devolver(Long id, DevolucaoDTO dto):

        // Calcula dias de atraso (0 se devolveu no prazo ou antes)
        long diasAtraso = Math.max(
                0, ChronoUnit.DAYS.between(emprestimo.getDataPrevista(), dataDevolucao));

        // Strategy em ação: a estratégia é escolhida pelo tipo do usuário (sem if/switch aqui)
        String tipoUsuario = emprestimo.getUsuario().getTipo().name();   // "ESTUDANTE" ou "PROFESSOR"
        BigDecimal valorMulta = calculadoraMulta.calcular(tipoUsuario, diasAtraso);
```

#### Passo 5: simulação para a demonstração (MultaSimulacaoDTO e MultaController)

```java
// dto/MultaSimulacaoDTO.java — saída do GET /multas/simular
public record MultaSimulacaoDTO(
        String tipo,                 // tipo de usuário informado
        String estrategiaUsada,      // classe concreta que calculou (prova do Strategy)
        long diasAtraso,
        BigDecimal valorMulta
) { }
```

```java
// controller/MultaController.java — GET /multas/simular?tipo=PROFESSOR&diasAtraso=5
@RestController
@RequestMapping("/multas")
public class MultaController {

    private final CalculadoraMulta calculadoraMulta;

    public MultaController(CalculadoraMulta calculadoraMulta) {
        this.calculadoraMulta = calculadoraMulta;
    }

    @GetMapping("/simular")
    public MultaSimulacaoDTO simular(@RequestParam String tipo, @RequestParam long diasAtraso) {
        BigDecimal valor = calculadoraMulta.calcular(tipo, diasAtraso);        // valida e calcula
        MultaStrategy estrategia = calculadoraMulta.estrategiaPara(tipo);       // só para mostrar qual foi
        return new MultaSimulacaoDTO(
                tipo.trim().toUpperCase(Locale.ROOT),
                estrategia.getClass().getSimpleName(),
                diasAtraso,
                valor);
    }
}
```

#### Passo 6: teste automatizado (MultaStrategyTest)

Arquivo `src/test/java/br/com/biblioteca/MultaStrategyTest.java` (banco H2 isolado `bibliotech_strategy`):
- **Contexto:** `estrategiaPara("ESTUDANTE")` é `MultaEstudanteStrategy`, `estrategiaPara("professor")` é `MultaProfessorStrategy`; 5 dias → `10.00` e `5.00`.
- **Rotas:** M1 a M4 (estudante, professor, `VISITANTE` → 404, dias negativos → 400).
- **Fluxo real:** Ana (estudante) e Carlos (professor) devolvem com **5 dias de atraso** cada; Ana paga `10.00` e Carlos `5.00`.

#### Estrutura e execução

```text
src/main/java/br/com/biblioteca/
├── strategy/    MultaStrategy (interface), MultaEstudanteStrategy, MultaProfessorStrategy,
│                CalculadoraMulta (contexto)                ← NOVO
├── dto/         MultaSimulacaoDTO                          ← NOVO
├── controller/  MultaController                            ← NOVO
└── service/     EmprestimoService                          ← multa vem da Strategy

src/test/java/br/com/biblioteca/
└── MultaStrategyTest.java                                  ← NOVO
```

1. `.\mvnw.cmd clean test` → resultado obtido: `BUILD SUCCESS`, `Tests run: 9, Failures: 0, Errors: 0` (`MultaStrategyTest` 2, `AssinaturaFactoryTest` 2, `SingletonConfiguracoesTest` 2, `BibliotecaApplicationTests`, `LivroFluxoTest`, `EmprestimoFluxoTest`). O E5 (estudante, 4 dias) continua dando `8.00`, agora pela estratégia do estudante.
2. `.\mvnw.cmd spring-boot:run` e rodar a coleção no Insomnia.

#### Testes (M1 a M6)

Pasta **"Etapa 1.11 - Strategy (Aula 11)"** na coleção `insomnia/BiblioTech-Insomnia.json`. Considere executadas antes as pastas anteriores (Carlos = usuário `2` PROFESSOR, livro `1`, empréstimos `1` a `3` já devolvidos). A coleção inteira (T0 a M6, 54 requisições) foi executada contra o servidor e todos os status bateram.

| Teste | Requisição | Esperado | Obtido |
|---|---|---|---|
| M1 | GET /multas/simular?tipo=ESTUDANTE&diasAtraso=5 | 200 | 200, `MultaEstudanteStrategy`, `10.00` |
| M2 | GET /multas/simular?tipo=professor&diasAtraso=5 | 200 | 200, `MultaProfessorStrategy`, `5.00` |
| M3 | GET /multas/simular?tipo=VISITANTE&diasAtraso=5 | 404 | 404 Not Found |
| M4 | GET /multas/simular?tipo=ESTUDANTE&diasAtraso=-1 | 400 | 400 Bad Request |
| M5 | POST /emprestimos, Carlos (PROFESSOR), `2026-10-01` | 201 | 201, id 4, `dataPrevista: 2026-10-29` |
| M6 | PATCH /emprestimos/4/devolucao, `2026-11-03` | 200 | 200, `diasAtraso: 5`, `valorMulta: 5.00` |

> **Cena para a demonstração (M6 x F8):** Carlos (professor) e Ana (estudante, no F8) devolveram ambos com **5 dias de atraso**, mas Carlos pagou **R$ 5,00** e Ana **R$ 10,00**. Mesma entrada, comportamento diferente: é o Strategy.
>
> Observação: enquanto o empréstimo está `ATIVO`, o campo `diasAtraso` da resposta é calculado até a data de hoje (por isso o M5 mostra um número de dias); a multa só é gravada na devolução.

**M2: simulação para professor** (`GET http://localhost:8081/multas/simular?tipo=professor&diasAtraso=5`). Resposta obtida (200 OK):

```json
{
  "tipo": "PROFESSOR",
  "estrategiaUsada": "MultaProfessorStrategy",
  "diasAtraso": 5,
  "valorMulta": 5.00
}
```

**M6: devolução do professor com atraso** (`PATCH http://localhost:8081/emprestimos/4/devolucao`, corpo `{"dataDevolucao": "2026-11-03"}`). Resposta obtida (200 OK):

```json
{
  "id": 4,
  "usuarioId": 2,
  "usuarioNome": "Carlos Oliveira",
  "usuarioTipo": "PROFESSOR",
  "livroId": 1,
  "livroTitulo": "Clean Code",
  "dataEmprestimo": "2026-10-01",
  "dataPrevista": "2026-10-29",
  "dataDevolucao": "2026-11-03",
  "status": "DEVOLVIDO",
  "diasAtraso": 5,
  "valorMulta": 5.00
}
```

**Erros comuns (da Aula 11):**

| Sintoma | Causa provável |
|---|---|
| Map de estratégias vazio / erro ao subir | Implementação sem `@Component` ou interface não pública |
| 404 com tipo válido (ex.: "professor") | Falta a normalização para maiúsculas (os beans são `"ESTUDANTE"`/`"PROFESSOR"`) |
| Professor pagando R$ 2,00/dia | `EmprestimoService` ainda faz a conta fixa em vez de chamar a `CalculadoraMulta` |
| Erro "bean name conflict" | Outro bean do projeto com o mesmo nome (`"ESTUDANTE"`/`"PROFESSOR"`) |

**Roteiro de fala (Haru, ~1 min):** "O requisito pede multa calculada por tipo de usuário. Criamos a interface `MultaStrategy` e uma implementação para cada tipo: estudante paga a diária cheia de R$ 2,00 e professor paga metade. Cada estratégia é um bean com o nome do tipo, e o Spring injeta todas num `Map` dentro da `CalculadoraMulta`. Na devolução, o service só passa o tipo do usuário e os dias de atraso, sem nenhum `if`. Na prática: dois usuários com 5 dias de atraso, um paga R$ 10 e o outro R$ 5. Se surgir um tipo novo, basta criar uma classe nova, sem mexer no que já existe."

#### Os quatro padrões GoF da AV2: resumo final

| Padrão | Requisito da Opção B | Onde está | Prova na demonstração | Apresentador |
|---|---|---|---|---|
| **Singleton** | Configuração do sistema (prazos, limites) | `config/ConfiguracoesBiblioteca` | S1 `GET /debug/instancias` → `mesmaInstancia: true` | Felipe |
| **Factory** | Tipos de assinatura (estudante, professor) | `factory/AssinaturaFactory` + `model/assinatura/` | F5/F6: prazo 28 x 14 dias | Felipe |
| **Composite** | Gêneros e subgêneros literários | `model/Genero` + `GET /generos/arvore` | T3 árvore com `folha` | Haru |
| **Strategy** | Multa por tipo de usuário | `strategy/` (`CalculadoraMulta`) | M6 x F8: R$ 5,00 x R$ 10,00 | Haru |

**Checklist da Etapa 1.11:**

| Item | Situação |
|---|---|
| Interface `MultaStrategy` + `MultaEstudanteStrategy` + `MultaProfessorStrategy` | OK |
| Contexto `CalculadoraMulta` com `Map<String, MultaStrategy>` (404 e 400) | OK |
| `EmprestimoService.devolver()` usa a Strategy | OK |
| `MultaSimulacaoDTO` e `MultaController` (`/multas/simular`) | OK |
| `MultaStrategyTest` (2 testes) | OK |
| Coleção Insomnia com pasta "Etapa 1.11 - Strategy (Aula 11)" (M1 a M6) | OK |
| Compilação e testes (`BUILD SUCCESS`, 9 testes passando) | OK |

**Próxima etapa:** os quatro padrões estão prontos. Falta o acabamento: tratamento global de erros com `@RestControllerAdvice` (Aula 08; hoje os erros saem no formato padrão do Spring, sem a mensagem), documentação com README/Swagger (Aula 12) e o material da apresentação.

### 4.19 Etapa 1.12: tratamento central de erros (@RestControllerAdvice)

**Aula de referência:** **Aula 08** (Controller, Service e Regras de Negócio — Passo 7 "Tratamento de erros centralizado": `ResourceNotFoundException`, `RegraDeNegocioException` e `ApiErrorHandler` com `@RestControllerAdvice`; tabela "Situação / Status / Quem trata"). Também usado nas Aulas 10 e 11 (404 de "Cupom inválido" e "Estratégia inválida").
**Quem apresenta:** Erickson (arquitetura: camada de exceções) e Larissa (na demonstração, mostrar um erro com a mensagem).

**O problema:** até a Etapa 1.11, os services lançavam `ResponseStatusException` e o cliente recebia só o formato padrão do Spring, **sem dizer o que deu errado**:

```json
{ "timestamp": "2026-11-20T23:40:08.917Z", "status": 404, "error": "Not Found", "path": "/emprestimos" }
```

Não dava para saber se faltava o usuário ou o livro. Com o `@RestControllerAdvice`, **um único componente** traduz cada exceção em um JSON limpo com o status certo:

```json
{ "erro": "nao_encontrado", "mensagem": "Usuario nao encontrado" }
```

> Os trechos de código das seções 4.12 a 4.18 mostram a versão da época, com `new ResponseStatusException(HttpStatus.X, "...")`. A partir desta etapa, todos esses pontos usam as exceções do domínio abaixo (mesmo status e mesma mensagem).

```text
Service / Factory / Strategy                      ApiErrorHandler (@RestControllerAdvice)
  throw new ResourceNotFoundException(...)  ──►   404 {"erro":"nao_encontrado", ...}
  throw new RegraDeNegocioException(...)    ──►   409 {"erro":"regra_de_negocio", ...}
  throw new RequisicaoInvalidaException(...)──►   400 {"erro":"requisicao_invalida", ...}
Spring (antes do nosso código)
  @Valid falhou no DTO                      ──►   400 {"erro":"validacao", "mensagem":"campo: motivo | ..."}
  JSON quebrado / enum inexistente          ──►   400 {"erro":"json_invalido", ...}
  ?parametro faltando ou com tipo errado    ──►   400 {"erro":"parametro_invalido", ...}
```

#### Passo 1: as exceções do domínio (pacote exception/)

O pacote `exception/`, criado vazio na Etapa 1, agora tem três exceções. Todas estendem `RuntimeException` (não obrigam `throws` nos métodos).

```java
// ResourceNotFoundException.java — "não existe" → 404
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String mensagem) { super(mensagem); }
}

// RegraDeNegocioException.java — "conflita com o estado atual" → 409
// (e-mail/ISBN duplicado, sem estoque, limite atingido, já devolvido)
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) { super(mensagem); }
}

// RequisicaoInvalidaException.java — dado inválido que só o service consegue checar → 400
// (data de devolução anterior ao empréstimo, dias de atraso negativos)
public class RequisicaoInvalidaException extends RuntimeException {
    public RequisicaoInvalidaException(String mensagem) { super(mensagem); }
}
```

#### Passo 2: ApiErrorHandler (o "balcão central de erros")

Arquivo `src/main/java/br/com/biblioteca/exception/ApiErrorHandler.java`:

```java
@RestControllerAdvice   // vale para todos os @RestController do projeto
public class ApiErrorHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)                       // 404
    public Map<String, String> naoEncontrado(ResourceNotFoundException ex) {
        return corpo("nao_encontrado", ex.getMessage());
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)                        // 409
    public Map<String, String> regraDeNegocio(RegraDeNegocioException ex) {
        return corpo("regra_de_negocio", ex.getMessage());
    }

    @ExceptionHandler(RequisicaoInvalidaException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)                     // 400
    public Map<String, String> requisicaoInvalida(RequisicaoInvalidaException ex) {
        return corpo("requisicao_invalida", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)                     // 400
    public Map<String, String> validacao(MethodArgumentNotValidException ex) {
        // Junta todos os campos com erro: "generoId: Genero obrigatorio | titulo: Titulo obrigatorio"
        String campos = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .sorted()                                       // ordem estável na resposta
                .collect(Collectors.joining(" | "));
        return corpo("validacao", campos);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)                     // 400: JSON quebrado ou enum inexistente
    public Map<String, String> jsonInvalido(HttpMessageNotReadableException ex) {
        return corpo("json_invalido",
                "Corpo da requisicao invalido (verifique o JSON e os valores permitidos, ex.: tipo ESTUDANTE ou PROFESSOR)");
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)                     // 400: ?parametro faltando ou com tipo errado
    public Map<String, String> parametroInvalido(Exception ex) {
        String nome = ex instanceof MissingServletRequestParameterException m
                ? m.getParameterName()
                : ((MethodArgumentTypeMismatchException) ex).getName();
        return corpo("parametro_invalido", "Parametro ausente ou invalido: " + nome);
    }

    // Monta o JSON padrão { "erro": ..., "mensagem": ... } mantendo a ordem dos campos
    private Map<String, String> corpo(String erro, String mensagem) {
        Map<String, String> resposta = new LinkedHashMap<>();
        resposta.put("erro", erro);
        resposta.put("mensagem", mensagem);
        return resposta;
    }
}
```

#### Passo 3: os services passam a lançar as exceções do domínio

Foram trocados os **20** pontos que usavam `ResponseStatusException` em `GeneroService`, `UsuarioService`, `LivroService`, `EmprestimoService`, `AssinaturaFactory` e `CalculadoraMulta`. Os services deixaram de importar `HttpStatus`: **quem decide o status HTTP é só o `ApiErrorHandler`**.

```java
// Antes (Etapas 1.5 a 1.11): o service conhecia detalhes de HTTP
.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro nao encontrado"));
throw new ResponseStatusException(HttpStatus.CONFLICT, "Livro sem exemplares disponiveis");

// Depois (Etapa 1.12): o service só fala a língua do negócio
.orElseThrow(() -> new ResourceNotFoundException("Livro nao encontrado"));
throw new RegraDeNegocioException("Livro sem exemplares disponiveis");
```

**Situação / Status / Quem trata** (como na tabela da Aula 08):

| Situação | Status | Quem trata |
|---|---|---|
| Cadastro/criação com sucesso | 201 Created | `@ResponseStatus(HttpStatus.CREATED)` no controller |
| Consulta com sucesso | 200 OK | padrão |
| DTO inválido (`@Valid` falha) | 400 | `ApiErrorHandler.validacao` |
| JSON quebrado ou enum inexistente | 400 | `ApiErrorHandler.jsonInvalido` |
| Parâmetro de URL ausente ou com tipo errado | 400 | `ApiErrorHandler.parametroInvalido` |
| Data de devolução anterior / dias negativos | 400 | `ApiErrorHandler.requisicaoInvalida` |
| Usuário, livro, gênero, empréstimo, assinatura ou estratégia inexistente | 404 | `ApiErrorHandler.naoEncontrado` |
| E-mail/ISBN duplicado, sem estoque, limite atingido, já devolvido | 409 | `ApiErrorHandler.regraDeNegocio` |

#### Passo 4: teste automatizado (ApiErrorHandlerTest)

Arquivo `src/test/java/br/com/biblioteca/ApiErrorHandlerTest.java` (banco H2 isolado `bibliotech_erros`): confere status **e** corpo (`erro` + `mensagem`) para 404, 409, 400 de validação, 400 de JSON inválido (`tipo: "ALUNO"`), 400 de regra de entrada (dias negativos) e 400 de parâmetro (`diasAtraso=abc` e `tipo` ausente).

#### Estrutura e execução

```text
src/main/java/br/com/biblioteca/
└── exception/   ResourceNotFoundException, RegraDeNegocioException,
                 RequisicaoInvalidaException, ApiErrorHandler          ← NOVO (pacote estava vazio)

src/test/java/br/com/biblioteca/
└── ApiErrorHandlerTest.java                                           ← NOVO
```

1. `.\mvnw.cmd clean test` → resultado obtido: `BUILD SUCCESS`, `Tests run: 10, Failures: 0, Errors: 0`. Os testes antigos (que conferem só o status) continuam passando: **nenhum status mudou**, só o corpo da resposta ficou explicativo.
2. `.\mvnw.cmd spring-boot:run` e rodar a coleção no Insomnia.

#### Testes (coleção inteira + X1 a X6)

A coleção inteira (T0 a X6, **60 requisições**) foi executada contra o servidor: todos os status bateram e **todo erro agora traz a mensagem**. Pasta nova **"Etapa 1.12 - Erros centralizados (Aula 08)"** com os casos que ainda não existiam:

| Teste | Requisição | Esperado | Obtido |
|---|---|---|---|
| X1 | POST /emprestimos, `usuarioId: 999` | 404 | `{"erro":"nao_encontrado","mensagem":"Usuario nao encontrado"}` |
| X2 | GET /multas/simular?tipo=ESTUDANTE&diasAtraso=abc | 400 | `{"erro":"parametro_invalido","mensagem":"Parametro ausente ou invalido: diasAtraso"}` |
| X3 | GET /multas/simular?diasAtraso=5 | 400 | `{"erro":"parametro_invalido","mensagem":"Parametro ausente ou invalido: tipo"}` |
| X4 | POST /emprestimos, Ana, `2026-11-10` (preparação) | 201 | 201, id 5 |
| X5 | PATCH /emprestimos/5/devolucao, `2026-11-01` | 400 | `{"erro":"requisicao_invalida","mensagem":"Data de devolucao nao pode ser anterior a data do emprestimo"}` |
| X6 | PATCH /emprestimos/5/devolucao, `2026-11-12` | 200 | 200, `DEVOLVIDO`, multa `0.00` |

**Antes x depois nos testes das etapas anteriores** (respostas obtidas):

| Teste | Antes (só status) | Depois (status + mensagem) |
|---|---|---|
| T6 | 404 Not Found | `{"erro":"nao_encontrado","mensagem":"Genero pai nao encontrado"}` |
| U4 | 409 Conflict | `{"erro":"regra_de_negocio","mensagem":"Email ja cadastrado"}` |
| U8 | 400 Bad Request | `{"erro":"validacao","mensagem":"email: Email invalido"}` |
| U9 | 400 Bad Request | `{"erro":"json_invalido","mensagem":"Corpo da requisicao invalido (verifique o JSON e os valores permitidos, ex.: tipo ESTUDANTE ou PROFESSOR)"}` |
| L4 | 409 Conflict | `{"erro":"regra_de_negocio","mensagem":"ISBN ja cadastrado"}` |
| L9 | 400 Bad Request | `{"erro":"validacao","mensagem":"generoId: Genero obrigatorio \| titulo: Titulo obrigatorio"}` |
| E7 | 409 Conflict | `{"erro":"regra_de_negocio","mensagem":"Emprestimo ja foi devolvido"}` |
| E10 | 400 Bad Request | `{"erro":"validacao","mensagem":"livroId: Livro obrigatorio \| usuarioId: Usuario obrigatorio"}` |
| F4 | 404 Not Found | `{"erro":"nao_encontrado","mensagem":"Assinatura invalida: ALUNO"}` |
| M3 | 404 Not Found | `{"erro":"nao_encontrado","mensagem":"Estrategia de multa invalida: VISITANTE"}` |
| M4 | 400 Bad Request | `{"erro":"requisicao_invalida","mensagem":"Dias de atraso nao pode ser negativo"}` |

**Erros comuns (da Aula 08):**

| Sintoma | Causa provável |
|---|---|
| 500 com stack trace para o cliente | Exceção sem `@ExceptionHandler` correspondente (ou sem `@RestControllerAdvice`) |
| 404/409 voltando sem `mensagem` | Service ainda lançando `ResponseStatusException` em vez da exceção do domínio |
| Validação não executa | Falta `@Valid` no parâmetro do controller |
| `package javax.validation does not exist` | Import antigo: no Spring Boot 4 é `jakarta.validation.*` |

**Checklist da Etapa 1.12:**

| Item | Situação |
|---|---|
| `ResourceNotFoundException`, `RegraDeNegocioException`, `RequisicaoInvalidaException` | OK |
| `ApiErrorHandler` com `@RestControllerAdvice` (404, 409 e quatro casos de 400) | OK |
| 20 `ResponseStatusException` trocados nos services, na Factory e na Strategy | OK |
| `ApiErrorHandlerTest` | OK |
| Coleção Insomnia com pasta "Etapa 1.12 - Erros centralizados (Aula 08)" (X1 a X6) | OK |
| Compilação e testes (`BUILD SUCCESS`, 10 testes passando) | OK |

**Próxima etapa:** documentação das rotas com README e Swagger/OpenAPI (Aula 12) e o material da apresentação (roteiro de 12 minutos e ordem das requisições para a demonstração).

### 4.20 Etapa 1.13: documentação com Swagger/OpenAPI e README

**Aula de referência:** **Aula 12** (Documentação e Organização do Projeto MVC — Passo 1 springdoc-openapi + `OpenApiConfig`, Passo 2 `@Tag`/`@Operation`/`@ApiResponse`/`@Parameter` nos controllers, Passo 3 `@Schema` nos DTOs, Passo 4 limpeza do `/debug`, Passo 5 README final do backend).
**Quem apresenta:** Erickson (na abertura: "a API é documentada e testável pelo Swagger") e Larissa (pode usar o Swagger UI como alternativa ao Insomnia na demonstração).

**O que é (Aula 12):** **OpenAPI** é a especificação (um JSON que descreve todas as rotas da API); **Swagger UI** é a tela que lê essa especificação e permite testar as rotas pelo navegador. No Spring Boot, a biblioteca **springdoc-openapi** gera tudo sozinha a partir dos controllers e das anotações, então a documentação está sempre igual ao código.

**README x documentação do trabalho:** o `README.md` (raiz do projeto) é o contrato público: como rodar, stack, rotas, erros e padrões. O `docs/BiblioTech-Documentacao.md` é o passo a passo interno, com aulas de referência e roteiro da apresentação. Os dois se complementam.

#### Passo 1: dependência, propriedades e OpenApiConfig

No `pom.xml` (mesma versão usada na aula):

```xml
<!-- Swagger UI + OpenAPI gerados a partir do código (Aula 12) -->
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>3.0.1</version>
</dependency>
```

No `application.properties`:

```properties
# H2 Console (Aula 12): ver as tabelas no navegador em http://localhost:8081/h2-console
# JDBC URL: jdbc:h2:mem:bibliotech · usuário: sa · senha: vazia
spring.h2.console.enabled=true

# OpenAPI / Swagger UI (Aula 12)
# Especificação OpenAPI em JSON: http://localhost:8081/api-docs
springdoc.api-docs.path=/api-docs
# Tela interativa do Swagger: http://localhost:8081/swagger-ui.html
springdoc.swagger-ui.path=/swagger-ui.html
# Ordena as rotas por método HTTP e os grupos (tags) em ordem alfabética
springdoc.swagger-ui.operationsSorter=method
springdoc.swagger-ui.tagsSorter=alpha
```

Arquivo novo `src/main/java/br/com/biblioteca/config/OpenApiConfig.java`, que define o "cabeçalho" da documentação e os grupos de rotas:

```java
@Configuration   // Classe de configuração: o Spring executa os métodos @Bean ao iniciar
public class OpenApiConfig {

    @Bean
    public OpenAPI bibliotechOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BiblioTech API")
                        .version("0.9.0")
                        .description("Gestao de biblioteca: catalogo de livros, emprestimos e multas. "
                                + "Padroes GoF: Singleton (configuracao), Factory (assinaturas), "
                                + "Composite (generos) e Strategy (multa por tipo de usuario). "
                                + "Documentacao gerada automaticamente por springdoc-openapi.")
                        .license(new License().name("Uso educacional - FATEC, Desenvolvimento para Servidores II")))
                .tags(List.of(   // grupos que aparecem no Swagger UI
                        new Tag().name("Status").description("Teste de vida da API"),
                        new Tag().name("Generos").description("Generos e subgeneros literarios (Composite)"),
                        new Tag().name("Usuarios").description("Estudantes e professores"),
                        new Tag().name("Livros").description("Catalogo de livros e estoque"),
                        new Tag().name("Emprestimos").description("Emprestimos, devolucoes e multas"),
                        new Tag().name("Assinaturas").description("Tipos de assinatura criados pela Factory"),
                        new Tag().name("Multas").description("Simulacao do calculo de multa (Strategy)"),
                        new Tag().name("Diagnostico").description("Prova do Singleton para a demonstracao da AV2")
                ));
    }
}
```

#### Passo 2: anotar os controllers

Os 8 controllers receberam `@Tag` (grupo), e cada rota recebeu `@Operation` (título e descrição), um `@ApiResponse` para cada status possível e `@Parameter` nos parâmetros de URL. Exemplo do `EmprestimoController`:

```java
@RestController
@RequestMapping("/emprestimos")
@Tag(name = "Emprestimos")          // grupo no Swagger UI (Aula 12)
public class EmprestimoController {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Realizar emprestimo",
               description = "Baixa 1 exemplar do estoque. Prazo e limite vem da assinatura do usuario (Factory): "
                           + "estudante 14 dias/3 livros, professor 28 dias/5 livros.")
    @ApiResponse(responseCode = "201", description = "Emprestimo criado (ATIVO)")
    @ApiResponse(responseCode = "400", description = "usuarioId ou livroId ausente")
    @ApiResponse(responseCode = "404", description = "Usuario ou livro nao encontrado")
    @ApiResponse(responseCode = "409", description = "Livro sem exemplares ou limite de emprestimos atingido")
    public EmprestimoResponseDTO criar(@Valid @RequestBody EmprestimoDTO dto) {
        return emprestimoService.criar(dto);
    }

    @PatchMapping("/{id}/devolucao")
    @Operation(summary = "Devolver livro",
               description = "Repoe o estoque e calcula a multa pela estrategia do tipo de usuario (Strategy): "
                           + "estudante R$ 2,00/dia, professor R$ 1,00/dia. Corpo opcional (sem data = hoje).")
    @ApiResponse(responseCode = "200", description = "Devolucao registrada (DEVOLVIDO)")
    @ApiResponse(responseCode = "400", description = "Data de devolucao anterior ao emprestimo")
    @ApiResponse(responseCode = "404", description = "Emprestimo nao encontrado")
    @ApiResponse(responseCode = "409", description = "Emprestimo ja foi devolvido")
    public EmprestimoResponseDTO devolver(
            @Parameter(description = "ID do emprestimo", example = "1") @PathVariable Long id,
            @RequestBody(required = false) DevolucaoDTO dto) {
        return emprestimoService.devolver(id, dto);
    }
    // ... GET /emprestimos e GET /emprestimos/{id} anotados no mesmo padrão
}
```

| Controller | `@Tag` | Rotas documentadas |
|---|---|---|
| `StatusController` | Status | `GET /api/status` |
| `GeneroController` | Generos | `POST /generos`, `GET /generos`, `GET /generos/arvore` |
| `UsuarioController` | Usuarios | `POST /usuarios`, `GET /usuarios`, `GET /usuarios/{id}` |
| `LivroController` | Livros | `POST /livros`, `GET /livros`, `GET /livros/{id}` |
| `EmprestimoController` | Emprestimos | `POST`, `GET`, `GET /{id}`, `PATCH /{id}/devolucao` |
| `AssinaturaController` | Assinaturas | `GET /assinaturas`, `GET /assinaturas/{tipo}` |
| `MultaController` | Multas | `GET /multas/simular` |
| `DebugController` | Diagnostico | `GET /debug/instancias`, `GET /debug/configuracoes` |

#### Passo 3: anotar os DTOs com @Schema

Os 5 DTOs de entrada ganharam `@Schema` em cada campo (descrição, exemplo e se é obrigatório), e os 7 DTOs de saída ganharam a descrição da classe. Assim o Swagger já mostra um JSON de exemplo pronto para testar. Exemplo do `UsuarioDTO`:

```java
@Schema(description = "Dados para cadastrar um usuario")
public record UsuarioDTO(

        @Schema(description = "Nome completo", example = "Ana Silva", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Nome obrigatorio")
        @Size(max = 120)
        String nome,

        @Schema(description = "E-mail unico (nao diferencia maiusculas)", example = "ana@bibliotech.com",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "Email obrigatorio")
        @Email(message = "Email invalido")
        @Size(max = 150)
        String email,

        @Schema(description = "ESTUDANTE ou PROFESSOR: define assinatura (Factory) e multa (Strategy)",
                example = "ESTUDANTE", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "Tipo obrigatorio")
        TipoUsuario tipo
) { }
```

#### Passo 4: o /debug (decisão consciente)

A Aula 12 manda **remover** o `/debug/instancias`, porque ele expõe detalhes internos e "o singleton já foi comprovado em aula". No BiblioTech ele **foi mantido**, porque a AV2 exige provar cada padrão na demonstração, e o teste S1 (`mesmaInstancia: true`) é a prova ao vivo do Singleton. Ele fica isolado no grupo **"Diagnostico"** do Swagger e documentado no README.

> Depois da apresentação, para seguir a Aula 12 à risca: apagar `controller/DebugController.java`, o método `identityHashCodeConfiguracoes()` do `EmprestimoService` e a pasta S1/S2 do Insomnia. A prova do Singleton continua no teste automatizado `SingletonConfiguracoesTest` (`assertSame`).

#### Passo 5: README.md final do backend

Arquivo novo `README.md` na raiz do projeto, seguindo o modelo da aula, com as seções:
- **Sobre**, **Stack** e **Como rodar**, com os endereços da API, do Swagger UI, do OpenAPI JSON e do H2 Console;
- **Rotas principais** e **Contrato de erros** (os 6 formatos do `ApiErrorHandler`);
- **Padrões GoF aplicados** (tabela requisito × implementação) e **Regras de negócio**;
- **Estrutura de pacotes**, **Próximos passos** (Flyway, JWT, `/api/v1`) e **Licença**.

#### Passo 6: teste automatizado (OpenApiDocumentacaoTest)

Arquivo `src/test/java/br/com/biblioteca/OpenApiDocumentacaoTest.java` (banco H2 isolado `bibliotech_openapi`). Ele chama `GET /api-docs` e confere:
- o título `BiblioTech API` e a versão `0.9.0`;
- as tags `Generos`, `Usuarios`, `Livros`, `Emprestimos`, `Assinaturas` e `Multas`;
- o resumo do `POST /emprestimos`;
- o 409 documentado no `PATCH /emprestimos/{id}/devolucao`;
- os parâmetros `tipo` e `diasAtraso` de `/multas/simular`;
- o exemplo `Clean Code` vindo do `@Schema` do `LivroDTO`.

#### Estrutura e execução

```text
README.md                                   ← NOVO (contrato público do projeto)
pom.xml                                     ← + springdoc-openapi-starter-webmvc-ui 3.0.1
src/main/resources/application.properties   ← + springdoc.* e H2 Console
src/main/java/br/com/biblioteca/
├── config/      OpenApiConfig              ← NOVO
├── controller/  8 controllers com @Tag, @Operation, @ApiResponse, @Parameter
└── dto/         12 DTOs com @Schema
src/test/java/br/com/biblioteca/
└── OpenApiDocumentacaoTest.java            ← NOVO
```

1. `.\mvnw.cmd clean test` → resultado obtido: `BUILD SUCCESS`, `Tests run: 11, Failures: 0, Errors: 0`.
2. `.\mvnw.cmd spring-boot:run` e abrir no navegador:

| Endereço | Resultado obtido |
|---|---|
| http://localhost:8081/swagger-ui.html | 302 → `/swagger-ui/index.html` (200): tela do Swagger com 8 grupos |
| http://localhost:8081/api-docs | 200: `BiblioTech API 0.9.0`, 8 tags, 15 rotas |
| http://localhost:8081/h2-console | 302 → `/h2-console/`: tela de login do H2 (JDBC `jdbc:h2:mem:bibliotech`, user `sa`) |

3. A coleção inteira do Insomnia (T0 a X6, 60 requisições) foi executada de novo e todos os status bateram: as anotações não mudaram nenhum comportamento.

**Como testar pelo Swagger UI:** abrir um grupo (ex.: *Emprestimos*) → clicar na rota → **Try it out** → editar o JSON de exemplo → **Execute**. A resposta aparece embaixo, com status e corpo.

**Erros comuns (da Aula 12):**

| Sintoma | Solução |
|---|---|
| Swagger UI retorna 404 | Conferir a dependência `springdoc-openapi-starter-webmvc-ui` (não a de webflux) |
| Rotas não aparecem agrupadas | Falta `@Tag(name = "...")` no controller |
| Exemplos dos campos não aparecem | Falta `example = "..."` no `@Schema` |
| Erro de compilação em `@Schema` | Import certo: `io.swagger.v3.oas.annotations.media.Schema` |
| Conflito com `@RequestBody` | O do Spring é `org.springframework.web.bind.annotation.RequestBody`; o do Swagger tem o mesmo nome, então não importar os dois |

**Checklist da Etapa 1.13:**

| Item | Situação |
|---|---|
| springdoc-openapi 3.0.1 + propriedades + `OpenApiConfig` | OK |
| 8 controllers com `@Tag`, `@Operation`, `@ApiResponse`, `@Parameter` | OK |
| 12 DTOs com `@Schema` | OK |
| H2 Console habilitado | OK |
| `/debug` mantido para a AV2 (decisão registrada) | OK |
| `README.md` final na raiz | OK |
| `OpenApiDocumentacaoTest` | OK |
| Compilação e testes (`BUILD SUCCESS`, 11 testes passando) | OK |

**Próxima etapa:** material da apresentação, com o roteiro dos 12 minutos (4 blocos) e a sequência de requisições da demonstração ao vivo.

### 4.21 Etapa 1.14: material da apresentação e repositório (AV2)

**Aula de referência:** **Aula 16** (AV2 — Seminário GoF + Mini-Projeto: 12 min + 4 min de sabatina em 4 blocos; para cada padrão, problema → solução → código → alternativa → onde está; requisitos mínimos do mini-projeto; checklist de preparação; entrega de slides + link do repositório até o início da aula).
**Quem apresenta:** todos (Erickson, Felipe, Haru e Larissa).

**O que foi feito nesta etapa:**

| Entregável da Aula 16 | Onde está |
|---|---|
| Slides com o código real dos 4 padrões | `bibliotech.html` (raiz do projeto): tela do notebook (painel do apresentador) + tela da TV (só slides) |
| Roteiro dos 12 minutos (4 blocos) | Aba **Roteiro** do painel + tempo planejado de cada slide e cronômetro com ritmo |
| Sequência da demonstração ao vivo | Slide 14 + pasta **"0 - AV2 Demonstracao"** do Insomnia (P1 a P7 preparo, D1 a D10 demonstração) |
| Preparação da sabatina | Aba **Sabatina** do painel do notebook: perguntas prováveis com respostas para cada slide |
| Repositório | Repositório Git local criado (`git init`, branch `main`, primeiro commit); falta publicar no GitHub |

#### O arquivo bibliotech.html (duas telas)

Arquivo único, no mesmo visual dos HTMLs das aulas (cabeçalho em degradê, cartões brancos, código escuro), que abre direto no navegador e funciona **sem internet**. São duas telas sincronizadas:

| Tela | Onde fica | O que mostra |
|---|---|---|
| **📒 Notebook** (`bibliotech.html`) | Com quem apresenta | Slide atual, prévia do próximo, quem apresenta, tempo planejado do slide e do bloco, "terminar até", cronômetro com ritmo (no ritmo / atrasado / adiantado) e notas em 3 abas: **Roteiro** (fala), **Sabatina** (perguntas prováveis daquele slide) e **Técnico** (arquivos, classes, rotas) |
| **📺 TV** (`bibliotech.html?tela=tv`) | Na TV, por cabo ou Wi-Fi | Só os slides, em 16:9, fundo preto, sem controles; segue o notebook sozinha |

**Como ligar na TV** (também explicado no botão "❔ Como ligar na TV" do painel):
- **Cabo HDMI:** `Windows + P` → **Estender** → botão **📺 Abrir tela da TV** → arrastar a janela para a TV → tecla `F` (tela cheia).
- **Wi-Fi (Miracast):** `Windows + K` → escolher a TV → modo **Estender** → mesmos passos do cabo.
- **Wi-Fi (Chromecast / Google TV):** abrir a tela da TV → menu do Chrome (⋮) → **Transmitir…** → escolher a TV.

**Atalhos no notebook:** `→`/`Espaço` próximo · `←` anterior · `G` grade de slides · `P` abrir tela da TV · `T` cronômetro · `1` `2` `3` abas · `F` tela cheia.

| Slide | Conteúdo | Quem | Tempo |
|---|---|---|---|
| 1 | Capa (com logo oficial Fatec Jales · Centro Paula Souza) | Equipe (Erickson abre) | 0:10 |
| 2 a 4 | Problema, arquitetura MVC, modelo de dados e fluxo | Erickson | 1:50 |
| 5 e 6 | Singleton: problema/solução/código comentado; Spring × GoF e prova | Felipe | 1:30 |
| 7 e 8 | Factory: problema/solução/código comentado; hierarquia e efeito (28 × 14 dias) | Felipe | 1:50 |
| 9 e 10 | Composite: código comentado; árvore com 1 SELECT e recursão | Haru | 1:30 |
| 11 e 12 | Strategy: código comentado; R$ 10,00 × R$ 5,00 | Haru | 1:25 |
| 13 | Os 4 padrões no mesmo fluxo | Haru | 0:30 |
| 14 | Roteiro da demonstração (tabela D1 a D10) | Larissa | 0:25 |
| 15 | Vídeo da demonstração no Swagger UI (D1 a D10, tela ampla, 2:10) | Larissa | 2:10 |
| 16 | Fechamento: lições aprendidas e próximos passos | Larissa | 0:30 |
| 17 | Obrigado — perguntas (com logo oficial Fatec Jales · Centro Paula Souza) | Larissa | 0:10 |
| **Total** | **17 slides (apresentação + vídeo dentro dos 12 min da Aula 16)** | | **12:00** |

#### Pasta "0 - AV2 Demonstracao" do Insomnia

Fica no topo da coleção e foi feita para **rodar sozinha, com o servidor recém-ligado** (os ids dependem da ordem). Antes da apresentação: subir o servidor e rodar P1 a P7. Durante a apresentação, o fluxo completo D1 a D10 é exibido no vídeo do slide 15 (gravado rodando de verdade no Swagger UI), e o Insomnia fica pronto como reserva para eventuais testes ao vivo na sabatina.

> As outras pastas (Etapa 1 a Etapa 1.12) continuam sendo a bateria de testes completa e também devem rodar num servidor recém-ligado, **sem** a pasta de demonstração antes. As duas sequências foram executadas, cada uma num servidor novo, e todos os status bateram.

| # | Requisição | Resultado obtido |
|---|---|---|
| P1–P4 | POST /generos: Literatura, Ficção (pai 1), Fantasia (pai 2), Tecnologia | 201, ids 1 a 4 |
| P5–P6 | POST /usuarios: Ana (ESTUDANTE), Carlos (PROFESSOR) | 201, ids 1 e 2 |
| P7 | POST /livros: Clean Code, 5 exemplares, gênero 4 | 201, id 1 |
| D1 | GET /generos/arvore | 200: Literatura › Ficção › Fantasia (`folha: true` só em Fantasia) e Tecnologia |
| D2 | GET /debug/instancias | 200: hashes iguais, `mesmaInstancia: true` |
| D3 | GET /assinaturas | 200: `AssinaturaEstudante` 14/3 e `AssinaturaProfessor` 28/5 |
| D4 | POST /emprestimos Ana, 2026-11-01 | 201: `dataPrevista: 2026-11-15` |
| D5 | POST /emprestimos Carlos, 2026-10-01 | 201: `dataPrevista: 2026-10-29` |
| D6 | GET /livros/1 | 200: `quantidadeDisponivel: 3` |
| D7 | PATCH /emprestimos/1/devolucao, 2026-11-20 | 200: `diasAtraso: 5`, `valorMulta: 10.00` |
| D8 | PATCH /emprestimos/2/devolucao, 2026-11-03 | 200: `diasAtraso: 5`, `valorMulta: 5.00` |
| D9 | PATCH /emprestimos/1/devolucao de novo | 409: `{"erro":"regra_de_negocio","mensagem":"Emprestimo ja foi devolvido"}` |
| D10 | GET /livros/1 | 200: `quantidadeDisponivel: 5` |

### 4.22 Etapa 1.15: vídeo da demonstração, refinamentos visuais, logos institucionais e roteiro de estudo (PDF)

**Aula de referência:** **Aula 16** (tempo rígido de **12 minutos totais** incluindo a demonstração + **4 minutos de sabatina individual/cruzada**, com interrupção ao fim do tempo).

**O que foi feito nesta etapa:**

1. **Vídeo da demonstração (`video/BiblioTech-Demonstracao.mp4` + `video/BiblioTech-Demonstracao-capa.jpg`):**
   - Gravado executando a sequência completa **D1 a D10** no **Swagger UI** com o servidor rodando na porta `8081` (respostas reais da API, sem edição artificial dos dados).
   - Re-encodado em `1280×720` (`30 fps`, sem áudio) com velocidade reduzida em ~24% (**duração final: `2:10`**) para permitir narração calma e leitura confortável dos retornos JSON na TV.
   - Integrado ao **slide 15/17** do `bibliotech.html` em **modo cinema em tela ampla** (faixa superior fina escura e vídeo ocupando quase todo o quadro `1280×720`), iniciando automaticamente e sincronizando **play, pausa, posição e velocidade** do notebook para a TV.
   - Os tempos dos slides 14 (`0:25`) e 15 (`2:10`) foram ajustados para somar `2:35` no bloco de Demonstração (dentro dos `2–3 min` sugeridos pela Aula 16) e fechar exatos **`12:00`** no total.

2. **Refinamentos visuais e didáticos nos slides (`bibliotech.html`):**
   - **Tela da TV mais limpa:** selo de tempo (`~0:40`) removido da tela da TV (`?tela=tv`), permanecendo visível apenas no painel do notebook.
   - **Legibilidade ampliada:** aumento de `+1` a `+2 px` nas fontes de todos os slides.
   - **Contornos neon reforçados:** bordas dos cards (`sl-card`, `card`, `co`, `fluxo`, `pre.code` e cards de comparação do Strategy) escurecidas em ~30% no mesmo tom de cada card com brilho neon (`box-shadow`) reforçado em +45%.
   - **Cards de Problema, Solução e Onde está mais didáticos (slides 5, 7, 9 e 11):** textos reescritos mantendo os termos técnicos de Java/Spring/GoF acompanhados de **legendas explicativas em português simples** (para facilitar a compreensão de alunos e não alunos) e indicando explicitamente a ligação entre classes.
   - **Diferenciação clara entre código e comentário (slides 5, 6, 7, 9, 10 e 11):** cada bloco de código ganhou legenda no topo (`● Código real (Java)` / `● Resposta real (JSON)` vs. `// Comentário explicativo`) e comentários destacados em faixa ciano com rótulos explícitos (**O QUE É**, **PRA QUE SERVE**, **O QUE FAZ** e **LIGAÇÃO/FUNÇÃO**).
   - **Logos institucionais (slides 01/17 e 17/17):** inserido o cabeçalho institucional oficial da **Fatec Jales Prof. José Camargo** + **CPS — Centro Paula Souza** + **Governo do Estado de São Paulo**, embutido em WebP otimizado (24 KB em base64) diretamente no HTML para manter o arquivo 100% offline.

3. **Painel do notebook reorganizado (`bibliotech.html`):**
   - **Cronômetro compacto centralizado no cabeçalho:** todas as métricas de tempo (`00:00/12:00`, ritmo, `Slide`, `Até` e `Bloco`) saíram do contêiner lateral e ficaram pequenas e centralizadas na barra superior.
   - **Card "Próximo slide" elevado:** subiu para o topo da lateral direita, seguido por uma faixa fina com o apresentador atual, ampliando o espaço de leitura das notas.
   - **Roteiro didático detalhado em todos os 17 slides:** aba **🎤 Roteiro** estruturada com objetivo, fala sugerida passo a passo (incluindo guia linha a linha dos 6 slides de código), o que apontar na tela e transições.

4. **Roteiro de Estudo Completo em PDF (`docs/BiblioTech-Roteiro-de-Estudo-AV2.pdf`):**
   - Apostila distribuída para **todos os 4 integrantes**, organizada exatamente na ordem da apresentação (**Erickson → Felipe → Haru → Larissa**), detalhando o conteúdo de cada um dos 17 slides, códigos comentados, glossário de termos técnicos e **banco consolidado de perguntas e respostas para sabatina cruzada** (preparando cada membro para responder sobre qualquer slide dos colegas).

#### Repositório Git

```bash
git init -b main      # cria o repositório na pasta do projeto, branch main
git add -A            # o .gitignore já deixa de fora target/, .idea/ e .vscode/
git commit -m "feat: BiblioTech - API de biblioteca com os 4 padroes GoF (AV2 Opcao B)"
```

Para publicar no GitHub (gera o link que a Aula 16 pede):

```bash
gh auth login                                              # login na conta do GitHub (uma vez)
gh repo create bibliotech --public --source=. --push       # cria o repositório e envia o código
```

**Checklist da Aula 16:**

| Item | Situação |
|---|---|
| Aplicação escolhida informada ao professor (Opção B — BiblioTech) | Com a equipe |
| O sistema sobe limpo com `./mvnw spring-boot:run` | OK |
| Os 4 padrões GoF identificáveis no código | OK (`config/`, `factory/`, `model/Genero`, `strategy/`) |
| Fluxo principal testado de ponta a ponta | OK (demonstração D1 a D10 + 11 testes + 60 requisições) |
| Slides prontos, com os trechos de código dos 4 padrões | OK (`bibliotech.html`: 17 slides, notebook + TV, logos Fatec Jales/CPS, códigos comentados) |
| Todos os membros ensaiaram e sabem responder sobre qualquer padrão | OK — material pronto (`docs/BiblioTech-Roteiro-de-Estudo-AV2.pdf` + aba Sabatina) |
| Vídeo da demonstração (D1–D10 no Swagger UI) | OK (`video/BiblioTech-Demonstracao.mp4`, 2:10, em tela ampla no slide 15) |
| Slides e link do repositório enviados no prazo | Falta commitar atualizações finais, publicar no GitHub e enviar |

## 5. Situação atual

| Item | Situação |
|---|---|
| Projeto criado e compilando | Concluído (BUILD SUCCESS) |
| application.properties (porta 8081 + H2 + JPA) | Concluído |
| Etapa 1: GET /api/status | Concluído e testado no navegador |
| Teste contextLoads | Concluído (passou) |
| 9 pacotes da arquitetura | Criados |
| Etapa 2: TipoUsuario e Usuario | Concluído (tabela usuarios criada no H2) |
| Etapa 2: Genero (Composite) | Concluído (tabela generos com auto-relacionamento) |
| Etapa 2: Livro | Concluído (tabela livros com FK para generos) |
| Etapa 2: StatusEmprestimo e Emprestimo | Concluído (tabela emprestimos com FKs para usuarios e livros) |
| Modelagem das 4 entidades | Concluída |
| Etapa 1.5: 4 Repositories, DTOs, GeneroService e GeneroController | Concluído (BUILD SUCCESS) |
| Testes T1, T2 e T3 (POST/GET /generos e /generos/arvore) | Concluído (201, 201, 200) |
| Etapa 1.6: cadastro de usuários (DTOs, UsuarioService, UsuarioController) | Concluído (BUILD SUCCESS) |
| Testes U1 a U9 (usuários) | Concluído (201, 201, 200, 409, 409, 200, 404, 400, 400) |
| Etapa 1.7: LivroDTO, LivroResponseDTO, LivroService e LivroController | Concluído (BUILD SUCCESS) |
| Testes L1 a L9 (livros) e seção 4.14 | Concluído (201, 201, 200, 409, 200, 404, 404, 400, 400; LivroFluxoTest passando) |
| Etapa 1.8: empréstimos e devoluções (DTOs, EmprestimoService, EmprestimoController) | Concluído (BUILD SUCCESS) |
| Testes E1 a E11 + regras extras (EmprestimoFluxoTest) e seção 4.15 | Concluído (fluxo ponta a ponta validado; 3 testes passando) |
| Etapa 1.9: Singleton ConfiguracoesBiblioteca (config/) + DebugController | Concluído (BUILD SUCCESS, 5 testes passando) |
| Testes S1 e S2 (Singleton) e seção 4.16 | Concluído (200 mesmaInstancia true, 200 configurações) |
| Etapa 1.10: Factory (Assinatura abstrata + Estudante/Professor + AssinaturaFactory) | Concluído (BUILD SUCCESS, 7 testes passando) |
| Testes F1 a F8 (Factory) e seção 4.17 | Concluído (200, 200, 200, 404, 201 prevista +28, 201 prevista +14, 200 multa 0, 200 multa 10.00) |
| Etapa 1.11: Strategy (MultaStrategy + estratégias Estudante/Professor + CalculadoraMulta) | Concluído (BUILD SUCCESS, 9 testes passando) |
| Testes M1 a M6 (Strategy) e seção 4.18 | Concluído (200 10.00, 200 5.00, 404, 400, 201, 200 multa 5.00) |
| Os 4 padrões GoF da AV2 (Singleton, Factory, Composite, Strategy) | Concluídos |
| Etapa 1.12: @RestControllerAdvice (ApiErrorHandler + 3 exceções do domínio) | Concluído (BUILD SUCCESS, 10 testes passando) |
| Testes X1 a X6 + coleção inteira (60 requisições) e seção 4.19 | Concluído (todo erro com erro + mensagem) |
| Etapa 1.13: Swagger/OpenAPI (springdoc 3.0.1, OpenApiConfig, anotações) e README.md | Concluído (BUILD SUCCESS, 11 testes passando) |
| Swagger UI, /api-docs, H2 Console e seção 4.20 | Concluído (8 grupos, 15 rotas; coleção de 60 requisições OK) |
| Etapa 1.14: slides bibliotech.html, roteiro, demonstração (Insomnia D1–D10), apoio da sabatina e repositório Git local | Concluído (seção 4.21) |
| Etapa 1.15: vídeo da demonstração (2:10, tela ampla), refinamentos visuais/didáticos, logos Fatec Jales/CPS e Roteiro de Estudo em PDF | Concluído (seção 4.22) |
| Próximo passo | Commitar atualizações no Git, publicar no GitHub, enviar slides + link e ensaiar com o PDF de estudo (12 min + 4 min sabatina) |
