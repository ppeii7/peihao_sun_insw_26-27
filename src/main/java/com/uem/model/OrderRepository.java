package com.uem.model;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

public class OrderRepository {

    private static final String EXTERNAL_FILE = "orders.json";
    private final Gson gson;

    public OrderRepository() {
        // setPrettyPrinting() hace que el JSON se guarde bonito y ordenado en líneas
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public List<Order> cargarPedidos() {
        File archivoExterno = new File(EXTERNAL_FILE);

        // Si es la primera vez que se ejecuta y no existe fuera, lo copiamos desde el JAR
        if (!archivoExterno.exists()) {
            try (InputStream is = getClass().getResourceAsStream("/orders.json")) {
                if (is != null) {
                    Files.copy(is, archivoExterno.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                System.err.println("Error al inicializar orders.json externo: " + e.getMessage());
            }
        }

        // Leemos siempre desde el archivo externo editable
        try (Reader reader = new InputStreamReader(new FileInputStream(archivoExterno), StandardCharsets.UTF_8)) {
            Type tipoLista = new TypeToken<List<Order>>() {}.getType();
            List<Order> lista = gson.fromJson(reader, tipoLista);
            return lista != null ? lista : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("Error al leer orders.json: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void guardarPedidos(List<Order> orders) {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(EXTERNAL_FILE), StandardCharsets.UTF_8)) {
            gson.toJson(orders, writer);
        } catch (IOException e) {
            System.err.println("Error al guardar en orders.json: " + e.getMessage());
        }
    }
}
