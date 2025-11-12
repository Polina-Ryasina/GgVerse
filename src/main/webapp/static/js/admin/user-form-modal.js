document.addEventListener("DOMContentLoaded", () => {
    const modal = document.getElementById("add-user-modal");
    const btn = document.getElementById("open-user-form-modal");
    const title = document.getElementById("modal-title");
    const submitButton = document.getElementById("modal-submit-button");

    const form = modal.querySelector("form");
    const nicknameInput = form.querySelector("input[name='nickname']");
    const emailInput = form.querySelector("input[name='email']");
    const roleSelect = form.querySelector("select[name='role']");
    const profileTextarea = form.querySelector("textarea[name='profileDescription']");
    const passwordInput = form.querySelector("input[name='password']");
    const passwordRepeatInput = form.querySelector("input[name='passwordRepeat']");
    const avatarInput = form.querySelector("input[name='avatar']");

    btn.onclick = function () {

        modal.style.display = "block";

        nicknameInput.value = "";
        emailInput.value = "";
        roleSelect.value = "USER";
        profileTextarea.value = "";
        passwordInput.value = "";
        passwordRepeatInput.value = "";
        passwordInput.required = true;
        passwordRepeatInput.required = true;
        avatarInput.value = "";

        form.action = `${contextPath}/admin/users`;
    }

    window.addEventListener("click", function (event) {
        if (event.target === modal) {
            modal.style.display = "none";
        }
    });

    document.querySelectorAll(".btn-edit").forEach(btn => {
        btn.addEventListener("click", (e) => {

            title.textContent = "Редактировать пользователя";
            submitButton.textContent = "Сохранить изменения";

            e.preventDefault();
            modal.style.display = "block";

            nicknameInput.value = btn.dataset.nickname;
            emailInput.value = btn.dataset.email;
            roleSelect.value = btn.dataset.role;
            profileTextarea.value = btn.dataset.profile;

            passwordInput.value = "";
            passwordRepeatInput.value = "";
            passwordInput.required = false;
            passwordRepeatInput.required = false;

            form.action = `${contextPath}/admin/users/edit?id=${btn.dataset.id}`;
        });
    });
})
