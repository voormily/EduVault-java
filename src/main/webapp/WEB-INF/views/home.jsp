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
        <c:if test="${not empty error}">
          <p class="error">
            <c:out value="${error}" />
          </p>
        </c:if>
        <c:if test="${not empty notice}">
          <p><strong>
              <c:out value="${notice}" />
            </strong></p>
        </c:if>
        <p>Welcome,
          <c:out value="${sessionScope.userName}" />.
        </p>
        <h2>Your roles</h2>
        <ul>
          <c:forEach var="a" items="${assignments}">
            <li>
              <c:out value="${a.description}" />
            </li>
          </c:forEach>
        </ul>
        <h2>Go to</h2>
        <ul>
          <c:forEach var="r" items="${roles}">
            <li><a href="${pageContext.request.contextPath}${r.area}">
                <c:out value="${r.label}" /> area
              </a></li>
          </c:forEach>
          <c:if test="${manager}">
            <li><a href="${pageContext.request.contextPath}/roles">Manage roles</a></li>
          </c:if>
          <c:if test="${manager}">
            <li><a href="${pageContext.request.contextPath}/courses">Courses and offerings</a></li>
          </c:if>
          <c:if test="${structure}">
            <li><a href="${pageContext.request.contextPath}/structure">Academic structure</a></li>
          </c:if>
        </ul>
        <form method="post" action="${pageContext.request.contextPath}/logout">
          <input type="hidden" name="csrf" value="${sessionScope.csrf}">
          <button>Log out</button>
        </form>
      </main>
    </body>

    </html>