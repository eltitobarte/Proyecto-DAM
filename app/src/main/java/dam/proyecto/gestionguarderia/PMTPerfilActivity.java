package dam.proyecto.gestionguarderia;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

// Perfil del usuario de familia.
// Aquí están los menores, la salud, la seguridad y el cierre de sesión.
public class PMTPerfilActivity extends AppCompatActivity {

    // Cliente para hablar con la API (lo apagamos en onDestroy)
    private ApiService api;

    // Acceso a la sesión guardada en el móvil (id, nombre, correo...)
    private ConfigApp config;

    // Textos de la tarjeta de cuenta que rellenamos con los datos del servidor
    private TextView tvAccountName;
    private TextView tvAccountEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_11_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Preparamos la sesión local y el cliente HTTP
        config = new ConfigApp(this);
        api = new ApiService();

        // Los dos textos del diseño donde enseñamos el nombre y el correo
        tvAccountName = findViewById(R.id.tvAccountName);
        tvAccountEmail = findViewById(R.id.tvAccountEmail);

        // El icono de menú vuelve atrás; el del muñeco no hace nada porque ya estamos en el perfil
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        // Menores: lleva al listado de niños
        findViewById(R.id.cardMinors).setOnClickListener(v -> startActivity(new Intent(this, PMTMenoresActivity.class)));
        findViewById(R.id.rowChild1).setOnClickListener(v -> startActivity(new Intent(this, PMTMenoresActivity.class)));
        findViewById(R.id.rowChild2).setOnClickListener(v -> startActivity(new Intent(this, PMTMenoresActivity.class)));

        // Salud y contraseña ya tienen su pantalla
        findViewById(R.id.cardHealth).setOnClickListener(v -> startActivity(new Intent(this, PMTSaludActivity.class)));
        findViewById(R.id.cardSecurity).setOnClickListener(v -> startActivity(new Intent(this, PMTCambiarContrasenaActivity.class)));
        findViewById(R.id.btnChangePassword).setOnClickListener(v -> startActivity(new Intent(this, PMTCambiarContrasenaActivity.class)));

        // Cierre de sesión: primero preguntamos con el diálogo del diseño
        findViewById(R.id.btnLogout).setOnClickListener(v -> preguntarCerrarSesion());

        // Por último pedimos los datos del usuario a la API para rellenar la tarjeta
        cargarPerfil();
    }

    // Pide a la API los datos del usuario que ha iniciado sesión.
    // Usamos el id que guardamos en la sesión local al hacer login.
    private void cargarPerfil() {
        int id = config.getUserId();

        if (id == 0) {
            // Sin id no hay sesión: no llamamos al servidor y dejamos un texto neutro
            tvAccountName.setText(R.string.profile_account_empty);
            tvAccountEmail.setText("");
            return;
        }

        // Ruta del contrato: los datos de un usuario concreto
        String ruta = "/api/usuarios/" + id;

        // La petición va en segundo plano y el resultado llega al hilo principal,
        // así que dentro del callback ya podemos tocar los TextView sin problema.
        api.getAsync(ruta, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {

            @Override
            public void onSuccess(UsuarioApi usuario) {
                // Puede llegar null si el cuerpo venía vacío; lo tratamos como error
                if (usuario == null) {
                    mostrarDatosGuardados();
                    return;
                }

                // Juntamos nombre y apellidos para que se lea como una sola línea
                String nombreCompleto = (usuario.nombre == null ? "" : usuario.nombre)
                        + " " + (usuario.apellidos == null ? "" : usuario.apellidos);
                tvAccountName.setText(nombreCompleto.trim());

                // El correo puede venir null; en ese caso dejamos el texto vacío
                tvAccountEmail.setText(usuario.correoElectronico == null ? "" : usuario.correoElectronico);

                // Guardamos los datos en la sesión local para no tener que
                // volver a pedirlos cada vez que se abra el perfil
                // Si algún campo viene null guardamos cadena vacía, para que
                // la sesión local no se quede con valores raros
                config.setUserName(usuario.nombre == null ? "" : usuario.nombre);
                config.setUserSurname(usuario.apellidos == null ? "" : usuario.apellidos);
                config.setUserEmail(usuario.correoElectronico == null ? "" : usuario.correoElectronico);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Si no hubo conexión es un fallo de red; el resto son fallos del servidor
                if (error.isNetworkError()) {
                    Toast.makeText(PMTPerfilActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTPerfilActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }

                // Aunque falle la red, si ya teníamos datos guardados los enseñamos
                mostrarDatosGuardados();
            }
        });
    }

    // Si la API no responde, tiramos de lo que guardamos en el último login.
    // Así la pantalla no se queda en blanco.
    private void mostrarDatosGuardados() {
        String nombre = config.getUserName();
        String apellidos = config.getUserSurname();
        String correo = config.getUserEmail();

        if (nombre == null || nombre.trim().isEmpty()) {
            // No hay nada guardado: dejamos el texto de "sin datos"
            tvAccountName.setText(R.string.profile_account_empty);
        } else {
            tvAccountName.setText((nombre + " " + apellidos).trim());
        }

        tvAccountEmail.setText(correo == null ? "" : correo);
    }

    // Saca el diálogo de "¿seguro que quieres cerrar sesión?".
    // El diseño ya estaba hecho (dialog_pmt_cerrar_sesion), así que lo usamos tal cual.
    private void preguntarCerrarSesion() {
        Dialog dialogo = new Dialog(this);
        dialogo.setContentView(R.layout.dialog_pmt_cerrar_sesion);

        // Ojo: sin esto el diálogo sale muy estrecho y se cortan los botones.
        // Le decimos que ocupe el ancho de la pantalla y le quitamos el fondo,
        // que ya lo pone la tarjeta del layout.
        if (dialogo.getWindow() != null) {
            dialogo.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialogo.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Cancelar: solo cierra el diálogo y nos quedamos donde estamos
        dialogo.findViewById(R.id.btnCancel).setOnClickListener(v -> dialogo.dismiss());

        // Cerrar sesión: borramos lo que teníamos guardado y volvemos al login
        dialogo.findViewById(R.id.btnConfirm).setOnClickListener(v -> {
            dialogo.dismiss();
            cerrarSesion();
        });

        dialogo.show();
    }

    // Borra la sesión y vuelve al login, para que "atrás" no nos devuelva aquí
    private void cerrarSesion() {
        ConfigApp config = new ConfigApp(this);
        config.setToken("");
        config.setRole("GUEST");
        config.setUserId(0);
        config.setUserName("");
        config.setUserSurname("");
        config.setUserEmail("");

        Intent login = new Intent(this, AuthLoginActivity.class);
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(login);
        finish();
    }

    // Al cerrar la pantalla apagamos el hilo que usa el cliente HTTP
    @Override
    protected void onDestroy() {
        super.onDestroy();
        api.shutdown();
    }
}
