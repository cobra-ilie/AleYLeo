-- =========================================================
-- Ale y Leo v3 - Script de base de datos MySQL (XAMPP)
-- (Opcional: Spring Boot crea las tablas solo con ddl-auto=update
--  y DataInitializer carga los datos. Este script sirve para
--  revisar el modelo o crear la BD a mano.)
-- =========================================================
CREATE DATABASE IF NOT EXISTS aleyleo CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE aleyleo;

CREATE TABLE usuario (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    correo     VARCHAR(120) NOT NULL UNIQUE,
    clave      VARCHAR(255) NOT NULL,          -- BCrypt
    telefono   VARCHAR(15),
    direccion  VARCHAR(200),
    rol        VARCHAR(20)  NOT NULL           -- CLIENTE | ADMIN
);

CREATE TABLE categoria (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(80) NOT NULL UNIQUE,
    descripcion VARCHAR(250),
    imagen      VARCHAR(250)
);

CREATE TABLE producto (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(120) NOT NULL,
    descripcion  VARCHAR(500),
    material     VARCHAR(200),
    precio       INT NOT NULL,
    stock        INT NOT NULL,
    imagen       VARCHAR(250),
    categoria_id BIGINT NOT NULL,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id)
);

CREATE TABLE pedido (
    id                BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id        BIGINT NOT NULL,
    nombre_cliente    VARCHAR(100) NOT NULL,
    telefono          VARCHAR(15),
    direccion         VARCHAR(200) NOT NULL,
    comentario        VARCHAR(300),
    fecha             DATETIME(6) NOT NULL,
    total             INT NOT NULL,
    tarjeta_ultimos4  VARCHAR(4),
    estado            VARCHAR(20) NOT NULL,   -- GENERADA | RECIBIDA | EN_PREPARACION | FINALIZADA | CANCELADA
    CONSTRAINT fk_pedido_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

CREATE TABLE pedido_detalle (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id       BIGINT NOT NULL,
    producto_id     BIGINT NOT NULL,
    nombre_producto VARCHAR(120) NOT NULL,
    precio_unitario INT NOT NULL,
    cantidad        INT NOT NULL,
    subtotal        INT NOT NULL,
    CONSTRAINT fk_detalle_pedido   FOREIGN KEY (pedido_id)   REFERENCES pedido(id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto(id)
);


CREATE TABLE favorito (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id  BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    UNIQUE (usuario_id, producto_id),
    CONSTRAINT fk_favorito_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuario(id),
    CONSTRAINT fk_favorito_producto FOREIGN KEY (producto_id) REFERENCES producto(id)
);

CREATE TABLE carro_item (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id  BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad    INT NOT NULL,
    UNIQUE (usuario_id, producto_id),
    CONSTRAINT fk_carro_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuario(id),
    CONSTRAINT fk_carro_producto FOREIGN KEY (producto_id) REFERENCES producto(id)
);

-- Registro de todo lo que se hace en la app (inicio de sesión, compras, cambios de clave, etc.)
CREATE TABLE actividad (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    correo  VARCHAR(120) NOT NULL,
    accion  VARCHAR(40)  NOT NULL,
    detalle VARCHAR(300),
    fecha   DATETIME(6)  NOT NULL
);

-- ---------- Datos ficticios ----------
INSERT INTO categoria (nombre, descripcion, imagen) VALUES
('Cerámica y greda', 'Piezas modeladas a mano y cocidas en horno', 'img_ceramica'),
('Textiles', 'Tejidos en telar y a palillo con lana natural', 'img_textil'),
('Madera', 'Utensilios y decoración tallados en madera nativa', 'img_madera'),
('Joyería', 'Aros, collares y anillos de plata y cobre', 'img_joyeria'),
('Cestería', 'Canastos y paneras de fibras vegetales', 'img_cesteria'),
('Cuero', 'Bolsos y accesorios cosidos a mano', 'img_cuero');

INSERT INTO producto (nombre, descripcion, material, precio, stock, imagen, categoria_id) VALUES
('Vasija de greda Pomaire', 'Vasija tradicional para servir o decorar.', 'Greda cocida y pulida a mano', 18990, 8, 'img_ceramica', 1),
('Set de 4 tazones', 'Tazones esmaltados en tono terracota.', 'Cerámica esmaltada', 24990, 5, 'img_ceramica', 1),
('Chanchito de la suerte', 'Clásica figura de greda de tres patas.', 'Greda negra de Quinchamalí', 7990, 15, 'img_ceramica', 1),
('Manta de telar', 'Manta de lana de oveja teñida con tintes naturales.', 'Telar mapuche, lana natural', 45990, 3, 'img_textil', 2),
('Bufanda a palillo', 'Bufanda suave y abrigada en tonos tierra.', 'Lana de alpaca a palillo', 15990, 10, 'img_textil', 2),
('Camino de mesa', 'Camino de mesa con diseño de grecas.', 'Telar de cintura, algodón', 12990, 0, 'img_textil', 2),
('Tabla para picoteo', 'Tabla grande para quesos y fiambres.', 'Madera de raulí tallada', 21990, 6, 'img_madera', 3),
('Set de cucharas', 'Tres cucharas de cocina de distintos tamaños.', 'Madera de olivo pulida', 9990, 12, 'img_madera', 3),
('Mate de palo santo', 'Mate tallado con bombilla de alpaca.', 'Palo santo y alpaca', 13990, 7, 'img_madera', 3),
('Aros de plata con lapislázuli', 'Aros colgantes con piedra nacional.', 'Plata 950 y lapislázuli', 29990, 4, 'img_joyeria', 4),
('Collar de cobre', 'Collar martillado a mano.', 'Cobre chileno martillado', 16990, 9, 'img_joyeria', 4),
('Anillo trenzado', 'Anillo de alambre de plata trenzado.', 'Plata 950', 11990, 14, 'img_joyeria', 4),
('Panera de mimbre', 'Panera ovalada con tapa.', 'Mimbre de Chimbarongo', 10990, 10, 'img_cesteria', 5),
('Canasto de coirón', 'Canasto decorativo con tejido en espiral.', 'Fibra de coirón', 19990, 5, 'img_cesteria', 5),
('Individuales de totora', 'Set de 4 individuales para la mesa.', 'Totora tejida', 8990, 20, 'img_cesteria', 5),
('Bolso de cuero', 'Bolso cruzado con costura a mano.', 'Cuero de vacuno curtido vegetal', 49990, 2, 'img_cuero', 6),
('Billetera artesanal', 'Billetera con grabado de copihue.', 'Cuero repujado', 14990, 11, 'img_cuero', 6),
('Llavero de cuero', 'Llavero con iniciales grabadas.', 'Cuero de vacuno', 3990, 30, 'img_cuero', 6);
-- Los usuarios (con clave BCrypt) los crea DataInitializer al iniciar el backend.

-- ---------- Consultas útiles para la defensa (MySQL Workbench) ----------
-- SELECT * FROM actividad ORDER BY fecha DESC;
-- SELECT * FROM pedido ORDER BY fecha DESC;
-- SELECT u.correo, p.nombre, c.cantidad FROM carro_item c JOIN usuario u ON u.id = c.usuario_id JOIN producto p ON p.id = c.producto_id;
-- SELECT u.correo, p.nombre FROM favorito f JOIN usuario u ON u.id = f.usuario_id JOIN producto p ON p.id = f.producto_id;
