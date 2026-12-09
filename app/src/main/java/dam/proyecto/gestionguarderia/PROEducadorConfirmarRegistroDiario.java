package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.responses.RespuestaMensaje;

// Pantalla de confirmacion: ensena el resumen y, al confirmar, manda el
// registro diario a la API con POST /api/registro_diarios.
public class PROEducadorConfirmarRegistroDiario extends AppCompatActivity {

    // Cliente HTTP para hablar con el servidor (se cierra en onDestroy)
    private ApiService api;

    private ImageView btnMenu, btnPerfil;
    private TextView btnEditarRapido, tvSubtituloAlumno;
    private TextView tvResumenSueno, tvResumenAlimentacion, tvResumenPanal, tvResumenObservaciones;
    private Button btnConfirmarEnviar, btnVolverEditar;
    private TextView btnCancelar;

    // Datos que llegan desde la ficha del alumno
    private String nombreAlumno = "";
    private String siesta = "";
    private String comida = "";
    private String animo = "contento";
    private String incidencia = "";
    private int alumnoId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_03_educador_confirmar_registro_diario);

        // 1. Creamos el cliente HTTP nada mas entrar
        api = new ApiService();

        // 2. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnEditarRapido = findViewById(R.id.btnEditarRapido);
        tvSubtituloAlumno = findViewById(R.id.tvSubtituloAlumno);

        tvResumenSueno = findViewById(R.id.tvResumenSueno);
        tvResumenAlimentacion = findViewById(R.id.tvResumenAlimentacion);
        tvResumenPanal = findViewById(R.id.tvResumenPanal);
        tvResumenObservaciones = findViewById(R.id.tvResumenObservaciones);

        btnConfirmarEnviar = findViewById(R.id.btnConfirmarEnviar);
        btnVolverEditar = findViewById(R.id.btnVolverEditar);
        btnCancelar = findViewById(R.id.btnCancelar);

        // 3. Recibir datos enviados desde PROEducadorFichaAlumnoRegistro
        Intent intentRecibido = getIntent();
        alumnoId = intentRecibido.getIntExtra("ALUMNO_ID", 0);

        String nombreRecibido = intentRecibido.getStringExtra("NOMBRE_ALUMNO");
        String siestaRecibida = intentRecibido.getStringExtra("SIESTA");
        String alimentacion = intentRecibido.getStringExtra("ALIMENTACION");
        String panal = intentRecibido.getStringExtra("PANAL");
        String observaciones = intentRecibido.getStringExtra("OBSERVACIONES");
        String comidaRecibida = intentRecibido.getStringExtra("COMIDA");
        String animoRecibido = intentRecibido.getStringExtra("ANIMO");
        String incidenciaRecibida = intentRecibido.getStringExtra("INCIDENCIA");

        if (nombreRecibido != null) nombreAlumno = nombreRecibido;
        if (siestaRecibida != null) siesta = siestaRecibida;
        if (comidaRecibida != null) comida = comidaRecibida;
        if (animoRecibido != null && !animoRecibido.isEmpty()) animo = animoRecibido;
        if (incidenciaRecibida != null) incidencia = incidenciaRecibida;

        if (!nombreAlumno.isEmpty()) {
            tvSubtituloAlumno.setText("Alumno: " + nombreAlumno);
        }
        if (!siesta.isEmpty()) {
            tvResumenSueno.setText("⏱ " + siesta);
        }
        if (alimentacion != null && !alimentacion.isEmpty()) {
            tvResumenAlimentacion.setText("🍼 " + alimentacion);
        }
        if (panal != null && !panal.isEmpty()) {
            tvResumenPanal.setText(panal);
        }
        if (observaciones != null && !observaciones.isEmpty()) {
            tvResumenObservaciones.setText(observaciones);
        }

        // 4. Volver a editar
        View.OnClickListener volverAEditarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };
        btnEditarRapido.setOnClickListener(volverAEditarListener);
        btnVolverEditar.setOnClickListener(volverAEditarListener);

        // 5. Cancelar -> Abre modal de confirmacion de descarte (PROEducadorEliminarRegistro)
        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROEducadorConfirmarRegistroDiario.this, PROEducadorEliminarRegistro.class);
                intent.putExtra("NOMBRE_ALUMNO", nombreAlumno);
                startActivity(intent);
            }
        });

        // 6. Confirmar y enviar -> POST /api/registro_diarios
        btnConfirmarEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enviarRegistro();
            }
        });
    }

    // Monta el JSON del contrato y lo manda a la API
    private void enviarRegistro() {
        if (alumnoId == 0) {
            Toast.makeText(this, "No se ha recibido el alumno. Vuelve a la ficha.", Toast.LENGTH_LONG).show();
            return;
        }

        // Cuerpo del POST: fecha, alumno, comida, siesta, animo e incidencias
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("fecha", fechaHoy());
        cuerpo.put("alumno", "/api/alumnos/" + alumnoId);
        cuerpo.put("comida", comida);
        cuerpo.put("siesta", siesta);
        cuerpo.put("animo", animo);

        // Las incidencias son una lista de objetos {"incidencia": "texto"}.
        // Si no hay observaciones no mandamos el campo.
        if (!incidencia.isEmpty()) {
            List<Map<String, String>> incidencias = new ArrayList<>();
            Map<String, String> unaIncidencia = new LinkedHashMap<>();
            unaIncidencia.put("incidencia", incidencia);
            incidencias.add(unaIncidencia);
            cuerpo.put("incidencias", incidencias);
        }

        // Deshabilitamos el boton mientras el registro viaja
        btnConfirmarEnviar.setEnabled(false);
        btnConfirmarEnviar.setText("Enviando...");

        api.postAsync("/api/registro_diarios", cuerpo, RespuestaMensaje.class, new ApiService.Callback<RespuestaMensaje>() {

            @Override
            public void onSuccess(RespuestaMensaje datos) {
                // Registro guardado: pasamos a la pantalla de exito
                Intent intent = new Intent(PROEducadorConfirmarRegistroDiario.this, PROEducadorConfirmacionVinculacion.class);
                intent.putExtra("NOMBRE_ALUMNO", nombreAlumno);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Si falla, volvemos a dejar el boton como estaba
                btnConfirmarEnviar.setEnabled(true);
                btnConfirmarEnviar.setText("Confirmar y enviar");

                int mensaje = (error != null && error.isNetworkError())
                        ? R.string.error_conexion
                        : R.string.error_generico;
                Toast.makeText(PROEducadorConfirmarRegistroDiario.this, mensaje, Toast.LENGTH_LONG).show();
            }
        });
    }

    // Fecha de hoy en el formato que pide la API: YYYY-MM-DD
    private String fechaHoy() {
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return formato.format(new Date());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP al salir de la pantalla
        if (api != null) {
            api.shutdown();
        }
    }
}
