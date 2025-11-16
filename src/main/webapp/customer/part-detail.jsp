<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Part Details</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>Part Details</h1>
            <a href="search" class="btn-back">Back to Search</a>
        </div>

        <c:if test="${not empty part}">
            <div class="detail-card">
                <h2>${part.partName}</h2>
                <div class="detail-row">
                    <span class="label">Part ID:</span>
                    <span class="value">${part.partId}</span>
                </div>
                <div class="detail-row">
                    <span class="label">Part Name:</span>
                    <span class="value">${part.partName}</span>
                </div>
                <div class="detail-row">
                    <span class="label">Description:</span>
                    <span class="value">${part.description}</span>
                </div>
                <div class="detail-row">
                    <span class="label">Unit Price:</span>
                    <span class="value price"><fmt:formatNumber value="${part.unitPrice}" type="currency" currencySymbol="VND " /></span>
                </div>
                <div class="detail-row">
                    <span class="label">Current Stock:</span>
                    <span class="value ${part.currentStock > 0 ? 'in-stock' : 'out-of-stock'}">
                        ${part.currentStock} units
                        <c:if test="${part.currentStock > 0}">
                            <span class="stock-status">(In Stock)</span>
                        </c:if>
                        <c:if test="${part.currentStock <= 0}">
                            <span class="stock-status">(Out of Stock)</span>
                        </c:if>
                    </span>
                </div>
            </div>
        </c:if>

        <c:if test="${empty part}">
            <div class="error-message">
                <p>Part not found!</p>
            </div>
        </c:if>
    </div>
</body>
</html>
