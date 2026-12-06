<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Approved Materials &amp; Reports — EduVault</title>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
</head>
<body class="min-h-screen bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-sans antialiased transition-colors duration-200">
  <header class="border-b border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container-low">
    <div class="max-w-5xl mx-auto px-4 sm:px-6 py-4 flex items-center justify-between gap-4">
      <div class="flex items-center gap-3">
        <a href="${pageContext.request.contextPath}/home" class="inline-flex items-center gap-2 text-sm font-medium text-light-secondary dark:text-dark-secondary hover:underline">
          <span class="material-symbols-outlined text-lg" aria-hidden="true">arrow_back</span>
          <span>Home</span>
        </a>
        <span class="text-light-outline-variant dark:text-dark-outline-variant">/</span>
        <h1 class="font-display text-xl sm:text-2xl font-bold text-light-primary dark:text-dark-primary">Approved Materials &amp; Reports</h1>
      </div>
      <%@ include file="/WEB-INF/jspf/theme-switch.jspf" %>
    </div>
  </header>

  <main class="max-w-5xl mx-auto px-4 sm:px-6 py-8 space-y-6">
    <c:if test="${not empty error}">
      <div role="alert" class="rounded-md border border-light-error dark:border-dark-error bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container px-4 py-3 text-sm font-medium">
        <c:out value="${error}"/>
      </div>
    </c:if>
    <c:if test="${param.reported == '1' and empty error}">
      <div role="status" class="rounded-md border border-light-secondary dark:border-dark-secondary bg-light-secondary-container dark:bg-dark-secondary-container text-light-on-secondary-container dark:text-dark-on-secondary-container px-4 py-3 text-sm font-medium">
        Report submitted to the department dean for review.
      </div>
    </c:if>

    <form method="get" action="${pageContext.request.contextPath}/materials/report" class="flex flex-wrap gap-3 items-center">
      <input type="text" name="q" value="${query}" placeholder="Search approved materials by title or course code"
             class="flex-1 min-w-[240px] rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container px-3 py-2 text-sm">
      <button type="submit" class="px-4 py-2 rounded-sm bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary text-sm font-medium">Search</button>
    </form>

    <div class="space-y-4">
      <c:forEach var="m" items="${materials}">
        <article class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-5 space-y-2">
          <div class="flex flex-wrap items-center justify-between gap-2">
            <div class="flex flex-wrap items-center gap-2">
              <span class="font-display font-bold text-light-primary dark:text-dark-primary"><c:out value="${m.courseCode}"/></span>
              <span class="font-semibold"><c:out value="${m.title}"/></span>
              <span class="px-2 py-0.5 rounded-full text-xs bg-light-surface-container-high dark:bg-dark-surface-container-high"><c:out value="${m.type}"/></span>
              <c:if test="${m.isOfficial}">
                <span class="px-2 py-0.5 rounded-full text-xs font-semibold bg-light-secondary-container text-light-on-secondary-container dark:bg-dark-secondary-container dark:text-dark-on-secondary-container">Official</span>
              </c:if>
              <c:if test="${m.pastMaterial}">
                <span class="px-2 py-0.5 rounded-full text-xs bg-light-tertiary-container text-light-on-tertiary-container dark:bg-dark-tertiary-container dark:text-dark-on-tertiary-container">Past Material</span>
              </c:if>
              <c:if test="${m.unofficial and not m.pastMaterial}">
                <span class="px-2 py-0.5 rounded-full text-xs bg-light-surface-container-highest dark:bg-dark-surface-container-highest">Unofficial</span>
              </c:if>
              <c:if test="${m.status == 'DEPRECATED'}">
                <span class="px-2 py-0.5 rounded-full text-xs font-semibold bg-light-error-container text-light-on-error-container dark:bg-dark-error-container dark:text-dark-on-error-container">Deprecated</span>
              </c:if>
            </div>
          </div>

          <c:if test="${not empty m.description}">
            <p class="text-sm text-light-on-surface-variant dark:text-dark-on-surface-variant"><c:out value="${m.description}"/></p>
          </c:if>

          <div class="flex flex-wrap items-center gap-4 text-xs">
            <c:if test="${not empty m.storedPath}">
              <a href="${pageContext.request.contextPath}/materials/download?id=${m.id}" class="text-light-secondary dark:text-dark-secondary font-medium hover:underline">Download (<c:out value="${m.originalFilename}"/>)</a>
            </c:if>
            <c:if test="${not empty m.driveUrl}">
              <a href="${m.driveUrl}" target="_blank" rel="noopener noreferrer" class="text-light-secondary dark:text-dark-secondary font-medium hover:underline">Open Drive link</a>
            </c:if>
            <c:if test="${not empty m.externalUrl}">
              <a href="${m.externalUrl}" target="_blank" rel="noopener noreferrer" class="text-light-secondary dark:text-dark-secondary font-medium hover:underline">Open external link</a>
            </c:if>
          </div>

          <c:if test="${m.status == 'APPROVED'}">
            <details class="pt-2 text-xs">
              <summary class="cursor-pointer font-medium text-light-error dark:text-dark-error">Report issue / request takedown</summary>
              <form method="post" action="${pageContext.request.contextPath}/materials/report" class="mt-2 flex flex-wrap gap-2 items-center">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="materialId" value="${m.id}">
                <input type="text" name="reason" required minlength="3" maxlength="1000" placeholder="Reason (broken link, wrong course, copyright, etc.)"
                       class="flex-1 min-w-[240px] rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-2.5 py-1 text-xs">
                <button type="submit" class="px-3 py-1 rounded-sm bg-light-error dark:bg-dark-error text-light-on-error dark:text-dark-on-error text-xs font-semibold">Submit Report</button>
              </form>
            </details>
          </c:if>
        </article>
      </c:forEach>
    </div>
  </main>
</body>
</html>
