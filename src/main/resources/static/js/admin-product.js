const PAGE_SIZE = 5;
const state = { page: 0, keyword: "" };
let modal;

function loadPage(page = state.page) {
  gql(`query($kw: String, $page: Int, $size: Int) {
         searchProducts(keyword: $kw, page: $page, size: $size) {
           content { id title price quantity images category { categoryName } }
           totalElements totalPages number size } }`,
      { kw: state.keyword, page, size: PAGE_SIZE })
    .then(({ searchProducts: p }) => {
      // Trang hiện tại trống (vd. vừa xóa bản ghi cuối) -> lùi về trang cuối còn dữ liệu.
      if (!p.content.length && page > 0) return loadPage(Math.max(p.totalPages - 1, 0));
      state.page = p.number;
      renderTable(p.content);
      $("#pageInfo").text(`Tổng ${p.totalElements} product`);
      renderPagination("#pagination", p, loadPage);
    })
    .catch(err => showError(err));
}

function renderTable(rows) {
  const tbody = $("#tableBody").empty();
  if (!rows.length) {
    tbody.append($("<tr>").append($('<td colspan="7" class="text-center text-muted">').text("Không có dữ liệu")));
    return;
  }
  rows.forEach(p => {
    const img = $('<img style="width:60px;height:40px;object-fit:cover">').attr("src", p.images || PLACEHOLDER_IMG).attr("alt", "");
    const actions = $("<td>").append(
      $('<button type="button" class="btn btn-sm btn-warning me-1 btn-edit">').text("Sửa").data("id", p.id),
      $('<button type="button" class="btn btn-sm btn-danger btn-delete">').text("Xóa").data("id", p.id).data("name", p.title));
    tbody.append($("<tr>").append(
      $("<td>").text(p.id), $("<td>").append(img), $("<td>").text(p.title),
      $('<td class="text-end">').text(formatVnd(p.price)), $('<td class="text-end">').text(p.quantity ?? ""),
      $("<td>").text(p.category ? p.category.categoryName : ""), actions));
  });
}

// Nạp dropdown category mới nhất mỗi lần mở modal, rồi điền form.
function openModal(product) {
  gql("{ categories { id categoryName } }").then(({ categories }) => {
    const select = $("#categorySelect").empty().append($('<option value="">').text("-- Chọn category --"));
    categories.forEach(c => select.append($("<option>").val(c.id).text(c.categoryName)));

    $("#formAlerts").empty();
    $("#productForm").removeClass("was-validated");
    $("#modalTitle").text(product ? "Sửa product" : "Thêm product");
    $("#productId").val(product ? product.id : "");
    $("#title").val(product ? product.title : "");
    $("#price").val(product ? product.price : "");
    $("#quantity").val(product && product.quantity != null ? product.quantity : "");
    $("#images").val(product ? product.images || "" : "");
    $("#description").val(product ? product.description || "" : "");
    select.val(product && product.category ? product.category.id : "");
    modal.show();
  }).catch(err => showError(err));
}

function save(e) {
  e.preventDefault();
  const form = $("#productForm");
  $("#title").val($("#title").val().trim());
  if (!form[0].checkValidity()) { form.addClass("was-validated"); return; }

  const id = $("#productId").val();
  const quantity = $("#quantity").val();
  const input = {
    title: $("#title").val(),
    description: $("#description").val().trim() || null,
    price: Number($("#price").val()),
    quantity: quantity === "" ? null : Number(quantity),
    images: $("#images").val().trim() || null,
    categoryId: $("#categorySelect").val()
  };
  const request = id
    ? gql("mutation($id: ID!, $input: ProductInput!) { updateProduct(id: $id, input: $input) { id } }", { id, input })
    : gql("mutation($input: ProductInput!) { createProduct(input: $input) { id } }", { input });

  $("#btnSave").prop("disabled", true);
  request.then(() => {
    modal.hide();
    showAlert(id ? "Đã cập nhật product" : "Đã thêm product");
    loadPage();
  }).catch(err => showError(err, "#formAlerts"))
    .always(() => $("#btnSave").prop("disabled", false));
}

$(function () {
  modal = new bootstrap.Modal("#productModal");

  $("#searchInput").on("input", debounce(function () {
    state.keyword = $(this).val().trim();
    loadPage(0);
  }, 300));

  $("#btnAdd").on("click", () => openModal(null));
  $("#productForm").on("submit", save);

  $("#tableBody").on("click", ".btn-edit", function () {
    gql(`query($id: ID!) { productById(id: $id) {
           id title description price quantity images category { id } } }`, { id: $(this).data("id") })
      .then(d => d.productById ? openModal(d.productById) : showError([{ message: "Product không còn tồn tại" }]))
      .catch(err => showError(err));
  });

  $("#tableBody").on("click", ".btn-delete", function () {
    if (!confirm(`Xóa product "${$(this).data("name")}"?`)) return;
    gql("mutation($id: ID!) { deleteProduct(id: $id) }", { id: $(this).data("id") })
      .then(() => { showAlert("Đã xóa product"); loadPage(); })
      .catch(err => showError(err));
  });

  loadPage(0);
});
