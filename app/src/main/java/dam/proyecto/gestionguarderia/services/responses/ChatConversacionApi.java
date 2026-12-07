package dam.proyecto.gestionguarderia.services.responses;

import java.util.List;

// Lo que devuelve GET /api/chat/{usuarioId}/conversacion/{interlocutorId}.
// Los mensajes llegan ordenados del más antiguo al más nuevo.
public class ChatConversacionApi {

    public UsuarioApi usuario;
    public UsuarioApi interlocutor;
    public int total;
    public int noLeidos;
    public boolean puedeEscribir;
    public List<MensajeApi> mensajes;
}
