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
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

/**
 * Pantalla para revisar y publicar un aviso.
 *
 * <p>Recibe los datos del formulario y, al confirmar, crea el evento en la API.
 * Como la API no tiene campo "nivel", el nivel se guarda como prefijo dentro de
 * la descripcion: "[Nivel rojo] texto del aviso".</p>
 */
public class PROAvisoConfirmarAviso extends AppCompatActivity {

    // Cliente HTTP y sesion (para saber el aula del profesor)
    private ApiService api;
    private ConfigApp config;

    private ImageView btnMenu, btnPerfil;
    private TextView btnEditarRapidoAviso;
    private TextView tvResumenTituloAviso, tvResumenNivelAviso, tvResumenDescripcionAviso;
    private Button btnConfirmarPublicar, btnVolverEditarAviso;
    private TextView btnCancelarConfirmarAviso;

    // Datos que llegan desde el formulario
    private String tituloAviso = "";
    private String descripcionAviso = "";
    private String nivelTexto = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_08_aviso_confirmar_aviso);

        // Preparamos el cliente de la API y la sesion
        api = new ApiService();
        config = new ConfigApp(this);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnEditarRapidoAviso = findViewById(R.id.btnEditarRapidoAviso);

        tvResumenTituloAviso = findViewById(R.id.tvResumenTituloAviso);
        tvResumenNivelAviso = findViewById(R.id.tvResumenNivelAviso);
        tvResumenDescripcionAviso = findViewById(R.id.tvResumenDescripcionAviso);

        btnConfirmarPublicar = findViewById(R.id.btnConfirmarPublicar);
        btnVolverEditarAviso = findViewById(R.id.btnVolverEditarAviso);
        btnCancelarConfirmarAviso = findViewById(R.id.btnCancelarConfirmarAviso);

        // 2. Recibir los datos enviados desde el formulario
        Intent intentRecibido = getIntent();
        String titulo = intentRecibido.getStringExtra("TITULO_AVISO");
        String nivel = intentRecibido.getStringExtra("NIVEL_AVISO");
        String nivelClave = intentRecibido.getStringExtra("NIVEL_TEXTO");
        String descripcion = intentRecibido.getStringExtra("DESCRIPCION_AVISO");

        if (titulo != null) {
            tituloAviso = titulo;
        }
        if (descripcion != null) {
            descripcionAviso = descripcion;
        }
        if (nivelClave != null) {
            nivelTexto = nivelClave;
        }

        // Pintamos el resumen con lo que nos han mandado
        tvResumenTituloAviso.setText(tituloAviso);
        tvResumenDescripcionAviso.setText(descripcionAviso);
        if (nivel != null && !nivel.isEmpty()) {
            tvResumenNivelAviso.setText(nivel);
        }

        // 3. Barra superior: Menu (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoConfirmarAviso.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoConfirmarAviso.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 4. Volver a editar y lapiz rapido -> regresan al formulario
        View.OnClickListener volverAEditarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };
        btnEditarRapidoAviso.setOnClickListener(volverAEditarListener);
        btnVolverEditarAviso.setOnClickListener(volverAEditarListener);

        // 5. Confirmar y publicar -> manda el aviso a la API
        btnConfirmarPublicar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                publicarAviso();
            }
        });

        // 6. Cancelar -> descarta el aviso y vuelve al listado
        btnCancelarConfirmarAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROAvisoConfirmarAviso.this,
                        "Publicación cancelada", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(PROAvisoConfirmarAviso.this, PROAvisoListaAviso.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    // ------------------------------------------------------------------
    // Publicacion
    // ------------------------------------------------------------------

    /**
     * Paso 1: pide el usuario para saber su aula. Paso 2: crea el evento.
     */
    private void publicarAviso() {
        if (tituloAviso.trim().isEmpty()) {
            Toast.makeText(this, "El aviso no tiene título", Toast.LENGTH_SHORT).show();
            return;
        }

        int usuarioId = config.getUserId();
        if (usuarioId == 0) {
            Toast.makeText(this, "No hay sesión iniciada", Toast.LENGTH_LONG).show();
            return;
        }

        // Mientras viaja la peticion no dejamos pulsar dos veces
        btnConfirmarPublicar.setEnabled(false);
        btnConfirmarPublicar.setText("Publicando...");

        api.getAsync("/api/usuarios/" + usuarioId, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {

            @Override
            public void onSuccess(UsuarioApi usuario) {
                if (usuario == null || usuario.aula == null || usuario.aula.id == 0) {
                    Toast.makeText(PROAvisoConfirmarAviso.this,
                            "Tu usuario no tiene un aula asignada", Toast.LENGTH_LONG).show();
                    rehabilitarBoton();
                    return;
                }

                crearEvento(usuario.aula.id, usuario.id);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
                rehabilitarBoton();
            }
        });
    }

    // Paso 2: POST /api/eventos con el aviso
    private void crearEvento(int aulaId, int creadorId) {
        // Fecha de hoy: el aviso dura todo el dia
        String fecha = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        // La descripcion lleva el nivel delante porque la API no tiene ese campo
        String descripcionFinal = descripcionAviso;
        if (!nivelTexto.isEmpty() && !descripcionFinal.isEmpty()) {
            descripcionFinal = "[Nivel " + nivelTexto + "] " + descripcionFinal;
        }

        // Cuerpo del evento. "aula" y "creador" van como enteros, no como enlaces
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("titulo", tituloAviso);
        cuerpo.put("descripcion", descripcionFinal);
        cuerpo.put("tipo", "aviso");
        cuerpo.put("todoElDia", true);
        cuerpo.put("inicio", fecha + "T00:00:00");
        cuerpo.put("fin", fecha + "T23:59:59");
        cuerpo.put("aula", aulaId);
        cuerpo.put("creador", creadorId);

        // No necesitamos la respuesta, solo saber que se ha creado
        api.postAsync("/api/eventos", cuerpo, Void.class, new ApiService.Callback<Void>() {

            @Override
            public void onSuccess(Void datos) {
                // Publicado: pasamos a la pantalla de confirmacion
                Intent intent = new Intent(PROAvisoConfirmarAviso.this, PROAvisoConfirmacionRegistro.class);
                intent.putExtra("NUEVO_AVISO_TITULO", tituloAviso);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
                rehabilitarBoton();
            }
        });
    }

    private void rehabilitarBoton() {
        btnConfirmarPublicar.setEnabled(true);
        btnConfirmarPublicar.setText("Confirmar y publicar");
    }

    private void mostrarError(ApiService.ApiException error) {
        int mensaje = error.isNetworkError() ? R.string.error_conexion : R.string.error_generico;
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP
        if (api != null) {
            api.shutdown();
        }
    }
}
