#!/usr/bin/env bash
# Executa as requisições de demonstração da API de chamados.
# Uso: ./testes.sh            (usa http://localhost:8080)
#      ./testes.sh 8081       (outra porta)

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
requisicao "5. Filtrar por prioridade" "${BASE}/prioridade?nivel=alta"
requisicao "6. Buscar pelo título" "${BASE}/busca?texto=impressora"
requisicao "7. Listar chamados críticos" "${BASE}/criticos"
requisicao "8. Resumo por status" "${BASE}/resumo"

# O ID do novo chamado é gerado pelo banco; guardamos para os próximos testes
SAIDA=$(requisicao "9. Cadastrar novo chamado" -X POST "${BASE}" \
    -H "Content-Type: application/json" \
    -d '{"titulo":"Impressora sem toner","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"ALTA"}')
echo "$SAIDA"
ID=$(echo "$SAIDA" | grep -o '"id":[0-9]*' | cut -d: -f2)

requisicao "10. Cadastro inválido (sem título)" -X POST "${BASE}" \
    -H "Content-Type: application/json" \
    -d '{"solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"BAIXA"}'
requisicao "11. Atualizar o chamado ${ID}" -X PUT "${BASE}/${ID}" \
    -H "Content-Type: application/json" \
    -d '{"titulo":"Impressora sem toner no 2º andar","solicitante":"Marina Oliveira","setor":"Financeiro","prioridade":"MEDIA","status":"EM_ANDAMENTO"}'
requisicao "12. Consultar o chamado ${ID} após a atualização" "${BASE}/${ID}"
requisicao "13. Atualizar ID inexistente" -X PUT "${BASE}/999" \
    -H "Content-Type: application/json" \
    -d '{"titulo":"Teste","solicitante":"Teste","setor":"TI","prioridade":"BAIXA"}'
requisicao "14. Excluir o chamado 5" -X DELETE "${BASE}/5"
requisicao "15. Consultar o chamado 5 após a exclusão" "${BASE}/5"
requisicao "16. Excluir ID inexistente" -X DELETE "${BASE}/999"
requisicao "17. Resumo após as alterações" "${BASE}/resumo"
