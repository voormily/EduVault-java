<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
        <title>
          <c:out value="${area.label}" /> Area EduVault
        </title>
    </head>

    <body
      class="bg-light-surface-container-low dark:bg-dark-surface text-light-on-surface dark:text-dark-on-surface font-body antialiased selection:bg-light-secondary-container selection:text-light-on-secondary-container transition-colors duration-state-change">
      <div class="min-h-screen flex flex-col justify-between">

        <header
          class="sticky top-0 z-50 bg-light-surface-container-lowest dark:bg-dark-surface-container-low border-b border-light-outline-variant/60 dark:border-dark-outline-variant/60">
          <div
            class="max-w-5xl mx-auto px-page-margin md:px-gutter-xl h-20 flex items-center justify-between gap-gutter-md">
            <a href="${pageContext.request.contextPath}/"
              class="inline-flex items-center focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary rounded-md py-1">
              <img src="${pageContext.request.contextPath}/assets/img/brand-lockup.svg" alt="EduVault" width="130"
                height="40" class="h-9 w-auto dark:hidden">
              <img src="${pageContext.request.contextPath}/assets/img/brand-lockup-dark.svg" alt="EduVault" width="130"
                height="40" class="h-9 w-auto hidden dark:block">
            </a>

            <div class="flex items-center gap-gutter-sm">
              <%@ include file="/WEB-INF/jspf/theme-switch.jspf" %>
                <a href="${pageContext.request.contextPath}/home"
                  class="inline-flex items-center gap-1.5 px-4 py-2 rounded-md border border-light-outline-variant dark:border-dark-outline-variant text-light-primary dark:text-dark-primary font-label text-label-md hover:bg-light-surface-container dark:hover:bg-dark-surface-container-high transition-colors duration-state-change">
                  Dashboard
                </a>
            </div>
          </div>
        </header>

        <main class="flex-1 max-w-5xl w-full mx-auto px-page-margin md:px-gutter-xl py-gutter-xl space-y-gutter-lg">
          <c:if test="${not empty error}">
            <div role="alert" aria-live="polite"
              class="rounded-md border border-light-error/40 dark:border-dark-error/40 bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container px-4 py-3 font-body text-body-sm">
              <c:out value="${error}" />
            </div>
          </c:if>
          <c:if test="${not empty notice}">
            <div role="status" aria-live="polite"
              class="rounded-md border border-light-secondary/40 dark:border-dark-secondary/40 bg-light-secondary-container/60 dark:bg-dark-secondary-container/40 text-light-on-secondary-container dark:text-dark-on-secondary-container px-4 py-3 font-body text-body-sm font-medium">
              <c:out value="${notice}" />
            </div>
          </c:if>

          <section
            class="rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/70 dark:border-dark-outline-variant/70 p-gutter-lg sm:p-gutter-xl space-y-gutter-md">
            <div class="flex items-center gap-gutter-md">
              <img src="${pageContext.request.contextPath}/assets/img/symbol.svg" alt="EduVault" width="40" height="40"
                class="w-10 h-10 dark:hidden">
              <img src="${pageContext.request.contextPath}/assets/img/symbol-dark.svg" alt="EduVault" width="40"
                height="40" class="w-10 h-10 hidden dark:block">
              <div>
                <h1 class="font-headline text-headline-md text-light-primary dark:text-dark-primary">
                  <c:out value="${area.label}" /> area
                </h1>
                <p class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                  Features for this role arrive in the next steps.
                </p>
              </div>
            </div>
            <div>
              <a href="${pageContext.request.contextPath}/home"
                class="inline-flex items-center gap-1.5 px-4 py-2 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-md hover:bg-light-primary dark:hover:bg-dark-primary transition-colors duration-state-change">
                <span class="material-symbols-outlined text-title-md" aria-hidden="true">arrow_back</span>
                <span>Back to Dashboard</span>
              </a>
            </div>
          </section>
        </main>

        <div class="px-page-margin pb-gutter-lg">
          <%@ include file="/WEB-INF/jspf/app-footer.jspf" %>
        </div>

      </div>
    </body>

    </html>