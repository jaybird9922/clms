// Portions of this file were generated with Claude (Anthropic), an AI assistant. See README.md.
// Point of sale: running total and the on-screen signature pad (SRS 6.6.2).
(function () {
    var picks = document.querySelectorAll('.pick');
    var total = document.getElementById('total');
    function updateTotal() {
        var sum = 0;
        picks.forEach(function (c) { if (c.checked) sum += parseFloat(c.dataset.price); });
        total.textContent = '$' + sum.toFixed(2);
    }
    picks.forEach(function (c) { c.addEventListener('change', updateTotal); });

    var canvas = document.getElementById('sig');
    var hidden = document.getElementById('signature');
    if (!canvas) return;
    var ctx = canvas.getContext('2d');
    var drawing = false, signed = false;
    function fit() {
        canvas.width = canvas.clientWidth;
        canvas.height = canvas.clientHeight;
        ctx.lineWidth = 2;
        ctx.lineCap = 'round';
        ctx.strokeStyle = '#1e2b27';
    }
    fit();
    function pos(e) {
        var r = canvas.getBoundingClientRect();
        return [e.clientX - r.left, e.clientY - r.top];
    }
    canvas.addEventListener('pointerdown', function (e) {
        drawing = true; signed = true;
        var p = pos(e); ctx.beginPath(); ctx.moveTo(p[0], p[1]);
        canvas.setPointerCapture(e.pointerId);
    });
    canvas.addEventListener('pointermove', function (e) {
        if (!drawing) return;
        var p = pos(e); ctx.lineTo(p[0], p[1]); ctx.stroke();
    });
    canvas.addEventListener('pointerup', function () { drawing = false; });
    document.getElementById('clearSig').addEventListener('click', function () {
        ctx.clearRect(0, 0, canvas.width, canvas.height); signed = false; hidden.value = '';
    });
    document.getElementById('posForm').addEventListener('submit', function () {
        hidden.value = signed ? canvas.toDataURL('image/png') : '';
    });
})();
