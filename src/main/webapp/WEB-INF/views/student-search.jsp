<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en">

    <head>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
        <title>Search Library EduVault Student</title>
    </head>

    <body
      class="bg-light-background dark:bg-dark-background text-light-on-surface dark:text-dark-on-surface font-body antialiased">
      <%@ include file="/WEB-INF/jspf/student-shell-start.jspf" %>
        <c:set var="searchAction" value="${base}/student/search" />
        <c:set var="reportReturnTo" value="search" />
        <%@ include file="/WEB-INF/jspf/search-library-content.jspf" %>
          <%@ include file="/WEB-INF/jspf/student-shell-end.jspf" %>
    </body>

    </html>