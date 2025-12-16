package com.example.uhf.model;

import java.util.HashSet;
import java.util.Set;

public class ScannedItem {
    private String epc;
    private String sku;
    private Set<String> tidSet;
    private int quantity;

    public ScannedItem(String epc, String sku) {
        this.epc = epc;
        this.sku = sku;
        this.tidSet = new HashSet<>();
        this.quantity = 0;
    }

    public String getEpc() {
        return epc;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public void setEpc(String epc) {
        this.epc = epc;
    }

    public Set<String> getTidSet() {
        return tidSet;
    }

    public void addTid(String tid) {
        // If TID is invalid (null, empty, or all zeros), use EPC as unique identifier
        if (tid == null || tid.isEmpty()
            || tid.equals("0000000000000000")
            || tid.equals("000000000000000000000000")
            || tid.trim().isEmpty()) {
            // Use EPC as TID fallback
            tid = this.epc;
        }

        // Add TID to set (automatically handles duplicates)
        tidSet.add(tid);
        // Quantity is the number of unique TIDs for this EPC
        quantity = tidSet.size();
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}

