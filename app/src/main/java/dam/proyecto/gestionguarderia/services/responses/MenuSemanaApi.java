package dam.proyecto.gestionguarderia.services.responses;

import java.util.List;

/**
 * Respuesta de GET /api/menus/semana?desde=YYYY-MM-DD&alumno={id}.
 *
 * <p>Gson rellena estos campos directamente con los nombres del JSON, por eso
 * las clases de dentro son estáticas y los atributos públicos.
 */
public class MenuSemanaApi {

    public String desde;
    public String hasta;
    public AlumnoMenuApi alumno;
    public AulaApi aula;
    public int totalMenus;
    public List<DiaApi> dias;
    public List<AlertaApi> alertas;

    // El alumno que viene dentro de la respuesta (solo id y nombre)
    public static class AlumnoMenuApi {
        public int id;
        public String nombre;
    }

    // Un día de la semana con su lista de menús
    public static class DiaApi {
        public String fecha;
        public String diaSemana;
        public List<MenuDiaApi> menus;
    }

    // Un menú concreto de un día
    public static class MenuDiaApi {
        public int id;
        public String menu;
        public List<String> alergenos;
        public boolean alertaAlergia;
        public List<String> alergenosCoincidentes;
    }

    // Un aviso de alérgeno (por si la pantalla quiere destacarlo)
    public static class AlertaApi {
        public String fecha;
        public String menu;
        public String alergeno;
    }
}
