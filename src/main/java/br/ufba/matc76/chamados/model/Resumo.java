package br.ufba.matc76.chamados.model;

public record Resumo(
    long abertos,
    long emAndamento,
    long resolvidos,
    long total
) {}
