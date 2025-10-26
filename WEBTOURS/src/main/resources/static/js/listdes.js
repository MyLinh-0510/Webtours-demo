function toggleMenu(id) {
    let menu = document.getElementById(id);
    menu.classList.toggle('hidden');
}

function toggleSubMenu(id) {
    // Ẩn tất cả submenu trước khi mở submenu được chọn
    document.querySelectorAll('.submenu').forEach(sub => {
        if (sub.id !== id) {
            sub.classList.add('hidden');
        }
    });

    // Hiển thị submenu của vùng được nhấn
    let submenu = document.getElementById(id);
    submenu.classList.toggle('hidden');
}
function currentSlide(n) {
    slideIndex = n;
    showSlides();
}