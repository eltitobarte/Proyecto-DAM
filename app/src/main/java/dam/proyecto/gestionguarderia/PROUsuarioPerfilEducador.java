package dam.proyecto.gestionguarderia;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

// Perfil del educador. Pide sus datos a la API y permite cambiar la contrasena
// o cerrar la sesion.
public class PROUsuarioPerfilEducador extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView tvAvatarUsuario, tvNombreUsuarioCabecera, tvRolUsuarioCabecera;
    private TextView tvNombrePerfil, tvRolPerfil, tvCentroPerfil, tvCorreoPerfil;
    private Button btnCambiarContrasena;
    private TextView btnCerrarSesion;

    // Cliente para hablar con la API
    private ApiService api;

    // Datos del usuario logueado
    private int miId;
    private String nombreActual = "";
    private String correoActual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_19_usuario_perfil_educador);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        tvAvatarUsuario = findViewById(R.id.tvAvatarUsuario);
        tvNombreUsuarioCabecera = findViewById(R.id.tvNombreUsuarioCabecera);
        tvRolUsuarioCabecera = findViewById(R.id.tvRolUsuarioCabecera);

        tvNombrePerfil = findViewById(R.id.tvNombrePerfil);
        tvRolPerfil = findViewById(R.id.tvRolPerfil);
        tvCentroPerfil = findViewById(R.id.tvCentroPerfil);
        tvCorreoPerfil = findViewById(R.id.tvCorreoPerfil);

        btnCambiarContrasena = findViewById(R.id.btnCambiarContrasena);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        // 2. Cliente de la API y usuario logueado
        api = new ApiService();
        ConfigApp config = new ConfigApp(this);
        api.setToken(config.getToken());
        miId = config.getUserId();

        // 3. Barra superior: volver al Dashboard desde el menu
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROUsuarioPerfilEducador.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROUsuarioPerfilEducador.this, "Ya estás en tu perfil", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Boton Cambiar contrasena -> Navega a PROUsuarioCambiarContrasenaEducador
        btnCambiarContrasena.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROUsuarioPerfilEducador.this, PROUsuarioCambiarContrasenaEducador.class);
                intent.putExtra("NOMBRE_USUARIO", nombreActual);
                intent.putExtra("CORREO_USUARIO", correoActual);
                startActivity(intent);
            }
        });

        // 5. Boton Cerrar sesion
        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(PROUsuarioPerfilEducador.this)
                        .setTitle("Cerrar sesión")
                        .setMessage("¿Seguro que quieres cerrar tu sesión actual?")
                        .setPositiveButton("Sí, salir", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                cerrarSesion();
                            }
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });

        // 6. Pedimos los datos reales del usuario
        cargarPerfil();
    }

    /**
     * Pide a la API los datos del usuario logueado y los pinta en pantalla.
     */
    private void cargarPerfil() {
        if (miId == 0) {
            Toast.makeText(this, "No hay ninguna sesión iniciada", Toast.LENGTH_LONG).show();
            return;
        }

        String ruta = "/api/usuarios/" + miId;

        api.getAsync(ruta, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {
            @Override
            public void onSuccess(UsuarioApi usuario) {
                pintarPerfil(usuario);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                if (error.isNetworkError()) {
                    Toast.makeText(PROUsuarioPerfilEducador.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PROUsuarioPerfilEducador.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Rellena los textos del perfil con lo que ha devuelto el servidor.
     */
    private void pintarPerfil(UsuarioApi usuario) {
        if (usuario == null) {
            return;
        }

        String nombreCompleto = nombreCompleto(usuario.nombre, usuario.apellidos);
        String rol = rolLegible(usuario);

        String centro = "—";
        if (usuario.aula != null && usuario.aula.aulaNombre != null
                && !usuario.aula.aulaNombre.trim().isEmpty()) {
            centro = usuario.aula.aulaNombre;
        }

        String correo = (usuario.correoElectronico == null) ? "" : usuario.correoElectronico;

        // Guardamos los datos para pasarlos a la pantalla de cambio de contrasena
        nombreActual = nombreCompleto;
        correoActual = correo;

        // Cabecera
        tvNombreUsuarioCabecera.setText(nombreCompleto);
        tvRolUsuarioCabecera.setText(rol);

        // Avatar con la inicial del nombre
        if (!nombreCompleto.isEmpty()) {
            tvAvatarUsuario.setText(nombreCompleto.substring(0, 1).toUpperCase());
        }

        // Datos del perfil
        tvNombrePerfil.setText(nombreCompleto);
        tvRolPerfil.setText(rol);
        tvCentroPerfil.setText(centro);
        tvCorreoPerfil.setText(correo);
    }

    /**
     * Junta nombre y apellidos sin dejar espacios de mas.
     */
    private String nombreCompleto(String nombre, String apellidos) {
        String texto = (nombre == null ? "" : nombre) + " " + (apellidos == null ? "" : apellidos);
        return texto.trim();
    }

    /**
     * Convierte el primer rol de la API en un texto legible.
     */
    private String rolLegible(UsuarioApi usuario) {
        if (usuario.roles == null || usuario.roles.isEmpty()) {
            return "—";
        }

        String rol = usuario.roles.get(0);
        if (rol == null) {
            return "—";
        }
        if (rol.contains("PROFESOR")) {
            return "Educador";
        }
        if (rol.contains("TUTOR_LEGAL")) {
            return "Familia";
        }
        if (rol.contains("ADMIN")) {
            return "Dirección";
        }
        return rol.replace("ROLE_", "");
    }

    /**
     * Limpia la sesion guardada y vuelve a la pantalla de login.
     */
    private void cerrarSesion() {
        ConfigApp config = new ConfigApp(this);
        // El cierre lo hace ConfigApp de una sola vez, así no se olvida ningún campo
        config.cerrarSesion();

        Toast.makeText(PROUsuarioPerfilEducador.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();

        // CLEAR_TASK (y no CLEAR_TOP) para vaciar la pila entera: si no, "atrás"
        // desde el login volvía al dashboard con la sesión ya borrada.
        Intent intent = new Intent(PROUsuarioPerfilEducador.this, AuthLoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
