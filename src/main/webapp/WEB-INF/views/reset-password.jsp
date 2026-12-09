<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
  <title>Reset Password — EduVault</title>
</head>
<body class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
  <div class="min-h-screen flex flex-col justify-between px-page-margin py-gutter-xl">
    <%@ include file="/WEB-INF/jspf/auth-header.jspf" %>

    <main class="flex-1 flex items-center justify-center py-gutter-xl">
      <div class="w-full max-w-md">
        <section class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-2xl shadow-sm flex flex-col gap-xl">
          <c:choose>
            <c:when test="${validToken}">
              <form method="post" action="${pageContext.request.contextPath}/password/reset" class="flex flex-col gap-lg">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="token" value="<c:out value='${token}'/>">

                <div class="flex flex-col gap-xs">
                  <h1 class="font-headline text-headline-md text-light-primary dark:text-dark-primary">Reset password</h1>
                  <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                    Choose a new password for your EduVault account.
                  </p>
                </div>

                <c:if test="${not empty error}">
                  <div role="alert" aria-live="polite"
                       class="rounded bg-light-error-container dark:bg-dark-error-container border border-light-error dark:border-dark-error text-light-on-error-container dark:text-dark-on-error-container p-md font-body text-body-sm">
                    <c:out value="${error}" />
                  </div>
                </c:if>

                <div class="flex flex-col gap-xs">
                  <label for="reset-pw" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">New password</label>
                  <div class="relative">
                    <input id="reset-pw" name="password" type="password" required minlength="8" maxlength="128" autocomplete="new-password"
                           placeholder="Minimum 8 characters"
                           class="w-full pr-2xl rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
                    <button type="button" data-toggle-password="reset-pw" aria-label="Show password" aria-pressed="false"
                            class="absolute right-sm top-1/2 -translate-y-1/2 w-8 h-8 rounded flex items-center justify-center text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle">
                      <span class="material-symbols-outlined text-[18px]" aria-hidden="true">visibility</span>
                    </button>
                  </div>
                </div>

                <div class="flex flex-col gap-xs">
                  <label for="reset-confirm" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Confirm new password</label>
                  <div class="relative">
                    <input id="reset-confirm" name="confirm" type="password" required minlength="8" maxlength="128" autocomplete="new-password"
                           placeholder="Re-enter new password"
                           class="w-full pr-2xl rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
                    <button type="button" data-toggle-password="reset-confirm" aria-label="Show password" aria-pressed="false"
                            class="absolute right-sm top-1/2 -translate-y-1/2 w-8 h-8 rounded flex items-center justify-center text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle">
                      <span class="material-symbols-outlined text-[18px]" aria-hidden="true">visibility</span>
                    </button>
                  </div>
                </div>

                <button type="submit"
                        class="w-full px-lg py-md rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90">
                  Save new password
                </button>
              </form>
            </c:when>
            <c:otherwise>
              <div class="flex flex-col gap-lg text-center items-center" role="alert">
                <div class="w-12 h-12 rounded-lg bg-light-error-container dark:bg-dark-error-container text-light-error dark:text-dark-error flex items-center justify-center">
                  <span class="material-symbols-outlined text-[24px]" aria-hidden="true">link_off</span>
                </div>
                <div class="flex flex-col gap-xs">
                  <h1 class="font-headline text-headline-md text-light-on-surface dark:text-dark-on-surface">Reset link expired</h1>
                  <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                    This password reset link is invalid, expired, or has already been used. Request a new link to continue.
                  </p>
                </div>
                <a href="${pageContext.request.contextPath}/password/forgot"
                   class="w-full inline-flex items-center justify-center px-lg py-md rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90">
                  Request a new link
                </a>
                <a href="${pageContext.request.contextPath}/login"
                   class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted hover:text-light-accent dark:hover:text-dark-accent">
                  Back to sign in
                </a>
              </div>
            </c:otherwise>
          </c:choose>
        </section>
      </div>
    </main>

    <%@ include file="/WEB-INF/jspf/app-footer.jspf" %>
  </div>
</body>
</html>
