package com.bank.servlet;

import com.bank.model.User;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * UpiQrServlet.java        URL: /upi-qr?pa=aarav@unity&pn=Aarav+Deshmukh&am=500
 * Uses ZXing Core to generate a REAL scannable ISO/IEC 18004 SVG QR code
 * containing a standard-formatted unitypay:// / upi:// demo URI.
 */
@WebServlet("/upi-qr")
public class UpiQrServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = requireCustomer(request, response);
        if (user == null) {
            return;
        }
        String pa = getText(request, "pa");
        String pn = getText(request, "pn");
        String am = getText(request, "am");
        if (pa.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing pa parameter");
            return;
        }
        StringBuilder payload = new StringBuilder("upi://pay?pa=")
                .append(URLEncoder.encode(pa, StandardCharsets.UTF_8))
                .append("&pn=").append(URLEncoder.encode(pn.isEmpty() ? "Unity Bank Demo" : pn, StandardCharsets.UTF_8))
                .append("&cu=INR&tn=").append(URLEncoder.encode("UNITY-DEMO-NOT-REAL", StandardCharsets.UTF_8));
        if (!am.isEmpty() && am.matches("^[0-9]+(\\.[0-9]{1,2})?$")) {
            payload.append("&am=").append(am);
        }

        try {
            Map<EncodeHintType, Object> hints = new HashMap<EncodeHintType, Object>();
            hints.put(EncodeHintType.MARGIN, 1);
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(payload.toString(), BarcodeFormat.QR_CODE, 220, 220, hints);
            int size = matrix.getWidth();

            response.setContentType("image/svg+xml; charset=UTF-8");
            response.setHeader("Cache-Control", "private, max-age=300");
            PrintWriter out = response.getWriter();
            out.print("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 " + size + " " + size + "\" width=\"220\" height=\"220\" shape-rendering=\"crispEdges\">");
            out.print("<rect width=\"" + size + "\" height=\"" + size + "\" fill=\"#ffffff\"/>");
            out.print("<path fill=\"#10233f\" d=\"");
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    if (matrix.get(x, y)) {
                        out.print("M" + x + "," + y + "h1v1h-1z");
                    }
                }
            }
            out.print("\"/></svg>");
            out.flush();
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "QR generation failed");
        }
    }
}
