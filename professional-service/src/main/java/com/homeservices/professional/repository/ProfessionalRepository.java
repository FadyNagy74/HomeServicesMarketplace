package com.homeservices.professional.repository;

import com.homeservices.professional.entity.ServiceOffer;
import com.homeservices.professional.entity.ServiceRequest;
import com.homeservices.professional.Results.Result;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ProfessionalRepository {

    private final DataSource dataSource;

    public ProfessionalRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Result addServiceOffer(ServiceOffer offer) {
        String sql = "INSERT INTO service_offers (professional_id, price, available_date, category, status, description) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, offer.getProfessionalId());
            preparedStatement.setBigDecimal(2, offer.getPrice());
            preparedStatement.setDate(3, java.sql.Date.valueOf(offer.getAvailableDate()));
            preparedStatement.setString(4, offer.getCategory());
            preparedStatement.setString(5, offer.getStatus());
            preparedStatement.setString(6, offer.getDescription());
            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                return new Result(true, "Service offer created successfully");
            } else {
                return new Result(false, "Failed to create service offer");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public boolean hasActiveOfferOnDate(Integer professionalId, LocalDate availableDate) {
        String sql = "SELECT 1 FROM service_offers WHERE professional_id = ? AND available_date = ? AND status = 'ACTIVE'";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, professionalId);
            preparedStatement.setDate(2, java.sql.Date.valueOf(availableDate));
            try (java.sql.ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection error while checking active offers", e);
        }
    }

    public List<ServiceOffer> getActiveOffersByProfessional(Integer professionalId) {
        List<ServiceOffer> offers = new ArrayList<>();
        String sql = "SELECT * FROM service_offers WHERE professional_id = ? AND status = 'ACTIVE'";

        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, professionalId);

            try (java.sql.ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    ServiceOffer offer = new ServiceOffer();
                    offer.setId(resultSet.getInt("id"));
                    offer.setProfessionalId(resultSet.getInt("professional_id"));
                    offer.setPrice(resultSet.getBigDecimal("price"));
                    offer.setAvailableDate(resultSet.getDate("available_date").toLocalDate());
                    offer.setCategory(resultSet.getString("category"));
                    offer.setStatus(resultSet.getString("status"));
                    offer.setDescription(resultSet.getString("description"));

                    offers.add(offer);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection error while fetching offers by professional", e);
        }

        return offers;
    }

    public ServiceOffer getOfferById(Integer id) {
        String sql = "SELECT * FROM service_offers WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            try (java.sql.ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    ServiceOffer offer = new ServiceOffer();
                    offer.setId(resultSet.getInt("id"));
                    offer.setProfessionalId(resultSet.getInt("professional_id"));
                    offer.setPrice(resultSet.getBigDecimal("price"));
                    offer.setAvailableDate(resultSet.getDate("available_date").toLocalDate());
                    offer.setCategory(resultSet.getString("category"));
                    offer.setStatus(resultSet.getString("status"));
                    offer.setDescription(resultSet.getString("description"));
                    return offer;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection error while fetching offer by ID", e);
        }
        return null;
    }

    public Result updatePricingAndAvailability(ServiceOffer offer) {
        String sql = "UPDATE service_offers SET price = ?, available_date = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setBigDecimal(1, offer.getPrice());
            preparedStatement.setDate(2, java.sql.Date.valueOf(offer.getAvailableDate()));
            preparedStatement.setInt(3, offer.getId());

            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                return new Result(true, "Pricing and availability updated successfully.");
            } else {
                return new Result(false, "Failed to update service offer.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public Result updateStatus(String status, int id) {
        String sql = "UPDATE service_offers SET status = ? WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, status);
            preparedStatement.setInt(2, id);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                return new Result(true, "Status updated successfully.");
            } else {
                return new Result(false, "Failed to update status.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public List<ServiceOffer> getActiveOffersByCategory(String category) {
        String sql = "select * from service_offers where category = ? and status = 'ACTIVE' and available_date >= CURRENT_DATE";
        List<ServiceOffer> offers = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, category);
            try (java.sql.ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    ServiceOffer offer = new ServiceOffer();
                    offer.setId(resultSet.getInt("id"));
                    offer.setProfessionalId(resultSet.getInt("professional_id"));
                    offer.setPrice(resultSet.getBigDecimal("price"));
                    offer.setAvailableDate(resultSet.getDate("available_date").toLocalDate());
                    offer.setCategory(resultSet.getString("category"));
                    offer.setStatus(resultSet.getString("status"));
                    offer.setDescription(resultSet.getString("description"));
                    offers.add(offer);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection error while fetching active offers", e);
        }
        return offers;
    }

    public Result addCategory(String category) {
        String sql = "insert into categories (name) values(?)";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, category);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                return new Result(true, "Category added successfully.");
            } else {
                return new Result(false, "Failed to add category.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public List<String> getAllCategories() {
        String sql = "select * from categories";
        List<String> categories = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            try (java.sql.ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    categories.add(resultSet.getString("name"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection error while fetching categories", e);
        }
        return categories;
    }

    public Result addServiceRequest(ServiceRequest serviceRequest) {
        String sql = "insert into service_requests (customer_id, service_category, required_price, required_date, status)"
                + " values (?, ?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, serviceRequest.getCustomerId());
            preparedStatement.setString(2, serviceRequest.getServiceCategory());
            preparedStatement.setBigDecimal(3, serviceRequest.getRequiredPrice());
            preparedStatement.setDate(4, java.sql.Date.valueOf(serviceRequest.getRequiredDate()));
            preparedStatement.setString(5, serviceRequest.getStatus());
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                return new Result(true, "Service request added successfully.");
            } else {
                return new Result(false, "Failed to add service request.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new Result(false, "Database error: " + e.getMessage());
        }
    }

    public ServiceRequest getRequestById(Integer requestId) {
        String sql = "SELECT * FROM service_requests WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, requestId);
            java.sql.ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                ServiceRequest request = new ServiceRequest();
                request.setId(resultSet.getInt("id"));
                request.setCustomerId(resultSet.getInt("customer_id"));
                request.setServiceCategory(resultSet.getString("service_category"));
                request.setRequiredPrice(resultSet.getBigDecimal("required_price"));
                request.setRequiredDate(resultSet.getDate("required_date").toLocalDate());
                request.setStatus(resultSet.getString("status"));
                return request;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection error while fetching request", e);
        }
        return null;
    }

    public List<ServiceOffer> getMatchingOffers(String category, LocalDate date, BigDecimal price) {
        String sql = "select * from service_offers where category = ? and available_date = ? and price <= ? and status = 'ACTIVE'";
        List<ServiceOffer> offers = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, category);
            preparedStatement.setDate(2, java.sql.Date.valueOf(date));
            preparedStatement.setBigDecimal(3, price);
            java.sql.ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                ServiceOffer offer = new ServiceOffer();
                offer.setId(resultSet.getInt("id"));
                offer.setProfessionalId(resultSet.getInt("professional_id"));
                offer.setPrice(resultSet.getBigDecimal("price"));
                offer.setAvailableDate(resultSet.getDate("available_date").toLocalDate());
                offer.setCategory(resultSet.getString("category"));
                offer.setStatus(resultSet.getString("status"));
                offer.setDescription(resultSet.getString("description"));
                offers.add(offer);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection error while fetching offers", e);
        }
        return offers;
    }

    public ServiceOffer getMatchingActiveOffer(Integer professionalId, String category, LocalDate date, BigDecimal price) {
    String sql = "SELECT * FROM service_offers WHERE professional_id = ? AND category = ? AND available_date = ? AND price <= ? AND status = 'ACTIVE' LIMIT 1";
    try (Connection connection = dataSource.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
        preparedStatement.setInt(1, professionalId);
        preparedStatement.setString(2, category);
        preparedStatement.setDate(3, java.sql.Date.valueOf(date));
        preparedStatement.setBigDecimal(4, price);
        try (java.sql.ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                ServiceOffer offer = new ServiceOffer();
                offer.setId(resultSet.getInt("id"));
                offer.setProfessionalId(resultSet.getInt("professional_id"));
                offer.setPrice(resultSet.getBigDecimal("price"));
                offer.setAvailableDate(resultSet.getDate("available_date").toLocalDate());
                offer.setCategory(resultSet.getString("category"));
                offer.setStatus(resultSet.getString("status"));
                offer.setDescription(resultSet.getString("description"));
                return offer;
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        throw new RuntimeException("Database connection error while fetching matching offer", e);
    }
    return null;
}

    public boolean hasPendingRequest(Integer customerId, String lowerCase, LocalDate date) {
        String sql = "SELECT 1 FROM service_requests WHERE customer_id = ? AND service_category = ? AND required_date = ? AND status = 'PENDING'";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, customerId);
            preparedStatement.setString(2, lowerCase);
            preparedStatement.setDate(3, java.sql.Date.valueOf(date));
            try (java.sql.ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return true;
                } else {
                    return false;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection error while checking pending requests", e);
        }
    }

    public boolean updateRequestStatus(Integer requestId, String status) {
        String sql = "UPDATE service_requests SET status = ? WHERE id = ? AND status = 'PENDING'";
        try (Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, status);
            preparedStatement.setInt(2, requestId);
            int rowsAffected = preparedStatement.executeUpdate();
            if (rowsAffected > 0) {
                return true;
            } else {
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Database connection error while updating request status", e);
        }
    }
}