<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <%@ include file="/WEB-INF/jspf/head.jspf" %>
                <title>Check your email · EduVault</title>
        </head>

        <body
            class="bg-light-surface-container-low dark:bg-dark-surface text-light-on-surface dark:text-dark-on-surface font-body antialiased">
            <div class="min-h-screen flex flex-col justify-between px-page-margin py-gutter-xl">
                <%@ include file="/WEB-INF/jspf/auth-header.jspf" %>

                    <main class="flex-1 flex items-center justify-center py-gutter-xl">
                        <section
                            class="w-full max-w-md rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/70 dark:border-dark-outline-variant/70 p-gutter-xl space-y-gutter-lg text-center">
                            <h1 class="font-headline text-headline-md text-light-primary dark:text-dark-primary">Check
                                your email</h1>

                            <c:choose>
                                <c:when test="${param.failed == '1'}">
                                    <p role="alert" class="text-light-error dark:text-dark-error">The email could not be
                                        sent. Please try again shortly.</p>
                                </c:when>
                                <c:otherwise>
                                    <p>We sent a verification link to <strong>
                                            <c:out value="${sessionScope.pendingEmail}" />
                                        </strong>.
                                        It expires in 10 minutes. Check your spam folder too.</p>
                                </c:otherwise>
                            </c:choose>

                            <form method="post" action="${pageContext.request.contextPath}/verify/resend">
                                <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                                <button id="resend" type="submit" data-wait="${waitSeconds}"
                                    class="w-full px-6 py-3 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg disabled:opacity-50 disabled:cursor-not-allowed">
                                    Resend email
                                </button>
                            </form>

                            <a href="${pageContext.request.contextPath}/login"
                                class="inline-block font-label text-label-md text-light-secondary dark:text-dark-secondary">I've
                                verified, log in</a>
                        </section>
                    </main>

                    <%@ include file="/WEB-INF/jspf/app-footer.jspf" %>
            </div>

            <script>
                (function () {
                    var button = document.getElementById('resend');
                    var end = Date.now() + Number(button.dataset.wait) * 1000;
                    function tick() {
                        var left = Math.ceil((end - Date.now()) / 1000);
                        button.disabled = left > 0;
                        button.textContent = left > 0
                            ? 'Resend email in ' + Math.floor(left / 60) + ':' + String(left % 60).padStart(2, '0')
                            : 'Resend email';
                        if (left > 0) setTimeout(tick, 500);
                    }
                    tick();
                })();
            </script>
        </body>

        </html>