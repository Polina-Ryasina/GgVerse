<%@ tag language="java" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ attribute name="id" required="true" %>
<%@ attribute name="gameTitle" required="true" %>
<%@ attribute name="cover" required="true" %>
<%@ attribute name="gameRating" required="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<div class="game-card">
    <c:url var="coverUrl" value="${cover}" />
    <img src="${coverUrl}" alt="${gameTitle}" class="game-cover" />
    <div class="game-info">
        <span class="game-title"><c:out value="${gameTitle}" /></span>
        <span class="game-rating"><c:out value="${gameRating}" /> ★</span>
        <button class="fav-btn" data-id="${id}">
            <img src="${pageContext.request.contextPath}/images/icon-fav.png" alt="Добавить в избранное">
        </button>
    </div>
</div>
