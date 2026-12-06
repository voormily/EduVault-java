<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <title>Material Review &amp; Delegations EduVault</title>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
    </head>

    <body
      class="min-h-screen bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-sans antialiased transition-colors duration-200">
      <header
        class="border-b border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container-low">
        <div class="max-w-6xl mx-auto px-4 sm:px-6 py-4 flex items-center justify-between gap-4">
          <div class="flex items-center gap-3">
            <a href="${pageContext.request.contextPath}/home"
              class="inline-flex items-center gap-2 text-sm font-medium text-light-secondary dark:text-dark-secondary hover:underline">
              <span class="material-symbols-outlined text-lg" aria-hidden="true">arrow_back</span>
              <span>Home</span>
            </a>
            <span class="text-light-outline-variant dark:text-dark-outline-variant">/</span>
            <h1 class="font-display text-xl sm:text-2xl font-bold text-light-primary dark:text-dark-primary">Material
              Review &amp; Delegations</h1>
          </div>
          <%@ include file="/WEB-INF/jspf/theme-switch.jspf" %>
        </div>
      </header>

      <main class="max-w-6xl mx-auto px-4 sm:px-6 py-8 space-y-8">
        <c:if test="${not empty error}">
          <div role="alert"
            class="rounded-md border border-light-error dark:border-dark-error bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container px-4 py-3 text-sm font-medium">
            <c:out value="${error}" />
          </div>
        </c:if>
        <c:if test="${param.saved == '1' and empty error}">
          <div role="status"
            class="rounded-md border border-light-secondary dark:border-dark-secondary bg-light-secondary-container dark:bg-dark-secondary-container text-light-on-secondary-container dark:text-dark-on-secondary-container px-4 py-3 text-sm font-medium">
            Review action saved.
          </div>
        </c:if>

        <!-- Pending Review Queue -->
        <section class="space-y-4">
          <h2 class="font-display text-lg font-bold text-light-primary dark:text-dark-primary">Pending Submissions Queue
          </h2>
          <c:if test="${empty pendingItems}">
            <p class="text-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">No pending submissions in
              your review scope.</p>
          </c:if>
          <div class="space-y-4">
            <c:forEach var="m" items="${pendingItems}">
              <article
                class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-5 space-y-3">
                <div class="flex flex-wrap items-center justify-between gap-2">
                  <div class="flex flex-wrap items-center gap-2">
                    <span class="font-display font-bold text-light-primary dark:text-dark-primary">
                      <c:out value="${m.courseCode}" />
                    </span>
                    <span class="font-semibold">
                      <c:out value="${m.title}" />
                    </span>
                    <span
                      class="px-2 py-0.5 rounded-full text-xs bg-light-surface-container-high dark:bg-dark-surface-container-high">
                      <c:out value="${m.type}" />
                    </span>
                    <c:if test="${m.pastMaterial}">
                      <span
                        class="px-2 py-0.5 rounded-full text-xs bg-light-tertiary-container text-light-on-tertiary-container dark:bg-dark-tertiary-container dark:text-dark-on-tertiary-container">Past
                        Material</span>
                    </c:if>
                    <c:if test="${m.unofficial and not m.pastMaterial}">
                      <span
                        class="px-2 py-0.5 rounded-full text-xs bg-light-surface-container-highest dark:bg-dark-surface-container-highest">Unofficial</span>
                    </c:if>
                  </div>
                  <span class="text-xs text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    Submitted by
                    <c:out value="${m.submitterName}" /> (
                    <c:out value="${m.submitterEmail}" />)
                  </span>
                </div>

                <c:if test="${not empty m.description}">
                  <p class="text-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    <c:out value="${m.description}" />
                  </p>
                </c:if>

                <div class="flex flex-wrap items-center gap-4 text-xs">
                  <c:if test="${not empty m.storedPath}">
                    <a href="${pageContext.request.contextPath}/materials/download?id=${m.id}"
                      class="text-light-secondary dark:text-dark-secondary font-medium hover:underline">
                      Download / inspect (
                      <c:out value="${m.originalFilename}" />)
                    </a>
                  </c:if>
                  <c:if test="${not empty m.driveUrl}">
                    <a href="${m.driveUrl}" target="_blank" rel="noopener noreferrer"
                      class="text-light-secondary dark:text-dark-secondary font-medium hover:underline">Open Drive
                      link</a>
                  </c:if>
                  <c:if test="${not empty m.externalUrl}">
                    <a href="${m.externalUrl}" target="_blank" rel="noopener noreferrer"
                      class="text-light-secondary dark:text-dark-secondary font-medium hover:underline">Open external
                      link</a>
                  </c:if>
                  <c:if test="${not empty m.academicYear}">
                    <span>Exam:
                      <c:out value="${m.academicYear}" /> Sem ${m.examSemester}
                    </span>
                  </c:if>
                </div>

                <c:choose>
                  <c:when test="${m.canApproveReject}">
                    <div
                      class="flex flex-wrap gap-3 pt-2 border-t border-light-outline-variant/60 dark:border-dark-outline-variant/60">
                      <form method="post" action="${pageContext.request.contextPath}/materials/review"
                        class="flex flex-wrap gap-2 items-center">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="action" value="approve">
                        <input type="hidden" name="materialId" value="${m.id}">
                        <input type="text" name="reviewNote" placeholder="Optional approval note"
                          class="rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-2.5 py-1 text-xs">
                        <button type="submit"
                          class="px-3 py-1 rounded-sm bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary text-xs font-semibold hover:opacity-90">Approve</button>
                      </form>

                      <form method="post" action="${pageContext.request.contextPath}/materials/review"
                        class="flex flex-wrap gap-2 items-center">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="action" value="reject">
                        <input type="hidden" name="materialId" value="${m.id}">
                        <input type="text" name="reviewNote" placeholder="Rejection reason (required)" required
                          class="rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-2.5 py-1 text-xs">
                        <button type="submit"
                          class="px-3 py-1 rounded-sm bg-light-error dark:bg-dark-error text-light-on-error dark:text-dark-on-error text-xs font-semibold hover:opacity-90">Reject</button>
                      </form>
                    </div>
                  </c:when>
                  <c:otherwise>
                    <p class="text-xs text-light-on-surface-variant dark:text-dark-on-surface-variant">
                      View only (either your own submission, an official module requiring dean approval, or admin
                      view-only scope).
                    </p>
                  </c:otherwise>
                </c:choose>
              </article>
            </c:forEach>
          </div>
        </section>

        <!-- Open Reports Queue (Dean / Scope Admin) -->
        <section class="space-y-4">
          <h2 class="font-display text-lg font-bold text-light-primary dark:text-dark-primary">Open Material Reports
          </h2>
          <c:if test="${empty openReports}">
            <p class="text-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">No open reports in your
              scope.</p>
          </c:if>
          <div class="space-y-3">
            <c:forEach var="r" items="${openReports}">
              <div
                class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-4 flex flex-wrap items-center justify-between gap-4">
                <div class="space-y-1 text-sm">
                  <div>
                    <strong class="text-light-primary dark:text-dark-primary">
                      <c:out value="${r.courseCode}" />
                    </strong> —
                    <span class="font-semibold">
                      <c:out value="${r.materialTitle}" />
                    </span>
                    <span class="text-xs text-light-on-surface-variant dark:text-dark-on-surface-variant">(
                      <c:out value="${r.materialStatus}" />)
                    </span>
                  </div>
                  <p class="text-xs"><strong>Reason:</strong>
                    <c:out value="${r.reason}" />
                  </p>
                  <p class="text-xs text-light-on-surface-variant dark:text-dark-on-surface-variant">Reported by
                    <c:out value="${r.reporterName}" /> (
                    <c:out value="${r.reporterEmail}" />)
                  </p>
                </div>
                <div class="flex flex-wrap gap-2">
                  <c:if test="${r.canDeprecate and r.materialStatus == 'APPROVED'}">
                    <form method="post" action="${pageContext.request.contextPath}/materials/review">
                      <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                      <input type="hidden" name="action" value="reportDeprecate">
                      <input type="hidden" name="reportId" value="${r.id}">
                      <button type="submit"
                        class="px-3 py-1 rounded-sm bg-light-error dark:bg-dark-error text-light-on-error dark:text-dark-on-error text-xs font-semibold">Deprecate
                        &amp; Resolve</button>
                    </form>
                  </c:if>
                  <c:if test="${r.canDismiss}">
                    <form method="post" action="${pageContext.request.contextPath}/materials/review">
                      <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                      <input type="hidden" name="action" value="reportDismiss">
                      <input type="hidden" name="reportId" value="${r.id}">
                      <button type="submit"
                        class="px-3 py-1 rounded-sm border border-light-outline-variant dark:border-dark-outline-variant text-xs font-medium hover:bg-light-surface-container dark:hover:bg-dark-surface-container-high">Dismiss
                        Report</button>
                    </form>
                  </c:if>
                </div>
              </div>
            </c:forEach>
          </div>
        </section>

        <!-- Approved & Deprecated Lifecycle Management -->
        <section class="space-y-4">
          <h2 class="font-display text-lg font-bold text-light-primary dark:text-dark-primary">Approved &amp; Deprecated
            Materials</h2>
          <div class="space-y-3">
            <c:forEach var="m" items="${managedItems}">
              <div
                class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-4 flex flex-wrap items-center justify-between gap-3">
                <div class="flex flex-wrap items-center gap-2 text-sm">
                  <strong class="text-light-primary dark:text-dark-primary">
                    <c:out value="${m.courseCode}" />
                  </strong>
                  <span>
                    <c:out value="${m.title}" />
                  </span>
                  <span
                    class="px-2 py-0.5 rounded-full text-xs bg-light-surface-container-high dark:bg-dark-surface-container-high">
                    <c:out value="${m.type}" />
                  </span>
                  <span
                    class="px-2 py-0.5 rounded-full text-xs font-medium ${m.status == 'APPROVED' ? 'bg-light-secondary-container text-light-on-secondary-container dark:bg-dark-secondary-container dark:text-dark-on-secondary-container' : 'bg-light-error-container text-light-on-error-container dark:bg-dark-error-container dark:text-dark-on-error-container'}">
                    <c:out value="${m.status}" />
                  </span>
                  <c:if test="${m.isOfficial}">
                    <span
                      class="px-2 py-0.5 rounded-full text-xs font-semibold bg-light-primary text-light-on-primary dark:bg-dark-primary dark:text-dark-on-primary">Official</span>
                  </c:if>
                </div>
                <c:if test="${m.canDeanManage}">
                  <div class="flex flex-wrap gap-2">
                    <c:if test="${m.status == 'APPROVED' and not m.isOfficial}">
                      <form method="post" action="${pageContext.request.contextPath}/materials/review">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="action" value="markOfficial">
                        <input type="hidden" name="materialId" value="${m.id}">
                        <button type="submit"
                          class="px-3 py-1 rounded-sm bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary text-xs font-semibold">Mark
                          Official</button>
                      </form>
                    </c:if>
                    <c:if test="${m.status == 'APPROVED'}">
                      <form method="post" action="${pageContext.request.contextPath}/materials/review">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="action" value="deprecate">
                        <input type="hidden" name="materialId" value="${m.id}">
                        <button type="submit"
                          class="px-3 py-1 rounded-sm border border-light-error dark:border-dark-error text-light-error dark:text-dark-error text-xs font-medium">Deprecate</button>
                      </form>
                    </c:if>
                    <c:if test="${m.status == 'DEPRECATED'}">
                      <form method="post" action="${pageContext.request.contextPath}/materials/review">
                        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                        <input type="hidden" name="action" value="restore">
                        <input type="hidden" name="materialId" value="${m.id}">
                        <button type="submit"
                          class="px-3 py-1 rounded-sm border border-light-secondary dark:border-dark-secondary text-light-secondary dark:text-dark-secondary text-xs font-medium">Restore</button>
                      </form>
                    </c:if>
                  </div>
                </c:if>
              </div>
            </c:forEach>
          </div>
        </section>

        <!-- Course Review Delegation (Dean) -->
        <section class="space-y-4">
          <h2 class="font-display text-lg font-bold text-light-primary dark:text-dark-primary">Course Review Delegations
          </h2>
          <c:if test="${isDean and not empty deanCourses}">
            <details
              class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-4">
              <summary class="cursor-pointer font-display font-semibold text-light-primary dark:text-dark-primary">
                Delegate course review to an offering instructor</summary>
              <form method="post" action="${pageContext.request.contextPath}/materials/review"
                class="mt-4 flex flex-wrap gap-3 items-end">
                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                <input type="hidden" name="action" value="delegate">
                <label class="block text-sm">
                  <span class="block font-medium mb-1">Course</span>
                  <select name="courseId" required
                    class="rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-1.5 text-sm">
                    <c:forEach var="co" items="${deanCourses}">
                      <option value="${co.id}">
                        <c:out value="${co.code}" /> —
                        <c:out value="${co.title}" />
                      </option>
                    </c:forEach>
                  </select>
                </label>
                <label class="block text-sm">
                  <span class="block font-medium mb-1">Instructor email</span>
                  <input type="email" name="email" placeholder="instructor@university.edu" required
                    class="rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-1.5 text-sm">
                </label>
                <button type="submit"
                  class="px-4 py-1.5 rounded-sm bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary text-sm font-semibold">Delegate</button>
              </form>
            </details>
          </c:if>

          <c:if test="${empty delegations}">
            <p class="text-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">No review delegations
              active in your scope.</p>
          </c:if>
          <div class="space-y-2">
            <c:forEach var="d" items="${delegations}">
              <div
                class="rounded-md border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container px-4 py-3 flex flex-wrap items-center justify-between gap-2 text-sm">
                <div>
                  <strong class="text-light-primary dark:text-dark-primary">
                    <c:out value="${d.courseCode}" />
                  </strong> —
                  <c:out value="${d.instructorName}" /> (
                  <c:out value="${d.instructorEmail}" />)
                </div>
                <c:if test="${isDean}">
                  <form method="post" action="${pageContext.request.contextPath}/materials/review">
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <input type="hidden" name="action" value="revokeDelegation">
                    <input type="hidden" name="delegationId" value="${d.id}">
                    <button type="submit"
                      class="px-3 py-1 rounded-sm border border-light-error dark:border-dark-error text-light-error dark:text-dark-error text-xs font-medium">Revoke</button>
                  </form>
                </c:if>
              </div>
            </c:forEach>
          </div>
        </section>
      </main>
    </body>

    </html>