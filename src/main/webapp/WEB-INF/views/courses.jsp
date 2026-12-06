<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <title>Courses &amp; Offerings EduVault</title>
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
            <h1 class="font-display text-xl sm:text-2xl font-bold text-light-primary dark:text-dark-primary">Courses
              &amp; Offerings</h1>
            <c:if test="${not canWrite}">
              <span
                class="px-2.5 py-0.5 rounded-full text-xs font-medium bg-light-surface-container-high dark:bg-dark-surface-container-high text-light-on-surface-variant dark:text-dark-on-surface-variant">Read-only</span>
            </c:if>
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
            Saved changes to academic structure.
          </div>
        </c:if>

        <!-- Search and Program Curriculum Filter -->
        <section
          class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-5 space-y-4">
          <form method="get" action="${pageContext.request.contextPath}/courses"
            class="grid grid-cols-1 sm:grid-cols-3 gap-4 items-end">
            <label class="block text-sm">
              <span class="block font-medium mb-1">Search courses (code or title)</span>
              <input type="text" name="q" value="${searchQuery}" placeholder="e.g. SENG3041 or Architecture"
                class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
            </label>
            <label class="block text-sm">
              <span class="block font-medium mb-1">Filter curriculum by program</span>
              <select name="programId"
                class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                <option value="">All programs</option>
                <c:forEach var="p" items="${programs}">
                  <option value="${p.id}" <c:if test="${p.id == selectedProgramId}">selected</c:if>>
                    <c:out value="${p.code}" /> —
                    <c:out value="${p.name}" /> (${p.years} yrs)
                  </option>
                </c:forEach>
              </select>
            </label>
            <div class="flex gap-2">
              <button type="submit"
                class="px-4 py-2 rounded-sm bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary text-sm font-medium hover:opacity-90">Apply</button>
              <a href="${pageContext.request.contextPath}/courses"
                class="px-4 py-2 rounded-sm border border-light-outline-variant dark:border-dark-outline-variant text-sm font-medium hover:bg-light-surface-container dark:hover:bg-dark-surface-container-high">Reset</a>
            </div>
          </form>
        </section>

        <!-- Management Actions (only shown to authorized roles) -->
        <c:if test="${canWrite}">
          <section class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <c:if test="${systemAdmin}">
              <details
                class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-4">
                <summary class="cursor-pointer font-display font-semibold text-light-primary dark:text-dark-primary">Add
                  academic term</summary>
                <form method="post" action="${pageContext.request.contextPath}/courses" class="mt-4 space-y-3">
                  <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                  <input type="hidden" name="action" value="term">
                  <label class="block text-sm">
                    <span class="block font-medium mb-1">Academic year</span>
                    <input name="year" placeholder="2026/2027" required
                      class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                  </label>
                  <label class="block text-sm">
                    <span class="block font-medium mb-1">Semester</span>
                    <select name="semester" required
                      class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                      <option value="1">1</option>
                      <option value="2">2</option>
                    </select>
                  </label>
                  <label class="inline-flex items-center gap-2 text-sm">
                    <input type="checkbox" name="current" class="rounded-sm">
                    <span>Set as current term</span>
                  </label>
                  <div>
                    <button
                      class="px-4 py-2 rounded-sm bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary text-sm font-medium hover:opacity-90">Add
                      term</button>
                  </div>
                </form>
              </details>
            </c:if>

            <c:if test="${not empty manageableDepartments}">
              <details
                class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-4">
                <summary class="cursor-pointer font-display font-semibold text-light-primary dark:text-dark-primary">Add
                  course to shared catalog</summary>
                <form method="post" action="${pageContext.request.contextPath}/courses" class="mt-4 space-y-3">
                  <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                  <input type="hidden" name="action" value="course">
                  <label class="block text-sm">
                    <span class="block font-medium mb-1">Owning department</span>
                    <select name="departmentId" required
                      class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                      <c:forEach var="d" items="${manageableDepartments}">
                        <option value="${d.id}">
                          <c:out value="${d.name}" /> (
                          <c:out value="${d.code}" />)
                        </option>
                      </c:forEach>
                    </select>
                  </label>
                  <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                    <label class="block text-sm">
                      <span class="block font-medium mb-1">Course code</span>
                      <input name="code" placeholder="SENG3041" required
                        class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm uppercase">
                    </label>
                    <label class="block text-sm">
                      <span class="block font-medium mb-1">Credit hours / ECTS (optional)</span>
                      <input type="number" name="credits" min="1" max="12" placeholder="Leave blank if TBD"
                        class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                    </label>
                  </div>
                  <label class="block text-sm">
                    <span class="block font-medium mb-1">Title</span>
                    <input name="title" required
                      class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                  </label>
                  <label class="block text-sm">
                    <span class="block font-medium mb-1">Description (optional)</span>
                    <textarea name="description" rows="2"
                      class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm"></textarea>
                  </label>
                  <button
                    class="px-4 py-2 rounded-sm bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary text-sm font-medium hover:opacity-90">Add
                    course</button>
                </form>
              </details>
            </c:if>

            <c:if test="${not empty manageablePrograms and not empty allCourses}">
              <details
                class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-4">
                <summary class="cursor-pointer font-display font-semibold text-light-primary dark:text-dark-primary">
                  Place course in program</summary>
                <form method="post" action="${pageContext.request.contextPath}/courses" class="mt-4 space-y-3">
                  <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                  <input type="hidden" name="action" value="place">
                  <label class="block text-sm">
                    <span class="block font-medium mb-1">Program</span>
                    <select name="programId" required
                      class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                      <c:forEach var="p" items="${manageablePrograms}">
                        <option value="${p.id}">
                          <c:out value="${p.name}" /> (
                          <c:out value="${p.code}" />, ${p.years} yrs)
                        </option>
                      </c:forEach>
                    </select>
                  </label>
                  <label class="block text-sm">
                    <span class="block font-medium mb-1">Course</span>
                    <select name="courseId" required
                      class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                      <c:forEach var="co" items="${allCourses}">
                        <option value="${co.id}">
                          <c:out value="${co.code}" /> —
                          <c:out value="${co.title}" />
                        </option>
                      </c:forEach>
                    </select>
                  </label>
                  <div class="grid grid-cols-2 gap-3">
                    <label class="block text-sm">
                      <span class="block font-medium mb-1">Year of study</span>
                      <input type="number" name="year" min="1" max="7" value="1" required
                        class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                    </label>
                    <label class="block text-sm">
                      <span class="block font-medium mb-1">Semester</span>
                      <select name="semester" required
                        class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                        <option value="1">1</option>
                        <option value="2">2</option>
                      </select>
                    </label>
                  </div>
                  <label class="inline-flex items-center gap-2 text-sm">
                    <input type="checkbox" name="elective" class="rounded-sm">
                    <span>Elective course</span>
                  </label>
                  <div>
                    <button
                      class="px-4 py-2 rounded-sm bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary text-sm font-medium hover:opacity-90">Place
                      course</button>
                  </div>
                </form>
              </details>
            </c:if>

            <c:if test="${not empty manageableCourses and not empty terms}">
              <details
                class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-4">
                <summary class="cursor-pointer font-display font-semibold text-light-primary dark:text-dark-primary">
                  Create course offering</summary>
                <form method="post" action="${pageContext.request.contextPath}/courses" class="mt-4 space-y-3">
                  <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                  <input type="hidden" name="action" value="offering">
                  <label class="block text-sm">
                    <span class="block font-medium mb-1">Course</span>
                    <select name="courseId" required
                      class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                      <c:forEach var="co" items="${manageableCourses}">
                        <option value="${co.id}">
                          <c:out value="${co.code}" /> —
                          <c:out value="${co.title}" />
                        </option>
                      </c:forEach>
                    </select>
                  </label>
                  <label class="block text-sm">
                    <span class="block font-medium mb-1">Academic term</span>
                    <select name="termId" required
                      class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                      <c:forEach var="t" items="${terms}">
                        <option value="${t.id}">
                          <c:out value="${t.name}" />
                          <c:if test="${t.isCurrent}"> (current)</c:if>
                        </option>
                      </c:forEach>
                    </select>
                  </label>
                  <div class="grid grid-cols-2 gap-3">
                    <label class="block text-sm">
                      <span class="block font-medium mb-1">Section</span>
                      <input name="section" value="A" required
                        class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm uppercase">
                    </label>
                    <label class="block text-sm">
                      <span class="block font-medium mb-1">Status</span>
                      <select name="status"
                        class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                        <option value="OPEN">OPEN</option>
                        <option value="CLOSED">CLOSED</option>
                      </select>
                    </label>
                  </div>
                  <button
                    class="px-4 py-2 rounded-sm bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary text-sm font-medium hover:opacity-90">Create
                    offering</button>
                </form>
              </details>
            </c:if>
          </section>
        </c:if>

        <!-- Grouped Program Curriculum View when filtered -->
        <c:if test="${selectedProgramId > 0}">
          <section class="space-y-4">
            <h2 class="font-display text-lg font-bold text-light-primary dark:text-dark-primary">Program Curriculum by
              Year &amp; Semester</h2>
            <c:if test="${empty groupedPlacements}">
              <p class="text-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">No courses placed in
                this program yet.</p>
            </c:if>
            <div class="space-y-4">
              <c:forEach var="yearEntry" items="${groupedPlacements}">
                <div
                  class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-4 space-y-3">
                  <h3 class="font-display font-semibold text-base text-light-primary dark:text-dark-primary">Year
                    ${yearEntry.key}</h3>
                  <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <c:forEach var="semEntry" items="${yearEntry.value}">
                      <div
                        class="rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-low p-3 space-y-2">
                        <h4
                          class="text-xs font-semibold uppercase tracking-wider text-light-secondary dark:text-dark-secondary">
                          Semester ${semEntry.key}</h4>
                        <ul class="space-y-1.5 text-sm">
                          <c:forEach var="item" items="${semEntry.value}">
                            <li class="flex items-center justify-between gap-2">
                              <span>
                                <strong class="font-semibold">
                                  <c:out value="${item.courseCode}" />
                                </strong>
                                <c:out value="${item.courseTitle}" />
                                <c:if test="${not empty item.creditHours}">(${item.creditHours} cr)</c:if>
                              </span>
                              <span
                                class="px-2 py-0.5 rounded-full text-xs ${item.elective ? 'bg-light-tertiary-container text-light-on-tertiary-container dark:bg-dark-tertiary-container dark:text-dark-on-tertiary-container' : 'bg-light-secondary-container text-light-on-secondary-container dark:bg-dark-secondary-container dark:text-dark-on-secondary-container'}">
                                ${item.elective ? 'Elective' : 'Required'}
                              </span>
                            </li>
                          </c:forEach>
                        </ul>
                      </div>
                    </c:forEach>
                  </div>
                </div>
              </c:forEach>
            </div>
          </section>
        </c:if>

        <!-- Shared Course Catalog -->
        <section class="space-y-4">
          <h2 class="font-display text-lg font-bold text-light-primary dark:text-dark-primary">Shared Course Catalog
          </h2>
          <c:if test="${empty courses}">
            <p class="text-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">No matching courses
              found.</p>
          </c:if>
          <div class="space-y-4">
            <c:forEach var="co" items="${courses}">
              <article
                class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-5 space-y-3">
                <div class="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <div class="flex flex-wrap items-center gap-2">
                      <span class="font-display font-bold text-base text-light-primary dark:text-dark-primary">
                        <c:out value="${co.code}" />
                      </span>
                      <span class="font-medium text-base">
                        <c:out value="${co.title}" />
                      </span>
                      <span
                        class="px-2 py-0.5 rounded-full text-xs bg-light-surface-container-high dark:bg-dark-surface-container-high">
                        <c:out value="${co.departmentCode}" />
                      </span>
                      <span
                        class="px-2 py-0.5 rounded-full text-xs bg-light-surface-container-high dark:bg-dark-surface-container-high">
                        ${empty co.creditHours ? 'Credits TBD' : co.creditHours} <c:if
                          test="${not empty co.creditHours}">cr</c:if>
                      </span>
                      <c:if test="${not co.active}">
                        <span
                          class="px-2 py-0.5 rounded-full text-xs bg-light-error-container text-light-on-error-container dark:bg-dark-error-container dark:text-dark-on-error-container">Inactive</span>
                      </c:if>
                    </div>
                    <c:if test="${not empty co.description}">
                      <p class="text-sm text-light-on-surface-variant dark:text-dark-on-surface-variant mt-1">
                        <c:out value="${co.description}" />
                      </p>
                    </c:if>
                  </div>
                  <c:if test="${co.canManage}">
                    <form method="post" action="${pageContext.request.contextPath}/courses">
                      <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                      <input type="hidden" name="action" value="courseActive">
                      <input type="hidden" name="courseId" value="${co.id}">
                      <input type="hidden" name="active" value="${not co.active}">
                      <button type="submit"
                        class="px-3 py-1 rounded-sm border border-light-outline-variant dark:border-dark-outline-variant text-xs font-medium hover:bg-light-surface-container dark:hover:bg-dark-surface-container-high">
                        ${co.active ? 'Deactivate' : 'Activate'}
                      </button>
                    </form>
                  </c:if>
                </div>

                <!-- Program Placements for this course -->
                <div class="text-sm space-y-1">
                  <div
                    class="font-medium text-xs uppercase tracking-wider text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    Program placements</div>
                  <ul class="list-disc list-inside text-sm space-y-0.5">
                    <c:set var="hasPlacements" value="false" />
                    <c:forEach var="pl" items="${placements}">
                      <c:if test="${pl.courseId == co.id}">
                        <c:set var="hasPlacements" value="true" />
                        <li>
                          <c:out value="${pl.programCode}" /> — Year ${pl.yearLevel}, Semester ${pl.semesterNumber}
                          (${pl.elective ? 'Elective' : 'Required'})
                        </li>
                      </c:if>
                    </c:forEach>
                    <c:if test="${not hasPlacements}">
                      <li class="list-none text-light-on-surface-variant dark:text-dark-on-surface-variant">Not placed
                        in any selected program yet.</li>
                    </c:if>
                  </ul>
                </div>

                <!-- Offerings & Instructors for this course -->
                <div
                  class="text-sm space-y-2 pt-2 border-t border-light-outline-variant/60 dark:border-dark-outline-variant/60">
                  <div
                    class="font-medium text-xs uppercase tracking-wider text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    Offerings</div>
                  <c:set var="hasOfferings" value="false" />
                  <div class="space-y-2">
                    <c:forEach var="o" items="${offerings}">
                      <c:if test="${o.courseId == co.id}">
                        <c:set var="hasOfferings" value="true" />
                        <div
                          class="rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-low p-3 space-y-2">
                          <div class="flex flex-wrap items-center justify-between gap-2">
                            <div class="flex items-center gap-2">
                              <span class="font-medium">
                                <c:out value="${o.academicYear}" /> Sem ${o.semesterNumber} — Section
                                <c:out value="${o.section}" />
                              </span>
                              <span
                                class="px-2 py-0.5 rounded-full text-xs font-medium ${o.status == 'OPEN' ? 'bg-light-secondary-container text-light-on-secondary-container dark:bg-dark-secondary-container dark:text-dark-on-secondary-container' : 'bg-light-error-container text-light-on-error-container dark:bg-dark-error-container dark:text-dark-on-error-container'}">
                                <c:out value="${o.status}" />
                              </span>
                            </div>
                            <c:if test="${o.canManage}">
                              <form method="post" action="${pageContext.request.contextPath}/courses">
                                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                <input type="hidden" name="action" value="offeringStatus">
                                <input type="hidden" name="offeringId" value="${o.id}">
                                <input type="hidden" name="status" value="${o.status == 'OPEN' ? 'CLOSED' : 'OPEN'}">
                                <button type="submit"
                                  class="px-2.5 py-1 rounded-sm border border-light-outline-variant dark:border-dark-outline-variant text-xs font-medium hover:bg-light-surface-container dark:hover:bg-dark-surface-container-high">
                                  Set ${o.status == 'OPEN' ? 'CLOSED' : 'OPEN'}
                                </button>
                              </form>
                            </c:if>
                          </div>

                          <div class="flex flex-wrap items-center gap-2 text-xs">
                            <span class="font-medium">Instructors:</span>
                            <c:if test="${empty o.instructors}">
                              <span class="text-light-on-surface-variant dark:text-dark-on-surface-variant">None
                                assigned</span>
                            </c:if>
                            <c:forEach var="inst" items="${o.instructors}">
                              <div
                                class="inline-flex items-center gap-1 px-2 py-0.5 rounded-full bg-light-surface-container-highest dark:bg-dark-surface-container-highest">
                                <span>
                                  <c:out value="${inst.fullName}" /> (
                                  <c:out value="${inst.email}" />)
                                </span>
                                <c:if test="${o.canManage}">
                                  <form method="post" action="${pageContext.request.contextPath}/courses"
                                    class="inline">
                                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                    <input type="hidden" name="action" value="revokeInstructor">
                                    <input type="hidden" name="assignmentId" value="${inst.assignmentId}">
                                    <button type="submit" title="Remove instructor"
                                      class="text-light-error dark:text-dark-error font-bold ml-1 hover:underline">&times;</button>
                                  </form>
                                </c:if>
                              </div>
                            </c:forEach>
                          </div>

                          <c:if test="${o.canManage}">
                            <details class="text-xs">
                              <summary class="cursor-pointer font-medium text-light-secondary dark:text-dark-secondary">
                                Assign instructor</summary>
                              <form method="post" action="${pageContext.request.contextPath}/courses"
                                class="mt-2 flex flex-wrap gap-2 items-center">
                                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                <input type="hidden" name="action" value="assignInstructor">
                                <input type="hidden" name="offeringId" value="${o.id}">
                                <input type="email" name="email" placeholder="instructor@university.edu" required
                                  class="rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-2.5 py-1 text-xs">
                                <button type="submit"
                                  class="px-3 py-1 rounded-sm bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary text-xs font-medium">Assign</button>
                              </form>
                            </details>
                          </c:if>
                        </div>
                      </c:if>
                    </c:forEach>
                    <c:if test="${not hasOfferings}">
                      <p class="text-light-on-surface-variant dark:text-dark-on-surface-variant">No offerings created
                        yet.</p>
                    </c:if>
                  </div>
                </div>
              </article>
            </c:forEach>
          </div>
        </section>

        <!-- Terms Summary -->
        <section
          class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-5 space-y-2">
          <h2 class="font-display text-base font-bold text-light-primary dark:text-dark-primary">Academic Terms</h2>
          <ul class="flex flex-wrap gap-2 text-xs">
            <c:forEach var="t" items="${terms}">
              <li class="px-3 py-1 rounded-full border border-light-outline-variant dark:border-dark-outline-variant">
                <c:out value="${t.name}" />
                <c:if test="${t.isCurrent}"> (current)</c:if>
              </li>
            </c:forEach>
          </ul>
        </section>
      </main>
    </body>

    </html>