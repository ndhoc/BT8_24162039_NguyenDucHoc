import { categoryOptions, graphqlCatalog } from './graphql-client.js';

(() => {
    const catalog = document.getElementById('catalog');
    const { productUrl, categoryUrl, imageUrl, graphqlUrl } = catalog.dataset;
    const isProduct = catalog.dataset.products === 'true';
    const graph = catalog.dataset.graphql === 'true' ? graphqlCatalog(graphqlUrl, isProduct) : null;
    const paginated = isProduct || graph !== null;
    const singular = isProduct ? 'sản phẩm' : 'danh mục';
    const editor = document.getElementById('catalog-editor');
    const controls = document.getElementById('catalog-controls');
    const name = document.getElementById('catalog-name');
    const categorySelect = document.getElementById('catalog-category');
    const cancel = document.getElementById('editor-cancel');
    const title = document.getElementById('editor-title');
    const rows = document.getElementById('catalog-rows');
    const status = document.getElementById('catalog-status');
    const empty = document.getElementById('catalog-empty');
    const search = document.getElementById('catalog-search');
    const previous = document.getElementById('previous-page');
    const next = document.getElementById('next-page');
    const formatPrice = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 2 });
    const categoryNames = new Map();
    let editingId = null;
    let page = 0;
    let keyword = '';

    async function request(url, method = 'GET', body) {
        const response = await fetch(url, { method, body, headers: { Accept: 'application/json' } });
        if (response.status === 413) {
            throw new Error('Ảnh tối đa 5 MB mỗi tệp và tổng dung lượng mỗi lần gửi tối đa 10 MB.');
        }
        const json = await response.json().catch(() => null);
        if (!response.ok || !json?.status) {
            const message = typeof json?.message === 'string' ? json.message : json?.detail;
            throw new Error(message || `Yêu cầu thất bại (HTTP ${response.status}).`);
        }
        return json;
    }

    function notify(message, style = 'muted') {
        status.textContent = message;
        status.className = `my-2 text-${style}`;
    }

    async function run(action) {
        controls.disabled = true;
        catalog.setAttribute('aria-busy', 'true');
        notify('Đang xử lý…');
        try {
            notify(await action() || '', 'success');
        } catch (error) {
            notify(error instanceof TypeError ? 'Không thể kết nối. Vui lòng thử lại.' : error.message, 'danger');
        } finally {
            catalog.removeAttribute('aria-busy');
            controls.disabled = false;
        }
    }

    function productListUrl(page, keyword) {
        return `${productUrl}?${new URLSearchParams({ keyword, page, size: 10 })}`;
    }

    async function loadPage(page, keyword) {
        return graph ? graph.list(page, keyword) : (await request(productListUrl(page, keyword))).body;
    }

    async function loadList(requestedPage = page, requestedKeyword = keyword) {
        if (!paginated) {
            render((await request(categoryUrl)).body);
            return;
        }
        let result = await loadPage(requestedPage, requestedKeyword);
        if (result.page > 0 && result.page >= result.totalPages) {
            const lastPage = Math.max(0, result.totalPages - 1);
            result = await loadPage(lastPage, requestedKeyword);
        }
        page = result.page;
        keyword = requestedKeyword;
        previous.disabled = page === 0;
        next.disabled = page + 1 >= result.totalPages;
        document.getElementById('page-summary').textContent = result.totalItems
            ? `Trang ${page + 1}/${result.totalPages} (${result.totalItems} ${singular})`
            : '';
        render(result.items);
    }

    async function loadCategoryOptions() {
        const options = graph ? await categoryOptions(graphqlUrl) : (await request(categoryUrl)).body;
        categoryNames.clear();
        categorySelect.replaceChildren(new Option('Chưa phân loại', ''));
        for (const category of options) {
            categoryNames.set(category.categoryId, category.categoryName);
            categorySelect.add(new Option(category.categoryName, category.categoryId));
        }
    }

    function render(items) {
        const fragment = document.createDocumentFragment();
        for (const item of items) {
            const id = isProduct ? item.id : item.categoryId;
            const label = isProduct ? item.name : item.categoryName;
            const filename = isProduct ? item.images.find(image => image.primary)?.imageUrl : item.icon;
            const row = document.createElement('tr');
            const imageCell = row.insertCell();
            if (filename) {
                const image = document.createElement('img');
                image.src = imageUrl + encodeURIComponent(filename);
                image.alt = `Ảnh ${label}`;
                image.loading = 'lazy';
                image.width = 72;
                image.height = 72;
                image.className = 'product-image';
                imageCell.append(image);
            } else {
                imageCell.textContent = '—';
            }
            row.insertCell().textContent = label;
            if (isProduct) {
                row.insertCell().textContent = categoryNames.get(item.categoryId) ?? 'Chưa phân loại';
                row.insertCell().textContent = `${formatPrice.format(item.price)} ₫`;
                row.insertCell().textContent = item.quantity;
            }
            const actions = document.createElement('div');
            actions.className = 'd-flex flex-wrap gap-2';
            actions.append(
                actionButton('Sửa', label, 'primary', () => run(() => edit(id))),
                actionButton('Xóa', label, 'danger', () => {
                    if (window.confirm(`Xóa ${singular} “${label}”?`)) {
                        run(() => remove(id));
                    }
                })
            );
            row.insertCell().append(actions);
            fragment.append(row);
        }
        rows.replaceChildren(fragment);
        empty.hidden = items.length > 0;
        empty.textContent = items.length > 0 ? '' : `Chưa có ${singular} nào.`;
    }

    function actionButton(text, label, style, onClick) {
        const button = document.createElement('button');
        button.className = `btn btn-outline-${style} btn-sm`;
        button.type = 'button';
        button.textContent = text;
        button.setAttribute('aria-label', `${text} ${label}`);
        button.addEventListener('click', onClick);
        return button;
    }

    async function edit(id) {
        const url = isProduct ? `${productUrl}/${id}` : `${categoryUrl}/getCategory?id=${encodeURIComponent(id)}`;
        const item = graph ? await graph.get(id) : (await request(url, isProduct ? 'GET' : 'POST')).body;
        if (isProduct && item.categoryId && !categoryNames.has(item.categoryId)) {
            await loadCategoryOptions();
        }
        editor.reset();
        editingId = id;
        name.value = isProduct ? item.name : item.categoryName;
        if (isProduct) {
            editor.elements.price.value = item.price;
            editor.elements.quantity.value = item.quantity;
            editor.elements.description.value = item.description ?? '';
            categorySelect.value = item.categoryId ?? '';
        }
        title.textContent = `Sửa ${singular}`;
        cancel.hidden = false;
        requestAnimationFrame(() => name.focus());
    }

    function resetEditor() {
        editingId = null;
        editor.reset();
        title.textContent = `Thêm ${singular}`;
        cancel.hidden = true;
    }

    async function remove(id) {
        const url = isProduct ? `${productUrl}/${id}` : `${categoryUrl}/deleteCategory?categoryId=${encodeURIComponent(id)}`;
        const message = graph ? await graph.remove(id) : (await request(url, 'DELETE')).message;
        if (editingId === id) {
            resetEditor();
        }
        return refreshAfterMutation(message);
    }

    async function refreshAfterMutation(message, requestedPage = page, requestedKeyword = keyword) {
        try {
            await loadList(requestedPage, requestedKeyword);
            return message;
        } catch {
            throw new Error(`${message}. Tải lại trang để cập nhật danh sách.`);
        }
    }

    editor.addEventListener('submit', event => {
        event.preventDefault();
        const form = new FormData(editor);
        const uploadField = isProduct ? 'imageFiles' : 'icon';
        if (!graph && !editor.elements[uploadField].files.length) {
            form.delete(uploadField);
        }
        const creating = editingId === null;
        const url = isProduct
            ? (creating ? productUrl : `${productUrl}/${editingId}`)
            : (creating ? `${categoryUrl}/addCategory` : `${categoryUrl}/updateCategory?categoryId=${encodeURIComponent(editingId)}`);
        run(async () => {
            const message = graph ? await graph.save(editingId, form)
                : (await request(url, creating ? 'POST' : 'PUT', form)).message;
            resetEditor();
            if (paginated && creating) {
                const result = await refreshAfterMutation(message, 0, '');
                search.reset();
                return result;
            }
            return refreshAfterMutation(message);
        });
    });

    cancel.addEventListener('click', () => {
        resetEditor();
        name.focus();
    });

    if (paginated) {
        search.addEventListener('submit', event => {
            event.preventDefault();
            run(() => loadList(0, search.elements.keyword.value.trim()));
        });
        previous.addEventListener('click', () => run(() => loadList(page - 1)));
        next.addEventListener('click', () => run(() => loadList(page + 1)));
    }

    run(async () => {
        if (isProduct) {
            await loadCategoryOptions();
        }
        await loadList();
    });
})();
