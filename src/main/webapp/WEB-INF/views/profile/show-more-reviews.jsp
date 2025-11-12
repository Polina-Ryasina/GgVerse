<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib tagdir="/WEB-INF/tags" prefix="t" %>

<div id="show-more-reviews-modal" class="modal">
    <div class="modal-content">
        <h3>Все комментарии</h3>
        <div id="all-reviews-list">
            <c:forEach var="review" items="${allUserReviews}">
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
        </div>
    </div>
</div>