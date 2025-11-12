<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<div id="add-review-modal" class="modal" style="display: ${showReviewModal != null && showReviewModal ? 'flex' : 'none'};">
    <div class="modal-content">
        <h2 id="modal-title">Редактировать отзыв</h2>

        <c:if test="${not empty error}">
            <div class="error">${error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/admin/reviews" method="post">
            <label for="rating">Рейтинг:</label>
            <input type="number" step="1" min="1" max="5" id="rating" name="rating"
                   placeholder="Оценка (1–10)" required
                   value="${param.rating}"/>

            <label for="reviewText">Текст отзыва:</label>
            <textarea id="reviewText" name="reviewText" placeholder="Поделитесь своим мнением..." required
                      rows="4">${param.reviewText != null ? param.reviewText : ''}</textarea>

            <button type="submit" class="btn-primary" id="modal-submit-button">Сохранить изменения</button>
        </form>
    </div>
</div>
