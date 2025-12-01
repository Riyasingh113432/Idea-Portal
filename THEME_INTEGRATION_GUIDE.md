# ICICI Theme Integration Guide

## Overview
This guide shows how to apply the ICICI "Roboflow" theme to your existing Thymeleaf pages while keeping all business logic intact.

## What's Been Set Up

### 1. Theme Assets Structure
```
src/main/resources/static/assets/
├── css/
│   ├── bootstrap.min.css (placeholder - download real Bootstrap)
│   └── custom-style.css (ICICI theme colors and styles)
├── js/
│   └── bootstrap.bundle.min.js (placeholder - download real Bootstrap)
└── images/logo/
    └── (place ICICI logo files here)
```

### 2. Example Implementation
- `idea_list_themed.html` - Shows how to apply theme to "My Ideas" page
- All existing Thymeleaf logic preserved (th:if, th:each, forms, etc.)

## How to Apply Theme to Any Page

### Step 1: Replace the `<head>` section
Replace your current head with:

```html
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title th:text="${pageTitle}">ICICI Bank Idea Management</title>

    <!-- Theme CSS -->
    <link th:href="@{/assets/css/bootstrap.min.css}" rel="stylesheet" />
    <link th:href="@{/assets/css/custom-style.css}" rel="stylesheet" />
    
    <!-- Your existing CSS -->
    <link rel="stylesheet" th:href="@{/css/styles.css}"/>

    <!-- Bootstrap Icons -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css" />
    
    <!-- Google Font: Mulish -->
    <link href="https://fonts.googleapis.com/css2?family=Mulish:wght@400;500;600;700&display=swap" rel="stylesheet" />
    
    <!-- Your existing JS -->
    <script defer th:src="@{/js/app.js}"></script>
</head>
```

### Step 2: Add ICICI Navbar
Right after `<body>`, before your existing `<div class="layout">`:

```html
<body>
<!-- ICICI NAVBAR -->
<div class="navbar-custom">
    <div style="display: flex; align-items: center; justify-content: space-between; width: 100%; margin-top: 6px;">
        <!-- Brand -->
        <div class="brand-text">
            <span class="brand-text-bold">
                <img th:src="@{/images/bg.jpg}" width="40" height="30" alt="ICICI Bank" 
                     style="background: white; padding: 2px; border-radius: 3px;" />
            </span>
            <span class="brand-text-regular">ICICI Bank - Idea Management</span>
        </div>

        <!-- Right Icons -->
        <div class="navbar-icons">
            <div style="display: flex; align-items: center; gap: 0.5rem">
                <i class="bi bi-headset"></i>
                <span class="d-none d-sm-inline">1800-5666</span>
            </div>
            <div style="display: flex; align-items: center; gap: 0.5rem">
                <span class="d-none d-md-inline">IP: 10.20.30.40</span>
            </div>
            <div style="display: flex; align-items: center; gap: 0.5rem">
                <span class="d-none d-md-inline" th:text="'Welcome, ' + ${userName}">Welcome User</span>
            </div>
            <div style="position: relative">
                <i class="bi bi-bell-fill"></i>
                <span style="position: absolute; top: -5px; right: -8px; width: 8px; height: 8px; background-color: #dc3545; border-radius: 50%;"></span>
            </div>
            <i class="bi bi-person-circle"></i>
            <form method="post" action="/logout" style="display: inline; margin: 0;">
                <input type="hidden" th:name="${_csrf.parameterName}" th:value="${_csrf.token}"/>
                <button type="submit" style="background: none; border: none; color: white; cursor: pointer;">
                    <i class="bi bi-box-arrow-right"></i>
                </button>
            </form>
        </div>
    </div>
</div>

<!-- Your existing layout starts here -->
<div class="layout">
    <!-- Keep everything else exactly the same -->
```

### Step 3: Add Bootstrap JS before closing `</body>`
```html
<!-- Bootstrap JS -->
<script th:src="@{/assets/js/bootstrap.bundle.min.js}"></script>
</body>
```

## Pages to Update
Apply the above pattern to these templates:
- `idea_form.html` (Submit New Idea)
- `manager_pending_ideas.html` (Manager Queue)
- `manager_view_idea.html` (Manager Idea Detail)
- `innovation_dashboard.html` (Innovation Dashboard)
- `innovation_view_idea.html` (Innovation Idea Detail)
- `discussion.html` (Discussion Thread)
- `notifications.html` (Notifications)
- `register.html` (Registration)

## What Stays the Same
- All `th:if`, `th:each`, `th:field` logic
- All form actions and CSRF tokens
- All URL mappings and redirects
- All business logic and data binding
- Your existing sidebar and main content structure

## What Changes
- Visual appearance (colors, fonts, header)
- ICICI branding in top navbar
- Bootstrap styling integration
- Mulish font family

## Next Steps
1. Download real Bootstrap CSS/JS files and replace placeholders
2. Add ICICI logo to `/assets/images/logo/`
3. Test one page at a time by copying the pattern
4. Customize colors in `custom-style.css` if needed

## Testing
1. Start with `idea_list_themed.html` to see the theme in action
2. Copy the pattern to other pages one by one
3. All existing functionality should work unchanged