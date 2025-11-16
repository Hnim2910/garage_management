<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Import Parts</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>Import Parts from Supplier</h1>
            <div>
                <a href="invoice-list" class="btn">View Invoice List</a>
                <a href="${pageContext.request.contextPath}/" class="btn-back">Back to Home</a>
            </div>
        </div>

        <div class="import-form">
            <!-- Step 1: Select Warehouse Staff -->
            <div class="form-section">
                <h3>Step 1: Select Warehouse Staff</h3>
                <select id="warehouseStaffId" required>
                    <option value="">-- Select Staff --</option>
                    <c:forEach var="staff" items="${staffList}">
                        <option value="${staff.staffId}">${staff.fullName} - ${staff.warehouseLocation}</option>
                    </c:forEach>
                </select>
            </div>

            <!-- Step 2: Select Supplier -->
            <div class="form-section">
                <h3>Step 2: Find and Select Supplier</h3>
                <div class="search-box">
                    <input type="text" id="supplierKeyword" placeholder="Enter supplier name">
                    <button onclick="searchSupplier()" class="btn">Search</button>
                    <button onclick="showAddSupplierForm()" class="btn-secondary">Add New Supplier</button>
                </div>
                <div id="supplierResults"></div>
                <div id="selectedSupplier" class="selected-item"></div>
            </div>

            <!-- Add Supplier Form (hidden) -->
            <div id="addSupplierForm" class="modal" style="display:none;">
                <div class="modal-content">
                    <h3>Add New Supplier</h3>
                    <input type="text" id="newSupplierName" placeholder="Supplier Name" required>
                    <input type="text" id="newSupplierAddress" placeholder="Address">
                    <input type="text" id="newSupplierPhone" placeholder="Phone" required>
                    <input type="text" id="newSupplierEmail" placeholder="Email">
                    <button onclick="addSupplier()" class="btn">Add</button>
                    <button onclick="closeAddSupplierForm()" class="btn-secondary">Cancel</button>
                </div>
            </div>

            <!-- Step 3: Select Parts -->
            <div class="form-section">
                <h3>Step 3: Add Parts to Import</h3>
                <div class="search-box">
                    <input type="text" id="partKeyword" placeholder="Search part by name">
                    <button onclick="searchPart()" class="btn">Search</button>
                    <button onclick="showAddPartForm()" class="btn-secondary">Add New Part</button>
                </div>

                <!-- Parts List -->
                <div id="partsListContainer" style="margin-top: 20px;">
                    <h4>Available Parts <span id="partsSupplierInfo"></span></h4>
                    <table class="results-table">
                        <thead>
                            <tr>
                                <th>Part ID</th>
                                <th>Part Name</th>
                                <th>Unit Price</th>
                                <th>Stock</th>
                                <th>Supplier</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody id="partsListBody">
                            <tr><td colspan="6" class="no-results">Select a supplier to view parts, or search for parts above</td></tr>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Add Part Form (hidden) -->
            <div id="addPartForm" class="modal" style="display:none;">
                <div class="modal-content">
                    <h3>Add New Part</h3>
                    <p style="color: #666; font-size: 14px; margin-bottom: 15px;">Part ID will be auto-generated</p>
                    <input type="text" id="newPartName" placeholder="Part Name" required>
                    <input type="text" id="newPartDesc" placeholder="Description">
                    <input type="number" id="newPartPrice" placeholder="Unit Price" step="0.01" required>
                    <select id="newPartSupplier">
                        <option value="">-- Select Supplier (Optional) --</option>
                        <c:forEach var="supplier" items="${suppliers}">
                            <option value="${supplier.supplierId}">${supplier.supplierName}</option>
                        </c:forEach>
                    </select>
                    <button onclick="addPart()" class="btn">Add Part</button>
                    <button onclick="closeAddPartForm()" class="btn-secondary">Cancel</button>
                </div>
            </div>

            <!-- Parts List -->
            <div class="form-section">
                <h3>Import List</h3>
                <table id="importTable" class="results-table">
                    <thead>
                        <tr>
                            <th>Part ID</th>
                            <th>Part Name</th>
                            <th>Quantity</th>
                            <th>Unit Price</th>
                            <th>Total</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody id="importTableBody">
                        <!-- Dynamic rows -->
                    </tbody>
                    <tfoot>
                        <tr>
                            <td colspan="4" class="text-right"><strong>Total Amount:</strong></td>
                            <td id="totalAmount"><strong>0 VND</strong></td>
                            <td></td>
                        </tr>
                    </tfoot>
                </table>
            </div>

            <!-- Step 4: Confirm -->
            <div class="form-section">
                <button onclick="confirmImport()" class="btn btn-large">Confirm Import</button>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/js/import-parts.js"></script>
</body>
</html>
