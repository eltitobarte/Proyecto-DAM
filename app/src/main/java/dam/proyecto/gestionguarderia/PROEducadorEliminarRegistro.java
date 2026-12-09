package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Aviso para descartar los cambios del registro que aun no se han guardado.
// No hay endpoint para borrar registros: solo se descarta lo que hay en pantalla.
public class PROEducadorEliminarRegistro extends AppCompatActivity {

    private TextView tvMensajeEliminar;
    private Button btnEliminarCambios, btnVolverRegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_04_educador_eliminar_registro);

        // 1. Enlazar vistas del XML
        tvMensajeEliminar = findViewById(R.id.tvMensajeEliminar);
        btnEliminarCambios = findViewById(R.id.btnEliminarCambios);
        btnVolverRegistro = findViewById(R.id.btnVolverRegistro);

        // 2. Personalizar mensaje si recibimos el nombre del alumno por Intent
        String nombreAlumno = getIntent().getStringExtra("NOMBRE_ALUMNO");
        if (nombreAlumno != null && !nombreAlumno.isEmpty()) {
            tvMensajeEliminar.setText("Se descartarán los datos no guardados\n(siesta, comida y pañales) de " + nombreAlumno + ".");
        }

        // 3. Botón "Sí, descartar cambios"
        btnEliminarCambios.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROEducadorEliminarRegistro.this, "Cambios descartados", Toast.LENGTH_SHORT).show();

                // Volvemos al Dashboard principal limpiando las pantallas intermedias
                Intent intent = new Intent(PROEducadorEliminarRegistro.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });

        // 4. Botón "Volver al registro"
        btnVolverRegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Cierra el aviso y vuelve a la pantalla anterior sin borrar nada
            }
        });
    }
}
