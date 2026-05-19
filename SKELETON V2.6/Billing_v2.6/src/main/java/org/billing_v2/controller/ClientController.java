package org.billing_v2.controller;

import jakarta.servlet.http.HttpSession;
import org.billing_v2.entities.Client;
import org.billing_v2.entities.Invoice;
import org.billing_v2.entities.User;
import org.billing_v2.logic.Constants;
import org.billing_v2.logic.ThreadBenchmark;
import org.billing_v2.service.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@org.springframework.stereotype.Controller("clientController")
@SessionAttributes({Constants.CLIENT_LIST,Constants.CLIENT_EDIT,Constants.CLIENT_NEW,Constants.CLIENT_SEARCH_RESPONSE})
public class ClientController {
    @ModelAttribute(Constants.CLIENT_LIST)public List<Client> clientList() {return new ArrayList<>();}
    @ModelAttribute(Constants.CLIENT_EDIT)public Client clientEdit(){return new Client();}
    @ModelAttribute(Constants.CLIENT_NEW)public Client clientNew(){return new Client();}
    @ModelAttribute(Constants.CLIENT_SEARCH_RESPONSE)public List<Client> clientSearchResponde(){return new ArrayList<>();}
    @Autowired
    private Service service;

    @GetMapping("/clientC/list")
    public String list(HttpSession session, Model model) {
        try {
            User user = (User) session.getAttribute(Constants.USER_SESSION);
            List<Client> clients = ThreadBenchmark.run(
                    "clientC/list",
                    () -> CompletableFuture
                            .supplyAsync(() -> service.findAllClientByUserId(user.getUserId()))
                            .join()
            );
            model.addAttribute(Constants.CLIENT_LIST, clients);
            return "site/client/list";

        } catch (Exception e) {
            model.addAttribute("error", Constants.ERROR_DISPLAYING_LIST);
            return "site/error/view";
        }
    }

    @PostMapping("/clientC/profile")
    public String profile(@RequestParam("client_id") int clientId, Model model){
        try {
            Client clientToEdit = service.readClient(clientId);
            model.addAttribute(Constants.CLIENT_EDIT, clientToEdit);
            return "site/client/edit";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_DISPLAYING_LIST);
            return "site/error/view";
        }
    }
    @PostMapping("/clientC/edit")
    public String edit(@ModelAttribute("clientEdit") Client clientEdit, HttpSession session, Model model) {
        try{
            service.update(clientEdit);
            //VERIFICAR FACTURA ACTUAL
            Invoice invoice=(Invoice) session.getAttribute(Constants.INVOICE);
            invoice.modifyClient(clientEdit);
            return "redirect:/clientC/list";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_UNEDITED);
            return "site/error/view";
        }

    }

    @PostMapping("/clientC/delete")
    public String delete(@RequestParam("client_id") int client_id,HttpSession session, Model model) {
        try{
            Client client = service.readClient(client_id);
            Invoice invoice=(Invoice) session.getAttribute(Constants.INVOICE);
            service.delete(client);
            //VERIFICAR FACTURA ACTUAL
            if(invoice.getClientByClientId()!=null){
                if(invoice.getClientByClientId().equals(client)) invoice.setClientByClientId(new Client()); // Resetea la factura
            }
            return "redirect:/clientC/list";
        }catch (Exception e){
            model.addAttribute("error", Constants.ERROR_DELETE);
            return "site/error/view";
        }

    }
    @GetMapping("/clientC/create")
    public String create(Model model) {
        model.addAttribute(Constants.CLIENT_NEW, new Client());
        return "site/client/create";
    }
    @PostMapping("/clientC/saveNewClient")
    public String saveNewClient(Client newClient, HttpSession session) {
        User user=(User) session.getAttribute(Constants.USER_SESSION);
        newClient.setUserByUserId(user);
        service.create(newClient);
        return "redirect:/clientC/list";
    }
    @GetMapping("/clientC/search")
    public String search(@RequestParam("clientFilter") String clientFilter, HttpSession session, Model model) {
        int user_id = ((User) session.getAttribute(Constants.USER_SESSION)).getUserId();
        List<Client> response = service.findAllByUserIdAndName(user_id, clientFilter);
        if (response.size() == 1) return selectedClient(response.get(0).getClientId(),session);
        else{
            model.addAttribute(Constants.CLIENT_SEARCH_RESPONSE, response);
            return "site/client/select";
        }
    }

    @PostMapping("/clientC/selectedClient")
    public String selectedClient(@RequestParam("client_id") int client_id, HttpSession session) {
        Client client = service.readClient(client_id);
        Invoice invoice = (Invoice) session.getAttribute(Constants.INVOICE);
        invoice.setClientByClientId(client);
        //session.setAttribute(Constants.INVOICE, invoice); // Preguntar si hay que actualizar?
        return "redirect:/invoiceC/create";
    }
    @GetMapping("/clientC/searchClient")
    public String searchClient(@RequestParam("clientFilter") String clientFilter,
                               @RequestParam("searchType") String searchType,
                               HttpSession session, Model model) {
        int user_id = ((User) session.getAttribute(Constants.USER_SESSION)).getUserId();
        List<Client> response;
        CompletableFuture<List<Client>> searchByName = CompletableFuture
                .supplyAsync(() -> service.findAllByUserIdAndName(user_id, clientFilter));
        CompletableFuture<List<Client>> searchByCedula = CompletableFuture
                .supplyAsync(() -> service.findAllByUserIdAndCedula(user_id, clientFilter));

        if ("name".equals(searchType)) {
            response = searchByName.join();
        } else if ("cedula".equals(searchType)) {
            response = searchByCedula.join();
        } else {
            response = new ArrayList<>();
        }
        model.addAttribute(Constants.CLIENT_LIST, response);
        return "site/client/list";
    }

}
