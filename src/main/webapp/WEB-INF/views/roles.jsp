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
        <h2>Manage roles</h2>
        <form method="get" action="${pageContext.request.contextPath}/roles">
          <label>User email <input type="email" name="email" value="<c:out value='${param.email}'/>" required></label>
          <button>Find</button>
        </form>
        <c:if test="${not empty found}">
          <h3>
            <c:out value="${found.name}" />
          </h3>
          <c:forEach var="a" items="${found.held}">
            <p>
              <c:out value="${a.description}" />
            </p>
            <c:if test="${found.revocable.contains(a.id)}">
              <form method="post" action="${pageContext.request.contextPath}/roles">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="action" value="revoke">
                <input type="hidden" name="email" value="<c:out value='${found.email}'/>">
                <input type="hidden" name="assignmentId" value="${a.id}">
                <button>Revoke</button>
              </form>
            </c:if>
          </c:forEach>
          <c:if test="${not empty found.options}">
            <h3>Grant a role</h3>
            <form method="post" action="${pageContext.request.contextPath}/roles">
              <input type="hidden" name="csrf" value="${sessionScope.csrf}">
              <input type="hidden" name="action" value="grant">
              <input type="hidden" name="email" value="<c:out value='${found.email}'/>">
              <label>Role
                <select name="choice" required>
                  <c:forEach var="o" items="${found.options}">
                    <option value="${o.value}">
                      <c:out value="${o.text}" />
                    </option>
                  </c:forEach>
                </select>
              </label>
              <button>Grant</button>
            </form>
          </c:if>
        </c:if>
        <p><a href="${pageContext.request.contextPath}/home">Home</a></p>
      </main>
    </body>

    </html>