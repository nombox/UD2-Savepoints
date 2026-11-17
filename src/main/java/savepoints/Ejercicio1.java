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

        /*
        1. El alumno se guarda siempre que sus datos sean válidos, aunque no se pueda matricular. 
        2. La matrícula (insertar en matricula y descontar una plaza en curso) solo se guarda si el cursotiene plazas libres. 
        3. Si el alumno no se puede dar de alta (DNI o email repetido), no se guarda nada.
         */
        String sqlAlumno = "INSERT INTO alumno (dni, nombre, email) VALUES (?, ?, ?)";
        String sqlMatricula = "INSERT INTO matricula (id_alumno, id_curso, fecha)"
                + " VALUES (?, ?, ?)";
        String sqlPlaza = "UPDATE curso SET plazas_libres = plazas_libres - 1"
                + " WHERE id = ? AND plazas_libres > 0";

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psAlumno = con.prepareStatement(sqlAlumno, Statement.RETURN_GENERATED_KEYS); PreparedStatement psMatricula = con.prepareStatement(sqlMatricula); PreparedStatement psPlaza = con.prepareStatement(sqlPlaza)) {

                psAlumno.setString(1, dni);
                psAlumno.setString(2, nombre);
                psAlumno.setString(3, email);

                psAlumno.executeUpdate();
                //para guardar el id del alumno
                int idAlumno;

                try (ResultSet clave = psAlumno.getGeneratedKeys()) {
                    clave.next();
                    idAlumno = clave.getInt(1);
                }

                Savepoint spMatricula = con.setSavepoint("antesMatricula");

                try {

                    psMatricula.setInt(1, idAlumno);
                    psMatricula.setInt(2, idCurso);
                    psMatricula.setObject(3, LocalDate.now());
                    psMatricula.executeUpdate();
                    
                    psPlaza.setInt(1, idCurso);
                    
                    if (psPlaza.executeUpdate() != 1) {
                        throw new SQLException("El curso " + idCurso + " no tiene plazas libres");
                    }
                    
                    con.releaseSavepoint(spMatricula);

                } catch (SQLException ex) {
                    con.rollback(spMatricula);
                    System.out.println("Alumno " + idAlumno + " registrado SIN matrícula: "
                            + ex.getMessage());
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();

            }finally{
                con.setAutoCommit(true);
            }
        }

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
