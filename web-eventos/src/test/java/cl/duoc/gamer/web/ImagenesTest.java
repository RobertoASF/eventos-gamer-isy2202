package cl.duoc.gamer.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;

class ImagenesTest {

    // Regresion: un & sin escapar dejaba en blanco la portada de un evento
    @Test
    void todasLasImagenesSvgSonXmlValido() throws Exception {
        try (Stream<Path> archivos = Files.walk(Path.of("src/main/resources/static"))) {
            List<Path> imagenes = archivos.filter(archivo -> archivo.toString().endsWith(".svg")).toList();
            assertThat(imagenes).hasSizeGreaterThan(20);
            for (Path imagen : imagenes) {
                assertThat(DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(imagen.toFile())
                        .getDocumentElement().getTagName()).as(imagen.toString()).isEqualTo("svg");
            }
        }
    }
}
