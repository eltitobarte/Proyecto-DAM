package dam.proyecto.gestionguarderia.services.responses;

import java.util.List;

// Lo que devuelve GET /api/usuarios/{id}.
public class UsuarioApi {

    public int id;
    public String correoElectronico;
    public String nombre;
    public String apellidos;
    public List<String> roles;
    public List<TelefonoApi> telefonos;

    // Solo viene relleno cuando el usuario es un profesor (su aula).
    public AulaApi aula;
}
