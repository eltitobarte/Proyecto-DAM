package dam.proyecto.gestionguarderia.services.responses;

// Una conversación del listado del chat.
// interlocutor es la otra persona (el profesor o el familiar) y
// ultimoMensaje puede venir null si todavía no os habéis escrito.
public class ConversacionApi {

    public UsuarioApi interlocutor;
    public MensajeApi ultimoMensaje;
    public int noLeidos;
}
