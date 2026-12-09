package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

/**
 * Formulario para crear un evento del calendario.
 *
 * Esta pantalla no llama a la API: solo recoge y valida los datos y se los
 * pasa a PROCalendarioConfirmarActividad, que es quien hace el POST.
 */
public class PROCalendarioCrearActividad extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private EditText etTituloEvento, etFechaEvento, etHorarioEvento, etDescripcionEvento;
    private Button btnGuardarEvento;
    private TextView btnEliminarEvento;

    private String diaRecibido = "24";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_12_calendario_crear_actividad);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        etTituloEvento = findViewById(R.id.etTituloEvento);
        etFechaEvento = findViewById(R.id.etFechaEvento);
        etHorarioEvento = findViewById(R.id.etHorarioEvento);
        etDescripcionEvento = findViewById(R.id.etDescripcionEvento);

        btnGuardarEvento = findViewById(R.id.btnGuardarEvento);
        btnEliminarEvento = findViewById(R.id.btnEliminarEvento);

        // El boton de eliminar no tiene sentido en un formulario de alta
        btnEliminarEvento.setVisibility(View.GONE);

        // 2. Si nos llega el dia seleccionado, rellenamos la fecha con el mes actual
        Calendar hoy = Calendar.getInstance();
        String dia = getIntent().getStringExtra("DIA_EVENTO");
        if (dia != null && !dia.isEmpty()) {
            diaRecibido = dia;
        } else {
            // Sin dia en el intent, proponemos el dia de hoy
            diaRecibido = String.valueOf(hoy.get(Calendar.DAY_OF_MONTH));
        }

        int diaNumero;
        try {
            diaNumero = Integer.parseInt(diaRecibido.trim());
        } catch (NumberFormatException ex) {
            // Si el dia no es un numero, dejamos el 1 para no romper el formulario
            diaNumero = 1;
        }

        etFechaEvento.setText(String.format(Locale.US, "%02d/%02d/%04d",
                diaNumero,
                hoy.get(Calendar.MONTH) + 1,
                hoy.get(Calendar.YEAR)));

        // 3. Barra superior: Menu (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioCrearActividad.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioCrearActividad.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 4. Guardar -> validamos y pasamos los datos a la pantalla de confirmacion
        btnGuardarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String titulo = etTituloEvento.getText().toString().trim();
                String fecha = etFechaEvento.getText().toString().trim();
                String horario = etHorarioEvento.getText().toString().trim();
                String descripcion = etDescripcionEvento.getText().toString().trim();

                if (titulo.isEmpty()) {
                    Toast.makeText(PROCalendarioCrearActividad.this,
                            "Introduce un título para el evento", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (fecha.isEmpty()) {
                    Toast.makeText(PROCalendarioCrearActividad.this,
                            "Introduce una fecha (DD/MM/AAAA)", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent intent = new Intent(PROCalendarioCrearActividad.this, PROCalendarioConfirmarActividad.class);
                intent.putExtra("TITULO_EVENTO", titulo);
                intent.putExtra("FECHA_EVENTO", fecha);
                intent.putExtra("HORARIO_EVENTO", horario);
                intent.putExtra("DESCRIPCION_EVENTO", descripcion);
                intent.putExtra("DIA_EVENTO", diaRecibido);
                startActivity(intent);
            }
        });
    }
}
