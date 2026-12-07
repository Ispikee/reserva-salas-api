#!/usr/bin/env bash
# =====================================================================
# testar-api.sh - Testa automaticamente os cenários do simulado
# =====================================================================
# Como usar (com a aplicação rodando e o banco recém-criado/vazio):
#     bash scripts/testar-api.sh
#
# No Windows, rode pelo "Git Bash". Precisa do "curl" instalado.
#
# Cada teste mostra: [OK] ou [FALHOU], o código HTTP esperado e o recebido.
# ATENÇÃO: os testes CRIAM dados. Os ids esperados (sala 1, 2, 3...)
# assumem um banco vazio. Para rodar de novo, apague e recrie o banco.
# =====================================================================

BASE_URL="${BASE_URL:-http://localhost:8080}"
AUTH="avaliador:senai123"
PASSOU=0
FALHOU=0

# testar <descrição> <código esperado> <método> <rota> [corpo JSON] [credenciais]
testar() {
  local descricao="$1" esperado="$2" metodo="$3" rota="$4" corpo="$5" credenciais="${6-$AUTH}"
  local args=(-s -o /tmp/resposta_api.json -w "%{http_code}" -X "$metodo" "$BASE_URL$rota")
  [ -n "$credenciais" ] && args+=(-u "$credenciais")
  [ -n "$corpo" ] && args+=(-H "Content-Type: application/json" -d "$corpo")
  local recebido
  recebido=$(curl "${args[@]}")
  if [ "$recebido" == "$esperado" ]; then
    echo "[OK]      $descricao (esperado $esperado, recebido $recebido)"
    PASSOU=$((PASSOU + 1))
  else
    echo "[FALHOU]  $descricao (esperado $esperado, recebido $recebido)"
    FALHOU=$((FALHOU + 1))
  fi
  echo "          resposta: $(cat /tmp/resposta_api.json)"
}

reserva() { # monta o JSON de uma reserva: reserva <participantes> <inicio> <fim> <salaId>
  echo "{\"responsavel\":\"Maria da Silva\",\"emailResponsavel\":\"maria.silva@email.com\",\"quantidadeParticipantes\":$1,\"dataHoraInicio\":\"$2\",\"dataHoraFim\":\"$3\",\"finalidade\":\"Reunião de planejamento\",\"salaId\":$4}"
}

echo "===== SEGURANÇA ====="
testar "GET /status é público"                     200 GET /status "" ""
testar "GET /salas sem credenciais"                401 GET /salas "" ""
testar "GET /salas com senha errada"               401 GET /salas "" "avaliador:errada"

echo; echo "===== SALAS ====="
testar "Listar salas com banco vazio -> []"        200 GET /salas
testar "Cadastrar sala 1"                          201 POST /salas '{"nome":"Sala de Reuniões 1","localizacao":"Bloco A - Segundo andar","capacidade":12,"ativa":true}'
testar "Cadastrar sala 2"                          201 POST /salas '{"nome":"Auditório Principal","localizacao":"Bloco B - Térreo","capacidade":80,"ativa":true}'
testar "Cadastrar sala 3 (INATIVA)"                201 POST /salas '{"nome":"Laboratório de Informática","localizacao":"Bloco C","capacidade":30,"ativa":false}'
testar "Sala sem nome / capacidade 0"              400 POST /salas '{"nome":"","localizacao":"Bloco A","capacidade":0}'
testar "JSON mal formado"                          400 POST /salas '{"nome": "x",'
testar "Listar salas"                              200 GET /salas
testar "Buscar sala 1"                             200 GET /salas/1
testar "Buscar sala inexistente"                   404 GET /salas/999
testar "Buscar sala com id não numérico"           400 GET /salas/abc

echo; echo "===== RESERVAS: CADASTRO ====="
testar "Reserva válida (14h-16h, sala 1)"          201 POST /reservas "$(reserva 10 2026-12-10T14:00:00 2026-12-10T16:00:00 1)"
testar "Sala inexistente"                          404 POST /reservas "$(reserva 10 2026-12-11T14:00:00 2026-12-11T16:00:00 999)"
testar "Sala inativa"                              422 POST /reservas "$(reserva 10 2026-12-11T14:00:00 2026-12-11T16:00:00 3)"
testar "Capacidade excedida (13 > 12)"             422 POST /reservas "$(reserva 13 2026-12-11T14:00:00 2026-12-11T16:00:00 1)"
testar "Período inválido (início depois do fim)"   422 POST /reservas "$(reserva 5 2026-12-11T16:00:00 2026-12-11T14:00:00 1)"
testar "Período inválido (início = fim)"           422 POST /reservas "$(reserva 5 2026-12-11T14:00:00 2026-12-11T14:00:00 1)"
testar "Campos obrigatórios ausentes"              400 POST /reservas '{"responsavel":"","emailResponsavel":"email-invalido","quantidadeParticipantes":0}'
testar "Data em formato inválido"                  400 POST /reservas '{"responsavel":"A","emailResponsavel":"a@a.com","quantidadeParticipantes":1,"dataHoraInicio":"10/12/2026","dataHoraFim":"2026-12-10T16:00:00","finalidade":"x","salaId":1}'

echo; echo "===== CONFLITO DE HORÁRIO (existente: 14:00-16:00 na sala 1) ====="
testar "13:00-15:00 conflita"                      409 POST /reservas "$(reserva 5 2026-12-10T13:00:00 2026-12-10T15:00:00 1)"
testar "14:30-15:30 conflita"                      409 POST /reservas "$(reserva 5 2026-12-10T14:30:00 2026-12-10T15:30:00 1)"
testar "15:00-17:00 conflita"                      409 POST /reservas "$(reserva 5 2026-12-10T15:00:00 2026-12-10T17:00:00 1)"
testar "14:00-16:00 conflita"                      409 POST /reservas "$(reserva 5 2026-12-10T14:00:00 2026-12-10T16:00:00 1)"
testar "12:00-14:00 NÃO conflita (reserva 2)"      201 POST /reservas "$(reserva 5 2026-12-10T12:00:00 2026-12-10T14:00:00 1)"
testar "16:00-18:00 NÃO conflita (reserva 3)"      201 POST /reservas "$(reserva 5 2026-12-10T16:00:00 2026-12-10T18:00:00 1)"
testar "Mesmo horário em OUTRA sala não conflita (reserva 4)" 201 POST /reservas "$(reserva 5 2026-12-10T14:00:00 2026-12-10T16:00:00 2)"

echo; echo "===== RESERVAS: CONSULTAS E FILTROS ====="
testar "Listar todas"                              200 GET /reservas
testar "Filtrar por salaId=2"                      200 "GET" "/reservas?salaId=2"
testar "Filtrar por status=AGENDADA"               200 GET "/reservas?status=AGENDADA"
testar "Filtrar por salaId=1&status=CANCELADA (vazio)" 200 GET "/reservas?salaId=1&status=CANCELADA"
testar "Status inválido no filtro"                 400 GET "/reservas?status=XYZ"
testar "Buscar reserva 1"                          200 GET /reservas/1
testar "Buscar reserva inexistente"                404 GET /reservas/999

echo; echo "===== RESERVAS: ATUALIZAÇÃO ====="
testar "Mover reserva 1 para 15h-17h na sala 1 (conflita com a reserva 3, 16h-18h)" 409 PUT /reservas/1 "$(reserva 8 2026-12-10T15:00:00 2026-12-10T17:00:00 1)"
testar "Atualizar reserva 1 no MESMO horário (não conflita consigo mesma)"          200 PUT /reservas/1 "$(reserva 8 2026-12-10T14:00:00 2026-12-10T16:00:00 1)"
testar "Atualizar reserva 4 -> sala 2, 15h-17h (exemplo do enunciado)"              200 PUT /reservas/4 "$(reserva 8 2026-12-10T15:00:00 2026-12-10T17:00:00 2)"
testar "Atualizar reserva inexistente"             404 PUT /reservas/999 "$(reserva 8 2026-12-10T15:00:00 2026-12-10T17:00:00 2)"
testar "Atualizar para sala inexistente"           404 PUT /reservas/1 "$(reserva 8 2026-12-10T15:00:00 2026-12-10T17:00:00 999)"
testar "Atualizar para sala inativa"               422 PUT /reservas/1 "$(reserva 8 2026-12-10T15:00:00 2026-12-10T17:00:00 3)"
testar "Atualizar excedendo capacidade"            422 PUT /reservas/1 "$(reserva 50 2026-12-10T14:00:00 2026-12-10T16:00:00 1)"

echo; echo "===== CANCELAMENTO ====="
testar "Cancelar reserva 1"                        200 PATCH /reservas/1/cancelamento
testar "Cancelar reserva 1 de novo"                409 PATCH /reservas/1/cancelamento
testar "Cancelar reserva inexistente"              404 PATCH /reservas/999/cancelamento
testar "Após cancelar, 14h-16h na sala 1 fica livre" 201 POST /reservas "$(reserva 5 2026-12-10T14:00:00 2026-12-10T16:00:00 1)"
testar "Filtrar status=CANCELADA"                  200 GET "/reservas?status=CANCELADA"

echo; echo "===== RESULTADO: $PASSOU passaram, $FALHOU falharam ====="
[ "$FALHOU" -eq 0 ]
