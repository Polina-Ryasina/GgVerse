<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<section class="content">
    <div class="games-list">
        <c:forEach var="game" items="${games}">
            <div class="game" data-url="${pageContext.request.contextPath}/game?id=${game.id}">
                <t:game-card
                        id="${game.id}"
                        gameTitle="${game.title}"
                        cover="${game.cover}"
                        gameRating="${game.rating}">
                </t:game-card>
            </div>
        </c:forEach>
    </div>
</section>

<div class="pagination">
    <c:set var="window" value="3"/>
    <c:set var="start" value="${currentPage - 1}"/>
    <c:set var="end" value="${currentPage + 1}"/>

    <c:if test="${start < 1}">
        <c:set var="start" value="1"/>
    </c:if>
    <c:if test="${end > pageCount}">
        <c:set var="end" value="${pageCount}"/>
    </c:if>

    <c:if test="${pageCount > 1}">
        <c:url var="prevUrl" value="/main">
            <c:param name="page" value="${currentPage > 1 ? currentPage - 1 : 1}" />
            <c:if test="${not empty param.search}">
                <c:param name="search" value="${param.search}" />
            </c:if>
            <c:forEach var="g" items="${paramValues.genres}">
                <c:param name="genres" value="${g}" />
            </c:forEach>
            <c:if test="${not empty param.releaseSort}">
                <c:param name="releaseSort" value="${param.releaseSort}" />
            </c:if>
            <c:if test="${not empty param.ratingSort}">
                <c:param name="ratingSort" value="${param.ratingSort}" />
            </c:if>
        </c:url>
        <a href="${prevUrl}">&lt;-</a>

        <c:if test="${start > 1}">
            <c:url var="firstUrl" value="/main">
                <c:param name="page" value="1" />
                <c:if test="${not empty param.search}">
                    <c:param name="search" value="${param.search}" />
                </c:if>
                <c:forEach var="g" items="${paramValues.genres}">
                    <c:param name="genres" value="${g}" />
                </c:forEach>
                <c:if test="${not empty param.releaseSort}">
                    <c:param name="releaseSort" value="${param.releaseSort}" />
                </c:if>
                <c:if test="${not empty param.ratingSort}">
                    <c:param name="ratingSort" value="${param.ratingSort}" />
                </c:if>
            </c:url>
            <a href="${firstUrl}">1</a>
            <span>...</span>
        </c:if>

        <c:forEach var="i" begin="${start}" end="${end}">
            <c:url var="pageUrl" value="/main">
                <c:param name="page" value="${i}" />
                <c:if test="${not empty param.search}">
                    <c:param name="search" value="${param.search}" />
                </c:if>
                <c:forEach var="g" items="${paramValues.genres}">
                    <c:param name="genres" value="${g}" />
                </c:forEach>
                <c:if test="${not empty param.releaseSort}">
                    <c:param name="releaseSort" value="${param.releaseSort}" />
                </c:if>
                <c:if test="${not empty param.ratingSort}">
                    <c:param name="ratingSort" value="${param.ratingSort}" />
                </c:if>
            </c:url>
            <a href="${pageUrl}" class="${i == currentPage ? 'active' : ''}">${i}</a>
        </c:forEach>

        <c:if test="${end < pageCount}">
            <span>...</span>
            <c:url var="lastUrl" value="/main">
                <c:param name="page" value="${pageCount}" />
                <c:if test="${not empty param.search}">
                    <c:param name="search" value="${param.search}" />
                </c:if>
                <c:forEach var="g" items="${paramValues.genres}">
                    <c:param name="genres" value="${g}" />
                </c:forEach>
                <c:if test="${not empty param.releaseSort}">
                    <c:param name="releaseSort" value="${param.releaseSort}" />
                </c:if>
                <c:if test="${not empty param.ratingSort}">
                    <c:param name="ratingSort" value="${param.ratingSort}" />
                </c:if>
            </c:url>
            <a href="${lastUrl}">${pageCount}</a>
        </c:if>

        <c:url var="nextUrl" value="/main">
            <c:param name="page" value="${currentPage < pageCount ? currentPage + 1 : pageCount}" />
            <c:if test="${not empty param.search}">
                <c:param name="search" value="${param.search}" />
            </c:if>
            <c:forEach var="g" items="${paramValues.genres}">
                <c:param name="genres" value="${g}" />
            </c:forEach>
            <c:if test="${not empty param.releaseSort}">
                <c:param name="releaseSort" value="${param.releaseSort}" />
            </c:if>
            <c:if test="${not empty param.ratingSort}">
                <c:param name="ratingSort" value="${param.ratingSort}" />
            </c:if>
        </c:url>
        <a href="${nextUrl}">-&gt;</a>
    </c:if>
</div>

<script>
    const contextPath = "${pageContext.request.contextPath}";
</script>

<script src="${pageContext.request.contextPath}/static/js/game-buttons/card-buttons-proccessing.js"></script>
