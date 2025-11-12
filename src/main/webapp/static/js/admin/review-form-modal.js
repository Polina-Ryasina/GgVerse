document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("add-review-modal");
    const editButtons = document.querySelectorAll(".btn-edit");
    const title = document.getElementById("modal-title");
    const submitButton = document.getElementById("modal-submit-button");

    const form = modal.querySelector("form");
    const ratingInput = form.querySelector("input[name='rating']");
    const reviewText = form.querySelector("textarea[name='reviewText']");

    editButtons.forEach(editBtn => {
        editBtn.addEventListener("click", (e) => {
            e.preventDefault();

            modal.style.display = "flex";
            title.textContent = "Редактировать отзыв";
            submitButton.textContent = "Сохранить изменения";

            ratingInput.value = editBtn.dataset.rating || "";
            reviewText.value = editBtn.dataset.text || "";

            form.action = `${contextPath}/admin/reviews/edit?id=${editBtn.dataset.id}`;
        });
    });

    window.addEventListener("click", (event) => {
        if (event.target === modal) {
            modal.style.display = "none";
        }
    });
});
