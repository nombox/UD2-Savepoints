package savepoints;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Ejercicio2 {

    private record Solicitud(int id, int idAlumno, int idCurso) {

    }

    private static final int ERROR_CLAVE_DUPLICADA = 1062;

    public static void procesarSolicitudes() throws SQLException {

        String sqlPendientes = "SELECT id, id_alumno, id_curso FROM solicitud"
                + " WHERE estado = 'PENDIENTE' ORDER BY fecha_solicitud, id";
        String sqlMatricula = "INSERT INTO matricula (id_alumno, id_curso, fecha)"
                + " VALUES (?, ?, ?)";
        String sqlPlaza = "UPDATE curso SET plazas_libres = plazas_libres - 1"
                + " WHERE id = ? AND plazas_libres > 0";
        String sqlAceptar = "UPDATE solicitud SET estado = 'ACEPTADA' WHERE id = ?";
        String sqlRechazar = "UPDATE solicitud SET estado = 'RECHAZADA', motivo = ?"
                + " WHERE id = ?";
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement psPendientes = con.prepareStatement(sqlPendientes); PreparedStatement psMatricula = con.prepareStatement(sqlMatricula); PreparedStatement psPlaza = con.prepareStatement(sqlPlaza); PreparedStatement psAceptar = con.prepareStatement(sqlAceptar); PreparedStatement psRechazar = con.prepareStatement(sqlRechazar);) {

                List<Solicitud> pendientes = new ArrayList<>();

                try (ResultSet rs = psPendientes.executeQuery()) {
                    while (rs.next()) {
                        pendientes.add(new Solicitud(rs.getInt("id"),
                                rs.getInt("id_alumno"),
                                rs.getInt("id_curso")));
                    }
                }

                for (Solicitud s : pendientes) {
                    Savepoint sp = con.setSavepoint();
                    try {
                        //INSERT matricula
                        psMatricula.setInt(1, s.idAlumno());
                        psMatricula.setInt(2, s.idCurso());
                        psMatricula.setObject(3, LocalDate.now());
                        psMatricula.executeUpdate();

                        // TODO: UPDATE curso (si != 1 -> throw new SQLException("Sin plazas libres"))
                        psPlaza.setInt(1, s.idCurso());
                        if (psPlaza.executeUpdate() != 1) {
                            throw new SQLException("Sin plazas libres");
                        }

                        //Update solicitud SET estado = "ACEPTADA"
                        psAceptar.setInt(1, s.id());
                        psAceptar.executeUpdate();

                        con.releaseSavepoint(sp);

                    } catch (SQLException ex) {
                        //Primero el rollback
                        con.rollback(sp);
                        String motivo = (ex.getErrorCode() == ERROR_CLAVE_DUPLICADA) // 1062 = clave duplicada en MySQL
                                ? "Ya matriculado en ese curso"
                                : ex.getMessage();
                        

                        psRechazar.setString(1, motivo);
                        psRechazar.setInt(2, s.id());

                        psRechazar.executeUpdate();
                    }

                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();
                System.out.println(ex.getMessage());

            } finally {
                con.setAutoCommit(true);
            }

        }//Try Connection
    }

    public static void main(String[] args) throws SQLException {
        procesarSolicitudes();
        Visor.mostrar("solicitud");
        Visor.mostrar("matricula");
        Visor.mostrar("curso");
    }
}
