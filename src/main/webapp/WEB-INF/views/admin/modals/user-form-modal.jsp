<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<script src="<c:url value='/static/js/auth/file-upload-label.js' />"></script>

<div id="add-user-modal" class="modal" style="display: ${showModal != null && showModal ? 'flex' : 'none'};">
    <div class="modal-content">
        <h2 id="modal-title">Добавить нового пользователя</h2>

        <c:if test="${not empty error}">
            <div class="error">${error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/admin/users" method="post" enctype="multipart/form-data">
            <input type="text" name="nickname" placeholder="Введите никнейм" required
                   value="${param.nickname}"/>

            <input type="email" name="email" placeholder="Введите email" required value="${param.email}"/>

            <div class="password-wrapper">
                <input type="password" name="password" class="password-field" placeholder="А сюда пароль" required
                       minlength="5"/>
            </div>

            <div class="password-wrapper">
                <input type="password" name="passwordRepeat" class="password-field" placeholder="Повторите пароль" required/>
            </div>

            <label class="role">Роль:</label>
            <select name="role" id="role" required>
                <option value="USER" ${param.role eq 'USER' || param.role eq '' ? 'selected' : ''}>USER</option>
                <option value="ADMIN" ${param.role eq 'ADMIN' ? 'selected' : ''}>ADMIN</option>
            </select>

            <div class="file-upload-wrapper">
                <label class="file-label">
                    <span class="file-name">Выберите фото профиля</span>
                    <input type="file" name="avatar" accept="image/*">
                </label>
            </div>

            <textarea name="profileDescription"
                      placeholder="Описание профиля (необязательно)">${param.profileDescription != null ? param.profileDescription : ''}</textarea>

            <button type="submit" class="btn-primary" id="modal-submit-button">Создать пользователя</button>
        </form>
    </div>
</div>