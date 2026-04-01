/* ══════════════════════════════════════════
   ELECTROMART — MAIN JAVASCRIPT
══════════════════════════════════════════ */

// ── AUTO-DISMISS FLASH MESSAGES ──
document.addEventListener('DOMContentLoaded', () => {
    const flashes = document.querySelectorAll('.flash');
    flashes.forEach(flash => {
        setTimeout(() => {
            flash.style.opacity = '0';
            flash.style.transform = 'translateX(100px)';
            flash.style.transition = 'all 0.3s ease';
            setTimeout(() => flash.remove(), 300);
        }, 4000);
    });
});

// ── DROPDOWN TOGGLE ──
function toggleDropdown(btn) {
    const menu = btn.nextElementSibling;
    if (menu) {
        const isOpen = menu.style.display === 'block';
        // Close all other dropdowns
        document.querySelectorAll('.dropdown-menu').forEach(m => m.style.display = 'none');
        menu.style.display = isOpen ? 'none' : 'block';
    }
}

// Close dropdowns when clicking outside
document.addEventListener('click', (e) => {
    if (!e.target.closest('.nav-dropdown')) {
        document.querySelectorAll('.dropdown-menu').forEach(m => m.style.display = 'none');
    }
});

// ── NAVBAR SCROLL EFFECT ──
const navbar = document.querySelector('.navbar');
if (navbar) {
    window.addEventListener('scroll', () => {
        if (window.scrollY > 10) {
            navbar.style.background = 'rgba(10,10,15,0.97)';
        } else {
            navbar.style.background = 'rgba(10,10,15,0.85)';
        }
    });
}

// ── LAZY LOAD IMAGES ──
if ('IntersectionObserver' in window) {
    const imgObserver = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const img = entry.target;
                if (img.dataset.src) {
                    img.src = img.dataset.src;
                    imgObserver.unobserve(img);
                }
            }
        });
    }, { rootMargin: '100px' });

    document.querySelectorAll('img[data-src]').forEach(img => imgObserver.observe(img));
}

// ── QUANTITY HELPERS ──
function changeQty(delta) {
    const input = document.getElementById('qtyInput');
    if (!input) return;
    const val = parseInt(input.value || 1) + delta;
    input.value = Math.max(1, Math.min(parseInt(input.max || 99), val));
}

// ── FORM VALIDATION FEEDBACK ──
document.querySelectorAll('form').forEach(form => {
    form.addEventListener('submit', (e) => {
        const btn = form.querySelector('button[type=submit]');
        if (btn && !btn.disabled) {
            btn.style.opacity = '0.75';
            btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Processing...';
        }
    });
});

// ── PRODUCT IMAGE FALLBACK ──
document.querySelectorAll('img').forEach(img => {
    img.addEventListener('error', () => {
        if (!img.src.includes('placehold')) {
            img.src = 'https://placehold.co/300x300/111118/00d4ff?text=ElectroMart';
        }
    });
});

// ── PAYMENT OPTION HIGHLIGHT ──
document.querySelectorAll('.payment-option input').forEach(radio => {
    radio.addEventListener('change', () => {
        document.querySelectorAll('.payment-card').forEach(card => {
            card.style.transform = '';
        });
        if (radio.checked) {
            radio.nextElementSibling.style.transform = 'scale(1.02)';
        }
    });
});

// ── MOBILE FILTER TOGGLE ──
const filterToggle = document.getElementById('filterToggle');
const filterSidebar = document.querySelector('.filter-sidebar');
if (filterToggle && filterSidebar) {
    filterToggle.addEventListener('click', () => {
        filterSidebar.classList.toggle('open');
    });
}

// ── ANIMATE STAT NUMBERS ──
function animateCount(el, target) {
    let current = 0;
    const step = target / 40;
    const timer = setInterval(() => {
        current += step;
        if (current >= target) { current = target; clearInterval(timer); }
        el.textContent = Math.floor(current).toLocaleString();
    }, 30);
}

const statNums = document.querySelectorAll('.stat-info h3');
if (statNums.length) {
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                const el = entry.target;
                const raw = el.textContent.replace(/[^0-9]/g, '');
                if (raw) animateCount(el, parseInt(raw));
                observer.unobserve(el);
            }
        });
    });
    statNums.forEach(el => observer.observe(el));
}

console.log('⚡ ElectroMart loaded');
