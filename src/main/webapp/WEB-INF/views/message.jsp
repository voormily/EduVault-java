<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
        <title>Account Status EduVault</title>
    </head>

    <body
      class="bg-light-surface-container-low dark:bg-dark-surface text-light-on-surface dark:text-dark-on-surface font-body antialiased selection:bg-light-secondary-container selection:text-light-on-secondary-container transition-colors duration-state-change">
      <div class="min-h-screen flex flex-col justify-between px-page-margin py-gutter-xl">

        <%@ include file="/WEB-INF/jspf/auth-header.jspf" %>

          <main class="flex-1 flex items-center justify-center py-gutter-xl">
            <section aria-labelledby="message-heading"
              class="w-full max-w-md rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/70 dark:border-dark-outline-variant/70 shadow-sm p-gutter-lg sm:p-gutter-xl space-y-gutter-lg">

              <div class="flex items-center gap-gutter-md">
                <a href="${pageContext.request.contextPath}/" aria-label="EduVault Home"
                  class="shrink-0 rounded-md focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary">
                  <img src="${pageContext.request.contextPath}/assets/img/symbol.svg" alt="EduVault" width="40"
                    height="40" class="w-10 h-10 dark:hidden">
                  <img src="${pageContext.request.contextPath}/assets/img/symbol-dark.svg" alt="EduVault" width="40"
                    height="40" class="w-10 h-10 hidden dark:block">
                </a>
                <div>
                  <h1 id="message-heading"
                    class="font-headline text-headline-sm text-light-primary dark:text-dark-primary">
                    Account &amp; Verification
                  </h1>
                  <p class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    EduVault account status update
                  </p>
                </div>
              </div>

              <c:if test="${not empty error}">
                <div role="alert" aria-live="polite"
                  class="flex items-start gap-gutter-sm rounded-md border border-light-error/40 dark:border-dark-error/40 bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container px-3.5 py-3 font-body text-body-sm">
                  <span class="material-symbols-outlined text-title-md shrink-0 mt-0.5" aria-hidden="true">error</span>
                  <span>
                    <c:out value="${error}" />
                  </span>
                </div>
              </c:if>

              <c:if test="${not empty message}">
                <div role="status" aria-live="polite"
                  class="flex items-start gap-gutter-sm rounded-md border border-light-secondary/40 dark:border-dark-secondary/40 bg-light-secondary-container/60 dark:bg-dark-secondary-container/40 text-light-on-secondary-container dark:text-dark-on-secondary-container px-3.5 py-3 font-body text-body-md">
                  <span class="material-symbols-outlined text-title-md shrink-0 mt-0.5"
                    aria-hidden="true">mark_email_read</span>
                  <span>
                    <c:out value="${message}" />
                  </span>
                </div>
              </c:if>

              <div class="flex flex-col sm:flex-row gap-gutter-sm pt-gutter-xs">
                <c:choose>
                  <c:when test="${not empty sessionScope.userId}">
                    <a href="${pageContext.request.contextPath}/home"
                      class="flex-1 inline-flex items-center justify-center px-5 py-2.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change hover:bg-light-primary dark:hover:bg-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary">
                      Continue to Dashboard
                    </a>
                  </c:when>
                  <c:otherwise>
                    <a href="${pageContext.request.contextPath}/login"
                      class="flex-1 inline-flex items-center justify-center px-5 py-2.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change hover:bg-light-primary dark:hover:bg-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary">
                      Go to Log In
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