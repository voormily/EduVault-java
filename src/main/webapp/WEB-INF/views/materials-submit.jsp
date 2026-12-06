<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <title>Submit Material EduVault</title>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
    </head>

    <body
      class="min-h-screen bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-sans antialiased transition-colors duration-200">
      <header
        class="border-b border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container-low">
        <div class="max-w-4xl mx-auto px-4 sm:px-6 py-4 flex items-center justify-between gap-4">
          <div class="flex items-center gap-3">
            <a href="${pageContext.request.contextPath}/home"
              class="inline-flex items-center gap-2 text-sm font-medium text-light-secondary dark:text-dark-secondary hover:underline">
              <span class="material-symbols-outlined text-lg" aria-hidden="true">arrow_back</span>
              <span>Home</span>
            </a>
            <span class="text-light-outline-variant dark:text-dark-outline-variant">/</span>
            <h1 class="font-display text-xl sm:text-2xl font-bold text-light-primary dark:text-dark-primary">Submit
              Material</h1>
          </div>
          <div class="flex items-center gap-3">
            <a href="${pageContext.request.contextPath}/materials/mine"
              class="text-sm font-medium text-light-secondary dark:text-dark-secondary hover:underline">My
              submissions</a>
            <%@ include file="/WEB-INF/jspf/theme-switch.jspf" %>
          </div>
        </div>
      </header>

      <main class="max-w-4xl mx-auto px-4 sm:px-6 py-8 space-y-6">
        <c:if test="${not empty error}">
          <div role="alert"
            class="rounded-md border border-light-error dark:border-dark-error bg-light-error-container dark:bg-dark-error-container text-light-on-error-container dark:text-dark-on-error-container px-4 py-3 text-sm font-medium">
            <c:out value="${error}" />
          </div>
        </c:if>

        <section
          class="rounded-lg border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface-container-lowest dark:bg-dark-surface-container p-6 space-y-5">
          <p class="text-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
            Every submission enters the <strong>PENDING</strong> review queue before appearing to students. Official
            modules can only be approved by the owning department dean.
          </p>

          <form method="post" action="${pageContext.request.contextPath}/materials/submit" enctype="multipart/form-data"
            class="space-y-4">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <label class="block text-sm">
                <span class="block font-medium mb-1">Course</span>
                <select name="courseId" required
                  class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                  <c:forEach var="co" items="${courses}">
                    <option value="${co.id}" <c:if test="${param.courseId == co.id}">selected</c:if>>
                      <c:out value="${co.code}" /> —
                      <c:out value="${co.title}" />
                    </option>
                  </c:forEach>
                </select>
              </label>

              <label class="block text-sm">
                <span class="block font-medium mb-1">Material type</span>
                <select name="type" id="materialTypeSelect" required
                  class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                  <option value="THIRD_PARTY_NOTES" <c:if test="${param.type == 'THIRD_PARTY_NOTES'}">selected</c:if>
                    >Third-Party Notes (Unofficial)</option>
                  <option value="OFFICIAL_MODULE" <c:if test="${param.type == 'OFFICIAL_MODULE'}">selected</c:if>
                    >Official Module (Dean Approval Only)</option>
                  <option value="PAST_MID_EXAM" <c:if test="${param.type == 'PAST_MID_EXAM'}">selected</c:if>>Past Mid
                    Exam</option>
                  <option value="PAST_FINAL_EXAM" <c:if test="${param.type == 'PAST_FINAL_EXAM'}">selected</c:if>>Past
                    Final Exam</option>
                  <option value="VIDEO_LINK" <c:if test="${param.type == 'VIDEO_LINK'}">selected</c:if>>Video Link
                    (External URL only)</option>
                </select>
              </label>
            </div>

            <label class="block text-sm">
              <span class="block font-medium mb-1">Title</span>
              <input type="text" name="title" value="${param.title}" required minlength="2" maxlength="200"
                placeholder="e.g. Software Architecture Lecture Notes Ch. 1-3"
                class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
            </label>

            <label class="block text-sm">
              <span class="block font-medium mb-1">Description (optional)</span>
              <textarea name="description" rows="2"
                class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm"><c:out value="${param.description}"/></textarea>
            </label>

            <div class="rounded-md bg-light-surface-container-low dark:bg-dark-surface-container-low p-4 space-y-3">
              <div class="text-xs font-semibold uppercase tracking-wider text-light-secondary dark:text-dark-secondary">
                Source (provide file, Drive URL, or External URL; VIDEO_LINK accepts External URL only)</div>

              <label class="block text-sm">
                <span class="block font-medium mb-1">Upload file (max 25 MB; pdf, doc/x, ppt/x, xls/x, txt, md, zip,
                  png, jpg/jpeg)</span>
                <input type="file" name="file" class="w-full text-sm">
              </label>

              <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <label class="block text-sm">
                  <span class="block font-medium mb-1">Google Drive URL (optional)</span>
                  <input type="url" name="driveUrl" value="${param.driveUrl}" placeholder="https://drive.google.com/..."
                    class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                </label>

                <label class="block text-sm">
                  <span class="block font-medium mb-1">External URL (required for VIDEO_LINK)</span>
                  <input type="url" name="externalUrl" value="${param.externalUrl}" placeholder="https://..."
                    class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                </label>
              </div>
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <label class="block text-sm">
                <span class="block font-medium mb-1">Academic year (for past exams, e.g. 2025/2026)</span>
                <input type="text" name="academicYear" value="${param.academicYear}" placeholder="2025/2026"
                  class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
              </label>
              <label class="block text-sm">
                <span class="block font-medium mb-1">Exam semester (for past exams)</span>
                <select name="examSemester"
                  class="w-full rounded-sm border border-light-outline-variant dark:border-dark-outline-variant bg-light-surface dark:bg-dark-surface-container-lowest px-3 py-2 text-sm">
                  <option value="">Not applicable</option>
                  <option value="1" <c:if test="${param.examSemester == '1'}">selected</c:if>>Semester 1</option>
                  <option value="2" <c:if test="${param.examSemester == '2'}">selected</c:if>>Semester 2</option>
                </select>
              </label>
            </div>

            <div class="pt-2">
              <button type="submit"
                class="px-5 py-2.5 rounded-sm bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary text-sm font-semibold hover:opacity-90">
                Submit for Review
              </button>
            </div>
          </form>
        </section>
      </main>
    </body>

    </html>