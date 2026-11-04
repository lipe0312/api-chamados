#!/usr/bin/env bash
# Executa as requisições de demonstração da API de chamados.
# Uso: ./testes.sh            (usa http://localhost:8080)
#      ./testes.sh 8081       (outra porta)
# Execute com a API recém-iniciada: o teste 12 espera que o novo chamado receba o ID 13.

PORTA="${1:-8080}"
BASE="http://localhost:${PORTA}/chamados"

requisicao() {
    local titulo="$1"; shift
    echo "=================================================================="
    echo "### ${titulo}"
    echo "\$ curl $*"
    echo
    curl -s -i "$@"
    echo
    echo
}

requisicao "1. Listar todos os chamados" "${BASE}"
requisicao "2. Consultar chamado por ID" "${BASE}/3"
requisicao "3. Consultar ID inexistente" "${BASE}/999"
requisicao "4. Filtrar por setor (maiúsculas)" "${BASE}/setor?nome=FINANCEIRO"
requisicao "5. Filtrar por setor sem correspondência" "${BASE}/setor?nome=logistica"
requisicao "6. Filtrar por prioridade" "${BASE}/prioridade?nivel=alta"
requisicao "7. Buscar pelo título" "${BASE}/busca?texto=Impressora"
requisicao "8. Buscar pelo título sem correspondência" "${BASE}/busca?texto=projetor"
requisicao "9. Listar chamados críticos" "${BASE}/criticos"
requisicao "10. Resumo por status" "${BASE}/resumo"
requisicao "11. Cadastrar novo chamado" -X POST "${BASE}" \
    -H "Content-Type: application/json" \
    -d '{"titulo":"Impressora sem toner","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"ALTA","status":"ABERTO"}'
requisicao "12. Verificar chamado cadastrado" "${BASE}/13"
requisicao "13. Resumo após o cadastro" "${BASE}/resumo"
requisicao "14. Críticos após o cadastro" "${BASE}/criticos"
requisicao "15. Cadastro inválido (sem título)" -X POST "${BASE}" \
    -H "Content-Type: application/json" \
    -d '{"solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"BAIXA"}'
