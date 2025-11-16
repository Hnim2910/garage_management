package com.garage.servlet;

import com.garage.dao.ServiceDAO;
import com.garage.model.Service;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/customer/service-detail")
public class ServiceDetailServlet extends HttpServlet {

    private ServiceDAO serviceDAO = new ServiceDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String serviceId = request.getParameter("id");

        if (serviceId != null && !serviceId.isEmpty()) {
            Service service = serviceDAO.getById(serviceId);
            request.setAttribute("service", service);
        }

        request.getRequestDispatcher("/customer/service-detail.jsp").forward(request, response);
    }
}
