<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib tagdir="/WEB-INF/tags" prefix="t" %>

<div id="show-more-games-modal" class="modal">
    <div class="modal-content">
        <h3>Понравившиеся игры</h3>
        <div id="all-games-list">
            <c:forEach var="game" items="${allFavouriteGames}">
                <div class="game" data-url="${pageContext.request.contextPath}/game?id=${game.id}">
                    <t:game-card
                            id="${game.id}"
                            gameTitle="${game.title}"
                            cover="${game.cover}"
                            gameRating="${game.rating}"/>
                </div>
            </c:forEach>
        </div>
    </div>
</div>