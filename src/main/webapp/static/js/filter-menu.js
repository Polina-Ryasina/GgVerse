document.addEventListener("DOMContentLoaded", function() {
    const filterBtn = document.getElementById("filter-sidebar-btn");
    const menu = document.getElementById("filter-container");
    const overlay = document.getElementById("overlay");

    if (filterBtn && menu && overlay) {
        filterBtn.addEventListener("click", function(e) {
            e.preventDefault();
            e.stopPropagation();

            const isOpen = menu.style.display === "block";

            menu.style.display = isOpen ? "none" : "block";
            overlay.style.display = isOpen ? "none" : "block";
        });

        menu.addEventListener("click", function(e) {
            e.stopPropagation();
        });

        overlay.addEventListener("click", function() {
            menu.style.display = "none";
            overlay.style.display = "none";
        });
    }

    const filterForm = document.getElementById('filter-menu');
    if (filterForm) {
        filterForm.addEventListener('submit', function(e) {
            e.preventDefault();
            const url = new URL(window.location);
            const formData = new FormData(this);
            url.searchParams.forEach((value, key) => {
                if (!formData.has(key)) {
                    formData.append(key, value);
                }
            });

            const params = new URLSearchParams(formData).toString();
            window.location.href = `${window.location.pathname}?${params}`;
        });
        const clearBtn = document.getElementById('clear-filters-btn');
        if (clearBtn) {
            clearBtn.addEventListener('click', () => {
                filterForm.querySelectorAll('input[type="checkbox"]').forEach(cb => cb.checked = false);
                filterForm.querySelectorAll('select').forEach(sel => sel.selectedIndex = 0);
                const pageInput = filterForm.querySelector('input[name="page"]');
                if (pageInput) pageInput.value = '1';
                const url = new URL(window.location);
                const formData = new FormData(filterForm);
                const params = new URLSearchParams(formData).toString();
                window.location.href = `${window.location.pathname}?${params}`;
            });
        }
    }
});
