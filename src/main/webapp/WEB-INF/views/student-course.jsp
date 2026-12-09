<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
  <title><c:out value="${course.code}" /> — Course Materials — EduVault</title>
</head>
<body class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
  <%@ include file="/WEB-INF/jspf/student-shell-start.jspf" %>

  <c:if test="${param.reported == '1'}">
    <div role="status" aria-live="polite"
         class="rounded-lg bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container p-md flex items-center gap-sm font-label text-label-md">
      <span class="material-symbols-outlined text-[20px] shrink-0" aria-hidden="true">check_circle</span>
      <span>Report submitted to the department dean for review.</span>
    </div>
  </c:if>

  <!-- Course Header -->
  <section class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col md:flex-row md:items-center justify-between gap-lg shadow-sm">
    <div class="flex flex-col gap-xs min-w-0">
      <div class="flex items-center gap-sm flex-wrap">
        <a href="${base}/student/courses"
           class="inline-flex items-center gap-xs font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted hover:text-light-accent dark:hover:text-dark-accent">
          <span class="material-symbols-outlined text-[16px]" aria-hidden="true">arrow_back</span>
          <span>My courses</span>
        </a>
        <span class="text-light-on-surface-muted dark:text-dark-on-surface-muted" aria-hidden="true">/</span>
        <span class="font-code text-code-md text-light-accent dark:text-dark-accent"><c:out value="${course.code}" /></span>
      </div>
      <h1 class="font-headline text-headline-md sm:text-headline-lg text-light-primary dark:text-dark-primary">
        <c:out value="${course.title}" />
      </h1>
      <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted tabular-nums">
        <c:out value="${course.departmentName}" />
        <c:if test="${not empty course.creditHours}"> &middot; ${course.creditHours} credits</c:if>
        &middot; ${totalMaterials} ${totalMaterials == 1 ? 'material' : 'materials'}
      </p>
      <c:if test="${not empty course.description}">
        <p class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted max-w-prose pt-xs">
          <c:out value="${course.description}" />
        </p>
      </c:if>
    </div>
    <a href="${base}/materials/submit?courseId=${course.id}"
       class="inline-flex items-center justify-center gap-sm px-lg py-md rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent shrink-0">
      <span class="material-symbols-outlined text-[18px]" aria-hidden="true">upload_file</span>
      <span>Submit material</span>
    </a>
  </section>

  <!-- Category Tabs -->
  <div class="flex flex-col gap-lg">
    <div role="tablist" aria-label="Course material categories"
         class="flex items-center gap-sm border-b border-light-border dark:border-dark-border overflow-x-auto pb-sm">
      <button role="tab" id="tab-modules" type="button" aria-selected="true" aria-controls="panel-modules" tabindex="0"
              class="course-tab px-lg py-sm rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-lg whitespace-nowrap focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
        Official modules (${fn:length(grouped['OFFICIAL_MODULE'])})
      </button>
      <button role="tab" id="tab-notes" type="button" aria-selected="false" aria-controls="panel-notes" tabindex="-1"
              class="course-tab px-lg py-sm rounded-sm text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-lg whitespace-nowrap focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
        Notes (${fn:length(grouped['THIRD_PARTY_NOTES'])})
      </button>
      <button role="tab" id="tab-mid" type="button" aria-selected="false" aria-controls="panel-mid" tabindex="-1"
              class="course-tab px-lg py-sm rounded-sm text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-lg whitespace-nowrap focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
        Past mid exams (${fn:length(grouped['PAST_MID_EXAM'])})
      </button>
      <button role="tab" id="tab-final" type="button" aria-selected="false" aria-controls="panel-final" tabindex="-1"
              class="course-tab px-lg py-sm rounded-sm text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-lg whitespace-nowrap focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
        Past final exams (${fn:length(grouped['PAST_FINAL_EXAM'])})
      </button>
      <button role="tab" id="tab-videos" type="button" aria-selected="false" aria-controls="panel-videos" tabindex="-1"
              class="course-tab px-lg py-sm rounded-sm text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-lg whitespace-nowrap focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
        Videos (${fn:length(grouped['VIDEO_LINK'])})
      </button>
    </div>

    <c:forEach var="tabDef" items="OFFICIAL_MODULE:panel-modules:tab-modules:official modules,THIRD_PARTY_NOTES:panel-notes:tab-notes:notes,PAST_MID_EXAM:panel-mid:tab-mid:past mid exams,PAST_FINAL_EXAM:panel-final:tab-final:past final exams,VIDEO_LINK:panel-videos:tab-videos:video links" varStatus="st">
      <c:set var="parts" value="${fn:split(tabDef, ':')}" />
      <c:set var="typeKey" value="${parts[0]}" />
      <c:set var="panelId" value="${parts[1]}" />
      <c:set var="tabId" value="${parts[2]}" />
      <c:set var="emptyLabel" value="${parts[3]}" />
      <c:set var="itemsList" value="${grouped[typeKey]}" />

      <div role="tabpanel" id="${panelId}" aria-labelledby="${tabId}" tabindex="0"
           <c:if test="${not st.first}">hidden</c:if>
           class="flex flex-col gap-md">
        <c:choose>
          <c:when test="${empty itemsList}">
            <div class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-2xl text-center flex flex-col items-center gap-sm">
              <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                No <c:out value="${emptyLabel}" /> have been published for this course yet.
              </p>
              <a href="${base}/materials/submit?courseId=${course.id}&type=${typeKey}"
                 class="font-label text-label-lg text-light-accent dark:text-dark-accent hover:underline">
                Submit a resource for review
              </a>
            </div>
          </c:when>
          <c:otherwise>
            <c:forEach var="m" items="${itemsList}">
              <article class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col gap-md shadow-sm">
                <div class="flex flex-col gap-xs">
                  <div class="flex flex-wrap items-center gap-sm">
                    <c:if test="${m.isOfficial}">
                      <span class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-md">
                        <span class="material-symbols-outlined text-[14px]" aria-hidden="true">verified</span>
                        <span>Official</span>
                      </span>
                    </c:if>
                    <c:if test="${m.unofficial and not m.pastMaterial}">
                      <span class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted font-label text-label-md">
                        Unofficial
                      </span>
                    </c:if>
                    <c:if test="${m.pastMaterial}">
                      <span class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted font-label text-label-md">
                        Past material &middot; Unofficial
                      </span>
                    </c:if>
                    <c:if test="${m.status == 'DEPRECATED'}">
                      <span class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-warning-container dark:bg-dark-warning-container text-light-on-warning-container dark:text-dark-on-warning-container font-label text-label-md">
                        <span class="material-symbols-outlined text-[14px]" aria-hidden="true">schedule</span>
                        <span>Outdated</span>
                      </span>
                    </c:if>
                    <c:if test="${not empty m.academicYear}">
                      <span class="font-code text-code-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
                        <c:out value="${m.academicYear}" /><c:if test="${not empty m.examSemester}"> &middot; Sem ${m.examSemester}</c:if>
                      </span>
                    </c:if>
                  </div>

                  <h2 class="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                    <c:out value="${m.title}" />
                  </h2>
                  <c:if test="${not empty m.description}">
                    <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted max-w-prose">
                      <c:out value="${m.description}" />
                    </p>
                  </c:if>
                </div>

                <footer class="flex flex-wrap items-center justify-between gap-md pt-md border-t border-light-border dark:border-dark-border">
                  <div class="flex flex-wrap items-center gap-sm">
                    <c:if test="${not empty m.storedPath}">
                      <a href="${base}/materials/download?id=${m.id}"
                         class="inline-flex items-center gap-sm px-lg py-sm rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
                        <span class="material-symbols-outlined text-[18px]" aria-hidden="true">download</span>
                        <span>Download</span>
                      </a>
                    </c:if>
                    <c:if test="${not empty m.driveUrl}">
                      <a href="<c:out value='${m.driveUrl}'/>" target="_blank" rel="noopener noreferrer"
                         class="inline-flex items-center gap-sm px-lg py-sm rounded border border-light-border dark:border-dark-border bg-light-card dark:bg-dark-card text-light-on-surface dark:text-dark-on-surface font-label text-label-lg hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
                        <span class="material-symbols-outlined text-[18px]" aria-hidden="true">folder_open</span>
                        <span>Open in Drive</span>
                      </a>
                    </c:if>
                    <c:if test="${not empty m.externalUrl}">
                      <a href="<c:out value='${m.externalUrl}'/>" target="_blank" rel="noopener noreferrer"
                         class="inline-flex items-center gap-sm px-lg py-sm rounded border border-light-border dark:border-dark-border bg-light-card dark:bg-dark-card text-light-on-surface dark:text-dark-on-surface font-label text-label-lg hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
                        <span class="material-symbols-outlined text-[18px]" aria-hidden="true">${m.type == 'VIDEO_LINK' ? 'play_circle' : 'open_in_new'}</span>
                        <span>${m.type == 'VIDEO_LINK' ? 'Watch video' : 'Open link'}</span>
                      </a>
                    </c:if>
                  </div>
                  <c:if test="${m.status == 'APPROVED'}">
                    <button type="button" data-report-id="${m.id}" data-report-title="<c:out value='${m.title}'/>"
                            class="inline-flex items-center gap-xs px-md py-sm rounded text-light-error dark:text-dark-error font-label text-label-md hover:bg-light-error-container dark:hover:bg-dark-error-container focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-error dark:focus-visible:ring-dark-error">
                      <span class="material-symbols-outlined text-[16px]" aria-hidden="true">flag</span>
                      <span>Report</span>
                    </button>
                  </c:if>
                </footer>
              </article>
            </c:forEach>
          </c:otherwise>
        </c:choose>
      </div>
    </c:forEach>
  </div>

  <c:set var="reportReturnTo" value="course" />
  <%@ include file="/WEB-INF/jspf/report-dialog.jspf" %>
  <%@ include file="/WEB-INF/jspf/student-shell-end.jspf" %>

  <script>
    (function () {
      var tabs = Array.from(document.querySelectorAll('.course-tab'));
      var activeCls = 'course-tab px-lg py-sm rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-lg whitespace-nowrap focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent';
      var inactiveCls = 'course-tab px-lg py-sm rounded-sm text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle font-label text-label-lg whitespace-nowrap focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent';

      function selectTab(tab, moveFocus) {
        tabs.forEach(function (t) {
          var selected = t === tab;
          t.setAttribute('aria-selected', selected ? 'true' : 'false');
          t.setAttribute('tabindex', selected ? '0' : '-1');
          t.className = selected ? activeCls : inactiveCls;
          var panel = document.getElementById(t.getAttribute('aria-controls'));
          if (panel) {
            if (selected) panel.removeAttribute('hidden');
            else panel.setAttribute('hidden', '');
          }
        });
        if (moveFocus) tab.focus();
      }

      tabs.forEach(function (tab, idx) {
        tab.addEventListener('click', function () { selectTab(tab, false); });
        tab.addEventListener('keydown', function (e) {
          if (e.key === 'ArrowRight') {
            e.preventDefault();
            selectTab(tabs[(idx + 1) % tabs.length], true);
          } else if (e.key === 'ArrowLeft') {
            e.preventDefault();
            selectTab(tabs[(idx - 1 + tabs.length) % tabs.length], true);
          }
        });
      });
    })();
  </script>
</body>
</html>
