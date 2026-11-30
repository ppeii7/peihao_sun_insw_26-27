package com.uem;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.uem.control.OrderController;
import com.uem.model.Order;
import com.uem.model.OrderRepository;
import com.uem.view.OrderView;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {

        log.info("Iniciando la aplicación y cargando pedidos desde el repositorio...");

        OrderRepository repository = new OrderRepository();
        List<Order> orders = repository.cargarPedidos();

        log.info("Pedidos cargados correctamente. Total: {}", orders.size());

        OrderView view = new OrderView();
        OrderController control = new OrderController(view, orders, repository);
    }
}
