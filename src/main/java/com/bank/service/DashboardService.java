package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.BeneficiaryDAO;
import com.bank.dao.LoanDAO;
import com.bank.dao.RequestDAO;
import com.bank.dao.StatsDAO;
import com.bank.dao.TransactionDAO;
import com.bank.dao.UserDAO;
import com.bank.model.Account;
import com.bank.model.AccountRequest;
import com.bank.model.ClosureRequest;
import com.bank.model.Loan;
import com.bank.model.User;
import com.bank.util.BankException;
import com.bank.util.Constants;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DashboardService.java
 * Package: com.bank.service
 * Uses DAOs: StatsDAO, UserDAO, AccountDAO, TransactionDAO, LoanDAO, RequestDAO
 *
 * Collects all data of the two dashboards in ONE Map. The Servlet does
 *     request.setAttribute("stats", map);
 * and the JSP reads it with EL, for example  ${stats.totalCustomers}.
 *
 * ADMIN keys: totalCustomers, totalAccounts, activeAccounts, blockedAccounts,
 *   totalTransactions, totalDeposits, totalWithdrawals, totalTransfers,
 *   totalLoans, pendingLoans, pendingAccountRequests, pendingClosureRequests,
 *   accountsByStatus, accountsByType, loansByStatus, transactionsLast7Days
 *   (the last four are Maps for the Chart.js charts)
 *
 * CUSTOMER keys: user, accounts, totalBalance, activeAccountCount,
 *   recentTransactions, pendingLoanCount, pendingRequestCount
 */
public class DashboardService {

    private StatsDAO statsDAO = new StatsDAO();
    private UserDAO userDAO = new UserDAO();
    private AccountDAO accountDAO = new AccountDAO();
    private TransactionDAO transactionDAO = new TransactionDAO();
    private LoanDAO loanDAO = new LoanDAO();
    private RequestDAO requestDAO = new RequestDAO();
    private BeneficiaryDAO beneficiaryDAO = new BeneficiaryDAO();

    // ================= ADMIN DASHBOARD =================

    public Map<String, Object> getAdminDashboardData() throws BankException {
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        try {
            data.put("totalCustomers", statsDAO.getTotalCustomers());
            data.put("totalAccounts", statsDAO.getTotalAccounts());
            data.put("activeAccounts", statsDAO.getActiveAccounts());
            data.put("blockedAccounts", statsDAO.getBlockedAccounts());
            data.put("totalTransactions", statsDAO.getTotalTransactions());
            data.put("totalDeposits", statsDAO.getTotalDeposits());
            data.put("totalWithdrawals", statsDAO.getTotalWithdrawals());
            data.put("totalTransfers", statsDAO.getTotalTransfers());
            data.put("totalLoans", statsDAO.getTotalLoanApplications());
            data.put("pendingLoans", statsDAO.getPendingLoans());
            data.put("pendingAccountRequests", statsDAO.getPendingAccountRequests());
            data.put("pendingClosureRequests", statsDAO.getPendingClosureRequests());

            // chart data
            data.put("accountsByStatus", statsDAO.getAccountCountByStatus());
            data.put("accountsByType", statsDAO.getAccountCountByType());
            data.put("loansByStatus", statsDAO.getLoanCountByStatus());
            data.put("transactionsLast7Days", fillLast7Days(statsDAO.getTransactionCountLast7Days()));
            data.put("pendingKycCount", statsDAO.getPendingKycCount());
            data.put("activeDepositsCount", statsDAO.getActiveDepositsCount());
            data.put("totalDepositVolume", statsDAO.getTotalDepositVolume());
            data.put("activeLoansCount", statsDAO.getActiveLoansCount());
            data.put("openComplaintsCount", statsDAO.getOpenComplaintsCount());
            data.put("kycByStatus", statsDAO.getKycCountByStatus());
            // Reverse monthlyRegistrations so oldest month appears left-to-right
            Map<String, Integer> rawMonthly = statsDAO.getMonthlyRegistrations();
            java.util.List<String> keys = new java.util.ArrayList<String>(rawMonthly.keySet());
            java.util.Collections.reverse(keys);
            Map<String, Integer> monthlyOrdered = new LinkedHashMap<String, Integer>();
            for (int i = 0; i < keys.size(); i++) {
                monthlyOrdered.put(keys.get(i), rawMonthly.get(keys.get(i)));
            }
            data.put("monthlyRegistrations", monthlyOrdered);
            return data;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }

    // The query returns only days that HAVE transactions. This method makes a Map
    // of all 7 days (oldest first) and puts 0 for the days without transactions.
    private Map<String, Integer> fillLast7Days(Map<String, Integer> fromDatabase) {
        Map<String, Integer> result = new LinkedHashMap<String, Integer>();
        for (int daysAgo = 6; daysAgo >= 0; daysAgo--) {
            String day = LocalDate.now().minusDays(daysAgo).toString();   // like 2026-12-06
            Integer count = fromDatabase.get(day);
            if (count == null) {
                result.put(day, 0);
            } else {
                result.put(day, count);
            }
        }
        return result;
    }

    // ================= CUSTOMER DASHBOARD =================

    public Map<String, Object> getCustomerDashboardData(int userId) throws BankException {
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                throw new BankException("User not found.");
            }
            ServiceHelper.removeSecrets(user);

            // accounts and total balance of the ACTIVE accounts
            List<Account> accounts = accountDAO.getAccountsByUserId(userId);
            BigDecimal totalBalance = BigDecimal.ZERO.setScale(2);
            int activeCount = 0;
            for (int i = 0; i < accounts.size(); i++) {
                Account account = accounts.get(i);
                if (Constants.ACCOUNT_ACTIVE.equals(account.getStatus())) {
                    totalBalance = totalBalance.add(account.getBalance());
                    activeCount++;
                }
            }

            // pending loans
            List<Loan> loans = loanDAO.getLoansByUser(userId);
            int pendingLoans = 0;
            for (int i = 0; i < loans.size(); i++) {
                if (Constants.STATUS_PENDING.equals(loans.get(i).getStatus())) {
                    pendingLoans++;
                }
            }

            // pending account requests + pending closure requests
            int pendingRequests = 0;
            List<AccountRequest> accountRequests = requestDAO.getAccountRequestsByUser(userId);
            for (int i = 0; i < accountRequests.size(); i++) {
                if (Constants.STATUS_PENDING.equals(accountRequests.get(i).getStatus())) {
                    pendingRequests++;
                }
            }
            List<ClosureRequest> closureRequests = requestDAO.getClosureRequestsByUser(userId);
            for (int i = 0; i < closureRequests.size(); i++) {
                if (Constants.STATUS_PENDING.equals(closureRequests.get(i).getStatus())) {
                    pendingRequests++;
                }
            }

            data.put("user", user);
            data.put("accounts", accounts);
            data.put("totalBalance", totalBalance);
            data.put("activeAccountCount", activeCount);
            data.put("recentTransactions", transactionDAO.getRecentTransactionsByUser(userId, 8));
            data.put("pendingLoanCount", pendingLoans);
            data.put("pendingRequestCount", pendingRequests);
            data.put("loans", loans);
            data.put("beneficiaries", beneficiaryDAO.getBeneficiariesByUser(userId));
            data.put("monthlyInflow", statsDAO.getUserFlowSum(userId,
                    Constants.TXN_DEPOSIT, Constants.TXN_TRANSFER_CREDIT, true));
            data.put("monthlyOutflow", statsDAO.getUserFlowSum(userId,
                    Constants.TXN_WITHDRAWAL, Constants.TXN_TRANSFER_DEBIT, true));
            data.put("totalInflow", statsDAO.getUserFlowSum(userId,
                    Constants.TXN_DEPOSIT, Constants.TXN_TRANSFER_CREDIT, false));
            data.put("totalOutflow", statsDAO.getUserFlowSum(userId,
                    Constants.TXN_WITHDRAWAL, Constants.TXN_TRANSFER_DEBIT, false));
            data.put("flowByType", statsDAO.getUserAmountByType(userId));
            data.put("transactionsLast7Days", fillLast7Days(statsDAO.getUserTransactionCountLast7Days(userId)));
            data.put("unreadNotifications", statsDAO.getUnreadNotificationsCount(userId));
            return data;
        } catch (SQLException e) {
            throw ServiceHelper.dbError(e);
        }
    }
}
