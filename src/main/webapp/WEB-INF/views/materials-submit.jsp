<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <%@ include file="/WEB-INF/jspf/head.jspf" %>
  <title>Submit Material — EduVault</title>
</head>
<body class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
  <%@ include file="/WEB-INF/jspf/student-shell-start.jspf" %>

  <div class="max-w-3xl flex flex-col gap-xl">
    <div class="flex flex-col gap-xs">
      <h1 class="font-headline text-headline-md sm:text-headline-lg text-light-primary dark:text-dark-primary">Submit material</h1>
      <p class="font-body text-body-md text-light-on-surface-muted dark:text-dark-on-surface-muted">
        Every submission enters the review queue before appearing to students. Official modules require department dean approval.
      </p>
    </div>

    <form id="submit-form" method="post" action="${base}/materials/submit" enctype="multipart/form-data"
          class="rounded-lg bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border p-xl flex flex-col gap-lg shadow-sm">
      <input type="hidden" name="csrf" value="${sessionScope.csrf}">

      <c:if test="${not empty error}">
        <div role="alert" aria-live="polite"
             class="rounded bg-light-error-container dark:bg-dark-error-container border border-light-error dark:border-dark-error p-md flex items-start gap-sm">
          <span class="material-symbols-outlined text-[20px] text-light-error dark:text-dark-error shrink-0" aria-hidden="true">error</span>
          <span class="font-body text-body-sm text-light-on-error-container dark:text-dark-on-error-container">
            <c:out value="${error}" />
          </span>
        </div>
      </c:if>

      <div class="grid grid-cols-1 md:grid-cols-2 gap-lg">
        <!-- Course Dropdown -->
        <div class="flex flex-col gap-xs">
          <label for="sub-course" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Course</label>
          <select id="sub-course" name="courseId" required
                  class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
            <c:forEach var="co" items="${courses}">
              <option value="${co.id}" <c:if test="${param.courseId == co.id}">selected</c:if>>
                <c:out value="${co.code}" /> &middot; <c:out value="${co.title}" />
              </option>
            </c:forEach>
          </select>
        </div>

        <!-- Material Type -->
        <div class="flex flex-col gap-xs">
          <label for="sub-type" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Material type</label>
          <select id="sub-type" name="type" required
                  class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
            <option value="THIRD_PARTY_NOTES" <c:if test="${empty param.type or param.type == 'THIRD_PARTY_NOTES'}">selected</c:if>>Notes (Unofficial)</option>
            <option value="OFFICIAL_MODULE" <c:if test="${param.type == 'OFFICIAL_MODULE'}">selected</c:if>>Official module (Dean approval only)</option>
            <option value="PAST_MID_EXAM" <c:if test="${param.type == 'PAST_MID_EXAM'}">selected</c:if>>Past mid exam</option>
            <option value="PAST_FINAL_EXAM" <c:if test="${param.type == 'PAST_FINAL_EXAM'}">selected</c:if>>Past final exam</option>
            <option value="VIDEO_LINK" <c:if test="${param.type == 'VIDEO_LINK'}">selected</c:if>>Video link (External URL only)</option>
          </select>
        </div>
      </div>

      <!-- Conditional Exam Year & Semester -->
      <div id="exam-meta-fields" hidden
           class="grid grid-cols-1 md:grid-cols-2 gap-lg p-md rounded bg-light-surface-subtle dark:bg-dark-surface-subtle border border-light-border dark:border-dark-border">
        <div class="flex flex-col gap-xs">
          <label for="sub-exam-year" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Academic year (optional)</label>
          <input id="sub-exam-year" type="text" name="academicYear" value="<c:out value='${param.academicYear}'/>"
                 placeholder="e.g. 2025/2026"
                 class="rounded bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
        </div>
        <div class="flex flex-col gap-xs">
          <label for="sub-exam-semester" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Exam semester</label>
          <select id="sub-exam-semester" name="examSemester"
                  class="rounded bg-light-card dark:bg-dark-card border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
            <option value="">Not applicable</option>
            <option value="1" <c:if test="${param.examSemester == '1'}">selected</c:if>>Semester 1</option>
            <option value="2" <c:if test="${param.examSemester == '2'}">selected</c:if>>Semester 2</option>
          </select>
        </div>
      </div>

      <!-- Title -->
      <div class="flex flex-col gap-xs">
        <label for="sub-title" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Title</label>
        <input id="sub-title" type="text" name="title" value="<c:out value='${param.title}'/>"
               required minlength="2" maxlength="200"
               placeholder="e.g. Software Architecture Lecture Notes Ch. 1-3"
               class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
      </div>

      <!-- Description -->
      <div class="flex flex-col gap-xs">
        <label for="sub-desc" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Description (optional)</label>
        <textarea id="sub-desc" name="description" rows="3"
                  placeholder="Summarize what this material covers and which lectures or topics it aligns with..."
                  class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md text-light-on-surface dark:text-dark-on-surface focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none"><c:out value="${param.description}" /></textarea>
      </div>

      <!-- File, Drive Link, or External URL Section -->
      <div id="file-or-drive-section" class="flex flex-col gap-md">
        <div class="flex flex-wrap items-center justify-between gap-sm">
          <span class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Resource source</span>
          <div class="inline-flex rounded-sm border border-light-border dark:border-dark-border p-xs bg-light-background dark:bg-dark-background gap-xs">
            <button type="button" id="src-file-btn"
                    class="px-md py-xs rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-md">Upload file</button>
            <button type="button" id="src-drive-btn"
                    class="px-md py-xs rounded-sm text-light-on-surface-muted dark:text-dark-on-surface-muted font-label text-label-md">Drive / URL</button>
          </div>
        </div>

        <!-- Drag and Drop Zone -->
        <div id="dropzone-box"
             class="rounded-lg border-2 border-dashed border-light-border dark:border-dark-border bg-light-background dark:bg-dark-background p-xl text-center flex flex-col items-center gap-sm hover:border-light-accent dark:hover:border-dark-accent transition-colors duration-state-change">
          <div class="w-10 h-10 rounded bg-light-surface-subtle dark:bg-dark-surface-subtle text-light-accent dark:text-dark-accent flex items-center justify-center">
            <span class="material-symbols-outlined text-[22px]" aria-hidden="true">cloud_upload</span>
          </div>
          <p class="font-label text-label-lg text-light-on-surface dark:text-dark-on-surface">Drag and drop your file here, or browse</p>
          <p class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
            PDF, DOC/X, PPT/X, XLS/X, TXT, MD, ZIP, PNG, JPG &middot; Maximum 25 MB
          </p>
          <input id="file-input" type="file" name="file" class="sr-only">
          <label for="file-input"
                 class="mt-xs px-lg py-xs rounded border border-light-border dark:border-dark-border bg-light-card dark:bg-dark-card font-label text-label-md cursor-pointer hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle">
            Choose file
          </label>
          <p id="selected-file-name" class="font-code text-code-sm text-light-accent dark:text-dark-accent" hidden></p>
        </div>

        <!-- Drive Link + External Link Inputs -->
        <div id="drive-link-box" hidden class="grid grid-cols-1 md:grid-cols-2 gap-md">
          <div class="flex flex-col gap-xs">
            <label for="sub-drive-url" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Google Drive URL (optional)</label>
            <input id="sub-drive-url" type="url" name="driveUrl" value="<c:out value='${param.driveUrl}'/>"
                   placeholder="https://drive.google.com/file/d/..."
                   class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
          </div>
          <div class="flex flex-col gap-xs">
            <label for="sub-ext-url-alt" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">External URL (optional)</label>
            <input id="sub-ext-url-alt" type="url" placeholder="https://..."
                   class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
          </div>
        </div>
      </div>

      <!-- Video Link Only Section -->
      <div id="video-link-section" hidden class="flex flex-col gap-xs">
        <label for="sub-video-url" class="font-label text-label-md text-light-on-surface dark:text-dark-on-surface">Video link (required)</label>
        <input id="sub-video-url" type="url" name="externalUrl" value="<c:out value='${param.externalUrl}'/>"
               placeholder="https://youtube.com/watch?v=... or lecture stream URL"
               class="rounded bg-light-background dark:bg-dark-background border border-light-border dark:border-dark-border px-md py-sm font-body text-body-md focus:border-light-accent dark:focus:border-dark-accent focus:ring-1 focus:ring-light-accent dark:focus:ring-dark-accent focus:outline-none">
        <p class="font-body text-body-sm text-light-on-surface-muted dark:text-dark-on-surface-muted">
          Videos are accepted as external links only (no uploaded file or Drive URL).
        </p>
      </div>

      <!-- Submit Actions -->
      <footer class="flex flex-wrap items-center justify-end gap-sm pt-md border-t border-light-border dark:border-dark-border">
        <a href="${base}/student"
           class="px-lg py-sm rounded border border-light-border dark:border-dark-border font-label text-label-lg text-light-on-surface dark:text-dark-on-surface hover:bg-light-surface-subtle dark:hover:bg-dark-surface-subtle">Cancel</a>
        <button type="submit"
                class="inline-flex items-center gap-sm px-lg py-sm rounded bg-light-accent dark:bg-dark-accent text-light-on-accent dark:text-dark-on-accent font-label text-label-lg hover:opacity-90 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-accent dark:focus-visible:ring-dark-accent">
          <span class="material-symbols-outlined text-[18px]" aria-hidden="true">send</span>
          <span>Send for review</span>
        </button>
      </footer>
    </form>
  </div>

  <%@ include file="/WEB-INF/jspf/student-shell-end.jspf" %>

  <script>
    (function () {
      var typeSel = document.getElementById('sub-type');
      var examMeta = document.getElementById('exam-meta-fields');
      var fileOrDrive = document.getElementById('file-or-drive-section');
      var videoSection = document.getElementById('video-link-section');
      var srcFileBtn = document.getElementById('src-file-btn');
      var srcDriveBtn = document.getElementById('src-drive-btn');
      var dropzone = document.getElementById('dropzone-box');
      var driveBox = document.getElementById('drive-link-box');
      var fileInput = document.getElementById('file-input');
      var fileNameLabel = document.getElementById('selected-file-name');
      var driveInput = document.getElementById('sub-drive-url');
      var videoUrlInput = document.getElementById('sub-video-url');
      var extUrlAlt = document.getElementById('sub-ext-url-alt');

      var activeBtnCls = 'px-md py-xs rounded-sm bg-light-accent-container dark:bg-dark-accent-container text-light-on-accent-container dark:text-dark-on-accent-container font-label text-label-md';
      var inactiveBtnCls = 'px-md py-xs rounded-sm text-light-on-surface-muted dark:text-dark-on-surface-muted font-label text-label-md';

      function syncSourceMode(mode) {
        if (mode === 'drive') {
          if (srcDriveBtn) srcDriveBtn.className = activeBtnCls;
          if (srcFileBtn) srcFileBtn.className = inactiveBtnCls;
          if (dropzone) dropzone.setAttribute('hidden', '');
          if (driveBox) driveBox.removeAttribute('hidden');
          if (fileInput) { fileInput.value = ''; }
          if (fileNameLabel) fileNameLabel.setAttribute('hidden', '');
        } else {
          if (srcFileBtn) srcFileBtn.className = activeBtnCls;
          if (srcDriveBtn) srcDriveBtn.className = inactiveBtnCls;
          if (driveBox) driveBox.setAttribute('hidden', '');
          if (dropzone) dropzone.removeAttribute('hidden');
        }
      }

      function syncType() {
        var val = typeSel ? typeSel.value : '';
        var isExam = val === 'PAST_MID_EXAM' || val === 'PAST_FINAL_EXAM';
        var isVideo = val === 'VIDEO_LINK';
        if (examMeta) {
          if (isExam) examMeta.removeAttribute('hidden');
          else examMeta.setAttribute('hidden', '');
        }
        if (isVideo) {
          if (fileOrDrive) fileOrDrive.setAttribute('hidden', '');
          if (videoSection) videoSection.removeAttribute('hidden');
          if (fileInput) fileInput.value = '';
          if (driveInput) driveInput.value = '';
          if (videoUrlInput) videoUrlInput.required = true;
        } else {
          if (videoSection) videoSection.setAttribute('hidden', '');
          if (fileOrDrive) fileOrDrive.removeAttribute('hidden');
          if (videoUrlInput) videoUrlInput.required = false;
        }
      }

      if (extUrlAlt && videoUrlInput) {
        extUrlAlt.value = videoUrlInput.value;
        extUrlAlt.addEventListener('input', function () {
          videoUrlInput.value = extUrlAlt.value;
        });
      }

      if (srcFileBtn) srcFileBtn.addEventListener('click', function () { syncSourceMode('file'); });
      if (srcDriveBtn) srcDriveBtn.addEventListener('click', function () { syncSourceMode('drive'); });
      if (typeSel) typeSel.addEventListener('change', syncType);

      if (fileInput && fileNameLabel) {
        fileInput.addEventListener('change', function () {
          if (fileInput.files && fileInput.files.length > 0) {
            fileNameLabel.textContent = 'Selected: ' + fileInput.files[0].name;
            fileNameLabel.removeAttribute('hidden');
          } else {
            fileNameLabel.setAttribute('hidden', '');
          }
        });
      }

      if (dropzone && fileInput) {
        ['dragenter', 'dragover'].forEach(function (ev) {
          dropzone.addEventListener(ev, function (e) {
            e.preventDefault();
            dropzone.classList.add('border-light-accent', 'dark:border-dark-accent');
          });
        });
        ['dragleave', 'drop'].forEach(function (ev) {
          dropzone.addEventListener(ev, function (e) {
            e.preventDefault();
            dropzone.classList.remove('border-light-accent', 'dark:border-dark-accent');
          });
        });
        dropzone.addEventListener('drop', function (e) {
          if (e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files.length > 0) {
            fileInput.files = e.dataTransfer.files;
            fileInput.dispatchEvent(new Event('change'));
          }
        });
      }

      if (driveInput && driveInput.value.trim()) {
        syncSourceMode('drive');
      }
      syncType();
    })();
  </script>
</body>
</html>
