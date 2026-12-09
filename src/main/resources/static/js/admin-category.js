const PAGE_SIZE = 5;
const state = { page: 0, keyword: "" };
let modal;

function loadPage(page = state.page) {
  gql(`query($kw: String, $page: Int, $size: Int) {
         searchCategories(keyword: $kw, page: $page, size: $size) {
           content { id categoryName images } totalElements totalPages number size } }`,
      { kw: state.keyword, page, size: PAGE_SIZE })
    .then(({ searchCategories: p }) => {
      // Trang hiện tại trống (vd. vừa xóa bản ghi cuối) -> lùi về trang cuối còn dữ liệu.
      if (!p.content.length && page > 0) return loadPage(Math.max(p.totalPages - 1, 0));
      state.page = p.number;
      renderTable(p.content);
      $("#pageInfo").text(`Tổng ${p.totalElements} category`);
      renderPagination("#pagination", p, loadPage);
    })
    .catch(err => showError(err));
}

function renderTable(rows) {
  const tbody = $("#tableBody").empty();
  if (!rows.length) {
    tbody.append($("<tr>").append($('<td colspan="4" class="text-center text-muted">').text("Không có dữ liệu")));
    return;
  }
  rows.forEach(c => {
    const img = $('<img style="width:60px;height:40px;object-fit:cover">').attr("src", c.images || PLACEHOLDER_IMG).attr("alt", "");
    const actions = $("<td>").append(
      $('<button type="button" class="btn btn-sm btn-warning me-1 btn-edit">').text("Sửa").data("id", c.id),
      $('<button type="button" class="btn btn-sm btn-danger btn-delete">').text("Xóa").data("id", c.id).data("name", c.categoryName));
    tbody.append($("<tr>").append($("<td>").text(c.id), $("<td>").append(img), $("<td>").text(c.categoryName), actions));
  });
}

function openModal(category) {
  $("#formAlerts").empty();
  $("#categoryForm").removeClass("was-validated");
  $("#modalTitle").text(category ? "Sửa category" : "Thêm category");
  $("#categoryId").val(category ? category.id : "");
  $("#categoryName").val(category ? category.categoryName : "");
  $("#categoryImages").val(category ? category.images || "" : "");
  modal.show();
}

function save(e) {
  e.preventDefault();
  const form = $("#categoryForm");
  $("#categoryName").val($("#categoryName").val().trim());
  if (!form[0].checkValidity()) { form.addClass("was-validated"); return; }

  const id = $("#categoryId").val();
  const input = { categoryName: $("#categoryName").val(), images: $("#categoryImages").val().trim() || null };
  const request = id
    ? gql("mutation($id: ID!, $input: CategoryInput!) { updateCategory(id: $id, input: $input) { id } }", { id, input })
    : gql("mutation($input: CategoryInput!) { createCategory(input: $input) { id } }", { input });

  $("#btnSave").prop("disabled", true);
  request.then(() => {
    modal.hide();
    showAlert(id ? "Đã cập nhật category" : "Đã thêm category");
    loadPage();
  }).catch(err => showError(err, "#formAlerts"))
    .always(() => $("#btnSave").prop("disabled", false));
}

$(function () {
  modal = new bootstrap.Modal("#categoryModal");

  $("#searchInput").on("input", debounce(function () {
    state.keyword = $(this).val().trim();
    loadPage(0);
  }, 300));

  $("#btnAdd").on("click", () => openModal(null));
  $("#categoryForm").on("submit", save);

  $("#tableBody").on("click", ".btn-edit", function () {
    gql("query($id: ID!) { categoryById(id: $id) { id categoryName images } }", { id: $(this).data("id") })
      .then(d => d.categoryById ? openModal(d.categoryById) : showError([{ message: "Category không còn tồn tại" }]))
      .catch(err => showError(err));
  });

  $("#tableBody").on("click", ".btn-delete", function () {
    if (!confirm(`Xóa category "${$(this).data("name")}"?`)) return;
    gql("mutation($id: ID!) { deleteCategory(id: $id) }", { id: $(this).data("id") })
      .then(() => { showAlert("Đã xóa category"); loadPage(); })
      .catch(err => showError(err));
  });

  loadPage(0);
});
