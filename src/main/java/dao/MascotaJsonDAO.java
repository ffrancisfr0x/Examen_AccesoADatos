package dao;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import model.Mascota;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MascotaJsonDAO implements MascotaDAO {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private final Path ruta;

    public MascotaJsonDAO(Path ruta) {
        this.ruta = ruta;
    }

    @Override
    public List<Mascota> cargarMascotas() {
        if (!Files.isRegularFile(ruta)) {
            throw new PersistenciaException("No existe el fichero de mascotas: " + ruta);
        }

        try {
            JsonNode raiz = MAPPER.readTree(ruta.toFile());
            if (raiz != null && raiz.isArray()) {
                return new ArrayList<>(MAPPER.convertValue(raiz, new TypeReference<List<Mascota>>() { }));
            }
            if (raiz != null && raiz.isObject()) {
                return new ArrayList<>(List.of(MAPPER.treeToValue(raiz, Mascota.class)));
            }
            throw new PersistenciaException("El fichero no contiene una mascota ni una lista de mascotas: " + ruta);
        } catch (IOException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron cargar las mascotas desde " + ruta, e);
        }
    }
}
