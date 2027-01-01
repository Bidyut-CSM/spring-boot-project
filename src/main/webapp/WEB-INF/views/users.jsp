
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <title>${pageTitle}</title>
</head>
<body>

    <c:choose>
            <c:when test="${total > 0}">
                <h3>Welcome, ${users.name}</h3>
                <p>Users ID: ${users.username}</p>
                <p>Total Users: ${total}</p>
            </c:when>

            <c:otherwise>
                <h3>No user found!</h3>
            </c:otherwise>
        </c:choose>
</body>
</html>
