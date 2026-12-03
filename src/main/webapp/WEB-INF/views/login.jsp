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
  <form method="post" action="${pageContext.request.contextPath}/login">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <label>Email <input type="email" name="email" value="<c:out value='${param.email}'/>" required></label>
    <label>Password <input type="password" name="password" required></label>
    <button>Log in</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/register">Create a student account</a></p>
</main>
</body>
</html>
