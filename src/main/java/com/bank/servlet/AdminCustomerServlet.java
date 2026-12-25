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
 * AdminCustomerServlet.java        URL: /admin/customers
 * Package: com.bank.servlet
 * Service used: AdminService (getAllCustomers, searchCustomers, getCustomerDetails,
 *               getCustomerAccounts)
 *
 * GET only (admin just READS customer data):
 *   /admin/customers               : all customers
 *   /admin/customers?keyword=rahul : search by name, email or mobile
 *        -> views/admin/customers.jsp          (attribute: customers)
 *   /admin/customers?id=1          : details of one customer and his accounts
 *        -> views/admin/customer-details.jsp   (attributes: customer, accounts)
 */
@WebServlet("/admin/customers")
public class AdminCustomerServlet extends BaseServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        int customerId = getIntParam(request, "id");
        String keyword = getText(request, "keyword");

        try {
            if (customerId > 0) {
                request.setAttribute("customer", adminService.getCustomerDetails(customerId));
                request.setAttribute("accounts", adminService.getCustomerAccounts(customerId));
                request.setAttribute("loans", adminService.getCustomerLoans(customerId));
                request.setAttribute("transactions", adminService.getCustomerRecentTransactions(customerId));
                forward(request, response, "admin/customer-details.jsp");
                return;
            }
            if (keyword.isEmpty()) {
                request.setAttribute("customers", adminService.getAllCustomers());
            } else {
                request.setAttribute("customers", adminService.searchCustomers(keyword));
            }
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "admin/customers.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdminPost(request, response);
        if (admin == null) {
            return;
        }
        String action = getText(request, "action");
        int customerId = getIntParam(request, "userId");
        String returnTo = getText(request, "returnTo");
        String ip = request.getRemoteAddr();

        try {
            if ("block".equals(action)) {
                adminService.blockCustomer(admin.getAdminId(), customerId, ip);
                setSuccess(request, "Customer blocked.");
            } else if ("activate".equals(action)) {
                adminService.activateCustomer(admin.getAdminId(), customerId, ip);
                setSuccess(request, "Customer activated.");
            } else {
                throw new BankException("Invalid action.");
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
        }
        if ("details".equals(returnTo) && customerId > 0) {
            redirect(request, response, "/admin/customers?id=" + customerId);
        } else {
            redirect(request, response, "/admin/customers");
        }
    }
}
