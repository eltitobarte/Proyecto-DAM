package dam.proyecto.gestionguarderia;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.ListaApi;
import dam.proyecto.gestionguarderia.services.responses.AlumnoProfesorApi;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

// Dashboard del educador: muestra el aula del profesor que ha iniciado sesion
// y los alumnos que hay en ella. Al pulsar un alumno se abre su ficha.
public class PROEducadorDashboardEducador extends AppCompatActivity {

    // Cliente HTTP para hablar con el servidor (se cierra en onDestroy)
    private ApiService api;

    // Vistas de la barra superior y tarjeta de aula
    private ImageView btnMenu, btnPerfil;
    private TextView tvNombreAula, tvAlumnosPresentes, btnAnadir;
    private LinearLayout containerAlumnos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_01_educador_dashboard_educador);

        // 1. Creamos el cliente HTTP nada mas entrar
        api = new ApiService();

        // 2. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        tvNombreAula = findViewById(R.id.tvNombreAula);
        tvAlumnosPresentes = findViewById(R.id.tvAlumnosPresentes);
        btnAnadir = findViewById(R.id.btnAnadir);
        containerAlumnos = findViewById(R.id.containerAlumnos);

        // 3. Menu de navegacion entre modulos
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarMenuNavegacion();
            }
        });

        // 4. Boton Perfil -> Navega a PROUsuarioPerfilEducador
        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROEducadorDashboardEducador.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 5. Boton + Anadir: no hay endpoint para vincular alumnos desde la app
        btnAnadir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROEducadorDashboardEducador.this,
                        "La vinculacion de alumnos se gestiona desde administracion",
                        Toast.LENGTH_LONG).show();
            }
        });

        // 6. Cargar el aula y sus alumnos desde la API
        cargarAlumnos();
    }

    // Pide el usuario logueado y de ahi saca su aula
    private void cargarAlumnos() {
        int userId = new ConfigApp(this).getUserId();

        if (userId == 0) {
            // Sin sesion no hay nada que pedir al servidor
            tvNombreAula.setText("Aula: sin asignar");
            tvAlumnosPresentes.setText("0 alumnos en el aula");
            mostrarAvisoVacio();
            return;
        }

        api.getAsync("/api/usuarios/" + userId, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {

            @Override
            public void onSuccess(UsuarioApi usuario) {
                // El aula solo viene rellena si el usuario es profesor
                if (usuario == null || usuario.aula == null) {
                    tvNombreAula.setText("Aula: sin asignar");
                    tvAlumnosPresentes.setText("0 alumnos en el aula");
                    mostrarAvisoVacio();
                    return;
                }

                tvNombreAula.setText("Aula: " + usuario.aula.aulaNombre);

                // Con el id del aula ya podemos pedir los alumnos
                cargarAlumnosDelAula(usuario.aula.id);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
            }
        });
    }

    // Pide todos los alumnos y se queda solo con los del aula del profesor
    private void cargarAlumnosDelAula(final int aulaId) {
        api.getAsync("/api/alumnos", String.class, new ApiService.Callback<String>() {

            @Override
            public void onSuccess(String json) {
                List<AlumnoProfesorApi> todos;
                try {
                    todos = ListaApi.desdeJson(json, "hydra:member", AlumnoProfesorApi.class);
                } catch (RuntimeException ex) {
                    // Si la respuesta no es una lista valida, avisamos y salimos
                    mostrarError(null);
                    return;
                }

                containerAlumnos.removeAllViews();
                LayoutInflater inflater = LayoutInflater.from(PROEducadorDashboardEducador.this);

                int contador = 0;

                for (int i = 0; i < todos.size(); i++) {
                    final AlumnoProfesorApi alumno = todos.get(i);

                    // Solo alumnos activos y del aula del profesor
                    if (!alumno.activo) {
                        continue;
                    }
                    if (alumno.getAulaId() != aulaId) {
                        continue;
                    }

                    View cardView = inflater.inflate(R.layout.educador_item_alumno_card, containerAlumnos, false);

                    TextView tvInicial = cardView.findViewById(R.id.tvInicialAlumno);
                    TextView tvNombre = cardView.findViewById(R.id.tvNombreAlumno);
                    TextView tvEstado = cardView.findViewById(R.id.tvEstadoAlumno);

                    final String nombreCompleto = nombreCompleto(alumno);

                    if (tvNombre != null) tvNombre.setText(nombreCompleto);
                    // La API no guarda asistencia, asi que mostramos "Presente"
                    if (tvEstado != null) tvEstado.setText("Presente");

                    if (tvInicial != null && !nombreCompleto.isEmpty()) {
                        tvInicial.setText(String.valueOf(nombreCompleto.charAt(0)).toUpperCase());
                    }

                    cardView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Intent intent = new Intent(PROEducadorDashboardEducador.this, PROEducadorFichaAlumnoRegistro.class);
                            intent.putExtra("ALUMNO_ID", alumno.id);
                            intent.putExtra("NOMBRE_ALUMNO", nombreCompleto);
                            startActivity(intent);
                        }
                    });

                    containerAlumnos.addView(cardView);
                    contador++;
                }

                tvAlumnosPresentes.setText(contador + " alumnos en el aula");

                if (contador == 0) {
                    mostrarAvisoVacio();
                }
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
            }
        });
    }

    // Junta nombre y apellidos sin dejar espacios raros
    private String nombreCompleto(AlumnoProfesorApi alumno) {
        String nombre = alumno.nombre != null ? alumno.nombre : "";
        String apellidos = alumno.apellidos != null ? alumno.apellidos : "";
        return (nombre + " " + apellidos).trim();
    }

    // Texto de aviso cuando el aula esta vacia
    private void mostrarAvisoVacio() {
        containerAlumnos.removeAllViews();

        TextView aviso = new TextView(this);
        aviso.setText("No hay alumnos en esta aula");
        aviso.setPadding(24, 24, 24, 24);
        containerAlumnos.addView(aviso);
    }

    private void mostrarError(ApiService.ApiException error) {
        int mensaje = (error != null && error.isNetworkError())
                ? R.string.error_conexion
                : R.string.error_generico;
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP al salir de la pantalla
        if (api != null) {
            api.shutdown();
        }
    }
}
