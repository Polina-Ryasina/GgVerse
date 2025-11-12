<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib tagdir="/WEB-INF/tags" prefix="t" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<div class="profile-container">

    <button type="button" class="back-btn" onclick="history.back()">&lt;</button>

    <div class="header">
        <img src="${userProfile.avatar}" class="avatar">
        <div class="user-info">
            <h2>${userProfile.nickname}</h2>
            <c:if test="${sessionScope.user != null && sessionScope.user.id == userProfile.id}">
                <form action="${pageContext.request.contextPath}/logout" method="get">
                    <button class="logout-btn">Выйти</button>
                </form>
            </c:if>
            <c:if test="${sessionScope.user != null && sessionScope.user.id == userProfile.id && sessionScope.user.role == 'ADMIN'}">
                <form action="${pageContext.request.contextPath}/admin" method="get">
                    <button class="admin-btn">Админка</button>
                </form>
            </c:if>
        </div>
    </div>

    <div class="favorites-section">
        <div class="section-title">Последние добавленные в избранное игры</div>
        <div class="last-favourites">
            <c:choose>
                <c:when test="${not empty lastFavouriteGames}">
                    <c:forEach var="game" items="${lastFavouriteGames}">
                        <div class="game" data-url="${pageContext.request.contextPath}/game?id=${game.id}">
                            <t:game-card
                                    id="${game.id}"
                                    gameTitle="${game.title}"
                                    cover="${game.cover}"
                                    gameRating="${game.rating}"/>
                        </div>
                    </c:forEach>
                    <c:if test="${fn:length(allFavouriteGames) > 3}">
                        <button class="show-more-games-btn" id="show-more-games-btn">→</button>
                    </c:if>
                </c:when>
                <c:otherwise>
                    <p class="nothing">Еще нет понравившихся игр</p>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="recommendations-section">
        <div class="section-title">Рекомендованные игры</div>
        <div class="recommended-games">
            <c:choose>
                <c:when test="${not empty lastFavouriteGames}">
                    <c:forEach var="game" items="${recommendedGames}">
                        <div class="game" data-url="${pageContext.request.contextPath}/game?id=${game.id}">
                            <t:game-card
                                    id="${game.id}"
                                    gameTitle="${game.title}"
                                    cover="${game.cover}"
                                    gameRating="${game.rating}"/>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <p class="nothing">Система не может распознать интересующие вас игры 👾</p>
                </c:otherwise>
            </c:choose>
        </div>
    </div>


    <div class="reviews-section">
        <div class="section-title">Последние оставленные комментарии</div>
        <div class="last-reviews">
            <c:choose>
                <c:when test="${not empty lastUserReviews}">
                    <c:forEach var="review" items="${lastUserReviews}">
                        <t:review reviewNickname="${review.nickname}"
                                  reviewGameName="${review.gameName}"
                                  reviewGameId="${review.gameId}"
                                  showGameName="true"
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
                    <c:if test="${fn:length(allUserReviews) > 5}">
                        <button class="show-more-reviews-btn" id="show-more-reviews-btn">→</button>
                    </c:if>
                </c:when>
                <c:otherwise>
                    <p class="nothing">Еще нет комментариев</p>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

</div>

<jsp:include page="/WEB-INF/views/profile/show-more-games.jsp" />
<jsp:include page="/WEB-INF/views/profile/show-more-reviews.jsp" />

<script>
    const contextPath = "${pageContext.request.contextPath}";
</script>
<script src="<c:url value='/static/js/review-buttons/edit-form-show.js' />"></script>
<script src="<c:url value='/static/js/review-buttons/delete-review-button.js' />"></script>
<script src="<c:url value='/static/js/game-buttons/card-buttons-proccessing.js' />"></script>
<script src="<c:url value='/static/js/profile-buttons/show-more-games-modal.js' />"></script>
<script src="<c:url value='/static/js/profile-buttons/show-more-reviews-modal.js' />"></script>