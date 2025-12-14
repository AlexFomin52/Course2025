<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Вход - Список дел</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
    <div class="auth-container">
        <div class="auth-card">
            <h2>Вход в систему</h2>

            <form action="/login" method="post">
                <div class="form-group">
                    <label for="username">Имя пользователя:</label>
                    <input type="text" id="username" name="username"
                           placeholder="Введите ваше имя пользователя" required>
                </div>

                <div class="form-group">
                    <label for="password">Пароль:</label>
                    <input type="password" id="password" name="password"
                           placeholder="Введите ваш пароль" required>
                </div>

                <button type="submit" class="btn btn-primary btn-full">Войти</button>
            </form>

            <div class="auth-links">
                <p>Еще нет аккаунта? <a href="/register" class="btn btn-secondary btn-full">Зарегистрируйтесь</a></p>
                <p><a href="/" class="link">← На главную</a></p>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-error">${error}</div>
            </c:if>

            <c:if test="${not empty success}">
                <div class="alert alert-success">${success}</div>
            </c:if>


        </div>
    </div>
</body>
</html>