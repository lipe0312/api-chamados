package br.ufba.matc76.chamados.dto;

public record Resumo(
    long abertos,
    long emAndamento,
    long resolvidos,
    long total
) {}
