package dam.proyecto.gestionguarderia.services.responses;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

// Un alumno tal como lo devuelve GET /api/alumnos (API Platform).
// La relacion con el aula puede venir como texto "/api/aulas/2" o como objeto.
public class AlumnoProfesorApi {

    public int id;
    public String nombre;
    public String apellidos;
    public String fechaNacimiento;
    public boolean activo;
    public Integer tarjetaSanitaria;
    public String telefonoPediatra;

    // La API puede devolver la relacion de dos formas; aceptamos las dos.
    public JsonElement aulaCodigo;
    public AulaApi aula;

    public int getAulaId() {
        if (aula != null && aula.id > 0) {
            return aula.id;
        }
        if (aulaCodigo == null || aulaCodigo.isJsonNull()) {
            return 0;
        }
        if (aulaCodigo.isJsonPrimitive()) {
            return ultimoNumero(aulaCodigo.getAsString());
        }
        if (aulaCodigo.isJsonObject()) {
            JsonObject objeto = aulaCodigo.getAsJsonObject();
            if (objeto.has("id")) {
                return objeto.get("id").getAsInt();
            }
            if (objeto.has("@id")) {
                return ultimoNumero(objeto.get("@id").getAsString());
            }
        }
        return 0;
    }

    private int ultimoNumero(String texto) {
        if (texto == null) {
            return 0;
        }
        String[] partes = texto.split("/");
        for (int i = partes.length - 1; i >= 0; i--) {
            if (!partes[i].isEmpty()) {
                try {
                    return Integer.parseInt(partes[i]);
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }
}
