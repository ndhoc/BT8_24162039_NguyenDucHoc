import { categoryOptions, graphqlRequest } from './graphql-client.js';

const home = document.getElementById('home-catalog');
const url = home.dataset.graphqlUrl;
const category = document.getElementById('home-category');
const rows = document.getElementById('home-products');
const status = document.getElementById('home-catalog-status');
const retry = document.getElementById('home-retry');
const prices = new Intl.NumberFormat('vi-VN', { maximumFractionDigits: 2 });
const names = new Map();
const fields = 'id name price quantity categoryId';
let currentRequest;
let categoriesLoaded = false;

async function loadProducts() {
    currentRequest?.abort();
    const request = new AbortController();
    currentRequest = request;
    const categoryId = category.value;
    retry.hidden = true;
    status.textContent = 'Đang tải sản phẩm…';
    rows.replaceChildren();

    try {
        const data = await (categoryId
            ? graphqlRequest(url, `query CategoryProducts($id: ID!) {
                products: productsByCategory(categoryId: $id) { ${fields} }
              }`, { id: categoryId }, request.signal)
            : graphqlRequest(url, `query ProductsByPrice { products: productsByPrice { ${fields} } }`, {}, request.signal));
        if (request.signal.aborted) {
            return;
        }
        const fragment = document.createDocumentFragment();
        for (const item of data.products) {
            const row = document.createElement('tr');
            row.insertCell().textContent = item.name;
            row.insertCell().textContent = names.get(item.categoryId) ?? 'Chưa phân loại';
            row.insertCell().textContent = `${prices.format(item.price)} ₫`;
            row.insertCell().textContent = item.quantity;
            fragment.append(row);
        }
        rows.replaceChildren(fragment);
        status.textContent = data.products.length
            ? `${data.products.length} sản phẩm`
            : 'Không có sản phẩm trong danh mục này.';
    } catch (error) {
        if (!request.signal.aborted) {
            status.textContent = error instanceof TypeError ? 'Không thể kết nối để tải sản phẩm.' : error.message;
            retry.hidden = false;
        }
    }
}

async function start() {
    if (!categoriesLoaded) {
        category.disabled = true;
        retry.hidden = true;
        status.textContent = 'Đang tải danh mục…';
        try {
            for (const item of await categoryOptions(url)) {
                names.set(item.categoryId, item.categoryName);
                category.add(new Option(item.categoryName, item.categoryId));
            }
            categoriesLoaded = true;
            category.disabled = false;
        } catch {
            status.textContent = 'Không thể tải danh mục. Vui lòng thử lại.';
            retry.hidden = false;
            return;
        }
    }
    await loadProducts();
}

category.addEventListener('change', loadProducts);
retry.addEventListener('click', start);
start();
