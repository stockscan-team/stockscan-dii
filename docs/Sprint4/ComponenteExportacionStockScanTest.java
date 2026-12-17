package com.stockscan.view.components;

import static org.junit.jupiter.api.Assertions.*;

import com.stockscan.view.events.StockScanEvent;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author Elena Sáez Lascurain
 */
public class ComponenteExportacionStockScanTest {

    private ComponenteExportacionStockScan componente;
    private JLabel etiqueta;
    private JComboBox<?> formatos;
    private JButton boton;
    private List<StockScanEvent> eventos;

    @BeforeEach
    public void preparar() {
        componente = new ComponenteExportacionStockScan();
        etiqueta = (JLabel) componente.getComponent(0);
        formatos = (JComboBox<?>) componente.getComponent(1);
        boton = (JButton) componente.getComponent(2);
        eventos = new ArrayList<>();
        componente.addStockScanListener(eventos::add);
    }

    @Test
    public void contieneEtiquetaSelectorDeFormatoYBoton() {
        assertEquals(3, componente.getComponentCount());
        assertEquals("Exportar informe:", etiqueta.getText());
        assertEquals("Exportar", boton.getText());
    }

    @Test
    public void ofreceLosTresFormatosEnOrden() {
        assertEquals(3, formatos.getItemCount());
        assertEquals("PDF", formatos.getItemAt(0));
        assertEquals("Excel (XLSX)", formatos.getItemAt(1));
        assertEquals("CSV", formatos.getItemAt(2));
    }

    @Test
    public void elFormatoPorDefectoEsPdf() {
        assertEquals("PDF", componente.getFormatoSeleccionado());
    }

    @Test
    public void exportarConPdfNotificaElCodigoPdf() {
        boton.doClick();
        assertEquals(1, eventos.size());
        assertEquals("EXPORTAR-PDF", eventos.get(0).getCodigo());
        assertEquals("Exportar informe en PDF", eventos.get(0).getMensaje());
    }

    @Test
    public void exportarConExcelNotificaElCodigoXlsx() {
        formatos.setSelectedIndex(1);
        boton.doClick();
        assertEquals("EXPORTAR-XLSX", eventos.get(0).getCodigo());
        assertEquals("Exportar informe en Excel (XLSX)", eventos.get(0).getMensaje());
    }

    @Test
    public void exportarConCsvNotificaElCodigoCsv() {
        formatos.setSelectedIndex(2);
        boton.doClick();
        assertEquals("EXPORTAR-CSV", eventos.get(0).getCodigo());
    }

    @Test
    public void cambiarElFormatoSinPulsarNoNotifica() {
        formatos.setSelectedIndex(1);
        formatos.setSelectedIndex(2);
        assertTrue(eventos.isEmpty());
    }

    @Test
    public void cadaClicNotificaUnaSolaVez() {
        boton.doClick();
        boton.doClick();
        assertEquals(2, eventos.size());
    }

    @Test
    public void elOrigenDelEventoEsElComponente() {
        boton.doClick();
        assertSame(componente, eventos.get(0).getSource());
    }

    @Test
    public void deshabilitadoNoNotificaYBloqueaTodosLosControles() {
        componente.setEnabled(false);
        assertFalse(etiqueta.isEnabled());
        assertFalse(formatos.isEnabled());
        assertFalse(boton.isEnabled());
        boton.doClick();
        assertTrue(eventos.isEmpty());
    }

    @Test
    public void alVolverAHabilitarSeRecuperaElComportamiento() {
        componente.setEnabled(false);
        componente.setEnabled(true);
        assertTrue(boton.isEnabled());
        boton.doClick();
        assertEquals(1, eventos.size());
    }

    @Test
    public void elBotonTieneAtajoDeTecladoYDescripcionAccesible() {
        assertEquals('E', boton.getMnemonic());
        assertNotNull(boton.getAccessibleContext().getAccessibleDescription());
        assertEquals("Formato de exportación", formatos.getAccessibleContext().getAccessibleName());
        assertSame(formatos, etiqueta.getLabelFor());
    }

    @Test
    public void sigueSiendoUnComponenteStockScan() {
        assertTrue(componente instanceof ComponenteStockScan);
        Component primero = componente.getComponent(0);
        assertNotNull(primero);
    }
}
