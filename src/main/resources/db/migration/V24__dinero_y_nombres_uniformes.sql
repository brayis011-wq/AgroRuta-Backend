-- Un solo tamaño para el dinero y los mismos nombres de columna en todas las tablas.
--
-- 1. Todo el dinero en decimal(14,2), como ya están costos, ventas y gastos desde V17 y V19.
--    Antes los jornales y cargos iban en (10,2) (hasta $99.999.999) y nóminas y pagos en (12,2).
--    Agrandar un decimal no pierde datos.
ALTER TABLE cargos MODIFY COLUMN valor_jornal decimal(14,2) NOT NULL;
ALTER TABLE cargos MODIFY COLUMN valor_kilo decimal(14,2) DEFAULT NULL;
ALTER TABLE jornales MODIFY COLUMN valor_jornal decimal(14,2) NOT NULL;
ALTER TABLE jornales MODIFY COLUMN valor_kilo decimal(14,2) DEFAULT NULL;
ALTER TABLE nominas MODIFY COLUMN valor_total decimal(14,2) NOT NULL;
ALTER TABLE pagos MODIFY COLUMN monto decimal(14,2) NOT NULL;

-- 2. La fecha en que se creó un registro se llama creado_en en todas las tablas
--    (antes también fecha_creacion, fecha_registro y creada_en).
ALTER TABLE usuarios RENAME COLUMN fecha_creacion TO creado_en;
ALTER TABLE fincas RENAME COLUMN fecha_registro TO creado_en;
ALTER TABLE suscripciones_push RENAME COLUMN creada_en TO creado_en;
ALTER TABLE claves_push RENAME COLUMN creada_en TO creado_en;

-- 3. La única tabla con nombre en inglés pasa a español, como las otras 39.
--    Las claves foráneas que la apuntan siguen funcionando con el nombre nuevo.
RENAME TABLE agricultural_inputs TO insumos_agricolas;
