package br.com.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste da documentação OpenAPI / Swagger (Etapa 1.13, Aula 12).
 *
 * Confere que o springdoc gera a especificação em /api-docs com o título,
 * os grupos (tags), as rotas principais e os exemplos dos DTOs.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bibliotech_openapi;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class OpenApiDocumentacaoTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void especificacaoOpenApiDeveDescreverAApi() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        mockMvc.perform(get("/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("BiblioTech API"))
                .andExpect(jsonPath("$.info.version").value("0.9.0"))
                // grupos declarados no OpenApiConfig
                .andExpect(jsonPath("$.tags[*].name").value(hasItems(
                        "Generos", "Usuarios", "Livros", "Emprestimos", "Assinaturas", "Multas")))
                // rotas principais documentadas
                .andExpect(jsonPath("$.paths['/emprestimos'].post.summary").value("Realizar emprestimo"))
                .andExpect(jsonPath("$.paths['/emprestimos/{id}/devolucao'].patch.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/generos/arvore'].get.tags[0]").value("Generos"))
                .andExpect(jsonPath("$.paths['/multas/simular'].get.parameters[*].name").value(hasItems("tipo", "diasAtraso")))
                // exemplo vindo do @Schema do LivroDTO
                .andExpect(jsonPath("$.components.schemas.LivroDTO.properties.titulo.example").value("Clean Code"));
    }
}
