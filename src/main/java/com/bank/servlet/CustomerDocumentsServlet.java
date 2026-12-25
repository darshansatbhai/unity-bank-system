package com.bank.servlet;

import com.bank.dao.UnityDAO;
import com.bank.model.User;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/documents")
public class CustomerDocumentsServlet extends BaseServlet {

    private final UnityDAO unityDAO = new UnityDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        loadActiveAccounts(request, user.getUserId());
        try {
            request.setAttribute("documents", unityDAO.getDocumentsByUser(user.getUserId()));
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Could not load documents.");
        }
        forward(request, response, "customer/documents.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        String docType = getText(request, "docType").toUpperCase();
        int accountId = getIntParam(request, "accountId");
        try {
            String title = docType.replace('_', ' ') + " (DEMO)";
            if (docType.isEmpty()) {
                throw new BankException("Select a document type.");
            }
            unityDAO.createDocument(user.getUserId(), accountId > 0 ? accountId : null, docType, title);
            setSuccess(request, "Document generated and added to your Documents Centre.");
        } catch (BankException e) {
            setError(request, e.getMessage());
        } catch (SQLException e) {
            setError(request, "Could not generate document record.");
        }
        redirect(request, response, "/documents");
    }
}
