<%@ tag pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<div class="usermenu">
    <img class="avatar" src="${user.avatar}" alt="${user.nickname}"/>
    <button class="usermenu-toggle">▼</button>

    <div class="usermenu-dropdown">
        <div class="dropdown-header">
            <img src="${user.avatar}" alt="${user.nickname}" class="avatar">

            <div class="user-info">
                <span class="nickname">${user.nickname}</span>
            </div>
        </div>

        <div class="dropdown-links">
            <a href="${pageContext.request.contextPath}/profile?id=${sessionScope.user.id}">В профиль</a>
            <a href="${pageContext.request.contextPath}/logout">Выйти</a>
        </div>
    </div>
</div>

<script src="<c:url value='/static/js/usermenu.js' />"></script>
