<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Garage Management System</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="container">
        <h1>Garage Management System</h1>
        <div class="menu-grid">
            <div class="menu-card">
                <h2>Customer Portal</h2>
                <p>Search for services and spare parts information</p>
                <a href="customer/search" class="btn">Search Services/Parts</a>
            </div>

            <div class="menu-card">
                <h2>Warehouse Portal</h2>
                <p>Import spare parts from suppliers</p>
                <a href="warehouse/import-parts" class="btn">Import Parts</a>
            </div>
        </div>
    </div>
</body>
</html>
