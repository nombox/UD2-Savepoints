package savepoints;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.time.LocalDate;

public class Ejercicio1 {

    public static void registrarAlumnoConMatricula(String dni, String nombre,
            String email, int idCurso) throws SQLException {

        String sqlAlumno = "INSERT INTO alumno (dni, nombre, email) VALUES (?, ?, ?)";
        String sqlMatricula = "INSERT INTO matricula (id_alumno, id_curso, fecha)"
                + " VALUES (?, ?, ?)";
        String sqlPlaza = "UPDATE curso SET plazas_libres = plazas_libres - 1"
                + " WHERE id = ? AND plazas_libres > 0";

    }

    public static void main(String[] args) throws SQLException {
        registrarAlumnoConMatricula("55555555E", "Eva Castro", "eva@academia.gal", 1);
        registrarAlumnoConMatricula("66666666F", "Fran Gil", "fran@academia.gal", 2);
        registrarAlumnoConMatricula("11111111A", "Gael Pazos", "gael@academia.gal", 3);

        Visor.mostrar("alumno");
        Visor.mostrar("matricula");
        Visor.mostrar("curso");
    }
}
