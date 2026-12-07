package dam.proyecto.gestionguarderia.services.responses;

import java.util.List;

// Lo que devuelve GET /api/chat/{usuarioId}/conversaciones.
public class ChatConversacionesApi {

    public UsuarioApi usuario;
    public int totalConversaciones;
    public int noLeidos;
    public List<ConversacionApi> conversaciones;
}
