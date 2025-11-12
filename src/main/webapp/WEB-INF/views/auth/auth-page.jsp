<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<link href="https://fonts.googleapis.com/css2?family=Bebas+Neue&family=Inter:wght@400;500;700&family=Orbitron:wght@700&display=swap" rel="stylesheet">
<link rel="stylesheet" href="<c:url value='/static/css/page-styles/auth-page.css' />">
<script src="<c:url value='/static/js/auth/password-show.js' />"></script>


<meta charset="UTF-8">


<c:set var="action" value="${action != null ? action : 'registration'}" scope="request" />
<c:set var="pageTitle" value="${action == 'registration' ? 'Регистрация' : 'Авторизация'}" scope="request" />
<c:set var="body" value="${action == 'registration' ? '/WEB-INF/views/auth/registration-form.jsp' : '/WEB-INF/views/auth/authorization-form.jsp'}" scope="request" />

<jsp:include page="/WEB-INF/views/layout.jsp" />
