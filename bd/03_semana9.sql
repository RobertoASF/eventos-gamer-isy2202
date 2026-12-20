-- Semana 9: renovacion de tokens, perfil, cuentas de empresa, publicacion de eventos, marcas y publicidad.
-- Solo agrega lo que falta, asi sirve para una base nueva y para una que ya tiene datos. Se puede repetir.
SET NAMES utf8mb4;

USE gamer_usuarios;

DROP PROCEDURE IF EXISTS agregar_columna;
DELIMITER //
CREATE PROCEDURE agregar_columna(IN esquema VARCHAR(64), IN tabla VARCHAR(64), IN columna VARCHAR(64), IN tipo VARCHAR(200))
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_schema = esquema AND table_name = tabla AND column_name = columna) THEN
        SET @sentencia = CONCAT('ALTER TABLE ', esquema, '.', tabla, ' ADD COLUMN ', columna, ' ', tipo);
        PREPARE cambio FROM @sentencia;
        EXECUTE cambio;
        DEALLOCATE PREPARE cambio;
    END IF;
END //
DELIMITER ;

INSERT IGNORE INTO roles (id, nombre, descripcion) VALUES
(3, 'EMPRESA', 'Administra sus marcas y la publicidad que muestra el sitio');

CALL agregar_columna('gamer_usuarios', 'usuarios', 'avatar', "VARCHAR(20) NOT NULL DEFAULT 'avatar-1'");
CALL agregar_columna('gamer_usuarios', 'usuarios', 'notificar_eventos', 'BOOLEAN NOT NULL DEFAULT TRUE');
CALL agregar_columna('gamer_usuarios', 'usuarios', 'notificar_comunidad', 'BOOLEAN NOT NULL DEFAULT FALSE');

-- El catalogo de videojuegos esta en gamer_eventos, por eso aqui queda solo su id
CREATE TABLE IF NOT EXISTS usuarios_juegos (
    usuario_id    BIGINT NOT NULL,
    videojuego_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, videojuego_id),
    CONSTRAINT fk_juegos_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS empresas (
    usuario_id   BIGINT       PRIMARY KEY,
    razon_social VARCHAR(120) NOT NULL,
    rut          VARCHAR(12)  NOT NULL UNIQUE,
    CONSTRAINT fk_empresas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tokens_renovacion (
    id         BIGINT      AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT      NOT NULL,
    familia    VARCHAR(36) NOT NULL,
    hash       VARCHAR(64) NOT NULL UNIQUE,
    expira     DATETIME    NOT NULL,
    usado      BOOLEAN     NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_renovacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE,
    INDEX idx_renovacion_familia (familia),
    INDEX idx_renovacion_expira (expira)
);

-- autor_id queda vacio en los eventos que publico la plataforma
CALL agregar_columna('gamer_eventos', 'eventos', 'autor_id', 'BIGINT');
CALL agregar_columna('gamer_eventos', 'eventos', 'destacado', 'BOOLEAN NOT NULL DEFAULT FALSE');
CALL agregar_columna('gamer_eventos', 'eventos', 'estacionamiento', 'BOOLEAN NOT NULL DEFAULT FALSE');
CALL agregar_columna('gamer_eventos', 'eventos', 'locomocion', 'BOOLEAN NOT NULL DEFAULT FALSE');
CALL agregar_columna('gamer_eventos', 'eventos', 'comida', 'BOOLEAN NOT NULL DEFAULT FALSE');
CALL agregar_columna('gamer_eventos', 'eventos', 'alojamiento', 'BOOLEAN NOT NULL DEFAULT FALSE');
CALL agregar_columna('gamer_eventos', 'banners', 'marca_id', 'BIGINT');
DROP PROCEDURE agregar_columna;

USE gamer_eventos;

CREATE TABLE IF NOT EXISTS expositores_evento (
    id        BIGINT       AUTO_INCREMENT PRIMARY KEY,
    evento_id BIGINT       NOT NULL,
    nombre    VARCHAR(80)  NOT NULL,
    tema      VARCHAR(150) NOT NULL,
    orden     INT          NOT NULL,
    CONSTRAINT fk_expositores_evento FOREIGN KEY (evento_id) REFERENCES eventos (id) ON DELETE CASCADE
);

-- empresa_id es el id de la cuenta en gamer_usuarios
CREATE TABLE IF NOT EXISTS marcas (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    empresa_id  BIGINT       NOT NULL,
    nombre      VARCHAR(60)  NOT NULL,
    descripcion VARCHAR(300) NOT NULL,
    CONSTRAINT uq_marcas_nombre UNIQUE (empresa_id, nombre)
);

-- Eventos en los que estara presente cada marca
CREATE TABLE IF NOT EXISTS marcas_eventos (
    marca_id  BIGINT NOT NULL,
    evento_id BIGINT NOT NULL,
    PRIMARY KEY (marca_id, evento_id),
    CONSTRAINT fk_presencia_marca FOREIGN KEY (marca_id) REFERENCES marcas (id) ON DELETE CASCADE,
    CONSTRAINT fk_presencia_evento FOREIGN KEY (evento_id) REFERENCES eventos (id) ON DELETE CASCADE
);

-- Secciones del sitio donde se muestra cada aviso
CREATE TABLE IF NOT EXISTS banners_secciones (
    banner_id BIGINT      NOT NULL,
    seccion   VARCHAR(10) NOT NULL,
    PRIMARY KEY (banner_id, seccion),
    CONSTRAINT fk_secciones_banner FOREIGN KEY (banner_id) REFERENCES banners (id) ON DELETE CASCADE,
    CONSTRAINT ck_banners_seccion CHECK (seccion IN ('INICIO', 'BUSQUEDA', 'DETALLE'))
);

-- Datos de ejemplo, solo para lo que publico la plataforma y todavia no los tiene
INSERT IGNORE INTO banners_secciones (banner_id, seccion)
SELECT id, 'INICIO' FROM banners WHERE marca_id IS NULL;

UPDATE eventos SET estacionamiento = id % 2 = 0, locomocion = TRUE, comida = id % 3 <> 0, alojamiento = id % 4 = 0
WHERE autor_id IS NULL AND modalidad = 'PRESENCIAL';

UPDATE eventos SET destacado = TRUE WHERE autor_id IS NULL AND interesados >=
    (SELECT corte FROM (SELECT interesados AS corte FROM eventos ORDER BY interesados DESC LIMIT 1 OFFSET 3) AS mayores);

INSERT INTO expositores_evento (evento_id, nombre, tema, orden)
SELECT e.id, x.nombre, x.tema, x.orden
FROM eventos e
JOIN (SELECT 0 AS grupo, 'Daniela Fuentes' AS nombre, 'Estrategia y trabajo en equipo' AS tema, 1 AS orden
      UNION ALL SELECT 0, 'Ignacio Soto', 'Comentarios y análisis de partidas', 2
      UNION ALL SELECT 1, 'Carolina Vega', 'Desarrollo de videojuegos en Chile', 1
      UNION ALL SELECT 1, 'Felipe Araya', 'Cómo empezar en los esports', 2) x ON x.grupo = e.id % 2
WHERE e.autor_id IS NULL AND NOT EXISTS (SELECT 1 FROM expositores_evento o WHERE o.evento_id = e.id);
