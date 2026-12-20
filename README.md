# Eventos Gamer

Plataforma web que reúne eventos de la comunidad gamer: torneos, LAN parties, convenciones, lanzamientos y encuentros, presenciales u online.

Proyecto de la asignatura Seguridad y Calidad en el Desarrollo de Software (ISY2202).

## Arquitectura

```
Navegador ──► nginx :80 / :443 ──► web-eventos :8080  (/eventos)
              HTTP redirige          Spring Boot, Spring Security y Thymeleaf
              a HTTPS                │
                                     ├──► ms-usuarios :8081 ──► MySQL (gamer_usuarios)
                                     │      Registro, perfil y login. Firma el JWT (RS256)
                                     │
                                     └──► ms-eventos :8082 ──► MySQL (gamer_eventos)
                                            Eventos, marcas y publicidad. Valida el JWT
```

Solo nginx publica puertos hacia afuera (80 y 443). Las API y MySQL quedan en la red interna de Docker.

## Funcionalidades

| Página | Ruta | Acceso |
|---|---|---|
| Inicio con próximos eventos, destacados, populares y publicidad | `/eventos/` | Pública |
| Búsqueda por nombre, videojuego, tipo, país, ciudad, fecha y modalidad | `/eventos/buscar` | Pública |
| Detalle con dirección, fecha, organizador, servicios, expositores y fotografías | `/eventos/detalle/{id}` | Con sesión |
| Fotos y videos de la comunidad (subir, ver y eliminar los propios) | `/eventos/detalle/{id}#multimedia` | Con sesión |
| Comentar y valorar eventos (1 a 5 estrellas) | `/eventos/detalle/{id}#opiniones` | Con sesión |
| Compartir en el sitio y en redes sociales | `/eventos/detalle/{id}#compartir` | Con sesión |
| Eventos compartidos por la comunidad | `/eventos/comunidad` | Con sesión |
| Inicio de sesión | `/eventos/login` | Pública |
| Registro de usuarios y de empresas | `/eventos/registro`, `/eventos/registro/empresa` | Pública |
| Perfil: juegos de interés, avatar, nombre de usuario y notificaciones | `/eventos/perfil` | Con sesión |
| Publicar, editar y eliminar eventos propios | `/eventos/publicar`, `/eventos/mis-eventos` | Con sesión |
| Marcas, eventos en los que están presentes y publicidad por sección | `/eventos/empresa` | Rol EMPRESA |

El sitio no guarda usuarios propios: el inicio de sesión se valida contra la API de `ms-usuarios`, y el token JWT que entrega queda en la sesión de cada usuario para llamar a las rutas privadas de `ms-eventos`.

## API

### ms-usuarios

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/auth/csrf` | Público | Entrega el token CSRF que pide el login (cookie `XSRF-TOKEN` y encabezado `X-XSRF-TOKEN`) |
| POST | `/api/auth/login` | Público, con token CSRF | Valida usuario y clave. Entrega el token de acceso (15 minutos) y el de renovación |
| POST | `/api/auth/renovar` | Público, con token CSRF | Cambia el token de renovación por un par nuevo. Cada uno sirve una sola vez |
| POST | `/api/auth/salir` | Público, con token CSRF | Revoca la sesión |
| POST | `/api/registro/usuarios`, `/api/registro/empresas` | Público, con token CSRF | Crea la cuenta con rol USUARIO o EMPRESA |
| GET, PUT | `/api/usuarios/perfil` | Con token | Lee o actualiza el perfil del dueño del token |

### ms-eventos

| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/eventos/recientes?limite=` | Público | Próximos eventos, del publicado más nuevo al más antiguo |
| GET | `/api/eventos/populares?limite=` | Público | Próximos eventos con más interesados |
| GET | `/api/eventos/buscar?nombre=&videojuegoId=&categoriaId=&pais=&ciudad=&modalidad=&desde=&hasta=&pagina=&tamano=` | Público | Búsqueda con filtros opcionales |
| GET | `/api/eventos/filtros` | Público | Opciones para el formulario de búsqueda |
| GET | `/api/eventos/destacados?limite=` | Público | Próximos eventos destacados |
| GET | `/api/banners?seccion=` | Público | Publicidad activa de una sección (INICIO, BUSQUEDA, DETALLE) |
| POST | `/api/eventos` | Permiso EVENTO_PUBLICAR | Publica un evento (hasta 10 por día) |
| GET | `/api/eventos/mios` | Permiso EVENTO_PUBLICAR | Eventos publicados por el usuario |
| GET | `/api/eventos/{id}/edicion` | Autor o ADMIN | Datos del evento para editarlo |
| PUT, DELETE | `/api/eventos/{id}` | Autor o ADMIN | Actualiza o elimina el evento |
| GET, POST, PUT, DELETE | `/api/empresa/marcas` | Permiso PUBLICIDAD_GESTIONAR | Marcas propias y eventos en los que estarán presentes |
| GET, POST, PUT, DELETE | `/api/empresa/publicidad` | Permiso PUBLICIDAD_GESTIONAR | Publicidad de las marcas propias y sus secciones |
| GET | `/api/eventos/{id}` | Con token | Detalle completo con fotografías |
| GET, POST | `/api/eventos/{id}/multimedia` | Con token | Lista o sube una foto (JPEG/PNG, 5 MB) o un video (MP4/WebM, 7 MB) |
| GET | `/api/eventos/{id}/multimedia/{mid}/contenido` | Con token | Archivo de la foto o del video (admite `Range`) |
| DELETE | `/api/eventos/{id}/multimedia/{mid}` | Con token | Solo el autor o un ADMIN |
| GET, POST | `/api/eventos/{id}/comentarios` | Con token | Opiniones y promedio; una opinión por usuario |
| DELETE | `/api/eventos/{id}/comentarios/{cid}` | Con token | Solo el autor o un ADMIN |
| GET, POST | `/api/eventos/{id}/compartidos` | Con token | Resumen o registro de un compartido (SITIO, FACEBOOK, X, WHATSAPP, TELEGRAM, LINKEDIN) |
| GET | `/api/compartidos?limite=` | Con token | Lo compartido en el sitio, para la página Comunidad |

Las rutas con token piden el encabezado `Authorization: Bearer <token>`. La definición OpenAPI de cada API está en `zap/api`.

## Roles y permisos

Los permisos viajan en el token (claim `permisos`) y cada API los exige por ruta.

| Permiso | USUARIO | EMPRESA | ADMIN |
|---|---|---|---|
| EVENTO_PUBLICAR | Sí | Sí | Sí |
| PUBLICIDAD_GESTIONAR | No | Sí | No |
| CONTENIDO_MODERAR | No | No | Sí |

## Usuarios de prueba

Las cuentas se crean sin una clave válida. `infra/claves-demo.sh` les asigna una generada al azar y la guarda en `infra/.env` (CLAVE_DEMO), fuera del repositorio.

| Usuario | Nombre | Rol |
|---|---|---|
| `admin` | Administrador Plataforma | ADMIN |
| `vale` | Valentina Mora | USUARIO |
| `mati` | Matías Fuentes | USUARIO |
| `cata` | Catalina Pérez | USUARIO |
| `roberto` | Roberto Sánchez | USUARIO |
| `hyperbyte` | HyperByte | EMPRESA |

Después de 5 intentos fallidos seguidos, la cuenta queda bloqueada por 15 minutos.

## Base de datos

Los scripts están en la carpeta `bd` y Docker los ejecuta en orden la primera vez que crea el contenedor de MySQL:

1. `01_eventos_gamer.sql` crea los esquemas `gamer_usuarios` y `gamer_eventos`, sus tablas y los datos de prueba.
2. `02_interacciones.sql` crea las tablas de la semana 5 (`multimedia_evento`, `comentarios_evento` y `compartidos_evento`) con datos de prueba.
3. `03_semana9.sql` agrega perfil, empresas, tokens de renovación, publicación de eventos, expositores, marcas y publicidad por sección.
4. `04_permisos.sh` crea un usuario de base de datos por microservicio, que solo escribe en las tablas que necesita.

Para una base que ya existía (por ejemplo la de la VM) se ejecuta `infra/actualizar-bd.sh` con los contenedores levantados.

## Cómo ejecutarlo en el computador

Se necesita Docker con Docker Compose.

```bash
cd infra
cp .env.example .env
./certificado-local.sh
```

Cambiar las claves del archivo `.env` y luego:

```bash
./generar-claves-jwt.sh
docker compose up -d --build
./claves-demo.sh
```

El sitio queda en `https://localhost/eventos` (el navegador avisará que el certificado de prueba es autofirmado). Si el puerto 443 está ocupado, en `.env` se puede usar `PUERTO_HTTPS=8443` y `URL_HTTPS=https://localhost:8443`.

Para borrar todo, incluida la base de datos:

```bash
docker compose down -v
```

## Despliegue en la máquina virtual

Desplegado en AWS (EC2 t3.medium, Ubuntu Server 26.04 LTS, 4 GB de RAM, 20 GB de disco) con IP elástica, para que la dirección no cambie al detener y volver a iniciar la instancia.

1. Abrir los puertos 80 y 443 en el grupo de seguridad (y el 22 solo desde la IP de quien administra).
2. Instalar Docker y copiar el proyecto:

```bash
sudo apt-get install -y docker.io docker-compose-v2 docker-buildx unzip
sudo usermod -aG docker $USER
```

3. En `infra`, copiar `.env.example` como `.env` y cambiar las claves.
4. Ejecutar con la IP pública de la VM:

```bash
./desplegar-vm.sh 20.10.30.40
```

El script genera las claves de los JWT, compila las imágenes con los últimos parches, actualiza la base de datos, asigna la clave de las cuentas de prueba, levanta los contenedores y obtiene un certificado de Let's Encrypt que cubre la IP y el nombre `[IP].sslip.io` (sslip.io resuelve ese nombre a la misma IP). El sitio queda en `https://[IP]/eventos`, y `http://[IP]/eventos` redirige a HTTPS. La ruta `http://[IP]/recetas`, que pide la pauta de la semana 8, abre la misma página de inicio.

Let's Encrypt entrega los certificados para IP con una validez de 6 días, por eso el script deja programado `renovar-certificado.sh` en cron, dos veces al día y cada vez que la máquina se enciende. Los contenedores también vuelven a levantarse solos al encender la VM.

## Seguridad

Resumen de las medidas, ordenadas según el OWASP Top 10 2021:

| Categoría | Medidas |
|---|---|
| A01 Control de acceso | Rutas públicas y privadas en el sitio y en la API, token por sesión, permisos por rol, cada empresa solo ve y cambia lo suyo, CSRF activo en el sitio y en las API (doble envío en el login), cookie SameSite=Strict, solo el autor o un ADMIN elimina fotos y comentarios, usuarios de BD con el mínimo de permisos |
| A02 Fallas criptográficas | JWT RS256 (la clave privada solo la tiene ms-usuarios), tokens de renovación guardados como hash SHA-256, BCrypt, HTTPS con TLS 1.2/1.3, HSTS, cookie Secure, secretos fuera del repositorio |
| A03 Inyección | JPA Specification con parámetros, validación de filtros, Thymeleaf escapa la salida |
| A04 Diseño inseguro | Límites de paginación y de largo, bloqueo por intentos fallidos, cuerpo máximo de 64 KB (9 MB solo en la ruta de subida), tipo de archivo por su firma, fotos recodificadas sin EXIF, máximo de archivos, eventos, marcas y avisos por cuenta, máximo de envíos de login y registro por IP |
| A05 Configuración | CSP y cabeceras de seguridad, versión de nginx oculta, actuator en puerto interno, errores sin detalles, contenedores sin privilegios |
| A06 Componentes | Versiones actuales y fijas (Spring Boot 4.1.2, nginx 1.30.6, MySQL 8.4.13, Temurin 21.0.13), parches del sistema base en cada despliegue, revisión con Trivy |
| A07 Autenticación | Token de acceso de 15 minutos, renovación de un solo uso que cierra la sesión si se reutiliza, revocación al salir, bloqueo temporal, mensaje genérico, cambio de id de sesión, expiración de sesión y de token |
| A08 Integridad | Firma y emisor del JWT validados, algoritmo fijo |
| A09 Registro | Registro de logins correctos, fallidos y bloqueados con usuario e IP, sin claves ni tokens |
| A10 SSRF | Las URL de las API vienen de la configuración, nunca del usuario |

## Análisis estático con SonarQube

La carpeta `sonar` tiene la instalación (SonarQube Community Build 26.11 con PostgreSQL), la configuración y el análisis:

```bash
cd sonar
cp .env.example .env          # cambiar la clave de la base de datos
docker compose up -d          # interfaz en http://localhost:9100
# cambiar la clave de admin en el primer ingreso y guardarla en .env como SONAR_ADMIN_CLAVE
./configurar.sh               # modo Standard Experience, perfiles, Quality Gate, proyectos y token
./analizar.sh despues         # compila, prueba y analiza web-eventos, ms-usuarios y ms-eventos
```

Cada análisis deja la salida de Maven y un resumen de los hallazgos en `sonar/reportes/<carpeta>`:

| Carpeta | Ejecución |
|---|---|
| `antes` | Primer análisis: 7 vulnerabilidades (3 Critical), 9 bugs y 1 code smell |
| `despues` | Después de las correcciones: Quality Gate aprobado, sin vulnerabilidades, bugs ni code smells |
| `semana9-antes` | Versión con las funciones nuevas: 1 problema crítico en una prueba, 3 bugs y 2 code smells de severidad Major |
| `semana9-despues` | Versión final: Quality Gate aprobado en los tres módulos, sin problemas abiertos |

## Análisis con OWASP ZAP

La carpeta `zap` tiene los planes del Automation Framework, las definiciones OpenAPI y el script para ejecutarlos con la imagen oficial `zaproxy/zap-stable`:

```bash
cd zap
OBJETIVO=https://nginx ZAP_CLAVE='<CLAVE_DEMO de infra/.env>' ./escanear.sh reportes/semana9-despues
```

El sitio se recorre una vez por cada rol: usuario, empresa y administrador.

Los reportes de cada ejecución quedan en `zap/reportes`:

| Carpeta | Ejecución |
|---|---|
| `antes` | Versión de la semana 2, antes de las correcciones |
| `verificacion-1` | Primera verificación después de las correcciones |
| `despues` | Verificación final |
| `semana9-antes` | Versión con las funciones nuevas, una vez por rol |
| `semana9-despues` | Versión final, una vez por rol |
| `vm` | Sitio desplegado en AWS, escaneado desde fuera de la VM |

## Pruebas y cobertura

Se necesita JDK 21 o superior, Maven 3.9 y, para las pruebas de los scripts del navegador, Node 22. No hace falta Docker ni MySQL: las pruebas usan una base H2 en memoria (perfil `prueba`) que se borra al terminar.

```bash
mvn -f ms-usuarios/pom.xml clean verify
mvn -f ms-eventos/pom.xml clean verify
mvn -f web-eventos/pom.xml clean verify

cd web-eventos
node --test --experimental-test-coverage src/test/js/detalle.test.js src/test/js/sitio.test.js
```

La compilación falla si un módulo baja de 90% en líneas o en ramas. Cada módulo deja su reporte de JaCoCo en `target/site/jacoco/index.html` y el resultado de las pruebas en `target/surefire-reports`.

| Capa | Módulo | Pruebas | Líneas cubiertas | Ramas cubiertas |
|---|---|---|---|---|
| Frontend | web-eventos | 207 | 719 de 721 | 143 de 150 |
| Backend | ms-usuarios | 114 | 304 de 308 | 82 de 82 |
| Backend | ms-eventos | 212 | 643 de 645 | 187 de 196 |

## Estructura

```
eventos-gamer
├── bd            Scripts de creación y carga de la base de datos
├── infra         docker-compose, nginx, certificados y script de despliegue
├── ms-usuarios   API de registro, perfil y login con JWT
├── ms-eventos    API de eventos, marcas y publicidad
├── sonar         Instalación, configuración y reportes de SonarQube
├── web-eventos   Sitio web (Thymeleaf)
└── zap           Planes, definiciones OpenAPI y reportes de OWASP ZAP
```
