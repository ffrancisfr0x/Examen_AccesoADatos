package dao;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import model.MascotaJson;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MascotaJsonDAO implements MascotaDAO {

    private final Path ruta;
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())                       // LocalDate
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)    // "2026-12-11" y no [2026,12,11]
            .enable(SerializationFeature.INDENT_OUTPUT);                // JSON bonito, con saltos de línea

    public MascotaJsonDAO(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    public List<MascotaJson> leerMascotas() {
        if (!Files.exists(ruta)) {
            return new ArrayList<>();
        }
        try {
            return mapper.readValue(ruta.toFile(), new TypeReference<List<MascotaJson>>() { });
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer " + ruta, e);
        }
    }

    @Override
    public void guardarAgenda(LocalDate fecha, List<String> lineas) {
        Path carpeta = ruta.getParent();
        Path rutaAgenda = carpeta == null
                ? Path.of("agenda-" + fecha + ".txt")
                : carpeta.resolve("agenda-" + fecha + ".txt");

        try {
            if (carpeta != null) {
                Files.createDirectories(carpeta);
            }
            Files.write(rutaAgenda, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo guardar la agenda en " + rutaAgenda, e);
        }
    }
}
