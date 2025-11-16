<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Invoice List</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>Import Invoice List</h1>
            <div>
                <a href="import-parts" class="btn">New Import</a>
                <a href="${pageContext.request.contextPath}/" class="btn-back">Back to Home</a>
            </div>
        </div>

        <div class="content">
            <c:if test="${not empty transactions}">
                <table class="results-table">
                    <thead>
                        <tr>
                            <th>Transaction ID</th>
                            <th>Supplier</th>
                            <th>Warehouse Staff</th>
                            <th>Import Date</th>
                            <th>Total Amount</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="transaction" items="${transactions}">
                            <tr>
                                <td><strong>${transaction.transactionId}</strong></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty transaction.supplier}">
                                            ${transaction.supplier.supplierName}
                                        </c:when>
                                        <c:otherwise>
                                            ${transaction.supplierId}
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty transaction.warehouseStaff}">
                                            ${transaction.warehouseStaff.fullName}
                                        </c:when>
                                        <c:otherwise>
                                            ${transaction.warehouseStaffId}
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <fmt:formatDate value="${transaction.importDate}" pattern="dd/MM/yyyy HH:mm" />
                                </td>
                                <td>
                                    <fmt:formatNumber value="${transaction.totalAmount}" type="currency" currencySymbol="VND " />
                                </td>
                                <td>
                                    <span class="status-badge status-${transaction.status}">
                                        ${transaction.status}
                                    </span>
                                </td>
                                <td>
                                    <a href="invoice?id=${transaction.transactionId}" class="btn-small">View Invoice</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:if>

            <c:if test="${empty transactions}">
                <div class="error-message">
                    <h3>No invoices found</h3>
                    <p style="margin-top: 10px;">
                        <a href="import-parts" class="btn">Create First Import</a>
                    </p>
                </div>
            </c:if>
        </div>
    </div>

    <style>
        .status-badge {
            padding: 5px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: bold;
            text-transform: uppercase;
        }
        .status-PENDING {
            background: linear-gradient(135deg, #FFA726 0%, #FB8C00 100%);
            color: white;
        }
        .status-PAID {
            background: linear-gradient(135deg, #66BB6A 0%, #43A047 100%);
            color: white;
        }
        .status-CANCELLED {
            background: linear-gradient(135deg, #EF5350 0%, #E53935 100%);
            color: white;
        }
    </style>
</body>
</html>
