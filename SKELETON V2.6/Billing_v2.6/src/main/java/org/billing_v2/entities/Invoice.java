package org.billing_v2.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;

@Entity
public class Invoice {
    @Basic
    @Column(name = "date")
    private Date date;
    @Basic
    @Column(name = "total")
    private BigDecimal total;
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "invoice_id")
    private int invoiceId;
    @ManyToOne
    @JoinColumn(name = "client_id", referencedColumnName = "client_id", nullable = false)
    private Client clientByClientId;
    @OneToMany(mappedBy = "invoiceByInvoiceId")
    private Collection<InvoiceDetail> invoiceDetailsByInvoiceId;

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Invoice invoice = (Invoice) o;
        return invoiceId == invoice.invoiceId && Objects.equals(date, invoice.date) && Objects.equals(total, invoice.total);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, total, invoiceId);
    }

    public Client getClientByClientId() {
        return clientByClientId;
    }

    public void setClientByClientId(Client clientByClientId) {
        this.clientByClientId = clientByClientId;
    }

    public Collection<InvoiceDetail> getInvoiceDetailsByInvoiceId() {
        return invoiceDetailsByInvoiceId;
    }

    public void setInvoiceDetailsByInvoiceId(Collection<InvoiceDetail> invoiceDetailsByInvoiceId) {
        this.invoiceDetailsByInvoiceId = invoiceDetailsByInvoiceId;
    }

    // __________Logic Methods_______
    public BigDecimal totalInvoice(){
        BigDecimal total = BigDecimal.ZERO; // Inicializar total en 0
        for (InvoiceDetail i : invoiceDetailsByInvoiceId) {
            total = total.add(i.getPrice()); // Usar el método add() para sumar BigDecimal
        }
        return total; // Devolver el total calculado
    }

    public void addOnceProduct(Product product) {
        boolean productExists = false;
        if (invoiceDetailsByInvoiceId == null) {
            invoiceDetailsByInvoiceId = new ArrayList<>();
        }
        for (InvoiceDetail detail : invoiceDetailsByInvoiceId) {
            if (detail.getProductByProductId().equals(product)) {
                int newQuantity = detail.getQuantity() + 1;
                detail.setQuantity(newQuantity);
                BigDecimal newPrice = product.getPrice().multiply(BigDecimal.valueOf(newQuantity));
                detail.setPrice(newPrice);
                productExists = true;
                break;
            }
        }
        if (!productExists) {
            InvoiceDetail invoiceDetail = new InvoiceDetail();
            invoiceDetail.setProductByProductId(product);
            invoiceDetail.setQuantity(1);
            invoiceDetail.setPrice(product.getPrice());
            invoiceDetailsByInvoiceId.add(invoiceDetail);
        }
    }

    public void removeOnceProduct(Product product) {
        InvoiceDetail toDelete=null;
        for(InvoiceDetail detail:invoiceDetailsByInvoiceId){
            if(detail.getProductByProductId().equals(product)){
                if(detail.getQuantity()>1){
                    int newQuantity=detail.getQuantity()-1;
                    detail.setQuantity(newQuantity);
                    BigDecimal newPrice = product.getPrice().multiply(BigDecimal.valueOf(newQuantity));
                    detail.setPrice(newPrice);
                    break;
                }else{
                    toDelete=detail;
                }
            }
        }
        if(toDelete!=null){
            invoiceDetailsByInvoiceId.remove(toDelete);
        }
    }
    public void modifyClient(Client c){
        if (clientByClientId!=null){
            if(clientByClientId.getClientId()==c.getClientId()){
                clientByClientId=c;
            }
        }
    }

}
