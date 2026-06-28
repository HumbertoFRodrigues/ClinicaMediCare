package clinic.service;

import clinic.model.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Serviço de Base de Dados - gerencia todas as operações com SQLite.
 * Responsável por CRUD (Create, Read, Update, Delete) de Pacientes, Médicos e Consultas.
 */
public class DatabaseService {
    private final String dbUrl; // URL de ligação ao banco SQLite

    /**
     * Construtor que recebe o caminho do ficheiro de BD e inicializa as tabelas
     */
    public DatabaseService(String dbPath) {
        this.dbUrl = "jdbc:sqlite:" + dbPath;
        initDatabase(); // Cria as tabelas se não existirem
    }

    /**
     * Cria as tabelas da base de dados (Pacientes, Médicos, Consultas)
     * Se as tabelas já existem, não faz nada.
     */
    private void initDatabase() {
        try (Connection conn = DriverManager.getConnection(dbUrl)) {
            Statement stmt = conn.createStatement();
            
            // Tabela de Pacientes
            stmt.execute("CREATE TABLE IF NOT EXISTS patients (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "age INTEGER," +
                    "sex TEXT," +
                    "phone TEXT," +
                    "address TEXT)");
            
            // Tabela de Médicos
            stmt.execute("CREATE TABLE IF NOT EXISTS doctors (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "specialty TEXT," +
                    "phone TEXT," +
                    "schedule TEXT)");
            
            stmt.execute("CREATE TABLE IF NOT EXISTS appointments (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "patient_id INTEGER NOT NULL," +
                    "doctor_id INTEGER NOT NULL," +
                    "date_time TEXT NOT NULL," +
                    "status TEXT DEFAULT 'SCHEDULED'," +
                    "diagnosis TEXT," +
                    "observations TEXT," +
                    "prescription TEXT," +
                    "FOREIGN KEY(patient_id) REFERENCES patients(id)," +
                    "FOREIGN KEY(doctor_id) REFERENCES doctors(id))");
            
            stmt.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // PATIENTS
    public Patient addPatient(String name, int age, String sex, String phone, String address) {
        String sql = "INSERT INTO patients (name, age, sex, phone, address) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, age);
            pstmt.setString(3, sex);
            pstmt.setString(4, phone);
            pstmt.setString(5, address);
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                return new Patient(id, name, age, sex, phone, address);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updatePatient(Patient p) {
        String sql = "UPDATE patients SET name=?, age=?, sex=?, phone=?, address=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getName());
            pstmt.setInt(2, p.getAge());
            pstmt.setString(3, p.getSex());
            pstmt.setString(4, p.getPhone());
            pstmt.setString(5, p.getAddress());
            pstmt.setInt(6, p.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean removePatient(int id) {
        String sql = "DELETE FROM patients WHERE id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Patient> listPatients() {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Patient(rs.getInt("id"), rs.getString("name"), rs.getInt("age"),
                        rs.getString("sex"), rs.getString("phone"), rs.getString("address")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Optional<Patient> findPatient(int id) {
        String sql = "SELECT * FROM patients WHERE id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(new Patient(rs.getInt("id"), rs.getString("name"), rs.getInt("age"),
                        rs.getString("sex"), rs.getString("phone"), rs.getString("address")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public List<Patient> searchPatients(String query) {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients WHERE name LIKE ? OR id LIKE ?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + query + "%");
            pstmt.setString(2, "%" + query + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Patient(rs.getInt("id"), rs.getString("name"), rs.getInt("age"),
                        rs.getString("sex"), rs.getString("phone"), rs.getString("address")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // DOCTORS
    public Doctor addDoctor(String name, String specialty, String phone, String schedule) {
        String sql = "INSERT INTO doctors (name, specialty, phone, schedule) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name);
            pstmt.setString(2, specialty);
            pstmt.setString(3, phone);
            pstmt.setString(4, schedule);
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                return new Doctor(id, name, specialty, phone, schedule);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateDoctor(Doctor d) {
        String sql = "UPDATE doctors SET name=?, specialty=?, phone=?, schedule=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, d.getName());
            pstmt.setString(2, d.getSpecialty());
            pstmt.setString(3, d.getPhone());
            pstmt.setString(4, d.getSchedule());
            pstmt.setInt(5, d.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean removeDoctor(int id) {
        String sql = "DELETE FROM doctors WHERE id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Doctor> listDoctors() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Doctor(rs.getInt("id"), rs.getString("name"), rs.getString("specialty"),
                        rs.getString("phone"), rs.getString("schedule")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Optional<Doctor> findDoctor(int id) {
        String sql = "SELECT * FROM doctors WHERE id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(new Doctor(rs.getInt("id"), rs.getString("name"), rs.getString("specialty"),
                        rs.getString("phone"), rs.getString("schedule")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public List<Doctor> searchDoctors(String query) {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM doctors WHERE name LIKE ? OR specialty LIKE ? OR id LIKE ?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + query + "%");
            pstmt.setString(2, "%" + query + "%");
            pstmt.setString(3, "%" + query + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Doctor(rs.getInt("id"), rs.getString("name"), rs.getString("specialty"),
                        rs.getString("phone"), rs.getString("schedule")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // APPOINTMENTS
    public Appointment scheduleAppointment(int patientId, int doctorId, LocalDateTime dateTime) {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, date_time) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, patientId);
            pstmt.setInt(2, doctorId);
            pstmt.setString(3, dateTime.toString());
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                return new Appointment(id, patientId, doctorId, dateTime);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean cancelAppointment(int id) {
        String sql = "UPDATE appointments SET status=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "CANCELLED");
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean rescheduleAppointment(int id, LocalDateTime newDateTime) {
        String sql = "UPDATE appointments SET date_time=?, status=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newDateTime.toString());
            pstmt.setString(2, "SCHEDULED");
            pstmt.setInt(3, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean completeAppointment(int id, String diagnosis, String observations, String prescription) {
        String sql = "UPDATE appointments SET status=?, diagnosis=?, observations=?, prescription=? WHERE id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "COMPLETED");
            pstmt.setString(2, diagnosis);
            pstmt.setString(3, observations);
            pstmt.setString(4, prescription);
            pstmt.setInt(5, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Appointment> listAppointments() {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM appointments";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Appointment a = new Appointment(rs.getInt("id"), rs.getInt("patient_id"), rs.getInt("doctor_id"),
                        LocalDateTime.parse(rs.getString("date_time")));
                a.setStatus(AppointmentStatus.valueOf(rs.getString("status")));
                a.setDiagnosis(rs.getString("diagnosis"));
                a.setObservations(rs.getString("observations"));
                a.setPrescription(rs.getString("prescription"));
                list.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Appointment> appointmentsByPatient(int patientId) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM appointments WHERE patient_id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, patientId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Appointment a = new Appointment(rs.getInt("id"), rs.getInt("patient_id"), rs.getInt("doctor_id"),
                        LocalDateTime.parse(rs.getString("date_time")));
                a.setStatus(AppointmentStatus.valueOf(rs.getString("status")));
                a.setDiagnosis(rs.getString("diagnosis"));
                a.setObservations(rs.getString("observations"));
                a.setPrescription(rs.getString("prescription"));
                list.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Appointment> appointmentsByDoctor(int doctorId) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT * FROM appointments WHERE doctor_id=?";
        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, doctorId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Appointment a = new Appointment(rs.getInt("id"), rs.getInt("patient_id"), rs.getInt("doctor_id"),
                        LocalDateTime.parse(rs.getString("date_time")));
                a.setStatus(AppointmentStatus.valueOf(rs.getString("status")));
                a.setDiagnosis(rs.getString("diagnosis"));
                a.setObservations(rs.getString("observations"));
                a.setPrescription(rs.getString("prescription"));
                list.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
