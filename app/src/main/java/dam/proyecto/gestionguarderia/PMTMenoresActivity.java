package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.AlumnoApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaTutorAlumnos;

// Listado de menores (Baby).
// La lista es un RecyclerView y ahora se rellena con los niños que devuelve la API
// para el tutor legal que ha iniciado sesión.
public class PMTMenoresActivity extends AppCompatActivity {

    // Cliente para hablar con la API (lo apagamos en onDestroy)
    private ApiService api;

    // Lista de niños que pintamos. La creamos vacía y vamos metiendo los de la API.
    private List<Menor> menores = new ArrayList<>();

    // El adaptador se queda con la MISMA lista de arriba, así que cuando la
    // cambiamos solo tenemos que avisarle con notifyDataSetChanged().
    private MenoresAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_02_menores);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Arriba: el menú hace de "volver" y el muñeco lleva al perfil
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivProfile).setOnClickListener(v -> startActivity(new Intent(this, PMTPerfilActivity.class)));

        // Creamos el cliente HTTP
        api = new ApiService();

        // Preparamos la lista vacía y su adaptador. Al principio no hay niños:
        // se llenará cuando llegue la respuesta del servidor.
        RecyclerView lista = findViewById(R.id.listaMenores);
        lista.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MenoresAdapter(menores, menor -> abrirDiario(menor));
        lista.setAdapter(adapter);

        // Y ahora sí, pedimos los niños de verdad
        cargarMenores();
    }

    // Pide a la API los niños activos del tutor legal que está logueado
    private void cargarMenores() {
        // El id del tutor lo guardamos en la sesión local al hacer login
        int tutorId = new ConfigApp(this).getUserId();

        if (tutorId == 0) {
            // Si no hay id es que no hay sesión: no tiene sentido llamar a la API
            Toast.makeText(this, R.string.error_generico, Toast.LENGTH_LONG).show();
            return;
        }

        // Ruta del contrato: solo los alumnos activos
        String ruta = "/api/tutor_legal/" + tutorId + "/alumnos?activos=1";

        // La petición va en segundo plano y el resultado llega al hilo principal,
        // así que dentro del callback ya podemos tocar la pantalla.
        api.getAsync(ruta, RespuestaTutorAlumnos.class, new ApiService.Callback<RespuestaTutorAlumnos>() {

            @Override
            public void onSuccess(RespuestaTutorAlumnos datos) {
                // Empezamos con la lista limpia por si ya tenía algo
                menores.clear();

                if (datos != null && datos.alumnos != null) {
                    // Por cada alumno de la API creamos un Menor para la lista
                    for (AlumnoApi alumno : datos.alumnos) {
                        // Nombre y apellidos juntos para que se lea bien en la fila
                        String nombreCompleto = alumno.nombre + " " + alumno.apellidos;

                        // El aula puede no venir; en ese caso dejamos el texto vacío
                        String aula = "";
                        if (alumno.aula != null) {
                            aula = alumno.aula.aulaNombre;
                        }

                        menores.add(new Menor(alumno.id, nombreCompleto, aula));
                    }
                }

                // Avisamos al adaptador de que la lista ha cambiado para que repinte
                adapter.notifyDataSetChanged();

                // Si el tutor no tiene niños activos, se lo decimos
                if (menores.isEmpty()) {
                    Toast.makeText(PMTMenoresActivity.this, R.string.menores_empty, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Si no hubo conexión es un fallo de red; el resto son fallos del servidor
                if (error.isNetworkError()) {
                    Toast.makeText(PMTMenoresActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTMenoresActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    // Abre el diario del niño, mandándole su nombre y su id
    private void abrirDiario(Menor menor) {
        Intent intent = new Intent(this, PMTDiarioActivity.class);
        intent.putExtra("nombre", menor.nombre);
        intent.putExtra("alumnoId", menor.id);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP cuando la pantalla se destruye
        if (api != null) {
            api.shutdown();
        }
    }
}
