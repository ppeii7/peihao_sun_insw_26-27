package com.uem.view;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import com.uem.model.Article;

public class NewOrderDialog extends JDialog {

    private JTextField idField = new JTextField(10);
    private JTextField nombreArtField = new JTextField(10);
    private JTextField cantField = new JTextField(5);
    private JTextField precioField = new JTextField(6);
    private JTextField descField = new JTextField(5);

    private JButton addArticleBtn = new JButton("Añadir Artículo");
    private JButton saveOrderBtn = new JButton("Guardar Pedido");
    private JTextArea previewArea = new JTextArea(6, 35);

    private List<Article> articulosTemporales = new ArrayList<>();
    private boolean guardadoConfirmado = false;

    public NewOrderDialog(JFrame parent) {
        super(parent, "Crear Nuevo Pedido", true); // true = ventana modal
        setLayout(new FlowLayout());
        setSize(430, 320);
        setLocationRelativeTo(parent);

        add(new JLabel("ID del Pedido:"));
        add(idField);

        add(new JLabel("Artículo:"));
        add(nombreArtField);
        add(new JLabel("Cant:"));
        add(cantField);
        add(new JLabel("Precio (€):"));
        add(precioField);
        add(new JLabel("Desc (%):"));
        add(descField);

        add(addArticleBtn);
        previewArea.setEditable(false);
        add(new JScrollPane(previewArea));
        add(saveOrderBtn);

        // Acción interna para ir sumando artículos al pedido
        addArticleBtn.addActionListener(e -> {
            try {
                String nombre = nombreArtField.getText().trim();
                int cant = Integer.parseInt(cantField.getText().trim());
                double precio = Double.parseDouble(precioField.getText().trim());
                double desc = Double.parseDouble(descField.getText().trim());

                if (nombre.isEmpty() || cant <= 0 || precio < 0 || desc < 0 || desc > 100) {
                    JOptionPane.showMessageDialog(this, "Revisa los datos del artículo.");
                    return;
                }

                Article art = new Article(nombre, cant, precio, desc);
                articulosTemporales.add(art);
                previewArea.append(art.toString(1.0) + "\n");

                // Limpiar campos del artículo
                nombreArtField.setText("");
                cantField.setText("");
                precioField.setText("");
                descField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Cantidad, precio y descuento deben ser números.");
            }
        });
    }

    public String getOrderId() { return idField.getText().trim(); }
    public List<Article> getArticulos() { return articulosTemporales; }
    public JButton getSaveOrderBtn() { return saveOrderBtn; }
    public void setGuardadoConfirmado(boolean val) { this.guardadoConfirmado = val; }
    public boolean isGuardadoConfirmado() { return guardadoConfirmado; }
}

