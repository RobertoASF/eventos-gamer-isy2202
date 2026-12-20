#!/bin/bash
# Pone una clave nueva a las cuentas de demostracion. La clave queda en .env como CLAVE_DEMO, fuera del
# repositorio; si ya existe se usa la misma.
# Uso, desde la carpeta infra y con los contenedores levantados:  ./claves-demo.sh
set -euo pipefail
cd "$(dirname "$0")"
umask 077

CLAVE=$(sed -n 's/^CLAVE_DEMO=//p' .env)
if [ -z "$CLAVE" ]; then
    CLAVE="Gamer-$(openssl rand -hex 6)"
    grep -v '^CLAVE_DEMO=' .env > .env.tmp
    echo "CLAVE_DEMO=$CLAVE" >> .env.tmp
    mv .env.tmp .env
fi

# La clave entra por stdin para que no aparezca en la lista de procesos
HASH=$(docker run --rm -i httpd:2.4-alpine htpasswd -niBC 10 demo <<< "$CLAVE" | sed -n 's/^demo://p' | tr -d '\r')
[ "${#HASH}" -eq 60 ] || { echo "No se pudo calcular el hash de la clave" >&2; exit 1; }

docker compose exec -T mysql sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD" 2>/dev/null' <<SQL
UPDATE gamer_usuarios.usuarios SET password_hash = '$HASH'
WHERE nombre_usuario IN ('admin', 'vale', 'mati', 'cata', 'roberto', 'hyperbyte');
DELETE FROM gamer_usuarios.tokens_renovacion WHERE usuario_id IN (SELECT id FROM gamer_usuarios.usuarios
    WHERE nombre_usuario IN ('admin', 'vale', 'mati', 'cata', 'roberto', 'hyperbyte'));
SQL
echo "Claves de demostracion actualizadas. La clave esta en infra/.env (CLAVE_DEMO)"
