<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <c:set var="base" value="${pageContext.request.contextPath}" />
    <% String rawUserName=(String) session.getAttribute("userName"); String computedInitials="EV" ; if (rawUserName
      !=null && !rawUserName.isBlank()) { String[] parts=rawUserName.trim().split("\\s+"); if (parts.length==1) {
      computedInitials=parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(java.util.Locale.ROOT); } else
      { computedInitials=("" + parts[0].charAt(0) + parts[parts.length -
      1].charAt(0)).toUpperCase(java.util.Locale.ROOT); } } request.setAttribute("shellUserInitials", computedInitials);
      %>
      <!DOCTYPE html>
      <html lang="en">

      <head>
        <%@ include file="/WEB-INF/jspf/head.jspf" %>
          <title>
            <c:out value="${overview.role.label}" /> Overview EduVault
          </title>
      </head>

      <body
        class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased transition-colors duration-state-change">
        <div class="min-h-screen flex flex-col justify-between">
          <!-- Top Navbar -->
          <header
            class="sticky top-0 z-30 bg-light-card dark:bg-dark-card border-b border-light-border dark:border-dark-border">
            <div class="max-w-6xl mx-auto px-lg py-md flex flex-wrap items-center justify-between gap-sm">
              <a href="${base}/staff"
                class="inline-flex items-center gap-sm rounded focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
                <img src="${base}/assets/img/brand-lockup.svg" alt="EduVault" width="130" height="40"
                  class="h-8 sm:h-9 w-auto object-contain block dark:hidden">
                <img src="${base}/assets/img/brand-lockup-dark.svg" alt="EduVault" width="130" height="40"
                  class="h-8 sm:h-9 w-auto object-contain hidden dark:block">
              </a>

              <div class="flex items-center gap-xs sm:gap-sm">
                <%@ include file="/WEB-INF/jspf/theme-switch.jspf" %>

                  <%@ include file="/WEB-INF/jspf/role-switcher.jspf" %>

                    <div
                      class="hidden md:inline-flex items-center gap-sm pl-xs pr-sm py-xs rounded border border-light-border dark:border-dark-border bg-light-card dark:bg-dark-card">
                      <span
                        class="w-7 h-7 rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-sm flex items-center justify-center">
                        <c:out value="${shellUserInitials}" />
                      </span>
                      <span
                        class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface max-w-[140px] truncate">
                        <c:out value="${sessionScope.userName}" />
                      </span>
                    </div>

                    <form method="post" action="${base}/logout" class="m-0">
                      <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                      <button type="submit"
                        class="inline-flex items-center gap-xs px-sm sm:px-md py-xs rounded border border-light-border dark:border-dark-border bg-light-card dark:bg-dark-card text-light-on-surface dark:text-dark-on-surface font-label text-label-md hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle transition-colors duration-state-change focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
                        <span class="material-symbols-outlined text-[18px]" aria-hidden="true">logout</span>
                        <span class="hidden sm:inline">Log out</span>
                      </button>
                    </form>
              </div>
            </div>
          </header>

          <!-- Main Content -->
          <main class="flex-1 max-w-6xl w-full mx-auto px-lg py-xl space-y-xl">
            <!-- Role Overview Heading -->
            <section
              class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-lg sm:p-xl flex flex-col gap-xs">
              <div class="flex flex-wrap items-center justify-between gap-sm">
                <span
                  class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-sm uppercase tracking-wider">
                  <span class="material-symbols-outlined text-[16px]" aria-hidden="true">analytics</span>
                  <span>Read-only staff summary</span>
                </span>
                <span class="font-label text-label-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
                  Signed in as
                  <c:out value="${sessionScope.userName}" />
                </span>
              </div>
              <h1
                class="font-headline text-headline-md sm:text-headline-lg text-light-primary dark:text-dark-primary mt-xs">
                <c:out value="${overview.role.label}" /> Overview
              </h1>
              <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                Scope: <span class="font-medium text-light-on-surface dark:text-dark-on-surface">
                  <c:out value="${overview.scopeSummary}" />
                </span>
              </p>
            </section>

            <!-- Desktop App Notice -->
            <section role="note" aria-label="Desktop application notice"
              class="rounded-lg border border-light-accent/40 dark:border-dark-accent/40 bg-light-surface-subtle dark:bg-dark-surface-subtle p-lg flex items-start gap-md">
              <div
                class="w-10 h-10 rounded-md bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container flex items-center justify-center shrink-0">
                <span class="material-symbols-outlined text-[22px]" aria-hidden="true">desktop_windows</span>
              </div>
              <div class="space-y-xs">
                <h2 class="font-headline text-headline-sm text-light-primary dark:text-dark-primary">
                  Management tools are in the EduVault desktop app.
                </h2>
                <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                  Web access for staff roles is read-only. To manage courses, offerings, roles, or material reviews,
                  open the EduVault JavaFX desktop application.
                </p>
              </div>
            </section>

            <!-- Scoped Stats Grid -->
            <section aria-labelledby="stats-heading" class="space-y-md">
              <h2 id="stats-heading"
                class="font-headline text-headline-sm sm:text-headline-md text-light-on-surface dark:text-dark-on-surface">
                Scoped Statistics
              </h2>
              <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-lg">
                <c:forEach var="card" items="${overview.cards}">
                  <article
                    class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-lg flex flex-col justify-between gap-md">
                    <div class="flex items-start justify-between gap-sm">
                      <span
                        class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                        <c:out value="${card.label}" />
                      </span>
                      <span
                        class="w-9 h-9 rounded bg-light-surface-subtle dark:bg-dark-surface-subtle text-light-accent dark:text-dark-accent flex items-center justify-center shrink-0">
                        <span class="material-symbols-outlined text-[20px]" aria-hidden="true">
                          <c:out value="${card.icon}" />
                        </span>
                      </span>
                    </div>
                    <div class="space-y-xs">
                      <p class="font-headline text-headline-lg text-light-primary dark:text-dark-primary tabular-nums">
                        <c:out value="${card.value}" />
                      </p>
                      <p class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
                        <c:out value="${card.detail}" />
                      </p>
                    </div>
                  </article>
                </c:forEach>
              </div>
            </section>

            <!-- Read-Only Scoped Breakdown Table -->
            <section aria-labelledby="breakdown-heading"
              class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border overflow-hidden">
              <div
                class="px-lg py-md border-b border-light-border dark:border-dark-border flex items-center justify-between gap-sm">
                <h2 id="breakdown-heading"
                  class="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">
                  <c:out value="${overview.breakdownTitle}" />
                </h2>
                <span
                  class="font-label text-label-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">Read-only</span>
              </div>

              <c:choose>
                <c:when test="${empty overview.breakdownRows}">
                  <div
                    class="p-xl text-center font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                    No records found in this scope yet.
                  </div>
                </c:when>
                <c:otherwise>
                  <div class="overflow-x-auto">
                    <table class="w-full text-left border-collapse">
                      <thead>
                        <tr
                          class="border-b border-light-border dark:border-dark-border bg-light-surface-subtle/60 dark:bg-dark-surface-subtle/60">
                          <c:forEach var="col" items="${overview.breakdownColumns}">
                            <th scope="col"
                              class="px-lg py-md font-label text-label-md text-light-on-surface dark:text-dark-on-surface whitespace-nowrap">
                              <c:out value="${col}" />
                            </th>
                          </c:forEach>
                        </tr>
                      </thead>
                      <tbody class="divide-y divide-light-border/60 dark:divide-dark-border/60">
                        <c:forEach var="row" items="${overview.breakdownRows}">
                          <tr
                            class="hover:bg-light-surface-subtle/40 dark:hover:bg-dark-surface-subtle/40 transition-colors duration-state-change">
                            <c:forEach var="cell" items="${row}" varStatus="st">
                              <td
                                class="px-lg py-md font-body text-body-md text-light-on-surface dark:text-dark-on-surface ${st.first ? 'font-mono text-mono-sm font-medium text-light-accent dark:text-dark-accent whitespace-nowrap' : ''}">
                                <c:out value="${cell}" />
                              </td>
                            </c:forEach>
                          </tr>
                        </c:forEach>
                      </tbody>
                    </table>
                  </div>
                </c:otherwise>
              </c:choose>
            </section>
          </main>

          <div class="max-w-6xl w-full mx-auto px-lg pb-lg">
            <%@ include file="/WEB-INF/jspf/app-footer.jspf" %>
          </div>
        </div>
      </body>

      </html>