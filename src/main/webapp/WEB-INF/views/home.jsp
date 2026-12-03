<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>EduVault</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
</head>
<body>
<main>
  <h1>EduVault</h1>
  <c:if test="${not empty error}"><p class="error"><c:out value="${error}"/></p></c:if>
  <p>Welcome, <c:out value="${sessionScope.userName}"/>.</p>
  <form method="post" action="${pageContext.request.contextPath}/logout">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <button>Log out</button>
  </form>
</main>
</body>
</html>
