<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page contentType="text/html;charset=UTF-8" %>
<meta charset="UTF-8">
<script src="<c:url value='/static/js/auth/file-upload-label.js' />"></script>

<h2>Регистрация</h2>

<c:if test="${not empty error}">
    <div class="error">${error}</div>
</c:if>

<form action="registration" method="post" enctype="multipart/form-data">
    <input type="text" name="nickname" placeholder="Введите никнейм" required
           value="${param.nickname != null ? param.nickname : ''}"/>

    <input type="email" name="email" placeholder="Введите email" required value="${param.email}"/>

    <div class="password-wrapper">
        <input type="password" name="password" class="password-field" placeholder="А сюда пароль" required
               minlength="5"/>
    </div>

    <div class="password-wrapper">
        <input type="password" name="passwordRepeat" class="password-field" placeholder="Повторите пароль" required/>
    </div>

    <div class="file-upload-wrapper">
        <label class="file-label">
            <span class="file-name">Выберите фото профиля</span>
            <input type="file" name="avatar" accept="image/*">
        </label>
    </div>

    <textarea name="profileDescription"
              placeholder="Описание профиля (необязательно)">${param.profileDescription != null ? param.profileDescription : ''}</textarea>

    <input type="submit" value="Зарегистрироваться"/>
</form>

<div class="form-footer">
    Уже зарегистрированы? <a href="login">Войти</a>
</div>
