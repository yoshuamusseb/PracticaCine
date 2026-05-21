package utils;

// Mi excepcion personalizada. Hereda de Exception.
// La lanzo cuando algo no se puede hacer por reglas del negocio:
// asiento ya ocupado, ID repetido, login incorrecto, traslape de horarios, etc.
//
// La uso asi:
//   throw new CineException("mensaje del error");
// y la atrapo con un try/catch normal.
public class CineException extends Exception {

    public CineException(String mensaje) {
        super(mensaje); // paso el mensaje a la clase padre (Exception)
    }
}
