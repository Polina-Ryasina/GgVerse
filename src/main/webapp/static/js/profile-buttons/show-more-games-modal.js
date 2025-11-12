document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("show-more-games-modal");
    const showMoreBtn = document.getElementById("show-more-games-btn");


    if (showMoreBtn) {
        showMoreBtn.addEventListener("click", function () {
            modal.style.display = "flex";
        });
    }

    window.addEventListener("click", function (event) {
        if (event.target === modal) {
            modal.style.display = "none";
        }
    });
});
