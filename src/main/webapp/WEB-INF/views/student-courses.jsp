<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
  <title>My Courses — EduVault Student</title>
</head>
<body class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
  <%@ include file="/WEB-INF/jspf/student-shell-start.jspf" %>

  <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-md">
    <div class="flex flex-col gap-xs">
      <h1 class="font-headline text-headline-md sm:text-headline-lg text-light-primary dark:text-dark-primary">My courses</h1>
      <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
        <c:choose>
          <c:when test="${not empty studentInfo.programName}">
            <c:out value="${studentInfo.programName}" /> &middot; Grouped by academic year and semester
          </c:when>
          <c:otherwise>Curriculum courses grouped by academic year and semester</c:otherwise>
        </c:choose>
      </p>
    </div>
  </div>

  <c:choose>
    <c:when test="${empty curriculum}">
      <div class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-3xl text-center flex flex-col items-center gap-md">
        <div class="w-12 h-12 rounded-lg bg-light-surface-subtle dark:bg-dark-surface-subtle text-light-on-surface-muted dark:text-dark-on-surface-muted flex items-center justify-center">
          <span class="material-symbols-outlined text-[24px]" aria-hidden="true">menu_book</span>
        </div>
        <h2 class="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">No courses placed in your program yet</h2>
        <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted max-w-md">
          Courses will appear here once your department places them in your degree program.
        </p>
        <a href="${base}/student/search"
           class="px-lg py-sm rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90">
          Search all materials
        </a>
      </div>
    </c:when>
    <c:otherwise>
      <!-- Filters Bar -->
      <section aria-label="Course filters"
               class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-lg flex flex-col md:flex-row md:items-center justify-between gap-md shadow-sm">
        <div class="flex flex-wrap items-center gap-md">
          <div class="flex items-center gap-sm">
            <label for="filter-year" class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted">Year</label>
            <select id="filter-year"
                    class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-xs font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
              <option value="all">All years</option>
              <c:forEach var="yEntry" items="${curriculum}">
                <option value="${yEntry.key}">Year ${yEntry.key}</option>
              </c:forEach>
            </select>
          </div>
          <div class="flex items-center gap-sm">
            <label for="filter-semester" class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted">Semester</label>
            <select id="filter-semester"
                    class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-xs font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
              <option value="all">All semesters</option>
              <option value="1">Semester 1</option>
              <option value="2">Semester 2</option>
            </select>
          </div>
        </div>

        <div class="flex items-center gap-sm">
          <input id="filter-query" type="search" placeholder="Filter by code or title..."
                 aria-label="Filter courses by code or title"
                 class="w-full md:w-64 rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-xs font-body text-body-md text-light-on-surface dark:text-dark-on-surface placeholder:text-light-on-surface-muted dark:placeholder:text-dark-on-surface-muted focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
          <button id="reset-filters" type="button"
                  class="px-md py-xs rounded border border-light-border dark:border-dark-border font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle shrink-0">Reset</button>
        </div>
      </section>

      <!-- Grouped Courses -->
      <div id="course-groups" class="flex flex-col gap-2xl">
        <c:forEach var="yEntry" items="${curriculum}">
          <c:forEach var="sEntry" items="${yEntry.value}">
            <section class="course-group flex flex-col gap-lg" data-year="${yEntry.key}" data-semester="${sEntry.key}">
              <div class="flex items-center justify-between border-b border-light-border dark:border-dark-border pb-sm">
                <h2 class="font-headline text-headline-sm sm:text-headline-md text-light-on-surface dark:text-dark-on-surface">
                  Year ${yEntry.key} &middot; Semester ${sEntry.key}
                </h2>
                <span class="font-label text-label-md text-light-on-surface-muted dark:text-dark-on-surface-muted tabular-nums">
                  ${fn:length(sEntry.value)} ${fn:length(sEntry.value) == 1 ? 'course' : 'courses'}
                </span>
              </div>
              <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-lg items-stretch">
                <c:forEach var="co" items="${sEntry.value}">
                  <a href="${base}/student/course?id=${co.courseId}"
                     data-search="<c:out value='${fn:toLowerCase(co.courseCode)} ${fn:toLowerCase(co.courseTitle)}'/>"
                     class="course-card h-full rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col justify-between gap-md shadow-sm transition-colors duration-state-change ease-state-change hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
                    <div class="flex items-center justify-between gap-sm">
                      <span class="font-code text-code-md text-light-accent dark:text-dark-accent"><c:out value="${co.courseCode}" /></span>
                      <div class="flex items-center gap-xs">
                        <c:if test="${not co.required}">
                          <span class="px-sm py-xs rounded-sm bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border font-label text-label-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">Elective</span>
                        </c:if>
                        <span class="material-symbols-outlined text-[18px] text-light-on-surface-muted dark:text-dark-on-surface-muted" aria-hidden="true">arrow_forward</span>
                      </div>
                    </div>
                    <div class="flex flex-col gap-xs">
                      <h3 class="font-title text-title-md text-light-on-surface dark:text-dark-on-surface"><c:out value="${co.courseTitle}" /></h3>
                      <p class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted tabular-nums">
                        ${co.materialCount} ${co.materialCount == 1 ? 'material' : 'materials'}
                        <c:if test="${not empty co.creditHours}"> &middot; ${co.creditHours} credits</c:if>
                      </p>
                    </div>
                  </a>
                </c:forEach>
              </div>
            </section>
          </c:forEach>
        </c:forEach>
      </div>

      <div id="filter-empty" hidden
           class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-3xl text-center flex flex-col items-center gap-md">
        <div class="w-12 h-12 rounded-lg bg-light-surface-subtle dark:bg-dark-surface-subtle text-light-on-surface-muted dark:text-dark-on-surface-muted flex items-center justify-center">
          <span class="material-symbols-outlined text-[24px]" aria-hidden="true">filter_alt_off</span>
        </div>
        <h2 class="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">No matching courses</h2>
        <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">Try adjusting your year, semester, or search query.</p>
      </div>

      <script>
        (function () {
          var yearEl = document.getElementById('filter-year');
          var semEl = document.getElementById('filter-semester');
          var queryEl = document.getElementById('filter-query');
          var resetBtn = document.getElementById('reset-filters');
          var emptyEl = document.getElementById('filter-empty');

          function applyFilters() {
            var y = yearEl ? yearEl.value : 'all';
            var s = semEl ? semEl.value : 'all';
            var q = queryEl ? queryEl.value.trim().toLowerCase() : '';
            var visibleGroups = 0;

            document.querySelectorAll('.course-group').forEach(function (group) {
              var matchMeta = (y === 'all' || group.dataset.year === y)
                           && (s === 'all' || group.dataset.semester === s);
              var visibleCards = 0;
              group.querySelectorAll('.course-card').forEach(function (card) {
                var text = card.dataset.search || '';
                var show = matchMeta && (!q || text.indexOf(q) !== -1);
                if (show) {
                  card.removeAttribute('hidden');
                  visibleCards++;
                } else {
                  card.setAttribute('hidden', '');
                }
              });
              if (visibleCards > 0) {
                group.removeAttribute('hidden');
                visibleGroups++;
              } else {
                group.setAttribute('hidden', '');
              }
            });

            if (emptyEl) {
              if (visibleGroups === 0) emptyEl.removeAttribute('hidden');
              else emptyEl.setAttribute('hidden', '');
            }
          }

          if (yearEl) yearEl.addEventListener('change', applyFilters);
          if (semEl) semEl.addEventListener('change', applyFilters);
          if (queryEl) queryEl.addEventListener('input', applyFilters);
          if (resetBtn) {
            resetBtn.addEventListener('click', function () {
              if (yearEl) yearEl.value = 'all';
              if (semEl) semEl.value = 'all';
              if (queryEl) queryEl.value = '';
              applyFilters();
            });
          }
        })();
      </script>
    </c:otherwise>
  </c:choose>

  <%@ include file="/WEB-INF/jspf/student-shell-end.jspf" %>
</body>
</html>
