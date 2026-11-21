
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pm.pcmanager.R;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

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


        // Cargar categorías

        ArrayAdapter<CharSequence> adapter =
                ArrayAdapter.createFromResource(
                        this,
                        R.array.categorias,
                        android.R.layout.simple_spinner_item
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spCategoria.setAdapter(adapter);


        // Recibir información de MainActivity

        String id = getIntent().getStringExtra("id");

        if (id != null) {

            etId.setText(id);

            etNombre.setText(
                    getIntent().getStringExtra("nombre")
            );

            etMarca.setText(
                    getIntent().getStringExtra("marca")
            );

            etPrecio.setText(
                    getIntent().getStringExtra("precio")
            );

            String categoria =
                    getIntent().getStringExtra("categoria");

            int posicion = adapter.getPosition(categoria);

            if (posicion >= 0) {

                spCategoria.setSelection(posicion);
            }

            String estado =
                    getIntent().getStringExtra("estado");

            if ("Comprado".equals(estado)) {

                rgEstado.check(R.id.rbComprado);

            } else {

                rgEstado.check(R.id.rbPendiente);
            }
        }


        // Botones temporales

        btnVolver.setOnClickListener(v -> finish());

        btnGuardar.setOnClickListener(v -> mostrarMensaje());

        btnBuscar.setOnClickListener(v -> mostrarMensaje());

        btnActualizar.setOnClickListener(v -> mostrarMensaje());

        btnEliminar.setOnClickListener(v -> mostrarMensaje());
    }

    private void mostrarMensaje() {

        Toast.makeText(
                this,
                R.string.mensaje_demo,
                Toast.LENGTH_SHORT
        ).show();
    }
}
