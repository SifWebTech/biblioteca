// Pacote dto: objetos que entram e saem da API.
package br.com.biblioteca.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * DTO RECURSIVO da árvore de gêneros (padrão Composite, Aula 11).
 *
 * O campo "subgeneros" é uma lista do PRÓPRIO tipo GeneroArvoreDTO. Assim um nó
 * pode conter outros nós, em quantos níveis existirem:
 * Literatura → Ficção → Fantasia → ...
 *
 * Ligação: montado pelo GeneroService.montarArvore() (recursivo) e devolvido
 * pelo GET /generos/arvore do GeneroController.
 */
@Schema(description = "No da arvore de generos (Composite): folha=true quando nao tem subgeneros")
public record GeneroArvoreDTO(
        Long id,
        String nome,
        String descricao,
        boolean folha,                       // true = não tem subgêneros (folha); false = composto
        List<GeneroArvoreDTO> subgeneros     // filhos, com a mesma estrutura (recursão)
) {
}
