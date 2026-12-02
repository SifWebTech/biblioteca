// Pacote config: configurações centrais do sistema (padrão GoF Singleton, Aula 10).
package br.com.biblioteca.config;

import jakarta.annotation.PostConstruct;      // Roda um método logo depois que o Spring cria o objeto
import org.slf4j.Logger;                      // Log no console
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;                  // Tipo certo para dinheiro

/**
 * PADRÃO GoF SINGLETON — configuração única da biblioteca (prazos, limites e multa).
 *
 * O que faz: reúne em UM lugar só os parâmetros de funcionamento da BiblioTech,
 * que antes eram constantes soltas dentro do EmprestimoService.
 *
 * Por que é Singleton: @Component tem escopo padrão SINGLETON no Spring, ou seja,
 * o container cria UMA única instância e entrega essa mesma instância para todo
 * mundo que pedir (EmprestimoService, DebugController...).
 *
 * Singleton no Spring x Singleton GoF clássico (Aula 10):
 *  - GoF clássico: construtor privado + getInstance() estático.
 *  - No Spring NÃO fazemos isso: quem garante a instância única é o container,
 *    e assim mantemos injeção de dependência e testabilidade.
 *
 * Regra de ouro: bean singleton é compartilhado por todas as requisições,
 * então ele é IMUTÁVEL (todos os campos são final e não há setters).
 *
 * Ligação:
 *  - EmprestimoService usa prazo, limite e multa ao emprestar e devolver.
 *  - DebugController prova que existe só uma instância (GET /debug/instancias)
 *    e mostra os valores (GET /debug/configuracoes).
 *  - Próximas etapas: a Factory (assinaturas) e a Strategy (multa) vão ler
 *    os valores-base daqui.
 */
@Component   // Escopo padrão do Spring: SINGLETON (1 instância por container)
public class ConfiguracoesBiblioteca {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracoesBiblioteca.class);

    // Valores fixos e imutáveis (final): ninguém consegue alterar depois de criado
    private final String nomeBiblioteca = "BiblioTech";
    private final String moeda = "BRL";
    private final int prazoPadraoDias = 14;                              // dias para devolver
    private final int limiteEmprestimosAtivos = 3;                       // máximo de livros com o usuário
    private final BigDecimal multaDiariaPadrao = new BigDecimal("2.00"); // R$ por dia de atraso

    // Executa uma única vez, quando o Spring cria o bean: o log aparece UMA vez no console
    @PostConstruct
    void logInstancia() {
        log.info("ConfiguracoesBiblioteca criada: identityHashCode={}", System.identityHashCode(this));
    }

    // Apenas getters (sem setters = imutável)
    public String getNomeBiblioteca() { return nomeBiblioteca; }
    public String getMoeda() { return moeda; }
    public int getPrazoPadraoDias() { return prazoPadraoDias; }
    public int getLimiteEmprestimosAtivos() { return limiteEmprestimosAtivos; }
    public BigDecimal getMultaDiariaPadrao() { return multaDiariaPadrao; }
}
