package dam.proyecto.gestionguarderia;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROCalendarioConfirmarActividad extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView btnEditarRapidoEvento;
    private TextView tvResumenTituloEvento, tvResumenFechaEvento, tvResumenHorarioEvento, tvResumenDescripcionEvento;
    private Button btnConfirmarGuardarEvento, btnVolverEditarEvento;
    private TextView btnCancelarConfirmarEvento;

    private String tituloEvento = "Excursión al Planetario de Madrid";
    private String diaEvento = "24";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_13_calendario_confirmar_actividad);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnEditarRapidoEvento = findViewById(R.id.btnEditarRapidoEvento);

        tvResumenTituloEvento = findViewById(R.id.tvResumenTituloEvento);
        tvResumenFechaEvento = findViewById(R.id.tvResumenFechaEvento);
        tvResumenHorarioEvento = findViewById(R.id.tvResumenHorarioEvento);
        tvResumenDescripcionEvento = findViewById(R.id.tvResumenDescripcionEvento);

        btnConfirmarGuardarEvento = findViewById(R.id.btnConfirmarGuardarEvento);
        btnVolverEditarEvento = findViewById(R.id.btnVolverEditarEvento);
        btnCancelarConfirmarEvento = findViewById(R.id.btnCancelarConfirmarEvento);

        // 2. Recibir datos enviados desde PROCalendarioCrearActividad
        Intent intentRecibido = getIntent();
        String titulo = intentRecibido.getStringExtra("TITULO_EVENTO");
        String fecha = intentRecibido.getStringExtra("FECHA_EVENTO");
        String horario = intentRecibido.getStringExtra("HORARIO_EVENTO");
        String descripcion = intentRecibido.getStringExtra("DESCRIPCION_EVENTO");
        String dia = intentRecibido.getStringExtra("DIA_EVENTO");

        if (titulo != null && !titulo.isEmpty()) {
            tituloEvento = titulo;
            tvResumenTituloEvento.setText(titulo);
        }
        if (fecha != null && !fecha.isEmpty()) {
            tvResumenFechaEvento.setText(fecha);
        }
        if (horario != null && !horario.isEmpty()) {
            tvResumenHorarioEvento.setText(horario);
        }
        if (descripcion != null && !descripcion.isEmpty()) {
            tvResumenDescripcionEvento.setText(descripcion);
        }
        if (dia != null && !dia.isEmpty()) {
            diaEvento = dia;
        }

        // 3. Barra superior: Menú (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioConfirmarActividad.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioConfirmarActividad.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 4. Botón Volver a editar y lápiz rápido
        View.OnClickListener volverAEditarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };
        btnEditarRapidoEvento.setOnClickListener(volverAEditarListener);
        btnVolverEditarEvento.setOnClickListener(volverAEditarListener);

        // 5. Botón Confirmar y guardar -> Guarda y vuelve al calendario mostrando el nuevo evento
        btnConfirmarGuardarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROCalendarioConfirmarActividad.this,
                        "Evento guardado en el calendario", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(PROCalendarioConfirmarActividad.this, PROCalendarioVistaCalendario.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("NUEVO_EVENTO_TITULO", tituloEvento);
                intent.putExtra("DIA_EVENTO", diaEvento);
                startActivity(intent);
                finish();
            }
        });

        // 6. Botón Cancelar
        btnCancelarConfirmarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(PROCalendarioConfirmarActividad.this, PROCalendarioEliminarActividad.class);
                intent.putExtra("NOMBRE_ACTIVIDAD", tituloEvento);
                intent.putExtra("DIA_EVENTO", diaEvento);
                startActivity(intent);
                Toast.makeText(PROCalendarioConfirmarActividad.this, "Cancelando evento...", Toast.LENGTH_SHORT).show();
            }
        });
    }
}