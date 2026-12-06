package dam.proyecto.gestionguarderia;

// Datos de un menor para las listas.
// Antes se rellenaban a mano; ahora los datos llegan de la API.
public class Menor {

    // El id nos sirve para pedir después el diario de ese niño concreto
    public int id;

    public String nombre;

    // Aula del niño, por ejemplo "Baby 1". Puede venir vacía.
    public String aula;

    // Constructor antiguo: lo dejamos por si algo lo usa, pero la pantalla
    // de menores ya trabaja con el constructor nuevo.
    public Menor(String nombre) {
        this.nombre = nombre;
    }

    // Constructor nuevo: guarda el id, el nombre completo y el aula
    public Menor(int id, String nombre, String aula) {
        this.id = id;
        this.nombre = nombre;
        this.aula = aula;
    }
}
