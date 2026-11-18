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

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement psPrecio = con.prepareStatement(sqlPrecio); PreparedStatement psMatricula = con.prepareStatement(sqlMatricula, Statement.RETURN_GENERATED_KEYS); PreparedStatement psPlaza = con.prepareStatement(sqlPlaza); PreparedStatement psCobro = con.prepareStatement(sqlCobro); PreparedStatement psPago = con.prepareStatement(sqlPago); PreparedStatement psPagada = con.prepareStatement(sqlPagada); PreparedStatement psStock = con.prepareStatement(sqlStock); PreparedStatement psEntrega = con.prepareStatement(sqlEntrega);) {
                //----------------------BLOQUE 1:-------------------------------
                //Paso 1. Leer el precio del curso
                BigDecimal precio = null;
                psPrecio.setInt(1, idCurso);

                try (ResultSet rs = psPrecio.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El curso" + idCurso + " no existe");
                    } else {
                        precio = rs.getBigDecimal("precio");
                    }
                }

                //Paso 2. Bloque 1: matricula
                psMatricula.setInt(1, idAlumno);
                psMatricula.setInt(2, idCurso);
                psMatricula.setObject(3, LocalDate.now());

                int idMatricula;
                psMatricula.executeUpdate();

                try (ResultSet rs = psMatricula.getGeneratedKeys()) {
                    rs.next();
                    idMatricula = rs.getInt(1);
                }

                //UPDATE a plazas
                psPlaza.setInt(1, idCurso);

                if (psPlaza.executeUpdate() == 0) {
                    throw new SQLException("No hay más plazas"); //Creo que eso significa el update
                }

                //--------------------------------------------------------------
                //------------PASO 3. BLOQUE 2: cobro con spPago----------------
                Savepoint spPago = con.setSavepoint("spPago");
                boolean pagada;
                try {
                    // TODO: UPDATE alumno SET saldo = saldo - ? WHERE id = ? AND saldo >= ?
                    psCobro.setBigDecimal(1, precio);
                    psCobro.setInt(2, idAlumno);
                    psCobro.setBigDecimal(3, precio);

                    // (si != 1 -> throw new SQLException("Saldo insuficiente"))
                    if (psCobro.executeLargeUpdate() != 1) {
                        throw new SQLException("Saldo insuficiente");
                    }

                    // TODO: INSERT INTO pago (id_matricula, importe, fecha)
                    psPago.setInt(1, idMatricula);
                    psPago.setBigDecimal(2, precio);
                    psPago.setObject(3, LocalDate.now());
                    psPago.executeUpdate();

                    // TODO: UPDATE matricula SET estado = 'PAGADA' WHERE id = ?
                    psPagada.setInt(1, idMatricula);
                    psPagada.executeUpdate();
                    pagada = true;
                    

                } catch (SQLException ex) {
                    con.rollback(spPago);
                    pagada = false;
                    System.out.println(" Pago no realizado: " + ex.getMessage());
                }

                //------------------PASO 4. BLOQUE 3: SPKIT---------------------
                boolean conKit = false;
                if (pagada) {
                    Savepoint spKit = con.setSavepoint("spKit");
                    
                    try {
                        //UPDATE material SET stock = stock - 1 WHERE id = ? AND stock > 0
                        psStock.setInt(1, ID_KIT);
                        
                        if(psStock.executeUpdate() == 0){
                            throw new SQLException("No hay material disponible");
                        }
                        
                        //Insert en enrega_material
                        //String sqlEntrega = "INSERT INTO entrega_material (id_matricula, id_material, fecha) VALUES (?, ?, ?)";
                        psEntrega.setInt(1, idMatricula);
                        psEntrega.setInt(2, ID_KIT);
                        psEntrega.setObject(3, LocalDate.now());
                        psEntrega.executeUpdate();
                        conKit = true;

                    } catch (SQLException ex) {
                        con.rollback(spKit);
                        conKit = false;

                    }
                }
                
                con.commit();
                System.out.printf("Matrícula %d guardada | %s | %s%n", idMatricula, pagada ? "PAGADA" : "PENDIENTE_PAGO", conKit ? "con kit" : "sin kit");

            } catch (SQLException ex) {
                con.rollback();
                System.out.println("Matricula cancelada: "+ex.getMessage());

            } finally {
                con.setAutoCommit(true);
            }

        }//try de connection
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
