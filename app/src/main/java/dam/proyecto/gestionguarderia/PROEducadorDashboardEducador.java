package dam.proyecto.gestionguarderia;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;

public class PROEducadorDashboardEducador extends AppCompatActivity {

    // Vistas de la barra superior y tarjeta de aula
    private ImageView btnMenu, btnPerfil;
    private TextView tvNombreAula, tvAlumnosPresentes, btnAnadir;
    private LinearLayout containerAlumnos;

    // Listas dinámicas para poder añadir alumnos en vivo durante la demo
    private ArrayList<String> nombresAlumnos;
    private ArrayList<String> estadosAlumnos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_01_educador_dashboard_educador);

        // 1. Enlazar vistas del XML (ya sin ñ)
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        tvNombreAula = findViewById(R.id.tvNombreAula);
        tvAlumnosPresentes = findViewById(R.id.tvAlumnosPresentes);
        btnAnadir = findViewById(R.id.btnAnadir);
        containerAlumnos = findViewById(R.id.containerAlumnos);

        // 2. Inicializar datos del aula "La Ranita"
        nombresAlumnos = new ArrayList<>(Arrays.asList(
                "Lucas García", "María López", "Hugo Fernández", "Sofía Martínez", "Leo Ruiz"
        ));
        estadosAlumnos = new ArrayList<>(Arrays.asList(
                "Presente · 09:05", "Presente · 09:15", "Presente · 09:30", "Pendiente", "Presente · 08:50"
        ));

        actualizarCabeceraAula();

        // 3. Menú de navegación entre módulos
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarMenuNavegacion();
            }
        });

        // 4. Botón Perfil -> Navega a PROUsuarioPerfilEducador
        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROEducadorDashboardEducador.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 5. Botón + Añadir -> Permite vincular un alumno nuevo y ver la pantalla de confirmación
        btnAnadir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDialogoAnadirAlumno();
            }
        });

        // 6. Cargar la lista de alumnos
        cargarListaAlumnos();
    }

    private void actualizarCabeceraAula() {
        tvNombreAula.setText("Aula: La Ranita");
        tvAlumnosPresentes.setText(nombresAlumnos.size() + " alumnos presentes hoy");
    }

    private void mostrarMenuNavegacion() {
        final String[] opciones = {
                "🍽 Comida / Menú semanal",
                "👤 Mi Perfil",
                "📅 Calendario ",
                "📢 Avisos ",
                "💬 Chat "
        };

        new AlertDialog.Builder(this)
                .setTitle("Ir a módulo")
                .setItems(opciones, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            startActivity(new Intent(PROEducadorDashboardEducador.this, PROComidaMenuSemanal.class));
                        } else if (which == 1) {
                            startActivity(new Intent(PROEducadorDashboardEducador.this, PROUsuarioPerfilEducador.class));
                        } else if (which == 2) {
                            startActivity(new Intent(PROEducadorDashboardEducador.this, PROCalendarioVistaCalendario.class));
                        } else if (which == 3) {
                            startActivity(new Intent(PROEducadorDashboardEducador.this, PROAvisoListaAviso.class));
                        } else if (which == 4) {
                            startActivity(new Intent(PROEducadorDashboardEducador.this, PROChatListaMensajes.class));
                        }
                    }
                })
                .show();
    }

    private void mostrarDialogoAnadirAlumno() {
        final EditText inputNombre = new EditText(this);
        inputNombre.setHint("Nombre y apellidos del alumno");

        new AlertDialog.Builder(this)
                .setTitle("Vincular alumno al aula")
                .setView(inputNombre)
                .setPositiveButton("Vincular", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String nuevoNombre = inputNombre.getText().toString().trim();
                        if (!nuevoNombre.isEmpty()) {
                            nombresAlumnos.add(nuevoNombre);
                            estadosAlumnos.add("Presente · Ahora");
                            actualizarCabeceraAula();
                            cargarListaAlumnos();

                            Intent intent = new Intent(PROEducadorDashboardEducador.this, PROEducadorConfirmacionVinculacion.class);
                            startActivity(intent);
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cargarListaAlumnos() {
        containerAlumnos.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < nombresAlumnos.size(); i++) {
            final String nombre = nombresAlumnos.get(i);
            final String estado = estadosAlumnos.get(i);

            View cardView = inflater.inflate(R.layout.educador_item_alumno_card, containerAlumnos, false);

            TextView tvNombre = cardView.findViewById(R.id.tvNombreAlumno);
            TextView tvEstado = cardView.findViewById(R.id.tvEstadoAlumno);

            if (tvNombre != null) tvNombre.setText(nombre);
            if (tvEstado != null) tvEstado.setText(estado);

            cardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(PROEducadorDashboardEducador.this, PROEducadorFichaAlumnoRegistro.class);
                    intent.putExtra("NOMBRE_ALUMNO", nombre);
                    startActivity(intent);
                }
            });

            containerAlumnos.addView(cardView);
        }
    }
}