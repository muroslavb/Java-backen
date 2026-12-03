package com.example.report.export;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.StringWriter;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Component
public class ReportPdfRenderer {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z");
    private final Configuration templates;
    private final ZoneId zone;

    public ReportPdfRenderer(org.springframework.core.env.Environment environment) {
        templates = new Configuration(Configuration.VERSION_2_3_35);
        templates.setClassLoaderForTemplateLoading(getClass().getClassLoader(), "templates");
        templates.setDefaultEncoding("UTF-8");
        templates.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        templates.setLogTemplateExceptions(false);
        templates.setWrapUncheckedExceptions(true);
        templates.setOutputFormat(freemarker.core.HTMLOutputFormat.INSTANCE);
        zone = ZoneId.of(environment.getProperty("app.reporting.zone", "Europe/Kyiv"));
    }

    @PostConstruct
    void verifyAssets() {
        try {
            templates.getTemplate("report.ftlh");
            templates.getTemplate("fragments/header.ftlh");
            templates.getTemplate("fragments/footer.ftlh");
            templates.getTemplate("fragments/styles.ftlh");
            ClassPathResource font = new ClassPathResource("fonts/DejaVuSans.ttf");
            try (InputStream input = font.getInputStream()) {
                if (input.read() < 0) throw new IllegalStateException("Embedded PDF font is empty");
            }
        } catch (Exception exception) {
            throw new IllegalStateException("PDF template or embedded font is unavailable", exception);
        }
    }

    public byte[] render(List<ReportExportItem> items, String title) {
        ZonedDateTime generatedAt = ZonedDateTime.now(zone);
        int pdfCount = (int) items.stream().filter(ReportExportItem::pdfGenerated).count();
        int degradedCount = (int) items.stream().filter(ReportExportItem::degraded).count();
        double averageRating = items.stream().map(ReportExportItem::rating).filter(java.util.Objects::nonNull)
                .mapToDouble(Double::doubleValue).average().orElse(0.0);

        Map<String, Object> model = new HashMap<>();
        model.put("title", title);
        model.put("generatedAt", DATE_FORMAT.format(generatedAt));
        model.put("zone", zone.getId());
        List<Map<String, Object>> renderedItems = new ArrayList<>();
        for (ReportExportItem item : items) {
            Map<String, Object> rendered = new HashMap<>();
            rendered.put("modId", item.modId());
            rendered.put("modName", item.modName());
            rendered.put("pdfGenerated", item.pdfGenerated());
            rendered.put("pdfSizeBytes", item.pdfSizeBytes());
            rendered.put("rating", item.rating());
            rendered.put("ratingVotes", item.ratingVotes());
            rendered.put("degraded", item.degraded());
            rendered.put("createdAt", item.createdAt() == null ? "—"
                    : DATE_FORMAT.format(item.createdAt().atZone(zone)));
            renderedItems.add(rendered);
        }
        model.put("items", renderedItems);
        model.put("reportCount", items.size());
        model.put("pdfCount", pdfCount);
        model.put("degradedCount", degradedCount);
        model.put("averageRating", String.format(java.util.Locale.ROOT, "%.2f", averageRating));
        model.put("discountLabel", "Не застосовується (немає цінових полів у звітах)");

        try {
            Template template = templates.getTemplate("report.ftlh");
            StringWriter html = new StringWriter();
            template.process(model, html);
            ByteArrayOutputStream pdf = new ByteArrayOutputStream();
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.useFont(() -> {
                try {
                    return new ClassPathResource("fonts/DejaVuSans.ttf").getInputStream();
                } catch (java.io.IOException exception) {
                    throw new IllegalStateException("Embedded PDF font is unavailable", exception);
                }
            }, "DejaVu Sans", 400,
                    com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder.FontStyle.NORMAL, true);
            builder.withHtmlContent(html.toString(), null);
            builder.toStream(pdf);
            builder.run();
            return pdf.toByteArray();
        } catch (Exception exception) {
            throw new IllegalStateException("Could not render the PDF report", exception);
        }
    }
}
