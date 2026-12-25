package com.bank.servlet;

import com.bank.dao.UnityDAO;
import com.bank.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/notifications")
public class CustomerNotificationsServlet extends BaseServlet {

    private final UnityDAO unityDAO = new UnityDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        try {
            request.setAttribute("notifications", unityDAO.getNotificationsForUser(user.getUserId()));
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Unable to load notifications.");
        }
        forward(request, response, "customer/notifications.jsp");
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
            if ("readAll".equals(action)) {
                unityDAO.markAllRead(user.getUserId());
                setSuccess(request, "Personal alerts marked as read.");
            } else {
                int id = getIntParam(request, "notificationId");
                unityDAO.markNotificationRead(id, user.getUserId());
                setSuccess(request, "Notification marked as read.");
            }
        } catch (SQLException e) {
            setError(request, "Could not update notification.");
        }
        redirect(request, response, "/notifications");
    }
}
