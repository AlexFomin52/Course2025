<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>Добро пожаловать - Список дел</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
    <div class="welcome-container">
        <div class="welcome-card">
            <h1>📝 Список дел</h1>
            <p class="welcome-text">Организуйте свои задачи эффективно</p>

            <div class="welcome-features">
                <div class="feature">
                    <h3>✅ Создавайте списки</h3>
                    <p>Создавайте неограниченное количество списков дел</p>
                </div>
                <div class="feature">
                    <h3>📊 Сортируйте по сложности</h3>
                    <p>Оценивайте сложность задач от 1 до 10</p>
                </div>
                <div class="feature">
                    <h3>👥 Совместная работа</h3>
                    <p>Делитесь списками с другими пользователями</p>
                </div>
                <div class="feature">
                    <h3>Вложенные списки</h3>
                    <p>Вкладывайте списки друг в друга</p>
                </div>
            </div>

            <div class="auth-buttons">
                <a href="/login" class="btn btn-primary btn-large">Войти</a>
                <a href="/register" class="btn btn-success btn-large">Зарегистрироваться</a>
            </div>


            <div class="welcome-footer">
                <p>Начните организовывать свои задачи прямо сейчас!</p>
            </div>
        </div>
    </div>
</body>
</html>