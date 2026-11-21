// Pacote model: classes que representam os dados do sistema.
package br.com.biblioteca.model;

/**
 * Enum com os tipos de usuário permitidos na biblioteca.
 *
 * Pra que serve: impede valores inválidos. Um usuário só pode ser
 * ESTUDANTE ou PROFESSOR (não dá pra gravar "aluno", "prof" etc.).
 *
 * Ligação:
 *  - Usuario.java usa este enum no campo "tipo" (gravado no banco como texto).
 *  - A AssinaturaFactory (Etapa 1.10) usa o tipo para criar a assinatura certa
 *    e a Strategy (Etapa 1.11) usa o nome do tipo para escolher o cálculo de multa.
 */
public enum TipoUsuario {
    ESTUDANTE,  // aluno da instituição
    PROFESSOR   // professor da instituição
}
