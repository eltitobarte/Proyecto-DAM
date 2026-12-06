package dam.proyecto.gestionguarderia.services.responses;

// Lo que devuelve POST /api/login.
// Los nombres de los campos tienen que ser iguales que en el JSON.
public class RespuestaLogin {

    public int id;
    public String correoElectronico;
    public String nombre;
    public String apellidos;
    public String[] roles;
}
