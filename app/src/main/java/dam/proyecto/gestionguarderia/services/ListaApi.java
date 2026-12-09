package dam.proyecto.gestionguarderia.services;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

/**
 * Convierte la respuesta de una lista de la API en objetos Java.
 *
 * <p>API Platform devuelve a veces un array y a veces un objeto con la lista
 * dentro de "hydra:member". Aqui se aceptan las dos formas para no depender
 * del formato exacto del servidor.
 */
public final class ListaApi {

    private static final Gson GSON = new Gson();

    private ListaApi() {
    }

    public static <T> List<T> desdeJson(String json, Class<T> tipo) {
        return desdeJson(json, "hydra:member", tipo);
    }

    public static <T> List<T> desdeJson(String json, String clave, Class<T> tipo) {
        List<T> lista = new ArrayList<>();

        if (json == null || json.trim().isEmpty()) {
            return lista;
        }

        JsonElement raiz = JsonParser.parseString(json);
        JsonArray array;

        if (raiz.isJsonArray()) {
            array = raiz.getAsJsonArray();
        } else if (raiz.isJsonObject() && raiz.getAsJsonObject().has(clave)) {
            array = raiz.getAsJsonObject().getAsJsonArray(clave);
        } else {
            return lista;
        }

        for (JsonElement elemento : array) {
            T objeto = GSON.fromJson(elemento, tipo);
            if (objeto != null) {
                lista.add(objeto);
            }
        }

        return lista;
    }
}
