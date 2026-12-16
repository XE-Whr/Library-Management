import request from "./request";

// 分页查询图书：GET /api/books?page=1&size=10&title=&category=
export function listBooks(params) {
  return request.get("/books", {
    params: {
      page: params.page,
      size: params.pageSize,
      title: params.title,
      category: params.category,
    },
  });
}

// 新增图书：POST /api/books
export function createBook(data) {
  return request.post("/books", data);
}

// 修改图书：PUT /api/books/{id}
// 注意必须用反引号 ` 才能把 ${id} 替换成真实值，单引号会变成字面量 "/books/${id}"
export function updateBook(id, data) {
  return request.put(`/books/${id}`, data);
}

// 删除图书：DELETE /api/books/{id}
export function deleteBook(id) {
  return request.delete(`/books/${id}`);
}
