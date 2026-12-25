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

@WebServlet("/kyc")
public class CustomerKycServlet extends BaseServlet {

    private final UnityDAO unityDAO = new UnityDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        try {
            request.setAttribute("kyc", unityDAO.getKycByUser(user.getUserId()));
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Unable to load KYC details.");
        }
        forward(request, response, "customer/kyc.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        String docType = getText(request, "docType").toUpperCase();
        String docRef = getText(request, "docRefDemo").toUpperCase();
        try {
            if (!docRef.startsWith("DEMO-")) {
                throw new BankException("For safety, use a fictional reference starting with DEMO- (never real Aadhaar/PAN).");
            }
            if (docRef.length() > 40) {
                throw new BankException("Reference must be at most 40 characters.");
            }
            unityDAO.submitKyc(user.getUserId(), docType, docRef);
            setSuccess(request, "Demo KYC record submitted for simulated verification.");
        } catch (BankException e) {
            setError(request, e.getMessage());
        } catch (SQLException e) {
            setError(request, "Could not submit KYC.");
        }
        redirect(request, response, "/kyc");
    }
}
