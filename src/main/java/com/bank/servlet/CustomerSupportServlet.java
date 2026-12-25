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

@WebServlet("/support")
public class CustomerSupportServlet extends BaseServlet {

    private final UnityDAO unityDAO = new UnityDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        try {
            request.setAttribute("complaints", unityDAO.getComplaintsByUser(user.getUserId()));
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Unable to load support tickets.");
        }
        forward(request, response, "customer/support.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        String category = getText(request, "category").toUpperCase();
        String subject = getText(request, "subject");
        String description = getText(request, "description");
        try {
            if (subject.length() < 4 || description.length() < 10) {
                throw new BankException("Please enter a clear subject and description (min 10 chars).");
            }
            String ticket = unityDAO.createComplaint(user.getUserId(), category, subject, description);
            setSuccess(request, "Support ticket raised: " + ticket);
        } catch (BankException e) {
            setError(request, e.getMessage());
        } catch (SQLException e) {
            setError(request, "Could not submit ticket right now.");
        }
        redirect(request, response, "/support");
    }
}
