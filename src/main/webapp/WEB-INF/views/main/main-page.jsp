<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags/main-fragments" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<c:set var="pageCss" value="${fn:split('page-styles/main-page.css,page-items/game-card.css,fragments/searchbar.css,fragments/sidebar.css,fragments/usermenu.css,page-styles/game-info.css,page-items/filter-menu.css', ',')}" scope="request"/>
<div class="page-layout">
    <aside class="sidebar">
        <t:sidebar />
    </aside>

    <section class="content">
        <div class="top-bar">
            <t:searchbar />
            <t:usermenu />
        </div>
        <t:filter-menu />
        <c:choose>
            <c:when test="${pageTitle eq 'Главная — GgVerse'}">
                <jsp:include page="/WEB-INF/views/main/game-list.jsp" />
                <script src="${pageContext.request.contextPath}/static/js/filter-menu.js"></script>
            </c:when>
            <c:otherwise>
                <jsp:include page="/WEB-INF/views/main/game-info.jsp" />
                <script src="${pageContext.request.contextPath}/static/js/filter-menu.js"></script>
            </c:otherwise>
        </c:choose>
    </section>
</div>
