package br.com.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste do tratamento central de erros (@RestControllerAdvice, Aula 08 Passo 7).
 *
 * Confere que cada tipo de erro volta com o status certo E com o JSON padrão
 * { "erro": "...", "mensagem": "..." } explicando o problema.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bibliotech_erros;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ApiErrorHandlerTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void errosDevemVoltarComStatusEMensagem() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        // 404 — recurso inexistente
        mockMvc.perform(get("/livros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("nao_encontrado"))
                .andExpect(jsonPath("$.mensagem").value("Livro nao encontrado"));

        // 409 — regra de negócio (e-mail duplicado)
        String ana = """
                {"nome": "Ana Silva", "email": "ana@bibliotech.com", "tipo": "ESTUDANTE"}
                """;
        mockMvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content(ana))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content(ana))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("regra_de_negocio"))
                .andExpect(jsonPath("$.mensagem").value("Email ja cadastrado"));

        // 400 — @Valid falhou: lista os campos com erro
        mockMvc.perform(post("/emprestimos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("validacao"));

        // 400 — JSON com valor de enum inexistente (tipo "ALUNO")
        mockMvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Bia", "email": "bia@bibliotech.com", "tipo": "ALUNO"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("json_invalido"));

        // 400 — regra de entrada verificada no service (dias negativos)
        mockMvc.perform(get("/multas/simular").param("tipo", "ESTUDANTE").param("diasAtraso", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("requisicao_invalida"))
                .andExpect(jsonPath("$.mensagem").value("Dias de atraso nao pode ser negativo"));

        // 400 — parâmetro de URL com tipo errado e parâmetro ausente
        mockMvc.perform(get("/multas/simular").param("tipo", "ESTUDANTE").param("diasAtraso", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("parametro_invalido"))
                .andExpect(jsonPath("$.mensagem").value("Parametro ausente ou invalido: diasAtraso"));
        mockMvc.perform(get("/multas/simular").param("diasAtraso", "5"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parametro ausente ou invalido: tipo"));
    }
}
