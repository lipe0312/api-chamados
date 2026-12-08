package br.ufba.matc76.chamados.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import br.ufba.matc76.chamados.model.Prioridade;
import br.ufba.matc76.chamados.model.Status;

// Dados recebidos no POST e no PUT (sem id: ele é gerado pelo banco)
public record ChamadoEntradaDTO(
    @NotBlank(message = "Título é obrigatório") String titulo,
    @NotBlank(message = "Solicitante é obrigatório") String solicitante,
    @NotBlank(message = "Setor é obrigatório") String setor,
    @NotNull(message = "Prioridade é obrigatória") Prioridade prioridade,
    Status status
) { }
