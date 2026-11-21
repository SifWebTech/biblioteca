package br.com.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de integração do fluxo de empréstimos e devoluções (Etapa 1.8: cenários E1 a E11 + regras extras).
 *
 * Cobre de ponta a ponta: cadastro de gêneros, usuários e livros, realização de empréstimo,
 * baixa e reposição de estoque, cálculo de atraso e multa na devolução, validações 400/404/409,
 * estoque zerado e limite de empréstimos ativos.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bibliotech_emprestimos;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class EmprestimoFluxoTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void deveValidarFluxoCompletoDeEmprestimosEDevolucoes() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        // Pré-condições: gêneros (T1, T2, L1), usuários (U1, U2) e livro Clean Code (L2)
        mockMvc.perform(post("/generos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "nome": "Literatura",
                                  "descricao": "Acervo literario geral",
                                  "generoPaiId": null
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(post("/generos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "nome": "Ficção",
                                  "descricao": "Obras de ficção",
                                  "generoPaiId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(post("/generos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "nome": "Tecnologia",
                                  "descricao": "Livros de computacao e informatica",
                                  "generoPaiId": null
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3));

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "nome": "Ana Silva",
                                  "email": "ana@bibliotech.com",
                                  "tipo": "ESTUDANTE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(post("/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "nome": "Carlos Oliveira",
                                  "email": "carlos@bibliotech.com",
                                  "tipo": "PROFESSOR"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "titulo": "Clean Code",
                                  "autor": "Robert C. Martin",
                                  "isbn": "9780132350884",
                                  "anoPublicacao": 2008,
                                  "quantidadeTotal": 5,
                                  "generoId": 3
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.quantidadeDisponivel").value(5));

        // E1: Ana pega Clean Code em 2026-11-01 → prazo 14 dias (2026-11-15), status ATIVO
        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 1,
                                  "livroId": 1,
                                  "dataEmprestimo": "2026-11-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.usuarioNome").value("Ana Silva"))
                .andExpect(jsonPath("$.usuarioTipo").value("ESTUDANTE"))
                .andExpect(jsonPath("$.livroTitulo").value("Clean Code"))
                .andExpect(jsonPath("$.dataEmprestimo").value("2026-11-01"))
                .andExpect(jsonPath("$.dataPrevista").value("2026-11-15"))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.valorMulta").value(0.0));

        // E2: confere que o estoque do livro baixou de 5 para 4
        mockMvc.perform(get("/livros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeTotal").value(5))
                .andExpect(jsonPath("$.quantidadeDisponivel").value(4));

        // E3: lista todos os empréstimos
        mockMvc.perform(get("/emprestimos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // E4: histórico por usuário, busca por id e consultas 404
        mockMvc.perform(get("/emprestimos?usuarioId=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].usuarioId").value(1));

        mockMvc.perform(get("/emprestimos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        mockMvc.perform(get("/emprestimos/999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/emprestimos?usuarioId=999"))
                .andExpect(status().isNotFound());

        // E5: Ana devolve em 2026-11-19 (4 dias após 2026-11-15) → multa R$ 8,00
        mockMvc.perform(patch("/emprestimos/1/devolucao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "dataDevolucao": "2026-11-19"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DEVOLVIDO"))
                .andExpect(jsonPath("$.dataDevolucao").value("2026-11-19"))
                .andExpect(jsonPath("$.diasAtraso").value(4))
                .andExpect(jsonPath("$.valorMulta").value(8.0));

        // E6: confere que o estoque voltou de 4 para 5
        mockMvc.perform(get("/livros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeDisponivel").value(5));

        // E7: tentar devolver novamente → 409 Conflict
        mockMvc.perform(patch("/emprestimos/1/devolucao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "dataDevolucao": "2026-11-20"
                                }
                                """))
                .andExpect(status().isConflict());

        // E8: empréstimo com usuário inexistente (999) → 404 Not Found
        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 999,
                                  "livroId": 1
                                }
                                """))
                .andExpect(status().isNotFound());

        // E9: empréstimo com livro inexistente (999) → 404 Not Found
        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 1,
                                  "livroId": 999
                                }
                                """))
                .andExpect(status().isNotFound());

        // E10: empréstimo sem usuarioId e livroId → 400 Bad Request
        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("{}"))
                .andExpect(status().isBadRequest());

        // E11: devolução de empréstimo inexistente (999) → 404 Not Found
        mockMvc.perform(patch("/emprestimos/999/devolucao"))
                .andExpect(status().isNotFound());

        // Extra 1: data de devolução anterior ao empréstimo (400) e devolução no prazo (multa 0.0)
        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 2,
                                  "livroId": 1,
                                  "dataEmprestimo": "2026-11-10"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(patch("/emprestimos/2/devolucao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "dataDevolucao": "2026-11-05"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/emprestimos/2/devolucao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "dataDevolucao": "2026-11-15"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DEVOLVIDO"))
                .andExpect(jsonPath("$.diasAtraso").value(0))
                .andExpect(jsonPath("$.valorMulta").value(0.0));

        // Extra 2: estoque zerado → 409 Conflict
        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "titulo": "Domain-Driven Design",
                                  "autor": "Eric Evans",
                                  "isbn": "9780321125217",
                                  "anoPublicacao": 2003,
                                  "quantidadeTotal": 1,
                                  "generoId": 3
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 1,
                                  "livroId": 2
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3));

        mockMvc.perform(get("/livros/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeDisponivel").value(0));

        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 2,
                                  "livroId": 2
                                }
                                """))
                .andExpect(status().isConflict());

        // Extra 3: limite de 3 empréstimos ativos → 4º falha com 409; devolve 1 sem corpo JSON → libera vaga
        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 1,
                                  "livroId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4));

        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 1,
                                  "livroId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));

        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 1,
                                  "livroId": 1
                                }
                                """))
                .andExpect(status().isConflict());

        // Devolve o empréstimo 4 sem corpo JSON (testa @RequestBody(required = false))
        mockMvc.perform(patch("/emprestimos/4/devolucao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DEVOLVIDO"));

        // Agora Ana volta a ter 2 ativos e consegue fazer o empréstimo 6
        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "usuarioId": 1,
                                  "livroId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(6));
    }
}
