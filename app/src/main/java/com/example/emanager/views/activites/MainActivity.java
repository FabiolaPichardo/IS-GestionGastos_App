package com.example.emanager.views.activites;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import com.example.emanager.utils.Constants;
import com.example.emanager.viewmodels.MainViewModel;
import com.example.emanager.R;
import com.example.emanager.databinding.ActivityMainBinding;
import com.example.emanager.views.fragments.StatsFragment;
import com.example.emanager.views.fragments.TransactionsFragment;
import com.google.android.material.navigation.NavigationBarView;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;
    Calendar calendar;
    public MainViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Verificar autenticación antes de mostrar la pantalla principal
        if (!estaAutenticado()) {
            redirigirALogin();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        inicializarComponentes();
        configurarToolbar();
        configurarNavegacion();
        cargarFragmentoInicial();
    }

    private boolean estaAutenticado() {
        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        return prefs.getBoolean("usuarioRegistrado", false);
    }

    private void redirigirALogin() {
        startActivity(new Intent(this, Login.class));
        finish();
    }

    private void inicializarComponentes() {
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        calendar = Calendar.getInstance();
        Constants.setCategories();
    }

    private void configurarToolbar() {
        setSupportActionBar(binding.toolBar);

        SharedPreferences prefs = getSharedPreferences("prefs", MODE_PRIVATE);
        String nombreUsuario = prefs.getString("nombreUsuario", "Usuario");
        String userEmail = prefs.getString("userEmail", "");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bienvenido, " + nombreUsuario);
            getSupportActionBar().setSubtitle(userEmail);
        }
    }

    private void configurarNavegacion() {
        binding.bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

                if (item.getItemId() == R.id.transactions) {
                    transaction.replace(R.id.content, new TransactionsFragment());
                } else if (item.getItemId() == R.id.stats) {
                    transaction.replace(R.id.content, new StatsFragment());
                }

                transaction.commit();
                return true;
            }
        });
    }

    private void cargarFragmentoInicial() {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.content, new TransactionsFragment());
        transaction.commit();
    }

    public void getTransactions() {
        viewModel.getTransactions(calendar);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.top_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            cerrarSesion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void cerrarSesion() {
        // Limpiar preferencias de usuario
        getSharedPreferences("prefs", MODE_PRIVATE)
                .edit()
                .clear()
                .apply();

        // Redirigir a LoginActivity
        startActivity(new Intent(this, Login.class));
        finish();
    }
}