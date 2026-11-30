package dam.proyecto.gestionguarderia;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROCalendarioVistaCalendario extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView tvDia15, tvDia21, tvDia24;
    private TextView tvTituloEventosDia, tvNombreEvento1, tvNombreEvento2;
    private Button btnAnadirEvento;

    private String diaSeleccionado = "15";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_11_calendario_vista_calendario);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        tvDia15 = findViewById(R.id.tvDia15);
        tvDia21 = findViewById(R.id.tvDia21);
        tvDia24 = findViewById(R.id.tvDia24);

        tvTituloEventosDia = findViewById(R.id.tvTituloEventosDia);
        tvNombreEvento1 = findViewById(R.id.tvNombreEvento1);
        tvNombreEvento2 = findViewById(R.id.tvNombreEvento2);

        btnAnadirEvento = findViewById(R.id.btnAnadirEvento);

        // Si volvemos de crear un evento nuevo, lo reflejamos en pantalla
        Intent intentRecibido = getIntent();
        if (intentRecibido.hasExtra("NUEVO_EVENTO_TITULO")) {
            String nuevoTitulo = intentRecibido.getStringExtra("NUEVO_EVENTO_TITULO");
            String diaEvento = intentRecibido.getStringExtra("DIA_EVENTO");
            if (diaEvento != null && !diaEvento.isEmpty()) {
                diaSeleccionado = diaEvento;
                tvTituloEventosDia.setText("Eventos del día · " + diaSeleccionado);
            }
            if (nuevoTitulo != null && !nuevoTitulo.isEmpty()) {
                tvNombreEvento2.setText(nuevoTitulo);
            }
        }

        // 2. Barra superior: Menú (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioVistaCalendario.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioVistaCalendario.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 3. Selección de días resaltados del calendario
        tvDia15.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diaSeleccionado = "15";
                tvTituloEventosDia.setText("Eventos del día · 15");
                tvNombreEvento1.setText("Entrega de material escolar");
                tvNombreEvento2.setText("Excursión al Planetario de Madrid");
            }
        });

        tvDia21.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diaSeleccionado = "21";
                tvTituloEventosDia.setText("Eventos del día · 21");
                tvNombreEvento1.setText("Reunión de inicio de curso con familias");
                tvNombreEvento2.setText("Taller sensorial de otoño");
            }
        });

        tvDia24.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diaSeleccionado = "24";
                tvTituloEventosDia.setText("Eventos del día · 24");
                tvNombreEvento1.setText("Visita del pediatra del centro");
                tvNombreEvento2.setText("Cuentacuentos en Aula La Ranita");
            }
        });

        // 4. Al pulsar sobre un evento -> Permite abrir la pantalla de eliminar actividad
        View.OnClickListener eliminarEventoListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TextView tvPulsado = (TextView) v;
                String tituloEvento = tvPulsado.getText().toString();

                Intent intent = new Intent(PROCalendarioVistaCalendario.this, PROCalendarioEliminarActividad.class);
                intent.putExtra("NOMBRE_ACTIVIDAD", tituloEvento);
                intent.putExtra("DIA_EVENTO", diaSeleccionado);
                startActivity(intent);
                Toast.makeText(PROCalendarioVistaCalendario.this,
                        "Seleccionado: " + tituloEvento + " (pulsa para eliminar cuando esté creada la vista)",
                        Toast.LENGTH_SHORT).show();
            }
        };
        tvNombreEvento1.setOnClickListener(eliminarEventoListener);
        tvNombreEvento2.setOnClickListener(eliminarEventoListener);

        // 5. Botón + Añadir evento -> Navega a PROCalendarioCrearActividad
        btnAnadirEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(PROCalendarioVistaCalendario.this, PROCalendarioCrearActividad.class);
                intent.putExtra("DIA_EVENTO", diaSeleccionado);
                startActivity(intent);
                Toast.makeText(PROCalendarioVistaCalendario.this,
                        "Abriendo formulario para el día " + diaSeleccionado, Toast.LENGTH_SHORT).show();
            }
        });
    }
}