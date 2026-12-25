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

@WebServlet("/cards")
public class CustomerCardsServlet extends BaseServlet {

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
            request.setAttribute("cards", unityDAO.getCardsByUser(user.getUserId()));
            request.setAttribute("cardTxns", unityDAO.getCardTransactionsByUser(user.getUserId()));
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Unable to load cards.");
        }
        forward(request, response, "customer/cards.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        String action = getText(request, "action");
        try {
            if ("apply".equals(action)) {
                int accountId = getIntParam(request, "accountId");
                String cardType = getText(request, "cardType").toUpperCase();
                String network = getText(request, "network").toUpperCase();
                if (!"DEBIT".equals(cardType) && !"CREDIT".equals(cardType)) {
                    throw new BankException("Select Debit or Credit card.");
                }
                if (!"VISA_DEMO".equals(network) && !"RUPAY_DEMO".equals(network) && !"MASTERCARD_DEMO".equals(network)) {
                    network = "VISA_DEMO";
                }
                unityDAO.applyForCard(user.getUserId(), accountId, cardType, network, user.getFullName());
                setSuccess(request, "Demo " + cardType + " card application submitted for approval.");
            } else if ("block".equals(action)) {
                int cardId = getIntParam(request, "cardId");
                unityDAO.updateCardStatusForUser(cardId, user.getUserId(), "BLOCKED");
                setSuccess(request, "Demo card blocked (simulated).");
            } else if ("unblock".equals(action)) {
                int cardId = getIntParam(request, "cardId");
                unityDAO.updateCardStatusForUser(cardId, user.getUserId(), "ACTIVE");
                setSuccess(request, "Demo card reactivated (simulated).");
            } else {
                throw new BankException("Invalid action.");
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
        } catch (SQLException e) {
            setError(request, "Could not update card right now.");
        }
        redirect(request, response, "/cards");
    }
}
