let selectedSupplier = null;
let importItems = [];
let itemCounter = 0;

// Search Supplier
function searchSupplier() {
    const keyword = document.getElementById('supplierKeyword').value;
    if (!keyword) {
        alert('Please enter supplier name');
        return;
    }

    const formData = new URLSearchParams();
    formData.append('action', 'searchSupplier');
    formData.append('supplierKeyword', keyword);

    fetch('import-parts', {
        method: 'POST',
        body: formData
    })
        .then(response => response.json())
        .then(data => {
            displaySupplierResults(data);
        })
        .catch(error => console.error('Error:', error));
}

function displaySupplierResults(suppliers) {
    const resultsDiv = document.getElementById('supplierResults');
    if (suppliers.length === 0) {
        resultsDiv.innerHTML = '<p class="no-results">No suppliers found</p>';
        return;
    }

    let html = '<div class="search-results"><h4>Select a supplier:</h4><ul>';
    suppliers.forEach(supplier => {
        html += `<li onclick="selectSupplier('${supplier.supplierId}', '${supplier.supplierName}')">
                    ${supplier.supplierName} - ${supplier.phone}
                </li>`;
    });
    html += '</ul></div>';
    resultsDiv.innerHTML = html;
}

function selectSupplier(supplierId, supplierName) {
    // If there are already items in the list from a different supplier, warn user
    if (importItems.length > 0 && selectedSupplier && selectedSupplier.supplierId !== supplierId) {
        const confirm = window.confirm(
            `You already have ${importItems.length} part(s) in the import list from ${selectedSupplier.supplierName}.\n\n` +
            `Changing supplier to ${supplierName} will CLEAR the import list.\n\n` +
            `Do you want to continue?`
        );

        if (!confirm) {
            return; // User cancelled, don't change supplier
        }

        // Clear import list
        importItems = [];
        updateImportTable();
    }

    selectedSupplier = { supplierId, supplierName };
    document.getElementById('selectedSupplier').innerHTML =
        `<div class="selected-info"><strong>Selected Supplier:</strong> ${supplierName} (${supplierId})</div>`;
    document.getElementById('supplierResults').innerHTML = '';

    // Load parts for this supplier
    loadPartsBySupplier(supplierId, supplierName);
}

function loadPartsBySupplier(supplierId, supplierName) {
    const formData = new URLSearchParams();
    formData.append('action', 'getPartsBySupplier');
    if (supplierId) {
        formData.append('supplierId', supplierId);
    }

    fetch('import-parts', {
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(parts => {
        displayPartsList(parts, supplierName);
    })
    .catch(error => {
        console.error('Error:', error);
        alert('Failed to load parts');
    });
}

function displayPartsList(parts, supplierName) {
    const tbody = document.getElementById('partsListBody');
    const supplierInfo = document.getElementById('partsSupplierInfo');

    if (supplierName) {
        supplierInfo.innerHTML = `(from ${supplierName})`;
    } else {
        supplierInfo.innerHTML = '(All Parts)';
    }

    if (parts.length === 0) {
        tbody.innerHTML = '<tr><td colspan="6" class="no-results">No parts available</td></tr>';
        return;
    }

    let html = '';
    parts.forEach(part => {
        // Show supplier info in table
        const suppInfo = part.supplierId ? `${part.supplierName || part.supplierId}` : 'N/A';
        html += `<tr>
            <td>${part.partId}</td>
            <td>${part.partName}</td>
            <td>${part.unitPrice.toLocaleString()} VND</td>
            <td>${part.currentStock}</td>
            <td>${suppInfo}</td>
            <td>
                <button onclick="showAddPartToImport('${part.partId}', '${escapeHtml(part.partName)}', ${part.unitPrice}, '${part.supplierId || ''}', '${escapeHtml(part.supplierName || '')}')" class="btn-small">Add</button>
            </td>
        </tr>`;
    });
    tbody.innerHTML = html;
}

function escapeHtml(text) {
    if (!text) return '';
    return text.replace(/'/g, "\\'").replace(/"/g, '&quot;');
}

// Add Supplier
function showAddSupplierForm() {
    document.getElementById('addSupplierForm').style.display = 'flex';
}

function closeAddSupplierForm() {
    document.getElementById('addSupplierForm').style.display = 'none';
}

function addSupplier() {
    const name = document.getElementById('newSupplierName').value;
    const address = document.getElementById('newSupplierAddress').value;
    const phone = document.getElementById('newSupplierPhone').value;
    const email = document.getElementById('newSupplierEmail').value;

    if (!name || !phone) {
        alert('Please fill in required fields (Name, Phone)');
        return;
    }

    const formData = new URLSearchParams();
    formData.append('action', 'addSupplier');
    formData.append('supplierName', name);
    formData.append('address', address);
    formData.append('phone', phone);
    formData.append('email', email);

    fetch('import-parts', {
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(supplier => {
        selectSupplier(supplier.supplierId, supplier.supplierName);
        closeAddSupplierForm();
        // Clear form
        document.getElementById('newSupplierName').value = '';
        document.getElementById('newSupplierAddress').value = '';
        document.getElementById('newSupplierPhone').value = '';
        document.getElementById('newSupplierEmail').value = '';
    })
    .catch(error => {
        console.error('Error:', error);
        alert('Failed to add supplier');
    });
}

// Search Part
function searchPart() {
    const keyword = document.getElementById('partKeyword').value;
    if (!keyword) {
        // If empty, reload all parts or parts from selected supplier
        if (selectedSupplier) {
            loadPartsBySupplier(selectedSupplier.supplierId, selectedSupplier.supplierName);
        } else {
            loadPartsBySupplier(null, null);
        }
        return;
    }

    const formData = new URLSearchParams();
    formData.append('action', 'searchPart');
    formData.append('partKeyword', keyword);

    fetch('import-parts', {
        method: 'POST',
        body: formData
    })
        .then(response => response.json())
        .then(data => {
            displayPartsList(data, `Search results for "${keyword}"`);
        })
        .catch(error => console.error('Error:', error));
}

function showAddPartToImport(partId, partName, unitPrice, supplierId, supplierName) {
    // Auto-select supplier when adding first part
    if (importItems.length === 0 && supplierId && supplierName) {
        selectSupplier(supplierId, supplierName);
    } else if (importItems.length > 0 && selectedSupplier && supplierId !== selectedSupplier.supplierId) {
        // Prevent adding parts from different supplier
        alert(`You can only add parts from ${selectedSupplier.supplierName}.\nThis part is from a different supplier (${supplierName}).\n\nTo import from multiple suppliers, create separate import transactions.`);
        return;
    }

    const quantity = prompt(`Enter quantity for ${partName}:`, '1');
    if (quantity && parseInt(quantity) > 0) {
        const customPrice = prompt(`Enter unit price (default: ${unitPrice} VND):`, unitPrice);
        addPartToImport(partId, partName, parseInt(quantity), parseFloat(customPrice || unitPrice));
    }
    document.getElementById('partResults').innerHTML = '';
}

// Add Part
function showAddPartForm() {
    document.getElementById('addPartForm').style.display = 'flex';
}

function closeAddPartForm() {
    document.getElementById('addPartForm').style.display = 'none';
}

function addPart() {
    const partName = document.getElementById('newPartName').value;
    const description = document.getElementById('newPartDesc').value;
    const unitPrice = document.getElementById('newPartPrice').value;
    const supplierId = document.getElementById('newPartSupplier').value;

    if (!partName || !unitPrice) {
        alert('Please fill in Part Name and Unit Price');
        return;
    }

    const formData = new URLSearchParams();
    formData.append('action', 'addPart');
    formData.append('partName', partName);
    formData.append('description', description);
    formData.append('unitPrice', unitPrice);
    if (supplierId) {
        formData.append('supplierId', supplierId);
    }

    fetch('import-parts', {
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(part => {
        alert(`Part added successfully! ID: ${part.partId}`);

        // Reload parts list
        if (selectedSupplier) {
            loadPartsBySupplier(selectedSupplier.supplierId, selectedSupplier.supplierName);
        } else {
            loadPartsBySupplier(null, null);
        }

        // Ask if user wants to add to import
        const quantity = prompt(`Add this part to import list? Enter quantity (or Cancel to skip):`, '1');
        if (quantity && parseInt(quantity) > 0) {
            addPartToImport(part.partId, part.partName, parseInt(quantity), part.unitPrice);
        }

        closeAddPartForm();
        // Clear form
        document.getElementById('newPartName').value = '';
        document.getElementById('newPartDesc').value = '';
        document.getElementById('newPartPrice').value = '';
        document.getElementById('newPartSupplier').value = '';
    })
    .catch(error => {
        console.error('Error:', error);
        alert('Failed to add part');
    });
}

// Add part to import list
function addPartToImport(partId, partName, quantity, unitPrice) {
    const totalAmount = quantity * unitPrice;

    const item = {
        partId: partId,
        partName: partName,
        quantity: quantity,
        unitPrice: unitPrice,
        totalAmount: totalAmount,
        rowId: itemCounter++
    };

    importItems.push(item);
    updateImportTable();
}

function removeItem(rowId) {
    importItems = importItems.filter(item => item.rowId !== rowId);
    updateImportTable();
}

function updateImportTable() {
    const tbody = document.getElementById('importTableBody');
    let html = '';
    let total = 0;

    importItems.forEach(item => {
        html += `<tr>
            <td>${item.partId}</td>
            <td>${item.partName}</td>
            <td>${item.quantity}</td>
            <td>${item.unitPrice.toLocaleString()} VND</td>
            <td>${item.totalAmount.toLocaleString()} VND</td>
            <td><button onclick="removeItem(${item.rowId})" class="btn-small btn-danger">Remove</button></td>
        </tr>`;
        total += item.totalAmount;
    });

    tbody.innerHTML = html;
    document.getElementById('totalAmount').innerHTML = `<strong>${total.toLocaleString()} VND</strong>`;
}

// Confirm Import
function confirmImport() {
    const warehouseStaffId = document.getElementById('warehouseStaffId').value;

    if (!warehouseStaffId) {
        alert('Please select warehouse staff');
        return;
    }

    if (!selectedSupplier) {
        alert('Please select a supplier');
        return;
    }

    if (importItems.length === 0) {
        alert('Please add at least one part to import');
        return;
    }

    const formData = new URLSearchParams();
    formData.append('action', 'confirmImport');
    formData.append('supplierId', selectedSupplier.supplierId);
    formData.append('warehouseStaffId', warehouseStaffId);
    formData.append('items', JSON.stringify(importItems));

    fetch('import-parts', {
        method: 'POST',
        body: formData
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Server returned error: ' + response.status);
        }
        return response.json();
    })
    .then(data => {
        console.log('Server response:', data);
        if (data.transactionId) {
            alert('Import successful! Transaction ID: ' + data.transactionId);
            // Redirect to invoice page
            window.location.href = 'invoice?id=' + data.transactionId;
        } else if (data.error) {
            alert('Error: ' + data.error);
        } else {
            alert('Unknown error occurred');
        }
    })
    .catch(error => {
        console.error('Error:', error);
        alert('Failed to create import transaction: ' + error.message);
    });
}
