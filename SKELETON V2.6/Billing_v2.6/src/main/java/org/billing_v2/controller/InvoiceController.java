package org.billing_v2.controller;

import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.property.TextAlignment;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.billing_v2.entities.Client;
import org.billing_v2.entities.Invoice;
import org.billing_v2.entities.InvoiceDetail;
import org.billing_v2.entities.User;
import org.billing_v2.logic.Constants;
import org.billing_v2.service.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import com.itextpdf.layout.element.Paragraph;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.context.Context;


import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@org.springframework.stereotype.Controller("invoiceController")
@SessionAttributes({Constants.INVOICE,Constants.INVOICE_LIST})
public class InvoiceController {
    @ModelAttribute(Constants.INVOICE) public Invoice invoice() {return new Invoice();}
    @ModelAttribute(Constants.INVOICE_LIST) public List<Invoice> transactionList() {return new ArrayList<>();}
    @Autowired private Service service;
    @GetMapping("/invoiceC/create")
    public String create(){
        return "site/invoice/create";
    }

    @GetMapping("/invoiceC/showInvoicesFromClient")
    public String showInvoicesFromClient(@RequestParam("client_id")int client_id, Model model){
        List<Invoice> invoices=service.findAllByClientId(client_id);
        model.addAttribute(Constants.INVOICE_LIST,invoices);
        return "site/invoice/listByClient";
    }
    @GetMapping("/invoiceC/showAllInvoices")
    public String showAllInvoices(HttpSession session, Model model){
        try{
            List<Client> clients = service.findAllClientByUserId(((User)session.getAttribute(Constants.USER_SESSION)).getUserId());
            int[] threadOptions = {1, 2, 4, 8};
            Map<Integer, Long> times = new LinkedHashMap<>();
            List<Invoice> invoices = new ArrayList<>();

            for (int threadCount : threadOptions) {
                long start = System.nanoTime();
                List<Invoice> current = getInvoicesParallel(clients, threadCount);
                long elapsedMs = (System.nanoTime() - start) / 1_000_000;
                times.put(threadCount, elapsedMs);

                // Mantiene el resultado final en la ruta paralela principal.
                if (threadCount == 4) {
                    invoices = current;
                }
            }

            printThreadBenchmarks(times);
            model.addAttribute(Constants.INVOICE_LIST,invoices);
            return "site/invoice/list";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_READ);
            return "site/error/view";
        }
    }

    private List<Invoice> getInvoicesParallel(List<Client> clients, int threadCount) {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<CompletableFuture<List<Invoice>>> invoiceTasks = clients.stream()
                    .map(c -> CompletableFuture.supplyAsync(() -> service.findAllByClientIdWithDetails(c.getClientId()), executor))
                    .collect(Collectors.toList());

            return invoiceTasks.stream()
                    .map(CompletableFuture::join)
                    .flatMap(List::stream)
                    .collect(Collectors.toList());
        } finally {
            executor.shutdown();
        }
    }

    private void printThreadBenchmarks(Map<Integer, Long> times) {
        long baseline = times.getOrDefault(1, 1L);
        System.out.println("\nTabla de tiempos");
        System.out.printf("%-8s %-12s %-8s%n", "#Hilos", "Tiempo(ms)", "Speedup");
        for (Map.Entry<Integer, Long> entry : times.entrySet()) {
            double speedup = (double) baseline / Math.max(1L, entry.getValue());
            System.out.printf(
                    Locale.US,
                    "%-8d %-12d %.4f%n",
                    entry.getKey(),
                    entry.getValue(),
                    speedup
            );
        }
    }

    private void printThreadBenchmarks(String label, Map<Integer, Long> times) {
        System.out.println("\nBenchmark: " + label);
        printThreadBenchmarks(times);
    }
    @GetMapping("/invoiceC/saveInvoice")
    public String saveInvoice(HttpSession session, Model model) {  // REVISARRRRRRRRRR
        try{
            Invoice invoice = (Invoice) session.getAttribute(Constants.INVOICE);
            // Validar si el cliente está presente
            if (invoice.getClientByClientId() == null) {
                model.addAttribute("error", Constants.ERROR_INVOICE_NO_CLIENT);
                return "site/error/view"; // Mostrar vista de error adecuada
            }
            invoice.setDate(new java.sql.Date(System.currentTimeMillis()));
            invoice.setTotal(invoice.totalInvoice());
            // Guardar la factura en la base de datos y obtener la factura guardada con su ID actualizado
            Invoice newInvoice = service.create(invoice);
            // Asignar la nueva factura solo a la factura original, no a cada detalle
            for (InvoiceDetail detail : invoice.getInvoiceDetailsByInvoiceId()) {
                detail.setInvoiceByInvoiceId(invoice);
                service.create(detail); // Guardar cada detalle de la factura en la base de datos
            }
            invoice.getInvoiceDetailsByInvoiceId().clear();
            invoice.setTotal(BigDecimal.ZERO);
            invoice.setClientByClientId(null);
            session.setAttribute(Constants.INVOICE, invoice);
            return "redirect:/invoiceC/create";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_SAVE_INVOICE);
            return "site/error/view";
        }

    }
    @GetMapping("/invoice/pdf")
    public void pdf(@RequestParam("invoice_id") int invoiceId, HttpServletResponse response) {

        try {
            Invoice invoice = runBenchmark(
                    "invoice/pdf",
                    () -> CompletableFuture
                            .supplyAsync(() -> service.readInvoice(invoiceId))
                            .join()
            );
            // Configurar el escritor PDF y el documento
            PdfWriter writer = new PdfWriter(response.getOutputStream());
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Agregar el título de la factura
            Paragraph title = new Paragraph("Factura");
            title.setTextAlignment(TextAlignment.CENTER);
            document.add(title);

            // Agregar los datos de la factura
            document.add(new Paragraph("Fecha: " + invoice.getDate()));
            document.add(new Paragraph("Total: " + invoice.getTotal()));
            document.add(new Paragraph("ID de factura: " + invoice.getInvoiceId()));
            document.add(new Paragraph("Cliente: " + invoice.getClientByClientId().getName()));

            // Agregar detalles de la factura si es necesario
            if (invoice.getInvoiceDetailsByInvoiceId() != null && !invoice.getInvoiceDetailsByInvoiceId().isEmpty()) {
                document.add(new Paragraph("Detalles de la factura:"));
                for (InvoiceDetail detail : invoice.getInvoiceDetailsByInvoiceId()) {
                    document.add(new Paragraph("   - Producto: " + detail.getProductByProductId().getName()
                            + ", Cantidad: " + detail.getQuantity()
                            + ", Precio unitario: " + detail.getProductByProductId().getPrice()));
                }
            }
            document.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    @GetMapping("/invoiceC/xml")
    public void xml(@RequestParam("invoice_id") int invoiceId, HttpServletResponse res) throws Exception {
        Invoice invoice = runBenchmark(
                "invoiceC/xml",
                () -> CompletableFuture
                        .supplyAsync(() -> service.readInvoice(invoiceId))
                        .join()
        );

        SpringResourceTemplateResolver resolver = new SpringResourceTemplateResolver();
        resolver.setApplicationContext(new AnnotationConfigApplicationContext());
        resolver.setPrefix("classpath:/templates/");
        resolver.setSuffix(".xml");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setTemplateMode(TemplateMode.XML);

        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);

        Context ctx = new Context();
        ctx.setVariable("invoice", invoice);

        String xml = engine.process("site/invoice/xml.xml", ctx);
        res.setContentType("application/xml");

        PrintWriter writer = res.getWriter();
        writer.print(xml);
        writer.close();
    }

    private <T> T runBenchmark(String label, Supplier<T> task) {
        int[] threadOptions = {1, 2, 4, 8};
        Map<Integer, Long> times = new LinkedHashMap<>();
        T result = null;

        for (int threadCount : threadOptions) {
            ExecutorService executor = Executors.newFixedThreadPool(threadCount);
            long start = System.nanoTime();
            try {
                T current = CompletableFuture.supplyAsync(task::get, executor).join();
                long elapsedMs = (System.nanoTime() - start) / 1_000_000;
                times.put(threadCount, elapsedMs);
                if (threadCount == 4) {
                    result = current;
                }
            } finally {
                executor.shutdown();
            }
        }

        printThreadBenchmarks(label, times);
        return result;
    }
    @GetMapping("/invoiceC/searchInvoice")
    public String searchInvoice(@RequestParam(value = "total", required = false) String totalFilter,
                                HttpSession session, Model model) {
        if (totalFilter == null) {
            // Redirigir al mismo método sin proporcionar el parámetro 'total'
            return "redirect:/invoiceC/showAllInvoices";
        }

        BigDecimal totalBigDecimal = null;
        try {
            totalBigDecimal = new BigDecimal(totalFilter);
        } catch (NumberFormatException e) {
            // Redirigir si no se proporciona un número válido para 'total'
            return "redirect:/invoiceC/showAllInvoices";
        }

        int user_id = ((User) session.getAttribute(Constants.USER_SESSION)).getUserId();
        List<Invoice> response = service.findAllByTotal(totalBigDecimal);
        model.addAttribute(Constants.INVOICE_LIST, response);
        return "site/invoice/list";
    }









}
