<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
        <title>EduVault</title>
    </head>

    <body
      class="bg-light-surface-container-low dark:bg-dark-surface text-light-on-surface dark:text-dark-on-surface font-body antialiased selection:bg-light-secondary-container selection:text-light-on-secondary-container transition-colors duration-state-change">
      <div class="min-h-screen flex flex-col justify-between">

        <header
          class="sticky top-0 z-50 bg-light-surface-container-lowest dark:bg-dark-surface-container-low border-b border-light-outline-variant/60 dark:border-dark-outline-variant/60">
          <div
            class="max-w-6xl mx-auto px-page-margin md:px-gutter-xl h-20 flex items-center justify-between gap-gutter-md">
            <a href="${pageContext.request.contextPath}/"
              class="inline-flex items-center focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary rounded-md py-1">
              <img src="${pageContext.request.contextPath}/assets/img/brand-lockup.svg" alt="EduVault" width="130"
                height="40" class="h-9 w-auto dark:hidden">
              <img src="${pageContext.request.contextPath}/assets/img/brand-lockup-dark.svg" alt="EduVault" width="130"
                height="40" class="h-9 w-auto hidden dark:block">
            </a>

            <div class="flex items-center gap-gutter-sm">
              <%@ include file="/WEB-INF/jspf/theme-switch.jspf" %>
                <form method="post" action="${pageContext.request.contextPath}/logout">
                  <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                  <button type="submit"
                    class="inline-flex items-center gap-1.5 px-4 py-2 rounded-md border border-light-outline-variant dark:border-dark-outline-variant text-light-primary dark:text-dark-primary font-label text-label-md hover:bg-light-surface-container dark:hover:bg-dark-surface-container-high transition-colors duration-state-change focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-primary">
                    <span class="material-symbols-outlined text-title-md" aria-hidden="true">logout</span>
                    <span>Log out</span>
                  </button>
                </form>
            </div>
          </div>
        </header>

        <main class="flex-1 max-w-6xl w-full mx-auto px-page-margin md:px-gutter-xl py-gutter-xl space-y-gutter-xl">
          <c:if test="${not empty error}">
            <div role="alert" aria-live="polite"
              class="flex items-start gap-gutter-sm rounded-md border border-light-error/40 dark:border-dark-error/40 bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container px-4 py-3 font-body text-body-sm">
              <span class="material-symbols-outlined text-title-md shrink-0 mt-0.5" aria-hidden="true">error</span>
              <span>
                <c:out value="${error}" />
              </span>
            </div>
          </c:if>
          <c:if test="${not empty notice}">
            <div role="status" aria-live="polite"
              class="flex items-start gap-gutter-sm rounded-md border border-light-secondary/40 dark:border-dark-secondary/40 bg-light-secondary-container/60 dark:bg-dark-secondary-container/40 text-light-on-secondary-container dark:text-dark-on-secondary-container px-4 py-3 font-body text-body-sm font-medium">
              <span class="material-symbols-outlined text-title-md shrink-0 mt-0.5"
                aria-hidden="true">check_circle</span>
              <span>
                <c:out value="${notice}" />
              </span>
            </div>
          </c:if>

          <section
            class="rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/70 dark:border-dark-outline-variant/70 p-gutter-lg sm:p-gutter-xl space-y-gutter-xs">
            <p class="font-label text-label-sm uppercase tracking-wider text-light-secondary dark:text-dark-secondary">
              Academic Workspace</p>
            <h1
              class="font-headline text-headline-lg-mobile sm:text-headline-lg text-light-primary dark:text-dark-primary">
              Welcome,
              <c:out value="${sessionScope.userName}" />.
            </h1>
            <p class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
              Manage your courses, materials, and role responsibilities from one place.
            </p>
          </section>

          <div class="grid grid-cols-1 lg:grid-cols-12 gap-gutter-lg">
            <!-- Roles Card -->
            <section aria-labelledby="roles-heading"
              class="lg:col-span-5 rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/70 dark:border-dark-outline-variant/70 p-gutter-lg space-y-gutter-md">
              <h2 id="roles-heading" class="font-headline text-headline-sm text-light-primary dark:text-dark-primary">
                Your roles
              </h2>
              <ul class="space-y-gutter-sm">
                <c:forEach var="a" items="${assignments}">
                  <li
                    class="flex items-start gap-gutter-sm rounded-md bg-light-surface-container-low dark:bg-dark-surface-container px-3.5 py-2.5 font-body text-body-sm">
                    <span
                      class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary shrink-0 mt-0.5"
                      aria-hidden="true">verified_user</span>
                    <span>
                      <c:out value="${a.description}" />
                    </span>
                  </li>
                </c:forEach>
              </ul>
            </section>

            <!-- Navigation Links Card -->
            <section aria-labelledby="goto-heading"
              class="lg:col-span-7 rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/70 dark:border-dark-outline-variant/70 p-gutter-lg space-y-gutter-md">
              <h2 id="goto-heading" class="font-headline text-headline-sm text-light-primary dark:text-dark-primary">
                Go to
              </h2>
              <ul class="grid grid-cols-1 sm:grid-cols-2 gap-gutter-sm">
                <c:forEach var="r" items="${roles}">
                  <li>
                    <a href="${pageContext.request.contextPath}${r.area}"
                      class="flex items-center justify-between gap-2 rounded-md border border-light-outline-variant/70 dark:border-dark-outline-variant/70 bg-light-surface-container-low/60 dark:bg-dark-surface-container px-4 py-3 font-label text-label-md text-light-primary dark:text-dark-primary hover:border-light-secondary dark:hover:border-dark-secondary transition-colors duration-state-change">
                      <span>
                        <c:out value="${r.label}" /> area
                      </span>
                      <span
                        class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary"
                        aria-hidden="true">arrow_forward</span>
                    </a>
                  </li>
                </c:forEach>
                <c:if test="${manager}">
                  <li>
                    <a href="${pageContext.request.contextPath}/roles"
                      class="flex items-center justify-between gap-2 rounded-md border border-light-outline-variant/70 dark:border-dark-outline-variant/70 bg-light-surface-container-low/60 dark:bg-dark-surface-container px-4 py-3 font-label text-label-md text-light-primary dark:text-dark-primary hover:border-light-secondary dark:hover:border-dark-secondary transition-colors duration-state-change">
                      <span>Manage roles</span>
                      <span
                        class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary"
                        aria-hidden="true">arrow_forward</span>
                    </a>
                  </li>
                </c:if>
                <li>
                  <a href="${pageContext.request.contextPath}/courses"
                    class="flex items-center justify-between gap-2 rounded-md border border-light-outline-variant/70 dark:border-dark-outline-variant/70 bg-light-surface-container-low/60 dark:bg-dark-surface-container px-4 py-3 font-label text-label-md text-light-primary dark:text-dark-primary hover:border-light-secondary dark:hover:border-dark-secondary transition-colors duration-state-change">
                    <span>Courses and offerings</span>
                    <span class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary"
                      aria-hidden="true">arrow_forward</span>
                  </a>
                </li>
                <c:if test="${structure}">
                  <li>
                    <a href="${pageContext.request.contextPath}/structure"
                      class="flex items-center justify-between gap-2 rounded-md border border-light-outline-variant/70 dark:border-dark-outline-variant/70 bg-light-surface-container-low/60 dark:bg-dark-surface-container px-4 py-3 font-label text-label-md text-light-primary dark:text-dark-primary hover:border-light-secondary dark:hover:border-dark-secondary transition-colors duration-state-change">
                      <span>Academic structure</span>
                      <span
                        class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary"
                        aria-hidden="true">arrow_forward</span>
                    </a>
                  </li>
                </c:if>
                <li>
                  <a href="${pageContext.request.contextPath}/materials/submit"
                    class="flex items-center justify-between gap-2 rounded-md border border-light-outline-variant/70 dark:border-dark-outline-variant/70 bg-light-surface-container-low/60 dark:bg-dark-surface-container px-4 py-3 font-label text-label-md text-light-primary dark:text-dark-primary hover:border-light-secondary dark:hover:border-dark-secondary transition-colors duration-state-change">
                    <span>Submit material</span>
                    <span class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary"
                      aria-hidden="true">arrow_forward</span>
                  </a>
                </li>
                <li>
                  <a href="${pageContext.request.contextPath}/materials/mine"
                    class="flex items-center justify-between gap-2 rounded-md border border-light-outline-variant/70 dark:border-dark-outline-variant/70 bg-light-surface-container-low/60 dark:bg-dark-surface-container px-4 py-3 font-label text-label-md text-light-primary dark:text-dark-primary hover:border-light-secondary dark:hover:border-dark-secondary transition-colors duration-state-change">
                    <span>My submissions</span>
                    <span class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary"
                      aria-hidden="true">arrow_forward</span>
                  </a>
                </li>
                <li>
                  <a href="${pageContext.request.contextPath}/materials/report"
                    class="flex items-center justify-between gap-2 rounded-md border border-light-outline-variant/70 dark:border-dark-outline-variant/70 bg-light-surface-container-low/60 dark:bg-dark-surface-container px-4 py-3 font-label text-label-md text-light-primary dark:text-dark-primary hover:border-light-secondary dark:hover:border-dark-secondary transition-colors duration-state-change">
                    <span>Approved materials &amp; reports</span>
                    <span class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary"
                      aria-hidden="true">arrow_forward</span>
                  </a>
                </li>
                <c:if test="${reviewerOrAdmin}">
                  <li>
                    <a href="${pageContext.request.contextPath}/materials/review"
                      class="flex items-center justify-between gap-2 rounded-md border border-light-outline-variant/70 dark:border-dark-outline-variant/70 bg-light-surface-container-low/60 dark:bg-dark-surface-container px-4 py-3 font-label text-label-md text-light-primary dark:text-dark-primary hover:border-light-secondary dark:hover:border-dark-secondary transition-colors duration-state-change">
                      <span>Material review &amp; delegations</span>
                      <span
                        class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary"
                        aria-hidden="true">arrow_forward</span>
                    </a>
                  </li>
                </c:if>
              </ul>
            </section>
          </div>
        </main>

        <div class="px-page-margin pb-gutter-lg">
          <%@ include file="/WEB-INF/jspf/app-footer.jspf" %>
        </div>

      </div>
    </body>

    </html>