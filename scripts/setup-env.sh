#!/usr/bin/env bash
# Cria o arquivo .env a partir do .env.example, com senhas aleatórias.
# Uso: ./scripts/setup-env.sh
set -euo pipefail

cd "$(dirname "$0")/.."

if [[ -s .env ]]; then
  echo "O arquivo .env já existe e não foi alterado."
  echo "Para gerar de novo, apague-o (rm .env) e rode este script outra vez."
  exit 0
fi

if [[ ! -f .env.example ]]; then
  echo "Erro: .env.example não encontrado." >&2
  exit 1
fi

if ! command -v openssl >/dev/null 2>&1; then
  echo "Erro: o openssl é necessário para gerar as senhas." >&2
  exit 1
fi

gerar_senha() {
  # Só letras e números: não quebra o parse do .properties nem do compose
  openssl rand -base64 48 | tr -dc 'A-Za-z0-9' | head -c 32
}

umask 077
sed -e "s/^DB_ADMIN_PASSWORD=.*/DB_ADMIN_PASSWORD=$(gerar_senha)/" \
    -e "s/^DB_PASSWORD=.*/DB_PASSWORD=$(gerar_senha)/" \
    .env.example > .env
chmod 600 .env

echo ".env criado com senhas aleatórias (permissão 600)."
echo
echo "Próximos passos:"
echo "  docker compose up -d"
echo "  ./gradlew bootRun"
echo
echo "Se já existia um volume do banco, recrie-o para aplicar as novas senhas:"
echo "  docker compose down -v && docker compose up -d"
