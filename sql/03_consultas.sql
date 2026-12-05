USE musicstream;

-- Consultar usuarios registrados
SELECT id_usuario, nombre_usuario, correo_electronico,
       tipo_usuario, saldo
FROM usuarios;

-- Consultar artistas registrados
SELECT * FROM artistas;

-- Consultar albumes registrados
SELECT * FROM albumes;

-- Consultar canciones registradas
SELECT * FROM canciones;

-- Consultar catalogos musicales
SELECT * FROM catalogos;

-- Consultar canciones disponibles en el catalogo
SELECT c.*
FROM canciones c
         INNER JOIN catalogo_canciones cc
                    ON c.id_cancion = cc.id_cancion;

-- Consultar listas de reproduccion
SELECT * FROM listas_reproduccion;

-- Consultar canciones de las listas de reproduccion
SELECT * FROM lista_canciones;

-- Consultar compras realizadas
SELECT * FROM compras;

-- Consultar calificaciones registradas
SELECT * FROM calificaciones;