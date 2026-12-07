package dam.proyecto.gestionguarderia.services.responses;

import java.util.Map;

// Lo que devuelve GET /api/notificaciones/{usuarioId}/resumen.
// Por ahora solo usamos "noLeidas", pero dejamos el resto de campos
// porque el servidor los manda y así la clase refleja el contrato completo.
public class NotificacionesResumenApi {

    // Usuario al que pertenece el resumen (puede venir null)
    public UsuarioApi usuario;

    public int total;
    public int leidas;
    public int noLeidas;

    // Cuántas notificaciones hay de cada tipo: {"chat": 2, "aviso": 3}
    public Map<String, Integer> porTipo;

    // Cuántas SIN LEER hay de cada tipo: {"chat": 2}
    public Map<String, Integer> noLeidasPorTipo;
}
