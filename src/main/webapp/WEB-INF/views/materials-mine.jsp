<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
  <title>My Submissions — EduVault</title>
</head>
<body class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
  <%@ include file="/WEB-INF/jspf/student-shell-start.jspf" %>

  <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-md">
    <div class="flex flex-col gap-xs">
      <h1 class="font-headline text-headline-md sm:text-headline-lg text-light-primary dark:text-dark-primary">My submissions</h1>
      <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
        Review status and moderator feedback for materials you have shared.
      </p>
    </div>
    <a href="${base}/materials/submit"
       class="inline-flex items-center justify-center gap-sm px-lg py-md rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90 shrink-0">
      <span class="material-symbols-outlined text-[18px]" aria-hidden="true">upload_file</span>
      <span>Submit material</span>
    </a>
  </div>

  <c:if test="${not empty error}">
    <div role="alert" aria-live="polite"
         class="rounded-lg bg-light-error-container dark:bg-dark-error-container border border-light-error dark:border-dark-error text-light-on-error-container dark:text-dark-on-error-container p-md flex items-center gap-sm font-label text-label-md">
      <span class="material-symbols-outlined text-[20px] text-light-error dark:text-dark-error shrink-0" aria-hidden="true">error</span>
      <span><c:out value="${error}" /></span>
    </div>
  </c:if>
  <c:if test="${param.submitted == '1' and empty error}">
    <div role="status" aria-live="polite"
         class="rounded-lg bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container p-md flex items-center gap-sm font-label text-label-md">
      <span class="material-symbols-outlined text-[20px] shrink-0" aria-hidden="true">check_circle</span>
      <span>Submission received! It is now PENDING moderator review.</span>
    </div>
  </c:if>

  <!-- Status Filters -->
  <div role="group" aria-label="Filter submissions by status" class="flex flex-wrap items-center gap-sm">
    <button type="button" data-status-filter="all" aria-pressed="true"
            class="status-chip px-md py-xs rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-md">All</button>
    <button type="button" data-status-filter="pending" aria-pressed="false"
            class="status-chip px-md py-xs rounded-sm border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-md">Pending</button>
    <button type="button" data-status-filter="approved" aria-pressed="false"
            class="status-chip px-md py-xs rounded-sm border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-md">Approved</button>
    <button type="button" data-status-filter="rejected" aria-pressed="false"
            class="status-chip px-md py-xs rounded-sm border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-md">Rejected</button>
    <button type="button" data-status-filter="deprecated" aria-pressed="false"
            class="status-chip px-md py-xs rounded-sm border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-md">Deprecated</button>
  </div>

  <!-- Submissions List -->
  <div id="submissions-list" class="flex flex-col gap-md">
    <c:forEach var="m" items="${submissions}">
      <c:set var="statusLower" value="${fn:toLowerCase(m.status)}" />
      <article class="submission-card rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col gap-md shadow-sm"
               data-status="<c:out value='${statusLower}'/>">
        <div class="flex flex-wrap items-start justify-between gap-md">
          <div class="flex flex-col gap-xs min-w-0">
            <div class="flex flex-wrap items-center gap-sm">
              <span class="font-code text-code-sm text-light-accent dark:text-dark-accent"><c:out value="${m.courseCode}" /></span>
              <span class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
                <c:out value="${fn:replace(fn:toLowerCase(m.type), '_', ' ')}" />
                <c:if test="${not empty m.submittedAt}">
                  &middot; Submitted <fmt:formatDate value="${m.submittedAt}" pattern="MMM d, yyyy" />
                </c:if>
              </span>
            </div>
            <h2 class="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
              <c:out value="${m.title}" />
            </h2>
            <c:if test="${not empty m.description}">
              <p class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted max-w-prose">
                <c:out value="${m.description}" />
              </p>
            </c:if>
          </div>

          <c:choose>
            <c:when test="${m.status == 'APPROVED'}">
              <span class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-md shrink-0">
                <span class="material-symbols-outlined text-[14px]" aria-hidden="true">check</span>
                <span>Approved</span>
              </span>
            </c:when>
            <c:when test="${m.status == 'PENDING'}">
              <span class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-warning-container dark:bg-dark-warning-container text-light-on-warning-container dark:text-dark-on-warning-container font-label text-label-md shrink-0">Pending</span>
            </c:when>
            <c:when test="${m.status == 'REJECTED'}">
              <span class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container font-label text-label-md shrink-0">Rejected</span>
            </c:when>
            <c:otherwise>
              <span class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted font-label text-label-md shrink-0">Deprecated</span>
            </c:otherwise>
          </c:choose>
        </div>

        <c:if test="${not empty m.reviewNote}">
          <div class="p-md rounded flex flex-col gap-xs ${m.status == 'REJECTED' ? 'bg-light-error-container dark:bg-dark-error-container border border-light-error dark:border-dark-error text-light-on-error-container dark:text-dark-on-error-container' : 'bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border'}">
            <span class="font-label text-label-md">
              Reviewer&rsquo;s note<c:if test="${not empty m.reviewerName}"> (<c:out value="${m.reviewerName}" />)</c:if>
            </span>
            <p class="font-body text-body-sm ${m.status == 'REJECTED' ? '' : 'text-light-on-surface-muted dark:text-dark-on-surface-muted'}">
              <c:out value="${m.reviewNote}" />
            </p>
          </div>
        </c:if>

        <div class="flex flex-wrap items-center gap-md text-body-sm font-label">
          <c:if test="${not empty m.academicYear}">
            <span class="text-light-on-surface-muted dark:text-dark-on-surface-muted">
              Exam: <c:out value="${m.academicYear}" /> Sem ${m.examSemester}
            </span>
          </c:if>
          <c:if test="${not empty m.storedPath}">
            <a href="${base}/materials/download?id=${m.id}" class="text-light-accent dark:text-dark-accent hover:underline">
              Download (<c:out value="${m.originalFilename}" />)
            </a>
          </c:if>
          <c:if test="${not empty m.driveUrl}">
            <a href="<c:out value='${m.driveUrl}'/>" target="_blank" rel="noopener noreferrer"
               class="text-light-accent dark:text-dark-accent hover:underline">Open Drive link</a>
          </c:if>
          <c:if test="${not empty m.externalUrl}">
            <a href="<c:out value='${m.externalUrl}'/>" target="_blank" rel="noopener noreferrer"
               class="text-light-accent dark:text-dark-accent hover:underline">Open external link</a>
          </c:if>
        </div>
      </article>
    </c:forEach>
  </div>

  <div id="submissions-empty" <c:if test="${not empty submissions}">hidden</c:if>
       class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-3xl text-center flex flex-col items-center gap-md">
    <div class="w-12 h-12 rounded-lg bg-light-surface-subtle dark:bg-dark-surface-subtle text-light-on-surface-muted dark:text-dark-on-surface-muted flex items-center justify-center">
      <span class="material-symbols-outlined text-[24px]" aria-hidden="true">fact_check</span>
    </div>
    <h2 class="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">No submissions match this status</h2>
    <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted max-w-md">
      Share lecture notes, past exams, or helpful video links with your classmates for review.
    </p>
    <a href="${base}/materials/submit"
       class="px-lg py-sm rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg">
      Submit material
    </a>
  </div>

  <%@ include file="/WEB-INF/jspf/student-shell-end.jspf" %>

  <script>
    (function () {
      var chips = document.querySelectorAll('.status-chip');
      var cards = document.querySelectorAll('.submission-card');
      var emptyEl = document.getElementById('submissions-empty');
      var activeCls = 'status-chip px-md py-xs rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-md';
      var inactiveCls = 'status-chip px-md py-xs rounded-sm border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-md';

      chips.forEach(function (chip) {
        chip.addEventListener('click', function () {
          var status = chip.getAttribute('data-status-filter');
          chips.forEach(function (c) {
            var active = c === chip;
            c.className = active ? activeCls : inactiveCls;
            c.setAttribute('aria-pressed', active ? 'true' : 'false');
          });
          var visible = 0;
          cards.forEach(function (card) {
            var show = status === 'all' || card.getAttribute('data-status') === status;
            if (show) {
              card.removeAttribute('hidden');
              visible++;
            } else {
              card.setAttribute('hidden', '');
            }
          });
          if (emptyEl) {
            if (visible === 0) emptyEl.removeAttribute('hidden');
            else emptyEl.setAttribute('hidden', '');
          }
        });
      });
    })();
  </script>
</body>
</html>
