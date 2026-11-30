package com.uem.view;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import com.uem.model.Order;

public class OrderView extends JFrame {
    private JTextField searchField = new JTextField(12);
    private JButton searchButton = new JButton("Search");
    private JTextArea resultArea = new JTextArea();
    private JLabel label = new JLabel("Order ID:");
    private String[] monedas = {"EUR (€)", "USD ($)"};
    private JComboBox<String> comboMonedas = new JComboBox<>(monedas);
    private JTextArea idListArea = new JTextArea(20, 15);
    private JButton newOrderButton = new JButton("Nuevo Pedido");
    private JButton deleteButton = new JButton("Borrar Pedido");
    private JButton editButton = new JButton("Editar Pedido");


    public OrderView() {
        setTitle("Order Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Pantalla completa al abrir
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800, 500));

        // Icono de la aplicación
        if (getClass().getResource("/pedido.png") != null) {
            ImageIcon imageIcon = new ImageIcon(getClass().getResource("/pedido.png"));
            setIconImage(imageIcon.getImage());
        }

        // Panel principal con márgenes limpios y BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(mainPanel);

        // --- ARRIBA: Barra de búsqueda y acciones ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.add(label);
        topPanel.add(searchField);
        topPanel.add(searchButton);
        topPanel.add(Box.createHorizontalStrut(15));
        topPanel.add(comboMonedas);
        topPanel.add(Box.createHorizontalStrut(15));
        topPanel.add(newOrderButton);
        topPanel.add(deleteButton);
        topPanel.add(editButton);


        mainPanel.add(topPanel, BorderLayout.NORTH);

        // --- IZQUIERDA: Lista de pedidos disponibles ---
        idListArea.setEditable(false);
        idListArea.setMargin(new Insets(10, 10, 10, 10));
        JScrollPane leftScroll = new JScrollPane(idListArea);
        leftScroll.setBorder(new TitledBorder("Pedidos disponibles"));
        leftScroll.setPreferredSize(new Dimension(220, 0));
        mainPanel.add(leftScroll, BorderLayout.WEST);

        // --- CENTRO: Detalle del pedido ---
        resultArea.setEditable(false);
        resultArea.setMargin(new Insets(15, 15, 15, 15));
        JScrollPane centerScroll = new JScrollPane(resultArea);
        centerScroll.setBorder(new TitledBorder("Detalle del pedido"));
        mainPanel.add(centerScroll, BorderLayout.CENTER);

        setVisible(true);
    }

    public String getSearchId() {
        return searchField.getText().trim();
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public void displayOrder(Order order, double rate, double euroDolarChange, String moneda) {
        if (order == null) {
            resultArea.setText("Pedido no encontrado");
        } else {
            if (moneda.contains("EUR")) {
                resultArea.setText("Order: " + order.getId() +
                    "\n" + order.toString(euroDolarChange) +
                    "\nPrecios(" + moneda + "): " +
                    "\nTotal bruto sin tasa: " + String.format("%.2f", order.getGrossTotal()) +
                    "\nTotal descontado: " + String.format("%.2f", order.getDiscountedTotal()) +
                    "\nTasa aplicada: " + rate +
                    "\nTotal bruto con tasa aplicada: " + String.format("%.2f", order.getGrossTotalRate(rate)) +
                    "\nTotal con tasa: " + String.format("%.2f", order.getDiscountedTotalRate(rate)));

            } else if (moneda.contains("USD")) {
                resultArea.setText("Order: " + order.getId() +
                    "\n" + order.toString(euroDolarChange) +
                    "\nPrecios(" + moneda + "): " +
                    "\nTotal bruto sin tasa: " + String.format("%.2f", order.getGrossTotal() * euroDolarChange) +
                    "\nTotal descontado: " + String.format("%.2f", order.getDiscountedTotal() * euroDolarChange) +
                    "\nTasa aplicada: " + rate +
                    "\nTotal bruto con tasa aplicada: " + String.format("%.2f", order.getGrossTotalRate(rate) * euroDolarChange) +
                    "\nTotal con tasa: " + String.format("%.2f", order.getDiscountedTotalRate(rate) * euroDolarChange));
            }
        }
    }

    public JComboBox<String> getComboMonedas() {
        return comboMonedas;
    }

    public void setOrders(List<Order> orders) {
        StringBuilder textoIds = new StringBuilder();
        for (int i = 0; i < orders.size(); i++) {
            textoIds.append(orders.get(i).getId()).append("\n");
        }
        idListArea.setText(textoIds.toString());
    }

    public JButton getNewOrderButton() {
        return newOrderButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public void limpiarDetalle() {
        resultArea.setText("");
        searchField.setText("");
    }

    public JButton getEditButton() {
        return editButton;
    }
}
