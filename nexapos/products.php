<?php
require_once "common.php";

$data = loadData();
$method = $_SERVER["REQUEST_METHOD"];

if ($method === "GET") {
    sendJson($data["products"]);
}
if ($method !== "POST") {
    reply(false, "Method not allowed");
}

$action = postValue("action");

if ($action === "add") {
    $name = postValue("name");
    $category = postValue("category");
    $salePrice = postValue("sale_price");
    $purchasePrice = postValue("purchase_price");
    $quantity = postValue("quantity");
    $taxable = filter_var(postValue("taxable"), FILTER_VALIDATE_BOOLEAN);

    if ($name === "" || $salePrice === "" || $purchasePrice === "" || $quantity === "") {
        reply(false, "Please fill in all product fields");
    }
    if (!is_numeric($salePrice) || !is_numeric($purchasePrice)
            || filter_var($quantity, FILTER_VALIDATE_INT) === false) {
        reply(false, "Prices and quantity must be numbers");
    }
    if ((float)$salePrice <= 0 || (float)$purchasePrice < 0 || (int)$quantity < 0) {
        reply(false, "Invalid product values");
    }
    if (findProductIndex($data["products"], $name) !== -1) {
        reply(false, "Product already exists");
    }

    $data["products"][] = [
        "id" => nextId($data["products"]),
        "name" => $name,
        "category" => $category,
        "sale_price" => (float)$salePrice,
        "purchase_price" => (float)$purchasePrice,
        "quantity" => (int)$quantity,
        "taxable" => $taxable
    ];
    saveData($data);
    reply(true, "Product added");
}

if ($action === "delete") {
    $id = (int)postValue("id");
    foreach ($data["products"] as $i => $product) {
        if ($product["id"] === $id) {
            array_splice($data["products"], $i, 1);
            saveData($data);
            reply(true, "Product deleted");
        }
    }
    reply(false, "Product not found");
}

reply(false, "Unknown action");
