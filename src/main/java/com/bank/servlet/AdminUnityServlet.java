package com.bank.servlet;

import com.bank.dao.AdminLogDAO;
import com.bank.dao.UnityDAO;
import com.bank.model.Admin;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * AdminUnityServlet.java
 * Unified controller for Unity Bank extended admin/manager operations:
 * /admin/kyc, /admin/cards, /admin/deposits, /admin/documents,
 * /admin/complaints, /admin/notifications, /admin/content
 */
@WebServlet(urlPatterns = {
        "/admin/kyc", "/admin/cards", "/admin/deposits",
        "/admin/documents", "/admin/complaints",
        "/admin/notifications", "/admin/content"
})
public class AdminUnityServlet extends BaseServlet {

    private final UnityDAO unityDAO = new UnityDAO();
    private final AdminLogDAO logDAO = new AdminLogDAO();

    private void audit(int adminId, String action, String details, String ip) {
        try {
            logDAO.insertLog(adminId, action, details, ip);
        } catch (SQLException ignore) {
            // do not fail primary workflow if log fails
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        String path = request.getServletPath();
        String status = getText(request, "status").toUpperCase();
        String keyword = getText(request, "keyword");
        request.setAttribute("selectedStatus", status);
        try {
            if ("/admin/kyc".equals(path)) {
                request.setAttribute("kycList", unityDAO.getAllKyc(status, keyword, 100));
                forward(request, response, "admin/kyc.jsp");
                return;
            }
            if ("/admin/cards".equals(path)) {
                request.setAttribute("cards", unityDAO.getAllCards(status, 100));
                forward(request, response, "admin/cards.jsp");
                return;
            }
            if ("/admin/deposits".equals(path)) {
                request.setAttribute("deposits", unityDAO.getAllDeposits(120));
                forward(request, response, "admin/deposits.jsp");
                return;
            }
            if ("/admin/documents".equals(path)) {
                request.setAttribute("documents", unityDAO.getAllDocuments(100));
                forward(request, response, "admin/documents.jsp");
                return;
            }
            if ("/admin/complaints".equals(path)) {
                request.setAttribute("complaints", unityDAO.getAllComplaints(status, 100));
                forward(request, response, "admin/complaints.jsp");
                return;
            }
            if ("/admin/notifications".equals(path)) {
                request.setAttribute("notifications", unityDAO.getAllNotifications());
                forward(request, response, "admin/notifications.jsp");
                return;
            }
            if ("/admin/content".equals(path)) {
                request.setAttribute("legalDocs", unityDAO.getAllLegal());
                request.setAttribute("policies", unityDAO.getAllPolicies());
                forward(request, response, "admin/content.jsp");
                return;
            }
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Unable to load module data.");
            forward(request, response, "admin/dashboard.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdminPost(request, response);
        if (admin == null) {
            return;
        }
        String path = request.getServletPath();
        String ip = request.getRemoteAddr();
        try {
            if ("/admin/kyc".equals(path)) {
                int kycId = getIntParam(request, "kycId");
                String status = getText(request, "status").toUpperCase();
                String remarks = getText(request, "remarks");
                unityDAO.updateKycStatus(kycId, status, remarks.isEmpty() ? ("Marked " + status) : remarks, admin.getAdminId());
                audit(admin.getAdminId(), "KYC_" + status, "KYC #" + kycId + " -> " + status, ip);
                setSuccess(request, "KYC status updated to " + status + ".");
            } else if ("/admin/cards".equals(path)) {
                int cardId = getIntParam(request, "cardId");
                String status = getText(request, "status").toUpperCase();
                unityDAO.updateCardStatusAdmin(cardId, status);
                audit(admin.getAdminId(), "CARD_" + status, "Card #" + cardId + " -> " + status, ip);
                setSuccess(request, "Card status updated to " + status + ".");
            } else if ("/admin/deposits".equals(path)) {
                int depId = getIntParam(request, "depositId");
                String status = getText(request, "status").toUpperCase();
                unityDAO.markDepositStatus(depId, status);
                audit(admin.getAdminId(), "DEPOSIT_" + status, "Deposit #" + depId + " -> " + status, ip);
                setSuccess(request, "Deposit status updated to " + status + ".");
            } else if ("/admin/documents".equals(path)) {
                int docId = getIntParam(request, "documentId");
                String status = getText(request, "status").toUpperCase();
                String remarks = getText(request, "remarks");
                unityDAO.updateDocumentStatus(docId, status, remarks.isEmpty() ? ("Updated by " + admin.getUsername()) : remarks);
                audit(admin.getAdminId(), "DOC_" + status, "Document #" + docId + " -> " + status, ip);
                setSuccess(request, "Document status updated to " + status + ".");
            } else if ("/admin/complaints".equals(path)) {
                int cid = getIntParam(request, "complaintId");
                String status = getText(request, "status").toUpperCase();
                String respText = getText(request, "adminResponse");
                unityDAO.updateComplaint(cid, status, respText);
                audit(admin.getAdminId(), "COMPLAINT_" + status, "Ticket #" + cid + " -> " + status, ip);
                setSuccess(request, "Complaint ticket updated.");
            } else if ("/admin/notifications".equals(path)) {
                int targetUserId = getIntParam(request, "userId");
                String title = getText(request, "title");
                String message = getText(request, "message");
                String category = getText(request, "category").toUpperCase();
                if (title.isEmpty() || message.isEmpty()) {
                    throw new BankException("Title and message are required.");
                }
                unityDAO.createNotification(targetUserId > 0 ? targetUserId : null, title, message, category);
                audit(admin.getAdminId(), "SEND_NOTIFICATION", title, ip);
                setSuccess(request, "Announcement / alert published.");
            } else if ("/admin/content".equals(path)) {
                String kind = getText(request, "kind");
                int id = getIntParam(request, "id");
                String title = getText(request, "title");
                String version = getText(request, "version");
                String content = request.getParameter("content");
                if ("legal".equals(kind)) {
                    unityDAO.updateLegal(id, title, version, content);
                    audit(admin.getAdminId(), "UPDATE_LEGAL", "Legal #" + id + " v" + version, ip);
                    setSuccess(request, "Legal document updated.");
                } else {
                    unityDAO.updatePolicy(id, title, version, content);
                    audit(admin.getAdminId(), "UPDATE_POLICY", "Policy #" + id + " v" + version, ip);
                    setSuccess(request, "Policy updated.");
                }
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
        } catch (SQLException e) {
            setError(request, "Database operation failed.");
        }
        redirect(request, response, path);
    }
}
