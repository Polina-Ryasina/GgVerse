<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<button type="button" class="btn-back" onclick="window.location.href='${pageContext.request.contextPath}/main'"><
</button>
<div class="container">
    <h1>Админ-панель</h1>
    <a href="${pageContext.request.contextPath}/admin/users">Пользователи</a>
    <a href="${pageContext.request.contextPath}/admin/games">Игры</a>
    <a href="${pageContext.request.contextPath}/admin/reviews">Отзывы</a>
</div>
