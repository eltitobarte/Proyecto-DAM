package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.AlumnoApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaTutorAlumnos;

/**
 * Ficha del menor.
 *
 * El nombre y el aula del niño vienen de la API (solo lectura).
 * El número de tarjeta y el teléfono del pediatra se pueden editar: se activan
 * al pulsar el botón "Editar".
 */
public class PMTFichaMenorActivity extends AppCompatActivity {

    // Cliente para hablar con la API (se apaga en onDestroy)
    private ApiService api;

    // Textos de la parte de arriba: nombre del niño y su clase
    private TextView tvChildName;
    private TextView tvChildClass;

    // Id del alumno que nos han pasado al abrir la pantalla
    private int alumnoId;

    private EditText etCard;
    private EditText etPediatrician;
    private TextView btnEdit;
    private TextView btnSave;
    private TextView btnCancel;

    // Aquí apuntamos lo que ponía antes de editar, para poder dejarlo igual si se cancela
    private String tarjetaAntes;
    private String pediatraAntes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_07_ficha_menor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Enlazamos los textos de la parte de arriba
        tvChildName = findViewById(R.id.tvChildName);
        tvChildClass = findViewById(R.id.tvChildClass);

        etCard = findViewById(R.id.etCard);
        etPediatrician = findViewById(R.id.etPediatrician);
        btnEdit = findViewById(R.id.btnEdit);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        // Creamos el cliente HTTP que usaremos para pedir los datos del niño
        api = new ApiService();

        // La tarjeta y el pediatra todavía no existen en la API;
        // se quedan como datos locales. Cuando el backend los añada, aquí irá el PATCH.

        // Al entrar solo se ve el botón de editar
        modoEdicion(false);

        btnEdit.setOnClickListener(v -> modoEdicion(true));

        btnSave.setOnClickListener(v -> {
            modoEdicion(false);
            Toast.makeText(this, R.string.child_saved, Toast.LENGTH_SHORT).show();
        });

        btnCancel.setOnClickListener(v -> {
            // Dejamos los datos como estaban antes de empezar a editar
            etCard.setText(tarjetaAntes);
            etPediatrician.setText(pediatraAntes);
            modoEdicion(false);
        });

        // Barra superior
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivProfile).setOnClickListener(v -> startActivity(new Intent(this, PMTPerfilActivity.class)));

        // El id del alumno nos llega desde la pantalla anterior (normalmente Inicio)
        alumnoId = getIntent().getIntExtra("alumnoId", 0);

        if (alumnoId > 0) {
            // Si tenemos id, pedimos sus datos a la API
            cargarAlumno();
        } else {
            // Sin id no hay nada que buscar: avisamos y dejamos la pantalla como está
            Toast.makeText(this, R.string.ficha_sin_datos, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Pide a la API los alumnos del tutor y se queda con el que tiene nuestro id.
     *
     * Usamos el endpoint del tutor (el mismo de Menores) para evitar tener que
     * tratar las relaciones IRI que devuelve API Platform en /api/alumnos.
     */
    private void cargarAlumno() {
        // El id del tutor lo guardamos en la sesión local al hacer login
        int tutorId = new ConfigApp(this).getUserId();

        if (tutorId == 0) {
            // Sin sesión no podemos pedir la lista de alumnos del tutor
            Toast.makeText(this, R.string.ficha_sin_datos, Toast.LENGTH_LONG).show();
            return;
        }

        // Ruta del contrato: solo los alumnos activos
        String ruta = "/api/tutor_legal/" + tutorId + "/alumnos?activos=1";

        // La petición va en segundo plano y el resultado llega al hilo principal,
        // así que dentro del callback ya podemos tocar los TextView.
        api.getAsync(ruta, RespuestaTutorAlumnos.class, new ApiService.Callback<RespuestaTutorAlumnos>() {

            @Override
            public void onSuccess(RespuestaTutorAlumnos datos) {
                // Recorremos la lista buscando el alumno de esta ficha
                AlumnoApi encontrado = null;

                if (datos != null && datos.alumnos != null) {
                    for (AlumnoApi alumno : datos.alumnos) {
                        if (alumno.id == alumnoId) {
                            encontrado = alumno;
                            break; // ya lo tenemos, no hace falta seguir
                        }
                    }
                }

                if (encontrado != null) {
                    // Nombre y apellidos juntos, igual que en el listado
                    tvChildName.setText(encontrado.nombre + " " + encontrado.apellidos);

                    // El aula puede no venir; en ese caso dejamos el texto vacío
                    String aula = "";
                    if (encontrado.aula != null) {
                        aula = encontrado.aula.aulaNombre;
                    }
                    tvChildClass.setText(aula);
                } else {
                    // El tutor no tiene ese alumno (o la lista vino vacía)
                    Toast.makeText(PMTFichaMenorActivity.this, R.string.ficha_sin_datos, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Si no hubo conexión es un fallo de red; el resto son fallos del servidor
                if (error.isNetworkError()) {
                    Toast.makeText(PMTFichaMenorActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTFichaMenorActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Activa o desactiva la edición de los dos campos.
     * Si se empieza a editar, guardamos una copia de lo que había.
     */
    private void modoEdicion(boolean editando) {
        etCard.setEnabled(editando);
        etPediatrician.setEnabled(editando);

        if (editando) {
            tarjetaAntes = etCard.getText().toString();
            pediatraAntes = etPediatrician.getText().toString();
        }

        // Cuando estamos editando no tiene sentido el botón de editar, y al revés
        btnEdit.setVisibility(editando ? View.GONE : View.VISIBLE);
        btnSave.setVisibility(editando ? View.VISIBLE : View.GONE);
        btnCancel.setVisibility(editando ? View.VISIBLE : View.GONE);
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
