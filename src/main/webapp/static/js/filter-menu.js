document.addEventListener("DOMContentLoaded", function() {
    const filterBtn = document.getElementById("filter-sidebar-btn");
    const menu = document.getElementById("filter-container");

    console.log("f: " + filterBtn + ", m: " + menu)

    if (!filterBtn || !menu) return;

    filterBtn.addEventListener("click", function(e) {
        console.log("click")
        e.preventDefault();
        e.stopPropagation(); // чтобы клик на кнопке не закрывал меню
        menu.style.display = menu.style.display === "block" ? "none" : "block";
    });

    menu.addEventListener("click", function(e) {
        e.stopPropagation();
    });

    document.addEventListener("click", function() {
        menu.style.display = "none";
    });
});
