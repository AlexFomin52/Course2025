<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Мои списки - Список дел</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
    <%@ include file="header.jsp" %>
    
    <div class="container">
        <h2>Мои списки дел</h2>
        
        <!-- Create new list -->
        <form action="/lists" method="post" class="form-inline">
            <input type="text" name="name" placeholder="Название нового списка" required>
            <button type="submit" class="btn btn-primary">Создать список</button>
        </form>
        
        <!-- Lists -->
        <div class="lists-container">
            <c:forEach items="${lists.content}" var="list">
                <div class="list-card">
                    <h3><a href="/lists/${list.id}">${list.name}</a></h3>
                    <p>Владелец: ${list.owner.username}</p>
                    <c:if test="${not empty list.sharedUsers}">
                        <p>Поделено с: 
                            <c:forEach items="${list.sharedUsers}" var="sharedUser" varStatus="status">
                                ${sharedUser.username}<c:if test="${not status.last}">, </c:if>
                            </c:forEach>
                        </p>
                    </c:if>
                </div>
            </c:forEach>
        </div>
        
        <!-- Pagination -->
        <div class="pagination">
            <c:if test="${currentPage > 0}">
                <a href="/lists?page=${currentPage - 1}" class="btn">Предыдущая</a>
            </c:if>
            <span>Страница ${currentPage + 1} из ${totalPages}</span>
            <c:if test="${currentPage < totalPages - 1}">
                <a href="/lists?page=${currentPage + 1}" class="btn">Следующая</a>
            </c:if>
        </div>
    </div>
</body>
</html>