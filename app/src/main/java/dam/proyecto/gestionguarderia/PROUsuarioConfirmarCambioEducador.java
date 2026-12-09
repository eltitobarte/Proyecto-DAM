package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

// Pantalla de confirmacion del cambio de contrasena.
// Es la unica del flujo que llama a la API (PATCH /api/usuarios/{id}).
public class PROUsuarioConfirmarCambioEducador extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView tvResumenUsuario, tvResumenCorreo, tvEstadoSeguridad;
    private Button btnConfirmarActualizar, btnVolverEditarClave;
    private TextView btnCancelarConfirmarClave;

    // Cliente para hablar con la API
    private ApiService api;

    // Id del usuario logueado
    private int miId;

    // Contrasena nueva que llega desde la pantalla anterior
    private String contrasenaNueva;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_21_usuario_confirmar_cambio_educador);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        tvResumenUsuario = findViewById(R.id.tvResumenUsuario);
        tvResumenCorreo = findViewById(R.id.tvResumenCorreo);
        tvEstadoSeguridad = findViewById(R.id.tvEstadoSeguridad);

        btnConfirmarActualizar = findViewById(R.id.btnConfirmarActualizar);
        btnVolverEditarClave = findViewById(R.id.btnVolverEditarClave);
        btnCancelarConfirmarClave = findViewById(R.id.btnCancelarConfirmarClave);

        // 2. Cliente de la API y usuario logueado
        api = new ApiService();
        ConfigApp config = new ConfigApp(this);
        api.setToken(config.getToken());
        miId = config.getUserId();

        // 3. Recibir datos del usuario desde la pantalla anterior
        Intent intentRecibido = getIntent();
        String nombre = intentRecibido.getStringExtra("NOMBRE_USUARIO");
        String correo = intentRecibido.getStringExtra("CORREO_USUARIO");
        contrasenaNueva = intentRecibido.getStringExtra("CONTRASENA_NUEVA");

        if (nombre != null && !nombre.isEmpty()) {
            tvResumenUsuario.setText(nombre);
        }
        if (correo != null && !correo.isEmpty()) {
            tvResumenCorreo.setText(correo);
        }

        // 4. Barra superior: Menu y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROUsuarioConfirmarCambioEducador.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROUsuarioConfirmarCambioEducador.this, PROUsuarioPerfilEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        // 5. Boton Confirmar y actualizar -> Guarda la contrasena en la API
        btnConfirmarActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarContrasena();
            }
        });

        // 6. Boton Volver a editar -> Regresa al formulario de contrasena
        btnVolverEditarClave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 7. Boton Cancelar -> Vuelve directo al Perfil descartando el cambio
        btnCancelarConfirmarClave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROUsuarioConfirmarCambioEducador.this, "Cambio de contraseña cancelado", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(PROUsuarioConfirmarCambioEducador.this, PROUsuarioPerfilEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    /**
     * Envia la contrasena nueva a la API con un PATCH.
     */
    private void guardarContrasena() {
        if (miId == 0) {
            Toast.makeText(this, "No hay ninguna sesión iniciada", Toast.LENGTH_LONG).show();
            return;
        }

        if (contrasenaNueva == null || contrasenaNueva.trim().isEmpty()) {
            Toast.makeText(this, "Falta la contraseña nueva. Vuelve a escribirla", Toast.LENGTH_LONG).show();
            return;
        }

        // Evitamos que se pueda pulsar dos veces mientras se guarda
        btnConfirmarActualizar.setEnabled(false);

        Map<String, String> cuerpo = new HashMap<>();
        cuerpo.put("contrasenya", contrasenaNueva);

        String ruta = "/api/usuarios/" + miId;

        api.patchAsync(ruta, cuerpo, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {
            @Override
            public void onSuccess(UsuarioApi usuario) {
                Toast.makeText(PROUsuarioConfirmarCambioEducador.this,
                        "Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(PROUsuarioConfirmarCambioEducador.this, PROUsuarioConfirmacionRegistro.class);
                startActivity(intent);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Si falla, volvemos a dejar el boton disponible
                btnConfirmarActualizar.setEnabled(true);

                if (error.isNetworkError()) {
                    Toast.makeText(PROUsuarioConfirmarCambioEducador.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PROUsuarioConfirmarCambioEducador.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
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
