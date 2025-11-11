document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("show-more-games-modal");
    const modalBlock = document.getElementById("modal-content");
    const showMoreBtn = document.getElementById("show-more-btn");

    console.log("A")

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
