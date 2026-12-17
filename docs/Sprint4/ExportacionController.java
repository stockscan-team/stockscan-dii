package com.stockscan.controller;

import com.stockscan.view.events.StockScanEvent;
import com.stockscan.view.events.StockScanListener;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Map;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleWriterExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;

/**
 *
 * @author Elena Sáez Lascurain
 */
public class ExportacionController implements StockScanListener {

    private static final String PREFIJO = "EXPORTAR-";

    private final JasperReport informe;
    private final File carpetaSalida;
    private final Collection<?> datos;
    private final Map<String, Object> parametros;
    private File ultimoFichero;
    private String ultimoError;

    public ExportacionController(String rutaPlantilla, File carpetaSalida,
            Collection<?> datos, Map<String, Object> parametros) throws JRException {
        this.informe = JasperCompileManager.compileReport(rutaPlantilla);
        this.carpetaSalida = carpetaSalida;
        this.datos = datos;
        this.parametros = parametros;
    }

    @Override
    public void alNotificarAccion(StockScanEvent evento) {
        String codigo = evento.getCodigo();

        if (codigo == null || !codigo.startsWith(PREFIJO)) {
            return;
        }

        String formato = codigo.substring(PREFIJO.length());
        ultimoFichero = null;
        ultimoError = null;

        if (!carpetaSalida.isDirectory()) {
            ultimoError = "La carpeta de destino no existe: " + carpetaSalida.getPath();
            return;
        }

        try {
            exportar(formato);
        } catch (JRException e) {
            ultimoError = e.getMessage();
        }
    }

    private void exportar(String formato) throws JRException {
        JasperPrint impreso = JasperFillManager.fillReport(
                informe, parametros, new JRBeanCollectionDataSource(datos));

        String marca = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String base = new File(carpetaSalida, "informe_stock_" + marca).getPath();

        if (formato.equals("PDF")) {
            File destino = new File(base + ".pdf");
            JasperExportManager.exportReportToPdfFile(impreso, destino.getPath());
            ultimoFichero = destino;
        } else if (formato.equals("XLSX")) {
            File destino = new File(base + ".xlsx");
            JRXlsxExporter exportador = new JRXlsxExporter();
            SimpleXlsxReportConfiguration configuracion = new SimpleXlsxReportConfiguration();
            configuracion.setOnePagePerSheet(false);
            configuracion.setDetectCellType(true);
            configuracion.setRemoveEmptySpaceBetweenRows(true);
            exportador.setExporterInput(new SimpleExporterInput(impreso));
            exportador.setExporterOutput(new SimpleOutputStreamExporterOutput(destino));
            exportador.setConfiguration(configuracion);
            exportador.exportReport();
            ultimoFichero = destino;
        } else if (formato.equals("CSV")) {
            File destino = new File(base + ".csv");
            JRCsvExporter exportador = new JRCsvExporter();
            exportador.setExporterInput(new SimpleExporterInput(impreso));
            exportador.setExporterOutput(new SimpleWriterExporterOutput(destino));
            exportador.exportReport();
            ultimoFichero = destino;
        } else {
            ultimoError = "Formato no reconocido: " + formato;
        }
    }

    public File getUltimoFichero() {
        return ultimoFichero;
    }

    public String getUltimoError() {
        return ultimoError;
    }
}
