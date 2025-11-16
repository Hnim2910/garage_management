package com.garage.servlet;

import com.garage.dao.ImportTransactionDAO;
import com.garage.model.ImportTransaction;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/warehouse/invoice-list")
public class InvoiceListServlet extends HttpServlet {

    private ImportTransactionDAO transactionDAO = new ImportTransactionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        // Get all transactions
        List<ImportTransaction> transactions = transactionDAO.getAllTransactions();
        request.setAttribute("transactions", transactions);

        request.getRequestDispatcher("/warehouse/invoice-list.jsp").forward(request, response);
    }
}
