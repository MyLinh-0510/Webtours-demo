
    function setBudget(value) {
    document.getElementById('budgetInput').value = value;
}

    function setTransport(value) {
    document.getElementById('transportInput').value = value;
}

    document.querySelector('form').addEventListener('submit', function(event) {
    const budget = document.getElementById('budgetInput').value;
    if (!budget) {
    alert('Vui lòng chọn ngân sách trước khi áp dụng bộ lọc!');
    event.preventDefault();
}
});
