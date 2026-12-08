package br.ufba.matc76.chamados.dto;

import br.ufba.matc76.chamados.model.Chamado;
import br.ufba.matc76.chamados.model.Prioridade;
import br.ufba.matc76.chamados.model.Status;

// Formato JSON devolvido pela API (mesmo do Trabalho 01)
public record ChamadoSaidaDTO(Long id, String titulo, String solicitante, String setor,
                              Prioridade prioridade, Status status) {
    public static ChamadoSaidaDTO de(Chamado chamado) {
        return new ChamadoSaidaDTO(chamado.getId(), chamado.getTitulo(), chamado.getSolicitante(),
                chamado.getSetor(), chamado.getPrioridade(), chamado.getStatus());
    }
}
