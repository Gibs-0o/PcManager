
package com.pm.pcmanager.ui;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pm.pcmanager.R;
import com.google.firebase.auth.FirebaseAuth;

public class RegistroActivity extends AppCompatActivity {

    private EditText etCorreoRegistro;
    private EditText etPasswordRegistro;
    private EditText etConfirmarPassword;

    private Button btnCrearCuenta;
    private Button btnVolverLogin;

    private ImageButton btnVolver;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_registro);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.registroRoot), (v, insets) -> {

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

        // Firebase Authentication

        auth = FirebaseAuth.getInstance();

        // Conectar elementos del diseño

        etCorreoRegistro = findViewById(R.id.etCorreoRegistro);

        etPasswordRegistro = findViewById(R.id.etPasswordRegistro);

        etConfirmarPassword = findViewById(R.id.etConfirmarPassword);

        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);

        btnVolverLogin = findViewById(R.id.btnVolverLogin);

        btnVolver = findViewById(R.id.btnVolver);

        // Botones

        btnVolver.setOnClickListener(v -> finish());

        btnVolverLogin.setOnClickListener(v -> finish());

        btnCrearCuenta.setOnClickListener(v -> registrarUsuario());
    }

    // Registrar usuario

    private void registrarUsuario() {

        String correo = etCorreoRegistro.getText().toString().trim();

        String password = etPasswordRegistro.getText().toString();

        String confirmar = etConfirmarPassword.getText().toString();

        // Validar campos vacíos

        if (correo.isEmpty() || password.isEmpty()
                || confirmar.isEmpty()) {

            Toast.makeText(this,
                    "Complete todos los campos",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Validar correo

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {

            etCorreoRegistro.setError("Ingrese un correo válido");

            return;
        }

        // Validar contraseña

        if (password.length() < 8) {

            etPasswordRegistro.setError("Mínimo 8 caracteres");

            return;
        }

        // Confirmar contraseña

        if (!password.equals(confirmar)) {

            etConfirmarPassword.setError("Las contraseñas no coinciden");

            return;
        }

        btnCrearCuenta.setEnabled(false);
        btnVolverLogin.setEnabled(false);
        btnVolver.setEnabled(false);

        // Crear cuenta en Firebase

        auth.createUserWithEmailAndPassword(correo, password)
                .addOnCompleteListener(this, task -> {

                    btnCrearCuenta.setEnabled(true);
                    btnVolverLogin.setEnabled(true);
                    btnVolver.setEnabled(true);

                    if (task.isSuccessful()) {

                        auth.signOut();

                        Toast.makeText(this,
                                "Cuenta creada correctamente",
                                Toast.LENGTH_SHORT).show();

                        finish();

                    } else {

                        Toast.makeText(this,
                                "No se pudo crear la cuenta. Revise sus datos y conexión",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
