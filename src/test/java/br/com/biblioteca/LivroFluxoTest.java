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
 * Teste de integração do fluxo de livros (Etapa 1.7: cenários L1 a L9 da coleção Insomnia).
 *
 * Sobe a aplicação completa com o banco H2 em memória e executa as requisições HTTP
 * na mesma ordem do roteiro manual, garantindo que cadastro, listagem, busca por id
 * e validações de negócio (409, 404, 400) funcionam de ponta a ponta.
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bibliotech_livros;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class LivroFluxoTest {

    @Autowired
    private WebApplicationContext context;

    @Test
    void deveValidarFluxoCompletoDeLivrosL1aL9() throws Exception {
        // Monta o MockMvc ligado ao contexto web completo do Spring (controllers, services e H2)
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        // Pré-condição (T1 e T2): cadastra Literatura (id 1) e Ficção (id 2)
        // para reproduzir a mesma numeração de IDs esperada pelos testes L1 e L2 no Insomnia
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

        // L1: cadastra o gênero raiz Tecnologia (deve receber id 3)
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
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.nome").value("Tecnologia"))
                .andExpect(jsonPath("$.generoPaiId").isEmpty());

        String jsonCleanCode = """
                {
                  "titulo": "Clean Code",
                  "autor": "Robert C. Martin",
                  "isbn": "9780132350884",
                  "anoPublicacao": 2008,
                  "quantidadeTotal": 5,
                  "generoId": 3
                }
                """;

        // L2: cadastra o livro Clean Code vinculado ao gênero Tecnologia (id 3)
        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content(jsonCleanCode))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Clean Code"))
                .andExpect(jsonPath("$.autor").value("Robert C. Martin"))
                .andExpect(jsonPath("$.isbn").value("9780132350884"))
                .andExpect(jsonPath("$.anoPublicacao").value(2008))
                .andExpect(jsonPath("$.quantidadeTotal").value(5))
                .andExpect(jsonPath("$.quantidadeDisponivel").value(5))
                .andExpect(jsonPath("$.generoId").value(3))
                .andExpect(jsonPath("$.generoNome").value("Tecnologia"));

        // L3: lista o catálogo de livros e confirma o livro cadastrado
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Clean Code"))
                .andExpect(jsonPath("$[0].quantidadeDisponivel").value(5));

        // L4: tenta cadastrar novamente o mesmo ISBN → 409 Conflict
        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content(jsonCleanCode))
                .andExpect(status().isConflict());

        // L5: busca o livro 1 por id → 200 OK
        mockMvc.perform(get("/livros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("9780132350884"))
                .andExpect(jsonPath("$.generoNome").value("Tecnologia"));

        // L6: busca um livro inexistente (999) → 404 Not Found
        mockMvc.perform(get("/livros/999"))
                .andExpect(status().isNotFound());

        // L7: tenta cadastrar livro com gênero inexistente (999) → 404 Not Found
        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "titulo": "Livro X",
                                  "autor": "Autor X",
                                  "isbn": "1111111111",
                                  "anoPublicacao": 2020,
                                  "quantidadeTotal": 2,
                                  "generoId": 999
                                }
                                """))
                .andExpect(status().isNotFound());

        // L8: tenta cadastrar livro com quantidadeTotal zero → 400 Bad Request (@Positive)
        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "titulo": "Livro Y",
                                  "autor": "Autor Y",
                                  "isbn": "2222222222",
                                  "anoPublicacao": 2020,
                                  "quantidadeTotal": 0,
                                  "generoId": 3
                                }
                                """))
                .andExpect(status().isBadRequest());

        // L9: tenta cadastrar livro sem título e sem generoId → 400 Bad Request (@NotBlank e @NotNull)
        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding("UTF-8")
                        .content("""
                                {
                                  "titulo": "",
                                  "autor": "Autor Z",
                                  "isbn": "3333333333",
                                  "anoPublicacao": 2020,
                                  "quantidadeTotal": 1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
