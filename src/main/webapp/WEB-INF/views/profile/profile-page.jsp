<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<meta charset="UTF-8">

<div class="profile-page">
    <div class="profile-header">
        <div class="profile-info">
            <img class="avatar" src="<c:out value='${user.avatarUrl}'/>" alt="Аватар">
            <div class="profile-text">
                <h2><c:out value="${user.nickname}" /></h2>
                <p><c:out value="${user.description}" /></p>
                <c:if test="${user.role == 'ADMIN'}">
                    <span class="role-badge">ADMIN</span>
                </c:if>
            </div>
        </div>
        <div class="profile-actions">
            <form method="get" action="<c:url value='/logout'/>">
                <button type="submit" class="btn-logout">Выйти</button>
            </form>
        </div>
    </div>

    <section class="favorites">
        <h3>Последние добавленные в избранное игры</h3>
        <div class="game-list">
            <c:forEach var="game" items="${favoriteGames}">
                <div class="game-card">
                    <img src="<c:out value='${game.coverUrl}'/>" alt="Обложка">
                    <p><c:out value="${game.title}" /></p>
                </div>
            </c:forEach>
        </div>
    </section>

    <section class="comments">
        <h3>Последние оставленные комментарии</h3>
        <div class="comment-list">
            <c:forEach var="comment" items="${userComments}">
                <div class="comment-card">
                    <h4><c:out value="${comment.gameTitle}" /></h4>
                    <p><c:out value="${comment.text}" /></p>
                </div>
            </c:forEach>
        </div>
    </section>
</div>
