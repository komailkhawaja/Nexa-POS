<?php
require_once "common.php";

$data = loadData();
$method = $_SERVER["REQUEST_METHOD"];

if ($method === "GET") {
    sendJson($data["sales"]);
}
if ($method !== "POST") {
    reply(false, "Method not allowed");
}

$productName = postValue("product_name");
$customerName = postValue("customer_name");
$quantity = postValue("quantity");
$price = postValue("price");
$discount = postValue("discount");
$total = postValue("total");
$paymentMethod = postValue("payment_method");

if ($productName === "" || $quantity === "" || $price === "" || $total === "") {
    reply(false, "Missing sale details");
}
if (filter_var($quantity, FILTER_VALIDATE_INT) === false || (int)$quantity <= 0
        || !is_numeric($price) || !is_numeric($total)
        || ($discount !== "" && !is_numeric($discount))) {
    reply(false, "Invalid sale values");
}

$index = findProductIndex($data["products"], $productName);
if ($index === -1) {
    reply(false, "Product does not exist");
}
if ($data["products"][$index]["quantity"] < (int)$quantity) {
    reply(false, "Not enough stock");
}

$data["products"][$index]["quantity"] -= (int)$quantity;
$data["sales"][] = [
    "id" => nextId($data["sales"]),
    "product_name" => $data["products"][$index]["name"],
    "customer_name" => $customerName,
    "quantity" => (int)$quantity,
    "price" => (float)$price,
    "discount" => (int)$discount,
    "total" => (float)$total,
    "payment_method" => $paymentMethod,
    "date_time" => date("Y-m-d H:i:s")
];
saveData($data);
reply(true, "Sale saved");
