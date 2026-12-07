package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.LinkedHashMap;
import java.util.Map;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.RespuestaMensaje;

// Pantalla de seguridad de la cuenta: cambiar la contraseña.
// Los cuatro requisitos se van marcando solos según se escribe, y el botón de
// actualizar solo se activa cuando la nueva contraseña está bien y coincide.
public class PMTCambiarContrasenaActivity extends AppCompatActivity {

    private EditText etCurrent;
    private EditText etNew;
    private EditText etConfirm;
    private TextView btnShow;
    private TextView btnUpdate;

    // Los cuatro cuadraditos de los requisitos
    private TextView[] checks = new TextView[4];

    // Para saber si estamos mostrando la contraseña o no
    private boolean mostrando = false;

    // Cliente HTTP (se apaga en onDestroy)
    private ApiService api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_12_cambiar_contrasena);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        api = new ApiService();

        etCurrent = findViewById(R.id.etCurrent);
        etNew = findViewById(R.id.etNew);
        etConfirm = findViewById(R.id.etConfirm);
        btnShow = findViewById(R.id.btnShow);
        btnUpdate = findViewById(R.id.btnUpdate);

        checks[0] = findViewById(R.id.check1);
        checks[1] = findViewById(R.id.check2);
        checks[2] = findViewById(R.id.check3);
        checks[3] = findViewById(R.id.check4);

        btnShow.setOnClickListener(v -> mostrarOcultar());

        // Cada vez que se escribe en la nueva contraseña o en la confirmación,
        // volvemos a mirar los requisitos
        TextWatcher vigilar = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                comprobarRequisitos();
            }
        };
        etNew.addTextChangedListener(vigilar);
        etConfirm.addTextChangedListener(vigilar);

        // Al entrar, la contraseña está vacía, así que todo apagado
        comprobarRequisitos();

        btnUpdate.setOnClickListener(v -> actualizar());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());

        // Barra superior
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivProfile).setOnClickListener(v -> startActivity(new Intent(this, PMTPerfilActivity.class)));
    }

    // Pone o quita el puntito de la contraseña en los tres campos
    private void mostrarOcultar() {
        mostrando = !mostrando;

        int tipo;
        if (mostrando) {
            tipo = InputType.TYPE_CLASS_TEXT;
            btnShow.setText(R.string.password_hide);
        } else {
            tipo = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
            btnShow.setText(R.string.password_show);
        }

        etCurrent.setInputType(tipo);
        etNew.setInputType(tipo);
        etConfirm.setInputType(tipo);
    }

    // Mira si la contraseña nueva cumple los cuatro requisitos y si las dos coinciden
    private void comprobarRequisitos() {
        String pass = etNew.getText().toString();

        boolean largo = pass.length() >= 8;
        boolean numero = pass.matches(".*[0-9].*");
        boolean mayuscula = pass.matches(".*[A-Z].*");
        boolean simbolo = pass.matches(".*[^A-Za-z0-9].*");

        marcar(0, largo);
        marcar(1, numero);
        marcar(2, mayuscula);
        marcar(3, simbolo);

        boolean todoBien = largo && numero && mayuscula && simbolo;
        boolean coinciden = !pass.isEmpty() && pass.equals(etConfirm.getText().toString());

        // El botón solo se puede pulsar si está todo bien
        boolean sePuede = todoBien && coinciden;
        btnUpdate.setEnabled(sePuede);
        btnUpdate.setAlpha(sePuede ? 1f : 0.5f);
    }

    // Enciende o apaga uno de los cuadraditos de los requisitos
    private void marcar(int posicion, boolean cumple) {
        if (cumple) {
            checks[posicion].setBackgroundResource(R.drawable.bg_check_on);
            checks[posicion].setText("✓");
        } else {
            checks[posicion].setBackgroundResource(R.drawable.bg_check_off);
            checks[posicion].setText("");
        }
    }

    // Manda la contraseña nueva a la API. La actual no se comprueba en el
    // servidor, pero la pedimos igualmente en la pantalla.
    private void actualizar() {
        String actual = etCurrent.getText().toString();
        if (actual.isEmpty()) {
            Toast.makeText(this, R.string.password_need_current, Toast.LENGTH_SHORT).show();
            return;
        }

        int usuarioId = new ConfigApp(this).getUserId();
        if (usuarioId == 0) {
            // Sin sesión no sabemos a quién cambiarle la contraseña
            Toast.makeText(this, R.string.error_generico, Toast.LENGTH_LONG).show();
            return;
        }

        String nueva = etNew.getText().toString();

        // Cuerpo del PATCH: solo el campo que cambia
        Map<String, String> cuerpo = new LinkedHashMap<>();
        cuerpo.put("contrasenya", nueva);

        String ruta = "/api/usuarios/" + usuarioId;

        // Mientras se envía, el botón no se puede volver a pulsar
        btnUpdate.setEnabled(false);
        btnUpdate.setAlpha(0.5f);

        api.patchAsync(ruta, cuerpo, RespuestaMensaje.class, new ApiService.Callback<RespuestaMensaje>() {

            @Override
            public void onSuccess(RespuestaMensaje datos) {
                Toast.makeText(PMTCambiarContrasenaActivity.this, R.string.password_updated, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // El botón vuelve a su estado normal (según los requisitos)
                comprobarRequisitos();

                if (error.isNetworkError()) {
                    Toast.makeText(PMTCambiarContrasenaActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else if (error.getStatusCode() == 400) {
                    Toast.makeText(PMTCambiarContrasenaActivity.this, R.string.password_error_requisitos, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTCambiarContrasenaActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (api != null) {
            api.shutdown();
        }
    }
}
