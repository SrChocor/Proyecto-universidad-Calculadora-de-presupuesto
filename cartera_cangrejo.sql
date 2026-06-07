-- ============================================================
-- Cartera del Cangrejo - Script de base de datos (SQLite)
-- Estructura + datos de ejemplo (usuarios Ana, Carlos, Sofia)
-- Reconstruir:  sqlite3 cartera_cangrejo.db < cartera_cangrejo.sql
-- ============================================================

PRAGMA foreign_keys = ON;

DROP TABLE IF EXISTS gastos;
DROP TABLE IF EXISTS categorias;
DROP TABLE IF EXISTS usuarios;

-- ---------- Estructura ----------
CREATE TABLE usuarios (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre   TEXT    NOT NULL UNIQUE COLLATE NOCASE,
    password TEXT    NOT NULL
);

CREATE TABLE categorias (
    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre               TEXT    NOT NULL,
    color_hex            TEXT    NOT NULL DEFAULT 'FF9900',
    presupuesto_planeado REAL    NOT NULL DEFAULT 0,
    usuario_id           INTEGER NOT NULL,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE TABLE gastos (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    valor        REAL    NOT NULL,
    fecha        TEXT    NOT NULL,
    lugar        TEXT    NOT NULL DEFAULT '',
    descripcion  TEXT    NOT NULL DEFAULT '',
    categoria_id INTEGER NOT NULL,
    usuario_id   INTEGER NOT NULL,
    FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id)   REFERENCES usuarios(id)   ON DELETE CASCADE
);

-- ---------- Datos: usuarios (contraseña de todos: 1234) ----------
INSERT INTO usuarios (id,nombre,password) VALUES (1,'Ana','1234');
INSERT INTO usuarios (id,nombre,password) VALUES (2,'Carlos','1234');
INSERT INTO usuarios (id,nombre,password) VALUES (3,'Sofia','1234');

-- ---------- Datos: categorias ----------
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (1,'Comida','FF9900',600000.0,1);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (2,'Transporte','00CC33',200000.0,1);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (3,'Ocio','CC00FF',150000.0,1);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (4,'Salud','0099FF',120000.0,1);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (5,'Zapatos','FF3333',300000.0,1);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (6,'Comida','FF9900',700000.0,2);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (7,'Transporte','00CC33',250000.0,2);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (8,'Ocio','CC00FF',200000.0,2);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (9,'Salud','0099FF',100000.0,2);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (10,'Alcohol','FF3333',180000.0,2);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (11,'Impresiones','FFD700',80000.0,2);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (12,'Comida','FF9900',650000.0,3);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (13,'Transporte','00CC33',220000.0,3);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (14,'Ocio','CC00FF',180000.0,3);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (15,'Salud','0099FF',130000.0,3);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (16,'Mascotas','FF3333',150000.0,3);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (17,'Suscripciones','FFD700',90000.0,3);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (18,'Gimnasio','00CCAA',120000.0,3);
INSERT INTO categorias (id,nombre,color_hex,presupuesto_planeado,usuario_id) VALUES (19,'Regalos','FF66B2',200000.0,3);

-- ---------- Datos: gastos ----------
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (1,25000.0,'2026-06-01','Restaurante El Corral','Almuerzo',1,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (2,18000.0,'2026-06-01','Tienda D1','Snacks',1,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (3,45000.0,'2026-06-02','Exito','Mercado semanal',1,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (4,12000.0,'2026-06-03','Juan Valdez','Cafe y postre',1,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (5,30000.0,'2026-06-04','Frisby','Almuerzo',1,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (6,8000.0,'2026-06-01','SITP','Pasajes bus',2,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (7,15000.0,'2026-06-02','Uber','Carrera al centro',2,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (8,8000.0,'2026-06-03','SITP','Pasajes bus',2,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (9,22000.0,'2026-06-04','Terpel','Gasolina',2,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (10,35000.0,'2026-06-02','Cine Colombia','Pelicula 2D',3,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (11,20000.0,'2026-06-03','Spotify','Suscripcion mensual',3,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (12,40000.0,'2026-06-01','Cruz Verde','Medicamentos',4,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (13,30000.0,'2026-06-04','Drogueria','Vitaminas',4,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (14,120000.0,'2026-06-02','Bata','Zapatos formales',5,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (15,80000.0,'2026-06-03','Payless','Tenis deportivos',5,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (16,35000.0,'2026-06-04','Bosi','Cordones y betun',5,1);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (17,38000.0,'2026-06-01','La Brasa Roja','Pollo asado',6,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (18,52000.0,'2026-06-02','Carulla','Mercado',6,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (19,16000.0,'2026-06-03','Subway','Sandwich',6,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (20,28000.0,'2026-06-04','Crepes & Waffles','Almuerzo',6,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (21,12000.0,'2026-06-01','Uber','Carrera oficina',7,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (22,9000.0,'2026-06-02','SITP','Pasajes',7,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (23,60000.0,'2026-06-03','Terpel','Gasolina',7,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (24,45000.0,'2026-06-01','Cine Colombia','Pelicula 3D',8,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (25,30000.0,'2026-06-04','Bar La Esquina','Salida amigos',8,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (26,50000.0,'2026-06-02','Colsubsidio','Consulta',9,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (27,25000.0,'2026-06-03','Farmatodo','Medicamentos',9,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (28,35000.0,'2026-06-01','Licorera La 80','Cerveza artesanal',10,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (29,60000.0,'2026-06-03','Dislicores','Botella de vino',10,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (30,25000.0,'2026-06-04','Tienda de barrio','Six pack',10,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (31,15000.0,'2026-06-02','Panamericana','Impresion informe',11,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (32,8000.0,'2026-06-04','Servicopias','Fotocopias',11,2);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (33,30000.0,'2026-06-01','Wok','Cena',12,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (34,48000.0,'2026-06-02','Jumbo','Mercado',12,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (35,14000.0,'2026-06-03','Tostao','Desayuno',12,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (36,26000.0,'2026-06-04','Sierra Nevada','Almuerzo',12,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (37,10000.0,'2026-06-01','SITP','Pasajes',13,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (38,18000.0,'2026-06-02','Cabify','Carrera',13,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (39,45000.0,'2026-06-04','Primax','Gasolina',13,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (40,38000.0,'2026-06-02','Teatro Mayor','Obra de teatro',14,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (41,22000.0,'2026-06-03','Netflix','Suscripcion',14,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (42,55000.0,'2026-06-01','Sura','Consulta medica',15,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (43,28000.0,'2026-06-04','Cruz Verde','Medicamentos',15,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (44,45000.0,'2026-06-02','Petco','Concentrado perro',16,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (45,30000.0,'2026-06-03','Veterinaria Animal','Vacuna',16,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (46,22000.0,'2026-06-01','Spotify Premium','Mensualidad',17,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (47,18000.0,'2026-06-04','Disney+','Mensualidad',17,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (48,85000.0,'2026-06-01','Bodytech','Mensualidad gimnasio',18,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (49,60000.0,'2026-06-03','Falabella','Regalo cumpleanos',19,3);
INSERT INTO gastos (id,valor,fecha,lugar,descripcion,categoria_id,usuario_id) VALUES (50,45000.0,'2026-06-04','Tugo','Detalle aniversario',19,3);
