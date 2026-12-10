DROP DATABASE IF EXISTS libreria_paginas;
CREATE DATABASE libreria_paginas
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;
USE libreria_paginas;

CREATE TABLE tipo_libro (
                            id_tipo      INT         NOT NULL,
                            descripcion  VARCHAR(30) NOT NULL,
                            CONSTRAINT pk_tipo_libro PRIMARY KEY (id_tipo),
                            CONSTRAINT uq_tipo_libro_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
                         id_cliente   INT          NOT NULL AUTO_INCREMENT,
                         codigo       VARCHAR(20)  NOT NULL,
                         nombre       VARCHAR(100) NOT NULL,
                         telefono     VARCHAR(9)   NOT NULL,
                         correo       VARCHAR(120) NOT NULL,
                         CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
                         CONSTRAINT uq_cliente_codigo UNIQUE (codigo)
);

CREATE TABLE pedido_libro (
                              id                     INT          NOT NULL AUTO_INCREMENT,
                              codigo                 VARCHAR(8)   NOT NULL,
                              id_tipo                INT          NOT NULL,
                              id_cliente             INT          NOT NULL,
                              titulo                 VARCHAR(150) NOT NULL,
                              autor                  VARCHAR(100) NOT NULL,
                              cantidad_paginas       INT          NOT NULL,
                              estado                 VARCHAR(20)  NOT NULL,
                              tipo_tapa              VARCHAR(10)  NULL,
                              formato                VARCHAR(15)  NULL,
                              numero_edicion         INT          NULL,
                              incluye_ilustraciones  BOOLEAN      NULL,
                              CONSTRAINT pk_pedido_libro PRIMARY KEY (id),
                              CONSTRAINT uq_pedido_libro_codigo UNIQUE (codigo),
                              CONSTRAINT fk_pedido_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_libro (id_tipo),
                              CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
                              CONSTRAINT ck_pedido_paginas CHECK (cantidad_paginas BETWEEN 1 AND 2000),
                              CONSTRAINT ck_pedido_estado CHECK (estado IN ('Solicitado', 'Encargado', 'Recibido', 'Entregado')),
                              CONSTRAINT ck_pedido_tipo_tapa CHECK (tipo_tapa IN ('Blanda', 'Dura')),
                              CONSTRAINT ck_pedido_formato CHECK (formato IN ('Bolsillo', 'Estándar')),
                              CONSTRAINT ck_pedido_num_edicion CHECK (numero_edicion BETWEEN 1 AND 1000)
);

INSERT INTO tipo_libro (id_tipo, descripcion) VALUES (1, 'Libro Impreso');
INSERT INTO tipo_libro (id_tipo, descripcion) VALUES (2, 'Edición Especial');