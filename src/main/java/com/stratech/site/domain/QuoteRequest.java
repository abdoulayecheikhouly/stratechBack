package com.stratech.site.domain;

import com.stratech.site.domain.enums.QuoteStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quote_request")
public class QuoteRequest extends AuditedEntity {

    @Column(nullable = false, unique = true, updatable = false, length = 20)
    private String number;

    @Column(name = "customer_name", nullable = false, length = 120)
    private String customerName;

    @Column(length = 160)
    private String company;

    @Column(nullable = false, length = 180)
    private String email;

    @Column(length = 40)
    private String phone;

    @Column(length = 80)
    private String topic;

    @Column(nullable = false, length = 4000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuoteStatus status = QuoteStatus.NEW;

    @Column(name = "internal_note", nullable = false, length = 4000)
    private String internalNote = "";

    @OneToMany(mappedBy = "quote", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<QuoteItem> items = new ArrayList<>();

    protected QuoteRequest() {
    }

    public QuoteRequest(String number, String customerName, String company, String email, String phone,
                        String topic, String message) {
        this.number = number;
        this.customerName = customerName;
        this.company = company;
        this.email = email;
        this.phone = phone;
        this.topic = topic;
        this.message = message;
    }

    public void addItem(Product product, int quantity) {
        items.add(new QuoteItem(this, product, quantity));
    }

    public void follow(QuoteStatus status, String internalNote) {
        this.status = status;
        this.internalNote = internalNote;
    }

    public String getNumber() {
        return number;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCompany() {
        return company;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getTopic() {
        return topic;
    }

    public String getMessage() {
        return message;
    }

    public QuoteStatus getStatus() {
        return status;
    }

    public String getInternalNote() {
        return internalNote;
    }

    public List<QuoteItem> getItems() {
        return List.copyOf(items);
    }
}
