package com.bank.servlet;

import com.bank.dao.UnityDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * PublicSiteServlet.java
 * Serves the public Unity Bank website, demo branch directory, Legal Documents, and Policies.
 */
@WebServlet(urlPatterns = {
        "/home", "/about", "/personal-banking", "/business-banking",
        "/products/loans", "/products/deposits", "/products/cards",
        "/contact", "/legal", "/policies"
})
public class PublicSiteServlet extends BaseServlet {

    private final UnityDAO unityDAO = new UnityDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            if ("/home".equals(path)) {
                request.setAttribute("branches", unityDAO.getAllBranches());
                forward(request, response, "public/home.jsp");
                return;
            }
            if ("/about".equals(path) || "/contact".equals(path)) {
                request.setAttribute("branches", unityDAO.getAllBranches());
                request.setAttribute("pageSection", path.substring(1));
                forward(request, response, "public/info.jsp");
                return;
            }
            if ("/legal".equals(path)) {
                request.setAttribute("items", unityDAO.getAllLegal());
                String slug = getText(request, "slug");
                if (!slug.isEmpty()) {
                    Map<String, Object> active = unityDAO.getLegalBySlug(slug);
                    request.setAttribute("activeDoc", active);
                }
                request.setAttribute("docCategory", "legal");
                forward(request, response, "public/legal-policies.jsp");
                return;
            }
            if ("/policies".equals(path)) {
                request.setAttribute("items", unityDAO.getAllPolicies());
                String slug = getText(request, "slug");
                if (!slug.isEmpty()) {
                    Map<String, Object> active = unityDAO.getPolicyBySlug(slug);
                    request.setAttribute("activeDoc", active);
                }
                request.setAttribute("docCategory", "policies");
                forward(request, response, "public/legal-policies.jsp");
                return;
            }
            request.setAttribute("pageSection", path);
            forward(request, response, "public/products.jsp");
        } catch (SQLException e) {
            request.setAttribute("errorMessage", "Unable to load content right now.");
            forward(request, response, "public/home.jsp");
        }
    }
}
