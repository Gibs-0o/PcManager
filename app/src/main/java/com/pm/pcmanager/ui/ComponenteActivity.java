
package com.pm.pcmanager.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;

import com.pm.pcmanager.R;
import com.pm.pcmanager.model.Componente;
import com.pm.pcmanager.viewmodel.MainViewModel;

public class ComponenteActivity extends AppCompatActivity {

    private EditText etId;
    private EditText etNombre;
    private EditText etMarca;
    private EditText etPrecio;

    private Spinner spCategoria;
    private RadioGroup rgEstado;

    private Button btnGuardar;
    private Button btnBuscar;
    private Button btnActualizar;
    private Button btnEliminar;

    private ImageButton btnVolver;

    private MainViewModel viewModel;

    private ArrayAdapter<CharSequence> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // Comprobar sesión

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {

            finish();

            return;
        }

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_componente);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.componenteRoot), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // ViewModel

        viewModel = new ViewModelProvider(this)
                .get(MainViewModel.class);

        // Conectar elementos

        etId = findViewById(R.id.etId);
        etNombre = findViewById(R.id.etNombre);
        etMarca = findViewById(R.id.etMarca);
        etPrecio = findViewById(R.id.etPrecio);

        spCategoria = findViewById(R.id.spCategoria);
        rgEstado = findViewById(R.id.rgEstado);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnBuscar = findViewById(R.id.btnBuscar);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);

        btnVolver = findViewById(R.id.btnVolverComponentes);

        cargarCategorias();

        observarDatos();

        configurarBotones();

        // Recibir ID desde MainActivity

        String id = getIntent().getStringExtra("id");

        if (id != null && savedInstanceState == null) {

            etId.setText(id);

            viewModel.buscarComponente(id);
        }
    }

    // CARGAR CATEGORÍAS

    private void cargarCategorias() {

        adapter = ArrayAdapter.createFromResource(
                this,
                R.array.categorias,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategoria.setAdapter(adapter);
    }

    // OBSERVAR DATOS

    private void observarDatos() {

        viewModel.getComponenteEncontrado()
                .observe(this, componente -> {

                    if (componente != null) {

                        mostrarComponente(componente);

                    } else {

                        limpiarCampos();
                    }
                });

        viewModel.getMensaje().observe(this, mensaje -> {

            if (mensaje != null) {

                Toast.makeText(
                        this,
                        mensaje,
                        Toast.LENGTH_SHORT
                ).show();

                viewModel.limpiarMensaje();
            }
        });

        viewModel.getOcupado().observe(this, ocupado -> {

            boolean disponible = !ocupado;

            btnGuardar.setEnabled(disponible);
            btnBuscar.setEnabled(disponible);
            btnActualizar.setEnabled(disponible);
            btnEliminar.setEnabled(disponible);

            etId.setEnabled(disponible);
            etNombre.setEnabled(disponible);
            etMarca.setEnabled(disponible);
            etPrecio.setEnabled(disponible);
            spCategoria.setEnabled(disponible);

            findViewById(R.id.rbComprado)
                    .setEnabled(disponible);

            findViewById(R.id.rbPendiente)
                    .setEnabled(disponible);
        });
    }

    // CONFIGURAR BOTONES

    private void configurarBotones() {

        btnVolver.setOnClickListener(v -> finish());

        btnGuardar.setOnClickListener(v -> guardarDatos(false));

        btnActualizar.setOnClickListener(v -> guardarDatos(true));

        btnBuscar.setOnClickListener(v -> {

            String id = etId.getText()
                    .toString().trim();

            viewModel.buscarComponente(id);
        });

        btnEliminar.setOnClickListener(v -> confirmarEliminar());
    }

    // GUARDAR O ACTUALIZAR

    private void guardarDatos(boolean actualizar) {

        String id = etId.getText().toString().trim();

        String nombre = etNombre.getText().toString().trim();

        String marca = etMarca.getText().toString().trim();

        String precio = etPrecio.getText().toString().trim();

        String categoria =
                spCategoria.getSelectedItem().toString();

        String estado = "";

        if (rgEstado.getCheckedRadioButtonId()
                == R.id.rbComprado) {

            estado = "Comprado";

        } else if (rgEstado.getCheckedRadioButtonId()
                == R.id.rbPendiente) {

            estado = "Pendiente";
        }

        if (actualizar) {

            viewModel.actualizarComponente(
                    id,
                    nombre,
                    categoria,
                    marca,
                    precio,
                    estado
            );

        } else {

            viewModel.guardarComponente(
                    id,
                    nombre,
                    categoria,
                    marca,
                    precio,
                    estado
            );
        }
    }

    // MOSTRAR COMPONENTE

    private void mostrarComponente(Componente componente) {

        etId.setText(componente.getId());

        etNombre.setText(componente.getNombre());

        etMarca.setText(componente.getMarca());

        etPrecio.setText(
                String.valueOf(componente.getPrecio())
        );

        int posicion = adapter.getPosition(
                componente.getCategoria()
        );

        if (posicion >= 0) {

            spCategoria.setSelection(posicion);
        }

        if ("Comprado".equals(componente.getEstado())) {

            rgEstado.check(R.id.rbComprado);

        } else {

            rgEstado.check(R.id.rbPendiente);
        }
    }

    // CONFIRMAR ELIMINACIÓN

    private void confirmarEliminar() {

        String id = etId.getText().toString().trim();

        if (id.isEmpty()) {

            etId.setError("Ingrese un identificador");

            return;
        }

        new AlertDialog.Builder(this)

                .setTitle("Eliminar componente")

                .setMessage(
                        "¿Está seguro de eliminar el componente " + id + "?"
                )

                .setPositiveButton("Eliminar", (dialog, which) -> {

                    viewModel.eliminarComponente(id);
                })

                .setNegativeButton("Cancelar", null)

                .show();
    }

    // LIMPIAR CAMPOS

    private void limpiarCampos() {

        etNombre.setText("");
        etMarca.setText("");
        etPrecio.setText("");

        spCategoria.setSelection(0);

        rgEstado.check(R.id.rbPendiente);
    }
}
