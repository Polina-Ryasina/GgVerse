document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.star-rating').forEach(starContainer => {
        const reviewId = starContainer.dataset.reviewId;
        const hiddenInput = document.getElementById(`rating-${reviewId}`);
        const stars = starContainer.querySelectorAll('.star');

        const currentRating = parseInt(hiddenInput.value);
        stars.forEach(star => {
            if (parseInt(star.dataset.value) <= currentRating) {
                star.classList.add('filled');
            }
        });

        stars.forEach(star => {
            star.addEventListener('mouseover', () => {
                stars.forEach(s => s.classList.remove('filled'));
                stars.forEach(s => {
                    if (parseInt(s.dataset.value) <= parseInt(star.dataset.value)) {
                        s.classList.add('filled');
                    }
                });
            });

            star.addEventListener('mouseout', () => {
                stars.forEach(s => s.classList.remove('filled'));
                stars.forEach(s => {
                    if (parseInt(s.dataset.value) <= parseInt(hiddenInput.value)) {
                        s.classList.add('filled');
                    }
                });
            });

            star.addEventListener('click', () => {
                hiddenInput.value = star.dataset.value;
            });
        });
    });
});
