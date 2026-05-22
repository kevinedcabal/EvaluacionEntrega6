package Modelos;

public class ListaLigadaRuta {
    private Nodo cabeza;

    public ListaLigadaRuta() {
        this.cabeza = null;
    }

    public void agregarParada(Parada parada) {
        Nodo nuevoNodo = new Nodo(parada);
        if (cabeza == null) {
            cabeza = nuevoNodo;
        } else {
            Nodo actual = cabeza;
            while (actual.getSiguiente() != null) {
                actual = actual.getSiguiente();
            }
            actual.setSiguiente(nuevoNodo);
        }
    }

    public Parada buscarParada(String nombre) {
        Nodo actual = cabeza;
        while (actual != null) {
            if (actual.getParada().getNombre().equalsIgnoreCase(nombre)) {
                return actual.getParada();
            }
            actual = actual.getSiguiente();
        }
        return null;
    }

    public boolean eliminarParada(String nombre) {
        if (cabeza == null) return false;

        if (cabeza.getParada().getNombre().equalsIgnoreCase(nombre)) {
            cabeza = cabeza.getSiguiente();
            return true;
        }

        Nodo actual = cabeza;
        while (actual.getSiguiente() != null) {
            if (actual.getSiguiente().getParada().getNombre().equalsIgnoreCase(nombre)) {
                actual.setSiguiente(actual.getSiguiente().getSiguiente());
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    public Nodo getCabeza() { return cabeza; }
    
    public void limpiar() { cabeza = null; }
}