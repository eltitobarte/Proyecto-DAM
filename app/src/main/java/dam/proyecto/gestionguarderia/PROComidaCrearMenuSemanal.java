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

public class PROComidaCrearMenuSemanal extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private RelativeLayout btnColapsarLunes, btnSelectorMartes, btnSelectorMiercoles, btnSelectorJueves, btnSelectorViernes;
    private EditText etPrimerPlato, etSegundoPlato, etGuarnicion, etPostre;
    private Button btnGuardarDia;

    private String aulaSeleccionada = "La Ranita";
    private int diaActivo = 0; // 0=Lunes, 1=Martes, 2=Miércoles, 3=Jueves, 4=Viernes
    private final String[] nombresDias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes"};

    // Guardamos los 4 campos [primerPlato, segundoPlato, guarnicion, postre] para cada uno de los 5 días
    private final String[][] platosSemana = new String[5][4];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_16_comida_crear_menu_semanal);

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

        // 2. Recibir datos si venimos de "Editar" en PROComidaMenuSemanal
        Intent intentRecibido = getIntent();
        if (intentRecibido.hasExtra("AULA")) {
            aulaSeleccionada = intentRecibido.getStringExtra("AULA");
        }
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

        // 5. Botón Guardar día -> Guarda los cambios y vuelve a PROComidaMenuSemanal con el menú actualizado
        btnGuardarDia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarDatosDiaActual();

                Toast.makeText(PROComidaCrearMenuSemanal.this,
                        "Menú actualizado para " + aulaSeleccionada, Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(PROComidaCrearMenuSemanal.this, PROComidaMenuSemanal.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("AULA", aulaSeleccionada);
                intent.putExtra("MENU_LUNES", formatearResumenDia(0));
                intent.putExtra("MENU_MARTES", formatearResumenDia(1));
                intent.putExtra("MENU_MIERCOLES", formatearResumenDia(2));
                intent.putExtra("MENU_JUEVES", formatearResumenDia(3));
                intent.putExtra("MENU_VIERNES", formatearResumenDia(4));
                startActivity(intent);
                finish();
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

    private void cargarDiaDesdeTexto(int dia, String textoResumen) {
        if (textoResumen == null || textoResumen.isEmpty()) return;
        String[] partes = textoResumen.split("·");
        if (partes.length > 0) platosSemana[dia][0] = partes[0].trim();
        if (partes.length > 1) platosSemana[dia][1] = partes[1].trim();
        if (partes.length > 2) platosSemana[dia][3] = partes[2].trim();
    }

    private String formatearResumenDia(int dia) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            if (!platosSemana[dia][i].isEmpty()) {
                if (sb.length() > 0) sb.append(" · ");
                sb.append(platosSemana[dia][i]);
            }
        }
        return sb.length() > 0 ? sb.toString() : "Sin menú asignado";
    }
}