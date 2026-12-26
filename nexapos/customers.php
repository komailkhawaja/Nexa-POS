<?php
require_once "common.php";

$data = loadData();
$method = $_SERVER["REQUEST_METHOD"];

if ($method === "GET") {
    sendJson($data["customers"]);
}
if ($method !== "POST") {
    reply(false, "Method not allowed");
}

$name = postValue("name");
$phone = postValue("phone");
$address = postValue("address");
$type = postValue("type");

if ($name === "" || $phone === "") {
    reply(false, "Name and phone are required");
}
foreach ($data["customers"] as $customer) {
    if ($customer["phone"] === $phone) {
        reply(false, "A customer with this phone already exists");
    }
}

$data["customers"][] = [
    "id" => nextId($data["customers"]),
    "name" => $name,
    "phone" => $phone,
    "address" => $address,
    "type" => $type
];
saveData($data);
reply(true, "Customer added");
