document.addEventListener("DOMContentLoaded", () => {
    // Переключатель видимости пароля
    document.querySelectorAll("[data-toggle-password]").forEach(btn => {
        btn.addEventListener("click", () => {
            const input = document.getElementById(btn.dataset.togglePassword);
            if (!input) return;
            const isHidden = input.type === "password";
            input.type = isHidden ? "text" : "password";
            btn.textContent = isHidden ? "Скрыть" : "Показать";
        });
    });

    // Форматирование тестовой карты и живое превью
    const cardInput = document.getElementById("demoCardNumber");
    const cardPreview = document.getElementById("cardPreviewNumber");
    if (cardInput && cardPreview) {
        const updateCard = () => {
            const digits = cardInput.value.replace(/\D/g, "").slice(0, 16);
            const formatted = digits.replace(/(\d{4})(?=\d)/g, "$1 ");
            cardInput.value = formatted;
            cardPreview.textContent = formatted || "0000 0000 0000 0000";
        };
        cardInput.addEventListener("input", updateCard);
        updateCard();
    }
});