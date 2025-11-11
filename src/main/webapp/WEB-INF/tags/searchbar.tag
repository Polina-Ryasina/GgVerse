<%@ tag pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<div class="searchbar">
    <form action="${pageContext.request.contextPath}/main" method="get">
        <input type="text" name="search" placeholder="Поиск игр..." value="${searchQuery}" />
        <button type="submit">🔍</button>
    </form>
</div>