package dam.proyecto.gestionguarderia;

// Una fila de la lista de conversaciones, ya preparada para pintarla.
// La rellenamos con lo que nos devuelve la API y así la pantalla no
// tiene que saber nada de la respuesta en bruto.
public class Conversacion {

    public int interlocutorId;      // id de la otra persona (el profesor)
    public String nombre;           // nombre + apellidos del interlocutor
    public String ultimoMensaje;    // texto del último mensaje (o "Sin mensajes")
    public int noLeidos;            // cuántos mensajes sin leer hay

    public Conversacion(int interlocutorId, String nombre, String ultimoMensaje, int noLeidos) {
        this.interlocutorId = interlocutorId;
        this.nombre = nombre;
        this.ultimoMensaje = ultimoMensaje;
        this.noLeidos = noLeidos;
    }

    // Si hay algún mensaje sin leer, en la fila se enciende el puntito
    public boolean tieneNoLeidos() {
        return this.noLeidos > 0;
    }
}
