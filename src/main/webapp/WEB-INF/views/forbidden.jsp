<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
        <title>403 Access Denied EduVault</title>
    </head>

    <body
      class="bg-light-surface-container-low dark:bg-dark-surface text-light-on-surface dark:text-dark-on-surface font-body antialiased selection:bg-light-secondary-container selection:text-light-on-secondary-container transition-colors duration-state-change">
      <div class="min-h-screen flex flex-col justify-between px-page-margin py-gutter-xl">

        <%@ include file="/WEB-INF/jspf/auth-header.jspf" %>

          <main class="flex-1 flex items-center justify-center py-gutter-xl">
            <section aria-labelledby="forbidden-heading"
              class="w-full max-w-md rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/70 dark:border-dark-outline-variant/70 shadow-sm p-gutter-lg sm:p-gutter-xl space-y-gutter-lg">

              <div class="flex items-start gap-gutter-md">
                <div
                  class="w-11 h-11 rounded-md bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container inline-flex items-center justify-center shrink-0">
                  <span class="material-symbols-outlined text-headline-sm" aria-hidden="true">lock</span>
                </div>
                <div class="space-y-gutter-xs">
                  <p class="font-mono text-mono-sm text-light-error dark:text-dark-error">HTTP 403</p>
                  <h1 id="forbidden-heading"
                    class="font-headline text-headline-md text-light-primary dark:text-dark-primary">
                    Access not allowed
                  </h1>
                  <p class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    Your account does not have permission to view this page or perform this action.
                  </p>
                </div>
              </div>

              <c:if test="${not empty error}">
                <div role="alert" aria-live="polite"
                  class="rounded-md border border-light-error/40 dark:border-dark-error/40 bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container px-3.5 py-2.5 font-body text-body-sm">
                  <c:out value="${error}" />
                </div>
              </c:if>
              <c:if test="${not empty notice}">
                <div role="status"
                  class="rounded-md border border-light-secondary/40 dark:border-dark-secondary/40 bg-light-secondary-container/60 dark:bg-dark-secondary-container/40 text-light-on-secondary-container dark:text-dark-on-secondary-container px-3.5 py-2.5 font-body text-body-sm font-medium">
                  <c:out value="${notice}" />
                </div>
              </c:if>

              <div class="flex flex-col sm:flex-row gap-gutter-sm">
                <c:choose>
                  <c:when test="${noRoles or empty roles}">
                    <c:if test="${not empty sessionScope.userId}">
                      <form method="post" action="${pageContext.request.contextPath}/logout" class="flex-1 m-0">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <button type="submit"
                          class="w-full inline-flex items-center justify-center px-5 py-2.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change hover:bg-light-primary dark:hover:bg-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary">
                          Log out
                        </button>
                      </form>
                    </c:if>
                  </c:when>
                  <c:otherwise>
                    <a href="${pageContext.request.contextPath}${not empty activeRole ? (activeRole.code == 'student' ? '/student' : '/staff') : '/home'}"
                      class="flex-1 inline-flex items-center justify-center px-5 py-2.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change hover:bg-light-primary dark:hover:bg-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary">
                      Dashboard
                    </a>
                  </c:otherwise>
                </c:choose>
                <a href="${pageContext.request.contextPath}/"
                  class="inline-flex items-center justify-center px-5 py-2.5 rounded-md border border-light-outline-variant dark:border-dark-outline-variant text-light-primary dark:text-dark-primary font-label text-label-md hover:bg-light-surface-container dark:hover:bg-dark-surface-container-high transition-colors duration-state-change focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-primary">
                  Back to Home
                </a>
              </div>

            </section>
          </main>

          <%@ include file="/WEB-INF/jspf/app-footer.jspf" %>

      </div>
    </body>

    </html>