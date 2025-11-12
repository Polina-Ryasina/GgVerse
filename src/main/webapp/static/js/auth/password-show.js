document.addEventListener('DOMContentLoaded', function () {
    const passwordWrappers = document.querySelectorAll('.password-wrapper');

    passwordWrappers.forEach(wrapper => {
        const field = wrapper.querySelector('.password-field');
        const toggleButton = document.createElement('button');
        toggleButton.type = 'button';
        toggleButton.textContent = '👀';

        wrapper.appendChild(toggleButton);

        toggleButton.addEventListener('click', function () {
            if (field.type === 'password') {
                field.type = 'text';
                toggleButton.textContent = '🙈';
            } else {
                field.type = 'password';
                toggleButton.textContent = '👀';
            }
        });
    });
});
