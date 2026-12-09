package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.RespuestaLogin;

public class AuthLoginActivity extends AppCompatActivity {

    private TextInputLayout tilUser;
    private TextInputLayout tilPassword;
    private TextInputEditText etUser;
    private TextInputEditText etPassword;
    private CheckBox cbRemember;
    private ConfigApp config;

    // Cliente para hablar con la API y botón de entrar (lo necesitamos en todo el activity
    // para poder apagarlo mientras se hace la petición y volver a encenderlo si falla)
    private ApiService api;
    private MaterialButton btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth_01_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        config = new ConfigApp(this);
        api = new ApiService();

        tilUser = findViewById(R.id.tilUser);
        tilPassword = findViewById(R.id.tilPassword);
        etUser = findViewById(R.id.etUser);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgot = findViewById(R.id.tvForgot);

        tvForgot.setOnClickListener(v -> {
            Intent forgot = new Intent(AuthLoginActivity.this, AuthRecuperarActivity.class);
            startActivity(forgot);
        });

        btnLogin.setOnClickListener(v -> acceder());

        // Al rellenar el usuario se quita el error del campo anterior
        etUser.setOnFocusChangeListener((v, tieneFoco) -> {
            if (tieneFoco) {
                tilUser.setError(null);
            }
        });
        etPassword.setOnFocusChangeListener((v, tieneFoco) -> {
            if (tieneFoco) {
                tilPassword.setError(null);
            }
        });
    }

    // Mira que los dos campos estén rellenos y, si todo está bien, pide al servidor
    // que compruebe el email y la contraseña. Solo si el servidor dice que sí, entra.
    private void acceder() {
        String usuario = textoSeguro(etUser);
        String contrasena = textoSeguro(etPassword);

        boolean valido = true;

        if (usuario.isEmpty()) {
            tilUser.setError(getString(R.string.login_error_user));
            valido = false;
        }
        if (contrasena.isEmpty()) {
            tilPassword.setError(getString(R.string.login_error_pwd));
            valido = false;
        }
        if (!valido) {
            return;
        }

        // Apagamos el botón para que no se pueda pulsar dos veces mientras se espera
        btnLogin.setEnabled(false);

        // Preparamos el cuerpo JSON que espera el servidor: {"email": "...", "password": "..."}
        Map<String, String> cuerpo = new HashMap<>();
        cuerpo.put("email", usuario);
        cuerpo.put("password", contrasena);

        // Llamamos a la API. El resultado llega en el hilo principal, así que aquí
        // sí podemos tocar la pantalla sin miedo.
        api.postAsync("/api/login", cuerpo, RespuestaLogin.class, new ApiService.Callback<RespuestaLogin>() {

            @Override
            public void onSuccess(RespuestaLogin datos) {
                // El servidor nos ha dado el visto bueno: guardamos sus datos en la sesión local
                config.setUserId(datos.id);
                config.setUser(datos.correoElectronico);
                config.setUserName(datos.nombre);
                config.setUserSurname(datos.apellidos);

                // El rol viene en una lista; usamos el primero y, si no viene ninguno,
                // dejamos ROLE_TUTOR_LEGAL como valor por defecto.
                String rol = "ROLE_TUTOR_LEGAL";
                if (datos.roles != null && datos.roles.length > 0) {
                    rol = datos.roles[0];
                }
                config.setRole(rol);

                // Volvemos a encender el botón por si el usuario vuelve a esta pantalla
                btnLogin.setEnabled(true);

                // Elegimos la pantalla de inicio según el rol.
                // Si es profesor o administración, entra por las pantallas PRO.
                // Si es una familia, entra por las pantallas PMT.
                Intent home;
                if (rol.contains("PROFESOR") || rol.contains("ADMIN")) {
                    home = new Intent(AuthLoginActivity.this, PROEducadorDashboardEducador.class);
                } else {
                    home = new Intent(AuthLoginActivity.this, PMTInicioActivity.class);
                }

                // Entramos y cerramos el login para que no vuelva con "atrás"
                startActivity(home);
                finish();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Algo ha ido mal: dejamos que el usuario vuelva a intentarlo
                btnLogin.setEnabled(true);

                if (error.getStatusCode() == 401) {
                    // 401 significa que el email o la contraseña no son correctos
                    tilPassword.setError(getString(R.string.login_error_credenciales));
                } else if (error.isNetworkError()) {
                    // Sin conexión o el servidor no responde
                    Toast.makeText(AuthLoginActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    // Cualquier otro fallo del servidor
                    Toast.makeText(AuthLoginActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP cuando la pantalla se destruye
        if (api != null) {
            api.shutdown();
        }
    }

    // Coge el texto del campo sin espacios y sin petar si está vacío
    private String textoSeguro(TextInputEditText campo) {
        if (campo.getText() == null) {
            return "";
        }
        return campo.getText().toString().trim();
    }
}
