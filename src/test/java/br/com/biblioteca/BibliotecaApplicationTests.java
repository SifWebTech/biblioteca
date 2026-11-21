package br.com.biblioteca;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Teste automatizado básico (JUnit 5).
 * Sobe a aplicação inteira e verifica se tudo carrega sem erro:
 * application.properties, conexão com o H2, controllers e futuras camadas.
 * Roda com ./mvnw test ou pelo botão de teste da IDE.
 */
@SpringBootTest   // Sobe o contexto completo do Spring, igual à aplicação real
class BibliotecaApplicationTests {

	@Test
	void contextLoads() {
		// Vazio de propósito: se o Spring subir sem erro, o teste passa
	}

}
