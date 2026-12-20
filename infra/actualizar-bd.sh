#!/bin/bash
# Actualiza una base de datos que ya estaba creada (por ejemplo la de la VM) con las tablas y permisos
# de las semanas 5 y 9. Conserva los datos y se puede ejecutar mas de una vez.
# Uso, desde la carpeta infra y con los contenedores levantados:  ./actualizar-bd.sh
set -euo pipefail
cd "$(dirname "$0")"

for script in 02_interacciones.sql 03_semana9.sql; do
    docker compose exec -T mysql sh -c 'exec mysql -uroot -p"$MYSQL_ROOT_PASSWORD"' < "../bd/$script"
done

docker compose exec -T mysql bash < ../bd/04_permisos.sh
echo "Base de datos actualizada"
