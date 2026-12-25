package com.bank.servlet;

import com.bank.model.Admin;
import com.bank.model.Loan;
import com.bank.service.AdminService;
import com.bank.service.LoanService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AdminLoanServlet.java        URL: /admin/loans
 * Package: com.bank.servlet
 * Services used: AdminService (getAllLoans, approveLoan, rejectLoan), LoanService.calculateEmi
 *
 * GET  : all loan applications (PENDING first) -> views/admin/loans.jsp
 *        attributes: loans, emiMap (loanId -> monthly EMI)
 * POST : fields action = approve | reject, loanId, remarks (a reason is needed when rejecting)
 *        Approving only changes the loan status; no money is added to the account.
 *        After the POST the browser is redirected back to /admin/loans.
 */
@WebServlet("/admin/loans")
public class AdminLoanServlet extends BaseServlet {

    private final AdminService adminService = new AdminService();
    private final LoanService loanService = new LoanService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdmin(request, response);
        if (admin == null) {
            return;
        }
        try {
            List<Loan> loans = adminService.getAllLoans();
            Map<Integer, BigDecimal> emiMap = new HashMap<Integer, BigDecimal>();
            for (int i = 0; i < loans.size(); i++) {
                emiMap.put(loans.get(i).getLoanId(), loanService.calculateEmi(loans.get(i)));
            }
            request.setAttribute("loans", loans);
            request.setAttribute("emiMap", emiMap);
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "admin/loans.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Admin admin = requireAdminPost(request, response);
        if (admin == null) {
            return;
        }
        String action = getText(request, "action");
        int loanId = getIntParam(request, "loanId");
        String remarks = request.getParameter("remarks");
        String ip = request.getRemoteAddr();

        try {
            if ("approve".equals(action)) {
                boolean disburse = "true".equals(request.getParameter("disburse"));
                adminService.approveLoan(admin.getAdminId(), loanId, remarks, disburse, ip);
                setSuccess(request, disburse
                        ? "Loan approved and funds disbursed to linked account."
                        : "Loan approved.");

            } else if ("reject".equals(action)) {
                adminService.rejectLoan(admin.getAdminId(), loanId, remarks, ip);
                setSuccess(request, "Loan rejected.");

            } else {
                throw new BankException("Invalid action.");
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
        }
        redirect(request, response, "/admin/loans");
    }
}
