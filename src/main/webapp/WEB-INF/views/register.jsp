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
  <form method="post" action="${pageContext.request.contextPath}/register">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <label>Full name <input name="fullName" value="<c:out value='${param.fullName}'/>" required></label>
    <label>Email <input type="email" name="email" value="<c:out value='${param.email}'/>" required></label>
    <label>Program
      <select name="programId" required>
        <c:forEach var="p" items="${programs}">
          <option value="${p.id}"><c:out value="${p.name}"/></option>
        </c:forEach>
      </select>
    </label>
    <label>Entry year <input type="number" name="entryYear" min="2015" max="${thisYear}" value="${thisYear}" required></label>
    <label>Password <input type="password" name="password" minlength="8" maxlength="128" required></label>
    <label>Confirm password <input type="password" name="confirm" required></label>
    <button>Register</button>
  </form>
  <p><a href="${pageContext.request.contextPath}/login">I already have an account</a></p>
</main>
</body>
</html>
