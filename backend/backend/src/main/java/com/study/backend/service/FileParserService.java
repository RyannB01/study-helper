package com.study.backend.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

@Service
public class FileParserService {

    public String extractText(MultipartFile file) throws Exception {

        String filename = file.getOriginalFilename();

        if (filename != null && filename.endsWith(".pdf")) {
            return parsePDF(file.getInputStream());
        } 
        else if (filename != null && filename.endsWith(".docx")) {
            return parseDOCX(file.getInputStream());
        }

        throw new RuntimeException("Unsupported file format");
    }

    private String parsePDF(InputStream input) throws Exception {
        PDDocument document = PDDocument.load(input);
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        return text;
    }

    private String parseDOCX(InputStream input) throws Exception {
        XWPFDocument doc = new XWPFDocument(input);

        StringBuilder text = new StringBuilder();

        for (XWPFParagraph para : doc.getParagraphs()) {
            text.append(para.getText()).append("\n");
        }

        doc.close();
        return text.toString();
    }
}