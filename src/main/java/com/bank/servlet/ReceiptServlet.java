package com.bank.servlet;

import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.service.TransactionService;
import com.bank.util.BankException;
import com.bank.util.UnityPdfUtil;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;

/**
 * ReceiptServlet.java        URL: /receipt?ref=TXN2026...
 * Package: com.bank.servlet
 * Service used: TransactionService.getReceipt()  (only the OWNER of the transaction gets it)
 * Library: OpenPDF (already in pom.xml, package com.lowagie.text)
 *
 * GET : downloads the transaction receipt as a PDF file. No JSP is used.
 *       The PDF is first built in memory; if anything fails the user is sent back
 *       to /transactions with an error message instead of getting a broken file.
 */
@WebServlet("/receipt")
public class ReceiptServlet extends BaseServlet {

    private final TransactionService transactionService = new TransactionService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        try {
            Transaction txn = transactionService.getReceipt(user.getUserId(),
                    request.getParameter("ref"));
            byte[] pdfBytes = buildPdf(txn);

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"receipt-" + txn.getReferenceNumber() + ".pdf\"");
            response.setContentLength(pdfBytes.length);
            response.getOutputStream().write(pdfBytes);
            response.getOutputStream().flush();

        } catch (BankException e) {
            setError(request, e.getMessage());
            redirect(request, response, "/transactions");
        } catch (DocumentException e) {
            System.out.println("PDF error: " + e.getMessage());
            setError(request, "Could not create the receipt. Please try again.");
            redirect(request, response, "/transactions");
        }
    }

    // Creates the PDF in memory and returns its bytes
    private byte[] buildPdf(Transaction txn) throws DocumentException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter writer = PdfWriter.getInstance(document, buffer);
        UnityPdfUtil.attachDemoWatermark(writer);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font textFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

        Paragraph bankName = new Paragraph("UNITY BANK (DEMO)", titleFont);
        bankName.setAlignment(Element.ALIGN_CENTER);
        document.add(bankName);

        Paragraph heading = new Paragraph("Transaction Receipt", headFont);
        heading.setAlignment(Element.ALIGN_CENTER);
        heading.setSpacingAfter(20);
        document.add(heading);

        String dateText = "";
        if (txn.getTransactionDate() != null) {
            dateText = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(txn.getTransactionDate());
        }

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        addRow(table, "Reference Number", txn.getReferenceNumber(), headFont, textFont);
        addRow(table, "Date and Time", dateText, headFont, textFont);
        addRow(table, "Transaction Type", txn.getTransactionType(), headFont, textFont);
        addRow(table, "Account Number", txn.getAccountNumber(), headFont, textFont);
        if (txn.getRelatedAccountNumber() != null) {
            addRow(table, "Other Account", txn.getRelatedAccountNumber(), headFont, textFont);
        }
        addRow(table, "Amount", "Rs. " + txn.getAmount(), headFont, textFont);
        addRow(table, "Balance After Transaction", "Rs. " + txn.getBalanceAfter(), headFont, textFont);
        addRow(table, "Description", txn.getDescription(), headFont, textFont);
        addRow(table, "Status", "SUCCESS", headFont, textFont);
        document.add(table);

        Paragraph footer = new Paragraph("This is a computer generated receipt.", textFont);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(20);
        document.add(footer);

        document.close();
        return buffer.toByteArray();
    }

    // One row of the receipt table: label | value
    private void addRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        if (value == null) {
            value = "";
        }
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setPadding(8);
        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setPadding(8);
        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}
