const productFields = 'id name price quantity description categoryId images { imageUrl primary }';
const categoryFields = 'categoryId categoryName icon';
const pageFields = 'page size totalPages totalItems';

export async function graphqlRequest(url, query, variables = {}, signal) {
    const response = await fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json', Accept: 'application/graphql-response+json, application/json' },
        body: JSON.stringify({ query, variables }),
        signal
    });
    const result = await response.json().catch(() => null);
    if (result?.errors?.length) {
        throw new Error(result.errors[0].message || 'Không thể xử lý yêu cầu GraphQL.');
    }
    if (!response.ok || !result?.data) {
        throw new Error(`Yêu cầu GraphQL thất bại (HTTP ${response.status}).`);
    }
    return result.data;
}

export async function categoryOptions(url) {
    const data = await graphqlRequest(url, `query CategoryOptions { categoryOptions { ${categoryFields} } }`);
    return data.categoryOptions;
}

export function graphqlCatalog(url, isProduct) {
    const field = isProduct ? productFields : categoryFields;
    const entity = isProduct ? 'product' : 'category';
    const plural = isProduct ? 'products' : 'categories';
    const type = isProduct ? 'Product' : 'Category';

    return {
        list: async (page, keyword) => {
            const data = await graphqlRequest(url, `
                query CatalogPage($page: Int!, $keyword: String) {
                    ${plural}(page: $page, keyword: $keyword) { ${pageFields} items { ${field} } }
                }`, { page, keyword });
            return data[plural];
        },
        get: async id => {
            const data = await graphqlRequest(url, `query CatalogItem($id: ID!) { ${entity}(id: $id) { ${field} } }`, { id });
            return data[entity];
        },
        save: async (id, form) => {
            const input = isProduct ? {
                name: form.get('name'), price: form.get('price'), quantity: Number(form.get('quantity')),
                description: form.get('description'), categoryId: form.get('categoryId') || null
            } : { categoryName: form.get('categoryName') };
            const creating = id === null;
            const operation = (creating ? 'create' : 'update') + type;
            await graphqlRequest(url, creating
                ? `mutation CreateItem($input: ${type}Input!) { ${operation}(input: $input) { ${field} } }`
                : `mutation UpdateItem($id: ID!, $input: ${type}Input!) { ${operation}(id: $id, input: $input) { ${field} } }`,
            creating ? { input } : { id, input });
            return creating ? 'Thêm thành công' : 'Cập nhật thành công';
        },
        remove: async id => {
            await graphqlRequest(url, `mutation DeleteItem($id: ID!) { delete${type}(id: $id) }`, { id });
            return 'Xóa thành công';
        }
    };
}
