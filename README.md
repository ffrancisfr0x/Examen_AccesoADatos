# Gestión veterinaria

Aplicación de consola para practicar persistencia de datos en Java. Las historias están separadas según la tecnología:

| Historias | Tecnología | Operaciones |
|---|---|---|
| H1-H2 | Ficheros JSON y texto | Leer mascotas y generar agendas |
| H3-H5 | JDBC con MySQL | Importar mascotas, registrar visitas y consultar facturación |
| H6-H9 | Hibernate con MySQL | Guardar mascota con visitas, consultar fichas, mover visitas y buscar visitas caras |

## Requisitos

- JDK compatible con la versión indicada en `pom.xml`.
- Maven, para descargar las dependencias y ejecutar la aplicación.
- Docker Desktop con Docker Compose, para arrancar MySQL.

## Preparar el proyecto

1. Desde la raíz del proyecto, inicia MySQL:

   ```powershell
   docker compose up -d
   ```

   La primera vez, Docker crea la base de datos `veterinaria` y ejecuta `data/veterinaria.sql`. MySQL se publica en el puerto `3307` del equipo.

2. Copia `src/main/resources/db.properties.example` con el nombre `db.properties` en la misma carpeta. Comprueba que `db.url`, `db.user` y `db.password` coinciden con la configuración de MySQL en `docker-compose.yml`. El archivo local `db.properties` no se debe subir a Git.

3. Abre el proyecto como proyecto Maven en el IDE, espera a que se descarguen las dependencias y ejecuta `main.Main`.

Para detener MySQL sin borrar los datos:

```powershell
docker compose down
```

## Ejecutar la aplicación

Ejecuta `main.Main` desde el IDE sin configurar argumentos. El programa recorre las historias **H1 a H9 en orden** y muestra cada resultado en la consola. Las fechas y los datos de ejemplo están definidos directamente en `Main`.

H1 lee el JSON; H2 genera la agenda del 12 de abril de 2026; H3 importa mascotas dos veces para mostrar que la segunda importación es idempotente; H4 registra una visita y prueba el caso de mascota inexistente; H5 muestra la facturación. H6 crea dos mascotas de ejemplo, H7 consulta sus fichas y un id inexistente, H8 mueve una visita y prueba un id erróneo, y H9 lista las visitas cuyo importe supera 40.

Las fechas usan el formato `AAAA-MM-DD`. H3 importa `data/mascotas.json` en MySQL usando nombre y dueño para detectar duplicados. H2 utiliza las visitas de ese JSON para escribir la agenda en `data/agenda-2026-04-12.txt`.

Para repetir la demostración automática desde una base de datos vacía, elimina también el volumen de Docker y vuelve a arrancar MySQL:

```powershell
docker compose down -v
docker compose up -d
```

`docker compose down -v` elimina permanentemente los datos guardados en el volumen local de MySQL.

## JSON y entidades

Jackson lee `data/mascotas.json` en records (`MascotaJson` y `VisitaJson`), que representan el formato del fichero. Antes de pasar los datos a JDBC o utilizarlos como entidades Hibernate, los servicios los convierten a `Mascota` y `Visita`. Así se mantienen separados los datos externos del modelo persistente; los identificadores que aparezcan en el JSON no se reutilizan al importar.

## Estructura principal

```text
src/main/java/
  config/       Configuración y cierre de las conexiones
  dao/          Acceso a ficheros y JDBC
  main/         Entrada de consola y presentación de resultados
  model/        Entidades, records del JSON y resultados
  repository/   Consultas y operaciones Hibernate
  service/      Lógica de las historias de usuario
src/main/resources/
  db.properties.example
  hibernate.cfg.xml
data/
  mascotas.json
  veterinaria.sql
```

El esquema Hibernate valida las tablas existentes al arrancar; no crea ni modifica automáticamente el esquema.
