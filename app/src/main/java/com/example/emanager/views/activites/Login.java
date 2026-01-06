package com.example.emanager.views.activites;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.toolbox.Volley;
import com.example.emanager.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Pattern;

public class Login extends AppCompatActivity  {

    private EditText etNombre, etEmailLogin, etPasswordLogin;
    private Button btnLogin, btnIrARegistro;
    private ProgressBar progressBarLogin;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registro);  // Asegúrate que sea R.layout.login

        // Verificar si ya está autenticado
        if (estaAutenticado()) {
            redirigirAMainActivity();
            return;
        }

        // Inicializar vistas
        etEmailLogin = findViewById(R.id.etEmailLogin);
        etPasswordLogin = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnIrARegistro = findViewById(R.id.btnIrARegistro);
        progressBarLogin = findViewById(R.id.progressBarLogin);

        // Configurar listeners
        btnLogin.setOnClickListener(v -> {
            // Agregar log para depuración
            System.out.println("Botón de login clickeado");
            iniciarSesion();
        });

        btnIrARegistro.setOnClickListener(v -> irARegistro());
    }

    private boolean estaAutenticado() {
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        return prefs.getBoolean("usuarioRegistrado", false);
    }

    private void iniciarSesion() {
        String email = etEmailLogin.getText().toString().trim();
        String password = etPasswordLogin.getText().toString().trim();

        // Validación mejorada
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isValidEmail(email)) {
            etEmailLogin.setError("Formato de correo inválido");
            return;
        }

        if (!isValidPassword(password)) {
            etPasswordLogin.setError("La contraseña debe tener al menos 6 caracteres, 1 mayúscula y 1 número");
            return;
        }

        mostrarProgreso(true);

        // Configurar los listeners para la respuesta
        Response.Listener<String> responseListener = response -> {
            mostrarProgreso(false);
            try {
                JSONObject jsonResponse = new JSONObject(response);

                if (jsonResponse.getBoolean("success")) {
                    // Login exitoso
                    String nombreUsuario = jsonResponse.optString("nombre", "Usuario");
                    guardarSesionCompleta(email, nombreUsuario);
                    redirigirAMainActivity();
                } else {
                    // Error en el login
                    String error = jsonResponse.optString("error", "Credenciales incorrectas");
                    Toast.makeText(Login.this, error, Toast.LENGTH_SHORT).show();
                }
            } catch (JSONException e) {
                mostrarProgreso(false);
                Toast.makeText(Login.this, "Error al procesar la respuesta", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        };

        Response.ErrorListener errorListener = error -> {
            mostrarProgreso(false);
            Toast.makeText(Login.this, "Error de conexión: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            error.printStackTrace();
        };

        // Crear la petición de login
        LoginRequest loginRequest = new LoginRequest(
                email,
                password,
                responseListener,
                errorListener
        );

        // Configurar política de reintentos
        loginRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000, // timeout en ms
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        // Añadir la petición a la cola
        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(loginRequest);
    }

    // Método para guardar más información de la sesión
    private void guardarSesionCompleta(String email, String nombre) {
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("usuarioRegistrado", true);
        editor.putString("userEmail", email);
        editor.putString("nombreUsuario", nombre);
        editor.apply();
    }

    // Métodos de validación (deben estar en la clase Login)
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[A-Z])(?=.*\\d).{6,}$");






    private void guardarSesion(String email) {
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        prefs.edit()
                .putBoolean("usuarioRegistrado", true)
                .putString("userEmail", email)
                .apply();
    }

    private void redirigirAMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish(); // Evitar que el usuario pueda volver atrás
    }

    private void irARegistro() {
        startActivity(new Intent(this, RegistroUsuarioActivity.class));
        finish();
    }

    private void mostrarProgreso(boolean mostrar) {
        progressBarLogin.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        btnLogin.setEnabled(!mostrar);
        btnIrARegistro.setEnabled(!mostrar);
    }
    // Expresión regular para validar email (igual que en RegistroUsuarioActivity)


    private boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }
}