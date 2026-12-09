# GraphQL API + Ajax + Thymeleaf – CRUD Product & Category

Bài tập cá nhân môn Lập trình Web (ThS. Nguyễn Hữu Trung, HCMUTE).
API viết bằng **GraphQL** (Spring for GraphQL); mọi trang Thymeleaf lấy dữ liệu qua **jQuery Ajax → `/graphql`**
(controller Thymeleaf chỉ trả view).

| # | Chức năng | Trang |
|---|---|---|
| F1 | Tất cả product, giá tăng dần | `/` |
| F2 | Lọc product theo category (giá tăng dần) | `/` (sidebar) |
| F3 | CRUD + tìm theo tên + phân trang Category | `/admin/categories` |
| F4 | CRUD + tìm theo tên + phân trang Product (dropdown category) | `/admin/products` |

## Công nghệ
Spring Boot 4.2 (Java 17+), Spring for GraphQL, Spring Data JPA, Thymeleaf, Lombok, SQL Server;
Bootstrap 5.3 + jQuery 3.7 (CDN). Test dùng H2 in-memory.

## Cách chạy
1. Tạo database `TaskDB` trên SQL Server (bảng do `ddl-auto=update` tự tạo).
2. Đặt biến môi trường (không hard-code mật khẩu):
   ```powershell
   $env:DB_USERNAME="sa"; $env:DB_PASSWORD="<mật khẩu>"
   .\mvnw.cmd spring-boot:run
   ```
3. Mở:
   - Home: http://localhost:8080/
   - Admin: http://localhost:8080/admin/categories, http://localhost:8080/admin/products
   - GraphiQL: http://localhost:8080/graphiql

Lần chạy đầu `DataSeeder` thêm 3 category + 12 product (chỉ khi DB trống).

Chạy test (không cần SQL Server): `.\mvnw.cmd test`

## Cấu trúc
```
src/main/java/vn/edu/hcmute/task/
  config/DataSeeder            seed dữ liệu
  entity/                      Category, Product (map 1 chiều Product -> Category)
  repository/                  CategoryRepository, ProductRepository
  service/ + service/impl/     nghiệp vụ + validate
  dto/                         CategoryInput, ProductInput
  graphql/                     CategoryGraphQLController, ProductGraphQLController, GraphQLExceptionResolver
  controller/                  HomeController, AdminController (chỉ return view)
src/main/resources/
  graphql/schema.graphqls
  templates/                   layout.html, home.html, admin/{categories,products}.html
  static/js/                   graphql.js (gql, showError, debounce, renderPagination), home.js, admin-*.js
```

## Quy tắc nghiệp vụ & xử lý lỗi
- Tên category/product không rỗng, tối đa 255 ký tự; tên category **không trùng** (không phân biệt hoa/thường).
- `price >= 0`, `quantity >= 0`, `categoryId` phải tồn tại.
- **Xóa category còn product bị chặn** (không cascade, tránh mất dữ liệu) → xóa/chuyển product trước.
- Lỗi trả trong `errors[].message` (HTTP 200), JS hiện bằng Bootstrap alert; lỗi không lường trước trả `INTERNAL_ERROR` (không lộ stacktrace).
- Ajax luôn truyền tham số qua `variables`; chuỗi render bằng `.text()` → chống XSS.
- Ảnh lưu dạng URL (String). Upload file (`POST /api/upload`) không làm (không bắt buộc).

## Query / Mutation mẫu (dán vào GraphiQL)
```graphql
# F1
{ productsSortedByPrice { id title price category { categoryName } } }

# F2  — variables: {"id": "1"}
query($id: ID!) { productsByCategory(categoryId: $id) { id title price } }

# Danh sách category + product lồng nhau
{ categories { id categoryName products { title price } } }

# F3: tìm + phân trang
{ searchCategories(keyword: "o", page: 0, size: 5) { content { id categoryName images } totalElements totalPages number size } }
{ categoryById(id: "1") { id categoryName } }

# F4: tìm + phân trang
{ searchProducts(keyword: "pro", page: 0, size: 5) { content { id title price quantity category { id categoryName } } totalElements totalPages number size } }
{ productById(id: "1") { id title description price quantity images category { categoryName } } }

# Category CRUD
mutation { createCategory(input: { categoryName: "Đồng hồ" }) { id categoryName } }
mutation { updateCategory(id: "4", input: { categoryName: "Smartwatch", images: "https://..." }) { id categoryName } }
mutation { deleteCategory(id: "4") }

# Product CRUD
mutation { createProduct(input: { title: "Apple Watch", price: 9990000, quantity: 5, categoryId: "1" }) { id title category { categoryName } } }
mutation { updateProduct(id: "13", input: { title: "Apple Watch S10", price: 10490000, quantity: 3, categoryId: "1" }) { id price } }
mutation { deleteProduct(id: "13") }

# Ca lỗi (trả errors[].message)
mutation { createCategory(input: { categoryName: "laptop" }) { id } }                      # Tên category 'laptop' đã tồn tại
mutation { deleteCategory(id: "1") }                                                      # Không thể xóa: category đang có product
mutation { createProduct(input: { title: "X", price: -1, categoryId: "1" }) { id } }     # Giá phải >= 0
mutation { createProduct(input: { title: "X", price: 1, categoryId: "999" }) { id } }    # Category id=999 không tồn tại
{ productById(id: "abc") { id } }                                                         # Giá trị không hợp lệ cho tham số: id
```
> ID thực tế phụ thuộc dữ liệu trong DB; xem bằng query danh sách trước.

## Kiểm thử tự động (`src/test`)
- `GraphQLApiTests` – sort giá, lọc theo category, phân trang (chặn page âm/size lớn), CRUD, validate, chặn xóa category, ID sai, chuỗi HTML.
- `PageTests` – chạy server thật: các trang trả 200, không render dữ liệu server-side, JS tải được, `POST /graphql` qua HTTP.
