package com.stockscan.view.components;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;

/**
 *
 * @author Elena Sáez Lascurain
 */
public class ComponenteExportacionStockScan extends ComponenteStockScan {

    private static final String[] FORMATOS = {"PDF", "Excel (XLSX)", "CSV"};
    private static final String[] CODIGOS = {"EXPORTAR-PDF", "EXPORTAR-XLSX", "EXPORTAR-CSV"};

    private final JLabel etiqueta = new JLabel("Exportar informe:");
    private final JComboBox<String> formatos = new JComboBox<>(FORMATOS);
    private final JButton boton = new JButton("Exportar");

    public ComponenteExportacionStockScan() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));

        etiqueta.setLabelFor(formatos);
        etiqueta.setDisplayedMnemonic(KeyEvent.VK_F);

        formatos.getAccessibleContext().setAccessibleName("Formato de exportación");

        boton.setMnemonic(KeyEvent.VK_E);
        boton.setBackground(new Color(27, 79, 114));
        boton.setForeground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createEmptyBorder(6, 18, 6, 18));
        boton.getAccessibleContext().setAccessibleDescription(
                "Exporta el informe de stock en el formato elegido."
        );

        boton.addActionListener(evento -> {
            int posicion = formatos.getSelectedIndex();
            notificarObservadores(
                    CODIGOS[posicion],
                    "Exportar informe en " + FORMATOS[posicion]
            );
        });

        add(etiqueta);
        add(formatos);
        add(boton);
    }

    public String getFormatoSeleccionado() {
        return (String) formatos.getSelectedItem();
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);

        if (boton != null) {
            etiqueta.setEnabled(habilitado);
            formatos.setEnabled(habilitado);
            boton.setEnabled(habilitado);
            boton.setBackground(habilitado ? new Color(27, 79, 114) : new Color(226, 232, 240));
            boton.setForeground(habilitado ? Color.WHITE : Color.DARK_GRAY);
        }
    }
}
