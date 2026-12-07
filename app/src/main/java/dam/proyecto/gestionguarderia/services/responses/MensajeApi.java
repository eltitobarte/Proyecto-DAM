package dam.proyecto.gestionguarderia.services.responses;

// Un mensaje del chat, tal como lo devuelve la API.
// fechaEnvio viene como texto ("2026-12-06T18:20:00+01:00") y no lo usamos de momento.
public class MensajeApi {

    public int id;
    public int remitente;
    public int destinatario;
    public String mensaje;
    public String fechaEnvio;
    public boolean leida;
}
