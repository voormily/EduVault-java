<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
      <%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
          <%@ include file="/WEB-INF/jspf/head.jspf" %>
            <title>Dashboard EduVault Student</title>
        </head>

        <body
          class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
          <%@ include file="/WEB-INF/jspf/student-shell-start.jspf" %>

            <!-- Greeting & Primary CTA -->
            <section class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-lg">
              <div class="flex flex-col gap-xs">
                <h1
                  class="font-headline text-headline-md sm:text-headline-lg text-light-primary dark:text-dark-primary text-balance">
                  Welcome back,
                  <c:out value="${not empty studentInfo.fullName ? studentInfo.fullName : sessionScope.userName}" />
                </h1>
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
                  <c:if test="${not empty termLabel}"> &middot;
                    <c:out value="${termLabel}" />
                  </c:if>
                </p>
              </div>
              <div class="flex items-center gap-sm">
                <a href="${base}/materials/submit"
                  class="inline-flex items-center justify-center gap-sm px-lg py-md rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg transition-colors duration-state-change ease-state-change hover:opacity-90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent focus-visible:ring-offset-2 focus-visible:ring-offset-light-background dark:focus-visible:ring-offset-dark-background">
                  <span class="material-symbols-outlined text-[18px]" aria-hidden="true">upload_file</span>
                  <span>Submit material</span>
                </a>
              </div>
            </section>

            <!-- Current Term Courses -->
            <section class="flex flex-col gap-lg">
              <div class="flex items-center justify-between gap-md">
                <h2
                  class="font-headline text-headline-sm sm:text-headline-md text-light-on-surface dark:text-dark-on-surface">
                  This semester&rsquo;s courses</h2>
                <a href="${base}/student/courses"
                  class="inline-flex items-center gap-xs font-label text-label-lg text-light-accent dark:text-dark-accent hover:underline focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent rounded-sm px-xs shrink-0">
                  <span>View all courses</span>
                  <span class="material-symbols-outlined text-[18px]" aria-hidden="true">arrow_forward</span>
                </a>
              </div>

              <c:choose>
                <c:when test="${empty termCourses}">
                  <div
                    class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-2xl text-center flex flex-col items-center gap-md">
                    <div
                      class="w-12 h-12 rounded-lg bg-light-surface-subtle dark:bg-dark-surface-subtle text-light-on-surface-muted dark:text-dark-on-surface-muted flex items-center justify-center">
                      <span class="material-symbols-outlined text-[24px]" aria-hidden="true">menu_book</span>
                    </div>
                    <h3 class="font-headline text-headline-sm text-light-on-surface dark:text-dark-on-surface">No
                      courses placed for this semester</h3>
                    <p
                      class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted max-w-md">
                      Your program curriculum does not have courses assigned to the current term yet. You can still
                      browse or search the library.
                    </p>
                    <a href="${base}/student/search"
                      class="inline-flex items-center gap-sm px-lg py-sm rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90">
                      Search library
                    </a>
                  </div>
                </c:when>
                <c:otherwise>
                  <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-lg items-stretch">
                    <c:forEach var="co" items="${termCourses}">
                      <a href="${base}/student/course?id=${co.courseId}"
                        class="h-full rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col justify-between gap-md shadow-sm transition-colors duration-state-change ease-state-change hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
                        <div class="flex items-center justify-between gap-sm">
                          <span class="font-code text-code-md text-light-accent dark:text-dark-accent">
                            <c:out value="${co.courseCode}" />
                          </span>
                          <span
                            class="material-symbols-outlined text-[18px] text-light-on-surface-muted dark:text-dark-on-surface-muted"
                            aria-hidden="true">arrow_forward</span>
                        </div>
                        <div class="flex flex-col gap-xs">
                          <h3 class="font-title text-title-md text-light-on-surface dark:text-dark-on-surface">
                            <c:out value="${co.courseTitle}" />
                          </h3>
                          <p
                            class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted tabular-nums">
                            ${co.materialCount} ${co.materialCount == 1 ? 'material' : 'materials'}
                          </p>
                        </div>
                      </a>
                    </c:forEach>
                  </div>
                </c:otherwise>
              </c:choose>
            </section>

            <!-- Two-Column Lower Grid: Newest Approved Materials & My Recent Submissions -->
            <div class="grid grid-cols-1 lg:grid-cols-12 gap-xl items-start">
              <!-- Newest Approved Materials -->
              <section class="lg:col-span-7 flex flex-col gap-lg">
                <div class="flex items-center justify-between gap-md">
                  <h2
                    class="font-headline text-headline-sm sm:text-headline-md text-light-on-surface dark:text-dark-on-surface">
                    Newest approved materials</h2>
                  <a href="${base}/student/search"
                    class="font-label text-label-lg text-light-accent dark:text-dark-accent hover:underline">Browse
                    all</a>
                </div>

                <c:choose>
                  <c:when test="${empty newestMaterials}">
                    <div
                      class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl text-center">
                      <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                        No approved materials have been published yet. Be the first to submit notes or past papers!
                      </p>
                    </div>
                  </c:when>
                  <c:otherwise>
                    <div class="flex flex-col gap-md">
                      <c:forEach var="m" items="${newestMaterials}">
                        <article
                          class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col sm:flex-row sm:items-center justify-between gap-md shadow-sm">
                          <div class="flex flex-col gap-xs min-w-0">
                            <div class="flex flex-wrap items-center gap-sm">
                              <span class="font-code text-code-sm text-light-accent dark:text-dark-accent">
                                <c:out value="${m.courseCode}" />
                              </span>
                              <c:if test="${m.isOfficial}">
                                <span
                                  class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-md">
                                  <span class="material-symbols-outlined text-[14px]" aria-hidden="true">verified</span>
                                  <span>Official</span>
                                </span>
                              </c:if>
                              <c:if test="${m.unofficial and not m.pastMaterial}">
                                <span
                                  class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted font-label text-label-md">
                                  Unofficial
                                </span>
                              </c:if>
                              <c:if test="${m.pastMaterial}">
                                <span
                                  class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted font-label text-label-md">
                                  Past paper &middot; Unofficial
                                </span>
                              </c:if>
                            </div>
                            <h3
                              class="font-title text-title-md text-light-on-surface dark:text-dark-on-surface break-words">
                              <c:out value="${m.title}" />
                            </h3>
                            <p
                              class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
                              <c:out value="${fn:replace(fn:toLowerCase(m.type), '_', ' ')}" />
                              <c:if test="${not empty m.createdAt}">
                                &middot; Added
                                <fmt:formatDate value="${not empty m.reviewedAt ? m.reviewedAt : m.createdAt}"
                                  pattern="MMM d, yyyy" />
                              </c:if>
                            </p>
                          </div>
                          <a href="${base}/student/course?id=${m.courseId}"
                            class="inline-flex items-center justify-center gap-xs px-lg py-sm rounded border border-light-border dark:border-dark-border bg-light-card dark:bg-dark-card text-light-on-surface dark:text-dark-on-surface font-label text-label-lg hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle shrink-0">
                            <span class="material-symbols-outlined text-[18px]" aria-hidden="true">open_in_new</span>
                            <span>Open</span>
                          </a>
                        </article>
                      </c:forEach>
                    </div>
                  </c:otherwise>
                </c:choose>
              </section>

              <!-- Status of My Recent Submissions -->
              <section class="lg:col-span-5 flex flex-col gap-lg">
                <div class="flex items-center justify-between gap-md">
                  <h2
                    class="font-headline text-headline-sm sm:text-headline-md text-light-on-surface dark:text-dark-on-surface">
                    Recent submissions</h2>
                  <a href="${base}/materials/mine"
                    class="font-label text-label-lg text-light-accent dark:text-dark-accent hover:underline">All</a>
                </div>

                <c:choose>
                  <c:when test="${empty recentSubmissions}">
                    <div
                      class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl text-center flex flex-col items-center gap-sm">
                      <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
                        You haven&rsquo;t submitted any materials yet.
                      </p>
                      <a href="${base}/materials/submit"
                        class="font-label text-label-lg text-light-accent dark:text-dark-accent hover:underline">
                        Submit your first material
                      </a>
                    </div>
                  </c:when>
                  <c:otherwise>
                    <div
                      class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border divide-y divide-light-border dark:divide-dark-border shadow-sm">
                      <c:forEach var="s" items="${recentSubmissions}">
                        <div class="p-lg flex items-start justify-between gap-md">
                          <div class="flex flex-col gap-xs min-w-0">
                            <span
                              class="font-code text-code-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
                              <c:out value="${s.courseCode}" /> &middot;
                              <c:out value="${fn:replace(fn:toLowerCase(s.type), '_', ' ')}" />
                            </span>
                            <p
                              class="font-label text-label-lg text-light-on-surface dark:text-dark-on-surface break-words">
                              <c:out value="${s.title}" />
                            </p>
                            <span
                              class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
                              Submitted
                              <fmt:formatDate value="${s.submittedAt}" pattern="MMM d, yyyy" />
                            </span>
                          </div>
                          <c:choose>
                            <c:when test="${s.status == 'APPROVED'}">
                              <span
                                class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-md shrink-0">Approved</span>
                            </c:when>
                            <c:when test="${s.status == 'PENDING'}">
                              <span
                                class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-warning-container dark:bg-dark-warning-container text-light-on-warning-container dark:text-dark-on-warning-container font-label text-label-md shrink-0">Pending
                                review</span>
                            </c:when>
                            <c:when test="${s.status == 'REJECTED'}">
                              <span
                                class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container font-label text-label-md shrink-0">Rejected</span>
                            </c:when>
                            <c:otherwise>
                              <span
                                class="inline-flex items-center gap-xs px-sm py-xs rounded-sm bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border text-light-on-surface-muted dark:text-dark-on-surface-muted font-label text-label-md shrink-0">Deprecated</span>
                            </c:otherwise>
                          </c:choose>
                        </div>
                      </c:forEach>
                    </div>
                  </c:otherwise>
                </c:choose>
              </section>
            </div>

            <%@ include file="/WEB-INF/jspf/student-shell-end.jspf" %>
        </body>

        </html>