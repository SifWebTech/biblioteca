# 📚 BiblioTech — Backend API

Gestão de biblioteca: catálogo de livros, empréstimos e multas. Backend monolítico MVC em Spring Boot.

**Java 21 LTS | Spring Boot 4.1.2 | Versão 0.9.0 | Status: AV2 (Opção B) concluída**

Repositório: https://github.com/SifWebTech/biblioteca

## Sobre

Trabalho da AV2 da disciplina **Desenvolvimento para Servidores II** (FATEC, 5º semestre, Prof. James Campos), Opção B: *BiblioTech — Gestão de Biblioteca*. A API cadastra gêneros, usuários e livros, controla empréstimos e devoluções com baixa e reposição de estoque e calcula multa por atraso, aplicando os quatro padrões GoF pedidos.

- **Stack:** Java 21 LTS · Spring Boot 4.1.2 · Maven · Spring Data JPA · H2 (em memória) · Jakarta Validation · springdoc-openapi 3.0.1
- **Pacote base:** `br.com.biblioteca` · **Porta:** `8081`

## Como rodar

```bash
./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run
```

| O quê | Endereço |
|---|---|
| API | http://localhost:8081 |
| Swagger UI | http://localhost:8081/swagger-ui.html |
| OpenAPI JSON | http://localhost:8081/api-docs |
| H2 Console | http://localhost:8081/h2-console (JDBC: `jdbc:h2:mem:bibliotech` · user: `sa` · senha: vazia) |

Testes automatizados (11 testes, cada um com banco H2 próprio):

```bash
./mvnw clean test
```

Testes manuais: importar `insomnia/BiblioTech-Insomnia.json` no Insomnia e executar as pastas **em ordem** (o banco é em memória e os ids dependem da ordem).

## Rotas principais

| Grupo | Rotas |
|---|---|
| Status | `GET /api/status` |
| Gêneros | `POST /generos` · `GET /generos` · `GET /generos/arvore` |
| Usuários | `POST /usuarios` · `GET /usuarios` · `GET /usuarios/{id}` |
| Livros | `POST /livros` · `GET /livros` · `GET /livros/{id}` |
| Empréstimos | `POST /emprestimos` · `GET /emprestimos[?usuarioId=]` · `GET /emprestimos/{id}` · `PATCH /emprestimos/{id}/devolucao` |
| Assinaturas | `GET /assinaturas` · `GET /assinaturas/{tipo}` |
| Multas | `GET /multas/simular?tipo=&diasAtraso=` |
| Diagnóstico | `GET /debug/instancias` · `GET /debug/configuracoes` |

Contrato completo e testável no Swagger UI.

## Contrato de erros

Todos os erros saem no mesmo formato, pelo `ApiErrorHandler` (`@RestControllerAdvice`):

| Situação | Status | Corpo |
|---|---|---|
| DTO inválido (`@Valid`) | 400 | `{"erro":"validacao","mensagem":"campo: msg \| ..."}` |
| JSON malformado ou enum inexistente | 400 | `{"erro":"json_invalido","mensagem":"..."}` |
| Parâmetro de URL ausente ou inválido | 400 | `{"erro":"parametro_invalido","mensagem":"..."}` |
| Regra de entrada (ex.: data de devolução anterior) | 400 | `{"erro":"requisicao_invalida","mensagem":"..."}` |
| Recurso inexistente | 404 | `{"erro":"nao_encontrado","mensagem":"..."}` |
| Regra de negócio (duplicado, sem estoque, limite, já devolvido) | 409 | `{"erro":"regra_de_negocio","mensagem":"..."}` |

## Padrões GoF aplicados

| Padrão | Requisito | Implementação |
|---|---|---|
| **Singleton** | Configuração do sistema (prazos, limites) | `config/ConfiguracoesBiblioteca` (bean singleton imutável: prazo 14 dias, limite 3, multa R$ 2,00/dia) |
| **Factory** | Tipos de assinatura (estudante, professor) | `factory/AssinaturaFactory` cria `AssinaturaEstudante` (14 dias, 3 livros) ou `AssinaturaProfessor` (28 dias, 5 livros) |
| **Composite** | Gêneros e subgêneros literários | `model/Genero` (gênero pai + subgêneros), `GET /generos/arvore` |
| **Strategy** | Multa por tipo de usuário | `strategy/CalculadoraMulta` escolhe `MultaEstudanteStrategy` (R$ 2,00/dia) ou `MultaProfessorStrategy` (R$ 1,00/dia) |

## Regras de negócio

- **Estoque:** só empresta com exemplar disponível (senão 409); baixa 1 no empréstimo e repõe 1 na devolução.
- **Limite e prazo:** definidos pela assinatura do usuário (Factory).
- **Multa:** dias de atraso × diária da estratégia do tipo de usuário (Strategy); devolução no prazo = R$ 0,00.
- **Unicidade:** e-mail de usuário e ISBN de livro não se repetem (409).
- Não é possível devolver duas vezes (409) nem com data anterior ao empréstimo (400).

## Estrutura

```text
src/main/java/br/com/biblioteca/
├── config/       ConfiguracoesBiblioteca (Singleton), OpenApiConfig
├── controller/   Status, Genero, Usuario, Livro, Emprestimo, Assinatura, Multa, Debug
├── dto/          records de entrada e saída (com @Schema)
├── exception/    ResourceNotFound, RegraDeNegocio, RequisicaoInvalida, ApiErrorHandler
├── factory/      AssinaturaFactory
├── model/        Usuario, TipoUsuario, Genero, Livro, Emprestimo, StatusEmprestimo
│   └── assinatura/  Assinatura, AssinaturaEstudante, AssinaturaProfessor
├── repository/   Usuario, Genero, Livro, Emprestimo (Spring Data JPA)
├── service/      Genero, Usuario, Livro, Emprestimo (regras de negócio)
└── strategy/     MultaStrategy, MultaEstudanteStrategy, MultaProfessorStrategy, CalculadoraMulta
```

## Apresentação (AV2)

Slides do seminário em `bibliotech.html` (17 slides, soma exata de 12:00, com logos institucionais Fatec Jales / CPS): abrir no notebook (painel do apresentador com cronômetro no cabeçalho, próximo slide no topo e abas de roteiro didático, sabatina e técnico) e clicar em **📺 Abrir tela da TV** para a janela que vai para a TV por cabo HDMI ou Wi-Fi (só os slides, sincronizada). A demonstração completa (D1–D10) está gravada no sistema real em `video/BiblioTech-Demonstracao.mp4` (2:10, slide 15 em tela ampla), mantendo a pasta **"0 - AV2 Demonstracao"** do Insomnia como reserva para a sabatina.

## Documentação

- **Documentação completa no modelo de TG da Fatec (ABNT):** [`docs/TG/BiblioTech-Documentacao-TG.pdf`](docs/TG/BiblioTech-Documentacao-TG.pdf) — introdução, fundamentação teórica, requisitos, arquitetura, modelo de dados, contrato da API, os 4 padrões GoF com código e diagramas UML, resultados dos testes e da demonstração, limitações e trabalhos futuros. Fonte LaTeX (abnTeX2) em `docs/TG/fonte/`.
- Passo a passo completo de cada etapa, com aula de referência, código comentado, testes e histórico completo: `docs/BiblioTech-Documentacao.md` e `docs/BiblioTech-Documentacao.docx`.
- Roteiro de estudo completo para todos os integrantes do grupo (ordem Erickson → Felipe → Haru → Larissa, o que cada slide apresenta e guia de sabatina cruzada): `docs/BiblioTech-Roteiro-de-Estudo-AV2.pdf`.

## Próximos passos

- Migrações de banco com Flyway (substitui `ddl-auto=update`) — Aula 13
- Autenticação com Spring Security + JWT — Aulas 14 e 15
- Versionamento de rotas com prefixo `/api/v1`

## Licença

Projeto acadêmico — uso educacional.
