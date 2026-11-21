// Pacote config: configurações centrais do sistema.
package br.com.biblioteca.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuração do Swagger / OpenAPI (Aula 12, Passo 1).
 *
 * O que faz: define o "cabeçalho" da documentação gerada pelo springdoc-openapi
 * (título, versão, descrição) e os GRUPOS (tags) em que as rotas aparecem no
 * Swagger UI (http://localhost:8081/swagger-ui.html).
 *
 * Como funciona: o springdoc lê os controllers e as anotações @Tag, @Operation,
 * @ApiResponse e @Schema e monta a especificação OpenAPI sozinho
 * (http://localhost:8081/api-docs). Este @Bean só completa as informações gerais.
 *
 * Ligação: cada controller usa @Tag(name = "...") com um dos nomes abaixo.
 */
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
                .tags(List.of(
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
