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
                <div class="star-rating" data-review-id="new-review">
                    <span class="star" data-value="1">★</span>
                    <span class="star" data-value="2">★</span>
                    <span class="star" data-value="3">★</span>
                    <span class="star" data-value="4">★</span>
                    <span class="star" data-value="5">★</span>
                </div>
                <input type="hidden" name="rating" id="rating-new-review" value="5">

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
        <c:if test="${reviewPageCount > 1}">
        <div class="pagination">
            <c:set var="window" value="3"/>
            <c:set var="start" value="${currentReviewPage - 1}"/>
            <c:set var="end" value="${currentReviewPage + 1}"/>
            <c:if test="${start < 1}">
                <c:set var="start" value="1"/>
            </c:if>
            <c:if test="${end > reviewPageCount}">
                <c:set var="end" value="${reviewPageCount}"/>
            </c:if>
            <c:url var="prevUrl" value="/game">
                <c:param name="id" value="${game.id}"/>
                <c:param name="page" value="${currentReviewPage > 1 ? currentReviewPage - 1 : 1}"/>
            </c:url>
            <a href="${prevUrl}">&lt;-</a>
            <c:if test="${start > 1}">
                <c:url var="firstUrl" value="/game">
                    <c:param name="id" value="${game.id}"/>
                    <c:param name="page" value="1"/>
                </c:url>
                <a href="${firstUrl}">1</a>
                <span>...</span>
            </c:if>
            <c:forEach var="i" begin="${start}" end="${end}">
                <c:url var="pageUrl" value="/game">
                    <c:param name="id" value="${game.id}"/>
                    <c:param name="page" value="${i}"/>
                </c:url>
                <a href="${pageUrl}" class="${i == currentReviewPage ? 'active' : ''}">${i}</a>
            </c:forEach>
            <c:if test="${end < reviewPageCount}">
                <span>...</span>
                <c:url var="lastUrl" value="/game">
                    <c:param name="id" value="${game.id}"/>
                    <c:param name="page" value="${reviewPageCount}"/>
                </c:url>
                <a href="${lastUrl}">${reviewPageCount}</a>
            </c:if>
            <c:url var="nextUrl" value="/game">
                <c:param name="id" value="${game.id}"/>
                <c:param name="page"
                         value="${currentReviewPage < reviewPageCount ? currentReviewPage + 1 : reviewPageCount}"/>
            </c:url>
            <a href="${nextUrl}">-&gt;</a>
        </div>
        </c:if>
</section>

<script>
    const contextPath = "${pageContext.request.contextPath}";
</script>
<script src="<c:url value='/static/js/review-buttons/edit-form-show.js' />"></script>
<script src="<c:url value='/static/js/review-buttons/delete-review-button.js' />"></script>
<script src="<c:url value='/static/js/game-buttons/card-buttons-proccessing.js' />"></script>
<script src="<c:url value='/static/js/review-buttons/star-rating.js' />"></script>
