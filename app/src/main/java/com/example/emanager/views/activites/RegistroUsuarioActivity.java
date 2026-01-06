package com.example.emanager.views.activites;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.Volley;
import com.example.emanager.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.regex.Pattern;

public class RegistroUsuarioActivity extends AppCompatActivity implements View.OnClickListener {

    private EditText etNombre, etEmail, etPassword, etConfirmPassword;
    private Button btnRegistrar, btnIrALogin;
    private ProgressBar progressBarRegistro;

    // Expresión regular para validar email
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$",
            Pattern.CASE_INSENSITIVE);

    // Expresión regular para validar contraseña
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[A-Z])(?=.*\\d).{6,}$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.registro_usuario);

        // Inicializar vistas
        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        btnIrALogin = findViewById(R.id.btnALogin);
        progressBarRegistro = findViewById(R.id.progressBarRegistro);

        // Configurar listeners
        btnRegistrar.setOnClickListener(this);
        btnIrALogin.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.btnRegistrar) {
            registrarUsuario();
        } else if (view.getId() == R.id.btnALogin) {
            irALogin();
        }
    }

    private void registrarUsuario() {
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (!validarCampos(nombre, email, password, confirmPassword)) {
            return;
        }

        mostrarProgreso(true);
        Response.Listener<String> responseListener = response -> {
            mostrarProgreso(false);
            try {
                JSONObject jsonResponse = new JSONObject(response);
                if (jsonResponse.getBoolean("success")) {
                    // Registro exitoso
                    guardarUsuario(nombre, email);
                    Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show();
                    redirigirAMainActivity();
                } else {
                    String error = jsonResponse.optString("error", "Error desconocido");
                    mostrarErrorRegistro(error);
                }
            } catch (JSONException e) {
                mostrarProgreso(false);
                Toast.makeText(this, "Error al procesar la respuesta", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        };

        Response.ErrorListener errorListener = error -> {
            mostrarProgreso(false);
            Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show();
            error.printStackTrace();
        };

        RegisterRequest registerRequest = new RegisterRequest(
                nombre, email, password, responseListener, errorListener
        );

        registerRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,
                DefaultRetryPolicy.DEFAULT_MAX_RETRIES,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        Volley.newRequestQueue(this).add(registerRequest);
    }

    private void mostrarErrorRegistro(String mensaje) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage(mensaje)
                .setNegativeButton("Reintentar", null)
                .create()
                .show();
    }

    private boolean validarCampos(String nombre, String email, String password, String confirmPassword) {
        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!isValidEmail(email)) {
            etEmail.setError("Formato de correo inválido");
            return false;
        }

        if (!isValidPassword(password)) {
            etPassword.setError("La contraseña debe tener al menos 6 caracteres, 1 mayúscula y 1 número");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Las contraseñas no coinciden");
            return false;
        }

        return true;
    }

    private void guardarUsuario(String nombre, String email) {
        getSharedPreferences("prefs", MODE_PRIVATE)
                .edit()
                .putBoolean("usuarioRegistrado", true)
                .putString("nombreUsuario", nombre)
                .putString("userEmail", email)
                .apply();
    }

    private void redirigirAMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void irALogin() {
        startActivity(new Intent(this, Login.class));
        finish();
    }

    private void mostrarProgreso(boolean mostrar) {
        progressBarRegistro.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        btnRegistrar.setEnabled(!mostrar);
        btnIrALogin.setEnabled(!mostrar);
    }

    private boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return PASSWORD_PATTERN.matcher(password).matches();
    }

}