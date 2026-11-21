package br.com.biblioteca;

import br.com.biblioteca.config.ConfiguracoesBiblioteca;
import br.com.biblioteca.factory.AssinaturaFactory;
import br.com.biblioteca.model.TipoUsuario;
import br.com.biblioteca.model.assinatura.Assinatura;
import br.com.biblioteca.model.assinatura.AssinaturaEstudante;
import br.com.biblioteca.model.assinatura.AssinaturaProfessor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste do padrão GoF Factory (Etapa 1.10, Aula 10 Passos 3 a 5).
 *
 *  1. Unitário: a fábrica devolve a CLASSE certa para cada tipo, com prazo e limite certos.
 *  2. Rotas: GET /assinaturas, /assinaturas/{tipo} e tipo inválido → 404 (testes F1 a F4).
 *  3. Fluxo: professor recebe prazo de 28 dias e pode ter 5 empréstimos ativos (o 6º → 409).
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bibliotech_factory;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class AssinaturaFactoryTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void fabricaDeveCriarAClasseCertaParaCadaTipo() {
        // Fábrica "na mão", com o Singleton de configuração (valores-base 14 dias / 3 livros)
        AssinaturaFactory fabrica = new AssinaturaFactory(new ConfiguracoesBiblioteca());

        Assinatura estudante = fabrica.criar(TipoUsuario.ESTUDANTE);
        assertInstanceOf(AssinaturaEstudante.class, estudante);
        assertEquals(14, estudante.getPrazoDias());
        assertEquals(3, estudante.getLimiteEmprestimosAtivos());

        Assinatura professor = fabrica.criar("professor");   // texto em minúsculas também funciona
        assertInstanceOf(AssinaturaProfessor.class, professor);
        assertEquals(28, professor.getPrazoDias());
        assertEquals(5, professor.getLimiteEmprestimosAtivos());
    }

    @Test
    void rotasEFluxoDeEmprestimoDevemUsarAAssinatura() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        // F1: lista as duas assinaturas criadas pela fábrica
        mockMvc.perform(get("/assinaturas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].classeCriada").value("AssinaturaEstudante"))
                .andExpect(jsonPath("$[1].classeCriada").value("AssinaturaProfessor"));

        // F2 e F3: uma de cada
        mockMvc.perform(get("/assinaturas/ESTUDANTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prazoDias").value(14))
                .andExpect(jsonPath("$.limiteEmprestimosAtivos").value(3));
        mockMvc.perform(get("/assinaturas/professor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prazoDias").value(28))
                .andExpect(jsonPath("$.limiteEmprestimosAtivos").value(5));

        // F4: tipo fora da fábrica → 404
        mockMvc.perform(get("/assinaturas/ALUNO"))
                .andExpect(status().isNotFound());

        // Pré-condições do fluxo: gênero, professor Carlos e um livro com 10 exemplares
        postJson(mockMvc, "/generos", """
                {"nome": "Tecnologia", "descricao": "Computacao", "generoPaiId": null}
                """);
        postJson(mockMvc, "/usuarios", """
                {"nome": "Carlos Oliveira", "email": "carlos@bibliotech.com", "tipo": "PROFESSOR"}
                """);
        postJson(mockMvc, "/livros", """
                {"titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "9780132350884",
                 "anoPublicacao": 2008, "quantidadeTotal": 10, "generoId": 1}
                """);

        // F5: professor pega livro em 2026-11-01 → devolução prevista 28 dias depois (2026-11-29)
        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": 1, "livroId": 1, "dataEmprestimo": "2026-11-01"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dataPrevista").value("2026-11-29"));

        // Limite do professor = 5: mais 4 empréstimos passam (total 5 ativos)...
        for (int i = 0; i < 4; i++) {
            mockMvc.perform(post("/emprestimos")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"usuarioId": 1, "livroId": 1}
                                    """))
                    .andExpect(status().isCreated());
        }
        // ...e o 6º é recusado com 409
        mockMvc.perform(post("/emprestimos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"usuarioId": 1, "livroId": 1}
                                """))
                .andExpect(status().isConflict());
    }

    // Atalho: POST com JSON esperando 201 Created
    private void postJson(MockMvc mockMvc, String url, String json) throws Exception {
        mockMvc.perform(post(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content(json))
                .andExpect(status().isCreated());
    }
}
