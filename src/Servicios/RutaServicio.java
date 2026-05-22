package Servicios;

import Modelos.ListaLigadaRuta;
import Modelos.Nodo;
import Modelos.Parada;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;

public class RutaServicio {
    private static final Logger logger = LoggerFactory.getLogger(RutaServicio.class);
    private ListaLigadaRuta ruta;

    public RutaServicio() {
        this.ruta = new ListaLigadaRuta();
    }

    public ListaLigadaRuta getRuta() {
        return ruta;
    }

    public double calcularDistanciaTotal() {
        double distanciaTotal = 0.0;
        Nodo actual = ruta.getCabeza();

        while (actual != null && actual.getSiguiente() != null) {
            Parada p1 = actual.getParada();
            Parada p2 = actual.getSiguiente().getParada();
            distanciaTotal += haversine(p1.getLatitud(), p1.getLongitud(), p2.getLatitud(), p2.getLongitud());
            actual = actual.getSiguiente();
        }
        return distanciaTotal;
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; 
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    public void guardarRutaJSON(String rutaArchivo) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(rutaArchivo))) {
            bw.write("[\n");
            Nodo actual = ruta.getCabeza();
            while (actual != null) {
                Parada p = actual.getParada();
                bw.write("  {\n");
                bw.write("    \"nombre\": \"" + p.getNombre() + "\",\n");
                bw.write("    \"latitud\": " + p.getLatitud() + ",\n");
                bw.write("    \"longitud\": " + p.getLongitud() + ",\n");
                bw.write("    \"tiempoEstimado\": \"" + p.getTiempoEstimado() + "\",\n");
                bw.write("    \"descripcion\": \"" + p.getDescripcion() + "\"\n");
                bw.write("  }");
                actual = actual.getSiguiente();
                if (actual != null) bw.write(",");
                bw.write("\n");
            }
            bw.write("]");
            logger.info("Ruta guardada exitosamente en " + rutaArchivo);
        } catch (IOException e) {
            logger.error("Error guardando archivo JSON", e);
        }
    }

    public void cargarRutaJSON(String rutaArchivo) {
        ruta.limpiar();
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            String nombre = "", tiempo = "", desc = "";
            double lat = 0, lon = 0;

            while ((linea = br.readLine()) != null) {
                if (linea.contains("\"nombre\"")) nombre = extraerValorString(linea);
                if (linea.contains("\"latitud\"")) lat = extraerValorDouble(linea);
                if (linea.contains("\"longitud\"")) lon = extraerValorDouble(linea);
                if (linea.contains("\"tiempoEstimado\"")) tiempo = extraerValorString(linea);
                if (linea.contains("\"descripcion\"")) {
                    desc = extraerValorString(linea);
                    ruta.agregarParada(new Parada(nombre, lat, lon, tiempo, desc));
                }
            }
            logger.info("Ruta cargada exitosamente.");
        } catch (IOException e) {
            logger.error("Error leyendo archivo JSON", e);
        }
    }

    private String extraerValorString(String linea) {
        String[] partes = linea.split(":");
        return partes[1].replaceAll("[\",\\n\\r]", "").trim();
    }

    private double extraerValorDouble(String linea) {
        String[] partes = linea.split(":");
        return Double.parseDouble(partes[1].replaceAll("[,\\n\\r]", "").trim());
    }
}