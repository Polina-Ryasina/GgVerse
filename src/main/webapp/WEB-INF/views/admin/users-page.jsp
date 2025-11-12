<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<div class="container">

    <button type="button" class="btn-back" onclick="window.location.href='${pageContext.request.contextPath}/admin'"><</button>

    <h1>Пользователи</h1>
    <button type="button" class="btn-primary" id="open-user-form-modal">
        Добавить нового пользователя
    </button>

    <table class="admin-table">
        <thead>
        <tr>
            <th>ID</th>
            <th>Никнейм</th>
            <th>Логин</th>
            <th>Роль</th>
            <th>Дата регистрации</th>
            <th>Действия</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="user" items="${users}">
            <tr>
                <td><c:out value="${user.id}"/></td>
                <td><c:out value="${user.nickname}"/></td>
                <td><c:out value="${user.login}"/></td>
                <td><c:out value="${user.role}"/></td>
                <td><c:out value="${user.formattedDate}"/></td>
                <td>
                    <button type="button" class="btn-edit"
                       data-id="${user.id}"
                       data-nickname="${user.nickname}"
                       data-email="${user.login}"
                       data-role="${user.role}"
                       data-profile="${user.profileDescription != null ? user.profileDescription : ''}">
                        Редактировать
                    </button>

                    <form action="${pageContext.request.contextPath}/admin/users/delete" method="post" style="display:inline;">
                        <input type="hidden" name="id" value="${user.id}"/>
                        <button type="submit" class="btn-delete"
                                onclick="return confirm('Вы уверены, что хотите удалить пользователя?')">Удалить
                        </button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>

<jsp:include page="/WEB-INF/views/admin/modals/user-form-modal.jsp" />

<script>
    const contextPath = "${pageContext.request.contextPath}";
</script>
<script src="<c:url value='/static/js/admin/user-form-modal.js' />"></script>
