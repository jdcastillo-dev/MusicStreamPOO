-- Proyecto: MusicStreamPOO
-- Universidad CENFOTEC
-- Creacion de la base de datos y tablas

CREATE DATABASE IF NOT EXISTS musicstream;

USE musicstream;

-- Tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    correo_electronico VARCHAR(100) NOT NULL UNIQUE,
    nombre_usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasenia VARCHAR(255) NOT NULL,
    tipo_usuario ENUM('ADMINISTRADOR', 'USUARIO_FINAL') NOT NULL,
    nombre_completo VARCHAR(150),
    fecha_nacimiento DATE,
    nacionalidad VARCHAR(50),
    cedula VARCHAR(30) UNIQUE,
    avatar VARCHAR(255) DEFAULT 'default.png',
    saldo DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CHECK (saldo >= 0)
    );

-- Tabla de artistas
CREATE TABLE IF NOT EXISTS artistas (
    id_artista INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    nacionalidad VARCHAR(50) NOT NULL,
    tipo_artista VARCHAR(30) NOT NULL
    );

-- Tabla de albumes
CREATE TABLE IF NOT EXISTS albumes (
    id_album INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    id_artista INT NOT NULL,
    fecha_lanzamiento DATE NOT NULL,
    caratula VARCHAR(255) NOT NULL,
    FOREIGN KEY (id_artista) REFERENCES artistas(id_artista)
    );

-- Tabla de canciones
CREATE TABLE IF NOT EXISTS canciones (
    id_cancion INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    genero VARCHAR(50) NOT NULL,
    id_artista INT NOT NULL,
    id_compositor INT NOT NULL,
    fecha_lanzamiento DATE NOT NULL,
    id_album INT,
    caratula VARCHAR(255) DEFAULT 'default.png',
    calificacion DECIMAL(2,1) NOT NULL DEFAULT 0.0,
    precio DECIMAL(10,2) NOT NULL,
    ruta_audio VARCHAR(255) NOT NULL,

    FOREIGN KEY (id_artista) REFERENCES artistas(id_artista),
    FOREIGN KEY (id_compositor) REFERENCES artistas(id_artista),
    FOREIGN KEY (id_album) REFERENCES albumes(id_album),

    CHECK (calificacion BETWEEN 0.0 AND 5.0),
    CHECK (precio >= 0)
    );

-- Tabla de catalogos
CREATE TABLE IF NOT EXISTS catalogos (
    id_catalogo INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL
    );

-- Tabla intermedia de catalogos y canciones
CREATE TABLE IF NOT EXISTS catalogo_canciones (
    id_catalogo INT NOT NULL,
    id_cancion INT NOT NULL,

    PRIMARY KEY (id_catalogo, id_cancion),

    FOREIGN KEY (id_catalogo) REFERENCES catalogos(id_catalogo),
    FOREIGN KEY (id_cancion) REFERENCES canciones(id_cancion)
    );

-- Tabla de listas de reproduccion
CREATE TABLE IF NOT EXISTS listas_reproduccion (
    id_lista INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    fecha_creacion DATE NOT NULL,
    calificacion DECIMAL(2,1) NOT NULL DEFAULT 0.0,

    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),

    CHECK (calificacion BETWEEN 0.0 AND 5.0)
    );

-- Tabla intermedia de listas y canciones
CREATE TABLE IF NOT EXISTS lista_canciones (
    id_lista INT NOT NULL,
    id_cancion INT NOT NULL,

    PRIMARY KEY (id_lista, id_cancion),

    FOREIGN KEY (id_lista) REFERENCES listas_reproduccion(id_lista),
    FOREIGN KEY (id_cancion) REFERENCES canciones(id_cancion)
    );

-- Tabla de compras de canciones
CREATE TABLE IF NOT EXISTS compras (
    id_compra INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_cancion INT NOT NULL,
    fecha_compra DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    precio_compra DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    FOREIGN KEY (id_cancion) REFERENCES canciones(id_cancion),

    UNIQUE (id_usuario, id_cancion),

    CHECK (precio_compra >= 0)
    );

-- Tabla de calificaciones
CREATE TABLE IF NOT EXISTS calificaciones (
    id_calificacion INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_cancion INT NOT NULL,
    puntuacion DECIMAL(2,1) NOT NULL,
    fecha_calificacion DATE NOT NULL,

    FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    FOREIGN KEY (id_cancion) REFERENCES canciones(id_cancion),

    UNIQUE (id_usuario, id_cancion),

    CHECK (puntuacion BETWEEN 0.0 AND 5.0)
    );