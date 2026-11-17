package savepoints;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.time.LocalDate;

public class Ejercicio3 {

    private static final int ID_KIT = 1;

    public static void matricularConPagoYKit(int idAlumno, int idCurso)
            throws SQLException {

        String sqlPrecio = "SELECT precio FROM curso WHERE id = ?";
        String sqlMatricula = "INSERT INTO matricula (id_alumno, id_curso, fecha)"
                + " VALUES (?, ?, ?)";
        String sqlPlaza = "UPDATE curso SET plazas_libres = plazas_libres - 1"
                + " WHERE id = ? AND plazas_libres > 0";
        String sqlCobro = "UPDATE alumno SET saldo = saldo - ?"
                + " WHERE id = ? AND saldo >= ?";
        String sqlPago = "INSERT INTO pago (id_matricula, importe, fecha) VALUES (?, ?, ?)";
        String sqlPagada = "UPDATE matricula SET estado = 'PAGADA' WHERE id = ?";
        String sqlStock = "UPDATE material SET stock = stock - 1"
                + " WHERE id = ? AND stock > 0";
        String sqlEntrega = "INSERT INTO entrega_material (id_matricula, id_material, fecha)"
                + " VALUES (?, ?, ?)";
    }

    public static void main(String[] args) throws SQLException {
        System.out.println("Caso A: Diego -> Python para datos");
        matricularConPagoYKit(4, 4);
        System.out.println("Caso B: Ana -> Java básico");
        matricularConPagoYKit(1, 1);
        System.out.println("Caso C: Brais -> Java básico");
        matricularConPagoYKit(2, 1);
        System.out.println("Caso D: Carla -> SQL desde cero");
        matricularConPagoYKit(3, 2);

        Visor.mostrar("matricula");
        Visor.mostrar("pago");
        Visor.mostrar("entrega_material");
        Visor.mostrar("alumno");
        Visor.mostrar("curso");
        Visor.mostrar("material");
    }
}
