
    document.querySelectorAll('.edit-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        const id = btn.dataset.id;
        document.getElementById('text-' + id).style.display = 'none';
        document.getElementById('form-' + id).style.display = 'block';
    });
});

    document.querySelectorAll('.cancel-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        const id = btn.dataset.id;
        document.getElementById('form-' + id).style.display = 'none';
        document.getElementById('text-' + id).style.display = 'block';
    });
});

