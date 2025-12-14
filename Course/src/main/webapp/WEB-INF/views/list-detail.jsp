<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <title>${list.name} - Список дел</title>
    <link rel="stylesheet" href="/css/style.css">
    <style>
        .nested-list {
            margin-left: 30px;
            border-left: 2px solid #ddd;
            padding-left: 15px;
            margin-top: 15px;
            margin-bottom: 15px;
        }

        .nested-level-1 { margin-left: 30px; }
        .nested-level-2 { margin-left: 60px; }
        .nested-level-3 { margin-left: 90px; }
        .nested-level-4 { margin-left: 120px; }
        .nested-level-5 { margin-left: 150px; }

        .list-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20px;
        }

        .toggle-buttons {
            display: flex;
            gap: 10px;
            margin-bottom: 15px;
        }

        .sub-list-card {
            background: #f8f9fa;
            border: 1px solid #dee2e6;
            border-radius: 5px;
            padding: 15px;
            margin-bottom: 15px;
        }

        .sub-list-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 10px;
        }

        .sub-list-title {
            font-size: 1.2em;
            font-weight: bold;
            color: #495057;
        }

        .item-with-nesting {
            position: relative;
            padding-left: 20px;
        }

        .item-with-nesting:before {
            content: "↳";
            position: absolute;
            left: 0;
            color: #6c757d;
        }

        .nesting-indicator {
            display: inline-block;
            width: 20px;
            height: 20px;
            background: #007bff;
            color: white;
            border-radius: 50%;
            text-align: center;
            line-height: 20px;
            font-size: 12px;
            margin-right: 10px;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="list-header">
            <h2>${list.name}</h2>
            <div>
                <a href="/lists" class="btn btn-secondary">← Назад к спискам</a>
            </div>
        </div>

        <!-- Информация о списке -->
        <div class="list-info">
            <p><strong>Владелец:</strong> ${list.owner.username}</p>
            <p><strong>Всего элементов:</strong> ${list.items.size()}</p>
            <p><strong>Подсписков:</strong> ${subLists.size()}</p>
        </div>


        <!-- Сортировка -->
        <div class="sort-options">
            <a href="/lists/${list.id}?sort=asc&showAll=${showAll}" class="btn btn-sm ${sort == 'asc' ? 'btn-primary' : 'btn-outline-primary'}">
                Сортировать ↑ (Легкие → Сложные)
            </a>
            <a href="/lists/${list.id}?sort=desc&showAll=${showAll}" class="btn btn-sm ${sort == 'desc' ? 'btn-primary' : 'btn-outline-primary'}">
                Сортировать ↓ (Сложные → Легкие)
            </a>

        </div>

        <!-- Форма для добавления нового элемента -->
        <c:if test="${list.owner.username == sessionScope.user.username}">
            <div class="add-item-form">
                <h4>Добавить новое дело</h4>
                <form action="/lists/${list.id}/items" method="post" class="form-inline">
                    <input type="text" name="description" placeholder="Описание задачи" required style="flex: 2;">
                    <select name="complexity" required style="flex: 1;">
                        <option value="">Сложность</option>
                        <c:forEach begin="1" end="10" var="i">
                            <option value="${i}">${i} (${i == 1 ? 'Очень легко' : i == 10 ? 'Очень сложно' : ''})</option>
                        </c:forEach>
                    </select>
                    <button type="submit" class="btn btn-primary">Добавить</button>
                </form>
            </div>

            <!-- Расшаривание -->
            <div class="share-form">
                <h4>Поделиться списком</h4>
                <form action="/lists/${list.id}/share" method="post" class="form-inline">
                    <input type="text" name="username" placeholder="Имя пользователя" required>
                    <button type="submit" class="btn btn-warning">Поделиться</button>
                </form>
            </div>
        </c:if>

        <!-- Отображение элементов -->
        <div class="items-section">
            <c:choose>
                <c:when test="${showAll}">
                    <!-- Режим показа всех элементов (включая подсписки) -->
                    <h3>Все элементы (включая подсписки)</h3>
                    <c:forEach items="${allItemsFromSubLists}" var="item">
                        <div class="item-card item-with-nesting">
                            <div class="item-content">
                                <p><strong>${item.description}</strong></p>
                                <p>Сложность:
                                    <span class="complexity-badge complexity-${item.complexity}">
                                        ${item.complexity}/10
                                    </span>
                                </p>
                                <p><small>Из списка: ${item.todoList.name}</small></p>
                            </div>
                            <c:if test="${list.owner.username == sessionScope.user.username && item.todoList.id == list.id}">
                                <div class="item-actions">
                                    <a href="/items/${item.id}/edit" class="btn btn-sm btn-outline-primary">Редактировать</a>
                                    <form action="/items/${item.id}/delete" method="post" style="display: inline;">
                                        <button type="submit" class="btn btn-sm btn-outline-danger">Удалить</button>
                                    </form>
                                </div>
                            </c:if>
                        </div>
                    </c:forEach>
                </c:when>

                <c:otherwise>
                    <!-- Обычный режим: элементы текущего списка + подсписки -->

                    <!-- Элементы текущего списка -->
                    <h3>Элементы этого списка</h3>
                    <c:if test="${empty items}">
                        <div class="alert alert-info">В этом списке пока нет элементов</div>
                    </c:if>

                    <c:forEach items="${items}" var="item">
                        <div class="item-card">
                            <div class="item-content">
                                <p><strong>${item.description}</strong></p>
                                <p>Сложность:
                                    <span class="complexity-badge complexity-${item.complexity}">
                                        ${item.complexity}/10
                                    </span>
                                </p>
                            </div>
                            <c:if test="${list.owner.username == sessionScope.user.username}">
                                <div class="item-actions">
                                    <a href="/items/${item.id}/edit" class="btn btn-sm btn-outline-primary">Редактировать</a>
                                    <form action="/items/${item.id}/delete" method="post" style="display: inline;">
                                        <button type="submit" class="btn btn-sm btn-outline-danger">Удалить</button>
                                    </form>
                                </div>
                            </c:if>
                        </div>
                    </c:forEach>

                    <!-- Подсписки -->
                    <c:if test="${not empty subLists}">
                        <h3>Подсписки</h3>
                        <c:forEach items="${subLists}" var="subList">
                            <div class="sub-list-card nested-list">
                                <div class="sub-list-header">
                                    <div class="sub-list-title">
                                        <span class="nesting-indicator">↪</span>
                                        <a href="/lists/${subList.id}">${subList.name}</a>
                                        <c:if test="${subList.owner.username != list.owner.username}">
                                            <span class="badge badge-info">Поделен</span>
                                        </c:if>
                                    </div>
                                    <div>
                                        <span class="badge badge-secondary">${subList.items.size()} элементов</span>
                                        <c:if test="${not empty subList.subLists}">
                                            <span class="badge badge-primary">${subList.subLists.size()} подсписков</span>
                                        </c:if>
                                    </div>
                                </div>

                                <!-- Элементы подсписка (первые 3) -->
                                <c:if test="${not empty subList.items}">
                                    <div class="sub-list-items">
                                        <h5>Элементы подсписка:</h5>
                                        <c:forEach items="${subList.items}" var="subItem" varStatus="status">
                                            <c:if test="${status.index < 3}">
                                                <div class="item-card item-with-nesting">
                                                    <p>${subItem.description}
                                                        <span class="badge badge-light">${subItem.complexity}/10</span>
                                                    </p>
                                                </div>
                                            </c:if>
                                        </c:forEach>
                                        <c:if test="${subList.items.size() > 3}">
                                            <p class="text-muted">... и еще ${subList.items.size() - 3} элементов</p>
                                        </c:if>
                                    </div>
                                </c:if>

                                <!-- Кнопка для просмотра полного подсписка -->
                                <div class="mt-2">
                                    <a href="/lists/${subList.id}" class="btn btn-sm btn-outline-primary">
                                        Открыть подсписок (${subList.items.size()} элементов)
                                    </a>
                                </div>
                            </div>
                        </c:forEach>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>


        <!-- Кнопка для вложения в другой список -->
        <c:if test="${list.owner.username == sessionScope.user.username && not empty rootLists}">
            <div class="nest-form">
                <h4>Вложить этот список в другой</h4>
                <form action="/lists/${list.id}/nest" method="post" class="form-inline">
                    <select name="parentListId" required>
                        <option value="">Выберите родительский список</option>
                        <c:forEach items="${rootLists}" var="rootList">
                            <c:if test="${rootList.id != list.id}">
                                <option value="${rootList.id}">${rootList.name}</option>
                            </c:if>
                        </c:forEach>
                    </select>
                    <button type="submit" class="btn btn-secondary">Вложить</button>
                </form>
            </div>
        </c:if>
    </div>

    <script>
        function getLevel(list) {
            return list.parentList ? 1 : 0;
        }

        // Раскрытие/скрытие подсписков
        document.querySelectorAll('.sub-list-header').forEach(header => {
            header.addEventListener('click', function() {
                const content = this.nextElementSibling;
                content.style.display = content.style.display === 'none' ? 'block' : 'none';
            });
        });
    </script>
</body>
</html>