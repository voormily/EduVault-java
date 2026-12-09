<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
  <title>Forgot Password — EduVault</title>
</head>
<body class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
  <div class="min-h-screen flex flex-col justify-between px-page-margin py-gutter-xl">
    <%@ include file="/WEB-INF/jspf/auth-header.jspf" %>

    <main class="flex-1 flex items-center justify-center py-gutter-xl">
      <div class="w-full max-w-md">
        <section class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-2xl shadow-sm flex flex-col gap-xl">
          <c:choose>
            <c:when test="${param.sent == '1' and empty error}">
              <div class="flex flex-col gap-lg text-center items-center" role="status" aria-live="polite">
                <div class="w-12 h-12 rounded-lg bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container flex items-center justify-center">
                  <span class="material-symbols-outlined text-[24px]" aria-hidden="true">mark_email_read</span>
                </div>
                <div class="flex flex-col gap-xs">
                  <h1 class="font-headline text-headline-md text-light-primary dark:text-dark-primary">Check your inbox</h1>
                  <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                    If an account matches that email address, we sent password reset instructions. The link is valid for 30 minutes.
                  </p>
                </div>
                <div class="w-full pt-sm flex flex-col gap-sm">
                  <a href="${pageContext.request.contextPath}/login"
                     class="w-full inline-flex items-center justify-center px-lg py-sm rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90">
                    Return to sign in
                  </a>
                  <a href="${pageContext.request.contextPath}/password/forgot"
                     class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted hover:text-light-accent dark:hover:text-dark-accent">
                    Try another email address
                  </a>
                </div>
              </div>
            </c:when>
            <c:otherwise>
              <form method="post" action="${pageContext.request.contextPath}/password/forgot" class="flex flex-col gap-lg">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">

                <div class="flex flex-col gap-xs">
                  <h1 class="font-headline text-headline-md text-light-primary dark:text-dark-primary">Forgot password</h1>
                  <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                    Enter your university email address and we will send reset instructions.
                  </p>
                </div>

                <c:if test="${not empty error}">
                  <div role="alert" aria-live="polite"
                       class="rounded bg-light-error-container dark:bg-dark-error-container border border-light-error dark:border-dark-error text-light-on-error-container dark:text-dark-on-error-container p-md font-body text-body-sm">
                    <c:out value="${error}" />
                  </div>
                </c:if>

                <div class="flex flex-col gap-xs">
                  <label for="forgot-email" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">University email</label>
                  <input id="forgot-email" name="email" type="email" required autocomplete="email"
                         value="<c:out value='${param.email}'/>"
                         placeholder="name@eduvault.edu"
                         class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
                </div>

                <button type="submit"
                        class="w-full px-lg py-md rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90">
                  Send reset link
                </button>

                <a href="${pageContext.request.contextPath}/login"
                   class="inline-flex items-center justify-center gap-xs font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted hover:text-light-accent dark:hover:text-dark-accent">
                  <span class="material-symbols-outlined text-[16px]" aria-hidden="true">arrow_back</span>
                  <span>Back to sign in</span>
                </a>
              </form>
            </c:otherwise>
          </c:choose>
        </section>
      </div>
    </main>

    <%@ include file="/WEB-INF/jspf/app-footer.jspf" %>
  </div>
</body>
</html>
