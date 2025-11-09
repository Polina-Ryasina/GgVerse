<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<meta charset="UTF-8">

<h2>Авторизация</h2>

<c:if test="${not empty error}">
    <div class="error">${error}</div>
</c:if>

<form action="login" method="post">
    <input type="email" name="email" placeholder="Email" required />
    <div class="password-wrapper">
    <input type="password" name="password" class="password-field" placeholder="Пароль" required />
    </div>
    <input type="submit" value="Войти"/>
</form>

<div class="form-footer">
    Еще не зарегистрированы? <a href="registration">Зарегистрироваться</a>
</div>
