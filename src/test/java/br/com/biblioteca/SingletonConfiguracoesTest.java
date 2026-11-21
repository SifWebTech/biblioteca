package br.com.biblioteca;

import br.com.biblioteca.config.ConfiguracoesBiblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste do padrão GoF Singleton (Etapa 1.9, Aula 10).
 *
 * Prova de duas formas que ConfiguracoesBiblioteca é instância única:
 *  1. Pedindo o bean duas vezes ao container do Spring → mesmo objeto (assertSame).
 *  2. Pela rota GET /debug/instancias (teste S1 do Insomnia) → mesmaInstancia: true.
 * Também confere os valores centralizados em GET /debug/configuracoes (teste S2).
 */
@SpringBootTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bibliotech_singleton;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SingletonConfiguracoesTest {

    @Autowired
    private ApplicationContext applicationContext;   // o "container" do Spring

    @Autowired
    private WebApplicationContext context;

    @Test
    void containerDeveEntregarSempreAMesmaInstancia() {
        ConfiguracoesBiblioteca primeira = applicationContext.getBean(ConfiguracoesBiblioteca.class);
        ConfiguracoesBiblioteca segunda = applicationContext.getBean(ConfiguracoesBiblioteca.class);

        assertSame(primeira, segunda);   // mesmo objeto na memória, não apenas "iguais"
    }

    @Test
    void rotasDeDebugDevemProvarSingletonEMostrarConfiguracoes() throws Exception {
        MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();

        // S1: prova da instância única
        mockMvc.perform(get("/debug/instancias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mesmaInstancia").value(true));

        // S2: valores centralizados no Singleton
        mockMvc.perform(get("/debug/configuracoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeBiblioteca").value("BiblioTech"))
                .andExpect(jsonPath("$.prazoPadraoDias").value(14))
                .andExpect(jsonPath("$.limiteEmprestimosAtivos").value(3))
                .andExpect(jsonPath("$.multaDiariaPadrao").value(2.00));
    }
}
