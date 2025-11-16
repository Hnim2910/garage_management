<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Service Details</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>Service Details</h1>
            <a href="search" class="btn-back">Back to Search</a>
        </div>

        <c:if test="${not empty service}">
            <div class="detail-card">
                <h2>${service.serviceName}</h2>
                <div class="detail-row">
                    <span class="label">Service ID:</span>
                    <span class="value">${service.serviceId}</span>
                </div>
                <div class="detail-row">
                    <span class="label">Service Name:</span>
                    <span class="value">${service.serviceName}</span>
                </div>
                <div class="detail-row">
                    <span class="label">Description:</span>
                    <span class="value">${service.description}</span>
                </div>
                <div class="detail-row">
                    <span class="label">Price:</span>
                    <span class="value price"><fmt:formatNumber value="${service.price}" type="currency" currencySymbol="VND " /></span>
                </div>
                <div class="detail-row">
                    <span class="label">Duration:</span>
                    <span class="value">${service.duration} minutes</span>
                </div>
            </div>
        </c:if>

        <c:if test="${empty service}">
            <div class="error-message">
                <p>Service not found!</p>
            </div>
        </c:if>
    </div>
</body>
</html>
