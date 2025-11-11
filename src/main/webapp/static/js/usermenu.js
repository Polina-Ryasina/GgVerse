document.addEventListener("DOMContentLoaded", () => {
    const toggle = document.querySelector(".usermenu-toggle");
    const dropdown = document.querySelector(".usermenu-dropdown");
    const usermenu = document.querySelector(".usermenu");

    toggle.addEventListener("click", (e) => {
        e.stopPropagation();
        dropdown.style.display = dropdown.style.display === "flex" ? "none" : "flex";
        usermenu.classList.toggle("open");
    });

    document.addEventListener("click", (e) => {
        if (!usermenu.contains(e.target)) {
            dropdown.style.display = "none";
            usermenu.classList.remove("open");
        }
    });
});