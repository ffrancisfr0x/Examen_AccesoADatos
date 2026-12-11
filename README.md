# Gestión veterinaria

Aplicación de consola para practicar persistencia de datos en Java. Las historias están separadas según la tecnología:

| Historias | Tecnología | Operaciones |
|---|---|---|
| HU1-HU2 | Ficheros JSON y texto | Leer mascotas y generar agendas |
| HU3-HU5 | JDBC con MySQL | Importar mascotas, registrar visitas y consultar facturación |
| HU6-HU9 | Hibernate con MySQL | Guardar mascota con visitas, consultar fichas, mover visitas y buscar visitas caras |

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

## Ejecutar las historias

Los comandos siguientes se indican como argumentos de la configuración de ejecución de `main.Main`. Las fechas usan el formato `AAAA-MM-DD`; cuando un texto contiene espacios, escríbelo entre comillas.

### Ficheros y JDBC

- **Sin argumentos:** ejecuta HU1-HU9 en orden con datos de prueba, incluidos casos de error. Al repetir, se insertan nuevos datos de prueba para HU4 y HU6.
- **HU4:** `registrarVisita <idMascota> <fecha> <motivo> <importe>`. Por ejemplo: `registrarVisita 1 2026-12-10 "Revisión general" 35.50`. También se ejecutan las otras historias del flujo principal.

HU3 importa `data/mascotas.json` en MySQL y evita insertar una mascota duplicada por nombre y dueño. HU2 utiliza las visitas incluidas en ese JSON para generar las agendas en `data/agenda-<fecha>.txt`.

Para repetir la demostración automática desde una base de datos vacía, elimina también el volumen de Docker y vuelve a arrancar MySQL:

```powershell
docker compose down -v
docker compose up -d
```

`docker compose down -v` elimina permanentemente los datos guardados en el volumen local de MySQL.

### Hibernate

Se ejecuta una historia Hibernate cada vez:

- **HU6:** `HU6 <nombre> <especie> <fechaNacimiento|-> <nombreDueno> <telefonoDueno|-> [<fechaVisita> <motivo> <importe>]...`

  Guarda una mascota con cero o más visitas en una transacción. Usa `-` si no se proporciona la fecha de nacimiento o el teléfono. Ejemplo: `HU6 "Luna Nueva" Perro 2021-04-12 "Ana López" 600111222 2026-12-10 "Vacunación anual" 35.50`

- **HU7:** `HU7 <idMascota>`. Muestra los datos de la mascota y sus visitas.
- **HU8:** `HU8 <idVisita> <idMascotaDestino>`. Cambia una visita a la mascota indicada conservando fecha, motivo e importe.
- **HU9:** `HU9 <importeMinimo>`. Lista las visitas que superan el importe indicado, ordenadas de mayor a menor, con el nombre de la mascota y su dueño.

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
