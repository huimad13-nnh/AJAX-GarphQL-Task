// Gọi /graphql; luôn truyền tham số qua variables.
function gql(query, variables = {}) {
  return $.ajax({ url: "/graphql", type: "POST", contentType: "application/json",
                  data: JSON.stringify({ query, variables }) })
    .then(res => { if (res.errors) throw res.errors; return res.data; });
}

// Hiện lỗi GraphQL (errors[]) hoặc lỗi HTTP bằng Bootstrap alert; dùng .text() để chống XSS.
function showError(err, container = "#alerts") {
  const msg = Array.isArray(err) && err[0] ? err[0].message
            : (err && err.responseJSON && err.responseJSON.errors) ? err.responseJSON.errors[0].message
            : "Không kết nối được server";
  showAlert(msg, "danger", container);
}

function showAlert(msg, type = "success", container = "#alerts") {
  const alert = $('<div class="alert alert-dismissible fade show" role="alert">').addClass("alert-" + type)
    .text(msg)
    .append('<button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Đóng"></button>');
  $(container).append(alert);
  setTimeout(() => bootstrap.Alert.getOrCreateInstance(alert[0]).close(), 5000);
}

function debounce(fn, ms) {
  let timer;
  return function (...args) {
    clearTimeout(timer);
    timer = setTimeout(() => fn.apply(this, args), ms);
  };
}

// Render phân trang Bootstrap; onPage(pageIndex) khi click. page bắt đầu từ 0.
// shortcut: hiện mọi số trang, đổi sang cửa sổ ±2 trang nếu dữ liệu có hàng chục trang.
function renderPagination(container, page, onPage) {
  const ul = $(container).empty();
  if (page.totalPages <= 1) return;
  const item = (label, target, disabled, active) => $('<li class="page-item">')
    .toggleClass("disabled", disabled).toggleClass("active", active)
    .append($('<button type="button" class="page-link">').text(label)
      .on("click", () => { if (!disabled && !active) onPage(target); }));
  ul.append(item("«", page.number - 1, page.number === 0, false));
  for (let i = 0; i < page.totalPages; i++) ul.append(item(i + 1, i, false, i === page.number));
  ul.append(item("»", page.number + 1, page.number >= page.totalPages - 1, false));
}

const formatVnd = new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND" }).format;
const PLACEHOLDER_IMG = "data:image/svg+xml;charset=UTF-8," + encodeURIComponent(
  '<svg xmlns="http://www.w3.org/2000/svg" width="300" height="200"><rect width="100%" height="100%" fill="#dee2e6"/>' +
  '<text x="50%" y="50%" fill="#6c757d" font-family="sans-serif" font-size="20" text-anchor="middle" dy=".3em">No image</text></svg>');
