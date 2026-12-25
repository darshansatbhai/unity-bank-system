<%-- FILE: src/main/webapp/WEB-INF/views/error/500.jsp
     Error page for HTTP 500 (mapped in web.xml).
     No technical details are shown to the user (the real error is only in the Tomcat log).
     session="false" = this page does not create a session. --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" session="false" %>
<!DOCTYPE html>
<html lang="en">
<head>
<link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/favicon.svg">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>500 - Something Went Wrong | Unity Bank</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=20261225u3">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/error.css">

<link rel="manifest" href="${pageContext.request.contextPath}/manifest.webmanifest">
<link rel="apple-touch-icon" href="${pageContext.request.contextPath}/icons/apple-touch-icon.png">
<meta name="theme-color" content="#0c1b30">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="default">
<meta name="apple-mobile-web-app-title" content="Unity Bank">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/pwa.css?v=20261225u4">
</head>
<body class="error-page">
    <main class="error-card">
        <div class="brand"><span class="brand-mark"><svg class="icon" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 2.5c.7 5.3 2.7 7.3 9.5 9.5-6.8 2.2-8.8 4.2-9.5 9.5-.7-5.3-2.7-7.3-9.5-9.5 6.8-2.2 8.8-4.2 9.5-9.5z"/></svg></span>Unity Bank</div>
        <div class="error-code">500</div>
        <h1>Something Went Wrong</h1>
        <p>Sorry, our system could not complete your request. This is a problem on our side. If you were doing a transaction, please check your transaction history before trying again.</p>
        <a class="btn" href="${pageContext.request.contextPath}/">Back to Home</a>
    </main>
</body>
</html>
