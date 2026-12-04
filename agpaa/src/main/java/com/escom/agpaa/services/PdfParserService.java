package com.escom.agpaa.services;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import technology.tabula.*;
import technology.tabula.extractors.BasicExtractionAlgorithm;

import java.io.InputStream;
import java.util.*;

@Service
public class PdfParserService {

    @SuppressWarnings("rawtypes")
    public List<Map<String, String>> extraerHorariosDesdePdf(MultipartFile archivoPdf) throws Exception {
        List<Map<String, String>> bloquesExtraidos = new ArrayList<>();

        try (InputStream inputStream = archivoPdf.getInputStream();
             PDDocument document = PDDocument.load(inputStream);
             ObjectExtractor extractor = new ObjectExtractor(document)) { // <-- Cerrado automáticamente aquí

            BasicExtractionAlgorithm algorithm = new BasicExtractionAlgorithm();
            PageIterator pages = extractor.extract();

            while (pages.hasNext()) {
                Page page = pages.next();
                List<Table> tables = algorithm.extract(page);

                for (Table table : tables) {
                    List<List<RectangularTextContainer>> rows = table.getRows();

                    for (List<RectangularTextContainer> row : rows) {
                        StringBuilder lineaTexto = new StringBuilder();
                        for (RectangularTextContainer cell : row) {
                            lineaTexto.append(cell.getText().trim()).append(" | ");
                        }

                        String fila = lineaTexto.toString().toLowerCase();

                        if (fila.contains("asesor") || fila.contains("atencion") || fila.contains("tutoria") || fila.contains("clase")) {
                            Map<String, String> bloque = new HashMap<>();
                            bloque.put("registro_crudo", fila);
                            bloquesExtraidos.add(bloque);
                        }
                    }
                }
            }
        }
        return bloquesExtraidos;
    }
}