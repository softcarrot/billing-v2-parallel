package org.billing_v2.service;

import org.billing_v2.entities.*;
import org.billing_v2.repository.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;
import java.util.Optional;


@org.springframework.stereotype.Service("service")
public class Service {
    // UserService
    @Autowired private UserRepository userRepository;
    public List<User> findAllSupplier(){return userRepository.findAllSupplier();}
    public void create(User user){userRepository.save(user);}
    public User readUser(int user_id){return userRepository.findByUserId(user_id);}
    public void update(User user){userRepository.save(user);}
    public void delete(User user){userRepository.delete(user);}
    public Optional<User> checkUserToLogin(String name, String password)
    {return userRepository.checkUserToLogin(name,password);}
    public void activate(int userId){userRepository.activate(userId);}
    public void deactivate(int userId){userRepository.deactivate(userId);}

    // ClientService
    @Autowired private ClientRepository clientRepository;
    public List<Client> findAllClientByUserId(int user_id){return clientRepository.findAllByUserId(user_id);}
    public void create(Client client){clientRepository.save(client);}
    public Client readClient(int client_id){return clientRepository.findByClientId(client_id);}
    public void update(Client client){clientRepository.save(client);}
    public void delete(Client client){clientRepository.delete(client);}
    public List<Client> findAllByUserIdAndName(int user_id, String name)
    {return clientRepository.findAllByUserIdAndName(user_id,name);}
    public List<Client> findAllByUserIdAndCedula(int user_id, String cedula)
    {return clientRepository.findAllByUserIdAndCedula(user_id,cedula);}

    // ProductService
    @Autowired private ProductRepository productRepository;
    public List<Product> findAllProductByUserId(int user_id){return productRepository.findAllByUserId(user_id);}
    public void create(Product product){productRepository.save(product);}
    public Product readProduct(int product_id){return productRepository.findByProductId(product_id);}
    public void update(Product product){productRepository.save(product);}
    public void delete(Product product){productRepository.delete(product);}
    public List<Product> searchAllByUserIdAndName(int user_id,String name)
    {return productRepository.searchAllByUserIdAndName(user_id,name);}

    // InvoiceService
    @Autowired private InvoiceRepository invoiceRepository;
    public List<Invoice> findAllByClientId(int client_id){return invoiceRepository.findAllByClientId(client_id);}
    public List<Invoice> findAllByClientIdWithDetails(int client_id){return invoiceRepository.findAllByClientIdWithDetails(client_id);}
    public Invoice create(Invoice invoice){return invoiceRepository.save(invoice);}
    public Invoice readInvoice(int invoice_id){return invoiceRepository.findByInvoiceId(invoice_id);}
    public void update(Invoice invoice){invoiceRepository.save(invoice);}
    public void delete(Invoice invoice){invoiceRepository.delete(invoice);}

    public List<Invoice> findAllByTotal(BigDecimal total){return invoiceRepository.findAllByTotal(total);}

    // InvoiceDetails
    @Autowired private InvoiceDetailRepository invoiceDetailRepository;
    public List<InvoiceDetail> findByInvoiceId(int invoice_id){return invoiceDetailRepository.findByInvoiceId(invoice_id);}
    public void create(InvoiceDetail invoiceDetail){invoiceDetailRepository.save(invoiceDetail);}

}
