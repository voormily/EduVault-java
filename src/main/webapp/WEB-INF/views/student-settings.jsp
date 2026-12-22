<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
        <title>Account Settings EduVault Student</title>
    </head>

    <body
      class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
      <%@ include file="/WEB-INF/jspf/student-shell-start.jspf" %>

        <div class="max-w-3xl flex flex-col gap-xl">
          <div class="flex flex-col gap-xs">
            <h1 class="font-headline text-headline-md sm:text-headline-lg text-light-primary dark:text-dark-primary">
              Account settings</h1>
            <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
              Update your password, choose your preferred theme, or sign out of EduVault.
            </p>
          </div>

          <!-- Change Password Card -->
          <form method="post" action="${base}/student/settings"
            class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col gap-lg shadow-sm">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <h2 class="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">Change password
            </h2>

            <c:if test="${param.saved == '1' and empty error}">
              <div role="status" aria-live="polite"
                class="rounded bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container p-md flex items-center gap-sm font-label text-label-lg">
                <span class="material-symbols-outlined text-[20px] shrink-0" aria-hidden="true">check_circle</span>
                <span>Password updated. Other active sessions have been signed out.</span>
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

            <!-- Current Password -->
            <div class="flex flex-col gap-xs">
              <label for="pw-current"
                class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Current
                password</label>
              <div class="relative">
                <input id="pw-current" name="currentPassword" type="password" required autocomplete="current-password"
                  placeholder="Enter current password"
                  class="w-full pr-2xl rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
                <button type="button" data-toggle-password="pw-current" aria-label="Show password" aria-pressed="false"
                  class="absolute right-sm top-1/2 -translate-y-1/2 w-8 h-8 rounded flex items-center justify-center text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle">
                  <span class="material-symbols-outlined text-[18px]" aria-hidden="true">visibility</span>
                </button>
              </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-lg">
              <!-- New Password -->
              <div class="flex flex-col gap-xs">
                <label for="pw-new" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">New
                  password</label>
                <div class="relative">
                  <input id="pw-new" name="newPassword" type="password" required minlength="8" maxlength="128"
                    autocomplete="new-password" placeholder="8 to 128 characters"
                    class="w-full pr-2xl rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
                  <button type="button" data-toggle-password="pw-new" aria-label="Show password" aria-pressed="false"
                    class="absolute right-sm top-1/2 -translate-y-1/2 w-8 h-8 rounded flex items-center justify-center text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle">
                    <span class="material-symbols-outlined text-[18px]" aria-hidden="true">visibility</span>
                  </button>
                </div>
                <span class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">Must be
                  8&ndash;128 characters long.</span>
              </div>

              <!-- Confirm Password -->
              <div class="flex flex-col gap-xs">
                <label for="pw-confirm"
                  class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Confirm new
                  password</label>
                <div class="relative">
                  <input id="pw-confirm" name="confirmPassword" type="password" required minlength="8" maxlength="128"
                    autocomplete="new-password" placeholder="Re-enter new password"
                    class="w-full pr-2xl rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
                  <button type="button" data-toggle-password="pw-confirm" aria-label="Show password"
                    aria-pressed="false"
                    class="absolute right-sm top-1/2 -translate-y-1/2 w-8 h-8 rounded flex items-center justify-center text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle">
                    <span class="material-symbols-outlined text-[18px]" aria-hidden="true">visibility</span>
                  </button>
                </div>
              </div>
            </div>

            <footer class="flex justify-end pt-sm">
              <button type="submit"
                class="px-lg py-sm rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90">
                Update password
              </button>
            </footer>
          </form>

          <!-- Appearance Card (Client-side via theme.js) -->
          <section
            class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col gap-md shadow-sm">
            <h2 class="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">Appearance</h2>
            <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
              Choose how EduVault looks on this browser.
            </p>
            <div role="group" aria-label="Theme preference" class="grid grid-cols-1 sm:grid-cols-3 gap-md">
              <button type="button" data-theme-choice="light" aria-pressed="false"
                class="rounded border border-light-border dark:border-dark-border p-md flex items-center gap-sm text-left hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle aria-[pressed=true]:border-light-accent aria-[pressed=true]:dark:border-dark-accent aria-[pressed=true]:bg-light-accent-container aria-[pressed=true]:dark:bg-dark-accent-container aria-[pressed=true]:text-light-on-accent-container aria-[pressed=true]:dark:text-dark-on-accent-container">
                <span class="material-symbols-outlined text-[20px]" aria-hidden="true">light_mode</span>
                <span class="font-label text-label-lg">Light</span>
              </button>
              <button type="button" data-theme-choice="dark" aria-pressed="false"
                class="rounded border border-light-border dark:border-dark-border p-md flex items-center gap-sm text-left hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle aria-[pressed=true]:border-light-accent aria-[pressed=true]:dark:border-dark-accent aria-[pressed=true]:bg-light-accent-container aria-[pressed=true]:dark:bg-dark-accent-container aria-[pressed=true]:text-light-on-accent-container aria-[pressed=true]:dark:text-dark-on-accent-container">
                <span class="material-symbols-outlined text-[20px]" aria-hidden="true">dark_mode</span>
                <span class="font-label text-label-lg">Dark</span>
              </button>
              <button type="button" data-theme-choice="system" aria-pressed="false"
                class="rounded border border-light-border dark:border-dark-border p-md flex items-center gap-sm text-left hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle aria-[pressed=true]:border-light-accent aria-[pressed=true]:dark:border-dark-accent aria-[pressed=true]:bg-light-accent-container aria-[pressed=true]:dark:bg-dark-accent-container aria-[pressed=true]:text-light-on-accent-container aria-[pressed=true]:dark:text-dark-on-accent-container">
                <span class="material-symbols-outlined text-[20px]" aria-hidden="true">desktop_windows</span>
                <span class="font-label text-label-lg">System</span>
              </button>
            </div>
          </section>

          <!-- Session / Log Out Card -->
          <section
            class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col sm:flex-row sm:items-center justify-between gap-md shadow-sm">
            <div class="flex flex-col gap-xs">
              <h2 class="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">Session</h2>
              <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                Sign out of your EduVault account on this browser.
              </p>
            </div>
            <form method="post" action="${base}/logout" class="m-0 shrink-0">
              <input type="hidden" name="csrf" value="${sessionScope.csrf}">
              <button type="submit"
                class="w-full sm:w-auto inline-flex items-center justify-center gap-sm px-lg py-sm rounded border border-light-error dark:border-dark-error text-light-error dark:text-dark-error font-label text-label-lg hover:bg-light-error-container dark:hover:bg-dark-error-container">
                <span class="material-symbols-outlined text-[18px]" aria-hidden="true">logout</span>
                <span>Log out</span>
              </button>
            </form>
          </section>
        </div>

        <%@ include file="/WEB-INF/jspf/student-shell-end.jspf" %>
    </body>

    </html>