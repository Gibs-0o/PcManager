
package com.pm.pcmanager.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pm.pcmanager.MainActivity;
import com.pm.pcmanager.R;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;

    private Button btnLogin;
    private Button btnRegistro;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.loginRoot), (v, insets) -> {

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

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnRegistro = findViewById(R.id.btnRegistro);

        // Botones

        btnLogin.setOnClickListener(v -> iniciarSesion());

        btnRegistro.setOnClickListener(v -> abrirRegistro());
    }

    // Comprobar si existe una sesión activa

    @Override
    protected void onStart() {

        super.onStart();

        if (auth.getCurrentUser() != null) {

            abrirInicio();
        }
    }

    // Iniciar sesión

    private void iniciarSesion() {

        String correo = etEmail.getText().toString().trim();

        String password = etPassword.getText().toString();

        // Validar campos

        if (correo.isEmpty() || password.isEmpty()) {

            Toast.makeText(this,
                    "Complete todos los campos",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {

            etEmail.setError("Ingrese un correo válido");

            return;
        }

        btnLogin.setEnabled(false);
        btnRegistro.setEnabled(false);

        // Iniciar sesión con Firebase

        auth.signInWithEmailAndPassword(correo, password)
                .addOnCompleteListener(this, task -> {

                    btnLogin.setEnabled(true);
                    btnRegistro.setEnabled(true);

                    if (task.isSuccessful()) {

                        Toast.makeText(this,
                                "Sesión iniciada correctamente",
                                Toast.LENGTH_SHORT).show();

                        abrirInicio();

                    } else {

                        Toast.makeText(this,
                                "No se pudo iniciar sesión. Revise sus datos y conexión",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Abrir pantalla principal

    private void abrirInicio() {

        Intent intent = new Intent(
                LoginActivity.this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }

    // Abrir pantalla de registro

    private void abrirRegistro() {

        Intent intent = new Intent(
                LoginActivity.this,
                RegistroActivity.class
        );

        startActivity(intent);
    }
}
