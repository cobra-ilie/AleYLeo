package cl.aleyleo.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Publica la carpeta de fotos: http://localhost:8080/uploads/<archivo>.jpg
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String carpeta;

    public WebConfig(@Value("${app.carpeta-imagenes}") String carpeta) {
        this.carpeta = carpeta;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path dir = Path.of(carpeta).toAbsolutePath();
        try {
            Files.createDirectories(dir);   // La carpeta se crea si no existe
        } catch (IOException e) {
            System.out.println("JR: no se pudo crear la carpeta de fotos " + e.getMessage());
        }
        String ruta = dir.toUri().toString();
        if (!ruta.endsWith("/")) ruta = ruta + "/";
        registry.addResourceHandler("/uploads/**").addResourceLocations(ruta);
    }
}
