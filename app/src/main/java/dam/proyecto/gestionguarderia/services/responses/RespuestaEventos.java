package dam.proyecto.gestionguarderia.services.responses;

import java.util.List;

// Lo que devuelve GET /api/eventos.
public class RespuestaEventos {

    public int total;
    public List<EventoApi> eventos;
}
