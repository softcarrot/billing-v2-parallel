package org.billing_v2.repository;

import org.billing_v2.entities.InvoiceDetail;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceDetailRepository extends CrudRepository<InvoiceDetail,Integer> {
    @Query("SELECT i FROM InvoiceDetail i WHERE i.invoiceByInvoiceId.invoiceId = ?1")
    public List<InvoiceDetail> findByInvoiceId(int invoice_id);
}
