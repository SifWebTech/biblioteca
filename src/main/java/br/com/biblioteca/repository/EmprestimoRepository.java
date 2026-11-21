// Pacote repository: camada que conversa com o banco de dados.
package br.com.biblioteca.repository;

import br.com.biblioteca.model.Emprestimo;
import br.com.biblioteca.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository do Emprestimo.
 *
 * Ligação: usado pelo EmprestimoService para registrar empréstimos e devoluções,
 * listar o histórico de um usuário e checar o limite de empréstimos
 * (o limite virá do Singleton de configuração).
 */
public interface EmprestimoRepository
        extends JpaRepository<Emprestimo, Long> {

    // findByUsuarioId → navega Emprestimo.usuario.id
    // select * from emprestimos where usuario_id = ?
    List<Emprestimo> findByUsuarioId(Long usuarioId);

    // select count(*) from emprestimos where usuario_id = ? and status = ?
    // Ex.: quantos empréstimos ATIVOS o usuário tem? (para barrar quem passou do limite)
    long countByUsuarioIdAndStatus(
            Long usuarioId,
            StatusEmprestimo status
    );
}
