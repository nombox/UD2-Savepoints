package savepoints;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Ejercicio2 {

    private record Solicitud(int id, int idAlumno, int idCurso) { }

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
    }

    public static void main(String[] args) throws SQLException {
        procesarSolicitudes();
        Visor.mostrar("solicitud");
        Visor.mostrar("matricula");
        Visor.mostrar("curso");
    }
}
