package com.uem.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import com.uem.model.Article;
import com.uem.model.Order;

public class EditOrderDialog extends JDialog {

    private List<JTextField> cantFields = new ArrayList<>();
    private List<JTextField> descFields = new ArrayList<>();
    private JButton saveChangesBtn = new JButton("Guardar Cambios");
    private Order order;

    public EditOrderDialog(JFrame parent, Order order) {
        super(parent, "Editar Pedido: " + order.getId(), true);
        this.order = order;

        setLayout(new BorderLayout(10, 10));
        setSize(480, 320);
        setLocationRelativeTo(parent);

        List<Article> articulos = order.getArticulos();

        // Panel central con filas dinámicas (1 fila por artículo + cabecera)
        JPanel gridPanel = new JPanel(new GridLayout(articulos.size() + 1, 3, 10, 10));
        gridPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Cabecera de columnas
        gridPanel.add(new JLabel("Artículo (Solo lectura)", SwingConstants.LEFT));
        gridPanel.add(new JLabel("Cantidad", SwingConstants.CENTER));
        gridPanel.add(new JLabel("Descuento (%)", SwingConstants.CENTER));

        // Rellenamos una fila por cada artículo del pedido
        for (Article art : articulos) {
            JLabel nameLabel = new JLabel(art.getNombre());
            JTextField cantField = new JTextField(String.valueOf(art.getCant()));
            JTextField descField = new JTextField(String.valueOf(art.getDescuento()));

            cantFields.add(cantField);
            descFields.add(descField);

            gridPanel.add(nameLabel);
            gridPanel.add(cantField);
            gridPanel.add(descField);
        }

        add(new JScrollPane(gridPanel), BorderLayout.CENTER);

        // Panel inferior con botón de guardar
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(saveChangesBtn);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    public JButton getSaveChangesBtn() {
        return saveChangesBtn;
    }

    // Valida los números y actualiza directamente los objetos Article del pedido
    public boolean aplicarCambios() {
        List<Article> articulos = order.getArticulos();
        try {
            // 1. Primero validamos que todos los campos tengan números válidos
            int[] nuevasCantidades = new int[articulos.size()];
            double[] nuevosDescuentos = new double[articulos.size()];

            for (int i = 0; i < articulos.size(); i++) {
                int cant = Integer.parseInt(cantFields.get(i).getText().trim());
                double desc = Double.parseDouble(descFields.get(i).getText().trim());

                if (cant <= 0 || desc < 0 || desc > 100) {
                    JOptionPane.showMessageDialog(this, "La cantidad debe ser > 0 y el descuento entre 0 y 100.");
                    return false;
                }
                nuevasCantidades[i] = cant;
                nuevosDescuentos[i] = desc;
            }

            // 2. Si todo es válido, aplicamos los cambios a cada artículo
            for (int i = 0; i < articulos.size(); i++) {
                articulos.get(i).setCant(nuevasCantidades[i]);
                articulos.get(i).setDescuento(nuevosDescuentos[i]);
            }
            return true;

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor, introduce valores numéricos válidos.");
            return false;
        }
    }
}
