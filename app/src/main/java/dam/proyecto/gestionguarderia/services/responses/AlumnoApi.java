package dam.proyecto.gestionguarderia.services.responses;

// Un alumno (menor), tal como lo devuelve la API.
public class AlumnoApi {

    public int id;
    public String nombre;
    public String apellidos;
    public String fechaNacimiento;
    public boolean activo;
    public AulaApi aula;

    // Estos dos campos ya existen en la API y se usan en la ficha del menor.
    public Integer tarjetaSanitaria;
    public String telefonoPediatra;
}
