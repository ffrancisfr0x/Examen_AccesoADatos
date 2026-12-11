# Gestión veterinaria

Proyecto de consola para practicar ficheros, JDBC y Hibernate con las historias HU1-HU9.

## Preparar MySQL

1. Arranca la base de datos desde la carpeta del proyecto:

   ```text
   docker compose up -d
   ```

2. Copia `src/main/resources/db.properties.example` como `db.properties` en la misma carpeta y ajusta la conexión si es necesario.
3. Ejecuta la clase `main.Main` desde el IDE.

## Ejecución

- Sin argumentos: ejecuta HU1, HU2, HU3 y HU5. HU2 genera la agenda de las fechas definidas en `Main`.
- `registrarVisita <idMascota> <fecha> <motivo> <importe>`: ejecuta también HU4.
- `HU6 <nombre> <especie> <fechaNacimiento|-> <nombreDueno> <telefonoDueno|-> [<fechaVisita> <motivo> <importe>]...`
- `HU7 <idMascota>`
- `HU8 <idVisita> <idMascotaDestino>`
- `HU9 <importeMinimo>`

Las fechas usan el formato `AAAA-MM-DD`. El JSON de `data/mascotas.json` se lee como records (`MascotaJson` y `VisitaJson`) y se convierte a entidades antes de usarlo en los servicios. HU3 importa las mascotas a JDBC; las visitas del JSON se usan para la agenda de HU2.
