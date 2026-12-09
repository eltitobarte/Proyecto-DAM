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

import java.util.HashMap;
import java.util.Map;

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

        // La tarjeta y el teléfono del pediatra sí existen en la API:
        // se leen al entrar y se guardan con un PATCH al pulsar Guardar.

        // Al entrar solo se ve el botón de editar
        modoEdicion(false);

        btnEdit.setOnClickListener(v -> modoEdicion(true));

        btnSave.setOnClickListener(v -> guardarCambios());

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

                    // Ahora pedimos la tarjeta y el pediatra, que son los datos editables
                    cargarDatosEditables();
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
     * Pide a la API la tarjeta sanitaria y el teléfono del pediatra.
     *
     * Usamos /api/alumnos/{id}, que devuelve el alumno entero.
     * En el endpoint del tutor esos dos campos no vienen, por eso hacemos
     * esta segunda llamada.
     */
    private void cargarDatosEditables() {
        String ruta = "/api/alumnos/" + alumnoId;

        api.getAsync(ruta, AlumnoApi.class, new ApiService.Callback<AlumnoApi>() {

            @Override
            public void onSuccess(AlumnoApi alumno) {
                if (alumno == null) {
                    return;
                }

                // La tarjeta es un número. Si no hay, se muestra vacía.
                if (alumno.tarjetaSanitaria == null) {
                    etCard.setText("");
                } else {
                    etCard.setText(String.valueOf(alumno.tarjetaSanitaria));
                }

                // El teléfono puede ser null. Si no hay, se muestra vacío.
                etPediatrician.setText(alumno.telefonoPediatra == null ? "" : alumno.telefonoPediatra);

                // Guardamos una copia para poder cancelar sin perder lo que había.
                tarjetaAntes = etCard.getText().toString();
                pediatraAntes = etPediatrician.getText().toString();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
            }
        });
    }

    /**
     * Guarda la tarjeta y el pediatra con un PATCH.
     *
     * Solo mandamos esos dos campos: el resto del alumno no se toca.
     */
    private void guardarCambios() {
        String tarjetaTexto = etCard.getText().toString().trim();
        String pediatraTexto = etPediatrician.getText().toString().trim();

        // El cuerpo del PATCH lleva solo los campos editables.
        Map<String, Object> cuerpo = new HashMap<>();

        // La tarjeta solo se manda si el usuario ha escrito algo.
        if (!tarjetaTexto.isEmpty()) {
            try {
                cuerpo.put("tarjetaSanitaria", Integer.parseInt(tarjetaTexto));
            } catch (NumberFormatException ex) {
                // Si no es un número, avisamos y no cerramos la edición.
                Toast.makeText(this, "La tarjeta sanitaria debe ser un número", Toast.LENGTH_LONG).show();
                return;
            }
        }

        // El teléfono se manda siempre; si está vacío, se guarda vacío.
        cuerpo.put("telefonoPediatra", pediatraTexto);

        // Apagamos el botón mientras se guarda, para no mandar dos PATCH seguidos.
        btnSave.setEnabled(false);

        api.patchAsync("/api/alumnos/" + alumnoId, cuerpo, AlumnoApi.class,
                new ApiService.Callback<AlumnoApi>() {

                    @Override
                    public void onSuccess(AlumnoApi alumno) {
                        // Lo guardado pasa a ser el nuevo "valor anterior".
                        tarjetaAntes = etCard.getText().toString();
                        pediatraAntes = etPediatrician.getText().toString();

                        btnSave.setEnabled(true);
                        modoEdicion(false);
                        Toast.makeText(PMTFichaMenorActivity.this,
                                R.string.child_saved, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(ApiService.ApiException error) {
                        // Si falla, dejamos la pantalla en modo edición para reintentar.
                        btnSave.setEnabled(true);
                        mostrarError(error);
                    }
                });
    }

    /**
     * Muestra el error de red o el error general.
     */
    private void mostrarError(ApiService.ApiException error) {
        if (error.isNetworkError()) {
            Toast.makeText(this, R.string.error_conexion, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, R.string.error_generico, Toast.LENGTH_LONG).show();
        }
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
