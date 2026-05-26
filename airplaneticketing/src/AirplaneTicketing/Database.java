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
        } catch (NoSuchAlgorithmException e) { throw new RuntimeException("SHA-256 not available.", e); }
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
        public String departureDate() { return departure != null && departure.length() >= 10 ? departure.substring(0, 10) : departure; }
        public String departureTime() { return departure != null && departure.length() >= 16 ? departure.substring(11, 16) : ""; }
        @Override public String toString() {
            return flightNo + "  |  " + origin + " → " + destination + "  |  " + departure + "  |  " + seats + " seats  |  ₱" + String.format("%.2f", price);
        }
    }

    public static class Booking {
        public int id, flightId, userId;
        public String passengerName, seatNo, status, bookedAt;
        // joined from flights
        public String flightNo, origin, destination, departure;
        public double price;
        // joined from payments
        public String paymentMethod, paymentRef, paymentStatus;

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
            // payment fields — populated by bookingsWithPayment() after construction
            paymentMethod = "—"; paymentRef = "—"; paymentStatus = "—";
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
            ps.setString(1, username); ps.setString(2, hashPassword(password));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new User(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public static boolean registerUser(String username, String password,
                                       String fullName, String birthdate,
                                       String gender, String address, String email) {
        String sql = "INSERT INTO users (username,password,role,full_name,birthdate,gender,address,email) VALUES (?,?,'client',?,?,?,?,?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username); ps.setString(2, hashPassword(password));
            ps.setString(3, fullName.isEmpty()        ? null : fullName);
            ps.setString(4, birthdate.isEmpty()       ? null : birthdate);
            ps.setString(5, "Select…".equals(gender)  ? null : gender);
            ps.setString(6, address.isEmpty()         ? null : address);
            ps.setString(7, email.isEmpty()           ? null : email);
            ps.executeUpdate(); return true;
        } catch (SQLIntegrityConstraintViolationException e) { return false; }
          catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public static boolean updateUser(int userId, String fullName, String email,
                                     String address, String gender, String birthdate) {
        String sql = "UPDATE users SET full_name=?, email=?, address=?, gender=?, birthdate=? WHERE id=?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, fullName); ps.setString(2, email); ps.setString(3, address);
            ps.setString(4, gender);   ps.setString(5, birthdate); ps.setInt(6, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // FLIGHTS
    // ══════════════════════════════════════════════════════════════════════════

    public static List<Flight> getAllFlights() {
        List<Flight> list = new ArrayList<>();
        try (Connection c = connect(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM flights ORDER BY departure")) {
            while (rs.next()) list.add(new Flight(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static List<Flight> searchFlights(String origin, String destination) {
        List<Flight> list = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE origin LIKE ? AND destination LIKE ? ORDER BY departure";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + origin + "%"); ps.setString(2, "%" + destination + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Flight(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static boolean isSeatTaken(int flightId, String seatNo) {
        String sql = "SELECT 1 FROM bookings WHERE flight_id=? AND seat_no=? AND status != 'cancelled'";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, flightId); ps.setString(2, seatNo);
            return ps.executeQuery().next();
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // BOOKINGS
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Client submits a booking with a payment reference number.
     * Booking status = 'pending_payment', payment status = 'pending'.
     * Seat is decremented immediately to hold it; if admin rejects, it must be restored via cancelBooking().
     * @return generated booking id, or -1 on failure.
     */
    public static int bookFlight(int flightId, int userId, String passengerName,
                                 String seatNo, String paymentMethod, String referenceNo) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);

            // 1. Decrement seat (holds it while payment is pending)
            PreparedStatement dec = c.prepareStatement(
                "UPDATE flights SET seats = seats - 1 WHERE id = ? AND seats > 0");
            dec.setInt(1, flightId);
            if (dec.executeUpdate() == 0) { c.rollback(); return -1; }

            // 2. Insert booking with status = pending_payment
            PreparedStatement ins = c.prepareStatement(
                "INSERT INTO bookings (flight_id, user_id, passenger_name, seat_no, status) VALUES (?,?,?,?,'pending_payment')",
                Statement.RETURN_GENERATED_KEYS);
            ins.setInt(1, flightId); ins.setInt(2, userId);
            ins.setString(3, passengerName); ins.setString(4, seatNo);
            ins.executeUpdate();
            ResultSet keys = ins.getGeneratedKeys();
            if (!keys.next()) { c.rollback(); return -1; }
            int bookingId = keys.getInt(1);

            // 3. Get flight price
            PreparedStatement pricePs = c.prepareStatement("SELECT price FROM flights WHERE id=?");
            pricePs.setInt(1, flightId);
            ResultSet priceRs = pricePs.executeQuery();
            double amount = priceRs.next() ? priceRs.getDouble("price") : 0;

            // 4. Insert payment with status = pending and reference_no
            PreparedStatement pay = c.prepareStatement(
                "INSERT INTO payments (booking_id, amount, method, reference_no, status) VALUES (?,?,?,?,'pending')");
            pay.setInt(1, bookingId); pay.setDouble(2, amount);
            pay.setString(3, paymentMethod);
            pay.setString(4, referenceNo.isBlank() ? null : referenceNo);
            pay.executeUpdate();

            c.commit();
            return bookingId;
        } catch (SQLException e) { e.printStackTrace(); return -1; }
    }

    /**
     * Admin confirms a pending_payment booking.
     * Sets booking status = 'confirmed', payment status = 'paid'.
     * @return true on success.
     */
    public static boolean confirmPayment(int bookingId) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);

            PreparedStatement upd = c.prepareStatement(
                "UPDATE bookings SET status='confirmed' WHERE id=? AND status='pending_payment'");
            upd.setInt(1, bookingId);
            if (upd.executeUpdate() == 0) { c.rollback(); return false; }

            PreparedStatement pay = c.prepareStatement(
                "UPDATE payments SET status='paid' WHERE booking_id=? AND status='pending'");
            pay.setInt(1, bookingId);
            pay.executeUpdate();

            c.commit();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /**
     * Admin rejects a pending_payment booking.
     * Sets booking status = 'cancelled', payment status = 'refunded', restores seat.
     */
    public static boolean rejectPayment(int bookingId) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);

            PreparedStatement get = c.prepareStatement(
                "SELECT flight_id FROM bookings WHERE id=? AND status='pending_payment'");
            get.setInt(1, bookingId);
            ResultSet rs = get.executeQuery();
            if (!rs.next()) { c.rollback(); return false; }
            int flightId = rs.getInt("flight_id");

            PreparedStatement upd = c.prepareStatement(
                "UPDATE bookings SET status='cancelled' WHERE id=?");
            upd.setInt(1, bookingId); upd.executeUpdate();

            PreparedStatement seat = c.prepareStatement(
                "UPDATE flights SET seats = seats + 1 WHERE id=?");
            seat.setInt(1, flightId); seat.executeUpdate();

            PreparedStatement pay = c.prepareStatement(
                "UPDATE payments SET status='refunded' WHERE booking_id=?");
            pay.setInt(1, bookingId); pay.executeUpdate();

            c.commit();
            return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Returns all pending_payment bookings for the admin confirmation queue. */
    public static List<Booking> getPendingBookings() {
        return bookingsWithPayment("WHERE b.status = 'pending_payment' ORDER BY b.booked_at ASC");
    }

    /** Returns all bookings for a specific user, newest first. */
    public static List<Booking> getBookingsForUser(int userId) {
        return bookingsWithPayment("WHERE b.user_id = " + userId + " ORDER BY b.booked_at DESC");
    }

    /** Returns all bookings (admin view), newest first. */
    public static List<Booking> getAllBookings() {
        return bookingsWithPayment("ORDER BY b.booked_at DESC");
    }

    // Shared booking query that left-joins payments so payment fields are always available.
    private static List<Booking> bookingsWithPayment(String whereClause) {
        List<Booking> list = new ArrayList<>();
        // Use explicit aliases so both the Booking constructor (reads b.* and f.*)
        // and the payment columns (pay_method, pay_ref, pay_status) are unambiguous.
        String sql = "SELECT b.id AS `b.id`, b.flight_id AS `b.flight_id`, "
                   + "b.user_id AS `b.user_id`, b.passenger_name AS `b.passenger_name`, "
                   + "b.seat_no AS `b.seat_no`, b.status AS `b.status`, b.booked_at AS `b.booked_at`, "
                   + "f.flight_no, f.origin, f.destination, f.departure, f.price, "
                   + "p.method AS pay_method, p.reference_no AS pay_ref, p.status AS pay_status "
                   + "FROM bookings b "
                   + "JOIN flights f ON b.flight_id = f.id "
                   + "LEFT JOIN payments p ON p.booking_id = b.id "
                   + whereClause;
        try (Connection c = connect(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Booking b = new Booking(rs);
                try { String v = rs.getString("pay_method"); b.paymentMethod = v != null ? v : "—"; } catch (SQLException ignored) {}
                try { String v = rs.getString("pay_ref");    b.paymentRef    = v != null ? v : "—"; } catch (SQLException ignored) {}
                try { String v = rs.getString("pay_status"); b.paymentStatus = v != null ? v : "—"; } catch (SQLException ignored) {}
                list.add(b);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    /** Cancel a confirmed booking: sets status = 'cancelled', restores seat, marks payment refunded. */
    public static boolean cancelBooking(int bookingId) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);

            // Works for both 'confirmed' and 'pending_payment' statuses
            PreparedStatement get = c.prepareStatement(
                "SELECT flight_id FROM bookings WHERE id=? AND status IN ('confirmed','pending_payment','reschedule_pending')");
            get.setInt(1, bookingId);
            ResultSet rs = get.executeQuery();
            if (!rs.next()) { c.rollback(); return false; }
            int flightId = rs.getInt("flight_id");

            PreparedStatement upd = c.prepareStatement("UPDATE bookings SET status='cancelled' WHERE id=?");
            upd.setInt(1, bookingId); upd.executeUpdate();

            PreparedStatement seat = c.prepareStatement("UPDATE flights SET seats = seats + 1 WHERE id=?");
            seat.setInt(1, flightId); seat.executeUpdate();

            PreparedStatement pay = c.prepareStatement("UPDATE payments SET status='refunded' WHERE booking_id=?");
            pay.setInt(1, bookingId); pay.executeUpdate();

            c.commit(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // ── Reschedule request record ──────────────────────────────────────────────
    public static class RescheduleRequest {
        public int    bookingId, userId, currentFlightId, newFlightId;
        public String passengerName, currentSeatNo, newSeatNo, bookedAt;
        public String currentFlightNo, currentOrigin, currentDestination, currentDeparture;
        public String newFlightNo,     newOrigin,     newDestination,     newDeparture;

        RescheduleRequest(ResultSet rs) throws SQLException {
            bookingId          = rs.getInt("b_id");
            userId             = rs.getInt("b_user_id");
            passengerName      = rs.getString("b_passenger");
            currentFlightId    = rs.getInt("b_flight_id");
            currentSeatNo      = rs.getString("b_seat_no");
            bookedAt           = rs.getString("b_booked_at");
            newFlightId        = rs.getInt("rfl_id");
            newSeatNo          = rs.getString("b_resc_seat");
            currentFlightNo    = rs.getString("cf_flight_no");
            currentOrigin      = rs.getString("cf_origin");
            currentDestination = rs.getString("cf_destination");
            currentDeparture   = rs.getString("cf_departure");
            newFlightNo        = rs.getString("nf_flight_no");
            newOrigin          = rs.getString("nf_origin");
            newDestination     = rs.getString("nf_destination");
            newDeparture       = rs.getString("nf_departure");
        }
        public String currentRoute() { return currentOrigin + " → " + currentDestination; }
        public String newRoute()     { return newOrigin     + " → " + newDestination;     }
    }

    /**
     * Client submits a reschedule request.
     * Sets status = 'reschedule_pending', stores requested flight + seat.
     * Does NOT move seats yet — seats are only moved when admin approves.
     */
    public static boolean requestReschedule(int bookingId, int newFlightId, String newSeatNo) {
        String sql = "UPDATE bookings "
                   + "SET status='reschedule_pending', "
                   + "    reschedule_flight_id=?, "
                   + "    reschedule_seat_no=? "
                   + "WHERE id=? AND status='confirmed'";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, newFlightId);
            ps.setString(2, newSeatNo);
            ps.setInt(3, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /**
     * Admin approves a reschedule request.
     * Restores seat on old flight, decrements on new flight, updates booking row,
     * clears reschedule fields, sets status back to 'confirmed'.
     */
    public static boolean approveReschedule(int bookingId) {
        try (Connection c = connect()) {
            c.setAutoCommit(false);

            // Fetch current and requested flight info
            PreparedStatement get = c.prepareStatement(
                "SELECT flight_id, reschedule_flight_id, reschedule_seat_no "
                + "FROM bookings WHERE id=? AND status='reschedule_pending'");
            get.setInt(1, bookingId);
            ResultSet rs = get.executeQuery();
            if (!rs.next()) { c.rollback(); return false; }
            int oldFlightId = rs.getInt("flight_id");
            int newFlightId = rs.getInt("reschedule_flight_id");
            String newSeat  = rs.getString("reschedule_seat_no");

            // Restore seat on old flight
            PreparedStatement restore = c.prepareStatement(
                "UPDATE flights SET seats = seats + 1 WHERE id=?");
            restore.setInt(1, oldFlightId); restore.executeUpdate();

            // Decrement seat on new flight
            PreparedStatement dec = c.prepareStatement(
                "UPDATE flights SET seats = seats - 1 WHERE id=? AND seats > 0");
            dec.setInt(1, newFlightId);
            if (dec.executeUpdate() == 0) { c.rollback(); return false; }

            // Update booking: apply new flight/seat, clear reschedule fields, confirm
            PreparedStatement upd = c.prepareStatement(
                "UPDATE bookings "
                + "SET flight_id=?, seat_no=?, status='confirmed', "
                + "    reschedule_flight_id=NULL, reschedule_seat_no=NULL "
                + "WHERE id=?");
            upd.setInt(1, newFlightId); upd.setString(2, newSeat); upd.setInt(3, bookingId);
            upd.executeUpdate();

            c.commit(); return true;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /**
     * Admin rejects a reschedule request.
     * Clears the reschedule fields, sets status back to 'confirmed' — no seat changes.
     */
    public static boolean rejectReschedule(int bookingId) {
        String sql = "UPDATE bookings "
                   + "SET status='confirmed', "
                   + "    reschedule_flight_id=NULL, "
                   + "    reschedule_seat_no=NULL "
                   + "WHERE id=? AND status='reschedule_pending'";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Returns all pending reschedule requests with both old and new flight details joined. */
    public static List<RescheduleRequest> getPendingReschedules() {
        List<RescheduleRequest> list = new ArrayList<>();
        String sql =
            "SELECT b.id AS b_id, b.user_id AS b_user_id, "
            + "b.passenger_name AS b_passenger, b.flight_id AS b_flight_id, "
            + "b.seat_no AS b_seat_no, b.booked_at AS b_booked_at, "
            + "b.reschedule_flight_id AS rfl_id, b.reschedule_seat_no AS b_resc_seat, "
            + "cf.flight_no AS cf_flight_no, cf.origin AS cf_origin, "
            + "cf.destination AS cf_destination, cf.departure AS cf_departure, "
            + "nf.id AS nf_id, nf.flight_no AS nf_flight_no, nf.origin AS nf_origin, "
            + "nf.destination AS nf_destination, nf.departure AS nf_departure "
            + "FROM bookings b "
            + "JOIN flights cf ON cf.id = b.flight_id "
            + "JOIN flights nf ON nf.id = b.reschedule_flight_id "
            + "WHERE b.status = 'reschedule_pending' "
            + "ORDER BY b.booked_at ASC";
        try (Connection c = connect(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new RescheduleRequest(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ADMIN helpers
    // ══════════════════════════════════════════════════════════════════════════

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
            ps.setInt(1, flightId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public static List<User> getClientUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'client' ORDER BY username";
        try (Connection c = connect(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new User(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }
}