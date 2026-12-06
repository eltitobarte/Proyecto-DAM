package dam.proyecto.gestionguarderia.services.responses;

import java.util.List;

// Lo que devuelve GET /api/tutor_legal/{id}/alumnos.
public class RespuestaTutorAlumnos {

    public TutorLegalApi tutorLegal;
    public int total;
    public List<AlumnoApi> alumnos;
}
