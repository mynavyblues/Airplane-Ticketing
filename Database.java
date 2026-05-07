// import java.sql.*;
// import java.util.ArrayList;
// import java.util.List;

// public class Database {

//     // ── Config ── edit these ───────────────────────────────────────────────
//     static final String DB_URL = "jdbc:mysql://localhost:3306/airline_db?useSSL=false&serverTimezone=UTC";
//     static final String USER   = "root";
//     static final String PASS   = "";
//     // ───────────────────────────────────────────────────────────────────────

//     static Connection connect() throws SQLException {
//         try { Class.forName("com.mysql.cj.jdbc.Driver"); }
//         catch (ClassNotFoundException e) { throw new SQLException("Driver not found.", e); }
//         return DriverManager.getConnection(DB_URL, USER, PASS);
//     }

//     // ── Flight row (simple record-like class) ──────────────────────────────
//     static class Flight {
//         int id; String flightNo, origin, destination, departure;
//         int seats; double price;

//         Flight(ResultSet rs) throws SQLException {
//             id          = rs.getInt("id");
//             flightNo    = rs.getString("flight_no");
//             origin      = rs.getString("origin");
//             destination = rs.getString("destination");
//             departure   = rs.getString("departure");
//             seats       = rs.getInt("seats");
//             price       = rs.getDouble("price");
//         }

//         @Override public String toString() {
//             return flightNo + "  |  " + origin + " → " + destination +
//                    "  |  " + departure + "  |  " + seats + " seats  |  ₱" + String.format("%.2f", price);
//         }
//     }

//     // ── Booking row ────────────────────────────────────────────────────────
//     static class Booking {
//         int id, flightId; String passenger, seatNo, bookedAt, flightNo, route;

//         Booking(ResultSet rs) throws SQLException {
//             id        = rs.getInt("b.id");
//             flightId  = rs.getInt("flight_id");
//             passenger = rs.getString("passenger");
//             seatNo    = rs.getString("seat_no");
//             bookedAt  = rs.getString("booked_at");
//             flightNo  = rs.getString("flight_no");
//             route     = rs.getString("origin") + " → " + rs.getString("destination");
//         }
//     }

//     // ── Queries ────────────────────────────────────────────────────────────

//     static List<Flight> getAllFlights() {
//         List<Flight> list = new ArrayList<>();
//         try (Connection c = connect();
//              Statement st = c.createStatement();
//              ResultSet rs = st.executeQuery("SELECT * FROM flights ORDER BY departure")) {
//             while (rs.next()) list.add(new Flight(rs));
//         } catch (SQLException e) { e.printStackTrace(); }
//         return list;
//     }

//     static List<Flight> searchFlights(String origin, String destination) {
//         List<Flight> list = new ArrayList<>();
//         String sql = "SELECT * FROM flights WHERE origin LIKE ? AND destination LIKE ? ORDER BY departure";
//         try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
//             ps.setString(1, "%" + origin + "%");
//             ps.setString(2, "%" + destination + "%");
//             ResultSet rs = ps.executeQuery();
//             while (rs.next()) list.add(new Flight(rs));
//         } catch (SQLException e) { e.printStackTrace(); }
//         return list;
//     }

//     static List<Booking> getAllBookings() {
//         List<Booking> list = new ArrayList<>();
//         String sql = """
//             SELECT b.id, b.flight_id, b.passenger, b.seat_no, b.booked_at,
//                    f.flight_no, f.origin, f.destination
//             FROM bookings b JOIN flights f ON b.flight_id = f.id
//             ORDER BY b.booked_at DESC
//             """;
//         try (Connection c = connect();
//              Statement st = c.createStatement();
//              ResultSet rs = st.executeQuery(sql)) {
//             while (rs.next()) list.add(new Booking(rs));
//         } catch (SQLException e) { e.printStackTrace(); }
//         return list;
//     }

//     /** Returns generated booking id, or -1 on failure. */
//     static int bookFlight(int flightId, String passengerName, String seatNo) {
//         // Check seat availability first
//         try (Connection c = connect()) {
//             // Decrement seat count
//             PreparedStatement dec = c.prepareStatement(
//                 "UPDATE flights SET seats = seats - 1 WHERE id = ? AND seats > 0");
//             dec.setInt(1, flightId);
//             if (dec.executeUpdate() == 0) return -1; // no seats

//             // Insert booking
//             PreparedStatement ins = c.prepareStatement(
//                 "INSERT INTO bookings (flight_id, passenger, seat_no) VALUES (?, ?, ?)",
//                 Statement.RETURN_GENERATED_KEYS);
//             ins.setInt(1, flightId);
//             ins.setString(2, passengerName);
//             ins.setString(3, seatNo);
//             ins.executeUpdate();
//             ResultSet keys = ins.getGeneratedKeys();
//             return keys.next() ? keys.getInt(1) : -1;

//         } catch (SQLException e) { e.printStackTrace(); return -1; }
//     }

//     static boolean cancelBooking(int bookingId) {
//         try (Connection c = connect()) {
//             // Get flight id first to restore seat
//             PreparedStatement get = c.prepareStatement(
//                 "SELECT flight_id FROM bookings WHERE id = ?");
//             get.setInt(1, bookingId);
//             ResultSet rs = get.executeQuery();
//             if (!rs.next()) return false;
//             int flightId = rs.getInt("flight_id");

//             // Delete booking
//             PreparedStatement del = c.prepareStatement("DELETE FROM bookings WHERE id = ?");
//             del.setInt(1, bookingId);
//             del.executeUpdate();

//             // Restore seat
//             PreparedStatement inc = c.prepareStatement(
//                 "UPDATE flights SET seats = seats + 1 WHERE id = ?");
//             inc.setInt(1, flightId);
//             inc.executeUpdate();
//             return true;
//         } catch (SQLException e) { e.printStackTrace(); return false; }
//     }

//     static boolean addFlight(String flightNo, String origin, String destination,
//                               String departure, int seats, double price) {
//         String sql = "INSERT INTO flights (flight_no, origin, destination, departure, seats, price) VALUES (?,?,?,?,?,?)";
//         try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
//             ps.setString(1, flightNo);
//             ps.setString(2, origin);
//             ps.setString(3, destination);
//             ps.setString(4, departure);
//             ps.setInt(5, seats);
//             ps.setDouble(6, price);
//             return ps.executeUpdate() > 0;
//         } catch (SQLException e) { e.printStackTrace(); return false; }
//     }

//     static boolean deleteFlight(int flightId) {
//         try (Connection c = connect(); PreparedStatement ps =
//              c.prepareStatement("DELETE FROM flights WHERE id = ?")) {
//             ps.setInt(1, flightId);
//             return ps.executeUpdate() > 0;
//         } catch (SQLException e) { e.printStackTrace(); return false; }
//     }
// }
