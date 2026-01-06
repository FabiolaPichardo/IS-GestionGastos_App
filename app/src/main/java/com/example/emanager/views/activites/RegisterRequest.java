package com.example.emanager.views.activites;

import com.android.volley.Response;
import com.android.volley.toolbox.StringRequest;

import java.util.HashMap;
import java.util.Map;

public class RegisterRequest extends StringRequest {
    private static final String REGISTER_REQUEST_URL = "http://192.168.1.10/Register.php";
    private Map<String, String> params;
    private Response.ErrorListener errorListener;

    public RegisterRequest(String Nombre, String Correo, String Contra,
                           Response.Listener<String> listener,
                           Response.ErrorListener errorListener) {
        super(Method.POST, REGISTER_REQUEST_URL, listener, errorListener);
        params = new HashMap<>();
        params.put("Nombre", Nombre);
        params.put("Correo", Correo);
        params.put("Contraseña", Contra); // ← Asegúrate que coincida con el PHP
    }

    // Método para establecer el ErrorListener
    public void setErrorListener(Response.ErrorListener errorListener) {
        this.errorListener = errorListener;
    }

    @Override
    public Response.ErrorListener getErrorListener() {
        return errorListener != null ? errorListener : super.getErrorListener();
    }

    @Override
    public Map<String, String> getParams() {
        return params;
    }
}