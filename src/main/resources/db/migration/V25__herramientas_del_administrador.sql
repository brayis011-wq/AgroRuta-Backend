-- Herramientas del administrador: bitácora de acciones, ajustes del sistema y uso de la aplicación.

-- 1. Bitácora: quién hizo qué y cuándo (cambios de rol, copias, catálogo, anuncios...).
--    accion es un código (USUARIO_ROL, COPIA_RESTAURADA...) que el frontend traduce; detalle es el texto en español.
CREATE TABLE IF NOT EXISTS `bitacora` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `usuario_id` bigint DEFAULT NULL,
  `usuario_nombre` varchar(120) DEFAULT NULL,
  `accion` varchar(40) NOT NULL,
  `detalle` varchar(500) DEFAULT NULL,
  `creado_en` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bitacora_fecha` (`creado_en`),
  KEY `idx_bitacora_accion` (`accion`, `creado_en`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Ajustes que el administrador cambia sin tocar Render (p. ej. los límites del diagnóstico con IA).
--    Si una clave no está, se usa el valor de las variables de entorno.
CREATE TABLE IF NOT EXISTS `ajustes_sistema` (
  `clave` varchar(60) NOT NULL,
  `valor` varchar(255) NOT NULL,
  `actualizado_en` datetime(6) NOT NULL,
  PRIMARY KEY (`clave`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Días en que cada persona usó la aplicación (al iniciar o renovar la sesión), para ver el uso por semana.
CREATE TABLE IF NOT EXISTS `actividad_diaria` (
  `usuario_id` bigint NOT NULL,
  `dia` date NOT NULL,
  PRIMARY KEY (`usuario_id`, `dia`),
  KEY `idx_actividad_dia` (`dia`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Lo que ya se sabe por las sesiones guardadas (cada renovación deja una fila con su fecha)
INSERT IGNORE INTO `actividad_diaria` (`usuario_id`, `dia`)
SELECT DISTINCT `usuario_id`, DATE(`creado_en`) FROM `sesiones`;
