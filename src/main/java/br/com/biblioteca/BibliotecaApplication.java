// Pacote raiz do projeto. Todos os outros pacotes (controller, model, service...)
// ficam DENTRO dele, e é por isso que o Spring consegue encontrá-los sozinho.
package br.com.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal: é o ponto de partida (start) de toda a API BiblioTech.
 *
 * O que faz: liga o servidor web embutido (Tomcat) na porta 8081,
 * conecta no banco H2 e carrega todas as classes do projeto.
 *
 * Ligação com o resto: a anotação @SpringBootApplication manda o Spring
 * vasculhar o pacote br.com.biblioteca e todos os subpacotes procurando
 * classes anotadas (@RestController, @Service, @Repository, @Entity...).
 * É assim que o StatusController é encontrado sem precisar ser registrado à mão.
 */
@SpringBootApplication // = @Configuration + @EnableAutoConfiguration + @ComponentScan
public class BibliotecaApplication {

	// Método main: é o que roda quando apertamos "Run" na IDE ou usamos ./mvnw spring-boot:run.
	public static void main(String[] args) {
		// Inicia o Spring: lê o application.properties, cria os objetos (beans)
		// e deixa a API escutando requisições HTTP.
		SpringApplication.run(BibliotecaApplication.class, args);
	}

}

