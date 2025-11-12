<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<div class="container">

    <button type="button" class="btn-back" onclick="window.location.href='${pageContext.request.contextPath}/admin'"><</button>

    <h1>Игры</h1>
    <button type="button" class="btn-primary" id="open-game-form-modal">
        Добавить новую игру
    </button>

    <table class="admin-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>Название</th>
            <th>Описание</th>
            <th>Разработчик</th>
            <th>Дата выхода</th>
            <th>Рейтинг</th>
            <th>Действия</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="game" items="${games}">
            <tr>
                <td><c:out value="${game.id}"/></td>
                <td><c:out value="${game.title}"/></td>
                <td><c:out value="${game.description}"/></td>
                <td><c:out value="${game.developer}"/></td>
                <td><c:out value="${game.releaseDate}"/></td>
                <td><c:out value="${game.rating}"/></td>
                <td>
                    <button type="button" class="btn-edit"
                            data-id="${game.id}"
                            data-title="${game.title}"
                            data-description="${game.description}"
                            data-developer="${game.developer}"
                            data-releaseDate="${game.releaseDate}"
                            data-cover="${game.cover}"
                            data-rating="${game.rating}">
                        Редактировать
                    </button>

                    <form action="${pageContext.request.contextPath}/admin/games/delete" method="post" style="display:inline;">
                        <input type="hidden" name="id" value="${game.id}"/>
                        <button type="submit" class="btn-delete"
                                onclick="return confirm('Вы уверены, что хотите удалить игру?')">Удалить
                        </button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/admin/modals/game-form-modal.jsp" />

<script>
    const contextPath = "${pageContext.request.contextPath}";
</script>
<script src="<c:url value='/static/js/admin/game-form-modal.js' />"></script>
