# Simple ICICI Theme Integration

## What I've Done
- Updated `custom-style.css` to work with your existing class names (`.layout`, `.sidebar`, `.main`, etc.)
- Added ICICI navbar to `idea_list.html` as an example
- **All backend logic remains 100% intact**

## How to Apply to Other Pages

### Step 1: Update the `<head>` section
Replace your current head in any template with:

```html
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title th:text="${pageTitle}">Idea Management</title>
    
    <!-- ICICI Theme CSS -->
    <link th:href="@{/assets/css/custom-style.css}" rel="stylesheet"/>
    
    <!-- Your existing app CSS -->
    <link rel="stylesheet" th:href="@{/css/styles.css}"/>
    
    <!-- Bootstrap Icons -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.css"/>
    
    <!-- Google Font: Mulish -->
    <link href="https://fonts.googleapis.com/css2?family=Mulish:wght@400;500;600;700&display=swap" rel="stylesheet"/>
    
    <script defer th:src="@{/js/app.js}"></script>
</head>
```

### Step 2: Add ICICI Navbar
Right after `<body>`, before your existing `<div class="layout">`:

```html
<body>
<!-- ICICI Top Navbar -->
<div class="navbar-custom">
    <div style="display: flex; align-items: center; justify-content: space-between; width: 100%; margin-top: 6px;">
        <!-- Brand -->
        <div class="brand-text">
            <span class="brand-text-bold">
                <img th:src="@{/images/bg.jpg}" width="40" height="30" alt="ICICI Bank" 
                     style="background: white; padding: 2px; border-radius: 3px;" onerror="this.style.display='none'"/>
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

## Pages to Update
Apply this pattern to:
- `idea_form.html` (Submit New Idea)
- `manager_pending_ideas.html` (Manager Queue)  
- `manager_view_idea.html` (Manager Idea Detail)
- `innovation_dashboard.html` (Innovation Dashboard)
- `innovation_view_idea.html` (Innovation Idea Detail)
- `discussion.html` (Discussion Thread)
- `notifications.html` (Notifications)
- `register.html` (Registration)

## What Changes
- **Visual only**: ICICI orange colors, Mulish font, professional navbar
- **No backend changes**: All th:if, th:each, forms, CSRF tokens work exactly the same

## What Stays the Same
- All Thymeleaf logic (`th:if`, `th:each`, `th:field`)
- All form actions and URLs
- All controllers and services
- All data binding and validation
- Your existing sidebar and main content structure

## Result
- Professional ICICI-branded interface
- Orange theme throughout the application
- Modern typography with Mulish font
- All existing functionality preserved

## Test
1. Start with the updated `idea_list.html` to see the theme
2. Apply the same pattern to other pages one by one
3. Everything should work exactly as before, just look better!