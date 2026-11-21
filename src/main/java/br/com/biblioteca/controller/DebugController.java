// Pacote controller: camada que recebe as requisições HTTP.
package br.com.biblioteca.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import br.com.biblioteca.config.ConfiguracoesBiblioteca;
import br.com.biblioteca.service.EmprestimoService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;   // Mapa que mantém a ordem dos campos no JSON
import java.util.Map;

/**
 * Controller de DIAGNÓSTICO do padrão Singleton (Aula 10, Passo 2).
 *
 * Pra que serve: provar na demonstração que ConfiguracoesBiblioteca é uma
 * instância ÚNICA. O mesmo bean é injetado em dois lugares diferentes
 * (aqui no controller e dentro do EmprestimoService); se o identityHashCode
 * for igual nos dois, é o mesmo objeto na memória.
 *
 * Rotas:
 *  - GET /debug/instancias    → compara os hashes (mesmaInstancia: true)
 *  - GET /debug/configuracoes → mostra os valores centralizados (prazo, limite, multa)
 *
 * Observação: é provisório/didático; em produção esse controller seria removido.
 */
@RestController
@RequestMapping("/debug")
@Tag(name = "Diagnostico")          // grupo no Swagger UI (Aula 12)
public class DebugController {

    private final ConfiguracoesBiblioteca configuracoes;    // 1º ponto de injeção
    private final EmprestimoService emprestimoService;      // contém o 2º ponto de injeção

    // Injeção pelo construtor: o Spring entrega o MESMO bean de configuração aos dois
    public DebugController(ConfiguracoesBiblioteca configuracoes,
                           EmprestimoService emprestimoService) {
        this.configuracoes = configuracoes;
        this.emprestimoService = emprestimoService;
    }

    /** Prova da instância única (teste S1 no Insomnia). */
    @GetMapping("/instancias")
    @Operation(summary = "Prova do Singleton",
               description = "Compara o identityHashCode da configuracao no controller e no EmprestimoService (mesmaInstancia: true).")
    @ApiResponse(responseCode = "200", description = "Hashes comparados")
    public Map<String, Object> instancias() {
        long hashController = System.identityHashCode(configuracoes);
        long hashService = emprestimoService.identityHashCodeConfiguracoes();

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("hashNoController", hashController);
        resposta.put("hashNoEmprestimoService", hashService);
        resposta.put("mesmaInstancia", hashController == hashService);
        resposta.put("explicacao", "Escopo padrao do Spring e singleton: 1 instancia por container");
        return resposta;
    }

    /** Mostra os parâmetros centralizados no Singleton (teste S2 no Insomnia). */
    @GetMapping("/configuracoes")
    @Operation(summary = "Configuracoes centralizadas (Singleton)",
               description = "Prazo, limite e multa diaria padrao.")
    @ApiResponse(responseCode = "200", description = "Configuracoes retornadas")
    public Map<String, Object> configuracoes() {
        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("nomeBiblioteca", configuracoes.getNomeBiblioteca());
        resposta.put("moeda", configuracoes.getMoeda());
        resposta.put("prazoPadraoDias", configuracoes.getPrazoPadraoDias());
        resposta.put("limiteEmprestimosAtivos", configuracoes.getLimiteEmprestimosAtivos());
        resposta.put("multaDiariaPadrao", configuracoes.getMultaDiariaPadrao());
        return resposta;
    }
}
