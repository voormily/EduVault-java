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
        <h2>
          <c:out value="${area.label}" /> area
        </h2>
        <p>Features for this role arrive in the next steps.</p>
        <p><a href="${pageContext.request.contextPath}/home">Home</a></p>
      </main>
    </body>

    </html>