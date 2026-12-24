<?php
include "common.php";

$data = loadData();

// First run: add three branches to data.json.
if (empty($data["branches"])) {
    $data["branches"] = array(
        array("name" => "F-10 Branch", "latitude" => 33.6953, "longitude" => 73.0123),
        array("name" => "G-9 Branch", "latitude" => 33.6890, "longitude" => 73.0330),
        array("name" => "Saddar Branch", "latitude" => 33.5973, "longitude" => 73.0479)
    );
    saveData($data);
}

sendJson($data["branches"]);
