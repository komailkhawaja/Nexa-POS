<?php
require_once "common.php";

$data = loadData();
$method = $_SERVER["REQUEST_METHOD"];

if ($method === "GET") {
    sendJson($data["purchases"]);
}
if ($method !== "POST") {
    reply(false, "Method not allowed");
}

$productName = postValue("product_name");
$quantity = postValue("quantity");
$price = postValue("price");
$total = postValue("total");
$paymentStatus = postValue("payment_status");

if ($productName === "" || $quantity === "" || $price === "" || $total === "") {
    reply(false, "Missing purchase details");
}
if (filter_var($quantity, FILTER_VALIDATE_INT) === false || (int)$quantity <= 0
        || !is_numeric($price) || (float)$price < 0 || !is_numeric($total)) {
    reply(false, "Invalid purchase values");
}

$index = findProductIndex($data["products"], $productName);
if ($index === -1) {
    reply(false, "Product does not exist");
}

$data["products"][$index]["quantity"] += (int)$quantity;
$data["products"][$index]["purchase_price"] = (float)$price;
$data["purchases"][] = [
    "id" => nextId($data["purchases"]),
    "product_name" => $data["products"][$index]["name"],
    "quantity" => (int)$quantity,
    "price" => (float)$price,
    "total" => (float)$total,
    "payment_status" => $paymentStatus,
    "date_time" => date("Y-m-d H:i:s")
];
saveData($data);
reply(true, "Purchase saved");
