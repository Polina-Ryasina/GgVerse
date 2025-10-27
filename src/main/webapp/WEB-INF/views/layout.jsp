<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<link href="https://fonts.googleapis.com/css2?family=Bebas+Neue&family=Inter:wght@400;500;700&family=Orbitron:wght@700&display=swap" rel="stylesheet">
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>

<html>
    <head>
        <meta charset="UTF-8">
        <title><c:out value="${pageTitle}"/></title>
        <link rel="stylesheet" href="<c:url value='/static/css/base.css' />">
    </head>

    <body>
        <header>
            <t:header/>
        </header>

        <main>
            <div class="main-container">
                <c:import url="${body}" />
            </div>
        </main>

        <footer>
            <t:footer/>
        </footer>
    </body>
</html>
