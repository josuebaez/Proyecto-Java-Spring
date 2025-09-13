package zona_fit.datos;
import zona_fit.conexion.Conexion;
import zona_fit.dominio.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import static zona_fit.conexion.Conexion.getConexion;

public class ClienteDAO implements IClienteDAO{
    @Override
    public List<Cliente> listarClientes() {
        List<Cliente> clientes = new ArrayList<>();
        PreparedStatement ps; //Permite para hacer las sentencias de SQL
        ResultSet rs; //Resultado de la consulta
        Connection con = getConexion();
        var sql = "SELECT * FROM cliente ORDER BY id";
        try{
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            while(rs.next()){
                var cliente = new Cliente();
                cliente.setId(rs.getInt("id"));
                cliente.setNombre(rs.getString("nombre"));
                cliente.setApellido(rs.getString("apellido"));
                cliente.setMembresia(rs.getInt("membresia"));
                clientes.add(cliente);
            }

        }catch (Exception e){
            System.out.println("No se encontraron clientes"+ e.getMessage());
        }
        finally {
            try{
                con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar la conexion"+ e.getMessage());
            }
        }
        return clientes;
    }

    @Override
    public boolean buscarClientePorId(Cliente cliente) {
        PreparedStatement ps;
        ResultSet rs;
        var con = getConexion();
        var sql = "SELECT * FROM cliente WHERE id = ?";

        try{
            ps = con.prepareStatement(sql);
            ps.setInt(1, cliente.getId());
            rs = ps.executeQuery();

            if(rs.next()){//Metodo next sirve para leer los registros
                cliente.setNombre(rs.getString("nombre"));
                cliente.setApellido(rs.getString("apellido"));
                cliente.setMembresia(rs.getInt("membresia"));
                return true;
            }

        }catch (Exception e){
            System.out.println("No se encontro ningun cliente con ese id"+ e.getMessage());
        }
        finally {
            try{
                con.close();
            }catch (Exception e){
                System.out.println("Error al cerrar la conexion"+ e.getMessage());
            }
        }

        return false;
    }

    @Override
    public boolean agregarCliente(Cliente cliente) {
        PreparedStatement ps;
        ResultSet rs;
        var con = getConexion();
        String sql = "INSERT INTO cliente(nombre, apellido, membresia) " + " VALUES(?, ?, ?)";

        try{
            ps = con.prepareStatement(sql);
            ps.setString(1, cliente.getNombre());
            ps.setString(2,cliente.getApellido());
            ps.setInt(3, cliente.getMembresia());
            ps.execute();
            return true;
        }catch (Exception e){
            System.out.println("Error al agregar cliente"+ e.getMessage());
        }
        finally {
            try{
                con.close();
            }catch (Exception e){
                System.out.println("Error al cerrar la conexion"+ e.getMessage());
            }
        }

        return false;
    }

    @Override
    public boolean modificarCliente(Cliente cliente) {
        PreparedStatement ps;
        Connection con = getConexion();
        String sql = "UPDATE cliente SET nombre=?, apellido=?, membresia=? WHERE id = ?";

        try {
            // Verifica si los datos son válidos
            if (cliente.getId() == 0 || cliente.getNombre() == null || cliente.getApellido() == null || cliente.getMembresia() == 0) {
                System.out.println("Datos inválidos para actualizar el cliente");
                return false;
            }

            ps = con.prepareStatement(sql);
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setInt(3, cliente.getMembresia());
            ps.setInt(4, cliente.getId());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                return true;  // Indica que la actualización fue exitosa
            } else {
                System.out.println("No se encontró el cliente con ID " + cliente.getId());
                return false;
            }

        } catch (Exception e) {
            System.out.println("No se pudieron actualizar los datos: " + e.getMessage());
            e.printStackTrace(); // Imprime el error detallado
        } finally {
            try {
                con.close();
            } catch (Exception e) {
                System.out.println("Error al cerrar la conexión");
            }
        }

        return false;
    }


    @Override
    public boolean eliminarCliente(Cliente cliente) {
        PreparedStatement ps;
        Connection con = getConexion();
        String sql = "DELETE FROM cliente WHERE id = ? ";

        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, cliente.getId());
            ps.execute();
            return true;
        }catch (Exception e){
            System.out.println("No se pudieron eliminar los datos del cliente "+ e.getMessage());
        }
        finally {
            try {
                con.close();
            }catch (Exception e){
                System.out.println("Error al cerrar la conexion"+ e.getMessage());
            }
        }

        return false;
    }

    public static void main(String[] args) {
        //System.out.println("****Listar CLientes****");
        //IClienteDAO clienteDao = new ClienteDAO();
        //var clientes = clienteDao.listarClientes();
        //clientes.forEach(System.out::println);

        //System.out.println("****Buscar Cliente por ID****");
        //IClienteDAO clienteDao = new ClienteDAO();
        //var cliente1 = new Cliente(2);
        //System.out.println("Cliente antes de la busqueda: "+ cliente1);
        //var encontrado = clienteDao.buscarClientePorId(cliente1);
        //if(encontrado)
            //System.out.println("Cliente encontrado: "+ cliente1);
        //else
            //System.out.println("No se encontro ningun cliente con el ID "+ cliente1.getId());

        IClienteDAO clienteDao = new ClienteDAO();
        //var nuevoCliente = new Cliente("Daniel", "Ortiz", 300);
        //var agregado = clienteDao.agregarCliente(nuevoCliente);
        //if(agregado)
            //System.out.println("Cliente agregado correctamente: "+ nuevoCliente);
        //else
            //System.out.println("No se pudo agregar al cliente "+ nuevoCliente);

        //var modificarCliente = new Cliente(2, "Pablo", "Peña", 200);
        //var modificado = clienteDao.modificarCliente(modificarCliente);
        //if(modificado)
          //  System.out.println("Los datos del cliente se modificaron correctamente "+ modificarCliente);
        //else
          //  System.out.println("Los datos del cliente no pudieron modificarse "+ modificarCliente);

        var clienteEliminado = new Cliente(3);
        var eliminado = clienteDao.eliminarCliente(clienteEliminado);
        if(eliminado)
            System.out.println("Cliente eliminado "+ clienteEliminado);
        else
            System.out.println("No se pudo eliminar al cliente"+ clienteEliminado);

        System.out.println("****Listar Clientes****");
        var clientes = clienteDao.listarClientes();
        clientes.forEach(System.out::println);
    }
}
