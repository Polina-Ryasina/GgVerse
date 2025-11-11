document.addEventListener("DOMContentLoaded", () => {
    const deleteButtons = document.querySelectorAll(".delete-btn");

    deleteButtons.forEach((btn) => {
        btn.addEventListener("click", async () => {
            const reviewId = btn.dataset.id;

            console.log("id: " + reviewId)

            const confirmDelete = confirm("Вы уверены, что хотите удалить комментарий?");
            if (!confirmDelete) return;

            try {
                const response = await fetch(`${contextPath}/review/delete`, {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/x-www-form-urlencoded",
                    },
                    body: `id=${reviewId}`,
                });

                console.log("response: " + response)

                if (response.ok) {
                    const reviewElement = btn.closest(".review");
                    console.log("delete")
                    reviewElement?.remove();
                } else {
                    const text = await response.text();
                    alert("Ошибка при удалении комментария: " + text);
                }
            } catch (error) {
                console.error("Ошибка:", error);
                alert("Произошла ошибка при удалении комментария.");
            }
        });
    });
});
