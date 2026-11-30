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

        // 2. cuando recibimos el día seleccionado desde PROCalendarioVistaCalendario, actualizamos la fecha
        String dia = getIntent().getStringExtra("DIA_EVENTO");
        if (dia != null && !dia.isEmpty()) {
            diaRecibido = dia;
            etFechaEvento.setText(dia + "/09/2026");
        }

        // 3. Barra superior: Menú (Dashboard) y Perfil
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

        // 4. Botón Guardar evento -> Navega a PROCalendarioConfirmarActividad
        btnGuardarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String titulo = etTituloEvento.getText().toString().trim();
                String fecha = etFechaEvento.getText().toString().trim();
                String horario = etHorarioEvento.getText().toString().trim();
                String descripcion = etDescripcionEvento.getText().toString().trim();

                if (titulo.isEmpty()) {
                    Toast.makeText(PROCalendarioCrearActividad.this, "Introduce un título para el evento", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent intent = new Intent(PROCalendarioCrearActividad.this, PROCalendarioConfirmarActividad.class);
                intent.putExtra("TITULO_EVENTO", titulo);
                intent.putExtra("FECHA_EVENTO", fecha);
                intent.putExtra("HORARIO_EVENTO", horario);
                intent.putExtra("DESCRIPCION_EVENTO", descripcion);
                intent.putExtra("DIA_EVENTO", diaRecibido);
                startActivity(intent);
                Toast.makeText(PROCalendarioCrearActividad.this, "Guardando evento: " + titulo, Toast.LENGTH_SHORT).show();
            }
        });

        // 5. Botón Eliminar evento -> Abre el modal de confirmación PROCalendarioEliminarActividad
        btnEliminarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String titulo = etTituloEvento.getText().toString().trim();

                Intent intent = new Intent(PROCalendarioCrearActividad.this, PROCalendarioEliminarActividad.class);
                intent.putExtra("NOMBRE_ACTIVIDAD", titulo.isEmpty() ? "este evento" : titulo);
                intent.putExtra("DIA_EVENTO", diaRecibido);
                startActivity(intent);
                Toast.makeText(PROCalendarioCrearActividad.this, "Abriendo confirmación de borrado...", Toast.LENGTH_SHORT).show();
            }
        });
    }
}