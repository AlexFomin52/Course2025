<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div class="nav-bar">
    <div class="nav-content">
        <a href="/lists" class="nav-brand">📝 Список дел</a>
        <div class="nav-user">
            <span>Привет, ${user.username}!</span>
            <form action="/logout" method="post" style="display: inline;">
                <button type="submit" class="btn btn-secondary btn-small">Выйти</button>
            </form>
        </div>
    </div>
</div>