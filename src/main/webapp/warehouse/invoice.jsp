<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Import Invoice</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <style>
        @media print {
            .no-print {
                display: none;
            }
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="header no-print">
            <h1>Import Invoice</h1>
            <div>
                <button onclick="window.print()" class="btn">Print Invoice</button>
                <a href="invoice-list" class="btn">View All Invoices</a>
                <a href="import-parts" class="btn-back">Back to Import</a>
            </div>
        </div>

        <c:if test="${not empty transaction}">
            <div class="invoice">
                <div class="invoice-header">
                    <h2>IMPORT INVOICE</h2>
                    <p>Invoice No: ${transaction.transactionId}</p>
                    <p>Date: <fmt:formatDate value="${transaction.importDate}" pattern="dd/MM/yyyy HH:mm" /></p>
                </div>

                <div class="invoice-info">
                    <div class="info-section">
                        <h3>Supplier Information</h3>
                        <p><strong>Supplier ID:</strong> ${transaction.supplierId}</p>
                        <c:if test="${not empty transaction.supplier}">
                            <p><strong>Supplier Name:</strong> ${transaction.supplier.supplierName}</p>
                        </c:if>
                    </div>

                    <div class="info-section">
                        <h3>Warehouse Staff</h3>
                        <p><strong>Staff ID:</strong> ${transaction.warehouseStaffId}</p>
                        <c:if test="${not empty transaction.warehouseStaff}">
                            <p><strong>Staff Name:</strong> ${transaction.warehouseStaff.fullName}</p>
                        </c:if>
                    </div>
                </div>

                <div class="invoice-items">
                    <h3>Import Items</h3>
                    <table class="invoice-table">
                        <thead>
                            <tr>
                                <th>#</th>
                                <th>Part ID</th>
                                <th>Part Name</th>
                                <th>Quantity</th>
                                <th>Unit Price</th>
                                <th>Total Amount</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${transaction.importItems}" varStatus="status">
                                <tr>
                                    <td>${status.count}</td>
                                    <td>${item.partId}</td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty item.part}">
                                                ${item.part.partName}
                                            </c:when>
                                            <c:otherwise>
                                                ${item.partId}
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>${item.quantity}</td>
                                    <td><fmt:formatNumber value="${item.unitPrice}" type="currency" currencySymbol="VND " /></td>
                                    <td><fmt:formatNumber value="${item.totalAmount}" type="currency" currencySymbol="VND " /></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                        <tfoot>
                            <tr>
                                <td colspan="5" class="text-right"><strong>Total Amount:</strong></td>
                                <td><strong><fmt:formatNumber value="${transaction.totalAmount}" type="currency" currencySymbol="VND " /></strong></td>
                            </tr>
                        </tfoot>
                    </table>
                </div>

                <div class="invoice-footer">
                    <p><strong>Status:</strong> <span class="status-${transaction.status}">${transaction.status}</span></p>
                    <div class="signatures">
                        <div class="signature">
                            <p>Warehouse Staff</p>
                            <div class="signature-line"></div>
                        </div>
                        <div class="signature">
                            <p>Supplier Representative</p>
                            <div class="signature-line"></div>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <c:if test="${empty transaction}">
            <div class="error-message">
                <h3>Invoice not found!</h3>
                <c:if test="${not empty error}">
                    <p style="color: #ff6b6b; margin-top: 10px;">${error}</p>
                </c:if>
                <p style="margin-top: 20px;">
                    <a href="import-parts" class="btn">Return to Import Page</a>
                </p>
            </div>
        </c:if>
    </div>
</body>
</html>
