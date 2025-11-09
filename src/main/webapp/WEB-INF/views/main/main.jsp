<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>



<div class="page-layout">
   <aside class="sidebar">
       <%--       <t:sidebar /> --%>
         </aside>

         <section class="content">
             <div class="top-bar">
                 <%--   <t:searchbar />
                    <t:usermenu /> --%>
        </div>

        <div class="games-grid">
            <c:forEach var="game" items="${games}">
                <t:game-card
                        id="${game.id}"
                        gameTitle="${game.title}"
                        cover="${game.cover}"
                        gameRating="${game.rating}">
                </t:game-card>
            </c:forEach>
        </div>

             <div class="pagination">
                 <c:if test="${pageCount > 1}">

                     <a href="?page=${currentPage > 1 ? currentPage - 1 : 1}">&lt;-</a>

                     <c:forEach var="i" begin="1" end="${pageCount > 3 ? 3 : pageCount}">
                         <a href="?page=${i}" class="${i == currentPage ? 'active' : ''}">${i}</a>
                     </c:forEach>

                     <c:if test="${pageCount > 3}">
                         <span>...</span>
                         <a href="?page=${pageCount}">${pageCount}</a>
                     </c:if>

                     <a href="?page=${currentPage < pageCount ? currentPage + 1 : pageCount}">-&gt;</a>
                 </c:if>
             </div>
    </section>
</div>
