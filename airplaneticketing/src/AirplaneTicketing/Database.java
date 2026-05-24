package AirplaneTicketing;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Database {

    // ── Config ────────────────────────────────────────────────────────────────
    static final String DB_URL = "jdbc:mysql://localhost:3306/airline_db";
    static final String USER   = "root";
    static final String PASS   = "";

    static Connection connect() throws SQLException {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) { throw new SQLException("Driver not found.", e); }
        return DriverManager.getConnection(DB_URL, USER, PASS);
    }

    // ── Password hashing ──────────────────────────────────────────────────────
    static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available.", e);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // RECORDS
    // ══════════════════════════════════════════════════════════════════════════

    public static class User {
        public int id;
        public String username, role, fullName, birthdate, gender, address, email;
        User(ResultSet rs) throws SQLException {
            id        = rs.getInt("id");
            username  = rs.getString("username");
            role      = rs.getString("role");
            fullName  = rs.getString("full_name");
            birthdate = rs.getString("birthdate");
            gender    = rs.getString("gender");
            address   = rs.getString("address");
            email     = rs.getString("email");
        }
    }

    public static class Flight {
        public int id, seats;
        public String flightNo, origin, destination, departure;
        public double price;
        Flight(ResultSet rs) throws SQLException {
            id          = rs.getInt("id");
            flightNo    = rs.getString("flight_no");
            origin      = rs.getString("origin");
            destination = rs.getString("destination");
            departure   = rs.getString("departure");
            seats       = rs.getInt("seats");
            price       = rs.getDouble("price");
        }
        /** Departure date portion only (YYYY-MM-DD) */
        public String departureDate() {
            return departure != null && departure.length() >= 10 ? departure.substring(0, 10) : departure;
        }
        /** Departure time portion only (HH:MM) */
        public String departureTime() {
            return departure != null && departure.length() >= 16 ? departure.substring(11, 16) : "";
        }
        @Override public String toString() {
            return flightNo + "  |  " + origin + " → " + destination +
                   "  |  " + departure + "  |  " + seats + " seats  |  ₱" + String.format("%.2f", price);
        }
    }

    public static class Booking {
        public int id, flightId, userId;
        public String passengerName, seatNo, status, bookedAt;
        // joined from flights
        public String flightNo, origin, destination, departure;
        public double price;

        Booking(ResultSet rs) throws SQLException {
            id            = rs.getInt("b.id");
            flightId      = rs.getInt("b.flight_id");
            userId        = rs.getInt("b.user_id");
            passengerName = rs.getString("b.passenger_name");
            seatNo        = rs.getString("b.seat_no");
            status        = rs.getString("b.status");
            bookedAt      = rs.getString("b.booked_at");
            flightNo      = rs.getString("f.flight_no");
            origin        = rs.getString("f.origin");
            destination   = rs.getString("f.destination");
            departure     = rs.getString("f.departure");
            price         = rs.getDouble("f.price");
        }
        public String route()         { return origin + " → " + destination; }
        public String departureDate() { return departure != null && departure.length() >= 10 ? departure.substring(0, 10) : departure; }
        public String departureTime() { return departure != null && departure.length() >= 16 ? departure.substring(11, 16) : ""; }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // AUTH
    // ══════════════════════════════════════════════════════════════════════════

    public static User loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new User(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public static boolean registerUser(String username, String password,
                                String fullName, String birthdate,
                                String gender, String address, String email) {
        String sql = "INSERT INTO users (username,password,role,full_name,birthdate,gender,address,email) "
                   + "VALUES (?,?,'client',?,?,?,?,?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ps.setString(3, fullName.isEmpty()             ? null : fullName);
            ps.setString(4, birthdate.isEmpty()            ? null : birthdate);
            ps.setString(5, "Select…".equals(gender)       ? null : gender);
            ps.setString(6, address.isEmpty()              ? null : address);
            ps.setString(7, email.isEmpty()                ? null : email);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Update profile fields for a user. Returns true on success. */
    public static boolean updateUser(int userId, String fullName, String email,
                              String address, String gender, String birthdate) {
        String sql = "UPDATE users SET full_name=?, email=?, address=?, gender=?, birthdate=? WHERE id=?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, address);
            ps.setString(4, gender);
            ps.setString(5, birthdate);
            ps.setInt(6, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // FLIGHTS
    // ══════════════════════════════════════════════════════════════════════════

    public static List<Flight> getAllFlights() {
        List<Flight> list = new ArrayList<>();
        try (Connection c = connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM flights ORDER BY departure")) {
            while (rs.next()) list.add(new Flight(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static List<Flight> searchFlights(String origin, String destination) {
        List<Flight> list = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE origin LIKE ? AND destination LIKE ? ORDER BY departure";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + origin + "%");
            ps.setString(2, "%" + destination + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Flight(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Returns true if seat_no is already taken on that flight. */
    public static boolean isSeatTaken(int flightId, String seatNo) {
        String sql = "SELECT 1 FROM bookings WHERE flight_id=? AND seat_no=? AND status != 'cancelled'";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, flightId);
            ps.setString(2, seatNo);
            return ps.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // BOOKINGS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Creates a booking and a payment record in one transaction.
     * @return generated booking id, or -1 on failure.
     */
    public static int bookFlight(int flightId, int userId, String passengerName,
                          String seatNo, String paymentMethod) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);

            // 1. Decrement seat (fails if 0 seats left)
            PreparedStatement dec = c.prepareStatement(
                "UPDATE flights SET seats = seats - 1 WHERE id = ? AND seats > 0");
            dec.setInt(1, flightId);
            if (dec.executeUpdate() == 0) { c.rollback(); return -1; }

            // 2. Insert booking
            PreparedStatement ins = c.prepareStatement(
                "INSERT INTO bookings (flight_id, user_id, passenger_name, seat_no) VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            ins.setInt(1, flightId);
            ins.setInt(2, userId);
            ins.setString(3, passengerName);
            ins.setString(4, seatNo);
            ins.executeUpdate();
            ResultSet keys = ins.getGeneratedKeys();
            if (!keys.next()) { c.rollback(); return -1; }
            int bookingId = keys.getInt(1);

            // 3. Get flight price for payment record
            PreparedStatement price = c.prepareStatement("SELECT price FROM flights WHERE id=?");
            price.setInt(1, flightId);
            ResultSet priceRs = price.executeQuery();
            double amount = priceRs.next() ? priceRs.getDouble("price") : 0;

            // 4. Insert payment
            PreparedStatement pay = c.prepareStatement(
                "INSERT INTO payments (booking_id, amount, method, status) VALUES (?,?,?,'paid')");
            pay.setInt(1, bookingId);
            pay.setDouble(2, amount);
            pay.setString(3, paymentMethod);
            pay.executeUpdate();

            c.commit();
            return bookingId;

        } catch (SQLException e) { e.printStackTrace(); return -1; }
    }

    /** Returns all bookings for a specific user, newest first. */
    public static List<Booking> getBookingsForUser(int userId) {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.id, b.flight_id, b.user_id, b.passenger_name, b.seat_no, "
                   + "b.status, b.booked_at, "
                   + "f.flight_no, f.origin, f.destination, f.departure, f.price "
                   + "FROM bookings b JOIN flights f ON b.flight_id = f.id "
                   + "WHERE b.user_id = ? ORDER BY b.booked_at DESC";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Booking(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Cancel a booking: sets status = 'cancelled', restores seat, marks payment refunded. */
    public static boolean cancelBooking(int bookingId) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);

            // Get flight_id
            PreparedStatement get = c.prepareStatement(
                "SELECT flight_id FROM bookings WHERE id=? AND status='confirmed'");
            get.setInt(1, bookingId);
            ResultSet rs = get.executeQuery();
            if (!rs.next()) { c.rollback(); return false; }
            int flightId = rs.getInt("flight_id");

            // Cancel booking
            PreparedStatement upd = c.prepareStatement(
                "UPDATE bookings SET status='cancelled' WHERE id=?");
            upd.setInt(1, bookingId);
            upd.executeUpdate();

            // Restore seat
            PreparedStatement seat = c.prepareStatement(
                "UPDATE flights SET seats = seats + 1 WHERE id=?");
            seat.setInt(1, flightId);
            seat.executeUpdate();

            // Mark payment refunded
            PreparedStatement pay = c.prepareStatement(
                "UPDATE payments SET status='refunded' WHERE booking_id=?");
            pay.setInt(1, bookingId);
            pay.executeUpdate();

            c.commit();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /**
     * Rebook: changes the flight on an existing booking.
     * Old seat is restored on old flight; new seat taken on new flight.
     * Returns true on success.
     */
    public static boolean rebookFlight(int bookingId, int newFlightId, String newSeatNo) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);

            // Get current flight_id
            PreparedStatement get = c.prepareStatement(
                "SELECT flight_id FROM bookings WHERE id=? AND status='confirmed'");
            get.setInt(1, bookingId);
            ResultSet rs = get.executeQuery();
            if (!rs.next()) { c.rollback(); return false; }
            int oldFlightId = rs.getInt("flight_id");

            // Restore seat on old flight
            PreparedStatement restore = c.prepareStatement(
                "UPDATE flights SET seats = seats + 1 WHERE id=?");
            restore.setInt(1, oldFlightId);
            restore.executeUpdate();

            // Decrement seat on new flight
            PreparedStatement dec = c.prepareStatement(
                "UPDATE flights SET seats = seats - 1 WHERE id=? AND seats > 0");
            dec.setInt(1, newFlightId);
            if (dec.executeUpdate() == 0) { c.rollback(); return false; }

            // Update booking
            PreparedStatement upd = c.prepareStatement(
                "UPDATE bookings SET flight_id=?, seat_no=? WHERE id=?");
            upd.setInt(1, newFlightId);
            upd.setString(2, newSeatNo);
            upd.setInt(3, bookingId);
            upd.executeUpdate();

            c.commit();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ADMIN helpers (unchanged)
    // ══════════════════════════════════════════════════════════════════════════

    public static List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT b.id, b.flight_id, b.user_id, b.passenger_name, b.seat_no, "
                   + "b.status, b.booked_at, "
                   + "f.flight_no, f.origin, f.destination, f.departure, f.price "
                   + "FROM bookings b JOIN flights f ON b.flight_id = f.id "
                   + "ORDER BY b.booked_at DESC";
        try (Connection c = connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new Booking(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static boolean addFlight(String flightNo, String origin, String destination,
                             String departure, int seats, double price) {
        String sql = "INSERT INTO flights (flight_no,origin,destination,departure,seats,price) VALUES (?,?,?,?,?,?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, flightNo); ps.setString(2, origin); ps.setString(3, destination);
            ps.setString(4, departure); ps.setInt(5, seats); ps.setDouble(6, price);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public static boolean deleteFlight(int flightId) {
        try (Connection c = connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM flights WHERE id=?")) {
            ps.setInt(1, flightId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public static List<User> getClientUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'client' ORDER BY username";
        try (Connection c = connect();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new User(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}
