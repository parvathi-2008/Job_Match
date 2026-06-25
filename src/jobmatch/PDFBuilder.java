package jobmatch;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class PDFBuilder {
    private static class Page {
        List<String> commands = new ArrayList<>();
    }

    private List<Page> pages = new ArrayList<>();
    private Page currentPage = null;

    public PDFBuilder() {
        addPage();
    }

    public void addPage() {
        currentPage = new Page();
        pages.add(currentPage);
    }

    public void setFont(String fontAlias, float size) {
        currentPage.commands.add(fontAlias + " " + size + " Tf");
    }

    public void drawText(float x, float y, String text) {
        currentPage.commands.add("0 0 0 rg");
        currentPage.commands.add("BT");
        currentPage.commands.add(x + " " + y + " Td");
        currentPage.commands.add("(" + escapePdfString(text) + ") Tj");
        currentPage.commands.add("ET");
    }

    public void drawTextRight(float x, float y, String text, String fontAlias, float size) {
        float width = getTextWidth(text, size, fontAlias.equals("/F2"));
        float startX = x - width;
        currentPage.commands.add("0 0 0 rg");
        currentPage.commands.add("BT");
        currentPage.commands.add(fontAlias + " " + size + " Tf");
        currentPage.commands.add(startX + " " + y + " Td");
        currentPage.commands.add("(" + escapePdfString(text) + ") Tj");
        currentPage.commands.add("ET");
    }

    public void drawLine(float x1, float y1, float x2, float y2, float width) {
        currentPage.commands.add("0 0 0 RG");
        currentPage.commands.add(width + " w");
        currentPage.commands.add(x1 + " " + y1 + " m");
        currentPage.commands.add(x2 + " " + y2 + " l");
        currentPage.commands.add("S");
    }

    public void drawRect(float x, float y, float w, float h, float r, float g, float b, boolean fill) {
        if (fill) {
            currentPage.commands.add(r + " " + g + " " + b + " rg");
            currentPage.commands.add(x + " " + y + " " + w + " " + h + " re");
            currentPage.commands.add("f");
        } else {
            currentPage.commands.add(r + " " + g + " " + b + " RG");
            currentPage.commands.add(x + " " + y + " " + w + " " + h + " re");
            currentPage.commands.add("S");
        }
    }

    private String escapePdfString(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(' || c == ')' || c == '\\') {
                sb.append('\\');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    public float getTextWidth(String text, float size, boolean bold) {
        float width = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == ' ' || c == '.' || c == ',' || c == ':' || c == ';') {
                width += 0.25f;
            } else if (c == 'i' || c == 'l' || c == 'I' || c == 't' || c == '1') {
                width += 0.25f;
            } else if (c == 'w' || c == 'm' || c == 'W' || c == 'M') {
                width += 0.75f;
            } else if (Character.isUpperCase(c)) {
                width += 0.65f;
            } else {
                width += 0.5f;
            }
        }
        return width * size;
    }

    public String fitText(String text, float size, float maxWidth) {
        if (text == null) return "";
        if (getTextWidth(text, size, false) <= maxWidth) return text;
        
        String suffix = "...";
        float suffixWidth = getTextWidth(suffix, size, false);
        if (suffixWidth >= maxWidth) return "";
        
        for (int i = text.length() - 1; i >= 0; i--) {
            String truncated = text.substring(0, i) + suffix;
            if (getTextWidth(truncated, size, false) <= maxWidth) {
                return truncated;
            }
        }
        return "...";
    }

    public void save(String filename) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(filename)) {
            List<Long> offsets = new ArrayList<>();
            
            // Header
            byte[] header = "%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n".getBytes(StandardCharsets.US_ASCII);
            fos.write(header);
            long currentOffset = header.length;

            int numPages = pages.size();
            int totalObjects = 2 * numPages + 5;
            offsets.add(0L); // Dummy offset for 0-index
            
            // Write Object 1: Catalog
            offsets.add(currentOffset);
            String obj1 = "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n";
            byte[] b1 = obj1.getBytes(StandardCharsets.US_ASCII);
            fos.write(b1);
            currentOffset += b1.length;
            
            // Write Object 2: Pages Parent
            offsets.add(currentOffset);
            StringBuilder pagesKids = new StringBuilder();
            for (int k = 1; k <= numPages; k++) {
                pagesKids.append((2 * k + 4)).append(" 0 R ");
            }
            String obj2 = "2 0 obj\n<< /Type /Pages /Kids [ " + pagesKids.toString().trim() + " ] /Count " + numPages + " >>\nendobj\n";
            byte[] b2 = obj2.getBytes(StandardCharsets.US_ASCII);
            fos.write(b2);
            currentOffset += b2.length;
            
            // Write Object 3: Font Helvetica
            offsets.add(currentOffset);
            String obj3 = "3 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n";
            byte[] b3 = obj3.getBytes(StandardCharsets.US_ASCII);
            fos.write(b3);
            currentOffset += b3.length;
            
            // Write Object 4: Font Helvetica-Bold
            offsets.add(currentOffset);
            String obj4 = "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>\nendobj\n";
            byte[] b4 = obj4.getBytes(StandardCharsets.US_ASCII);
            fos.write(b4);
            currentOffset += b4.length;
            
            // Write Object 5: Shared Resources
            offsets.add(currentOffset);
            String obj5 = "5 0 obj\n<< /Font << /F1 3 0 R /F2 4 0 R >> >>\nendobj\n";
            byte[] b5 = obj5.getBytes(StandardCharsets.US_ASCII);
            fos.write(b5);
            currentOffset += b5.length;
            
            // Write Page objects and Page contents objects
            for (int k = 1; k <= numPages; k++) {
                Page page = pages.get(k - 1);
                int pageObjId = 2 * k + 4;
                int contentObjId = 2 * k + 5;
                
                // Write Page Object
                offsets.add(currentOffset);
                String pageObj = pageObjId + " 0 obj\n<< /Type /Page /Parent 2 0 R /Resources 5 0 R /MediaBox [0 0 595.275 841.89] /Contents " + contentObjId + " 0 R >>\nendobj\n";
                byte[] bPage = pageObj.getBytes(StandardCharsets.US_ASCII);
                fos.write(bPage);
                currentOffset += bPage.length;
                
                // Compile content stream commands
                StringBuilder sbCommands = new StringBuilder();
                for (String cmd : page.commands) {
                    sbCommands.append(cmd).append("\n");
                }
                byte[] streamBytes = sbCommands.toString().getBytes(StandardCharsets.US_ASCII);
                
                // Write Content Object
                offsets.add(currentOffset);
                String contentHeader = contentObjId + " 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n";
                byte[] bContentHeader = contentHeader.getBytes(StandardCharsets.US_ASCII);
                fos.write(bContentHeader);
                currentOffset += bContentHeader.length;
                
                fos.write(streamBytes);
                currentOffset += streamBytes.length;
                
                byte[] contentFooter = "\nendstream\nendobj\n".getBytes(StandardCharsets.US_ASCII);
                fos.write(contentFooter);
                currentOffset += contentFooter.length;
            }
            
            // Write xref table
            long xrefOffset = currentOffset;
            String xrefHeader = "xref\n0 " + (totalObjects + 1) + "\n";
            byte[] bXrefHeader = xrefHeader.getBytes(StandardCharsets.US_ASCII);
            fos.write(bXrefHeader);
            currentOffset += bXrefHeader.length;
            
            // First free entry
            String freeEntry = String.format("%010d %05d f\r\n", 0, 65535);
            byte[] bFreeEntry = freeEntry.getBytes(StandardCharsets.US_ASCII);
            fos.write(bFreeEntry);
            currentOffset += bFreeEntry.length;
            
            for (int i = 1; i <= totalObjects; i++) {
                String entry = String.format("%010d %05d n\r\n", offsets.get(i), 0);
                byte[] bEntry = entry.getBytes(StandardCharsets.US_ASCII);
                fos.write(bEntry);
                currentOffset += bEntry.length;
            }
            
            // Write Trailer
            String trailer = "trailer\n<< /Size " + (totalObjects + 1) + " /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF\n";
            byte[] bTrailer = trailer.getBytes(StandardCharsets.US_ASCII);
            fos.write(bTrailer);
        }
    }
}
