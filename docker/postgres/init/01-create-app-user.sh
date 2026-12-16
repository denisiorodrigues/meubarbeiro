#!/usr/bin/env bash
# Cria o usuário da aplicação com privilégio mínimo.
# Executado pelo container do PostgreSQL só na primeira criação do volume.
set -euo pipefail

: "${DB_USERNAME:?DB_USERNAME não definido}"
: "${DB_PASSWORD:?DB_PASSWORD não definido}"

# Valores passados como variáveis do psql (-v): o psql faz o escape,
# sem concatenar texto no SQL.
psql -v ON_ERROR_STOP=1 \
     --username "$POSTGRES_USER" \
     --dbname "$POSTGRES_DB" \
     -v app_user="$DB_USERNAME" \
     -v app_password="$DB_PASSWORD" \
     -v db_name="$POSTGRES_DB" <<'SQL'
CREATE ROLE :"app_user" LOGIN PASSWORD :'app_password'
  NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT;

REVOKE ALL ON DATABASE :"db_name" FROM PUBLIC;
GRANT CONNECT ON DATABASE :"db_name" TO :"app_user";

REVOKE ALL ON SCHEMA public FROM PUBLIC;

-- A aplicação é dona só deste schema: cria e altera tabelas aqui e em nenhum outro lugar
CREATE SCHEMA meubarbeiro AUTHORIZATION :"app_user";
ALTER ROLE :"app_user" SET search_path = meubarbeiro;
SQL
