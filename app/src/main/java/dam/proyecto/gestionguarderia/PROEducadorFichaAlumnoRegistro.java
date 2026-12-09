package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Ficha del alumno: aqui el educador elige siesta, comida y panales.
// No llama a la API: recoge los datos y se los pasa a la pantalla de confirmar.
public class PROEducadorFichaAlumnoRegistro extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView btnVolver, tvInicialAlumno, tvNombreAlumno;

    // Siesta
    private TextView tvHoraInicioSiesta, tvEstadoSiesta;
    private Button btnPararSiesta;
    private boolean siestaEnCurso = true;

    // Grupos de botones
    private TextView[] botonesMenu;
    private TextView[] botonesMl;
    private TextView[] botonesPorcentaje;
    private TextView[] botonesPipi;
    private TextView[] botonesCaca;

    // Valores seleccionados por defecto
    private String menuSeleccionado = "Biberón";
    private String mlSeleccionado = "180 ml";
    private String porcentajeSeleccionado = "100%";
    private String pipiSeleccionado = "2";
    private String cacaSeleccionado = "1";

    private EditText etObservaciones;
    private Button btnGuardarRegistro;

    // Id del alumno que nos llega desde el dashboard (0 = no ha llegado)
    private int alumnoId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_02_educador_ficha_alumno_registro);

        // 1. Enlazar vistas generales
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnVolver = findViewById(R.id.btnVolver);
        tvInicialAlumno = findViewById(R.id.tvInicialAlumno);
        tvNombreAlumno = findViewById(R.id.tvNombreAlumno);

        tvHoraInicioSiesta = findViewById(R.id.tvHoraInicioSiesta);
        tvEstadoSiesta = findViewById(R.id.tvEstadoSiesta);
        btnPararSiesta = findViewById(R.id.btnPararSiesta);

        etObservaciones = findViewById(R.id.etObservaciones);
        btnGuardarRegistro = findViewById(R.id.btnGuardarRegistro);

        // 2. Recibimos el id y el nombre del alumno desde el dashboard
        alumnoId = getIntent().getIntExtra("ALUMNO_ID", 0);
        String nombreRecibido = getIntent().getStringExtra("NOMBRE_ALUMNO");

        if (alumnoId == 0) {
            // Sin alumno no se puede guardar un registro
            Toast.makeText(this, "No se ha recibido el alumno. Vuelve al listado.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (nombreRecibido != null && !nombreRecibido.isEmpty()) {
            tvNombreAlumno.setText(nombreRecibido);
            tvInicialAlumno.setText(String.valueOf(nombreRecibido.charAt(0)).toUpperCase());
        }

        // 3. Configurar grupos de selectores
        botonesMenu = new TextView[]{
                findViewById(R.id.btnMenuBiberon),
                findViewById(R.id.btnMenuTriturada),
                findViewById(R.id.btnMenuSolida)
        };
        configurarGrupoSelectores(botonesMenu, new String[]{"Biberón", "Triturada", "Sólida"}, 1);

        botonesMl = new TextView[]{
                findViewById(R.id.btnMl120),
                findViewById(R.id.btnMl180),
                findViewById(R.id.btnMl210),
                findViewById(R.id.btnMl240)
        };
        configurarGrupoSelectores(botonesMl, new String[]{"120 ml", "180 ml", "210 ml", "240 ml"}, 2);

        botonesPorcentaje = new TextView[]{
                findViewById(R.id.btnPorc0),
                findViewById(R.id.btnPorc25),
                findViewById(R.id.btnPorc50),
                findViewById(R.id.btnPorc75),
                findViewById(R.id.btnPorc100)
        };
        configurarGrupoSelectores(botonesPorcentaje, new String[]{"0%", "25%", "50%", "75%", "100%"}, 3);

        botonesPipi = new TextView[]{
                findViewById(R.id.btnPipi0),
                findViewById(R.id.btnPipi1),
                findViewById(R.id.btnPipi2),
                findViewById(R.id.btnPipi3),
                findViewById(R.id.btnPipi4)
        };
        configurarGrupoSelectores(botonesPipi, new String[]{"0", "1", "2", "3", "4+"}, 4);

        botonesCaca = new TextView[]{
                findViewById(R.id.btnCaca0),
                findViewById(R.id.btnCaca1),
                findViewById(R.id.btnCaca2),
                findViewById(R.id.btnCaca3)
        };
        configurarGrupoSelectores(botonesCaca, new String[]{"0", "1", "2", "3+"}, 5);

        // 4. Botón Volver
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 5. Control de Siesta
        btnPararSiesta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (siestaEnCurso) {
                    siestaEnCurso = false;
                    tvEstadoSiesta.setText("45 minutos (12:30h – 13:15h)");
                    btnPararSiesta.setText("▶ Reanudar");
                    btnPararSiesta.setBackgroundColor(Color.parseColor("#A3C9A8"));
                    btnPararSiesta.setTextColor(Color.BLACK);
                } else {
                    siestaEnCurso = true;
                    tvEstadoSiesta.setText("En curso (desde 12:30h)");
                    btnPararSiesta.setText("⏱ 00:45 · Parar");
                    btnPararSiesta.setBackgroundColor(Color.parseColor("#E5989B"));
                    btnPararSiesta.setTextColor(Color.WHITE);
                }
            }
        });

        // 6. Guardar registro: NO se llama a la API, se pasa todo a Confirmar
        btnGuardarRegistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombre = tvNombreAlumno.getText().toString();
                String comida = menuSeleccionado + " (" + mlSeleccionado + ") · Tomado " + porcentajeSeleccionado;
                String resumenPanal = "💦 Pipí: " + pipiSeleccionado + " veces | 💩 Caca: " + cacaSeleccionado + " veces";
                String resumenSiesta = tvEstadoSiesta.getText().toString();
                String observaciones = etObservaciones.getText().toString().trim();

                Intent intent = new Intent(PROEducadorFichaAlumnoRegistro.this, PROEducadorConfirmarRegistroDiario.class);
                intent.putExtra("ALUMNO_ID", alumnoId);
                intent.putExtra("NOMBRE_ALUMNO", nombre);
                intent.putExtra("SIESTA", resumenSiesta);
                intent.putExtra("ALIMENTACION", comida);
                intent.putExtra("PANAL", resumenPanal);
                intent.putExtra("OBSERVACIONES", observaciones);
                // Estos dos se usan para montar el JSON del registro diario
                intent.putExtra("COMIDA", comida);
                intent.putExtra("ANIMO", "contento");
                intent.putExtra("INCIDENCIA", observaciones);
                startActivity(intent);
            }
        });
    }

    private void configurarGrupoSelectores(final TextView[] grupo, final String[] valores, final int tipoGrupo) {
        for (int i = 0; i < grupo.length; i++) {
            final int index = i;
            grupo[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Reseteamos todos los del grupo a gris
                    for (TextView tv : grupo) {
                        tv.setBackgroundColor(Color.parseColor("#F0F0F0"));
                        tv.setTextColor(Color.parseColor("#616161"));
                        tv.setTypeface(null, Typeface.NORMAL);
                    }
                    // Marcamos el pulsado en verde
                    grupo[index].setBackgroundColor(Color.parseColor("#A3C9A8"));
                    grupo[index].setTextColor(Color.BLACK);
                    grupo[index].setTypeface(null, Typeface.BOLD);

                    // Guardamos el valor elegido
                    String elegido = valores[index];
                    switch (tipoGrupo) {
                        case 1: menuSeleccionado = elegido; break;
                        case 2: mlSeleccionado = elegido; break;
                        case 3: porcentajeSeleccionado = elegido; break;
                        case 4: pipiSeleccionado = elegido; break;
                        case 5: cacaSeleccionado = elegido; break;
                    }
                }
            });
        }
    }
}
