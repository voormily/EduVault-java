<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
        <title>Profile EduVault Student</title>
    </head>

    <body
      class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
      <%@ include file="/WEB-INF/jspf/student-shell-start.jspf" %>

        <div class="max-w-3xl flex flex-col gap-xl">
          <div class="flex flex-col gap-xs">
            <h1 class="font-headline text-headline-md sm:text-headline-lg text-light-primary dark:text-dark-primary">
              Profile</h1>
            <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
              Manage your display name and review your university enrollment details.
            </p>
          </div>

          <form method="post" action="${base}/student/profile"
            class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col gap-xl shadow-sm">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">

            <c:if test="${param.saved == '1' and empty error}">
              <div role="status" aria-live="polite"
                class="rounded bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container p-md flex items-center gap-sm font-label text-label-lg">
                <span class="material-symbols-outlined text-[20px] shrink-0" aria-hidden="true">check_circle</span>
                <span>Profile updated. Your changes have been saved.</span>
              </div>
            </c:if>

            <c:if test="${not empty error}">
              <div role="alert" aria-live="polite"
                class="rounded bg-light-error-container dark:bg-dark-error-container border border-light-error dark:border-dark-error text-light-on-error-container dark:text-dark-on-error-container p-md flex items-center gap-sm font-label text-label-lg">
                <span class="material-symbols-outlined text-[20px] text-light-error dark:text-dark-error shrink-0"
                  aria-hidden="true">error</span>
                <span>
                  <c:out value="${error}" />
                </span>
              </div>
            </c:if>

            <!-- Initials Identity Card -->
            <div class="flex items-center gap-lg pb-lg border-b border-light-border dark:border-dark-border">
              <div
                class="w-16 h-16 sm:w-20 sm:h-20 rounded-lg border border-light-border dark:border-dark-border bg-light-accent-container dark:bg-dark-accent-container flex items-center justify-center shrink-0">
                <span
                  class="font-headline text-headline-md text-light-on-accent-container dark:text-dark-on-accent-container">
                  <c:out value="${shellUserInitials}" />
                </span>
              </div>
              <div class="flex flex-col gap-xs min-w-0">
                <h2 class="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface break-words">
                  <c:out value="${not empty studentInfo.fullName ? studentInfo.fullName : sessionScope.userName}" />
                </h2>
                <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                  <c:choose>
                    <c:when test="${not empty studentInfo.programName}">
                      <c:out value="${studentInfo.programName}" />
                    </c:when>
                    <c:otherwise>Student Account</c:otherwise>
                  </c:choose>
                  <c:if test="${not empty studentInfo.entryYear}"> &middot; Entry
                    <c:out value="${studentInfo.entryYear}" />
                  </c:if>
                </p>
              </div>
            </div>

            <!-- Editable Full Name -->
            <div class="flex flex-col gap-xs">
              <label for="full-name"
                class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Full name</label>
              <input id="full-name" name="fullName" type="text" required minlength="2" maxlength="120"
                autocomplete="name"
                value="<c:out value='${not empty param.fullName ? param.fullName : studentInfo.fullName}'/>"
                class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
              <span class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
                2&ndash;120 characters. Shown to moderators when you submit course materials.
              </span>
            </div>

            <!-- Read-Only Academic Fields -->
            <div class="grid grid-cols-1 md:grid-cols-2 gap-lg">
              <div class="flex flex-col gap-xs">
                <label for="ro-email"
                  class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted">University
                  email (read-only)</label>
                <input id="ro-email" type="email" value="<c:out value='${studentInfo.email}'/>" readonly
                  class="rounded bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted cursor-not-allowed">
              </div>

              <div class="flex flex-col gap-xs">
                <label for="ro-program"
                  class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted">Program
                  (read-only)</label>
                <input id="ro-program" type="text"
                  value="<c:out value='${not empty studentInfo.programName ? studentInfo.programName : " Not
                  assigned"}' />" readonly
                class="rounded bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border
                dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface-muted
                dark:text-dark-on-surface-muted cursor-not-allowed">
              </div>

              <div class="flex flex-col gap-xs">
                <label for="ro-department"
                  class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted">Department
                  (read-only)</label>
                <input id="ro-department" type="text"
                  value="<c:out value='${not empty studentInfo.departmentName ? studentInfo.departmentName : " Not
                  assigned"}' />" readonly
                class="rounded bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border
                dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface-muted
                dark:text-dark-on-surface-muted cursor-not-allowed">
              </div>

              <div class="flex flex-col gap-xs">
                <label for="ro-entry-year"
                  class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted">Entry
                  year (read-only)</label>
                <input id="ro-entry-year" type="text"
                  value="<c:out value='${not empty studentInfo.entryYear ? studentInfo.entryYear : " Not
                  specified"}' />" readonly
                class="rounded bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border
                dark:border-dark-border px-md py-sm font-code text-code-md text-light-on-surface-muted
                dark:text-dark-on-surface-muted cursor-not-allowed tabular-nums">
              </div>
            </div>

            <footer
              class="flex items-center justify-end gap-sm pt-md border-t border-light-border dark:border-dark-border">
              <button type="submit"
                class="inline-flex items-center gap-sm px-lg py-sm rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
                <span class="material-symbols-outlined text-[18px]" aria-hidden="true">save</span>
                <span>Save changes</span>
              </button>
            </footer>
          </form>
        </div>

        <%@ include file="/WEB-INF/jspf/student-shell-end.jspf" %>
    </body>

    </html>