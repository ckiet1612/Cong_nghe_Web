(function () {
    var ctx = document.body.dataset.ctx || '';
    var toastTimer = null;

    function showToast(message, isError) {
        var toast = document.getElementById('toast');
        if (!toast) {
            return;
        }
        toast.textContent = message;
        toast.classList.toggle('error', !!isError);
        toast.classList.add('show');
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function () {
            toast.classList.remove('show');
        }, 3000);
    }

    function escapeHtml(text) {
        return String(text == null ? '' : text)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function postForm(form) {
        return fetch(form.getAttribute('action'), {
            method: 'POST',
            headers: {
                'X-Requested-With': 'XMLHttpRequest',
                'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'
            },
            body: new URLSearchParams(new FormData(form)),
            credentials: 'same-origin'
        }).then(function (res) {
            if (res.status === 401) {
                window.location.href = ctx + '/login';
                return null;
            }
            return res.json();
        });
    }

    function isAddToCartForm(form) {
        var url = form.getAttribute('action') || '';
        return url.endsWith('/user/cart') && form.querySelector('input[name=action][value=add]');
    }

    function updateCartCount(count) {
        var badge = document.getElementById('cartCount');
        if (!badge || count === undefined) {
            return;
        }
        badge.textContent = count;
        badge.classList.remove('bump');
        void badge.offsetWidth;
        badge.classList.add('bump');
    }

    function handleAddToCart(form) {
        postForm(form).then(function (data) {
            if (!data) {
                return;
            }
            showToast(data.message, !data.ok);
            if (data.ok) {
                updateCartCount(data.count);
            }
        }).catch(function () {
            showToast('Có lỗi xảy ra, vui lòng thử lại.', true);
        });
    }

    function handleWishlist(form) {
        var button = form.querySelector('button');
        postForm(form).then(function (data) {
            if (!data) {
                return;
            }
            if (data.ok) {
                button.classList.toggle('active', data.active);
                var textOn = button.dataset.textOn || '♥';
                var textOff = button.dataset.textOff || '♡';
                if (button.classList.contains('heart-btn') || button.dataset.textOn || button.dataset.textOff) {
                    button.textContent = data.active ? textOn : textOff;
                }
            }
            showToast(data.message, !data.ok);
        }).catch(function () {
            showToast('Có lỗi xảy ra, vui lòng thử lại.', true);
        });
    }

    document.addEventListener('submit', function (e) {
        var form = e.target;
        if (form.tagName !== 'FORM') {
            return;
        }
        if (form.dataset.confirm && !confirm(form.dataset.confirm)) {
            e.preventDefault();
            return;
        }
        if (form.classList.contains('js-wishlist')) {
            e.preventDefault();
            handleWishlist(form);
        } else if (isAddToCartForm(form)) {
            e.preventDefault();
            handleAddToCart(form);
        }
    });

    var input = document.getElementById('searchInput');
    var box = document.getElementById('suggestBox');
    var searchTimer = null;
    var activeIndex = -1;
    var latestQuery = '';

    function closeSuggest() {
        if (box) {
            box.classList.remove('show');
            box.innerHTML = '';
        }
        activeIndex = -1;
    }

    function renderSuggest(items, q) {
        var html = '';
        if (items.length === 0) {
            html = '<div class="suggest-empty">Không tìm thấy sản phẩm</div>';
        } else {
            items.forEach(function (p) {
                html += '<a class="suggest-item" href="' + ctx + '/product?id=' + p.id + '">'
                    + '<img src="' + escapeHtml(p.image) + '" alt="">'
                    + '<div><div class="s-name">' + escapeHtml(p.name) + '</div>'
                    + '<div class="s-price">' + Number(p.price).toLocaleString('vi-VN') + '₫</div></div></a>';
            });
            html += '<a class="suggest-all" href="' + ctx + '/search?q=' + encodeURIComponent(q) + '">Xem tất cả kết quả</a>';
        }
        box.innerHTML = html;
        box.classList.add('show');
        activeIndex = -1;
    }

    function fetchSuggest(q) {
        latestQuery = q;
        fetch(ctx + '/api/suggest?q=' + encodeURIComponent(q), {
            headers: { 'X-Requested-With': 'XMLHttpRequest' },
            credentials: 'same-origin'
        }).then(function (res) {
            return res.json();
        }).then(function (items) {
            if (latestQuery === q) {
                renderSuggest(items, q);
            }
        }).catch(function () {
            closeSuggest();
        });
    }

    function moveActive(step) {
        var items = box.querySelectorAll('.suggest-item');
        if (items.length === 0) {
            return;
        }
        if (activeIndex >= 0) {
            items[activeIndex].classList.remove('active');
        }
        activeIndex = (activeIndex + step + items.length) % items.length;
        items[activeIndex].classList.add('active');
    }

    if (input && box) {
        input.addEventListener('input', function () {
            clearTimeout(searchTimer);
            var q = input.value.trim();
            if (q.length < 2) {
                latestQuery = '';
                closeSuggest();
                return;
            }
            searchTimer = setTimeout(function () {
                fetchSuggest(q);
            }, 250);
        });

        input.addEventListener('keydown', function (e) {
            if (!box.classList.contains('show')) {
                return;
            }
            if (e.key === 'ArrowDown') {
                e.preventDefault();
                moveActive(1);
            } else if (e.key === 'ArrowUp') {
                e.preventDefault();
                moveActive(-1);
            } else if (e.key === 'Enter' && activeIndex >= 0) {
                e.preventDefault();
                window.location.href = box.querySelectorAll('.suggest-item')[activeIndex].href;
            } else if (e.key === 'Escape') {
                closeSuggest();
            }
        });

        document.addEventListener('click', function (e) {
            if (!box.contains(e.target) && e.target !== input) {
                closeSuggest();
            }
        });
    }

    window.showToast = showToast;
})();
