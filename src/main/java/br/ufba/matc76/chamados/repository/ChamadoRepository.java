package br.ufba.matc76.chamados.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import br.ufba.matc76.chamados.model.Chamado;
import br.ufba.matc76.chamados.model.Prioridade;
import br.ufba.matc76.chamados.model.Status;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {
    List<Chamado> findBySetorIgnoreCase(String setor);
    List<Chamado> findByPrioridade(Prioridade prioridade);
    List<Chamado> findByTituloContainingIgnoreCase(String texto);
    List<Chamado> findByPrioridadeAndStatusNot(Prioridade prioridade, Status status);
    long countByStatus(Status status);
}
