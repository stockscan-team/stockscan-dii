package com.stockscan.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.stockscan.view.components.ComponenteExportacionStockScan;
import com.stockscan.view.events.StockScanEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import net.sf.jasperreports.engine.JRException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 *
 * @author Elena Sáez Lascurain
 */
public class ExportacionControllerTest {

    public static class Fila {

        private final String codigo;
        private final String nombre;
        private final String categoria;
        private final String ubicacion;
        private final Integer stock;
        private final Integer minimo;

        public Fila(String codigo, String nombre, String categoria,
                String ubicacion, Integer stock, Integer minimo) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.categoria = categoria;
            this.ubicacion = ubicacion;
            this.stock = stock;
            this.minimo = minimo;
        }

        public String getCodigo() {
            return codigo;
        }

        public String getNombre() {
            return nombre;
        }

        public String getCategoria() {
            return categoria;
        }

        public String getUbicacion() {
            return ubicacion;
        }

        public Integer getStock() {
            return stock;
        }

        public Integer getMinimo() {
            return minimo;
        }
    }

    private static final String PLANTILLA = "informes/stock_reposicion.jrxml";

    private File carpeta;
    private ExportacionController controlador;

    @BeforeEach
    public void preparar() throws IOException, JRException {
        carpeta = Files.createTempDirectory("stockscan_export").toFile();
        List<Fila> datos = new ArrayList<>();
        datos.add(new Fila("ART-001", "Tornillo M8", "Ferretería", "PAS-01-EST-01", 240, 100));
        datos.add(new Fila("ART-002", "Tuerca M8", "Ferretería", "PAS-01-EST-02", 18, 20));
        datos.add(new Fila("ART-003", "Arandela 8 mm", "Ferretería", "PAS-01-EST-03", 0, 50));
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("GENERADO_POR", "Prueba");
        parametros.put("FECHA", new Date());
        controlador = new ExportacionController(PLANTILLA, carpeta, datos, parametros);
    }

    private StockScanEvent evento(String codigo) {
        return new StockScanEvent(this, codigo, "prueba");
    }

    @Test
    public void exportarPdfCreaUnFicheroPdfValido() throws IOException {
        controlador.alNotificarAccion(evento("EXPORTAR-PDF"));
        File fichero = controlador.getUltimoFichero();
        assertNotNull(fichero);
        assertTrue(fichero.getName().endsWith(".pdf"));
        assertTrue(fichero.length() > 0);
        byte[] inicio = Files.readAllBytes(fichero.toPath());
        assertEquals("%PDF", new String(inicio, 0, 4, StandardCharsets.US_ASCII));
        assertNull(controlador.getUltimoError());
    }

    @Test
    public void exportarXlsxCreaUnLibroDeExcelValido() throws IOException {
        controlador.alNotificarAccion(evento("EXPORTAR-XLSX"));
        File fichero = controlador.getUltimoFichero();
        assertNotNull(fichero);
        assertTrue(fichero.getName().endsWith(".xlsx"));
        byte[] inicio = Files.readAllBytes(fichero.toPath());
        assertEquals("PK", new String(inicio, 0, 2, StandardCharsets.US_ASCII));
    }

    @Test
    public void exportarCsvContieneLosDatosDelInforme() throws IOException {
        controlador.alNotificarAccion(evento("EXPORTAR-CSV"));
        File fichero = controlador.getUltimoFichero();
        assertNotNull(fichero);
        assertTrue(fichero.getName().endsWith(".csv"));
        String texto = new String(Files.readAllBytes(fichero.toPath()), StandardCharsets.UTF_8);
        assertTrue(texto.contains("ART-001"));
        assertTrue(texto.contains("Stock bajo"));
        assertTrue(texto.contains("Sin stock"));
    }

    @Test
    public void elCsvDeVariasPaginasTieneUnaSolaCabeceraYNoIncluyePiesDePagina() throws IOException, JRException {
        List<Fila> muchos = new ArrayList<>();
        for (int i = 1; i <= 40; i++) {
            muchos.add(new Fila("ART-" + i, "Producto " + i, "Varios", "PAS-01-EST-01", i, 10));
        }
        ExportacionController largo = new ExportacionController(
                PLANTILLA, carpeta, muchos, new HashMap<String, Object>());
        largo.alNotificarAccion(evento("EXPORTAR-CSV"));
        List<String> lineas = Files.readAllLines(largo.getUltimoFichero().toPath(), StandardCharsets.UTF_8);
        int cabeceras = 0;
        int pies = 0;
        for (String linea : lineas) {
            if (linea.startsWith("Código")) {
                cabeceras++;
            }
            if (linea.contains("Página")) {
                pies++;
            }
        }
        assertEquals(1, cabeceras);
        assertEquals(0, pies);
    }

    @Test
    public void unCodigoQueNoEsDeExportacionSeIgnora() {
        controlador.alNotificarAccion(evento("ART-01"));
        assertNull(controlador.getUltimoFichero());
        assertNull(controlador.getUltimoError());
        assertEquals(0, carpeta.list().length);
    }

    @Test
    public void unFormatoDesconocidoNoCreaFicheroYGuardaElError() {
        controlador.alNotificarAccion(evento("EXPORTAR-DOC"));
        assertNull(controlador.getUltimoFichero());
        assertNotNull(controlador.getUltimoError());
        assertEquals(0, carpeta.list().length);
    }

    @Test
    public void siLaCarpetaNoExisteNoLanzaExcepcionYGuardaElError() throws JRException {
        File inexistente = new File(carpeta, "no_existe/otra");
        ExportacionController otro = new ExportacionController(
                PLANTILLA, inexistente, new ArrayList<Fila>(), new HashMap<String, Object>());
        otro.alNotificarAccion(evento("EXPORTAR-PDF"));
        assertNotNull(otro.getUltimoError());
    }

    @Test
    public void unaNuevaExportacionCorrectaLimpiaElErrorAnterior() {
        controlador.alNotificarAccion(evento("EXPORTAR-DOC"));
        assertNotNull(controlador.getUltimoError());
        controlador.alNotificarAccion(evento("EXPORTAR-PDF"));
        assertNull(controlador.getUltimoError());
        assertNotNull(controlador.getUltimoFichero());
    }

    @Test
    public void elBotonDelComponenteGeneraElFicheroDelFormatoElegido() {
        ComponenteExportacionStockScan componente = new ComponenteExportacionStockScan();
        componente.addStockScanListener(controlador);
        JComboBox<?> formatos = (JComboBox<?>) componente.getComponent(1);
        JButton boton = (JButton) componente.getComponent(2);

        formatos.setSelectedIndex(2);
        boton.doClick();

        assertNotNull(controlador.getUltimoFichero());
        assertTrue(controlador.getUltimoFichero().getName().endsWith(".csv"));
        assertTrue(controlador.getUltimoFichero().exists());
    }
}
