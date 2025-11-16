package com.garage.servlet;

import com.garage.dao.ServiceDAO;
import com.garage.dao.PartDAO;
import com.garage.model.Service;
import com.garage.model.Part;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@WebServlet("/customer/search")
public class SearchServlet extends HttpServlet {

    private ServiceDAO serviceDAO = new ServiceDAO();
    private PartDAO partDAO = new PartDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String searchType = request.getParameter("type"); // "service" or "part"
        String keyword = request.getParameter("keyword");

        if (searchType == null || searchType.isEmpty()) {
            // Show search page
            request.getRequestDispatcher("/customer/search.jsp").forward(request, response);
            return;
        }

        if (keyword != null && !keyword.trim().isEmpty()) {
            if ("service".equals(searchType)) {
                List<Service> services = serviceDAO.searchByName(keyword);
                request.setAttribute("searchResults", services);
                request.setAttribute("searchType", "service");
            } else if ("part".equals(searchType)) {
                List<Part> parts = partDAO.searchByName(keyword);
                request.setAttribute("searchResults", parts);
                request.setAttribute("searchType", "part");
            }
            request.setAttribute("keyword", keyword);
        }

        request.getRequestDispatcher("/customer/search.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
