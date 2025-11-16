package com.garage.servlet;

import com.garage.dao.PartDAO;
import com.garage.model.Part;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/customer/part-detail")
public class PartDetailServlet extends HttpServlet {

    private PartDAO partDAO = new PartDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String partId = request.getParameter("id");

        if (partId != null && !partId.isEmpty()) {
            Part part = partDAO.getById(partId);
            request.setAttribute("part", part);
        }

        request.getRequestDispatcher("/customer/part-detail.jsp").forward(request, response);
    }
}
