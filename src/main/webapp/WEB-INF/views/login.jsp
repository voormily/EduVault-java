<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
        <title>Sign In EduVault</title>
    </head>

    <body
      class="bg-light-surface-container-low dark:bg-dark-surface text-light-on-surface dark:text-dark-on-surface font-body antialiased selection:bg-light-secondary-container selection:text-light-on-secondary-container transition-colors duration-state-change">
      <div class="min-h-screen flex flex-col justify-between px-page-margin py-gutter-xl">

        <%@ include file="/WEB-INF/jspf/auth-header.jspf" %>

          <main class="flex-1 flex items-center justify-center py-gutter-xl">
            <section aria-labelledby="login-heading"
              class="w-full max-w-md rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/70 dark:border-dark-outline-variant/70 shadow-sm p-gutter-lg sm:p-gutter-xl">

              <!-- Card Header -->
              <div class="flex items-start justify-between gap-gutter-md mb-gutter-xl">
                <div class="flex items-start gap-gutter-md">
                  <a href="${pageContext.request.contextPath}/" aria-label="EduVault Home"
                    class="shrink-0 mt-0.5 rounded-md focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary">
                    <img src="${pageContext.request.contextPath}/assets/img/symbol.svg" alt="EduVault" width="40"
                      height="40" class="w-10 h-10 dark:hidden">
                    <img src="${pageContext.request.contextPath}/assets/img/symbol-dark.svg" alt="EduVault" width="40"
                      height="40" class="w-10 h-10 hidden dark:block">
                  </a>
                  <div class="flex flex-col gap-gutter-xs">
                    <h1 id="login-heading"
                      class="font-headline text-headline-md text-light-primary dark:text-dark-primary">
                      Sign in to EduVault
                    </h1>
                    <p class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                      Access your academic resource library.
                    </p>
                  </div>
                </div>
                <a href="${pageContext.request.contextPath}/" aria-label="Back to landing page"
                  class="inline-flex items-center justify-center w-10 h-10 rounded-md text-light-primary dark:text-dark-primary bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high transition-colors duration-state-change focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-primary">
                  <span class="material-symbols-outlined text-title-md" aria-hidden="true">close</span>
                </a>
              </div>

              <c:if test="${not empty error}">
                <div role="alert" aria-live="polite"
                  class="mb-gutter-lg flex items-start gap-gutter-sm rounded-md border border-light-error/40 dark:border-dark-error/40 bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container px-3.5 py-3 font-body text-body-sm">
                  <span class="material-symbols-outlined text-title-md shrink-0 mt-0.5" aria-hidden="true">error</span>
                  <span>
                    <c:out value="${error}" />
                  </span>
                </div>
              </c:if>
              <c:if test="${param.reset == '1' and empty error}">
                <div role="status" aria-live="polite"
                  class="mb-gutter-lg flex items-start gap-gutter-sm rounded-md border border-light-secondary/40 dark:border-dark-secondary/40 bg-light-secondary-container/60 dark:bg-dark-secondary-container/40 text-light-on-secondary-container dark:text-dark-on-secondary-container px-3.5 py-3 font-body text-body-sm font-medium">
                  <span class="material-symbols-outlined text-title-md shrink-0 mt-0.5" aria-hidden="true">check_circle</span>
                  <span>Password updated. You can now log in with your new password.</span>
                </div>
              </c:if>

              <form method="post" action="${pageContext.request.contextPath}/login" class="flex flex-col gap-gutter-lg">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">

                <div class="flex flex-col gap-gutter-xs">
                  <label for="login-email" class="font-label text-label-md text-light-primary dark:text-dark-primary">
                    Email Address
                  </label>
                  <input id="login-email" name="email" type="email" autocomplete="email" placeholder="email"
                    value="<c:out value='${param.email}'/>" required
                    class="w-full px-3.5 py-2.5 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant font-body text-body-md text-light-on-surface dark:text-dark-on-surface placeholder:text-light-outline dark:placeholder:text-dark-outline focus:border-light-secondary dark:focus:border-dark-secondary focus:ring-2 focus:ring-light-secondary/20 focus:outline-none transition-colors duration-state-change">
                </div>

                <div class="flex flex-col gap-gutter-xs">
                  <div class="flex items-center justify-between gap-2">
                    <label for="login-password"
                      class="font-label text-label-md text-light-primary dark:text-dark-primary">
                      Password
                    </label>
                    <a href="${pageContext.request.contextPath}/password/forgot"
                      class="font-label text-label-sm text-light-secondary dark:text-dark-secondary hover:text-light-primary dark:hover:text-dark-primary transition-colors duration-state-change">
                      Forgot password?
                    </a>
                  </div>
                  <div class="relative">
                    <input id="login-password" name="password" type="password" autocomplete="current-password"
                      placeholder="password" required
                      class="w-full px-3.5 py-2.5 pr-11 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant font-body text-body-md text-light-on-surface dark:text-dark-on-surface placeholder:text-light-outline dark:placeholder:text-dark-outline focus:border-light-secondary dark:focus:border-dark-secondary focus:ring-2 focus:ring-light-secondary/20 focus:outline-none transition-colors duration-state-change">
                    <button type="button" data-toggle-password="login-password" aria-label="Show password"
                      aria-pressed="false"
                      class="absolute inset-y-0 right-0 px-3 inline-flex items-center text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary rounded-r-md">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">visibility</span>
                    </button>
                  </div>
                </div>

                <button type="submit"
                  class="w-full inline-flex items-center justify-center px-6 py-3 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change ease-state-change hover:bg-light-primary dark:hover:bg-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary focus-visible:ring-offset-2">
                  Log In
                </button>
              </form>

              <p
                class="mt-gutter-lg text-center font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                New to EduVault?
                <a href="${pageContext.request.contextPath}/register"
                  class="font-label text-label-md text-light-secondary dark:text-dark-secondary hover:text-light-primary dark:hover:text-dark-primary transition-colors duration-state-change ml-1">
                  Get Started
                </a>
              </p>

            </section>
          </main>

          <%@ include file="/WEB-INF/jspf/app-footer.jspf" %>

      </div>
    </body>

    </html>