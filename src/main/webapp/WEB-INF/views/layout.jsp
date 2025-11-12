<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<link href="https://fonts.googleapis.com/css2?family=Bebas+Neue&family=Inter:wght@400;500;700&family=Orbitron:wght@700&display=swap" rel="stylesheet">
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags/main-fragments" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<html lang="ru">
    <head>
        <meta charset="UTF-8">
        <title><c:out value="${pageTitle}" /></title>

        <link rel="stylesheet" href="<c:url value='/static/css/base.css?v=1' />">
        <c:forEach var="cssFile" items="${pageCss}">
            <link rel="stylesheet" href="<c:url value='/static/css/${cssFile}?v=1' />">
        </c:forEach>
    </head>

    <body data-context-path="${pageContext.request.contextPath}">
        <header>
            <t:header/>
        </header>

        <main>
            <div class="main-container">
                <jsp:include page="${body}" />

            </div>
        </main>

        <footer>
            <t:footer/>
        </footer>
    </body>
</html>
