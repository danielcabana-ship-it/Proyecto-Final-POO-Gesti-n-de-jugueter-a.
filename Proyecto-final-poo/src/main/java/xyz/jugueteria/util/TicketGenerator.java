package xyz.jugueteria.util;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.printing.PDFPageable;
import xyz.jugueteria.dao.ProductoDAO;
import xyz.jugueteria.models.DetalleVenta;
import xyz.jugueteria.models.Producto;
import xyz.jugueteria.models.Venta;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Date;
import java.util.List;

/**
 * Utility for generating toy store checkout vouchers in PDF format (80mm width)
 * and presenting them in a Swing preview JDialog using OpenPDF and PDFBox.
 */
public class TicketGenerator {
    // Datos de la tienda configurables
    private static final String TIENDA_NOMBRE = "TOY STORE PREMIUM";
    private static final String TIENDA_DIRECCION = "Av. Principal 123 - Lima";
    private static final String TIENDA_TELEFONO = "Telf: (01) 456-7890";

    /**
     * Generates a 80mm-width receipt PDF and returns the file pointer.
     */
    public static File generarPdfTicket(Venta venta, List<DetalleVenta> detalles, String clienteNombre,
            String cajeroNombre) throws Exception {
        // Crear un archivo temporal
        File tempFile = File.createTempFile("ticket_venta_" + venta.getIdVenta() + "_", ".pdf");
        tempFile.deleteOnExit();

        // 80mm is about 226 points. Standard receipt styling
        Rectangle pageSize = new Rectangle(226, 480);
        Document document = new Document(pageSize, 8, 8, 8, 8);

        PdfWriter.getInstance(document, new FileOutputStream(tempFile));
        document.open();

        // Fuentes estilizadas
        Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.DARK_GRAY);
        Font fontSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 7, Color.GRAY);
        Font fontNegrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.BLACK);
        Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
        Font fontPequena = FontFactory.getFont(FontFactory.HELVETICA, 6, Color.GRAY);

        // Cabecera
        Paragraph p1 = new Paragraph(TIENDA_NOMBRE, fontTitulo);
        p1.setAlignment(Element.ALIGN_CENTER);
        document.add(p1);

        Paragraph p2 = new Paragraph(TIENDA_DIRECCION + "\n" + TIENDA_TELEFONO, fontSubtitulo);
        p2.setAlignment(Element.ALIGN_CENTER);
        document.add(p2);

        document.add(new Paragraph("--------------------------------------------------", fontSubtitulo));

        // Info Venta
        document.add(new Paragraph("Ticket N°: " + venta.getIdVenta(), fontNegrita));
        document.add(new Paragraph(
                "Fecha: " + (venta.getFechaVenta() != null ? venta.getFechaVenta().toString() : new Date().toString()),
                fontNormal));
        document.add(new Paragraph("Cliente: " + clienteNombre, fontNormal));
        document.add(new Paragraph("Atendido por: " + cajeroNombre, fontNormal));

        document.add(new Paragraph("--------------------------------------------------", fontSubtitulo));

        // Tabla de Productos
        // Columnas: Cant, Prod, P.U., Sub
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[] { 15, 45, 20, 20 });

        // Cabeceras de tabla
        table.addCell(crearCelda("Cant.", fontNegrita, Element.ALIGN_CENTER));
        table.addCell(crearCelda("Prod.", fontNegrita, Element.ALIGN_LEFT));
        table.addCell(crearCelda("P.U.", fontNegrita, Element.ALIGN_RIGHT));
        table.addCell(crearCelda("Sub.", fontNegrita, Element.ALIGN_RIGHT));

        // Detalles de artículos
        for (DetalleVenta d : detalles) {
            String nombre = d.getProductoNombre();
            if (nombre == null || nombre.isEmpty()) {
                nombre = "Producto #" + d.getIdProducto();
            }
            table.addCell(crearCelda(String.valueOf(d.getCantidad()), fontNormal, Element.ALIGN_CENTER));
            table.addCell(crearCelda(nombre, fontNormal, Element.ALIGN_LEFT));
            table.addCell(
                    crearCelda(String.format("S/. %.2f", d.getPrecioUnitario()), fontNormal, Element.ALIGN_RIGHT));
            table.addCell(crearCelda(String.format("S/. %.2f", d.getSubtotal()), fontNormal, Element.ALIGN_RIGHT));
        }

        document.add(table);

        document.add(new Paragraph("--------------------------------------------------", fontSubtitulo));

        // Total
        Paragraph pTotal = new Paragraph(String.format("TOTAL: S/. %.2f", venta.getTotal()), fontTitulo);
        pTotal.setAlignment(Element.ALIGN_RIGHT);
        document.add(pTotal);

        Paragraph pGracias = new Paragraph("\n¡Gracias por su compra!", fontSubtitulo);
        pGracias.setAlignment(Element.ALIGN_CENTER);
        document.add(pGracias);

        document.close();
        return tempFile;
    }

    private static PdfPCell crearCelda(String texto, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, font));
        cell.setBorder(PdfPCell.NO_BORDER);
        cell.setHorizontalAlignment(alignment);
        cell.setPadding(3);
        return cell;
    }

    /**
     * Opens a JDialog containing the rendered PDF for preview and printing.
     */
    public static void mostrarVistaPrevia(Window owner, File pdfFile) {
        JDialog dialog = new JDialog(owner, "Vista Previa de Comprobante", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(420, 650);
        dialog.setLocationRelativeTo(owner);
        dialog.setLayout(new BorderLayout(10, 10));

        // Fondo y estilo premium
        dialog.getContentPane().setBackground(new Color(30, 32, 40));

        // Renderizar la primera página del PDF como imagen
        JLabel lblImage = new JLabel();
        lblImage.setHorizontalAlignment(JLabel.CENTER);

        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            PDFRenderer renderer = new PDFRenderer(document);
            // Render at 160 DPI for high quality layout
            BufferedImage img = renderer.renderImageWithDPI(0, 160);
            lblImage.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            lblImage.setText("No se pudo renderizar la vista previa del PDF.");
            lblImage.setForeground(Color.RED);
            e.printStackTrace();
        }

        JScrollPane scrollPane = new JScrollPane(lblImage);
        scrollPane.getViewport().setBackground(new Color(30, 32, 40));
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        dialog.add(scrollPane, BorderLayout.CENTER);

        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        panelBotones.setBackground(new Color(30, 32, 40));

        JButton btnImprimir = new JButton("Imprimir");
        btnImprimir.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnImprimir.setBackground(new Color(0, 122, 255)); // Azul eléctrico
        btnImprimir.setForeground(Color.WHITE);
        btnImprimir.setFocusPainted(false);
        btnImprimir.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btnCerrar.setBackground(new Color(255, 85, 85)); // Rojo coral
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Acción del botón imprimir
        btnImprimir.addActionListener(e -> {
            try (PDDocument document = Loader.loadPDF(pdfFile)) {
                PrinterJob job = PrinterJob.getPrinterJob();
                job.setPageable(new PDFPageable(document));
                if (job.printDialog()) {
                    job.print();
                    JOptionPane.showMessageDialog(dialog, "Documento enviado a la impresora con éxito.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error al imprimir: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        // Acción del botón cerrar
        btnCerrar.addActionListener(e -> dialog.dispose());

        panelBotones.add(btnImprimir);
        panelBotones.add(btnCerrar);
        dialog.add(panelBotones, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}
