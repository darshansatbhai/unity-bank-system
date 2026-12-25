package com.bank.servlet;

import com.bank.model.User;
import com.bank.service.AccountService;
import com.bank.service.RequestService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * RequestServlet.java        URL: /requests
 * Package: com.bank.servlet
 * Services used: RequestService (requestFreeze, requestUnfreeze, requestClosure,
 *                getMyAccountRequests, getMyClosureRequests), AccountService.getMyAccounts
 *
 * GET  : service requests page   -> views/customer/requests.jsp
 *        attributes: accounts, accountRequests, closureRequests
 * POST : fields accountId, reason and action = freeze | unfreeze | close
 *        The admin decides these requests later (AdminRequestServlet).
 *        After every POST the browser is redirected back to /requests with a message.
 */
@WebServlet("/requests")
public class RequestServlet extends BaseServlet {

    private final RequestService requestService = new RequestService();
    private final AccountService accountService = new AccountService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        try {
            int userId = user.getUserId();
            request.setAttribute("accounts", accountService.getMyAccounts(userId));
            request.setAttribute("accountRequests", requestService.getMyAccountRequests(userId));
            request.setAttribute("closureRequests", requestService.getMyClosureRequests(userId));
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "customer/requests.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        String action = getText(request, "action");
        int accountId = getIntParam(request, "accountId");
        String reason = request.getParameter("reason");

        try {
            if ("freeze".equals(action)) {
                requestService.requestFreeze(user.getUserId(), accountId, reason);
                setSuccess(request, "Freeze request sent to the bank.");

            } else if ("unfreeze".equals(action)) {
                requestService.requestUnfreeze(user.getUserId(), accountId, reason);
                setSuccess(request, "Unfreeze request sent to the bank.");

            } else if ("close".equals(action)) {
                requestService.requestClosure(user.getUserId(), accountId, reason);
                setSuccess(request, "Account closure request sent to the bank.");

            } else {
                throw new BankException("Invalid action.");
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
        }
        redirect(request, response, "/requests");
    }
}
