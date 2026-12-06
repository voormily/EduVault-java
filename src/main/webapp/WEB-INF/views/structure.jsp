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
        <h1>Academic structure</h1>
        <p><a href="${pageContext.request.contextPath}/home">Home</a></p>
        <c:if test="${not empty error}">
          <p class="error">
            <c:out value="${error}" />
          </p>
        </c:if>
        <c:if test="${param.saved == '1' and empty error}">
          <p><strong>Saved.</strong></p>
        </c:if>

        <c:forEach var="col" items="${colleges}">
          <h2>
            <c:out value="${col.name}" /> (
            <c:out value="${col.code}" />)
          </h2>

          <c:forEach var="d" items="${departments}">
            <c:if test="${d.collegeId == col.id}">
              <h3>
                <c:out value="${d.name}" /> (
                <c:out value="${d.code}" />)
              </h3>
              <ul>
                <c:forEach var="p" items="${programs}">
                  <c:if test="${p.departmentId == d.id}">
                    <li>
                      <c:out value="${p.name}" /> (
                      <c:out value="${p.code}" />), ${p.years} years
                    </li>
                  </c:if>
                </c:forEach>
              </ul>
              <details>
                <summary>Add program</summary>
                <form method="post" action="${pageContext.request.contextPath}/structure">
                  <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                  <input type="hidden" name="action" value="program">
                  <input type="hidden" name="departmentId" value="${d.id}">
                  <label>Name <input name="name" required></label>
                  <label>Code <input name="code" required></label>
                  <label>Degree level <input name="level" value="BSc" required></label>
                  <label>Years <input type="number" name="years" min="1" max="7" value="4" required></label>
                  <button>Add program</button>
                </form>
              </details>
            </c:if>
          </c:forEach>

          <details>
            <summary>Add department</summary>
            <form method="post" action="${pageContext.request.contextPath}/structure">
              <input type="hidden" name="csrf" value="${sessionScope.csrf}">
              <input type="hidden" name="action" value="department">
              <input type="hidden" name="collegeId" value="${col.id}">
              <label>Name <input name="name" required></label>
              <label>Code <input name="code" required></label>
              <button>Add department</button>
            </form>
          </details>
        </c:forEach>

        <c:if test="${systemAdmin}">
          <h2>New college</h2>
          <form method="post" action="${pageContext.request.contextPath}/structure">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="action" value="college">
            <label>Name <input name="name" required></label>
            <label>Code <input name="code" required></label>
            <button>Add college</button>
          </form>
        </c:if>
      </main>
    </body>

    </html>