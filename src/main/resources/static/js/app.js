document.addEventListener("DOMContentLoaded", function () {
    var path = window.location.pathname;
    try {
        var links = document.querySelectorAll(".sidebar-link");
        links.forEach(function (link) {
            var href = link.getAttribute("href");
            if (!href) return;
            if (path === "/" && href === "/") {
                link.classList.add("active");
            } else if (href !== "/" && path.indexOf(href) === 0) {
                link.classList.add("active");
            }
        });
    } catch (e) {
        console.warn("Navigation highlight error", e);
    }
});
