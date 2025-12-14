<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Все элементы - ${list.name}</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
    <div class="container">
        <h2>Все элементы списка "${list.name}" и его подсписков</h2>
        
        <a href="/lists/${list.id}" class="btn btn-secondary">← Назад к списку</a>
        
        <div class="items-container mt-4">
            <c:if test="${empty allItems}">
                <div class="alert alert-info">В этом списке и его подсписках нет элементов</div>
            </c:if>
            
            <c:forEach items="${allItems}" var="item">
                <div class="item-card">
                    <div class="item-header">
                        <h5>${item.description}</h5>
                        <span class="badge complexity-${item.complexity}">${item.complexity}/10</span>
                    </div>
                    <div class="item-details">
                        <p><strong>Из списка:</strong> ${item.todoList.name}</p>
                        <p><strong>Владелец:</strong> ${item.todoList.owner.username}</p>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
</body>
</html>
