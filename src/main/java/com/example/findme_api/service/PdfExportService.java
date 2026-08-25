package com.example.findme_api.service;

import com.example.findme_api.entity.Address;
import com.example.findme_api.exception.ResourceNotFoundException;
import com.example.findme_api.repository.AddressRepository;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PdfExportService {
    
    private final AddressRepository addressRepository;
    
    @Value("${file.upload-dir:uploads}")
    private String uploadDir;
    
    public byte[] generateAddressPdf(String addressId, String userId) throws IOException {
        Address address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Adresse non trouvée."));
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(outputStream);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        
        PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
        PdfFont boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
        
        document.add(new Paragraph("FICHE D'ADRESSE")
                .setFont(boldFont)
                .setFontSize(18)
                .setTextAlignment(TextAlignment.CENTER)
                .setMarginBottom(20));
        
        Table table = new Table(2);
        table.setWidth(400);
        
        addTableRow(table, "Label:", address.getLabel(), font, boldFont);
        addTableRow(table, "Pays:", address.getCountry(), font, boldFont);
        addTableRow(table, "Ville:", address.getCity(), font, boldFont);
        addTableRow(table, "Quartier:", address.getDistrict(), font, boldFont);
        addTableRow(table, "Rue:", address.getStreet(), font, boldFont);
        addTableRow(table, "Numéro:", address.getHouseNumber(), font, boldFont);
        if (address.getPostalCode() != null) {
            addTableRow(table, "Code Postal:", address.getPostalCode(), font, boldFont);
        }
        addTableRow(table, "Latitude:", address.getGpsLatitude().toString(), font, boldFont);
        addTableRow(table, "Longitude:", address.getGpsLongitude().toString(), font, boldFont);
        
        document.add(table);
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        document.add(new Paragraph("\nGénéré le: " + address.getUpdatedAt().format(formatter))
                .setFont(font)
                .setFontSize(10)
                .setTextAlignment(TextAlignment.RIGHT));
        
        document.close();
        
        return outputStream.toByteArray();
    }
    
    private void addTableRow(Table table, String label, String value, PdfFont font, PdfFont boldFont) {
        table.addCell(new Paragraph(label).setFont(boldFont).setFontSize(12));
        table.addCell(new Paragraph(value != null ? value : "").setFont(font).setFontSize(12));
    }
}
