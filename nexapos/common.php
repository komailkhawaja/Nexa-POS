<?php
// Shared helpers for every Nexa POS API file.
header("Content-Type: application/json; charset=utf-8");

define("DATA_FILE", __DIR__ . "/data.json");

// Read data.json and always return the five lists (products, customers, sales, purchases, branches).
function loadData() {
    $empty = ["products" => [], "customers" => [], "sales" => [], "purchases" => [], "branches" => []];
    if (!file_exists(DATA_FILE)) {
        return $empty;
    }
    $data = json_decode(file_get_contents(DATA_FILE), true);
    if (!is_array($data)) {
        return $empty;
    }
    foreach ($empty as $key => $list) {
        if (!isset($data[$key]) || !is_array($data[$key])) {
            $data[$key] = $list;
        }
    }
    return $data;
}

// Write the whole data array back to data.json.
function saveData($data) {
    file_put_contents(DATA_FILE, json_encode($data, JSON_PRETTY_PRINT), LOCK_EX);
}

// Print a JSON array/object and stop the script.
function sendJson($array) {
    echo json_encode($array);
    exit;
}

// Standard reply of every POST: {"success":true/false,"message":"..."}
function reply($success, $message) {
    sendJson(["success" => $success, "message" => $message]);
}

// Next free id for a list of records.
function nextId($list) {
    $max = 0;
    foreach ($list as $row) {
        if (isset($row["id"]) && $row["id"] > $max) {
            $max = $row["id"];
        }
    }
    return $max + 1;
}

// Returns the index of the product with this name (case-insensitive), or -1.
function findProductIndex($products, $name) {
    foreach ($products as $i => $product) {
        if (strcasecmp($product["name"], $name) === 0) {
            return $i;
        }
    }
    return -1;
}

// Trimmed POST value ("" if it was not sent).
function postValue($key) {
    return isset($_POST[$key]) ? trim($_POST[$key]) : "";
}
