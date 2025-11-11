<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="isFavourite" value="false"/>
<c:forEach var="fav" items="${favourites}">
    <c:if test="${fav.gameId == game.id}">
        <c:set var="isFavourite" value="true"/>
    </c:if>
</c:forEach>


<button type="button" class="back-btn" onclick="history.back()">&lt;</button>

<section class="content">
    <div class="game-detail">
        <div class="cover">
            <img src="${game.cover}" alt="${game.title}"/>
            <button class="fav-btn" data-id="${game.id}" data-fav="${isFavourite}">
                <c:choose>
                    <c:when test="${isFavourite}">
                        Убрать из избранного ❤️
                    </c:when>
                    <c:otherwise>
                        Добавить в избранное 💜
                    </c:otherwise>
                </c:choose></button>
        </div>

        <div class="info">
            <h1>${game.title}</h1>
            <p><strong>Дата выхода:</strong> <c:out value="${game.releaseDate}"/></p>
            <p><strong>Разработчик:</strong> <c:out value="${game.developer}"/></p>
            <p><strong>Жанры:</strong>
                <c:forEach var="genre" items="${genres}" varStatus="status">
                    ${genre.name}<c:if test="${!status.last}">, </c:if>
                </c:forEach>
            </p>
            <p><strong>Рейтинг:</strong> ${game.rating}</p>
            <p><strong>Описание:</strong> ${game.description}</p>
        </div>
    </div>
    <div class="reviews-section">
        <h2>Комментарии</h2>

        <div class="review">
            <form id="reviewForm" method="post">
                <input type="hidden" name="gameId" value="${game.id}"/>

                <label for="rating"><strong>Оценка:</strong></label>
                <select id="rating" name="rating" required>
                    <option value="5">5 ★</option>
                    <option value="4">4 ★</option>
                    <option value="3">3 ★</option>
                    <option value="2">2 ★</option>
                    <option value="1">1 ★</option>
                </select>

                <label for="reviewText"><strong>Комментарий:</strong></label>
                <textarea id="reviewText" name="reviewText"></textarea>

                <button type="submit" class="send-btn">Отправить</button>
            </form>
        </div>

        <c:forEach var="review" items="${reviews}">
            <t:review reviewNickname="${review.nickname}"
                      reviewGameName="${review.gameName}"
                      reviewGameId="${review.gameId}"
                      showGameName="false"
                      reviewRating="${review.rating}"
                      reviewFormattedDate="${review.formattedDate}"
                      reviewText="${review.reviewText}"
                      reviewUserId="${review.userId}"
                      reviewId="${review.id}"
                      currentUserId="${sessionScope.user.id}"
                      currentUser="${sessionScope.user}"
                      avatar="${review.avatar}"
                      contextPath="${pageContext.request.contextPath}"/>
        </c:forEach>
    </div>
</section>

<script>
    const contextPath = "${pageContext.request.contextPath}";
</script>
<script src="<c:url value='/static/js/edit-form-show.js' />"></script>
<script src="<c:url value='/static/js/delete-review-button.js' />"></script>
<script src="<c:url value='/static/js/card-buttons-proccessing.js' />"></script>
