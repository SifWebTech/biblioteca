// Pacote factory: fábricas de objetos (padrão GoF Factory, Aula 10 Passo 4).
package br.com.biblioteca.factory;

import br.com.biblioteca.exception.RequisicaoInvalidaException;
import br.com.biblioteca.exception.ResourceNotFoundException;
import br.com.biblioteca.config.ConfiguracoesBiblioteca;
import br.com.biblioteca.model.TipoUsuario;
import br.com.biblioteca.model.assinatura.Assinatura;
import br.com.biblioteca.model.assinatura.AssinaturaEstudante;
import br.com.biblioteca.model.assinatura.AssinaturaProfessor;

import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * PADRÃO GoF FACTORY — cria o tipo de assinatura certo (estudante ou professor).
 *
 * O que faz: o cliente (EmprestimoService, AssinaturaController) só diz
 * "quero a assinatura do tipo X"; a FÁBRICA decide QUAL classe concreta
 * instanciar e COM QUAIS valores. Ninguém mais escreve "new AssinaturaProfessor(...)".
 *
 * Vantagem: novo tipo de assinatura (ex.: FUNCIONARIO) = mudança APENAS aqui
 * (e no enum), sem mexer em services e controllers.
 *
 * Ligação com o Singleton: os valores-base (prazo 14, limite 3) vêm do
 * ConfiguracoesBiblioteca injetado; cada assinatura aplica sua regra sobre eles.
 *
 * Java 21: switch em expressão com "->" (sem fall-through). Como o switch é sobre
 * um enum, o compilador exige que TODOS os tipos sejam tratados (exaustivo).
 */
@Component   // Também é um bean singleton do Spring (fábrica sem estado)
public class AssinaturaFactory {

    private final ConfiguracoesBiblioteca configuracoes;   // Singleton com os valores-base

    public AssinaturaFactory(ConfiguracoesBiblioteca configuracoes) {
        this.configuracoes = configuracoes;
    }

    /** Cria a assinatura a partir do tipo do usuário (usado no empréstimo). */
    public Assinatura criar(TipoUsuario tipo) {
        if (tipo == null) {
            throw new RequisicaoInvalidaException("Tipo de usuario obrigatorio");
        }

        int prazoBase = configuracoes.getPrazoPadraoDias();
        int limiteBase = configuracoes.getLimiteEmprestimosAtivos();

        return switch (tipo) {
            case ESTUDANTE -> new AssinaturaEstudante(prazoBase, limiteBase);
            case PROFESSOR -> new AssinaturaProfessor(prazoBase, limiteBase);
        };
    }

    /**
     * Cria a assinatura a partir de um texto vindo da URL (GET /assinaturas/{tipo}).
     * Aceita maiúsculas ou minúsculas. Tipo desconhecido → 404 (igual ao "Cupom inválido" da Aula 10).
     */
    public Assinatura criar(String tipo) {
        String normalizado = tipo == null ? "" : tipo.trim().toUpperCase(Locale.ROOT);
        try {
            return criar(TipoUsuario.valueOf(normalizado));
        } catch (IllegalArgumentException e) {
            throw new ResourceNotFoundException("Assinatura invalida: " + tipo);
        }
    }
}
