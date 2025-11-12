<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<div id="add-game-modal" class="modal" style="display: ${showModal != null && showModal ? 'flex' : 'none'};">
    <div class="modal-content">
        <h2 id="modal-title">Добавить новую игру</h2>

        <c:if test="${not empty error}">
            <div class="error">${error}</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/admin/games" method="post" enctype="multipart/form-data">
            <input type="text" name="title" placeholder="Введите название игры" required
                   value="${param.title}"/>

            <textarea name="description" placeholder="Введите описание игры" required
                      rows="4">${param.description != null ? param.description : ''}</textarea>

            <input type="text" name="developer" placeholder="Введите разработчика" required
                   value="${param.developer}"/>

            <label for="releaseDate">Дата выхода:</label>
            <input type="date" id="releaseDate" name="releaseDate" required
                   value="${param.releaseDate}"/> <br>

            <label for="rating">Рейтинг:</label>
            <input type="number" step="0.1" min="0" max="10" id="rating" name="rating"
                   placeholder="Введите рейтинг (0–10)" required
                   value="${param.rating}"/>


            <div class="file-upload-wrapper">
                <label class="file-label">
                    <span class="file-name">Выберите обложку</span>
                    <input type="file" name="cover" accept="image/*">
                </label>
            </div>

            <button type="submit" class="btn-primary" id="modal-submit-button">Создать игру</button>
        </form>
    </div>
</div>
