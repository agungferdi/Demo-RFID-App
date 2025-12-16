package com.example.uhf.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.uhf.R;
import com.example.uhf.adapter.ScannedItemAdapter;
import com.example.uhf.model.ScannedItem;
import com.example.uhf.supabase.SupabaseClient;
import com.example.uhf.tools.EpcToSkuMapper;
import com.google.android.material.button.MaterialButton;
import com.rscja.deviceapi.RFIDWithUHFUART;
import com.rscja.deviceapi.entity.UHFTAGInfo;
import com.rscja.deviceapi.interfaces.IUHFInventoryCallback;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RFIDScannerActivity extends AppCompatActivity {

    private static final String TAG = "RFIDScannerActivity";

    private MaterialButton btnStartStop;
    private MaterialButton btnSend;
    private TextView tvTotalItems;
    private TextView tvTotalQuantity;
    private TextView secretButton;
    private TextView tvEmptyView;
    private RecyclerView recyclerView;

    private ScannedItemAdapter adapter;
    private Map<String, ScannedItem> scannedItemsMap;
    private RFIDWithUHFUART mReader;
    private SupabaseClient supabaseClient;

    private boolean isScanning = false;
    private Handler mainHandler;

    private int secretClickCount = 0;
    private long lastSecretClickTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rfid_scanner);

        initViews();
        initReader();
        setupListeners();
    }

    private void initViews() {
        btnStartStop = findViewById(R.id.btnStartStop);
        btnSend = findViewById(R.id.btnSend);
        tvTotalItems = findViewById(R.id.tvTotalItems);
        tvTotalQuantity = findViewById(R.id.tvTotalQuantity);
        secretButton = findViewById(R.id.secretButton);
        recyclerView = findViewById(R.id.recyclerView);
        tvEmptyView = findViewById(R.id.tvEmptyView);

        // Setup RecyclerView
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);

        // Add divider between items
        android.graphics.drawable.Drawable divider = getResources().getDrawable(android.R.drawable.divider_horizontal_bright);
        androidx.recyclerview.widget.DividerItemDecoration dividerItemDecoration =
            new androidx.recyclerview.widget.DividerItemDecoration(recyclerView.getContext(),
                layoutManager.getOrientation());
        recyclerView.addItemDecoration(dividerItemDecoration);

        adapter = new ScannedItemAdapter();
        recyclerView.setAdapter(adapter);

        Log.d(TAG, "RecyclerView initialized with adapter");

        scannedItemsMap = new HashMap<>();
        mainHandler = new Handler(Looper.getMainLooper());
        supabaseClient = new SupabaseClient();

        // Show empty view initially
        updateEmptyView();
    }

    private void initReader() {
        try {
            mReader = RFIDWithUHFUART.getInstance();
            if (mReader != null) {
                if (mReader.init(this)) {
                    Log.d(TAG, "Reader initialized successfully");
                } else {
                    Toast.makeText(this, R.string.msg_init_fail, Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupListeners() {
        btnStartStop.setOnClickListener(v -> {
            if (isScanning) {
                stopScanning();
            } else {
                startScanning();
            }
        });

        btnSend.setOnClickListener(v -> sendDataToSupabase());

        secretButton.setOnClickListener(v -> handleSecretButton());
    }

    private void startScanning() {
        if (mReader == null) {
            Toast.makeText(this, "Reader not initialized", Toast.LENGTH_SHORT).show();
            return;
        }

        // Clear previous data
        scannedItemsMap.clear();
        adapter.clearItems();
        updateStats();
        updateEmptyView();

        isScanning = true;
        btnStartStop.setText(R.string.title_stop);
        btnStartStop.setIconResource(android.R.drawable.ic_media_pause);
        btnSend.setEnabled(false);

        // Set callback for tag reading
        mReader.setInventoryCallback(new IUHFInventoryCallback() {
            @Override
            public void callback(UHFTAGInfo info) {
                if (info != null) {
                    mainHandler.post(() -> processTag(info));
                }
            }
        });

        // Start inventory
        mReader.startInventoryTag();

        Log.d(TAG, "Started scanning");
    }

    private void stopScanning() {
        if (mReader != null) {
            mReader.stopInventory();
        }

        isScanning = false;
        btnStartStop.setText(R.string.title_start);
        btnStartStop.setIconResource(android.R.drawable.ic_media_play);
        btnSend.setEnabled(!scannedItemsMap.isEmpty());
    }

    private void processTag(UHFTAGInfo info) {
        String epc = info.getEPC();
        String tid = info.getTid();

        Log.d(TAG, "processTag called - EPC: " + epc + ", TID: " + tid);

        if (epc == null || epc.isEmpty()) {
            Log.w(TAG, "EPC is null or empty, skipping");
            return;
        }

        // Parse EPC to SKU
        String sku = EpcToSkuMapper.parseEpcToSku(epc);
        Log.d(TAG, "Parsed SKU: " + sku);

        // Get or create ScannedItem for this EPC
        ScannedItem item = scannedItemsMap.get(epc);
        if (item == null) {
            item = new ScannedItem(epc, sku);
            scannedItemsMap.put(epc, item);
            Log.d(TAG, "Created new ScannedItem for EPC: " + epc + ", SKU: " + sku);
        }

        // Always add TID (handles null/empty internally)
        item.addTid(tid);
        Log.d(TAG, "Item quantity after addTid: " + item.getQuantity());

        // Update UI
        updateRecyclerView();
        updateStats();
    }

    private void updateRecyclerView() {
        List<ScannedItem> itemsList = new ArrayList<>(scannedItemsMap.values());
        Log.d(TAG, "updateRecyclerView called with " + itemsList.size() + " items");

        // Debug: Log each item
        for (ScannedItem item : itemsList) {
            Log.d(TAG, "Item: EPC=" + item.getEpc() + ", Quantity=" + item.getQuantity());
        }

        adapter.updateItems(itemsList);
        updateEmptyView();
    }

    private void updateEmptyView() {
        if (scannedItemsMap.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmptyView.setVisibility(View.VISIBLE);
            Log.d(TAG, "Showing empty view");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmptyView.setVisibility(View.GONE);
            Log.d(TAG, "Showing recycler view with " + scannedItemsMap.size() + " items");
        }
    }

    private void updateStats() {
        int totalItems = scannedItemsMap.size();
        int totalQuantity = 0;

        // Total quantity is the sum of all unique TIDs across all EPCs
        for (ScannedItem item : scannedItemsMap.values()) {
            totalQuantity += item.getQuantity(); // Each item's quantity is based on unique TIDs
        }

        tvTotalItems.setText(getString(R.string.total_items, totalItems));
        tvTotalQuantity.setText(getString(R.string.total_quantity, totalQuantity));

        Log.d(TAG, "Stats updated - Items: " + totalItems + ", Total Quantity: " + totalQuantity);
    }

    private void sendDataToSupabase() {
        if (scannedItemsMap.isEmpty()) {
            Toast.makeText(this, "No data to send", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSend.setEnabled(false);

        // Prepare data for Supabase
        List<SupabaseClient.RFIDTag> tags = new ArrayList<>();
        for (ScannedItem item : scannedItemsMap.values()) {
            for (String tid : item.getTidSet()) {
                tags.add(new SupabaseClient.RFIDTag(tid, item.getEpc(), item.getSku()));
            }
        }

        // Send to Supabase
        supabaseClient.sendRFIDData(tags, new SupabaseClient.SupabaseCallback() {
            @Override
            public void onSuccess(String message) {
                Toast.makeText(RFIDScannerActivity.this, R.string.send_success, Toast.LENGTH_SHORT).show();
                btnSend.setEnabled(true);

                // Clear data after successful send
                mainHandler.postDelayed(() -> {
                    scannedItemsMap.clear();
                    adapter.clearItems();
                    updateStats();
                    updateEmptyView();
                }, 2000);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(RFIDScannerActivity.this,
                    getString(R.string.send_failed, error), Toast.LENGTH_LONG).show();
                btnSend.setEnabled(true);
            }
        });
    }

    private void handleSecretButton() {
        long currentTime = System.currentTimeMillis();

        // Reset counter if more than 2 seconds since last click
        if (currentTime - lastSecretClickTime > 2000) {
            secretClickCount = 0;
        }

        secretClickCount++;
        lastSecretClickTime = currentTime;

        // Open advanced features after 5 clicks
        if (secretClickCount >= 5) {
            secretClickCount = 0;
            openAdvancedFeatures();
        }
    }

    private void openAdvancedFeatures() {
        Toast.makeText(this, R.string.advanced_features, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, UHFMainActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isScanning) {
            stopScanning();
        }
        if (mReader != null) {
            mReader.free();
        }
        if (supabaseClient != null) {
            supabaseClient.shutdown();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isScanning) {
            stopScanning();
        }
    }
}

