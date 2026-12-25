package com.bank.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * SecurityHeadersFilter.java
 * Package: com.bank.filter
 * Place at: src/main/java/com/bank/filter/SecurityHeadersFilter.java
 *
 * WHAT IS A FILTER?
 * A filter is a Java class that runs BEFORE a request reaches a servlet (and again
 * when the response goes back). Here it is used to add security headers to
 * EVERY response, so we do not have to write them in each of the 26 servlets.
 *
 * Mapped to "/*" in web.xml (all URLs, including error pages).
 *
 * The headers added (each one stops one type of attack):
 *   X-Content-Type-Options : browser must not guess the file type (stops MIME sniffing)
 *   X-Frame-Options        : our pages cannot be shown inside a frame of ANOTHER
 *                            website (stops clickjacking)
 *   Referrer-Policy        : the full page URL is not sent to other websites
 *   Content-Security-Policy: the browser may load CSS, JavaScript and images only
 *                            from our own website (reduces the damage of XSS)
 *   Permissions-Policy     : camera, microphone and location are switched off
 *   Strict-Transport-Security : only added when the request is HTTPS
 *
 * NOTE: "no-cache" headers are NOT added here, because BaseServlet already
 * adds them for every servlet page.
 */
public class SecurityHeadersFilter implements Filter {

    // Content Security Policy. If a page needs an image or font from another website
    // (for example Google Fonts), that website must be added here.
    //   default-src 'self'      : everything only from our own website
    //   style-src ... 'unsafe-inline' : our own CSS files + small style="" attributes
    //   script-src 'self'       : JavaScript only from our own .js files
    //                             (so do NOT write JavaScript inside HTML pages / onclick="")
    //   img-src 'self' data:    : our images + small embedded images
    //   frame-ancestors 'self'  : only our own website can frame our pages
    //   form-action 'self'      : forms can be submitted only to our own website
    //   base-uri 'self'         : nobody can change the base URL of the page
    private static final String CONTENT_SECURITY_POLICY =
            "default-src 'self'; "
            + "style-src 'self' 'unsafe-inline'; "
            + "script-src 'self'; "
            + "img-src 'self' data:; "
            + "frame-ancestors 'self'; "
            + "form-action 'self'; "
            + "base-uri 'self'";

    // init() and destroy() are not needed, so we do not write them.

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {

        // The filter methods give us general types; we need the HTTP versions
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        response.setHeader("Content-Security-Policy", CONTENT_SECURITY_POLICY);
        response.setHeader("Permissions-Policy", "camera=(self), microphone=(), geolocation=()");

        // HSTS tells the browser "always use HTTPS for this site".
        // It is useless on plain http://localhost, so it is added only for HTTPS requests.
        if (request.isSecure()) {
            response.setHeader("Strict-Transport-Security", "max-age=31536000");
        }

        // Continue: give the request to the next filter / the servlet
        chain.doFilter(request, response);
    }
}
