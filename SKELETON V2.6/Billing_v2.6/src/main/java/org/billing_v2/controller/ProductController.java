package org.billing_v2.controller;

import jakarta.servlet.http.HttpSession;
import org.billing_v2.entities.*;
import org.billing_v2.logic.Constants;
import org.billing_v2.service.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

@org.springframework.stereotype.Controller("productController")
@SessionAttributes({Constants.PRODUCT_LIST,Constants.PRODUCT_EDIT,Constants.PRODUCT_NEW,Constants.PRODUCT_SEARCH_RESPONSE})
public class ProductController {
    @ModelAttribute(Constants.PRODUCT_LIST) public List<Product> productList(){return new ArrayList<>();}
    @ModelAttribute(Constants.PRODUCT_EDIT) public Product productEdit(){return new Product();}
    @ModelAttribute(Constants.PRODUCT_NEW) public Product productNew(){return new Product();}
    @ModelAttribute(Constants.PRODUCT_SEARCH_RESPONSE) public List<Product> productListResponse(){return new ArrayList<>();}
    @Autowired private Service service;
    @GetMapping("/productC/list")
    public String list(Model model, HttpSession session){
        User supplier=(User) session.getAttribute(Constants.USER_SESSION);
        List<Product> products = runBenchmark(
                "productC/list",
                () -> CompletableFuture
                        .supplyAsync(() -> service.findAllProductByUserId(supplier.getUserId()))
                        .join()
        );
        model.addAttribute(Constants.PRODUCT_LIST,products);
        return "site/product/list";
    }
    @PostMapping("/productC/profile")
    public String profile(@RequestParam("product_id")int product_id, Model model){
        Product productToEdit=service.readProduct(product_id);
        model.addAttribute(Constants.PRODUCT_EDIT,productToEdit);
        return "site/product/edit";
    }
    @PostMapping("/productC/edit")
    public String edit(Product product,HttpSession session, Model model) {
        try{
            User u=((User)session.getAttribute(Constants.USER_SESSION));
            List<Product> products=service.findAllProductByUserId(u.getUserId());
            for(Product p:products){
                if(p.getId().equals(product.getId())){
                    if(p.getProductId()!=product.getProductId()){
                        model.addAttribute("error", Constants.ERROR_SAVE_PRODUCT);
                        return "site/error/view";
                    }
                }
            }
            product.setUserByUserId(u);
            //VERIFICAR FACTURA ACTUAL
            Invoice invoice=(Invoice) session.getAttribute(Constants.INVOICE);
            if(invoice.getInvoiceDetailsByInvoiceId()!=null){
                for(InvoiceDetail detail:invoice.getInvoiceDetailsByInvoiceId()){
                    if(detail.getProductByProductId().getProductId()==product.getProductId()){
                        model.addAttribute("error",Constants.ERROR_LINKED_PRODUCT);
                        return "site/error/view";
                    }
                }
            }
            service.update(product);
            return "redirect:/productC/list";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_UNEDITED);
            return "site/error/view";
        }
    }
    @PostMapping("/productC/delete")
    public String delete(@RequestParam("product_id") int product_id, Model model, HttpSession session) {
        try {
            Product product=service.readProduct(product_id);
            service.delete(product);
            //VERIFICAR FACTURA ACTUAL
            Invoice invoice=(Invoice) session.getAttribute(Constants.INVOICE);
            if(invoice.getInvoiceDetailsByInvoiceId()!=null){
                invoice.removeOnceProduct(product);
            }
            return "redirect:/productC/list";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_DELETE);
            return "site/error/view";
        }
    }
    @GetMapping("/productC/create")
    public String create(Model model) {
        model.addAttribute(Constants.PRODUCT_NEW,new Product());
        return "site/product/create";
    }
    @PostMapping("/productC/saveNewProduct")
    public String saveNewProduct(Product newProduct, HttpSession session,Model model){
        try {
            User u=((User)session.getAttribute(Constants.USER_SESSION));
            newProduct.setUserByUserId(u);
            List<Product> products=service.findAllProductByUserId(u.getUserId());
            for(Product p:products){
                if(p.getId().equals(newProduct.getId())){
                    model.addAttribute("error", Constants.ERROR_SAVE_PRODUCT);
                    return "site/error/view";
                }
            }
            service.create(newProduct);
            return "redirect:/productC/list";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_BASIC);
            return "site/error/view";
        }

    }

    @GetMapping("/productC/search")
    public String search(@RequestParam("productFilter") String productFilter, HttpSession session, Model model){
        int user_id=((User)session.getAttribute(Constants.USER_SESSION)).getUserId();
        List<Product> response=service.searchAllByUserIdAndName(user_id,productFilter);
        if(response.size()==1) return selectedProduct(response.get(0).getProductId(), session);
        else{
            model.addAttribute(Constants.PRODUCT_SEARCH_RESPONSE,response);
            return "site/product/select";
        }
    }
    @PostMapping("/productC/addProductOnInvoice")
    public String addProductOnInvoice(@RequestParam("product_id") int product_id, HttpSession session) {
        this.selectedProduct(product_id, session);
        return "redirect:/invoiceC/create";
    }
    @PostMapping("/productC/selectedProduct")
    public String selectedProduct(@RequestParam("product_id") int product_id, HttpSession session){
        Product product = service.readProduct(product_id);
        Invoice invoice = (Invoice) session.getAttribute(Constants.INVOICE);
        invoice.addOnceProduct(product); // OBSERVAR LÓGICA...
        session.setAttribute(Constants.INVOICE,invoice);
        return "redirect:/invoiceC/create";
    }
    @PostMapping("/productC/removeProductOnInvoice")
    public String removeProductOnInvoice(@RequestParam("product_id") int product_id, HttpSession session) { // REVISARRRRR
        Product product =service.readProduct(product_id);
        Invoice invoice = (Invoice) session.getAttribute(Constants.INVOICE);
        if (invoice != null) {
            invoice.removeOnceProduct(product);
            session.setAttribute(Constants.INVOICE, invoice);
        }
        return "redirect:/invoiceC/create";
    }
    @GetMapping("/productC/searchProduct")
    public String searchProduct(@RequestParam("productFilter") String productFilter,
                               HttpSession session, Model model) {
        int user_id = ((User) session.getAttribute(Constants.USER_SESSION)).getUserId();
        List<Product> response = CompletableFuture
                .supplyAsync(() -> service.searchAllByUserIdAndName(user_id, productFilter))
                .join();
        model.addAttribute(Constants.PRODUCT_LIST, response);
        return "site/product/list";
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

    private void printThreadBenchmarks(String label, Map<Integer, Long> times) {
        long baseline = times.getOrDefault(1, 1L);
        System.out.println("\nTabla de tiempos - " + label);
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
}






















