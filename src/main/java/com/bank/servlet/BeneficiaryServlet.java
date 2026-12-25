package com.bank.servlet;

import com.bank.model.Beneficiary;
import com.bank.model.User;
import com.bank.service.BeneficiaryService;
import com.bank.util.BankException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * BeneficiaryServlet.java        URL: /beneficiaries
 * Package: com.bank.servlet
 * Service used: BeneficiaryService (addBeneficiary, getMyBeneficiaries, deleteBeneficiary)
 *
 * GET  : list of beneficiaries     -> views/customer/beneficiaries.jsp  (attribute: beneficiaries)
 * POST action=add    : fields accountNumber, nickname
 * POST action=delete : field  beneficiaryId
 * After every POST the browser is redirected back to /beneficiaries with a message.
 */
@WebServlet("/beneficiaries")
public class BeneficiaryServlet extends BaseServlet {

    private final BeneficiaryService beneficiaryService = new BeneficiaryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        try {
            request.setAttribute("beneficiaries",
                    beneficiaryService.getMyBeneficiaries(user.getUserId()));
        } catch (BankException e) {
            request.setAttribute("errorMessage", e.getMessage());
        }
        forward(request, response, "customer/beneficiaries.jsp");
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
            if ("add".equals(action)) {
                Beneficiary added = beneficiaryService.addBeneficiary(user.getUserId(),
                        request.getParameter("accountNumber"), request.getParameter("nickname"));
                setSuccess(request, "Beneficiary added: " + added.getBeneficiaryName());

            } else if ("delete".equals(action)) {
                beneficiaryService.deleteBeneficiary(user.getUserId(),
                        getIntParam(request, "beneficiaryId"));
                setSuccess(request, "Beneficiary deleted.");

            } else {
                throw new BankException("Invalid action.");
            }
        } catch (BankException e) {
            setError(request, e.getMessage());
        }
        redirect(request, response, "/beneficiaries");
    }
}
