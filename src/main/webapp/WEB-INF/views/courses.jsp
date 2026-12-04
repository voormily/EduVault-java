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
  <h1>Courses and offerings</h1>
  <p><a href="${pageContext.request.contextPath}/home">Home</a></p>
  <c:if test="${not empty error}"><p class="error"><c:out value="${error}"/></p></c:if>
  <c:if test="${param.saved == '1' and empty error}"><p><strong>Saved.</strong></p></c:if>

  <h2>Terms</h2>
  <ul>
    <c:forEach var="t" items="${terms}">
      <li><c:out value="${t.name}"/><c:if test="${t.isCurrent}"> (current)</c:if></li>
    </c:forEach>
  </ul>
  <c:if test="${systemAdmin}">
    <details>
      <summary>Add term</summary>
      <form method="post" action="${pageContext.request.contextPath}/courses">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="action" value="term">
        <label>Academic year <input name="year" placeholder="2026/2027" required></label>
        <label>Semester <input type="number" name="semester" min="1" max="2" value="1" required></label>
        <label><input type="checkbox" name="current" style="display:inline;width:auto"> Current term</label>
        <button>Add term</button>
      </form>
    </details>
  </c:if>

  <c:if test="${not empty departments}">
    <h2>New course</h2>
    <details>
      <summary>Add course</summary>
      <form method="post" action="${pageContext.request.contextPath}/courses">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="action" value="course">
        <label>Department
          <select name="departmentId" required>
            <c:forEach var="d" items="${departments}"><option value="${d.id}"><c:out value="${d.name}"/></option></c:forEach>
          </select>
        </label>
        <label>Code <input name="code" required></label>
        <label>Title <input name="title" required></label>
        <label>Credit hours <input type="number" name="credits" min="1" max="12" value="3" required></label>
        <button>Add course</button>
      </form>
    </details>
  </c:if>

  <h2>Courses</h2>
  <c:forEach var="co" items="${courses}">
    <h3><c:out value="${co.code}"/> <c:out value="${co.title}"/> (${co.credits} credit hours)</h3>
    <ul>
      <c:forEach var="pl" items="${placements}">
        <c:if test="${pl.courseId == co.id}"><li><c:out value="${pl.label}"/></li></c:if>
      </c:forEach>
      <c:forEach var="o" items="${offerings}">
        <c:if test="${o.courseId == co.id}">
          <li>Offering: <c:out value="${o.label}"/>.
            Instructors: <c:out value="${empty o.instructors ? 'none yet' : o.instructors}"/></li>
        </c:if>
      </c:forEach>
    </ul>

    <c:if test="${not empty programs}">
      <details>
        <summary>Add to a program</summary>
        <form method="post" action="${pageContext.request.contextPath}/courses">
          <input type="hidden" name="csrf" value="${sessionScope.csrf}">
          <input type="hidden" name="action" value="place">
          <input type="hidden" name="courseId" value="${co.id}">
          <label>Program
            <select name="programId" required>
              <c:forEach var="p" items="${programs}"><option value="${p.id}"><c:out value="${p.name}"/></option></c:forEach>
            </select>
          </label>
          <label>Year <input type="number" name="year" min="1" max="6" value="1" required></label>
          <label>Semester <input type="number" name="semester" min="1" max="2" value="1" required></label>
          <button>Add to program</button>
        </form>
      </details>
    </c:if>

    <details>
      <summary>Add offering</summary>
      <form method="post" action="${pageContext.request.contextPath}/courses">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="action" value="offering">
        <input type="hidden" name="courseId" value="${co.id}">
        <label>Term
          <select name="termId" required>
            <c:forEach var="t" items="${terms}"><option value="${t.id}"><c:out value="${t.name}"/></option></c:forEach>
          </select>
        </label>
        <label>Section <input name="section" value="A" required></label>
        <button>Add offering</button>
      </form>
    </details>
  </c:forEach>
</main>
</body>
</html>