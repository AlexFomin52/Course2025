<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Edit Item - Todo App</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
    <div class="container">
        <h2>Edit Item</h2>
        
        <form action="/items/${item.id}/edit" method="post">
            <div class="form-group">
                <label>Description:</label>
                <input type="text" name="description" value="${item.description}" required>
            </div>
            <div class="form-group">
                <label>Complexity:</label>
                <select name="complexity" required>
                    <c:forEach begin="1" end="10" var="i">
                        <option value="${i}" <c:if test="${item.complexity == i}">selected</c:if>>${i}</option>
                    </c:forEach>
                </select>
            </div>
            <button type="submit" class="btn btn-primary">Save Changes</button>
            <a href="/lists/${list.id}" class="btn btn-secondary">Cancel</a>
        </form>
    </div>
</body>
</html>