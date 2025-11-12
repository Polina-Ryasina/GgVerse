<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<div class="container">

    <button type="button" class="btn-back" onclick="window.location.href='${pageContext.request.contextPath}/admin'"><</button>

    <h1>Отзывы</h1>

    <table class="admin-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>Пользователь</th>
            <th>Игра</th>
            <th>Рейтинг</th>
            <th>Текст отзыва</th>
            <th>Дата создания</th>
            <th>Действия</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="review" items="${reviews}">
            <tr>
                <td><c:out value="${review.id}"/></td>
                <td><c:out value="${review.nickname}"/></td>
                <td><c:out value="${review.gameName }"/></td>
                <td><c:out value="${review.rating}"/></td>
                <td><c:out value="${review.reviewText}"/></td>
                <td><c:out value="${review.formattedDate}"/></td>
                <td>
                    <button type="button" class="btn-edit"
                            data-id="${review.id}"
                            data-user-id="${review.userId}"
                            data-game-id="${review.gameId}"
                            data-rating="${review.rating}"
                            data-text="${review.reviewText}">
                        Редактировать
                    </button>

                    <form action="${pageContext.request.contextPath}/admin/reviews/delete" method="post" style="display:inline;">
                        <input type="hidden" name="id" value="${review.id}"/>
                        <button type="submit" class="btn-delete"
                                onclick="return confirm('Вы уверены, что хотите удалить отзыв?')">Удалить
                        </button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/admin/modals/review-form-modal.jsp" />

<script>
    const contextPath = "${pageContext.request.contextPath}";
</script>
<script src="<c:url value='/static/js/admin/review-form-modal.js' />"></script>
