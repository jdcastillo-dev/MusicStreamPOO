# Caso de prueba 2 · Compra, reproducción y persistencia

## Preparación

1. Crea la base de datos y el catálogo inicial con los scripts de `sql/` si es una instalación nueva.
2. Ejecuta `cr.ac.ucenfotec.ui.Main` desde la raíz del proyecto. Usa el administrador para registrar un artista y dos canciones activas. Asigna el mismo artista como compositor si hace falta. Guarda el ID de cada canción.
3. Pon un precio de **$1.99** a la primera canción. Usa archivos WAV PCM que pueda abrir la computadora donde se ejecuta Java. Para comprobar el inicio aleatorio de la muestra, usa un WAV de más de 30 segundos.
4. Registra dos usuarios finales de prueba, A y B, con correos, cédulas y nombres de usuario distintos. Usa sus cuentas para los siguientes pasos.

## Ejecución

| Paso | Acción | Resultado esperado |
| --- | --- | --- |
| 1 | Inicia sesión como A. | Se muestran sus listas personales y un saldo inicial de $4.99. |
| 2 | Abre **9 → 1** para escuchar una muestra de la primera canción. Después intenta escucharla completa con **9 → 2**. | Se oye una muestra de 30 segundos. La reproducción completa requiere comprarla. |
| 3 | Compra la primera canción con **2** y vuelve a intentar la misma compra. Abre **3**. | El saldo es $3.00. Se rechaza el duplicado. La colección tiene una sola copia. |
| 4 | Abre **4 → 2** y crea la lista `Favoritas`. Usa **4 → 5** para agregar la canción comprada. Intenta agregar la segunda canción. | La lista contiene la primera canción. La segunda queda fuera porque A no la ha comprado. |
| 5 | Califica la primera canción con **6** y la nota **4.0**. Abre **7** y muestra la lista. | La canción y la lista tienen nota 4.0. La canción aparece en los Top 3 aplicables. |
| 6 | Inicia sesión como B, busca `Favoritas` e intenta acceder al ID de la lista de A. Compra la primera canción y califícala con **5.0**. | La lista de A no se encuentra. El promedio de la canción pasa a 4.5. |
| 7 | Cierra y vuelve a ejecutar la aplicación. Entra como A. | Se conserva el saldo de $3.00, la canción comprada y la lista. La lista muestra el promedio actualizado de 4.5. |
| 8 | Con A, usa **9 → 2** para oír la canción completa y **9 → 3** para oír la lista. Desde el mismo submenú agrega la canción y la lista con **4** y **5**, y luego inicia la cola con **7**. | Se oye el archivo completo en la reproducción directa. La cola reproduce la canción y la lista en el orden agregado. |
| 9 | Inicia sesión como administrador. Usa **7** para buscar canciones o **8 → 3** para buscar `Favoritas` y reproducirla. | El administrador puede buscar y escuchar la lista de A y reproducir canciones completas. |

Para comprobar el contenido de la cola, usa la opción **6** del submenú de reproducción.
Para volver a ejecutar el caso con el bono inicial, usa cuentas nuevas.
