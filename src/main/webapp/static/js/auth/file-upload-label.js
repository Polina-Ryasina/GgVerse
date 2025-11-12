document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('.file-upload-wrapper input[type="file"]').forEach(function (input) {
        input.addEventListener('change', function () {
            const fileNameSpan = this.closest('.file-upload-wrapper').querySelector('.file-name');
            if (this.files && this.files.length > 0) {
                fileNameSpan.textContent = this.files[0].name;
            } else {
                fileNameSpan.textContent = 'Выберите файл';
            }
        });
    });
});
