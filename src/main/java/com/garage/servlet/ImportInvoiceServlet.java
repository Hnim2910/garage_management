package com.garage.servlet;

import com.garage.dao.ImportTransactionDAO;
import com.garage.model.ImportTransaction;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/warehouse/invoice")
public class ImportInvoiceServlet extends HttpServlet {

    private ImportTransactionDAO transactionDAO = new ImportTransactionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String transactionId = request.getParameter("id");

        if (transactionId != null && !transactionId.isEmpty()) {
            System.out.println("DEBUG: Looking for transaction ID: " + transactionId);
            ImportTransaction transaction = transactionDAO.getTransactionById(transactionId);

            if (transaction != null) {
                System.out.println("DEBUG: Transaction found: " + transaction.getTransactionId());
                request.setAttribute("transaction", transaction);
            } else {
                System.out.println("DEBUG: Transaction NOT found in database for ID: " + transactionId);
                request.setAttribute("error", "Transaction not found: " + transactionId);
            }
        } else {
            System.out.println("DEBUG: No transaction ID provided");
            request.setAttribute("error", "No transaction ID provided");
        }

        request.getRequestDispatcher("/warehouse/invoice.jsp").forward(request, response);
    }
}
