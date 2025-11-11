document.addEventListener("DOMContentLoaded", () => {
    document.body.addEventListener('click', (e) => {
            console.log("хай")
            const favBtn = e.target.closest('.fav-btn');
            if (favBtn) {
                const gameId = favBtn.dataset.id;
                if (gameId) {
                    const isFav = favBtn.dataset.fav === 'true';
                    const action = isFav ? 'remove' : 'add';

                    fetch(`${contextPath}/favourite`, {
                        method: 'POST',
                        headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                        body: `gameId=${gameId}&action=${action}`
                    })
                        .then(res => {
                            if (res.ok) {
                                const img = favBtn.querySelector('img');
                                if (img) {
                                    if (isFav) {
                                        img.src = img.src.replace('fav', 'not-fav');
                                        img.alt = 'Добавить в избранное';
                                    } else {
                                        img.src = img.src.replace('not-fav', 'fav');
                                        img.alt = 'Убрать из избранного';
                                    }
                                } else {
                                    favBtn.textContent = isFav
                                        ? "Добавить в избранное 💜"
                                        : "Убрать из избранного ❤️";
                                }
                                favBtn.dataset.fav = (!isFav).toString();
                            }
                        })
                        .catch(err => console.error(err));
                }
                e.preventDefault();
                return;
            }

            const card = e.target.closest('.game');
            if (!card) return;
            const url = card.dataset.url;
            if (url) {
                window.location.href = url;
            }
        }
    )});
