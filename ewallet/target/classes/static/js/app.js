// Auto-hide alerts after 4 seconds
document.addEventListener('DOMContentLoaded', () => {
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(a => {
        setTimeout(() => {
            a.style.transition = 'opacity 0.5s';
            a.style.opacity = '0';
            setTimeout(() => a.remove(), 500);
        }, 4000);
    });

    // Amount input formatting hint
    const amountInputs = document.querySelectorAll('input[name="amount"]');
    amountInputs.forEach(inp => {
        inp.addEventListener('input', () => {
            if (parseFloat(inp.value) < 0) inp.value = '';
        });
    });

    // Mark active nav link
    const links = document.querySelectorAll('.nav-link');
    links.forEach(link => {
        if (link.href && window.location.pathname.startsWith(new URL(link.href).pathname)) {
            link.classList.add('active');
        }
    });
});

// Confirm before form submit for send money
function confirmSend(amount, recipient) {
    return confirm(`Send ₹${amount} to ${recipient}?`);
}
