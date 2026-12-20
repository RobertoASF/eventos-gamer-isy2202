#!/bin/bash
# Crea un usuario de base de datos por microservicio con el minimo de permisos sobre su propio esquema.
# Cada uno escribe solo en las tablas que necesita; los catalogos y los roles son de solo lectura.
# Se puede ejecutar mas de una vez.
# Las claves llegan como variables de entorno desde docker-compose, no quedan escritas en el repositorio.
set -e

mysql --protocol=socket -uroot -p"${MYSQL_ROOT_PASSWORD}" <<EOSQL
CREATE USER IF NOT EXISTS 'app_usuarios'@'%' IDENTIFIED BY '${DB_CLAVE_USUARIOS}';
GRANT SELECT ON gamer_usuarios.* TO 'app_usuarios'@'%';
GRANT INSERT, UPDATE ON gamer_usuarios.usuarios TO 'app_usuarios'@'%';
GRANT INSERT ON gamer_usuarios.empresas TO 'app_usuarios'@'%';
GRANT INSERT, DELETE ON gamer_usuarios.usuarios_juegos TO 'app_usuarios'@'%';
GRANT INSERT, UPDATE, DELETE ON gamer_usuarios.tokens_renovacion TO 'app_usuarios'@'%';

CREATE USER IF NOT EXISTS 'app_eventos'@'%' IDENTIFIED BY '${DB_CLAVE_EVENTOS}';
GRANT SELECT ON gamer_eventos.* TO 'app_eventos'@'%';
GRANT INSERT, UPDATE, DELETE ON gamer_eventos.multimedia_evento TO 'app_eventos'@'%';
GRANT INSERT, UPDATE, DELETE ON gamer_eventos.comentarios_evento TO 'app_eventos'@'%';
GRANT INSERT, UPDATE, DELETE ON gamer_eventos.compartidos_evento TO 'app_eventos'@'%';
GRANT INSERT, UPDATE, DELETE ON gamer_eventos.eventos TO 'app_eventos'@'%';
GRANT INSERT, UPDATE, DELETE ON gamer_eventos.expositores_evento TO 'app_eventos'@'%';
GRANT INSERT, UPDATE, DELETE ON gamer_eventos.marcas TO 'app_eventos'@'%';
GRANT INSERT, DELETE ON gamer_eventos.marcas_eventos TO 'app_eventos'@'%';
GRANT INSERT, UPDATE, DELETE ON gamer_eventos.banners TO 'app_eventos'@'%';
GRANT INSERT, DELETE ON gamer_eventos.banners_secciones TO 'app_eventos'@'%';

FLUSH PRIVILEGES;
EOSQL
