package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ListaApi;
import dam.proyecto.gestionguarderia.services.responses.AlumnoProfesorApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaMenuCreadoApi;

/**
 * Crear/editar el menú de un día.
 *
 * <p>Al guardar un día se crea el menú en la API (POST /api/menus) y después
 * se crea una comida para cada alumno activo del aula (POST /api/comidas),
 * una detrás de otra, para que el comedor del tutor legal lo pueda ver.
 */
public class PROComidaCrearMenuSemanal extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private RelativeLayout btnColapsarLunes, btnSelectorMartes, btnSelectorMiercoles, btnSelectorJueves, btnSelectorViernes;
    private EditText etPrimerPlato, etSegundoPlato, etGuarnicion, etPostre;
    private Button btnGuardarDia;

    // Cliente HTTP (se apaga en onDestroy)
    private ApiService api;

    private String aulaSeleccionada = "La Ranita";
    private int aulaId = 0;

    private int diaActivo = 0; // 0=Lunes, 1=Martes, 2=Miércoles, 3=Jueves, 4=Viernes
    private final String[] nombresDias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes"};

    // Guardamos los 4 campos [primerPlato, segundoPlato, guarnicion, postre] de cada día
    private final String[][] platosSemana = new String[5][4];

    // Para no mandar dos veces el mismo día si se pulsa rápido
    private boolean guardando = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_16_comida_crear_menu_semanal);

        api = new ApiService();

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        btnColapsarLunes = findViewById(R.id.btnColapsarLunes);
        btnSelectorMartes = findViewById(R.id.btnSelectorMartes);
        btnSelectorMiercoles = findViewById(R.id.btnSelectorMiercoles);
        btnSelectorJueves = findViewById(R.id.btnSelectorJueves);
        btnSelectorViernes = findViewById(R.id.btnSelectorViernes);

        etPrimerPlato = findViewById(R.id.etPrimerPlato);
        etSegundoPlato = findViewById(R.id.etSegundoPlato);
        etGuarnicion = findViewById(R.id.etGuarnicion);
        etPostre = findViewById(R.id.etPostre);

        btnGuardarDia = findViewById(R.id.btnGuardarDia);

        // Inicializar matriz vacía
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 4; j++) {
                platosSemana[i][j] = "";
            }
        }

        // 2. Recibir aula y platos si venimos de "Editar"
        Intent intentRecibido = getIntent();
        if (intentRecibido.hasExtra("AULA")) {
            String nombre = intentRecibido.getStringExtra("AULA");
            if (nombre != null && !nombre.isEmpty()) {
                aulaSeleccionada = nombre;
            }
        }
        aulaId = intentRecibido.getIntExtra("AULA_ID", 0);

        cargarDiaDesdeTexto(0, intentRecibido.getStringExtra("MENU_LUNES"));
        cargarDiaDesdeTexto(1, intentRecibido.getStringExtra("MENU_MARTES"));
        cargarDiaDesdeTexto(2, intentRecibido.getStringExtra("MENU_MIERCOLES"));
        cargarDiaDesdeTexto(3, intentRecibido.getStringExtra("MENU_JUEVES"));
        cargarDiaDesdeTexto(4, intentRecibido.getStringExtra("MENU_VIERNES"));

        // Mostrar Lunes por defecto al abrir
        mostrarDiaEnFormulario(0);

        // 3. Barra superior: Menú y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROComidaCrearMenuSemanal.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROComidaCrearMenuSemanal.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 4. Selectores de cada día (guardan el día actual y cambian al pulsado)
        btnColapsarLunes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cambiarDiaActivo(0);
            }
        });

        btnSelectorMartes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cambiarDiaActivo(1);
            }
        });

        btnSelectorMiercoles.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cambiarDiaActivo(2);
            }
        });

        btnSelectorJueves.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cambiarDiaActivo(3);
            }
        });

        btnSelectorViernes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cambiarDiaActivo(4);
            }
        });

        // 5. Guardar día -> crea el menú y las comidas de los alumnos del aula
        btnGuardarDia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarDiaYEnviar();
            }
        });
    }

    private void cambiarDiaActivo(int nuevoDia) {
        guardarDatosDiaActual();
        diaActivo = nuevoDia;
        mostrarDiaEnFormulario(diaActivo);
        Toast.makeText(this, "Editando menú del " + nombresDias[diaActivo], Toast.LENGTH_SHORT).show();
    }

    private void guardarDatosDiaActual() {
        platosSemana[diaActivo][0] = etPrimerPlato.getText().toString().trim();
        platosSemana[diaActivo][1] = etSegundoPlato.getText().toString().trim();
        platosSemana[diaActivo][2] = etGuarnicion.getText().toString().trim();
        platosSemana[diaActivo][3] = etPostre.getText().toString().trim();
    }

    private void mostrarDiaEnFormulario(int dia) {
        etPrimerPlato.setText(platosSemana[dia][0]);
        etSegundoPlato.setText(platosSemana[dia][1]);
        etGuarnicion.setText(platosSemana[dia][2]);
        etPostre.setText(platosSemana[dia][3]);
        btnGuardarDia.setText("Guardar " + nombresDias[dia].toLowerCase());
    }

    // "Primer plato · Segundo · Guarnición · Postre" -> 4 campos
    private void cargarDiaDesdeTexto(int dia, String textoResumen) {
        if (textoResumen == null) {
            return;
        }

        // Lo que pinta la pantalla cuando no hay menú no es un plato
        String limpio = textoResumen.replace("⚠", "").trim();
        if (limpio.isEmpty() || "Sin menú".equalsIgnoreCase(limpio)) {
            return;
        }

        String[] partes = limpio.split("·");

        // Los dos primeros platos van a su campo
        if (partes.length > 0) {
            platosSemana[dia][0] = partes[0].trim();
        }
        if (partes.length > 1) {
            platosSemana[dia][1] = partes[1].trim();
        }
        if (partes.length > 2) {
            platosSemana[dia][2] = partes[2].trim();
        }

        // Si hay más trozos (varios menús en el mismo día) van al postre
        if (partes.length > 3) {
            StringBuilder resto = new StringBuilder();
            for (int i = 3; i < partes.length; i++) {
                if (resto.length() > 0) {
                    resto.append(" · ");
                }
                resto.append(partes[i].trim());
            }
            platosSemana[dia][3] = resto.toString();
        }
    }

    // Une los campos no vacíos con " · ". Cadena vacía si no hay nada.
    private String formatearResumenDia(int dia) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            if (!platosSemana[dia][i].isEmpty()) {
                if (sb.length() > 0) {
                    sb.append(" · ");
                }
                sb.append(platosSemana[dia][i]);
            }
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // Guardado real contra la API
    // ------------------------------------------------------------------

    private void guardarDiaYEnviar() {
        guardarDatosDiaActual();

        final String nombreMenu = formatearResumenDia(diaActivo);
        if (nombreMenu.isEmpty()) {
            Toast.makeText(this, "Añade al menos un plato para guardar el día", Toast.LENGTH_LONG).show();
            return;
        }
        if (aulaId <= 0) {
            Toast.makeText(this, "No sabemos a qué aula pertenece este menú", Toast.LENGTH_LONG).show();
            return;
        }
        if (guardando) {
            return;
        }

        guardando = true;
        btnGuardarDia.setEnabled(false);

        final String fecha = fechaDelDia(diaActivo);

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("menu", nombreMenu);
        cuerpo.put("alergenos", new ArrayList<String>());

        api.postAsync("/api/menus", cuerpo, RespuestaMenuCreadoApi.class,
                new ApiService.Callback<RespuestaMenuCreadoApi>() {

                    @Override
                    public void onSuccess(RespuestaMenuCreadoApi creado) {
                        if (creado == null || creado.id <= 0) {
                            terminarConError("El servidor no devolvió el menú creado");
                            return;
                        }
                        cargarAlumnosYCrearComidas(creado.id, fecha);
                    }

                    @Override
                    public void onError(ApiService.ApiException error) {
                        terminarConError(mensajeDeError(error));
                    }
                });
    }

    // Pide los alumnos y se queda con los activos del aula
    private void cargarAlumnosYCrearComidas(final int menuId, final String fecha) {
        api.getAsync("/api/alumnos", String.class, new ApiService.Callback<String>() {

            @Override
            public void onSuccess(String json) {
                List<AlumnoProfesorApi> todos = ListaApi.desdeJson(json, "hydra:member", AlumnoProfesorApi.class);
                List<Integer> idsAula = new ArrayList<>();

                for (AlumnoProfesorApi alumno : todos) {
                    if (alumno != null && alumno.activo && alumno.getAulaId() == aulaId) {
                        idsAula.add(alumno.id);
                    }
                }

                if (idsAula.isEmpty()) {
                    // El menú ya está creado, pero sin alumnos no hay comidas
                    Toast.makeText(PROComidaCrearMenuSemanal.this,
                            "Menú guardado, pero no hay alumnos activos en el aula",
                            Toast.LENGTH_LONG).show();
                    volverAlMenuSemanal();
                    return;
                }

                crearComida(idsAula, 0, menuId, fecha, 0, 0);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                Toast.makeText(PROComidaCrearMenuSemanal.this,
                        "Menú creado, pero no se pudieron leer los alumnos",
                        Toast.LENGTH_LONG).show();
                volverAlMenuSemanal();
            }
        });
    }

    // Crea las comidas de una en una (al terminar una se pide la siguiente)
    private void crearComida(final List<Integer> idsAlumnos, final int posicion,
                             final int menuId, final String fecha,
                             final int creadas, final int errores) {

        if (posicion >= idsAlumnos.size()) {
            terminarBien(creadas, errores);
            return;
        }

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("fecha", fecha);
        cuerpo.put("alumno", "/api/alumnos/" + idsAlumnos.get(posicion));
        cuerpo.put("menu", "/api/menus/" + menuId);

        api.postAsync("/api/comidas", cuerpo, String.class, new ApiService.Callback<String>() {

            @Override
            public void onSuccess(String respuesta) {
                crearComida(idsAlumnos, posicion + 1, menuId, fecha, creadas + 1, errores);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Si un alumno falla, contamos el error y seguimos con el siguiente
                crearComida(idsAlumnos, posicion + 1, menuId, fecha, creadas, errores + 1);
            }
        });
    }

    private void terminarBien(int creadas, int errores) {
        guardando = false;
        btnGuardarDia.setEnabled(true);

        String mensaje = "Menú guardado. Comidas creadas: " + creadas;
        if (errores > 0) {
            mensaje = mensaje + " · Errores: " + errores;
        }
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();

        volverAlMenuSemanal();
    }

    private void terminarConError(String mensaje) {
        guardando = false;
        btnGuardarDia.setEnabled(true);
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    // Lunes de la semana actual + el día que se está editando
    private String fechaDelDia(int dia) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 12);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        while (c.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            c.add(Calendar.DAY_OF_MONTH, -1);
        }
        c.add(Calendar.DAY_OF_MONTH, dia);

        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return formato.format(c.getTime());
    }

    private void volverAlMenuSemanal() {
        Intent intent = new Intent(PROComidaCrearMenuSemanal.this, PROComidaMenuSemanal.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.putExtra("AULA", aulaSeleccionada);
        intent.putExtra("AULA_ID", aulaId);
        startActivity(intent);
        finish();
    }

    private String mensajeDeError(ApiService.ApiException error) {
        return error.isNetworkError()
                ? getString(R.string.error_conexion)
                : getString(R.string.error_generico);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (api != null) {
            api.shutdown();
        }
    }
}
