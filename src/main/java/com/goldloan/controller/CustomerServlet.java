package com.goldloan.controller;

import com.goldloan.dao.CustomerDAO;
import com.goldloan.dao.GoldDAO;
import com.goldloan.dao.LoanDAO;
import com.goldloan.model.Customer;
import com.goldloan.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@WebServlet("/customers")
public class CustomerServlet extends HttpServlet {

    private static final Set<String> VALID_GENDERS = Set.of("MALE", "FEMALE", "OTHER");
    private static final Set<String> VALID_ID_TYPES = Set.of("AADHAAR", "PAN", "PASSPORT", "VOTER_ID", "DRIVING_LICENSE");

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final GoldDAO goldDAO = new GoldDAO();
    private final LoanDAO loanDAO = new LoanDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "customers");
        transferFlashMessages(request);

        String action = request.getParameter("action");
        if (action == null || action.isBlank()) {
            action = "list";
        }

        try {
            switch (action) {
                case "new" -> {
                    request.setAttribute("formMode", "create");
                    request.getRequestDispatcher("/customers/form.jsp").forward(request, response);
                }
                case "edit" -> {
                    Integer id = ValidationUtil.parseInt(request.getParameter("id"));
                    if (id == null) {
                        redirectWithFlash(request, response, "error", "Invalid customer ID.");
                        return;
                    }
                    Customer customer = customerDAO.findById(id);
                    if (customer == null) {
                        redirectWithFlash(request, response, "error", "Customer not found.");
                        return;
                    }
                    request.setAttribute("customer", customer);
                    request.setAttribute("formMode", "edit");
                    request.getRequestDispatcher("/customers/form.jsp").forward(request, response);
                }
                case "view" -> {
                    Integer id = ValidationUtil.parseInt(request.getParameter("id"));
                    if (id == null) {
                        redirectWithFlash(request, response, "error", "Invalid customer ID.");
                        return;
                    }
                    Customer customer = customerDAO.findById(id);
                    if (customer == null) {
                        redirectWithFlash(request, response, "error", "Customer not found.");
                        return;
                    }
                    request.setAttribute("customer", customer);
                    request.setAttribute("goldItems", goldDAO.findAll(null, null, id));
                    request.setAttribute("loans", loanDAO.findAll(customer.getCustomerCode(), null, null, null));
                    request.getRequestDispatcher("/customers/view.jsp").forward(request, response);
                }
                default -> {
                    String search = ValidationUtil.trimToNull(request.getParameter("search"));
                    List<Customer> customers = customerDAO.findAll(search);
                    request.setAttribute("customers", customers);
                    request.setAttribute("searchQuery", search);
                    request.getRequestDispatcher("/customers/list.jsp").forward(request, response);
                }
            }
        } catch (SQLException e) {
            getServletContext().log("Customer controller error", e);
            request.setAttribute("errorMessage", "Database error while loading customer records.");
            request.getRequestDispatcher("/customers/list.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("activeNav", "customers");
        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }

        try {
            switch (action) {
                case "create" -> handleCreate(request, response);
                case "update" -> handleUpdate(request, response);
                case "delete" -> handleDelete(request, response);
                default -> redirectWithFlash(request, response, "error", "Unsupported customer operation.");
            }
        } catch (SQLException e) {
            getServletContext().log("Customer write error", e);
            redirectWithFlash(request, response, "error", "Database operation failed. Please verify your inputs and try again.");
        }
    }

    private void handleCreate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Customer customer = new Customer();
        String validationError = populateAndValidate(request, customer, null);
        if (validationError != null) {
            request.setAttribute("errorMessage", validationError);
            request.setAttribute("customer", customer);
            request.setAttribute("formMode", "create");
            request.getRequestDispatcher("/customers/form.jsp").forward(request, response);
            return;
        }
        customer.setRegistrationDate(Date.valueOf(LocalDate.now()));
        customerDAO.insert(customer);
        redirectWithFlash(request, response, "success",
            "Customer " + customer.getFullName() + " (" + customer.getCustomerCode() + ") registered successfully.");
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        Integer id = ValidationUtil.parseInt(request.getParameter("customerId"));
        if (id == null) {
            redirectWithFlash(request, response, "error", "Invalid customer ID.");
            return;
        }
        Customer existing = customerDAO.findById(id);
        if (existing == null) {
            redirectWithFlash(request, response, "error", "Customer record not found.");
            return;
        }

        String validationError = populateAndValidate(request, existing, id);
        if (validationError != null) {
            request.setAttribute("errorMessage", validationError);
            request.setAttribute("customer", existing);
            request.setAttribute("formMode", "edit");
            request.getRequestDispatcher("/customers/form.jsp").forward(request, response);
            return;
        }
        customerDAO.update(existing);
        redirectWithFlash(request, response, "success",
            "Customer " + existing.getFullName() + " (" + existing.getCustomerCode() + ") updated successfully.");
    }

    private void handleDelete(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        Integer id = ValidationUtil.parseInt(request.getParameter("customerId"));
        if (id == null) {
            redirectWithFlash(request, response, "error", "Invalid customer ID.");
            return;
        }
        Customer customer = customerDAO.findById(id);
        if (customer == null) {
            redirectWithFlash(request, response, "error", "Customer not found.");
            return;
        }
        if (customerDAO.hasRelatedRecords(id)) {
            redirectWithFlash(request, response, "error",
                "Cannot delete " + customer.getFullName() + " (" + customer.getCustomerCode() + ") because linked gold pledges, loans, or repayment history exist.");
            return;
        }
        customerDAO.delete(id);
        redirectWithFlash(request, response, "success",
            "Customer " + customer.getFullName() + " (" + customer.getCustomerCode() + ") deleted successfully.");
    }

    private String populateAndValidate(HttpServletRequest request, Customer c, Integer excludeId) throws SQLException {
        String fullName = ValidationUtil.trimToNull(request.getParameter("fullName"));
        LocalDate dob = ValidationUtil.parseDate(request.getParameter("dateOfBirth"));
        String gender = ValidationUtil.trimToNull(request.getParameter("gender"));
        String phone = ValidationUtil.trimToNull(request.getParameter("phone"));
        String email = ValidationUtil.trimToNull(request.getParameter("email"));
        String address = ValidationUtil.trimToNull(request.getParameter("address"));
        String idProofType = ValidationUtil.trimToNull(request.getParameter("idProofType"));
        String idProofRef = ValidationUtil.trimToNull(request.getParameter("idProofRef"));

        c.setFullName(fullName);
        c.setDateOfBirth(dob != null ? Date.valueOf(dob) : null);
        c.setGender(gender != null ? gender.toUpperCase() : null);
        c.setPhone(phone);
        c.setEmail(email);
        c.setAddress(address);
        c.setIdProofType(idProofType != null ? idProofType.toUpperCase() : "AADHAAR");
        c.setIdProofRef(idProofRef);

        if (fullName == null || fullName.length() < 2 || fullName.length() > 120) {
            return "Full name must be between 2 and 120 characters.";
        }
        if (dob == null || dob.isAfter(LocalDate.now().minusYears(18))) {
            return "Customer must be at least 18 years old with a valid date of birth.";
        }
        if (c.getGender() == null || !VALID_GENDERS.contains(c.getGender())) {
            return "Please select a valid gender.";
        }
        if (!ValidationUtil.isValidPhone(phone)) {
            return "Please enter a valid 10-digit Indian mobile number starting with 6-9.";
        }
        if (email != null && !ValidationUtil.isValidEmail(email)) {
            return "Please enter a valid email address.";
        }
        if (address == null || address.length() < 5) {
            return "Residential address must be at least 5 characters.";
        }
        if (!VALID_ID_TYPES.contains(c.getIdProofType())) {
            return "Please select a valid ID proof type.";
        }
        if (idProofRef == null || idProofRef.length() < 4 || idProofRef.length() > 60) {
            return "ID proof reference must be between 4 and 60 characters (store masked/reference ID only).";
        }
        if (customerDAO.existsByPhone(phone, excludeId)) {
            return "Another customer is already registered with phone number " + phone + ".";
        }
        if (email != null && customerDAO.existsByEmail(email, excludeId)) {
            return "Another customer is already registered with email " + email + ".";
        }
        return null;
    }

    private void redirectWithFlash(HttpServletRequest request, HttpServletResponse response, String type, String msg)
            throws IOException {
        HttpSession session = request.getSession();
        session.setAttribute("flash_" + type, msg);
        response.sendRedirect(request.getContextPath() + "/customers");
    }

    private void transferFlashMessages(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return;
        Object s = session.getAttribute("flash_success");
        if (s != null) {
            request.setAttribute("successMessage", s);
            session.removeAttribute("flash_success");
        }
        Object e = session.getAttribute("flash_error");
        if (e != null) {
            request.setAttribute("errorMessage", e);
            session.removeAttribute("flash_error");
        }
    }
}
