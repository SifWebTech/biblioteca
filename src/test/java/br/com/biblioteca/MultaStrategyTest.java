package br.com.biblioteca;

import br.com.biblioteca.strategy.CalculadoraMulta;
import br.com.biblioteca.strategy.MultaEstudanteStrategy;
import br.com.biblioteca.strategy.MultaProfessorStrategy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste do padrão GoF Strategy (Etapa 1.11, Aula 11).
 *
 *  1. Contexto: o Map injetado pelo Spring contém as duas estratégias e cada uma calcula do seu jeito.
 *  2. Rotas: GET /multas/simular (testes M1 a M4).
 *  3. Fluxo: mesma quantidade de dias de atraso → estudante paga R$ 10,00 e professor R$ 5,00.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bibliotech_strategy;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class MultaStrategyTest {

    @Autowired
    private CalculadoraMulta calculadoraMulta;

    @Autowired
    private WebApplicationContext context;

    @Test
    void contextoDeveEscolherAEstrategiaPeloTipo() {
        assertInstanceOf(MultaEstudanteStrategy.class, calculadoraMulta.estrategiaPara("ESTUDANTE"));
        assertInstanceOf(MultaProfessorStrategy.class, calculadoraMulta.estrategiaPara("professor"));

        // Mesma entrada (5 dias), comportamentos diferentes
        assertEquals(new BigDecimal("10.00"), calculadoraMulta.calcular("ESTUDANTE", 5));
        assertEquals(new BigDecimal("5.00"), calculadoraMulta.calcular("PROFESSOR", 5));
        assertEquals(new BigDecimal("0.00"), calculadoraMulta.calcular("PROFESSOR", 0));
    }

    @Test
    void rotasEDevolucaoDevemUsarAEstrategiaDoUsuario() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        // M1 a M4: simulação
        mockMvc.perform(get("/multas/simular").param("tipo", "ESTUDANTE").param("diasAtraso", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estrategiaUsada").value("MultaEstudanteStrategy"))
                .andExpect(jsonPath("$.valorMulta").value(10.00));
        mockMvc.perform(get("/multas/simular").param("tipo", "professor").param("diasAtraso", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estrategiaUsada").value("MultaProfessorStrategy"))
                .andExpect(jsonPath("$.valorMulta").value(5.00));
        mockMvc.perform(get("/multas/simular").param("tipo", "VISITANTE").param("diasAtraso", "5"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/multas/simular").param("tipo", "ESTUDANTE").param("diasAtraso", "-1"))
                .andExpect(status().isBadRequest());

        // Pré-condições: gênero, estudante Ana (1), professor Carlos (2), livro com 5 exemplares
        postJson(mockMvc, "/generos", """
                {"nome": "Tecnologia", "descricao": "Computacao", "generoPaiId": null}
                """);
        postJson(mockMvc, "/usuarios", """
                {"nome": "Ana Silva", "email": "ana@bibliotech.com", "tipo": "ESTUDANTE"}
                """);
        postJson(mockMvc, "/usuarios", """
                {"nome": "Carlos Oliveira", "email": "carlos@bibliotech.com", "tipo": "PROFESSOR"}
                """);
        postJson(mockMvc, "/livros", """
                {"titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "9780132350884",
                 "anoPublicacao": 2008, "quantidadeTotal": 5, "generoId": 1}
                """);

        // Ana: prazo 14 dias (01/11 → 15/11), devolve 20/11 → 5 dias → R$ 10,00
        postJson(mockMvc, "/emprestimos", """
                {"usuarioId": 1, "livroId": 1, "dataEmprestimo": "2026-11-01"}
                """);
        // Carlos: prazo 28 dias (01/10 → 29/10), devolve 03/11 → 5 dias → R$ 5,00
        postJson(mockMvc, "/emprestimos", """
                {"usuarioId": 2, "livroId": 1, "dataEmprestimo": "2026-10-01"}
                """);

        mockMvc.perform(patch("/emprestimos/1/devolucao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dataDevolucao": "2026-11-20"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diasAtraso").value(5))
                .andExpect(jsonPath("$.valorMulta").value(10.00));

        mockMvc.perform(patch("/emprestimos/2/devolucao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"dataDevolucao": "2026-11-03"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diasAtraso").value(5))
                .andExpect(jsonPath("$.valorMulta").value(5.00));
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
