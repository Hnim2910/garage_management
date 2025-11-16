<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Search Services/Parts</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>Search Services/Parts</h1>
            <a href="${pageContext.request.contextPath}/" class="btn-back">Back to Home</a>
        </div>

        <div class="search-form">
            <form action="search" method="get">
                <div class="form-group">
                    <label>Search Type:</label>
                    <select name="type" id="searchType" required>
                        <option value="service" ${searchType == 'service' ? 'selected' : ''}>Service</option>
                        <option value="part" ${searchType == 'part' ? 'selected' : ''}>Part</option>
                    </select>
                </div>

                <div class="form-group">
                    <label>Enter keyword:</label>
                    <input type="text" name="keyword" value="${keyword}" placeholder="Enter service or part name" required>
                </div>

                <button type="submit" class="btn">Search</button>
            </form>
        </div>

        <c:if test="${not empty searchResults}">
            <div class="results-section">
                <h2>Search Results for "${keyword}"</h2>

                <c:choose>
                    <c:when test="${searchType == 'service'}">
                        <table class="results-table">
                            <thead>
                                <tr>
                                    <th>Service ID</th>
                                    <th>Service Name</th>
                                    <th>Price</th>
                                    <th>Duration</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="service" items="${searchResults}">
                                    <tr>
                                        <td>${service.serviceId}</td>
                                        <td>${service.serviceName}</td>
                                        <td><fmt:formatNumber value="${service.price}" type="currency" currencySymbol="VND " /></td>
                                        <td>${service.duration} mins</td>
                                        <td>
                                            <a href="service-detail?id=${service.serviceId}" class="btn-small">View Details</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:when>

                    <c:when test="${searchType == 'part'}">
                        <table class="results-table">
                            <thead>
                                <tr>
                                    <th>Part ID</th>
                                    <th>Part Name</th>
                                    <th>Unit Price</th>
                                    <th>Stock</th>
                                    <th>Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="part" items="${searchResults}">
                                    <tr>
                                        <td>${part.partId}</td>
                                        <td>${part.partName}</td>
                                        <td><fmt:formatNumber value="${part.unitPrice}" type="currency" currencySymbol="VND " /></td>
                                        <td>${part.currentStock}</td>
                                        <td>
                                            <a href="part-detail?id=${part.partId}" class="btn-small">View Details</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </c:when>
                </c:choose>

                <c:if test="${empty searchResults}">
                    <p class="no-results">No results found for "${keyword}"</p>
                </c:if>
            </div>
        </c:if>
    </div>
</body>
</html>
