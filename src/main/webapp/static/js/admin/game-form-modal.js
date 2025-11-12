document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("add-game-modal");
    const btn = document.getElementById("open-game-form-modal");
    const title = document.getElementById("modal-title");
    const submitButton = document.getElementById("modal-submit-button");

    const form = modal.querySelector("form");
    const titleInput = form.querySelector("input[name='title']");
    const descriptionTextarea = form.querySelector("textarea[name='description']");
    const developerInput = form.querySelector("input[name='developer']");
    const releaseDateInput = form.querySelector("input[name='releaseDate']");
    const ratingInput = form.querySelector("input[name='rating']");
    const coverInput = form.querySelector("input[name='cover']");


    btn.onclick = function () {

        modal.style.display = "flex";

        title.textContent = "Добавить новую игру";
        submitButton.textContent = "Создать игру";

        titleInput.value = "";
        descriptionTextarea.value = "";
        developerInput.value = "";
        releaseDateInput.value = "";
        ratingInput.value = "";
        coverInput.value = "";


        form.action = `${contextPath}/admin/games`;
    };

    window.addEventListener("click", function (event) {
        if (event.target === modal) {
            modal.style.display = "none";
        }
    });

    document.querySelectorAll(".btn-edit").forEach(editBtn => {
        editBtn.addEventListener("click", (e) => {
            e.preventDefault();

            modal.style.display = "flex";
            title.textContent = "Редактировать игру";
            submitButton.textContent = "Сохранить изменения";

            titleInput.value = editBtn.dataset.title || "";
            descriptionTextarea.value = editBtn.dataset.description || "";
            developerInput.value = editBtn.dataset.developer || "";
            releaseDateInput.value = editBtn.dataset.releasedate || "";
            ratingInput.value = editBtn.dataset.rating || "";

            coverInput.value = "";


            form.action = `${contextPath}/admin/games/edit?id=${editBtn.dataset.id}`;
        });
    });
});
