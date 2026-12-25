package com.bank.servlet;

import com.bank.dao.UnityDAO;
import com.bank.model.User;
import com.bank.util.UnityPdfUtil;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * DocumentPdfServlet.java        URL: /document-pdf?id=...
 * Generates a customer-specific DEMO / NOT VALID watermarked PDF from database records.
 */
@WebServlet("/document-pdf")
public class DocumentPdfServlet extends BaseServlet {

    private final UnityDAO unityDAO = new UnityDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        int docId = getIntParam(request, "id");
        try {
            Map<String, Object> docRow = unityDAO.getDocumentByIdAndUser(docId, user.getUserId());
            if (docRow == null) {
                setError(request, "Document not found.");
                redirect(request, response, "/documents");
                return;
            }
            Map<String, Object> kyc = unityDAO.getKycByUser(user.getUserId());
            byte[] pdf = buildPdf(user, docRow, kyc);
            String code = String.valueOf(docRow.get("docCode"));

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + code + ".pdf\"");
            response.setContentLength(pdf.length);
            response.getOutputStream().write(pdf);
            response.getOutputStream().flush();
        } catch (SQLException | DocumentException e) {
            setError(request, "Unable to generate PDF document.");
            redirect(request, response, "/documents");
        }
    }

    private byte[] buildPdf(User user, Map<String, Object> docRow, Map<String, Object> kyc)
            throws DocumentException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 42, 42, 48, 48);
        PdfWriter writer = PdfWriter.getInstance(document, buffer);
        UnityPdfUtil.attachDemoWatermark(writer);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, new Color(16, 35, 63));
        Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(100, 114, 138));
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, new Color(16, 35, 63));
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, new Color(31, 41, 55));

        document.add(new Paragraph("UNITY BANK", titleFont));
        Paragraph tag = new Paragraph("Banking with Trust. Growing Together.  |  Academic Digital Banking Prototype", subFont);
        tag.setSpacingAfter(18);
        document.add(tag);

        Paragraph docTitle = new Paragraph(String.valueOf(docRow.get("title")),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, new Color(29, 79, 145)));
        docTitle.setSpacingAfter(12);
        document.add(docTitle);

        PdfPTable table = new PdfPTable(new float[]{1.8f, 3.2f});
        table.setWidthPercentage(100);
        addRow(table, "Document ID", String.valueOf(docRow.get("docCode")), labelFont, valueFont);
        addRow(table, "Document Type", String.valueOf(docRow.get("docType")).replace('_', ' '), labelFont, valueFont);
        addRow(table, "Verification Status", String.valueOf(docRow.get("status")), labelFont, valueFont);
        addRow(table, "Issued At", String.valueOf(docRow.get("issuedAt")), labelFont, valueFont);
        addRow(table, "Customer Name", user.getFullName(), labelFont, valueFont);
        addRow(table, "Demo Customer ID", user.getCustomerCode() != null ? user.getCustomerCode() : ("CUS" + (100000 + user.getUserId())), labelFont, valueFont);
        addRow(table, "Email", user.getEmail(), labelFont, valueFont);
        addRow(table, "Address", user.getAddress(), labelFont, valueFont);
        if (kyc != null) {
            addRow(table, "KYC Status (Demo)", String.valueOf(kyc.get("status")) + " (" + kyc.get("docRefDemo") + ")", labelFont, valueFont);
        }
        addRow(table, "Remarks", docRow.get("remarks") != null ? String.valueOf(docRow.get("remarks")) : "—", labelFont, valueFont);
        document.add(table);

        Paragraph note = new Paragraph(
                "\nNotice: This document is dynamically generated from synthetic academic prototype records. "
              + "Unity Bank is NOT an RBI-licensed bank. This document carries NO legal or financial validity.",
                subFont);
        note.setSpacingBefore(18);
        document.add(note);

        document.close();
        return buffer.toByteArray();
    }

    private void addRow(PdfPTable table, String label, String value, Font lf, Font vf) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, lf));
        c1.setBackgroundColor(new Color(245, 246, 248));
        c1.setPadding(8);
        PdfPCell c2 = new PdfPCell(new Phrase(value == null ? "" : value, vf));
        c2.setPadding(8);
        table.addCell(c1);
        table.addCell(c2);
    }
}
