<%@ tag language="java" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions"%>

<div class="filter-container" id="filter-container">

    <form id="filter-menu" class="filter-menu" method="get" action="">
        <h3>Жанры</h3>
        <c:forEach var="genre" items="${allGenres}">
            <label>
                <input type="checkbox" name="genres" value="${genre.name}"
                       <c:if test="${param.genres != null && fn:contains(param.genres, genre.name)}">checked</c:if>>
                    ${genre.name}
            </label>
        </c:forEach>

        <h3>Сортировка по дате</h3>
        <select name="releaseSort">
            <option value="">-- Не сортировать --</option>
            <option value="newest" <c:if test="${param.releaseSort == 'newest'}">selected</c:if>>Сначала новые</option>
            <option value="oldest" <c:if test="${param.releaseSort == 'oldest'}">selected</c:if>>Сначала старые</option>
        </select>

        <h3>Сортировка по рейтингу</h3>
        <select name="ratingSort">
            <option value="">-- Не сортировать --</option>
            <option value="desc" <c:if test="${param.ratingSort == 'desc'}">selected</c:if>>По убыванию</option>
            <option value="asc" <c:if test="${param.ratingSort == 'asc'}">selected</c:if>>По возрастанию</option>
        </select>

        <input type="hidden" name="page" value="1">
        <button type="submit">Применить</button>
    </form>
</div>
