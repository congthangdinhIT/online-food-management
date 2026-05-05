function initCountdown() {
        const timers = document.querySelectorAll('.countdown-timer');

        timers.forEach(timer => {
            const expireStr = timer.getAttribute('data-expire');
            if (!expireStr) return;

            const expireTime = new Date(expireStr).getTime();
            const orderId = timer.id.split('-')[1];
            const msgElement = document.getElementById('msg-' + orderId);

            const interval = setInterval(() => {
                const now = new Date().getTime();
                const diff = expireTime - now;

                if (diff <= 0) {
                    clearInterval(interval);
                    timer.innerText = "00:00";
                    timer.style.color = "#94a3b8"; // Đổi sang màu xám khi hết giờ

                    // HIỆN DÒNG TEXT KHI ĐẾM XONG
                    if (msgElement) {
                        msgElement.classList.remove('hidden');
                    }
                    return;
                }

                const mins = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
                const secs = Math.floor((diff % (1000 * 60)) / 1000);

                timer.innerText = (mins < 10 ? "0" + mins : mins) + ":" + (secs < 10 ? "0" + secs : secs);
            }, 1000);
        });
}

// Chạy script sau khi trang web load xong
document.addEventListener('DOMContentLoaded', initCountdown);