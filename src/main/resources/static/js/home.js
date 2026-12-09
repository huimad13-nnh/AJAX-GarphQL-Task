const PRODUCT_FIELDS = "id title price images category { categoryName }";
let requestSeq = 0; // bỏ qua response cũ khi người dùng click nhanh nhiều category

function loadCategories() {
  return gql("{ categories { id categoryName } }").then(data => {
    const list = $("#categoryList").empty().append(categoryItem(null, "Tất cả").addClass("active"));
    data.categories.forEach(c => list.append(categoryItem(c.id, c.categoryName)));
  }).catch(showError);
}

function categoryItem(id, name) {
  return $('<button type="button" class="list-group-item list-group-item-action">')
    .text(name).data("id", id).data("name", name);
}

function loadProducts(categoryId, name) {
  const seq = ++requestSeq;
  const request = categoryId == null
    ? gql(`{ productsSortedByPrice { ${PRODUCT_FIELDS} } }`).then(d => d.productsSortedByPrice)
    : gql(`query($id: ID!) { productsByCategory(categoryId: $id) { ${PRODUCT_FIELDS} } }`, { id: categoryId })
        .then(d => d.productsByCategory);
  $("#productHeading").text(categoryId == null ? "Tất cả sản phẩm" : name);
  request.then(products => { if (seq === requestSeq) renderProducts(products); }).catch(showError);
}

function renderProducts(products) {
  const grid = $("#productGrid").empty();
  if (!products.length) {
    grid.append($('<p class="text-muted">').text("Không có sản phẩm."));
    return;
  }
  products.forEach(p => {
    const body = $('<div class="card-body">').append(
      $('<h3 class="card-title h6">').text(p.title),
      $('<p class="card-text text-danger fw-bold mb-1">').text(formatVnd(p.price)),
      $('<p class="card-text small text-muted">').text(p.category ? p.category.categoryName : ""));
    const img = $('<img class="card-img-top" style="height:180px;object-fit:cover">')
      .attr("src", p.images || PLACEHOLDER_IMG).attr("alt", p.title);
    grid.append($('<div class="col">').append($('<div class="card h-100">').append(img, body)));
  });
}

$(function () {
  $("#categoryList").on("click", "button", function () {
    $(this).addClass("active").siblings().removeClass("active");
    loadProducts($(this).data("id"), $(this).data("name"));
  });
  loadCategories();
  loadProducts(null);
});
