package com.bank.servlet;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.service.AccountService;
import com.bank.service.TransactionService;
import com.bank.util.BankException;
import com.bank.util.Constants;
import com.bank.util.UnityPdfUtil;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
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
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * StatementPdfServlet.java        URL: /statement-pdf
 * Package: com.bank.servlet
 *
 * GET : downloads an account statement as a PDF using OpenPDF.
 *   /statement-pdf?accountId=1
 *   /statement-pdf?accountId=1&from=2026-12-01&to=2026-12-31
 *   /statement-pdf (recent 20 across all customer accounts)
 */
@WebServlet("/statement-pdf")
public class StatementPdfServlet extends BaseServlet {

    private final TransactionService transactionService = new TransactionService();
    private final AccountService accountService = new AccountService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        int accountId = getIntParam(request, "accountId");
        String from = getText(request, "from");
        String to = getText(request, "to");

        try {
            Account account = null;
            List<Transaction> txns;
            String subtitle;

            if (!from.isEmpty() || !to.isEmpty()) {
                if (accountId <= 0) {
                    throw new BankException("Select an account to download a date-range PDF statement.");
                }
                account = accountService.getMyAccount(accountId, user.getUserId());
                txns = transactionService.getStatement(user.getUserId(), accountId, from, to);
                subtitle = "Statement Period: " + from + " to " + to;
            } else if (accountId > 0) {
                account = accountService.getMyAccount(accountId, user.getUserId());
                txns = transactionService.getTransactionHistory(user.getUserId(), accountId);
                subtitle = "Full Account Statement";
            } else {
                txns = transactionService.getRecentTransactions(user.getUserId(), 50);
                subtitle = "Consolidated Recent Activity (Latest 50)";
            }

            byte[] pdf = buildStatementPdf(user, account, txns, subtitle);
            String filename = account != null
                    ? "unitybank-statement-" + account.getAccountNumber() + ".pdf"
                    : "unitybank-statement.pdf";

            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
            response.setContentLength(pdf.length);
            response.getOutputStream().write(pdf);
            response.getOutputStream().flush();

        } catch (BankException e) {
            setError(request, e.getMessage());
            redirect(request, response, "/transactions");
        } catch (DocumentException e) {
            setError(request, "Could not generate statement PDF. Please try again.");
            redirect(request, response, "/transactions");
        }
    }

    private byte[] buildStatementPdf(User user, Account account, List<Transaction> txns, String subtitle)
            throws DocumentException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 40, 40);
        PdfWriter writer = PdfWriter.getInstance(document, buffer);
        UnityPdfUtil.attachDemoWatermark(writer);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(16, 35, 63));
        Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 11, new Color(75, 85, 99));
        Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, new Color(17, 24, 39));
        Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(31, 41, 55));

        Paragraph brand = new Paragraph("UNITY BANK — Account Statement (DEMO)", titleFont);
        document.add(brand);

        Paragraph meta = new Paragraph(
                "Account Holder: " + user.getFullName() + "  |  Email: " + user.getEmail()
                + (account != null ? "\nAccount: " + account.getAccountNumber()
                    + " (" + account.getAccountType() + ")  |  Current Balance: Rs. "
                    + account.getBalance() : "")
                + "\n" + subtitle, subFont);
        meta.setSpacingBefore(6);
        meta.setSpacingAfter(14);
        document.add(meta);

        BigDecimal credits = BigDecimal.ZERO.setScale(2);
        BigDecimal debits = BigDecimal.ZERO.setScale(2);
        for (int i = 0; i < txns.size(); i++) {
            Transaction t = txns.get(i);
            if (Constants.TXN_DEPOSIT.equals(t.getTransactionType())
                    || Constants.TXN_TRANSFER_CREDIT.equals(t.getTransactionType())) {
                credits = credits.add(t.getAmount());
            } else {
                debits = debits.add(t.getAmount());
            }
        }

        Paragraph summary = new Paragraph(
                "Entries: " + txns.size() + "   |   Total Credits: Rs. " + credits
                + "   |   Total Debits: Rs. " + debits, boldFont);
        summary.setSpacingAfter(10);
        document.add(summary);

        PdfPTable table = new PdfPTable(new float[]{2.2f, 2.0f, 1.8f, 1.6f, 1.7f, 2.8f});
        table.setWidthPercentage(100);

        String[] headers = {"Reference", "Date", "Type", "Amount (Rs.)", "Balance (Rs.)", "Description"};
        for (int i = 0; i < headers.length; i++) {
            PdfPCell cell = new PdfPCell(new Phrase(headers[i], headFont));
            cell.setBackgroundColor(new Color(22, 38, 66));
            cell.setPadding(6);
            if (i == 3 || i == 4) {
                cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            }
            table.addCell(cell);
        }

        SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy HH:mm");
        for (int i = 0; i < txns.size(); i++) {
            Transaction t = txns.get(i);
            Color rowBg = (i % 2 == 1) ? new Color(247, 248, 250) : Color.WHITE;
            addCell(table, t.getReferenceNumber(), bodyFont, rowBg, Element.ALIGN_LEFT);
            addCell(table, t.getTransactionDate() != null ? fmt.format(t.getTransactionDate()) : "",
                    bodyFont, rowBg, Element.ALIGN_LEFT);
            addCell(table, t.getTransactionType().replace('_', ' '), bodyFont, rowBg, Element.ALIGN_LEFT);
            addCell(table, String.valueOf(t.getAmount()), bodyFont, rowBg, Element.ALIGN_RIGHT);
            addCell(table, String.valueOf(t.getBalanceAfter()), bodyFont, rowBg, Element.ALIGN_RIGHT);
            addCell(table, t.getDescription() != null ? t.getDescription() : "",
                    bodyFont, rowBg, Element.ALIGN_LEFT);
        }

        document.add(table);

        Paragraph footer = new Paragraph("Generated electronically by Unity Bank Online Banking.", subFont);
        footer.setSpacingBefore(14);
        document.add(footer);

        document.close();
        return buffer.toByteArray();
    }

    private void addCell(PdfPTable table, String text, Font font, Color bg, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text == null ? "" : text, font));
        cell.setBackgroundColor(bg);
        cell.setPadding(5);
        cell.setHorizontalAlignment(align);
        table.addCell(cell);
    }
}
