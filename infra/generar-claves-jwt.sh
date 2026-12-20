#!/bin/bash
# Genera el par de claves RSA de los JWT y lo guarda en .env. Si ya existe no lo cambia.
# Uso, desde la carpeta infra:  ./generar-claves-jwt.sh
set -euo pipefail
cd "$(dirname "$0")"
umask 077

if grep -qE '^JWT_CLAVE_PRIVADA=.+' .env; then
    echo "El archivo .env ya tiene las claves de los JWT"
    exit 0
fi

PRIVADA=$(openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -outform PEM 2>/dev/null)
PUBLICA=$(openssl pkey -pubout -outform PEM <<< "$PRIVADA")

# JWT_SECRETO era la clave compartida de las versiones anteriores
grep -vE '^JWT_(SECRETO|CLAVE_PRIVADA|CLAVE_PUBLICA)=' .env > .env.tmp
{
    echo "JWT_CLAVE_PRIVADA=$(grep -v -- '-----' <<< "$PRIVADA" | tr -d '\r\n')"
    echo "JWT_CLAVE_PUBLICA=$(grep -v -- '-----' <<< "$PUBLICA" | tr -d '\r\n')"
} >> .env.tmp
mv .env.tmp .env
echo "Claves de los JWT guardadas en .env"
