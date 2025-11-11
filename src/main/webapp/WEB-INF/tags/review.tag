<%@ tag description="Отображение одного отзыва" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ attribute name="reviewNickname" required="true" %>
<%@ attribute name="reviewGameName" required="true" %>
<%@ attribute name="reviewGameId" required="true" %>
<%@ attribute name="reviewRating" required="true" %>
<%@ attribute name="reviewFormattedDate" required="true" %>
<%@ attribute name="reviewId" required="true" %>
<%@ attribute name="reviewText" required="true" %>
<%@ attribute name="reviewUserId" required="true" %>
<%@ attribute name="currentUserId" required="true" %>
<%@ attribute name="currentUser" required="true" %>
<%@ attribute name="contextPath" required="true" %>
<%@ attribute name="avatar" required="true" %>
<%@ attribute name="showGameName" required="true" %>

<div class="review">
    <div class="review-content">
        <img src="${avatar}" alt="${userNickname}" class="avatar"/>
        <div class="review-body">
            <p class="review-header">
                <c:if test="${showGameName}">
                    <strong><a href="${contextPath}/game?id=${reviewGameId}">${reviewGameName}</a> • </strong>
                </c:if>

                <c:choose>
                    <c:when test="${currentUser != null && reviewUserId != currentUserId}">
                        <strong><a href="${contextPath}/profile?id=${reviewUserId}">${reviewNickname}</a>  • </strong>
                    </c:when>
                    <c:otherwise>
                        <strong>${reviewNickname} • </strong>
                    </c:otherwise>
                </c:choose>
                <span class="rating">${reviewRating}★</span>
                <span class="date">${reviewFormattedDate}</span>
            </p>

            <p class="review-text" id="text-${reviewId}">${reviewText}</p>

            <form action="${contextPath}/review/edit" method="post" class="edit-form"
                  id="form-${reviewId}" style="display:none;">
                <input type="hidden" name="id" value="${reviewId}"/>
                <label for="rating-${reviewId}"></label>
                <select id="rating-${reviewId}" name="rating" required>
                    <option value="5" ${reviewRating == 5 ? 'selected' : ''}>5 ★</option>
                    <option value="4" ${reviewRating == 4 ? 'selected' : ''}>4 ★</option>
                    <option value="3" ${reviewRating == 3 ? 'selected' : ''}>3 ★</option>
                    <option value="2" ${reviewRating == 2 ? 'selected' : ''}>2 ★</option>
                    <option value="1" ${reviewRating == 1 ? 'selected' : ''}>1 ★</option>
                </select>
                <textarea name="reviewText">${reviewText}</textarea>
                <div class="edit-form-buttons">
                    <button type="submit">Сохранить</button>
                    <button type="button" class="cancel-btn" data-id="${reviewId}">Отмена</button>
                </div>
            </form>
        </div>
    </div>

    <c:if test="${currentUser != null && reviewUserId == currentUserId}">
        <div class="review-buttons">
            <button type="button" class="edit-btn" data-tooltip="Редактировать комментарий" data-id="${reviewId}">✏️</button>
            <button type="button" class="delete-btn" data-tooltip="Удалить комментарий" data-id="${reviewId}">🗑️</button>
        </div>
    </c:if>
</div>
