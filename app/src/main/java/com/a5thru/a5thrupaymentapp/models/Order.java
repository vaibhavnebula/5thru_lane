package com.a5thru.a5thrupaymentapp.models;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;

/**
 * Created by ankit on 24/1/19.
 */

public class Order {
    /*private BigDecimal amount;
    private String id;

    @SerializedName("order_text")
    private String orderText;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderText() {
        return orderText;
    }

    public void setOrderText(String orderText) {
        this.orderText = orderText;
    }*/

    public Date date;
    public BigDecimal total;
    public String refOrderId;
    public ArrayList<OrderItem> orderItems;
}
