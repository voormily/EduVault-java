<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" trimDirectiveWhitespaces="true" %>
  <%@ taglib prefix="c" uri="jakarta.tags.core" %>
    <!DOCTYPE html>
    <html lang="en" class="scroll-smooth">

    <head>
      <%@ include file="/WEB-INF/jspf/head.jspf" %>
        <title>EduVault Your Academic World, All in One Place</title>
        <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Red+Hat+Mono:wght@500&amp;display=swap">
    </head>

    <body
      class="bg-light-surface-container-lowest dark:bg-dark-surface text-light-on-surface dark:text-dark-on-surface font-body antialiased selection:bg-light-secondary-container selection:text-light-on-secondary-container transition-colors duration-state-change">
      <a href="#main-content"
        class="sr-only focus:not-sr-only focus:fixed focus:top-4 focus:left-4 focus:z-[60] focus:px-4 focus:py-2 focus:rounded-md focus:bg-light-primary focus:text-light-on-primary focus:outline-none focus:ring-2 focus:ring-light-secondary">
        Skip to main content
      </a>

      <div class="min-h-screen flex flex-col">

        <!-- Navigation Bar -->
        <header
          class="sticky top-0 z-50 bg-light-surface-container-lowest dark:bg-dark-surface-container-low border-b border-light-outline-variant/60 dark:border-dark-outline-variant/60">
          <div
            class="max-w-7xl mx-auto px-page-margin md:px-gutter-xl h-20 flex items-center justify-between gap-gutter-lg">
            <!-- Brand Lockup -->
            <a href="#home"
              class="inline-flex items-center focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary rounded-md py-1">
              <img src="${pageContext.request.contextPath}/assets/img/brand-lockup.svg" alt="EduVault" width="130"
                height="40" class="h-10 w-auto dark:hidden">
              <img src="${pageContext.request.contextPath}/assets/img/brand-lockup-dark.svg" alt="EduVault" width="130"
                height="40" class="h-10 w-auto hidden dark:block">
            </a>

            <!-- Desktop Navigation Links -->
            <nav aria-label="Primary" class="hidden lg:flex items-center gap-gutter-xl">
              <a href="#home" aria-current="page"
                class="font-label text-label-md text-light-primary dark:text-dark-primary hover:text-light-secondary dark:hover:text-dark-secondary transition-colors duration-state-change">Home</a>
              <a href="#about"
                class="font-label text-label-md text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors duration-state-change">About</a>
              <a href="#features"
                class="font-label text-label-md text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors duration-state-change">Features</a>
              <a href="#how-it-works"
                class="font-label text-label-md text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors duration-state-change">Guides</a>
              <a href="#for-institutions"
                class="font-label text-label-md text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors duration-state-change">For
                Institutions</a>
            </nav>

            <!-- Theme Selector + Actions + Mobile Toggle -->
            <div class="flex items-center gap-gutter-sm">
              <%@ include file="/WEB-INF/jspf/theme-switch.jspf" %>
                <c:choose>
                  <c:when test="${not empty sessionScope.userId}">
                    <a href="${pageContext.request.contextPath}/home"
                      class="inline-flex items-center justify-center px-5 py-2.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change ease-state-change hover:bg-light-primary dark:hover:bg-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary focus-visible:ring-offset-2">
                      Dashboard
                    </a>
                  </c:when>
                  <c:otherwise>
                    <a href="${pageContext.request.contextPath}/login"
                      class="hidden sm:inline-flex items-center justify-center px-4 py-2.5 rounded-md text-light-primary dark:text-dark-primary font-label text-label-lg transition-colors duration-state-change ease-state-change hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-primary">
                      Log In
                    </a>
                    <a href="${pageContext.request.contextPath}/register"
                      class="inline-flex items-center justify-center px-5 py-2.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change ease-state-change hover:bg-light-primary dark:hover:bg-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary focus-visible:ring-offset-2">
                      Get Started
                    </a>
                  </c:otherwise>
                </c:choose>
                <button id="mobile-menu-btn" type="button" aria-label="Open navigation menu" aria-expanded="false"
                  aria-controls="mobile-menu"
                  class="lg:hidden inline-flex items-center justify-center w-10 h-10 rounded-md text-light-primary dark:text-dark-primary bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant dark:border-dark-outline-variant transition-colors duration-state-change hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-primary">
                  <span class="material-symbols-outlined text-title-md" aria-hidden="true">menu</span>
                </button>
            </div>
          </div>

          <!-- Mobile Navigation Drawer -->
          <div id="mobile-menu"
            class="hidden lg:hidden border-t border-light-outline-variant/60 dark:border-dark-outline-variant/60 bg-light-surface-container-lowest dark:bg-dark-surface-container-low px-page-margin py-gutter-lg">
            <nav aria-label="Mobile" class="flex flex-col gap-gutter-md">
              <a href="#home" class="font-label text-label-lg text-light-primary dark:text-dark-primary py-1">Home</a>
              <a href="#about"
                class="font-label text-label-lg text-light-on-surface-variant dark:text-dark-on-surface-variant py-1">About</a>
              <a href="#features"
                class="font-label text-label-lg text-light-on-surface-variant dark:text-dark-on-surface-variant py-1">Features</a>
              <a href="#how-it-works"
                class="font-label text-label-lg text-light-on-surface-variant dark:text-dark-on-surface-variant py-1">Guides</a>
              <a href="#for-institutions"
                class="font-label text-label-lg text-light-on-surface-variant dark:text-dark-on-surface-variant py-1">For
                Institutions</a>
              <c:choose>
                <c:when test="${not empty sessionScope.userId}">
                  <a href="${pageContext.request.contextPath}/home"
                    class="font-label text-label-lg text-light-secondary dark:text-dark-secondary py-1 sm:hidden">Dashboard</a>
                </c:when>
                <c:otherwise>
                  <a href="${pageContext.request.contextPath}/login"
                    class="font-label text-label-lg text-light-secondary dark:text-dark-secondary py-1 sm:hidden">Log
                    In</a>
                </c:otherwise>
              </c:choose>
            </nav>
          </div>
        </header>

        <main id="main-content" tabindex="-1" class="flex-1 focus:outline-none">

          <!-- Hero Section -->
          <section id="home"
            class="bg-light-surface-container-low/60 dark:bg-dark-surface-container-low border-b border-light-outline-variant/40 dark:border-dark-outline-variant/40">
            <div class="max-w-7xl mx-auto px-page-margin md:px-gutter-xl py-16 lg:py-24">
              <div class="grid grid-cols-1 lg:grid-cols-12 gap-gutter-xl lg:gap-12 items-center">
                <!-- Hero Copy -->
                <div class="lg:col-span-6 flex flex-col items-start gap-gutter-lg">
                  <span
                    class="inline-flex items-center gap-gutter-xs px-3 py-1 rounded-full bg-light-surface-container dark:bg-dark-surface-container text-light-primary dark:text-dark-primary border border-light-outline-variant/60 dark:border-dark-outline-variant/60 font-label text-label-sm">
                    Academic Resource Ecosystem
                  </span>

                  <h1
                    class="font-display text-display-lg-mobile md:text-display-lg text-light-primary dark:text-dark-primary text-balance">
                    Your Academic World, All in One Place.
                  </h1>

                  <p
                    class="font-body text-body-lg text-light-on-surface-variant dark:text-dark-on-surface-variant max-w-prose text-pretty">
                    Discover a smarter way to access, organize, and share academic resources. EduVault brings students,
                    instructors, and institutions together in one organized academic ecosystem.
                  </p>

                  <div class="flex flex-wrap items-center gap-gutter-md pt-gutter-xs">
                    <c:choose>
                      <c:when test="${not empty sessionScope.userId}">
                        <a href="${pageContext.request.contextPath}/home"
                          class="inline-flex items-center justify-center gap-gutter-sm px-6 py-3.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change ease-state-change hover:bg-light-primary dark:hover:bg-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary focus-visible:ring-offset-2">
                          <span>Go to Dashboard</span>
                          <span class="material-symbols-outlined text-title-md" aria-hidden="true">arrow_forward</span>
                        </a>
                      </c:when>
                      <c:otherwise>
                        <a href="${pageContext.request.contextPath}/register"
                          class="inline-flex items-center justify-center gap-gutter-sm px-6 py-3.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change ease-state-change hover:bg-light-primary dark:hover:bg-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary focus-visible:ring-offset-2">
                          <span>Get Started</span>
                          <span class="material-symbols-outlined text-title-md" aria-hidden="true">arrow_forward</span>
                        </a>
                      </c:otherwise>
                    </c:choose>
                    <a href="#about"
                      class="inline-flex items-center justify-center gap-gutter-sm px-6 py-3.5 rounded-md bg-light-surface-container-lowest dark:bg-dark-surface-container text-light-primary dark:text-dark-primary border border-light-outline-variant dark:border-dark-outline-variant font-label text-label-lg transition-colors duration-state-change ease-state-change hover:bg-light-surface-container-low dark:hover:bg-dark-surface-container-high hover:border-light-primary dark:hover:border-dark-primary focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-primary focus-visible:ring-offset-2">
                      Explore EduVault
                    </a>
                  </div>

                  <div
                    class="flex items-center gap-gutter-sm pt-gutter-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                    <span class="material-symbols-outlined text-title-md text-light-secondary dark:text-dark-secondary"
                      aria-hidden="true">verified_user</span>
                    <p class="font-label text-label-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                      Built to bring academic communities closer.
                    </p>
                  </div>
                </div>

                <!-- Hero Visual Illustration -->
                <div class="lg:col-span-6">
                  <div
                    class="rounded-xl bg-light-surface-container-lowest dark:bg-dark-surface-container p-gutter-md border border-light-outline-variant/60 dark:border-dark-outline-variant/60 shadow-sm">
                    <img src="${pageContext.request.contextPath}/assets/img/hero-illustration-light.png"
                      alt="Editorial illustration of EduVault's structured academic resource interface connecting course materials, digital documents, and academic users"
                      width="1200" height="896" fetchpriority="high" class="block w-full h-auto rounded-lg object-cover dark:hidden">
                    <img src="${pageContext.request.contextPath}/assets/img/hero-illustration-dark.png"
                      alt="Editorial illustration of EduVault's structured academic resource interface connecting course materials, digital documents, and academic users"
                      width="1200" height="896" fetchpriority="high" class="hidden dark:block w-full h-auto rounded-lg object-cover">
                  </div>
                </div>
              </div>
            </div>
          </section>

          <!-- The Problem We Solve -->
          <section id="problem" class="bg-light-surface-container-lowest dark:bg-dark-surface py-16 lg:py-section">
            <div class="max-w-7xl mx-auto px-page-margin md:px-gutter-xl">
              <div class="grid grid-cols-1 lg:grid-cols-12 gap-gutter-xl lg:gap-12 items-start">
                <!-- Left Framing Column -->
                <div class="lg:col-span-5 flex flex-col gap-gutter-lg">
                  <h2
                    class="font-headline text-headline-lg-mobile md:text-headline-lg text-light-primary dark:text-dark-primary text-balance">
                    Academic resources deserve a better home.
                  </h2>
                  <p
                    class="font-body text-body-lg text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Higher education relies on seamless access to knowledge, yet essential course materials are often
                    buried across disconnected tools and folders.
                  </p>
                  <blockquote
                    class="p-gutter-lg rounded-lg bg-light-surface-container-low dark:bg-dark-surface-container-low border border-light-outline-variant/50 dark:border-dark-outline-variant/50">
                    <p class="font-headline text-title-md text-light-primary dark:text-dark-primary text-pretty">
                      "Your academic world, organized in one secure place."
                    </p>
                    <footer
                      class="mt-gutter-sm font-label text-label-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                      EduVault Guiding Philosophy
                    </footer>
                  </blockquote>
                </div>

                <!-- Right 5 Challenge Cards -->
                <div class="lg:col-span-7 grid grid-cols-1 sm:grid-cols-2 gap-gutter-md items-stretch">
                  <article
                    class="h-full flex flex-col gap-gutter-sm p-gutter-lg rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/80 dark:border-dark-outline-variant/80">
                    <div
                      class="inline-flex items-center justify-center w-10 h-10 rounded-md bg-light-surface-container dark:bg-dark-surface-container text-light-primary dark:text-dark-primary">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">layers_clear</span>
                    </div>
                    <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Scattered Across
                      Platforms</h3>
                    <p class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                      Academic resources live across separate drives, emails, and messaging threads instead of a unified
                      system.
                    </p>
                  </article>

                  <article
                    class="h-full flex flex-col gap-gutter-sm p-gutter-lg rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/80 dark:border-dark-outline-variant/80">
                    <div
                      class="inline-flex items-center justify-center w-10 h-10 rounded-md bg-light-surface-container dark:bg-dark-surface-container text-light-primary dark:text-dark-primary">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">search_off</span>
                    </div>
                    <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Hard to Discover
                      Materials</h3>
                    <p class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                      Students spend valuable study time hunting for relevant course readings, syllabi, and reference
                      guides.
                    </p>
                  </article>

                  <article
                    class="h-full flex flex-col gap-gutter-sm p-gutter-lg rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/80 dark:border-dark-outline-variant/80">
                    <div
                      class="inline-flex items-center justify-center w-10 h-10 rounded-md bg-light-surface-container dark:bg-dark-surface-container text-light-primary dark:text-dark-primary">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">folder_off</span>
                    </div>
                    <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Disorganized
                      Content</h3>
                    <p class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                      Without consistent academic categories, course archives lose structure from semester to semester.
                    </p>
                  </article>

                  <article
                    class="h-full flex flex-col gap-gutter-sm p-gutter-lg rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/80 dark:border-dark-outline-variant/80">
                    <div
                      class="inline-flex items-center justify-center w-10 h-10 rounded-md bg-light-surface-container dark:bg-dark-surface-container text-light-primary dark:text-dark-primary">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">sync_problem</span>
                    </div>
                    <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Inefficient
                      Resource Sharing</h3>
                    <p class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                      Sharing updated lecture materials between instructors and cohorts creates unnecessary friction.
                    </p>
                  </article>

                  <article
                    class="sm:col-span-2 flex flex-col sm:flex-row items-start sm:items-center gap-gutter-md p-gutter-lg rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/80 dark:border-dark-outline-variant/80">
                    <div
                      class="inline-flex items-center justify-center w-10 h-10 shrink-0 rounded-md bg-light-surface-container dark:bg-dark-surface-container text-light-primary dark:text-dark-primary">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">hub</span>
                    </div>
                    <div class="flex flex-col gap-gutter-xs">
                      <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Fragmented
                        Academic Management</h3>
                      <p class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant">
                        Colleges and departments lack a cohesive digital structure connecting courses, academic years,
                        and permissions.
                      </p>
                    </div>
                  </article>
                </div>
              </div>
            </div>
          </section>

          <!-- Introducing EduVault -->
          <section id="about"
            class="bg-light-surface-container-low/70 dark:bg-dark-surface-container-low border-y border-light-outline-variant/40 dark:border-dark-outline-variant/40 py-16 lg:py-section">
            <div class="max-w-7xl mx-auto px-page-margin md:px-gutter-xl">
              <div class="max-w-2xl mb-12 flex flex-col gap-gutter-md">
                <h2
                  class="font-headline text-headline-lg-mobile md:text-headline-lg text-light-primary dark:text-dark-primary text-balance">
                  One platform. A more connected academic experience.
                </h2>
                <p
                  class="font-body text-body-lg text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                  EduVault replaces scattered folders with a centralized digital environment built around how colleges,
                  courses, and academic communities actually operate.
                </p>
              </div>

              <div class="grid grid-cols-1 md:grid-cols-3 gap-gutter-lg items-stretch">
                <article
                  class="h-full flex flex-col gap-gutter-md p-gutter-xl rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/60 dark:border-dark-outline-variant/60 shadow-sm transition-transform duration-surface-enter ease-surface-enter hover:-translate-y-0.5">
                  <div
                    class="inline-flex items-center justify-center w-12 h-12 rounded-md bg-light-surface-container dark:bg-dark-surface-container-high text-light-secondary dark:text-dark-secondary">
                    <span class="material-symbols-outlined text-headline-md" aria-hidden="true">travel_explore</span>
                  </div>
                  <h3 class="font-headline text-headline-sm text-light-primary dark:text-dark-primary">Discover Academic
                    Resources</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Find relevant educational materials and course resources quickly through clear departmental and
                    course navigation.
                  </p>
                </article>

                <article
                  class="h-full flex flex-col gap-gutter-md p-gutter-xl rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/60 dark:border-dark-outline-variant/60 shadow-sm transition-transform duration-surface-enter ease-surface-enter hover:-translate-y-0.5">
                  <div
                    class="inline-flex items-center justify-center w-12 h-12 rounded-md bg-light-surface-container dark:bg-dark-surface-container-high text-light-secondary dark:text-dark-secondary">
                    <span class="material-symbols-outlined text-headline-md" aria-hidden="true">folder_managed</span>
                  </div>
                  <h3 class="font-headline text-headline-sm text-light-primary dark:text-dark-primary">Organize Learning
                    Materials</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Keep academic content structured and accessible across folders, categories, and active academic
                    terms.
                  </p>
                </article>

                <article
                  class="h-full flex flex-col gap-gutter-md p-gutter-xl rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/60 dark:border-dark-outline-variant/60 shadow-sm transition-transform duration-surface-enter ease-surface-enter hover:-translate-y-0.5">
                  <div
                    class="inline-flex items-center justify-center w-12 h-12 rounded-md bg-light-surface-container dark:bg-dark-surface-container-high text-light-secondary dark:text-dark-secondary">
                    <span class="material-symbols-outlined text-headline-md" aria-hidden="true">groups</span>
                  </div>
                  <h3 class="font-headline text-headline-sm text-light-primary dark:text-dark-primary">Connect Academic
                    Communities</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Improve resource sharing and collaboration between students, instructors, and institutional teams.
                  </p>
                </article>
              </div>
            </div>
          </section>

          <!-- Core Platform Features -->
          <section id="features" class="bg-light-surface-container-lowest dark:bg-dark-surface py-16 lg:py-section">
            <div class="max-w-7xl mx-auto px-page-margin md:px-gutter-xl flex flex-col gap-16">
              <div class="max-w-2xl flex flex-col gap-gutter-md">
                <h2
                  class="font-headline text-headline-lg-mobile md:text-headline-lg text-light-primary dark:text-dark-primary text-balance">
                  Core capabilities built for academic clarity.
                </h2>
                <p
                  class="font-body text-body-lg text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                  Every part of EduVault is structured to keep educational content organized, discoverable, and aligned
                  with institutional workflows.
                </p>
              </div>

              <!-- Alternating Row 1: Image Left, Text Right -->
              <div class="grid grid-cols-1 lg:grid-cols-12 gap-gutter-xl lg:gap-12 items-center">
                <div class="lg:col-span-6">
                  <div
                    class="rounded-xl bg-light-surface-container-low dark:bg-dark-surface-container p-gutter-md border border-light-outline-variant/50 dark:border-dark-outline-variant/50">
                    <img src="${pageContext.request.contextPath}/assets/img/feature-library-light.png"
                      alt="Illustration of EduVault's centralized academic library and folder taxonomy" width="1200"
                      height="896" loading="lazy" class="block w-full h-auto rounded-lg object-cover dark:hidden">
                    <img src="${pageContext.request.contextPath}/assets/img/feature-library-dark.png"
                      alt="Illustration of EduVault's centralized academic library and folder taxonomy" width="1200"
                      height="896" loading="lazy" class="hidden dark:block w-full h-auto rounded-lg object-cover">
                  </div>
                </div>
                <div class="lg:col-span-6 flex flex-col gap-gutter-xl">
                  <div class="flex flex-col gap-gutter-sm">
                    <div class="inline-flex items-center gap-gutter-sm text-light-secondary dark:text-dark-secondary">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">menu_book</span>
                      <span class="font-label text-label-sm uppercase tracking-wider">Centralized Access</span>
                    </div>
                    <h3 class="font-headline text-headline-md text-light-primary dark:text-dark-primary">Academic
                      Resource Library</h3>
                    <p
                      class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                      Give students and instructors a single, dependable repository for lecture slides, reading lists,
                      lab guides, and reference documents.
                    </p>
                  </div>

                  <div class="h-px bg-light-outline-variant/50 dark:bg-dark-outline-variant/50"></div>

                  <div class="flex flex-col gap-gutter-sm">
                    <div class="inline-flex items-center gap-gutter-sm text-light-secondary dark:text-dark-secondary">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">folder_managed</span>
                      <span class="font-label text-label-sm uppercase tracking-wider">Structured Taxonomy</span>
                    </div>
                    <h3 class="font-headline text-headline-md text-light-primary dark:text-dark-primary">Smart Resource
                      Organization</h3>
                    <p
                      class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                      Keep materials neatly grouped with structured folders and academic categories so every document
                      stays easy to locate throughout the term.
                    </p>
                  </div>
                </div>
              </div>

              <!-- Alternating Row 2: Text Left, Image Right -->
              <div class="grid grid-cols-1 lg:grid-cols-12 gap-gutter-xl lg:gap-12 items-center">
                <div class="lg:col-span-6 order-2 lg:order-1 flex flex-col gap-gutter-xl">
                  <div class="flex flex-col gap-gutter-sm">
                    <div class="inline-flex items-center gap-gutter-sm text-light-secondary dark:text-dark-secondary">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">account_tree</span>
                      <span class="font-label text-label-sm uppercase tracking-wider">Institutional Hierarchy</span>
                    </div>
                    <h3 class="font-headline text-headline-md text-light-primary dark:text-dark-primary">Academic
                      Structure Management</h3>
                    <p
                      class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                      Mirror real institutional organization across colleges, departments, academic years, and semesters
                      with clean administrative oversight.
                    </p>
                  </div>

                  <div class="h-px bg-light-outline-variant/50 dark:bg-dark-outline-variant/50"></div>

                  <div class="flex flex-col gap-gutter-sm">
                    <div class="inline-flex items-center gap-gutter-sm text-light-secondary dark:text-dark-secondary">
                      <span class="material-symbols-outlined text-title-md" aria-hidden="true">library_books</span>
                      <span class="font-label text-label-sm uppercase tracking-wider">Curriculum Alignment</span>
                    </div>
                    <h3 class="font-headline text-headline-md text-light-primary dark:text-dark-primary">Course
                      Management</h3>
                    <p
                      class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                      Organize structured academic courses and term-based course offerings so instructors and learners
                      always work from the right context.
                    </p>
                  </div>
                </div>
                <div class="lg:col-span-6 order-1 lg:order-2">
                  <div
                    class="rounded-xl bg-light-surface-container-low dark:bg-dark-surface-container p-gutter-md border border-light-outline-variant/50 dark:border-dark-outline-variant/50">
                    <img src="${pageContext.request.contextPath}/assets/img/feature-structure-light.png"
                      alt="Illustration of EduVault's institutional academic structure connecting colleges, departments, programs, and course offerings"
                      width="1200" height="896" loading="lazy" class="block w-full h-auto rounded-lg object-cover dark:hidden">
                    <img src="${pageContext.request.contextPath}/assets/img/feature-structure-dark.png"
                      alt="Illustration of EduVault's institutional academic structure connecting colleges, departments, programs, and course offerings"
                      width="1200" height="896" loading="lazy" class="hidden dark:block w-full h-auto rounded-lg object-cover">
                  </div>
                </div>
              </div>

              <!-- Remaining 2 Feature Cards -->
              <div class="grid grid-cols-1 md:grid-cols-2 gap-gutter-lg items-stretch">
                <article
                  class="h-full flex flex-col gap-gutter-md p-gutter-xl rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/80 dark:border-dark-outline-variant/80">
                  <div
                    class="inline-flex items-center justify-center w-12 h-12 rounded-md bg-light-surface-container dark:bg-dark-surface-container text-light-secondary dark:text-dark-secondary">
                    <span class="material-symbols-outlined text-headline-md" aria-hidden="true">manage_accounts</span>
                  </div>
                  <h3 class="font-headline text-headline-sm text-light-primary dark:text-dark-primary">User and Role
                    Management</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Provide dedicated experiences and clear permissions tailored for students, instructors, college
                    administrators, and system administrators.
                  </p>
                </article>

                <article
                  class="h-full flex flex-col gap-gutter-md p-gutter-xl rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container-low border border-light-outline-variant/80 dark:border-dark-outline-variant/80">
                  <div
                    class="inline-flex items-center justify-center w-12 h-12 rounded-md bg-light-surface-container dark:bg-dark-surface-container text-light-secondary dark:text-dark-secondary">
                    <span class="material-symbols-outlined text-headline-md" aria-hidden="true">share</span>
                  </div>
                  <h3 class="font-headline text-headline-sm text-light-primary dark:text-dark-primary">Resource
                    Discovery and Sharing</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Foster a more accessible academic resource ecosystem where verified materials are effortlessly
                    shared across courses and cohorts.
                  </p>
                </article>
              </div>
            </div>
          </section>

          <!-- Designed for Every Academic Role -->
          <section id="for-institutions"
            class="bg-light-surface-container-low/70 dark:bg-dark-surface-container-low border-y border-light-outline-variant/40 dark:border-dark-outline-variant/40 py-16 lg:py-section">
            <div class="max-w-7xl mx-auto px-page-margin md:px-gutter-xl">
              <div class="max-w-2xl mb-12 flex flex-col gap-gutter-md">
                <h2
                  class="font-headline text-headline-lg-mobile md:text-headline-lg text-light-primary dark:text-dark-primary text-balance">
                  A platform that works for every part of academia.
                </h2>
                <p
                  class="font-body text-body-lg text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                  Whether you are studying for an exam, curating course readings, or overseeing an entire college
                  structure, EduVault adapts to your role.
                </p>
              </div>

              <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-gutter-lg items-stretch">
                <article
                  class="h-full flex flex-col gap-gutter-md p-gutter-lg rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/60 dark:border-dark-outline-variant/60 shadow-sm">
                  <div
                    class="inline-flex items-center justify-center w-11 h-11 rounded-md bg-light-secondary-container dark:bg-dark-secondary-container text-light-on-secondary-container dark:text-dark-on-secondary-container">
                    <span class="material-symbols-outlined text-headline-sm" aria-hidden="true">school</span>
                  </div>
                  <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Students</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Discover, access, and organize academic resources and course materials in one calm, reliable
                    library.
                  </p>
                </article>

                <article
                  class="h-full flex flex-col gap-gutter-md p-gutter-lg rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/60 dark:border-dark-outline-variant/60 shadow-sm">
                  <div
                    class="inline-flex items-center justify-center w-11 h-11 rounded-md bg-light-surface-container dark:bg-dark-surface-container-high text-light-primary dark:text-dark-primary">
                    <span class="material-symbols-outlined text-headline-sm" aria-hidden="true">co_present</span>
                  </div>
                  <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Instructors</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Upload, structure, and share educational resources with your students across active courses and
                    terms.
                  </p>
                </article>

                <article
                  class="h-full flex flex-col gap-gutter-md p-gutter-lg rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/60 dark:border-dark-outline-variant/60 shadow-sm">
                  <div
                    class="inline-flex items-center justify-center w-11 h-11 rounded-md bg-light-surface-container-high dark:bg-dark-surface-container-highest text-light-primary dark:text-dark-primary">
                    <span class="material-symbols-outlined text-headline-sm" aria-hidden="true">domain</span>
                  </div>
                  <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">College
                    Administrators</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Manage college-level academic structures, departments, courses, and institutional activities with
                    clarity.
                  </p>
                </article>

                <article
                  class="h-full flex flex-col gap-gutter-md p-gutter-lg rounded-lg bg-light-surface-container-lowest dark:bg-dark-surface-container border border-light-outline-variant/60 dark:border-dark-outline-variant/60 shadow-sm">
                  <div
                    class="inline-flex items-center justify-center w-11 h-11 rounded-md bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary">
                    <span class="material-symbols-outlined text-headline-sm"
                      aria-hidden="true">admin_panel_settings</span>
                  </div>
                  <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">System
                    Administrators</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Maintain, configure, and oversee the overall EduVault ecosystem, governance, and platform integrity.
                  </p>
                </article>
              </div>
            </div>
          </section>

          <!-- How EduVault Works -->
          <section id="how-it-works" class="bg-light-surface-container-lowest dark:bg-dark-surface py-16 lg:py-section">
            <div class="max-w-7xl mx-auto px-page-margin md:px-gutter-xl">
              <div class="max-w-2xl mb-12 flex flex-col gap-gutter-md">
                <h2
                  class="font-headline text-headline-lg-mobile md:text-headline-lg text-light-primary dark:text-dark-primary text-balance">
                  How EduVault works.
                </h2>
                <p
                  class="font-body text-body-lg text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                  A straightforward three-step workflow designed to get every academic user oriented immediately.
                </p>
              </div>

              <ol class="grid grid-cols-1 md:grid-cols-3 gap-gutter-xl items-stretch">
                <li
                  class="h-full flex flex-col gap-gutter-md p-gutter-xl rounded-lg bg-light-surface-container-low/60 dark:bg-dark-surface-container-low border border-light-outline-variant/60 dark:border-dark-outline-variant/60">
                  <div class="flex items-center gap-gutter-md">
                    <span aria-hidden="true"
                      class="inline-flex items-center justify-center w-9 h-9 rounded-full bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary font-mono text-mono-sm shrink-0">
                      1
                    </span>
                    <div class="hidden md:block flex-1 h-px bg-light-outline-variant dark:bg-dark-outline-variant">
                    </div>
                  </div>
                  <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Join EduVault</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Access the platform through your appropriate academic account tailored to your institution and role.
                  </p>
                </li>

                <li
                  class="h-full flex flex-col gap-gutter-md p-gutter-xl rounded-lg bg-light-surface-container-low/60 dark:bg-dark-surface-container-low border border-light-outline-variant/60 dark:border-dark-outline-variant/60">
                  <div class="flex items-center gap-gutter-md">
                    <span aria-hidden="true"
                      class="inline-flex items-center justify-center w-9 h-9 rounded-full bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary font-mono text-mono-sm shrink-0">
                      2
                    </span>
                    <div class="hidden md:block flex-1 h-px bg-light-outline-variant dark:bg-dark-outline-variant">
                    </div>
                  </div>
                  <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Explore Your
                    Academic Environment</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Navigate structured courses, departments, semesters, and available resource libraries without
                    guesswork.
                  </p>
                </li>

                <li
                  class="h-full flex flex-col gap-gutter-md p-gutter-xl rounded-lg bg-light-surface-container-low/60 dark:bg-dark-surface-container-low border border-light-outline-variant/60 dark:border-dark-outline-variant/60">
                  <div class="flex items-center gap-gutter-md">
                    <span aria-hidden="true"
                      class="inline-flex items-center justify-center w-9 h-9 rounded-full bg-light-primary dark:bg-dark-primary text-light-on-primary dark:text-dark-on-primary font-mono text-mono-sm shrink-0">
                      3
                    </span>
                  </div>
                  <h3 class="font-headline text-title-md text-light-primary dark:text-dark-primary">Access and Manage
                    Resources</h3>
                  <p
                    class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant text-pretty">
                    Discover, organize, and share educational materials seamlessly according to your role and
                    permissions.
                  </p>
                </li>
              </ol>
            </div>
          </section>

          <!-- Final Call to Action -->
          <section id="get-started"
            class="bg-light-surface-container-lowest dark:bg-dark-surface pb-16 lg:pb-section px-page-margin md:px-gutter-xl">
            <div
              class="max-w-7xl mx-auto rounded-xl bg-light-primary dark:bg-dark-primary-container text-light-on-primary dark:text-dark-on-surface px-gutter-lg py-14 md:px-16 md:py-20">
              <div class="max-w-3xl mx-auto text-center flex flex-col items-center gap-gutter-lg">
                <h2
                  class="font-display text-display-md-mobile md:text-display-md text-light-on-primary dark:text-dark-on-surface text-balance">
                  Make your academic resources work smarter.
                </h2>
                <p
                  class="font-body text-body-lg text-light-on-primary-container dark:text-dark-on-primary-container max-w-2xl text-pretty">
                  Bring your academic materials, learning resources, and educational community into one organized
                  environment.
                </p>
                <div class="pt-gutter-sm">
                  <c:choose>
                    <c:when test="${not empty sessionScope.userId}">
                      <a href="${pageContext.request.contextPath}/home"
                        class="inline-flex items-center justify-center gap-gutter-sm px-6 py-3.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change ease-state-change hover:bg-light-secondary-container hover:text-light-on-secondary-container focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary-container">
                        <span>Open Your Dashboard</span>
                        <span class="material-symbols-outlined text-title-md" aria-hidden="true">arrow_forward</span>
                      </a>
                    </c:when>
                    <c:otherwise>
                      <a href="${pageContext.request.contextPath}/register"
                        class="inline-flex items-center justify-center gap-gutter-sm px-6 py-3.5 rounded-md bg-light-secondary dark:bg-dark-secondary text-light-on-secondary dark:text-dark-on-secondary font-label text-label-lg shadow-sm transition-colors duration-state-change ease-state-change hover:bg-light-secondary-container hover:text-light-on-secondary-container focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary-container">
                        <span>Get Started with EduVault</span>
                        <span class="material-symbols-outlined text-title-md" aria-hidden="true">arrow_forward</span>
                      </a>
                    </c:otherwise>
                  </c:choose>
                </div>
              </div>
            </div>
          </section>

        </main>

        <!-- Footer -->
        <footer
          class="bg-light-surface-container-low dark:bg-dark-surface-container-low border-t border-light-outline-variant/60 dark:border-dark-outline-variant/60">
          <div class="max-w-7xl mx-auto px-page-margin md:px-gutter-xl py-12 lg:py-16">
            <div class="grid grid-cols-1 md:grid-cols-12 gap-gutter-xl">
              <!-- Brand Column -->
              <div class="md:col-span-5 flex flex-col gap-gutter-md">
                <a href="#home"
                  class="inline-flex items-center w-fit focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-light-secondary rounded-md py-1">
                  <img src="${pageContext.request.contextPath}/assets/img/brand-lockup.svg" alt="EduVault" width="117"
                    height="36" class="h-9 w-auto dark:hidden">
                  <img src="${pageContext.request.contextPath}/assets/img/brand-lockup-dark.svg" alt="EduVault"
                    width="117" height="36" class="h-9 w-auto hidden dark:block">
                </a>
                <p
                  class="font-body text-body-md text-light-on-surface-variant dark:text-dark-on-surface-variant max-w-sm text-pretty">
                  A centralized academic resource management and sharing ecosystem connecting students, instructors, and
                  educational institutions.
                </p>
              </div>

              <!-- Platform Links -->
              <div class="md:col-span-3 flex flex-col gap-gutter-md">
                <h3 class="font-headline text-label-lg text-light-primary dark:text-dark-primary">Platform</h3>
                <ul class="flex flex-col gap-gutter-sm">
                  <li><a href="#home"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">Home</a>
                  </li>
                  <li><a href="#about"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">About
                      EduVault</a></li>
                  <li><a href="#features"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">Features</a>
                  </li>
                  <li><a href="#how-it-works"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">Guides</a>
                  </li>
                  <li><a href="#for-institutions"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">For
                      Institutions</a></li>
                </ul>
              </div>

              <!-- Information Links -->
              <div class="md:col-span-4 flex flex-col gap-gutter-md">
                <h3 class="font-headline text-label-lg text-light-primary dark:text-dark-primary">Information</h3>
                <ul class="flex flex-col gap-gutter-sm">
                  <li><a href="${pageContext.request.contextPath}/login"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">Sign
                      In</a></li>
                  <li><a href="${pageContext.request.contextPath}/register"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">Create
                      Student Account</a></li>
                  <li><a href="#get-started"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">Contact</a>
                  </li>
                  <li><a href="#privacy"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">Privacy
                      Policy</a></li>
                  <li><a href="#terms"
                      class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant hover:text-light-primary dark:hover:text-dark-primary transition-colors">Terms
                      of Service</a></li>
                </ul>
              </div>
            </div>

            <div
              class="mt-12 pt-gutter-lg border-t border-light-outline-variant/60 dark:border-dark-outline-variant/60 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-gutter-md">
              <p class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                © 2026 EduVault. All rights reserved.
              </p>
              <p class="font-body text-body-sm text-light-on-surface-variant dark:text-dark-on-surface-variant">
                Your academic world, organized in one secure place.
              </p>
            </div>
          </div>
        </footer>

      </div>

      <script>
        (function () {
          var btn = document.getElementById('mobile-menu-btn');
          var menu = document.getElementById('mobile-menu');
          if (!btn || !menu) return;

          function setOpen(open) {
            menu.classList.toggle('hidden', !open);
            btn.setAttribute('aria-expanded', open ? 'true' : 'false');
            var icon = btn.querySelector('.material-symbols-outlined');
            if (icon) icon.textContent = open ? 'close' : 'menu';
          }

          btn.addEventListener('click', function () {
            setOpen(menu.classList.contains('hidden'));
          });

          menu.querySelectorAll('a').forEach(function (link) {
            link.addEventListener('click', function () {
              setOpen(false);
            });
          });

          document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape' && !menu.classList.contains('hidden')) {
              setOpen(false);
              btn.focus();
            }
          });
        })();
      </script>
    </body>

    </html>