package com.bank.servlet;

import com.bank.dao.UpiDAO;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * UpiServlet.java        URL: /upi
 * Universe 2 — Standalone Unity Pay UPI App (FamPay-style separation from Unity Bank).
 * Actions: pay, collect, split, approveCollect, declineCollect
 */
@WebServlet("/upi")
public class UpiServlet extends BaseServlet {

    private final UpiDAO upiDAO = new UpiDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        loadActiveAccounts(request, user.getUserId());
        request.setAttribute("idempotencyKey", "IDEM-" + UUID.randomUUID().toString());
        try {
            Map<String, Object> myHandle = upiDAO.getPrimaryHandleByUser(user.getUserId());
            if (myHandle == null) {
                @SuppressWarnings("unchecked")
                List<com.bank.model.Account> accts = (List<com.bank.model.Account>) request.getAttribute("accounts");
                if (accts != null && !accts.isEmpty()) {
                    myHandle = upiDAO.ensureHandleForUser(user.getUserId(), accts.get(0).getAccountId(), user.getFullName());
                }
            }
            request.setAttribute("myHandle", myHandle);
            request.setAttribute("billers", upiDAO.getAllBillers());
            request.setAttribute("quickContacts", upiDAO.getQuickContacts(user.getUserId()));
            List<Map<String, Object>> incoming = upiDAO.getIncomingRequests(user.getUserId());
            int pendingCount = 0;
            for (int i = 0; i < incoming.size(); i++) {
                if ("PENDING".equals(incoming.get(i).get("status"))) {
                    pendingCount++;
                }
            }
            request.setAttribute("incomingRequests", incoming);
            request.setAttribute("pendingCollectCount", pendingCount);
            request.setAttribute("outgoingRequests", upiDAO.getOutgoingRequests(user.getUserId()));
            request.setAttribute("upiTxns", upiDAO.getRecentUpiTxns(user.getUserId()));

            // Trigger full-screen payment success animation overlay when redirected after a successful payment
            String paidRef = getText(request, "paid");
            if (!paidRef.isEmpty()) {
                Map<String, Object> receipt = upiDAO.getTxnReceiptInfo(user.getUserId(), paidRef);
                if (receipt != null) {
                    request.setAttribute("paidReceipt", receipt);
                }
            }
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Unable to load Unity Pay data.");
        }
        forward(request, response, "customer/upi.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomerPost(request, response);
        if (user == null) {
            return;
        }
        String action = getText(request, "action");
        String idemKey = getText(request, "idempotencyKey");

        try {
            if ("pay".equals(action)) {
                int fromAccountId = getIntParam(request, "fromAccountId");
                String toUpi = getText(request, "toUpiId");
                BigDecimal amount = ValidationUtil.parseAmount(request.getParameter("amount"));
                String pin = request.getParameter("pin");
                String note = getText(request, "note");
                if (amount == null) {
                    throw new BankException("Enter a valid positive amount.");
                }
                String ref = upiDAO.payByUpiAtomic(user.getUserId(), fromAccountId, toUpi, amount, pin, note, idemKey);
                redirect(request, response, "/upi?paid=" + ref);
                return;

            } else if ("collect".equals(action)) {
                String payerUpi = getText(request, "payerUpiId");
                BigDecimal amount = ValidationUtil.parseAmount(request.getParameter("amount"));
                String note = getText(request, "note");
                if (amount == null) {
                    throw new BankException("Enter a valid request amount.");
                }
                String reqRef = upiDAO.createCollectRequest(user.getUserId(), payerUpi, amount, note);
                setSuccess(request, "Payment request sent! Ref: " + reqRef);
                redirect(request, response, "/upi?tab=requests");
                return;

            } else if ("split".equals(action)) {
                String title = getText(request, "splitTitle");
                BigDecimal total = ValidationUtil.parseAmount(request.getParameter("totalAmount"));
                String splitMode = getText(request, "splitMode"); // equal | custom
                String includeSelf = request.getParameter("includeSelf");
                String[] rawUpis = request.getParameterValues("splitUpi");
                String[] rawShares = request.getParameterValues("splitShare");

                if (total == null || rawUpis == null || rawUpis.length == 0) {
                    throw new BankException("Enter a total bill amount and select at least one friend.");
                }
                List<String> upiList = new ArrayList<String>();
                List<BigDecimal> shareList = new ArrayList<BigDecimal>();

                if ("custom".equalsIgnoreCase(splitMode) && rawShares != null && rawShares.length == rawUpis.length) {
                    for (int i = 0; i < rawUpis.length; i++) {
                        String u = ValidationUtil.clean(rawUpis[i]);
                        if (u.isEmpty()) {
                            continue;
                        }
                        BigDecimal s = ValidationUtil.parseAmount(rawShares[i]);
                        if (s == null) {
                            throw new BankException("Enter valid share amounts for all selected friends.");
                        }
                        upiList.add(u);
                        shareList.add(s);
                    }
                } else {
                    for (int i = 0; i < rawUpis.length; i++) {
                        String u = ValidationUtil.clean(rawUpis[i]);
                        if (!u.isEmpty()) {
                            upiList.add(u);
                        }
                    }
                    int divisor = upiList.size() + ("true".equals(includeSelf) ? 1 : 0);
                    if (divisor <= 0) {
                        throw new BankException("Select at least one friend to split with.");
                    }
                    BigDecimal equalShare = total.divide(BigDecimal.valueOf(divisor), 2, RoundingMode.HALF_UP);
                    for (int i = 0; i < upiList.size(); i++) {
                        shareList.add(equalShare);
                    }
                }

                int sent = upiDAO.createSplitBillRequests(user.getUserId(), title, upiList, shareList);
                setSuccess(request, "Split bill sent! " + sent + " payment request(s) delivered.");
                redirect(request, response, "/upi?tab=requests");
                return;

            } else if ("approveCollect".equals(action)) {
                int reqId = getIntParam(request, "requestId");
                int fromAccountId = getIntParam(request, "fromAccountId");
                String pin = request.getParameter("pin");
                String ref = upiDAO.approveCollectRequest(user.getUserId(), reqId, fromAccountId, pin, idemKey);
                redirect(request, response, "/upi?paid=" + ref);
                return;

            } else if ("declineCollect".equals(action)) {
                int reqId = getIntParam(request, "requestId");
                upiDAO.declineCollectRequest(user.getUserId(), reqId);
                setSuccess(request, "Collect request declined.");
                redirect(request, response, "/upi?tab=requests");
                return;

            } else {
                throw new BankException("Invalid Unity Pay action.");
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
        } catch (SQLException e) {
            setError(request, "Transaction could not be completed right now.");
        }
        redirect(request, response, "/upi");
    }
}
