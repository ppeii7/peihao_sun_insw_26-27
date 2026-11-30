package com.uem.control;

import java.util.List;
import javax.swing.JOptionPane;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.uem.model.Order;
import com.uem.model.Searcher;
import com.uem.view.OrderView;
import com.uem.model.ExchangeRateService;
import com.uem.model.OrderRepository;
import com.uem.view.NewOrderDialog;
import com.uem.view.EditOrderDialog;

public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    //Atributo de clase OrderView
    private OrderView view;
    //Lista de orders
    private List<Order> orders;
    //Atributo de clase Searcher
    private Searcher searcher;
    private Order orderEncontrada;
    private String monedaSeleccionada;
    private double euroDolarChange;
    private OrderRepository repository;


    private ExchangeRateService exchangeRateService;

    public OrderController(OrderView view, List<Order> orders, OrderRepository repository) {
    // Initialize attributes
    this.view = view;
    this.orders = orders;
    this.repository = repository; // <-- Guardas el repositorio
    this.searcher = new Searcher();
    this.exchangeRateService = new ExchangeRateService();
    this.monedaSeleccionada = "EUR (€)";

    // Listeners existentes...
    view.getSearchButton().addActionListener(e -> searchOrder());

    view.getComboMonedas().addActionListener(e -> {
        this.monedaSeleccionada = (String) view.getComboMonedas().getSelectedItem();
        actualizarPantalla();
    });

    // Pintar la lista de IDs nada más abrir la app
    view.setOrders(orders);

    view.getDeleteButton().addActionListener(e -> borrarPedidoActual());
    view.getNewOrderButton().addActionListener(e -> abrirFormularioNuevoPedido());
    view.getEditButton().addActionListener(e -> abrirFormularioEditarPedido());

}


    private void searchOrder() {
        String id = view.getSearchId();
        orderEncontrada = searcher.searchOrderById(id, orders);
        euroDolarChange = exchangeRateService.obtenerCambioEuroDolar();
        System.out.print(euroDolarChange);
        actualizarPantalla();
    }

    public void actualizarPantalla(){
        if(monedaSeleccionada.contains("EUR")){
            view.displayOrder(orderEncontrada, 0.21,1.0, monedaSeleccionada);
        }else if(monedaSeleccionada.contains("USD")){
            view.displayOrder(orderEncontrada, 0.21, euroDolarChange,monedaSeleccionada);
        }
    }

    private void abrirFormularioNuevoPedido() {
    NewOrderDialog dialog = new NewOrderDialog(view);

    dialog.getSaveOrderBtn().addActionListener(ev -> {
        String nuevoId = dialog.getOrderId();

        // 1. Validar que no esté vacío y que el ID sea ÚNICO
        if (nuevoId.isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "El ID del pedido no puede estar vacío.");
            return;
        }
        if (searcher.searchOrderById(nuevoId, orders) != null) {
            JOptionPane.showMessageDialog(dialog, "Error: Ya existe un pedido con el ID '" + nuevoId + "'.");
            return;
        }
        if (dialog.getArticulos().isEmpty()) {
            JOptionPane.showMessageDialog(dialog, "Debes añadir al menos un artículo al pedido.");
            return;
        }

        // 2. Crear, guardar en memoria, sobrescribir JSON y refrescar pantalla
        Order nuevoPedido = new Order(nuevoId, dialog.getArticulos());
        this.orders.add(nuevoPedido);
        this.repository.guardarPedidos(this.orders);
        this.view.setOrders(this.orders);

        dialog.dispose(); // Cierra el formulario
        JOptionPane.showMessageDialog(view, "Pedido guardado correctamente.");
    });

    dialog.setVisible(true);
}

private void borrarPedidoActual() {
    // 1. Comprobamos que haya un pedido buscado y cargado en pantalla
    if (this.orderEncontrada == null) {
        JOptionPane.showMessageDialog(view, "Primero busca y selecciona el pedido que deseas borrar.");
        return;
    }

    // 2. Pedimos confirmación para evitar borrados accidentales
    int confirmacion = JOptionPane.showConfirmDialog(
            view,
            "¿Seguro que quieres eliminar el pedido '" + this.orderEncontrada.getId() + "'?",
            "Confirmar borrado",
            JOptionPane.YES_NO_OPTION
    );

    if (confirmacion == JOptionPane.YES_OPTION) {
        // 3. Eliminamos de la lista en memoria y sobrescribimos el archivo orders.json
        this.orders.remove(this.orderEncontrada);
        this.repository.guardarPedidos(this.orders);

        // 4. Reseteamos la pantalla y actualizamos la lista de IDs disponibles
        this.orderEncontrada = null;
        this.view.limpiarDetalle();
        this.view.setOrders(this.orders);

        JOptionPane.showMessageDialog(view, "Pedido eliminado correctamente.");
    }
}

private void abrirFormularioEditarPedido() {
    // 1. Comprobamos que haya un pedido buscado en pantalla
    if (this.orderEncontrada == null) {
        JOptionPane.showMessageDialog(view, "Primero busca y selecciona el pedido que deseas editar.");
        return;
    }

    if (this.orderEncontrada.getArticulos() == null || this.orderEncontrada.getArticulos().isEmpty()) {
        JOptionPane.showMessageDialog(view, "Este pedido no tiene artículos para editar.");
        return;
    }

    EditOrderDialog dialog = new EditOrderDialog(view, this.orderEncontrada);

    // 2. Al guardar, aplicamos cambios en memoria, sobrescribimos JSON y refrescamos detalle
    dialog.getSaveChangesBtn().addActionListener(ev -> {
        if (dialog.aplicarCambios()) {
            this.repository.guardarPedidos(this.orders);
            actualizarPantalla();
            dialog.dispose();
            JOptionPane.showMessageDialog(view, "Pedido actualizado correctamente.");
        }
    });

    dialog.setVisible(true);
}



}

    
