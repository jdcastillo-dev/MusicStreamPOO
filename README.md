# MusicStreamPOO

Proyecto de Programacion Orientada a Objetos
- Universidad CENFOTEC.

Sistema de gestion musical desarrollado en Java
con persistencia de datos en MySQL.

## Tecnologias utilizadas

- Java JDK 24.
- IntelliJ IDEA.
- MySQL.
- JDBC.
- Arquitectura MVC.
- Patron de diseño DAO.
- Git y GitHub.

## Configuracion de la base de datos

1. Abrir MySQL Workbench.
2. Ejecutar sql/01_creacion_base_datos.sql.
3. Ejecutar sql/02_insercion_datos.sql.
4. Copiar el archivo db.properties.example.
5. Renombrar la copia como db.properties.
6. Configurar las credenciales locales de MySQL.

## Ejecucion del proyecto

1. Abrir el proyecto en IntelliJ IDEA.
2. Configurar Java JDK 24.
3. Verificar la libreria MySQL Connector/J 9.1.0.
4. Ejecutar Main.java.
5. Registrar el administrador si no existe.

## Funcionalidades implementadas

- Registro de administrador y usuarios finales.
- Inicio de sesion.
- Cambio de contraseña.
- Almacenamiento seguro de contraseñas mediante hash.
- Gestion de artistas.
- Gestion de albumes.
- Gestion de canciones.
- Consulta del catalogo musical.
- Busqueda de canciones.
- Persistencia de datos mediante JDBC y DAO.
- Validaciones y manejo de excepciones.

## Funcionalidades pendientes

- Compra de canciones.
- Recargas de saldo con persistencia.
- Listas de reproduccion.
- Calificaciones.
- Top 3.
- Reproduccion de audio.
- Cola de reproduccion.

## Seguridad

El archivo db.properties contiene las credenciales
locales de MySQL y no debe subirse a GitHub.
## Colección, listas y reproducción

El usuario puede comprar canciones, recargar el saldo, administrar sus listas privadas,
calificar sus compras y consultar tres clasificaciones actualizadas al abrir el menú.
El administrador puede buscar canciones y reproducir canciones y listas de los usuarios.

Para las pruebas de audio, registra una canción con la ruta de un archivo WAV PCM local.
La ruta se interpreta en la computadora que ejecuta Java. Usa un archivo de más de
30 segundos para probar la selección aleatoria de la muestra. La reproducción y la
cola se abren desde la opción **9** del usuario final o la **8** del administrador.

Consulta [Caso de prueba 2](CASO-PRUEBA-2.md) para repetir las validaciones de compra,
calificación, reproducción, privacidad y persistencia.
