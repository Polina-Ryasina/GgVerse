<%@ tag pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>


<div class="sidebar-menu">
    <a href="#"
       class="sidebar-btn"
       data-tooltip="Фильтр игр"
       id="filter-sidebar-btn">
        🎚️
    </a>
    <t:filter-menu />

    <a href="#"
       class="sidebar-btn"
       data-tooltip="Тест"
       onclick="alert('Тест пока не реализован'); return false;">
        🧠
    </a>
</div>