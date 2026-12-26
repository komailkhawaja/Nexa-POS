<?php
// branches.php - GET: list of shop branches (name, latitude, longitude).
// The Shop Location screen of the app draws one map marker per branch.
require_once __DIR__ . "/common.php";

$data = loadData();
sendJson($data["branches"]);
