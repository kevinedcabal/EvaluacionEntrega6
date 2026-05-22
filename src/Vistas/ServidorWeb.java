package Vistas;

import Servicios.RutaServicio;
import Modelos.Parada;
import Modelos.Nodo;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class ServidorWeb {
    private RutaServicio servicio;

    public ServidorWeb(RutaServicio servicio) {
        this.servicio = servicio;
    }

    public void iniciar() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
            server.createContext("/static", new StaticHandler());
            server.createContext("/", new IndexHandler());
            server.createContext("/api/ruta", new RutaHandler());
            server.createContext("/api/agregar", new AgregarHandler());
            server.createContext("/api/eliminar", new EliminarHandler());
            server.createContext("/api/distancia", new DistanciaHandler());
            server.createContext("/api/guardar", new GuardarHandler());
            server.createContext("/api/cargar", new CargarHandler());

            server.setExecutor(null);
            server.start();
            System.out.println("Servidor web iniciado.");
            System.out.println("Abre tu navegador web e ingresa a: http://localhost:8080");
        } catch (IOException e) {
            System.err.println("Error iniciando el servidor web: " + e.getMessage());
        }
    }

    class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String archivoSolicitado = t.getRequestURI().getPath().replace("/static/", "");
            
            java.io.File file = new java.io.File("src/Vistas/" + archivoSolicitado);
            
            if (file.exists()) {
                String mimeType = "text/plain";
                if (archivoSolicitado.endsWith(".css")) mimeType = "text/css";
                else if (archivoSolicitado.endsWith(".js")) mimeType = "application/javascript";

                t.getResponseHeaders().set("Content-Type", mimeType + "; charset=UTF-8");
                t.sendResponseHeaders(200, file.length());
                
                OutputStream os = t.getResponseBody();
                java.nio.file.Files.copy(file.toPath(), os);
                os.close();
            } else {
                String respuesta = "404 No encontrado";
                t.sendResponseHeaders(404, respuesta.length());
                OutputStream os = t.getResponseBody();
                os.write(respuesta.getBytes());
                os.close();
            }
        }
    }
    class IndexHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String html = leerArchivoHTML();
            t.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            t.sendResponseHeaders(200, html.getBytes(StandardCharsets.UTF_8).length);
            OutputStream os = t.getResponseBody();
            os.write(html.getBytes(StandardCharsets.UTF_8));
            os.close();
        }
    }

    class RutaHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            StringBuilder json = new StringBuilder("[\n");
            Nodo actual = servicio.getRuta().getCabeza();
            while (actual != null) {
                Parada p = actual.getParada();
                json.append(String.format("{\"nombre\":\"%s\", \"latitud\":%s, \"longitud\":%s, \"tiempoEstimado\":\"%s\", \"descripcion\":\"%s\"}",
                        p.getNombre(), p.getLatitud(), p.getLongitud(), p.getTiempoEstimado(), p.getDescripcion()));
                actual = actual.getSiguiente();
                if (actual != null) json.append(",\n");
            }
            json.append("\n]");
            enviarRespuesta(t, json.toString());
        }
    }

    class AgregarHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String query = new String(t.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String[] params = query.split("&");
                String nombre = "", tiempo = "", desc = "";
                double lat = 0, lon = 0;

                for (String param : params) {
                    String[] pair = param.split("=");
                    if (pair.length > 1) {
                        String key = pair[0];
                        String value = java.net.URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
                        switch (key) {
                            case "nombre": nombre = value; break;
                            case "latitud": lat = Double.parseDouble(value); break;
                            case "longitud": lon = Double.parseDouble(value); break;
                            case "tiempo": tiempo = value; break;
                            case "desc": desc = value; break;
                        }
                    }
                }
                servicio.getRuta().agregarParada(new Parada(nombre, lat, lon, tiempo, desc));
                enviarRespuesta(t, "{\"status\":\"ok\"}");
            }
        }
    }

    class EliminarHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            if ("POST".equals(t.getRequestMethod())) {
                String body = new String(t.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String nombre = java.net.URLDecoder.decode(body.split("=")[1], StandardCharsets.UTF_8);
                boolean eliminado = servicio.getRuta().eliminarParada(nombre);
                enviarRespuesta(t, "{\"status\":\"" + (eliminado ? "ok" : "error") + "\"}");
            }
        }
    }

    class DistanciaHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            double dist = servicio.calcularDistanciaTotal();
            enviarRespuesta(t, "{\"distancia\":" + dist + "}");
        }
    }

    class GuardarHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            servicio.guardarRutaJSON("ruta.json");
            enviarRespuesta(t, "{\"status\":\"ok\"}");
        }
    }

    class CargarHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            servicio.cargarRutaJSON("ruta.json");
            enviarRespuesta(t, "{\"status\":\"ok\"}");
        }
    }

    private void enviarRespuesta(HttpExchange t, String response) throws IOException {
        t.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        t.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
        OutputStream os = t.getResponseBody();
        os.write(response.getBytes(StandardCharsets.UTF_8));
        os.close();
    }

    private String leerArchivoHTML() {
        try {
            java.nio.file.Path rutaArchivo = java.nio.file.Paths.get("src/Vistas/index.html");
            return new String(java.nio.file.Files.readAllBytes(rutaArchivo), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Error leyendo el archivo HTML: " + e.getMessage());
            return "<h1>Error: No se pudo cargar la vista HTML. Verifica la ruta del archivo.</h1>";
        }
    }
}