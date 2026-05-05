package org.billing_v2.repository;

import org.billing_v2.entities.Invoice;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface InvoiceRepository extends CrudRepository<Invoice, Integer> {
    @Query("SELECT i FROM Invoice i WHERE i.clientByClientId.clientId = ?1")
    List<Invoice> findAllByClientId(int client_id);

    @Query("""
            SELECT DISTINCT i FROM Invoice i
            LEFT JOIN FETCH i.invoiceDetailsByInvoiceId d
            LEFT JOIN FETCH d.productByProductId
            WHERE i.clientByClientId.clientId = ?1
            """)
    List<Invoice> findAllByClientIdWithDetails(int client_id);

    @Query("SELECT i FROM Invoice i WHERE i.invoiceId = ?1")
    Invoice findByInvoiceId(int invoice_id);

    @Query("SELECT i FROM Invoice i WHERE i.total = ?1")
    List<Invoice> findAllByTotal(BigDecimal total);
}
