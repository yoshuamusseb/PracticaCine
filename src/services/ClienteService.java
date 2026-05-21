package services;

import models.Cliente;
import utils.CineException;
import utils.JsonHelper;

import java.util.ArrayList;

// CRUD de clientes registrados.
// Lo unico distinto: tiene siguienteId() para asignar el ID automaticamente
// cuando se agrega un cliente desde la GUI.
public class ClienteService {

    private ArrayList<Cliente> clientes;

    public ClienteService() {
        this.clientes = JsonHelper.cargarClientes();
    }

    public void agregarCliente(Cliente c) throws CineException {
        if (c == null) throw new CineException("El cliente no puede ser nulo.");
        for (Cliente existente : clientes) {
            if (existente.getIdCliente() == c.getIdCliente()) {
                throw new CineException("Ya existe un cliente con el ID " + c.getIdCliente());
            }
        }
        clientes.add(c);
        JsonHelper.guardarClientes(clientes);
    }

    public ArrayList<Cliente> listarTodos() {
        return clientes;
    }

    public Cliente buscarPorId(int id) throws CineException {
        for (Cliente c : clientes) {
            if (c.getIdCliente() == id) return c;
        }
        throw new CineException("No se encontro el cliente con ID " + id);
    }

    // busqueda parcial por nombre
    public ArrayList<Cliente> buscarPorNombre(String nombre) {
        ArrayList<Cliente> resultado = new ArrayList<>();
        for (Cliente c : clientes) {
            if (c.getNombre().toLowerCase().contains(nombre.toLowerCase())) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public void actualizarCliente(Cliente c) throws CineException {
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getIdCliente() == c.getIdCliente()) {
                clientes.set(i, c);
                JsonHelper.guardarClientes(clientes);
                return;
            }
        }
        throw new CineException("No existe el cliente con ID " + c.getIdCliente());
    }

    public void eliminarCliente(int id) throws CineException {
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getIdCliente() == id) {
                clientes.remove(i);
                JsonHelper.guardarClientes(clientes);
                return;
            }
        }
        throw new CineException("No se encontro el cliente con ID " + id);
    }

    // devuelve el siguiente ID libre (max actual + 1)
    public int siguienteId() {
        int max = 0;
        for (Cliente c : clientes) {
            if (c.getIdCliente() > max) max = c.getIdCliente();
        }
        return max + 1;
    }
}
