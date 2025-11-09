document.addEventListener("DOMContentLoaded", function() {
    const toggle = document.getElementById("avatar-toggle");
    const dropdown = document.getElementById("menu-dropdown");

    toggle.addEventListener("click", function(event) {
        event.preventDefault();
        dropdown.classList.toggle("hidden");
    });

    document.addEventListener("click", function(event) {
        if (!toggle.contains(event.target) && !dropdown.contains(event.target)) {
            dropdown.classList.add("hidden");
        }
    });
});
