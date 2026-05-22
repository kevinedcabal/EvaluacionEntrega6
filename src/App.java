import Servicios.RutaServicio;
import Vistas.ServidorWeb;

public class App {
    public static void main(String[] args) {
        RutaServicio servicio = new RutaServicio();
        ServidorWeb servidor = new ServidorWeb(servicio);
        servidor.iniciar();
    }
}