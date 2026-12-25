package com.bank.servlet;

import com.bank.model.Admin;
import com.bank.service.AdminService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * AdminRequestServlet.java        URL: /admin/requests
 * Package: com.bank.servlet
 * Service used: AdminService (getAllAccountRequests, getAllClosureRequests,
 *               approveAccountRequest, rejectAccountRequest,
 *               approveClosureRequest, rejectClosureRequest)
 *
 * GET  : -> views/admin/requests.jsp
 *        attributes: accountRequests (open / freeze / unfreeze), closureRequests
 * POST : field action =  approveRequest | rejectRequest  (field requestId)
 *                        approveClosure | rejectClosure  (field closureId)
 *        field remarks = admin's note (a reason is needed when rejecting)
 *        After the POST the browser is redirected back to /admin/requests.
 */
@WebServlet("/admin/requests")
public class AdminRequestServlet extends BaseServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        try {
            request.setAttribute("accountRequests", adminService.getAllAccountRequests());
            request.setAttribute("closureRequests", adminService.getAllClosureRequests());
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "admin/requests.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdminPost(request, response);
        if (admin == null) {
            return;
        }
        int adminId = admin.getAdminId();
        String action = getText(request, "action");
        String remarks = request.getParameter("remarks");
        String ip = request.getRemoteAddr();
        int requestId = getIntParam(request, "requestId");
        int closureId = getIntParam(request, "closureId");

        try {
            if ("approveRequest".equals(action)) {
                adminService.approveAccountRequest(adminId, requestId, remarks, ip);
                setSuccess(request, "Request approved.");

            } else if ("rejectRequest".equals(action)) {
                adminService.rejectAccountRequest(adminId, requestId, remarks, ip);
                setSuccess(request, "Request rejected.");

            } else if ("approveClosure".equals(action)) {
                adminService.approveClosureRequest(adminId, closureId, remarks, ip);
                setSuccess(request, "Account closure approved. The account is now closed.");

            } else if ("rejectClosure".equals(action)) {
                adminService.rejectClosureRequest(adminId, closureId, remarks, ip);
                setSuccess(request, "Account closure request rejected.");

            } else {
                throw new BankException("Invalid action.");
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
        }
        redirect(request, response, "/admin/requests");
    }
}
